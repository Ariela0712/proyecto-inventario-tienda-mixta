package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;

import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Rol;
import modelo.TipoProveedor;
import modelo.Usuario;
import servicio.InventarioException;
import servicio.InventarioService;

public class VentanaPrincipal extends JFrame {

    private interface Accion {
        void ejecutar() throws InventarioException;
    }

    private static final int PASO_ANIMACION_MS = 600;
    private static final String PIE_PENDIENTE = "\n\nPendiente de guardar (use «Guardar cambios» o «Deshacer último cambio»).";

    private final InventarioService servicio;
    private final Usuario usuario;
    private final Usuario[] usuarios;
    private final PanelLista panel;
    private final JTextField campoBusqueda = new JTextField(12);
    private final JButton botonBuscar = new JButton("Buscar");
    private final JLabel estado = new JLabel(" ");
    private Timer animacion;

    public VentanaPrincipal(InventarioService servicio, Usuario usuario, Usuario[] usuarios) {
        super("Tienda mixta - Control de inventario");
        this.servicio = servicio;
        this.usuario = usuario;
        this.usuarios = usuarios;
        this.panel = new PanelLista(servicio.getLista());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (confirmarCambiosPendientes()) {
                    dispose();
                    System.exit(0);
                }
            }
        });

        JLabel quien = new JLabel("Usuario: " + usuario.getNombreUsuario()
                + " (" + Textos.rol(usuario.getRol()) + ")");
        quien.setFont(quien.getFont().deriveFont(java.awt.Font.BOLD));
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        busqueda.add(new JLabel("Buscar producto por código:"));
        busqueda.add(campoBusqueda);
        busqueda.add(botonBuscar);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        arriba.add(quien, BorderLayout.WEST);
        arriba.add(busqueda, BorderLayout.EAST);

        botonBuscar.addActionListener(e -> buscar());
        campoBusqueda.addActionListener(e -> buscar());

        JPanel botones = new JPanel(new GridLayout(0, 1, 6, 6));
        agregarBotonesDelRol(botones);
        botones.add(boton("Deshacer último cambio", this::deshacer));
        botones.add(boton("Guardar cambios", this::guardarCambios));
        JButton salir = boton("Cerrar sesión", this::cerrarSesion);
        botones.add(salir);
        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));
        derecha.add(botones, BorderLayout.NORTH);

        estado.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        setLayout(new BorderLayout());
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(panel), BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);
        add(estado, BorderLayout.SOUTH);

        actualizarEstado("");
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    private JButton boton(String texto, Runnable accion) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> accion.run());
        return b;
    }

    private void agregarBotonesDelRol(JPanel botones) {
        Rol rol = usuario.getRol();
        if (rol == Rol.DEPENDIENTE) {
            botones.add(boton("Registrar venta", this::registrarVenta));
        }
        if (rol == Rol.ALMACENERO) {
            botones.add(boton("Registrar entrada", this::registrarEntrada));
        }
        if (rol == Rol.DUENO) {
            botones.add(boton("Registrar producto", this::registrarProducto));
            botones.add(boton("Modificar precios", this::modificarPrecios));
            botones.add(boton("Modificar stock mínimo", this::modificarStockMinimo));
            botones.add(boton("Registrar ajuste", this::registrarAjuste));
            botones.add(boton("Descontinuar producto", this::descontinuar));
            botones.add(boton("Registrar proveedor", this::registrarProveedor));
            botones.add(boton("Reportes", this::abrirReportes));
        }
    }

    private void buscar() {
        if (animacion != null) {
            animacion.stop();
        }
        String texto = campoBusqueda.getText().trim();
        panel.limpiarResaltado();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escriba el código del producto que desea buscar",
                    "Dato incompleto", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] camino = servicio.caminoDeBusqueda(texto);
        if (camino.length == 0) {
            actualizarEstado("La lista está vacía: no existe un producto con el código "+texto);
            return;
        }
        botonBuscar.setEnabled(false);
        actualizarEstado("Buscando " + texto + "...");
        final int[] paso = {0};
        animacion = new Timer(PASO_ANIMACION_MS, null);
        animacion.addActionListener(e -> {
            String codigo = camino[paso[0]];
            boolean ultimo = paso[0] == camino.length - 1;
            if (!ultimo) {
                panel.mostrarVisita(codigo);
            } else {
                animacion.stop();
                botonBuscar.setEnabled(true);
                if (codigo.equals(texto)) {
                    panel.mostrarEncontrado(codigo);
                    panel.setSeleccionado(codigo);
                    Producto p = servicio.buscarProducto(codigo);
                    actualizarEstado("Encontrado: " + p.getCodigo() + " - " + p.getNombre()
                    + " | Existencia: " + p.getExistencia() + " | Stock mínimo: "+p.getStockMinimo()
                    + " | Precio de venta: " + Textos.dinero(p.getPrecioVenta())
                    + (p.estaBajoMinimo() ? " | POR DEBAJO DEL MÍNIMO" : ""));
                } else {
                    panel.mostrarNoExiste(codigo);
                    actualizarEstado("No existe un producto con el código " + texto);
                }
            }
            paso[0]++;
        });
        animacion.setInitialDelay(200);
        animacion.start();
    }

    private void registrarVenta() {
        JTextField codigo = new JTextField(codigoSeleccionado());
        JTextField cantidad = new JTextField();
        if (!pedir("Registrar venta", new String[] {"Código del producto:", "Cantidad vendida:"},
            new JComponent[] {codigo, cantidad})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            int cant = entero(cantidad.getText(), "La cantidad debe ser un número entero mayor que cero");
            Producto p = servicio.registrarVenta(codigo.getText(), cant, usuario);
            terminarOperacion(p);
            int antes = p.getExistencia() + cant;
            String msg = "Venta registrada: " + cant + " unidad(es) de "+ p.getCodigo()+" - "+p.getNombre()
            + ".\nExistencia actual: " + p.getExistencia();
            if (p.estaBajoMinimo()) {
                boolean yaEstaba = antes < p.getStockMinimo();
                msg += "\n\nAtención: el producto " + (yaEstaba ? "sigue" : "quedó")
                + " por debajo del stock mínimo (" + p.getStockMinimo() + "). Conviene reponerlo.";
            }
            info("Venta registrada (pendiente de guardar)", msg + PIE_PENDIENTE);
        });
    }

    private void registrarEntrada() {
        Proveedor[] proveedores;
        try {
            proveedores = servicio.listarProveedores();
        } catch (InventarioException e){
            error(e.getMessage());
            return;
        }
        if (proveedores.length == 0) {
            error("No hay proveedores registrados. El dueño debe registrar uno antes de anotar una entrada");
            return;
        }
        JTextField codigo = new JTextField(codigoSeleccionado());
        JComboBox<Proveedor> combo = new JComboBox<>(proveedores);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Proveedor) {
                    setText(((Proveedor) v).getCodigo()+" - "+((Proveedor) v).getNombre());
                }
                return this;
            }
        });
        JTextField cantidad = new JTextField();
        JTextField observacion = new JTextField();
        if (!pedir("Registrar entrada de mercancía",
        new String[] {"Código del producto:", "Proveedor:", "Cantidad recibida:", "Observación (opcional):"},
        new JComponent[] {codigo, combo, cantidad, observacion})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            int cant = entero(cantidad.getText(), "La cantidad debe ser un número entero mayor que cero");
            Proveedor prov = (Proveedor) combo.getSelectedItem();
            Producto p = servicio.registrarEntrada(codigo.getText(), prov.getCodigo(), cant, usuario,
                    textoOpcional(observacion.getText()));
            terminarOperacion(p);
            info("Entrada registrada (pendiente de guardar)","Entrada de "+cant+" unidad(es) de "
            +p.getCodigo() + " - " + p.getNombre() + " del proveedor " + prov.getNombre()
            +".\nExistencia actual: " + p.getExistencia() + PIE_PENDIENTE);
        });
    }

    private void registrarAjuste() {
        JTextField codigo = new JTextField(codigoSeleccionado());
        JTextField cantidad = new JTextField();
        JTextField observacion = new JTextField();
        if (!pedir("Registrar ajuste de existencia",
        new String[] {"Código del producto:", "Cantidad (+ suma, - resta):", "Motivo del ajuste:"},
        new JComponent[] {codigo, cantidad, observacion})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            int cant = entero(cantidad.getText(), "La cantidad debe ser un número entero distinto de cero");
            Producto p = servicio.registrarAjuste(codigo.getText(), cant, usuario, textoOpcional(observacion.getText()));
            terminarOperacion(p);
            info("Ajuste registrado (pendiente de guardar)", "Ajuste de " + cant + " en " + p.getCodigo()
            + " - " + p.getNombre() + ".\nExistencia actual: " + p.getExistencia() + PIE_PENDIENTE);
        });
    }

    private void registrarProducto() {
        JTextField codigo = new JTextField();
        JTextField nombre = new JTextField();
        JComboBox<String> categoria = new JComboBox<>(InventarioService.CATEGORIAS);
        JTextField unidad = new JTextField("unidad");
        JTextField costo = new JTextField();
        JTextField venta = new JTextField();
        JTextField minimo = new JTextField("0");
        if (!pedir("Registrar producto",
                new String[] {"Código (ej. ASE-004):", "Nombre:", "Categoría:", "Unidad de medida:","Precio de costo (CUP):", "Precio de venta (CUP):", "Stock mínimo:"},
                new JComponent[] {codigo, nombre, categoria, unidad, costo, venta, minimo})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            double c = decimal(costo.getText(), "El precio de costo debe ser un número válido");
            double v = decimal(venta.getText(), "El precio de venta debe ser un número válido");
            int mi = entero(minimo.getText(), "El stock mínimo debe ser un número entero no negativo");
            Producto p = new Producto(codigo.getText().trim().toUpperCase(), nombre.getText(),
                    (String) categoria.getSelectedItem(), unidad.getText(), c, v, 0, mi);
            servicio.registrarProducto(p);
            terminarOperacion(p);
            info("Producto registrado", "Se registró "+p.getCodigo()+" - "+p.getNombre()
            +" con existencia 0.\nPara darle existencia, el almacenero debe registrar "+"una entrada de mercancía.");
        });
    }

    private void modificarPrecios() {
        JTextField codigo = new JTextField(codigoSeleccionado());
        Producto actual = servicio.buscarProducto(codigo.getText());
        JTextField costo = new JTextField(actual == null ? "" : String.valueOf(actual.getPrecioCosto()));
        JTextField venta = new JTextField(actual == null ? "" : String.valueOf(actual.getPrecioVenta()));
        if (!pedir("Modificar precios",new String[] {"Código del producto:","Nuevo precio de costo (CUP):","Nuevo precio de venta (CUP):"},
        new JComponent[] {codigo, costo, venta})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            double c = decimal(costo.getText(), "El precio de costo debe ser un número válido");
            double v = decimal(venta.getText(), "El precio de venta debe ser un número válido");
            servicio.modificarPrecios(codigo.getText(), c, v);
            Producto p = servicio.buscarProducto(codigo.getText());
            terminarOperacion(p);
            info("Precios modificados", "Nuevos precios de "+p.getCodigo()+": costo "
                    + Textos.dinero(c) + ", venta " + Textos.dinero(v) + ".");
        });
    }

    private void modificarStockMinimo() {
        JTextField codigo = new JTextField(codigoSeleccionado());
        JTextField minimo = new JTextField();
        if (!pedir("Modificar stock mínimo",
        new String[] {"Código del producto:", "Nuevo stock mínimo:"},
                new JComponent[] {codigo, minimo})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            int mi = entero(minimo.getText(), "El stock mínimo debe ser un número entero no negativo");
            servicio.modificarStockMinimo(codigo.getText(), mi);
            Producto p = servicio.buscarProducto(codigo.getText());
            terminarOperacion(p);
            info("Stock mínimo modificado", "El stock mínimo de " + p.getCodigo() + " ahora es " + mi + ".");
        });
    }

    private void descontinuar() {
        JTextField codigo = new JTextField(codigoSeleccionado());
        if (!pedir("Descontinuar producto", new String[] {"Código del producto:"}, new JComponent[] {codigo})) {
            return;
        }
        ejecutar(() -> {
            exigirCodigo(codigo.getText());
            Producto p = servicio.buscarProducto(codigo.getText());
            if (p == null) {
                throw new InventarioException("No existe un producto con el código " + codigo.getText().trim());
            }
            int r = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que desea descontinuar " + p.getCodigo() + " - " + p.getNombre() + "?\n"
                            + "Dejará de aparecer en la lista.",
                    "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
            boolean eliminado = servicio.descontinuarProducto(p.getCodigo());
            terminarOperacion(null);
            info("Producto descontinuado", eliminado? "El producto no tenía movimientos y se eliminó por completo."
            : "El producto tiene movimientos: queda marcado como descontinuado en la base de datos.");
        });
    }

    private void registrarProveedor() {
        JTextField codigo = new JTextField();
        JTextField nombre = new JTextField();
        JTextField telefono = new JTextField();
        JTextField direccion = new JTextField();
        JComboBox<TipoProveedor> tipo = new JComboBox<>(TipoProveedor.values());
        tipo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof TipoProveedor) {
                    setText(Textos.tipoProveedor((TipoProveedor) v));
                }
                return this;
            }
        });
        if (!pedir("Registrar proveedor",
                new String[] {"Código (ej. PRV-004):", "Nombre o razón social:", "Teléfono:", "Dirección:", "Tipo:"},
                new JComponent[] {codigo, nombre, telefono, direccion, tipo})) {
            return;
        }
        ejecutar(() -> {
            Proveedor p = new Proveedor(codigo.getText().trim().toUpperCase(), nombre.getText(), textoOpcional(telefono.getText()),
                    textoOpcional(direccion.getText()), (TipoProveedor) tipo.getSelectedItem());
            servicio.registrarProveedor(p);
            info("Proveedor registrado", "Se registró " + p.getCodigo() + " - " + p.getNombre() + ".");
        });
    }

    private void abrirReportes() {
        new DialogoReportes(this, servicio, usuarios).setVisible(true);
    }

    private void deshacer() {
        ejecutar(() -> {
            MovimientoInvt m = servicio.deshacerUltimoCambio();
            terminarOperacion(servicio.buscarProducto(m.getCodigoProducto()));
            info("Cambio deshecho", "Se deshizo: " + m.descripcion() + ".");
        });
    }

    private void guardarCambios() {
        ejecutar(() -> {
            int n = servicio.guardarCambios();
            actualizarEstado("");
            info("Guardar cambios", n == 0 ? "No hay cambios pendientes de guardar."
                    : "Se guardaron " + n + " cambio(s) en la base de datos.");
        });
    }

    private boolean confirmarCambiosPendientes() {
        if (!servicio.hayCambiosPendientes()) {
            return true;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Hay " + servicio.cantidadCambiosPendientes() + " cambio(s) sin guardar. ¿Desea guardarlos?",
                "Cambios sin guardar", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        try {
            if (r == JOptionPane.YES_OPTION) {
                servicio.guardarCambios();
                return true;
            }
            if (r == JOptionPane.NO_OPTION) {
                servicio.descartarCambios();
                return true;
            }
        } catch (InventarioException e) {
            error(e.getMessage());
        }
        return false;
    }

    private void cerrarSesion() {
        if (!confirmarCambiosPendientes()) {
            return;
        }
        if (animacion != null) {
            animacion.stop();
        }
        new VentanaRol(servicio, usuarios).setVisible(true);
        dispose();
    }

    private void terminarOperacion(Producto p) {
        if (animacion != null) {
            animacion.stop();
            botonBuscar.setEnabled(true);
        }
        panel.limpiarResaltado();
        panel.refrescar();
        if (p != null) {
            panel.mostrarEncontrado(p.getCodigo());
            panel.setSeleccionado(p.getCodigo());
        }
        actualizarEstado("");
    }

    private void actualizarEstado(String mensaje) {
        String base = "Productos en la lista: " + servicio.getLista().size()
                + " | Por debajo del mínimo: " + servicio.listarBajoMinimo().length
                + " | Cambios sin guardar: " + servicio.cantidadCambiosPendientes();
        estado.setText(mensaje.isEmpty() ? base : mensaje + "   (" + base + ")");
    }

    private String codigoSeleccionado() {
        return panel.getSeleccionado() == null ? "" : panel.getSeleccionado();
    }

    private void ejecutar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (InventarioException e) {
            error(e.getMessage());
        } catch (IllegalArgumentException e) {
            error(e.getMessage());
        }
    }

    private boolean pedir(String titulo, String[] etiquetas, JComponent[] campos) {
        JPanel p = new JPanel(new GridLayout(etiquetas.length, 2, 8, 8));
        for (int i=0;i<etiquetas.length;i++) {
            p.add(new JLabel(etiquetas[i]));
            p.add(campos[i]);
        }
        return JOptionPane.showConfirmDialog(this, p, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private void exigirCodigo(String codigo) throws InventarioException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new InventarioException("Debe indicar el código del producto");
        }
    }

    private int entero(String texto, String mensaje) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private double decimal(String texto, String mensaje) {
        try {
            double v = Double.parseDouble(texto.trim().replace(',', '.'));
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new IllegalArgumentException(mensaje);
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private String textoOpcional(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar la operación",
                JOptionPane.ERROR_MESSAGE);
    }

    private void info(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}
