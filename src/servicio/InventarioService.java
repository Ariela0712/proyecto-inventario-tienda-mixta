package servicio;

import java.sql.Connection;
import java.sql.SQLException;

import datos.ConexionBD;
import datos.MovimientoDAO;
import datos.ProductoDAO;
import datos.ProveedorDAO;
import datos.UsuarioDAO;
import estructuras.LinkedStack;
import estructuras.ListaProductos;
import modelo.Estado;
import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Proveedor;
import modelo.TipoMovimiento;
import modelo.Usuario;

public class InventarioService {

    public static final String[] CATEGORIAS = {"ELECTRONICA","ROPA","ASEO","DEPORTIVOS","ALIMENTOS"};

    private final ListaProductos lista;
    private final ProductoDAO productoDAO;
    private final ProveedorDAO proveedorDAO;
    private final MovimientoDAO movimientoDAO;
    private final UsuarioDAO usuarioDAO;
    private final LinkedStack<MovimientoInvt> pendientes = new LinkedStack<MovimientoInvt>();

    public InventarioService() throws InventarioException {
        this.lista = new ListaProductos();
        this.productoDAO = new ProductoDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.movimientoDAO = new MovimientoDAO();
        this.usuarioDAO = new UsuarioDAO();
        try {
            productoDAO.cargarActivos(lista);
        } catch (SQLException e) {
            throw new InventarioException("No se pudo conectar con la base de datos. "
            + "Revise el archivo config/bd.config y que PostgreSQL esté en marcha", e);
        }
    }

    public InventarioService(ListaProductos lista) {
        this.lista = lista;
        this.productoDAO = new ProductoDAO();
        this.proveedorDAO = new ProveedorDAO();
        this.movimientoDAO = new MovimientoDAO();
        this.usuarioDAO = new UsuarioDAO();
    }

    public ListaProductos getLista() { return lista; }

    public Usuario autenticar(String nombreUsuario, String contrasena) throws InventarioException{
        if(nombreUsuario == null || nombreUsuario.trim().isEmpty()){
            throw new InventarioException("Debe seleccionar un usuario");
        }
        if (contrasena == null || contrasena.isEmpty()) {
            throw new InventarioException("Debe escribir la contraseña");
        }
        Usuario u;
        try {
            u = usuarioDAO.buscarPorNombre(nombreUsuario.trim());
        } catch (SQLException e) {
            throw new InventarioException("No se pudo conectar con la base de datos. "
            + "Revise el archivo config/bd.config y que PostgreSQL esté en marcha", e);
        }
        if(u == null || !Seguridad.coincide(contrasena, u.getContrasenaHash())){
            throw new InventarioException("Usuario o contraseña incorrectos");
        }
        return u;
    }

    public Producto registrarVenta(String codigo, int cantidad, Usuario usuario) throws InventarioException {
        Producto p = localizar(codigo);
        if (p.getEstado() == Estado.DESCONTINUADO) {
            throw new InventarioException("El producto está descontinuado y no se puede vender");
        }
        if (cantidad <= 0) {
            throw new InventarioException("La cantidad debe ser un número entero mayor que cero");
        }
        if (cantidad > p.getExistencia()) {
            throw new InventarioException("Existencia insuficiente: hay "+p.getExistencia()+" unidades disponibles");
        }
        MovimientoInvt m = crearMovimiento(p.getCodigo(),TipoMovimiento.SALIDA,cantidad,usuario,null, null);
        aplicarEnMemoria(p, m);
        return p;
    }

    public Producto registrarEntrada(String codigo, String codigoProveedor, int cantidad,Usuario usuario, String observacion) throws InventarioException{
        Producto p = localizar(codigo);
        if (cantidad <= 0) {
            throw new InventarioException("La cantidad debe ser un número entero mayor que cero");
        }
        if (codigoProveedor == null || codigoProveedor.trim().isEmpty()){
            throw new InventarioException("Toda entrada debe estar asociada a un proveedor");
        }
        String codProv = codigoProveedor.trim();
        try {
            if(proveedorDAO.buscarPorCodigo(codProv) == null){
                throw new InventarioException("El proveedor " + codProv + " no está registrado");
            }
        } catch (SQLException e) {
            throw new InventarioException("No se pudo registrar la entrada. Intente de nuevo", e);
        }
        MovimientoInvt m = crearMovimiento(p.getCodigo(), TipoMovimiento.ENTRADA, cantidad, usuario,
                codProv, observacion);
        aplicarEnMemoria(p, m);
        return p;
    }

    public Producto registrarAjuste(String codigo,int cantidad, Usuario usuario,String observacion) throws InventarioException {
        Producto p = localizar(codigo);
        if (cantidad == 0){
            throw new InventarioException("La cantidad del ajuste no puede ser cero");
        }
        if (p.getExistencia() + cantidad<0){
            throw new InventarioException("Existencia insuficiente: hay " + p.getExistencia()+" unidades disponibles");
        }
        MovimientoInvt m = crearMovimiento(p.getCodigo(), TipoMovimiento.AJUSTE, cantidad, usuario,
        null, observacion);
        aplicarEnMemoria(p, m);
        return p;
    }

