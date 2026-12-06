package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.MovimientoInvt;

/** Casos de prueba de caja negra de la sección «Deshacer último cambio». */
class CasosPruebaDeshacerCambioTest {

    private ListaProductos lista;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        lista = DatosDePrueba.lista();
        servicio = new InventarioService(lista);
    }

    @Test
    void cp1DeshacerVenta() throws Exception {
        servicio.registrarVenta("ELE-003", 2, DatosDePrueba.DEPENDIENTE);
        assertEquals(10, lista.buscar("ELE-003").getExistencia());
        MovimientoInvt m = servicio.deshacerUltimoCambio();
        assertEquals("Se deshizo: SALIDA de 2 de ELE-003.", "Se deshizo: " + m.descripcion() + ".");
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
        assertEquals(0, servicio.cantidadCambiosPendientes());
    }

    @Test
    void cp2SoloSeDeshaceLaUltima() throws Exception {
        servicio.registrarVenta("ELE-003", 2, DatosDePrueba.DEPENDIENTE);
        servicio.registrarVenta("DEP-005", 1, DatosDePrueba.DEPENDIENTE);
        MovimientoInvt m = servicio.deshacerUltimoCambio();
        assertEquals("SALIDA de 1 de DEP-005", m.descripcion());
        assertEquals(4, lista.buscar("DEP-005").getExistencia());
        assertEquals(10, lista.buscar("ELE-003").getExistencia());
        assertEquals(1, servicio.cantidadCambiosPendientes());
    }

    @Test
    void cp3SinVentasPendientes() {
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.deshacerUltimoCambio());
        assertEquals("No hay cambios para deshacer", e.getMessage());
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
    }
}
