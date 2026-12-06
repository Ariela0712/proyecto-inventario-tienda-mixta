package servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import datos.ConexionBD;
import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Rol;
import modelo.TipoMovimiento;
import modelo.Usuario;


 //Hay que ejecutarlas desde la raíz del proyecto para que se encuentre config/bd.config.

class RegistrarVentaBDTest {

    private static final String CODIGO = "ZZZ-901";

    private InventarioService servicio;
    private Usuario dependiente;

    @BeforeEach
    void preparar() throws Exception {
        try (Connection con = ConexionBD.obtener()) {
            assumeTrue(con != null);
        } catch (SQLException e) {
            assumeTrue(false, "No hay conexión con la base de datos: " + e.getMessage());
        }
        limpiar();
        servicio = new InventarioService();
        Usuario[] usuarios = servicio.listarUsuarios();
        for (Usuario u : usuarios) {
            if (u.getRol() == Rol.DEPENDIENTE) {
                dependiente = u;
            }
        }
        assumeTrue(dependiente != null, "No hay un usuario dependiente en la BD");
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
    private void crearProducto(int existencia, int minimo) throws Exception {
        servicio.registrarProducto(new Producto(CODIGO, "Producto de prueba", "ELECTRONICA", "unidad",
                10, 15, 0, minimo));
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement("UPDATE producto SET existencia = ? WHERE codigo = ?")) {
            ps.setInt(1, existencia);
            ps.setString(2, CODIGO);
            ps.executeUpdate();
        }
        servicio.getLista().actualizarExistencia(CODIGO, existencia);
    }

    private int existenciaEnBD() throws SQLException {
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement("SELECT existencia FROM producto WHERE codigo = ?")) {
            ps.setString(1, CODIGO);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getInt(1);
            }
        }
    }

    // CP-09: venta válida; cambia la memoria, la BD y se crea el movimiento SALIDA
    @Test
    void ventaValida_actualizaMemoriaBDYMovimiento() throws Exception {
        crearProducto(10, 5);
        Producto p = servicio.registrarVenta(CODIGO, 3, dependiente);

        // Antes de guardar: cambia la memoria, pero la BD todavía no
        assertEquals(7, p.getExistencia());
        assertEquals(7, servicio.buscarProducto(CODIGO).getExistencia());
        assertEquals(10, existenciaEnBD());
        assertEquals(0, servicio.historial(CODIGO).length);

        assertEquals(1, servicio.guardarCambios());
        assertFalse(servicio.hayCambiosPendientes());
        assertEquals(7, existenciaEnBD());

        MovimientoInvt[] historial = servicio.historial(CODIGO);
        assertEquals(1, historial.length);
        assertEquals(TipoMovimiento.SALIDA, historial[0].getTipo());
        assertEquals(3, historial[0].getCantidad());
        assertEquals(dependiente.getId(), historial[0].getIdUsuario());
        assertNull(historial[0].getCodigoProveedor());
        assertTrue(historial[0].getNumero() > 0);
    }

    // CP-10: se vende toda la existencia; queda en cero (y bajo el mínimo)
    @Test
    void ventaDeTodaLaExistencia_quedaEnCero() throws Exception {
        crearProducto(4, 2);
        Producto p = servicio.registrarVenta(CODIGO, 4, dependiente);
        servicio.guardarCambios();
        assertEquals(0, p.getExistencia());
        assertEquals(0, existenciaEnBD());
        assertTrue(p.estaBajoMinimo());
    }

    // CP-11: caso del enunciado (existencia 3, mínimo 5, se venden 2)
    @Test
    void ejemploDelEnunciado_quedaEnUnoYApareceEnReposicion() throws Exception {
        crearProducto(3, 5);
        Producto p = servicio.registrarVenta(CODIGO, 2, dependiente);
        assertEquals(1, p.getExistencia());

        boolean enReposicion = false;
        for (Producto bajo : servicio.listarBajoMinimo()) {
            if (bajo.getCodigo().equals(CODIGO)) {
                enReposicion = true;
            }
        }
        assertTrue(enReposicion);
    }

    // CP-12: persistencia; un servicio nuevo (como reabrir el programa) recarga la existencia guardada
    @Test
    void persistencia_alReabrirSeConservaLaExistencia() throws Exception {
        crearProducto(3, 5);
        servicio.registrarVenta(CODIGO, 2, dependiente);
        servicio.guardarCambios();

        InventarioService reabierto = new InventarioService();
        Producto p = reabierto.buscarProducto(CODIGO);
        assertNotNull(p);
        assertEquals(1, p.getExistencia());
        assertTrue(p.estaBajoMinimo());
    }

    @Test
    void ventaRechazada_noDejaMovimientos() throws Exception {
        crearProducto(3, 5);
        assertThrows(InventarioException.class, () -> servicio.registrarVenta(CODIGO, 5, dependiente));
        assertEquals(3, existenciaEnBD());
        assertEquals(0, servicio.historial(CODIGO).length);
    }

    // CP-18: varios cambios se guardan juntos y en orden cronológico
    @Test
    void guardarVariosCambios_enOrdenCronologico() throws Exception {
        crearProducto(10, 2);
        servicio.registrarVenta(CODIGO, 1, dependiente);
        servicio.registrarVenta(CODIGO, 2, dependiente);
        servicio.registrarVenta(CODIGO, 3, dependiente);
        assertEquals(3, servicio.guardarCambios());
        assertEquals(4, existenciaEnBD());

        MovimientoInvt[] h = servicio.historial(CODIGO);
        assertEquals(3, h.length);
        assertEquals(1, h[0].getCantidad());
        assertEquals(2, h[1].getCantidad());
        assertEquals(3, h[2].getCantidad());
        assertTrue(h[0].getNumero() < h[1].getNumero() && h[1].getNumero() < h[2].getNumero());
    }

    // CP-19: una venta deshecha no llega a la base de datos
    @Test
    void ventaDeshecha_noLlegaALaBD() throws Exception {
        crearProducto(10, 2);
        servicio.registrarVenta(CODIGO, 1, dependiente);
        servicio.registrarVenta(CODIGO, 5, dependiente);
        servicio.deshacerUltimoCambio();
        assertEquals(1, servicio.guardarCambios());
        assertEquals(9, existenciaEnBD());
        assertEquals(1, servicio.historial(CODIGO).length);
    }

    // CP-20: si guardar falla, se hace rollback y los cambios siguen pendientes en su orden
    @Test
    void guardarFallido_losCambiosSiguenPendientes() throws Exception {
        crearProducto(10, 2);
        // Producto que solo existe en memoria: en la BD el UPDATE no encuentra fila y falla
        servicio.getLista().insertarOrdenado(new Producto("ZZZ-MEM", "Solo en memoria", "ASEO", "unidad",
                10, 15, 5, 1));
        servicio.registrarVenta(CODIGO, 1, dependiente);
        servicio.registrarVenta("ZZZ-MEM", 1, dependiente);

        assertThrows(InventarioException.class, () -> servicio.guardarCambios());
        assertEquals(2, servicio.cantidadCambiosPendientes());
        assertEquals("ZZZ-MEM", servicio.ultimoCambio().getCodigoProducto());
        assertEquals(10, existenciaEnBD());                  // rollback: la primera tampoco se guardó
        assertEquals(0, servicio.historial(CODIGO).length);
    }
}
