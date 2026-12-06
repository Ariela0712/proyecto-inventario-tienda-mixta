package servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import datos.ConexionBD;
import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Rol;
import modelo.TipoMovimiento;
import modelo.Usuario;

class EntradaEjemploBDTest {

    private static final String CODIGO = "ZZZ-902";

    private InventarioService servicio;
    private Usuario almacenero;
    private Proveedor laVega;

    @BeforeEach
    void preparar() throws Exception {
        try (Connection con = ConexionBD.obtener()) {
            assumeTrue(con != null);
        } catch (SQLException e) {
            assumeTrue(false, "No hay conexión con la base de datos: " + e.getMessage());
        }
        limpiar();
        servicio = new InventarioService();
        for (Usuario u : servicio.listarUsuarios()) {
            if (u.getRol() == Rol.ALMACENERO) {
                almacenero = u;
            }
        }
        for (Proveedor p : servicio.listarProveedores()) {
            if (p.getNombre().equals("Mipyme La Vega")) {
                laVega = p;
            }
        }
        assumeTrue(almacenero != null && laVega != null, "Faltan datos de prueba en la BD");
    }

    @AfterEach
    void borrarRastro() throws Exception {
        try {
            limpiar();
        } catch (SQLException e) {
            // sin conexión no hay nada que limpiar
        }
    }

    private void limpiar() throws SQLException {
        try (Connection con = ConexionBD.obtener()) {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM movimiento WHERE codigo = ?")) {
                ps.setString(1, CODIGO);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM producto WHERE codigo = ?")) {
                ps.setString(1, CODIGO);
                ps.executeUpdate();
            }
        }
    }

    // Un producto nuevo nace con existencia 0. Para preparar la prueba se le pone una existencia
    // previa directamente (en la BD y en memoria), sin movimientos, como si ya la tuviera de antes
    private void crearProductoConExistencia(int existencia) throws Exception {
        servicio.registrarProducto(new Producto(CODIGO, "Jabón de baño de prueba", "ASEO", "unidad", 10, 15, 0, 10));
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement("UPDATE producto SET existencia = ? WHERE codigo = ?")) {
            ps.setInt(1, existencia);
            ps.setString(2, CODIGO);
            ps.executeUpdate();
        }
        servicio.getLista().actualizarExistencia(CODIGO, existencia);
    }

    @Test
    void entradaDe24Unidades_suben_de6a30_yCreaMovimientoDeEntrada() throws Exception {
        crearProductoConExistencia(6);

        Producto p = servicio.registrarEntrada(CODIGO, laVega.getCodigo(), 24, almacenero, "Entrada de ejemplo");
        assertEquals(30, p.getExistencia());
        assertEquals(1, servicio.guardarCambios());

        assertEquals(30, p.getExistencia());
        MovimientoInvt[] historial = servicio.historial(CODIGO);
        assertEquals(1, historial.length);
        assertEquals(TipoMovimiento.ENTRADA, historial[0].getTipo());
        assertEquals(24, historial[0].getCantidad());
        assertEquals(laVega.getCodigo(), historial[0].getCodigoProveedor());
        assertEquals(almacenero.getId(), historial[0].getIdUsuario());

        // Al reabrir el programa la existencia sigue en 30 y ya no está bajo el mínimo
        Producto recargado = new InventarioService().buscarProducto(CODIGO);
        assertEquals(30, recargado.getExistencia());
        assertFalse(recargado.estaBajoMinimo());
    }

    @Test
    void entradaConProveedorNoRegistrado_seRechazaYNoCambiaNada() throws Exception {
        crearProductoConExistencia(6);

        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.registrarEntrada(CODIGO, "NO-EXISTE", 24, almacenero, null));

        assertEquals("El proveedor NO-EXISTE no está registrado", e.getMessage());
        assertEquals(6, servicio.buscarProducto(CODIGO).getExistencia());
        assertEquals(0, servicio.historial(CODIGO).length);
    }
}