    public boolean hayCambiosPendientes() {
        return !pendientes.isEmpty();
    }

    public int cantidadCambiosPendientes() {
        return pendientes.size();
    }

    public MovimientoInvt ultimoCambio() {
        return pendientes.top();
    }

    public MovimientoInvt deshacerUltimoCambio() throws InventarioException {
        if (pendientes.isEmpty()) {
            throw new InventarioException("No hay cambios para deshacer");
        }
        MovimientoInvt m = pendientes.pop();
        lista.actualizarExistencia(m.getCodigoProducto(), -m.efectoEnExistencia());
        return m;
    }

    public void descartarCambios() throws InventarioException {
        while (hayCambiosPendientes()) {
            deshacerUltimoCambio();
        }
    }

    public int guardarCambios() throws InventarioException {
        int cantidad = pendientes.size();
        if (cantidad == 0) {
            return 0;
        }
        LinkedStack<MovimientoInvt> aux = new LinkedStack<MovimientoInvt>();
        while (!pendientes.isEmpty()) {
            aux.push(pendientes.pop());
        }
        boolean confirmado = false;
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                while (!aux.isEmpty()) {
                    MovimientoInvt m = aux.pop();
                    pendientes.push(m);
                    if (!productoDAO.sumarExistencia(con, m.getCodigoProducto(), m.efectoEnExistencia())) {
                        throw new SQLException("La existencia de " + m.getCodigoProducto()
                        + " en la base de datos no permite este cambio");
                    }
                    movimientoDAO.registrarMovimiento(con, m);
                }
                con.commit();
                confirmado = true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if (!confirmado) {
                while (!aux.isEmpty()) {
                    pendientes.push(aux.pop());
                }
                throw new InventarioException("No se pudieron guardar los cambios. Intente de nuevo", e);
            }
        }
        while (!pendientes.isEmpty()) {
            pendientes.pop();
        }
        return cantidad;
    }

    public void registrarProducto(Producto p) throws InventarioException {
        if (p == null) {
            throw new InventarioException("Debe indicar los datos del producto");
        }
        if (!categoriaValida(p.getCategoria())) {
            throw new InventarioException("La categoría debe ser una de: "+categoriasTexto());
        }
        limitar(p.getCodigo(), 10, "El código");
        if (!p.getCodigo().matches("[A-Z]{3}-[0-9]{3}")) {
            throw new InventarioException("Código inválido: debe tener 3 letras, un guion y 3 números "
                    + "(ej. ASE-004)");
        }
        limitar(p.getNombre(), 80, "El nombre");
        exigirSoloLetras(p.getNombre(), "El nombre del producto");
        limitar(p.getUnidadMedida(), 20, "La unidad de medida");
        exigirSoloLetras(p.getUnidadMedida(), "La unidad de medida");
        if (p.getExistencia() != 0) {
            throw new InventarioException("Un producto nuevo empieza con existencia 0: "
            +"las unidades se registran después con una entrada de mercancía");
        }
        try {
            if (productoDAO.existeCodigo(p.getCodigo())) {
                throw new InventarioException("Ya existe un producto con el código "+p.getCodigo());
            }
            productoDAO.insertar(p);
        } catch (SQLException e) {
            throw new InventarioException("No se pudo registrar el producto. Intente de nuevo", e);
        }
        lista.insertarOrdenado(p);
    }

    public void modificarPrecios(String codigo, double costo, double venta) throws InventarioException {
        Producto p = localizar(codigo);
        if (costo <= 0) {
            throw new InventarioException("El precio de costo debe ser mayor que cero");
        }
        if (venta <= costo) {
            throw new InventarioException("El precio de venta debe ser mayor que el precio de costo");
        }
        try {
            productoDAO.actualizarPrecios(p.getCodigo(), costo, venta);
        } catch (SQLException e) {
            throw new InventarioException("No se pudieron modificar los precios. Intente de nuevo", e);
        }
        p.modificarPrecios(costo, venta);
    }

    public void modificarStockMinimo(String codigo, int stockMinimo) throws InventarioException {
        Producto p = localizar(codigo);
        if (stockMinimo < 0) {
            throw new InventarioException("El stock mínimo no puede ser negativo");
        }
        try {
            productoDAO.actualizarStockMinimo(p.getCodigo(), stockMinimo);
        } catch (SQLException e) {
            throw new InventarioException("No se pudo modificar el stock mínimo. Intente de nuevo", e);
        }
        p.setStockMinimo(stockMinimo);
    }

    public boolean descontinuarProducto(String codigo) throws InventarioException {
        if (hayCambiosPendientes()){
            throw new InventarioException("Guarde o deshaga los cambios pendientes antes de descontinuar un producto");
        }
        Producto p = localizar(codigo);
        boolean eliminado;
        try {
            if (productoDAO.tieneMovimientos(p.getCodigo())) {
                productoDAO.marcarDescontinuado(p.getCodigo());
                eliminado = false;
            } else {
                productoDAO.eliminar(p.getCodigo());
                eliminado = true;
            }
        } catch (SQLException e) {
            throw new InventarioException("No se pudo descontinuar el producto. Intente de nuevo", e);
        }
        lista.eliminar(p.getCodigo());
        return eliminado;
    }

    public void registrarProveedor(Proveedor prov) throws InventarioException {
        if (prov == null) {
            throw new InventarioException("Debe indicar los datos del proveedor");
        }
        limitar(prov.getCodigo(), 10,"El código del proveedor");
        if (!prov.getCodigo().matches("PRV-[0-9]{3}")) {
            throw new InventarioException("Código inválido: debe ser PRV- seguido de 3 números (ej. PRV-004)");
        }
        limitar(prov.getNombre(), 80,"El nombre del proveedor");
        exigirSoloLetras(prov.getNombre(), "El nombre del proveedor");
        limitar(prov.getTelefono(), 20,"El teléfono");
        if (prov.getTelefono() != null && !prov.getTelefono().matches("[0-9]+")) {
            throw new InventarioException("El teléfono solo puede tener números");
        }
        limitar(prov.getDireccion(), 120,"La dirección");
        try {
            if (proveedorDAO.buscarPorCodigo(prov.getCodigo()) != null) {
                throw new InventarioException("Ya existe un proveedor con el código " + prov.getCodigo());
            }
            proveedorDAO.insertar(prov);
        } catch (SQLException e) {
            throw new InventarioException("No se pudo registrar el proveedor. Intente de nuevo", e);
        }
    }

    public Producto buscarProducto(String codigo) {
        if (codigo == null) {
            return null;
        }
        return lista.buscar(normalizarCodigo(codigo));
    }

    public String[] caminoDeBusqueda(String codigo) {
        return lista.caminoDeBusqueda(normalizarCodigo(codigo));
    }

    public Producto[] listarBajoMinimo() { 
        return lista.listarBajoMinimo(); 
    }
    public double valorInventarioCosto() { 
        return lista.valorInventarioCosto(); 
    }
    public double valorInventarioVenta() { 
        return lista.valorInventarioVenta(); 
    }

    public Producto[] listarPorCategoria(String categoria){
        return lista.listarPorCategoria(categoria);
    }

    public MovimientoInvt[] historial(String codigo) throws InventarioException {
        try {
            return movimientoDAO.historialDeProducto(normalizarCodigo(codigo));
        } catch (SQLException e) {
            throw new InventarioException("No se pudo consultar el historial. Intente de nuevo", e);
        }
    }

    public Usuario[] listarUsuarios() throws InventarioException {
        try {
            return usuarioDAO.listarTodos();
        } catch (SQLException e) {
            throw new InventarioException("No se pudo conectar con la base de datos. "
                    + "Revise el archivo config/bd.config y que PostgreSQL esté en marcha", e);
        }
    }

    public Proveedor[] listarProveedores() throws InventarioException {
        try {
            return proveedorDAO.listarTodos();
        } catch (SQLException e) {
            throw new InventarioException("No se pudo consultar los proveedores. Intente de nuevo", e);
        }
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }

    private Producto localizar(String codigo) throws InventarioException {
        String c = normalizarCodigo(codigo);
        Producto p = lista.buscar(c);
        if (p == null) {
            throw new InventarioException("No existe un producto con el código "+c);
        }
        return p;
    }

    private MovimientoInvt crearMovimiento(String codigo, TipoMovimiento tipo, int cantidad, Usuario usuario,
    String codigoProveedor, String observacion) throws InventarioException {
        if (usuario == null) {
            throw new InventarioException("Debe iniciar sesión con un usuario");
        }
        limitar(observacion, 200, "La observación");
        try {
            return new MovimientoInvt(codigo, tipo, cantidad, usuario.getId(), codigoProveedor, observacion);
        } catch (IllegalArgumentException e) {
            throw new InventarioException(e.getMessage());
        }
    }

    private void aplicarEnMemoria(Producto p, MovimientoInvt m) {
        lista.actualizarExistencia(p.getCodigo(), m.efectoEnExistencia());
        pendientes.push(m);
    }

    private void limitar(String valor, int maximo, String campo) throws InventarioException {
        if (valor != null && valor.length() > maximo) {
            throw new InventarioException(campo + " no puede tener más de " + maximo + " caracteres");
        }
    }

    private void exigirSoloLetras(String valor, String campo) throws InventarioException {
        if (valor != null && !valor.matches("[\\p{L} ]+")) {
            throw new InventarioException(campo + " solo puede tener letras y espacios");
        }
    }

    private boolean categoriaValida(String categoria) {
        for (int i= 0;i<CATEGORIAS.length;i++) {
            if (CATEGORIAS[i].equals(categoria)) {
                return true;
            }
        }
        return false;
    }

    private String categoriasTexto() {
        String texto = "";
        for (int i =0;i< CATEGORIAS.length;i++) {
            texto += (i == 0 ? "" : ", ") +CATEGORIAS[i];
        }
        return texto;
    }
}
