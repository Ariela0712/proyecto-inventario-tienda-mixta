package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.Estado;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Rol;
import modelo.TipoProveedor;
import modelo.Usuario;

class RegistrarVentaTest {

    private ListaProductos lista;
    private InventarioService servicio;
    private Usuario dependiente;

    @BeforeEach
    void preparar() {
        lista = new ListaProductos();
        servicio = new InventarioService(lista);
        dependiente = new Usuario(3, "dependiente", Seguridad.resumenSHA256("venta123"), Rol.DEPENDIENTE);
    }

    private Producto agregar(String codigo, int existencia, int minimo) {
        Producto p = new Producto(codigo, "Producto " + codigo, "ELECTRONICA", "unidad", 10, 15, existencia, minimo);
        lista.insertarOrdenado(p);
        return p;
    }

    private String mensajeDeVenta(String codigo, int cantidad, Usuario usuario) {
        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.registrarVenta(codigo, cantidad, usuario));
        return e.getMessage();
    }

    // CP-01: estructura vacía
    @Test
    void listaVacia_productoInexistente() {
        assertEquals("No existe un producto con el código ELE-010", mensajeDeVenta("ELE-010", 1, dependiente));
        assertTrue(lista.isEmpty());
    }

    // CP-02: un solo elemento, se vende otro código
    @Test
    void unElemento_codigoDistinto() {
        Producto p = agregar("ELE-010", 3, 5);
        assertEquals("No existe un producto con el código ASE-004", mensajeDeVenta("ASE-004", 1, dependiente));
        assertEquals(3, p.getExistencia());
    }

    // CP-03: cantidad cero
    @Test
    void unElemento_cantidadCero() {
        Producto p = agregar("ELE-010", 3, 5);
        assertEquals("La cantidad debe ser un número entero mayor que cero", mensajeDeVenta("ELE-010", 0, dependiente));
        assertEquals(3, p.getExistencia());
    }

    // CP-04: cantidad negativa
    @Test
    void unElemento_cantidadNegativa() {
        Producto p = agregar("ELE-010", 3, 5);
        assertEquals("La cantidad debe ser un número entero mayor que cero", mensajeDeVenta("ELE-010", -2, dependiente));
        assertEquals(3, p.getExistencia());
    }

    // CP-05: cantidad mayor que la existencia
    @Test
    void unElemento_cantidadMayorQueLaExistencia() {
        Producto p = agregar("ELE-010", 3, 5);
        assertEquals("Existencia insuficiente: hay 3 unidades disponibles", mensajeDeVenta("ELE-010", 4, dependiente));
        assertEquals(3, p.getExistencia());
    }

    // CP-06: código vacío
    @Test
    void codigoVacio() {
        agregar("ELE-010", 3, 5);
        assertEquals("No existe un producto con el código ", mensajeDeVenta("  ", 1, dependiente));
        assertEquals("No existe un producto con el código ", mensajeDeVenta(null, 1, dependiente));
    }

    // CP-07: producto descontinuado en la lista
    @Test
    void productoDescontinuado() {
        Producto p = agregar("ELE-010", 3, 5);
        p.setEstado(Estado.DESCONTINUADO);
        assertEquals("El producto está descontinuado y no se puede vender", mensajeDeVenta("ELE-010", 1, dependiente));
        assertEquals(3, p.getExistencia());
    }

    // CP-08: sin usuario
    @Test
    void sinUsuario() {
        Producto p = agregar("ELE-010", 3, 5);
        assertEquals("Debe iniciar sesión con un usuario", mensajeDeVenta("ELE-010", 1, null));
        assertEquals(3, p.getExistencia());
    }

    @Test
    void registrarProductoConCodigoDemasiadoLargo() {
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProducto(
                new Producto("ZZZ-ENTRADA", "Prueba", "ASEO", "unidad", 10, 15, 0, 1)));
        assertEquals("El código no puede tener más de 10 caracteres", e.getMessage());
        assertTrue(lista.isEmpty());
    }

    @Test
    void codigoEnMinusculasEncuentraElProducto() throws Exception {
        Producto p = agregar("ELE-010", 3, 5);
        assertSame(p, servicio.registrarVenta("  ele-010 ", 1, dependiente));
        assertEquals(2, p.getExistencia());
        assertSame(p, servicio.buscarProducto("ele-010"));
    }

    // El código debe ser 3 letras, un guion y números (ej. ASE-004); si no, se rechaza sin llegar a la BD
    @Test
    void registrarProductoConCodigoDeFormatoInvalido() {
        String[] invalidos = {"ASDFGH", "AS-004", "ASEO-04", "ASE004", "ASE-", "ASE-0A4", "ase-004",
                "ASE-4", "ASE-04", "ASE-0004"};
        for (String codigo : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProducto(
                    new Producto(codigo, "Prueba", "ASEO", "unidad", 10, 15, 0, 1)), codigo);
            assertTrue(e.getMessage().startsWith("Código inválido"), codigo);
        }
        assertTrue(lista.isEmpty());
    }

    @Test
    void registrarProductoConNombreInvalido() {
        String[] invalidos = {"Aceite 1L", "Jabón (grande)", "Cargador USB-C", "Arroz!"};
        for (String nombre : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProducto(
                    new Producto("ASE-100", nombre, "ASEO", "unidad", 10, 15, 0, 1)), nombre);
            assertEquals("El nombre del producto solo puede tener letras y espacios", e.getMessage());
        }
        assertTrue(lista.isEmpty());
    }

    @Test
    void registrarProductoConUnidadInvalida() {
        String[] invalidos = {"1kg", "kg.", "unidad-2", "lb/oz"};
        for (String unidad : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProducto(
                    new Producto("ASE-100", "Prueba", "ASEO", unidad, 10, 15, 0, 1)), unidad);
            assertEquals("La unidad de medida solo puede tener letras y espacios", e.getMessage());
        }
        assertTrue(lista.isEmpty());
    }

    @Test
    void registrarProductoConExistenciaInicialSeRechaza() {
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProducto(
                new Producto("ASE-100", "Prueba", "ASEO", "unidad", 10, 15, 20, 1)));
        assertEquals("Un producto nuevo empieza con existencia 0: "
                + "las unidades se registran después con una entrada de mercancía", e.getMessage());
        assertTrue(lista.isEmpty());
    }

    @Test
    void registrarProveedorConNombreInvalido() {
        String[] invalidos = {"Mipyme 2000", "Pérez & Hijos", "La Vega S.A."};
        for (String nombre : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProveedor(
                    new Proveedor("PRV-100", nombre, null, null, TipoProveedor.MIPYME)), nombre);
            assertEquals("El nombre del proveedor solo puede tener letras y espacios", e.getMessage());
        }
    }

    // El código del proveedor debe ser PRV- seguido de números (ej. PRV-004)
    @Test
    void registrarProveedorConCodigoDeFormatoInvalido() {
        String[] invalidos = {"ASDFGH", "PRV004", "PRV-", "PRV-0A4", "ELE-001", "prv-004", "PR-004",
                "PRV-4", "PRV-04", "PRV-0004"};
        for (String codigo : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProveedor(
                    new Proveedor(codigo, "Mipyme Prueba", null, null, TipoProveedor.MIPYME)), codigo);
            assertTrue(e.getMessage().startsWith("Código inválido"), codigo);
        }
    }

    @Test
    void registrarProveedorConTelefonoInvalido() {
        String[] invalidos = {"52-000-001", "+5352000001", "52 000 001", "tel52000001"};
        for (String telefono : invalidos) {
            InventarioException e = assertThrows(InventarioException.class, () -> servicio.registrarProveedor(
                    new Proveedor("PRV-100", "Mipyme Prueba", telefono, null, TipoProveedor.MIPYME)), telefono);
            assertEquals("El teléfono solo puede tener números", e.getMessage());
        }
    }

    // CP-15: venta válida (sin BD): baja la existencia en memoria y deja 1 cambio pendiente
    @Test
    void ventaValida_quedaPendienteEnLaPila() throws Exception {
        Producto p = agregar("ELE-010", 3, 5);
        servicio.registrarVenta("ELE-010", 2, dependiente);
        assertEquals(1, p.getExistencia());
        assertTrue(p.estaBajoMinimo());
        assertEquals(1, servicio.cantidadCambiosPendientes());
        assertEquals("SALIDA de 2 de ELE-010", servicio.ultimoCambio().descripcion());
    }

    // CP-16: deshacer la venta restaura la existencia y vacía la pila
    @Test
    void deshacerVenta_restauraLaExistencia() throws Exception {
        Producto p = agregar("ELE-010", 3, 5);
        servicio.registrarVenta("ELE-010", 2, dependiente);
        servicio.deshacerUltimoCambio();
        assertEquals(3, p.getExistencia());
        assertFalse(servicio.hayCambiosPendientes());
    }

    // CP-17: las validaciones ven la existencia ya descontada por cambios pendientes
    @Test
    void segundaVentaSeValidaContraLaExistenciaPendiente() throws Exception {
        agregar("ELE-010", 3, 5);
        servicio.registrarVenta("ELE-010", 2, dependiente);
        assertEquals("Existencia insuficiente: hay 1 unidades disponibles", mensajeDeVenta("ELE-010", 2, dependiente));
        assertEquals(1, servicio.cantidadCambiosPendientes());
    }

    @Test
    void variosElementos_codigoInexistenteEntreOtros() {
        agregar("ASE-004", 6, 10);
        agregar("ELE-010", 3, 5);
        agregar("ROP-001", 20, 5);
        assertEquals("No existe un producto con el código ELE-011", mensajeDeVenta("ELE-011", 1, dependiente));
    }
}
