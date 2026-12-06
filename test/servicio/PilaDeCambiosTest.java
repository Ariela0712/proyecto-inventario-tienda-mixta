package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Rol;
import modelo.TipoMovimiento;
import modelo.Usuario;

class PilaDeCambiosTest {

    private ListaProductos lista;
    private InventarioService servicio;
    private Usuario dependiente;
    private Usuario dueno;
    private Producto audifonos;
    private Producto jabon;

    @BeforeEach
    void preparar() {
        lista = new ListaProductos();
        servicio = new InventarioService(lista);
        dependiente = new Usuario(3, "dependiente", Seguridad.resumenSHA256("venta123"), Rol.DEPENDIENTE);
        dueno = new Usuario(1, "dueno", Seguridad.resumenSHA256("dueno123"), Rol.DUENO);
        audifonos = new Producto("ELE-010", "Audífonos", "ELECTRONICA", "unidad", 800, 1200, 3, 5);
        jabon = new Producto("ASE-004", "Jabón de baño", "ASEO", "unidad", 40, 60, 6, 10);
        lista.insertarOrdenado(audifonos);
        lista.insertarOrdenado(jabon);
    }

    @Test
    void sinCambios_deshacerDaError() {
        assertFalse(servicio.hayCambiosPendientes());
        assertNull(servicio.ultimoCambio());
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.deshacerUltimoCambio());
        assertEquals("No hay cambios para deshacer", e.getMessage());
    }

    @Test
    void sinCambios_guardarNoHaceNada() throws Exception {
        assertEquals(0, servicio.guardarCambios());
    }

    @Test
    void dosVentasYUnDeshacer_revierteSoloLaUltima() throws Exception {
        servicio.registrarVenta("ELE-010", 1, dependiente);
        servicio.registrarVenta("ASE-004", 4, dependiente);
        assertEquals(2, servicio.cantidadCambiosPendientes());

        MovimientoInvt deshecho = servicio.deshacerUltimoCambio();
        assertEquals("ASE-004", deshecho.getCodigoProducto());   // LIFO: el último registrado
        assertEquals(6, jabon.getExistencia());
        assertEquals(2, audifonos.getExistencia());
        assertEquals(1, servicio.cantidadCambiosPendientes());
        assertEquals("ELE-010", servicio.ultimoCambio().getCodigoProducto());
    }

    @Test
    void ajusteNegativoYDeshacer() throws Exception {
        servicio.registrarAjuste("ASE-004", -2, dueno, "Merma");
        assertEquals(4, jabon.getExistencia());
        assertEquals(TipoMovimiento.AJUSTE, servicio.ultimoCambio().getTipo());
        servicio.deshacerUltimoCambio();
        assertEquals(6, jabon.getExistencia());
    }

    @Test
    void descartarCambios_dejaLaMemoriaComoAlPrincipio() throws Exception {
        servicio.registrarVenta("ELE-010", 2, dependiente);
        servicio.registrarAjuste("ASE-004", 5, dueno, "Conteo");
        servicio.registrarVenta("ASE-004", 3, dependiente);
        servicio.descartarCambios();
        assertEquals(3, audifonos.getExistencia());
        assertEquals(6, jabon.getExistencia());
        assertFalse(servicio.hayCambiosPendientes());
    }

    @Test
    void descontinuarConCambiosPendientesSeRechaza() throws Exception {
        servicio.registrarVenta("ELE-010", 1, dependiente);
        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.descontinuarProducto("ASE-004"));
        assertEquals("Guarde o deshaga los cambios pendientes antes de descontinuar un producto", e.getMessage());
        assertNotNull(lista.buscar("ASE-004"));
    }

    @Test
    void ventaRechazadaNoSeApila() {
        assertThrows(InventarioException.class, () -> servicio.registrarVenta("ELE-010", 9, dependiente));
        assertFalse(servicio.hayCambiosPendientes());
        assertEquals(3, audifonos.getExistencia());
    }

    @Test
    void efectoEnExistenciaSegunElTipo() {
        assertEquals(-2, new MovimientoInvt("X", TipoMovimiento.SALIDA, 2, 1, null, null).efectoEnExistencia());
        assertEquals(24, new MovimientoInvt("X", TipoMovimiento.ENTRADA, 24, 1, "PRV-001", null).efectoEnExistencia());
        assertEquals(-3, new MovimientoInvt("X", TipoMovimiento.AJUSTE, -3, 1, null, null).efectoEnExistencia());
    }
}
