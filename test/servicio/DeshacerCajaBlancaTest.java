package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.MovimientoInvt;

/** Caja blanca: caminos básicos de InventarioService.deshacerUltimoCambio(). */
class DeshacerCajaBlancaTest {

    private ListaProductos lista;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        lista = DatosDePrueba.lista();
        servicio = new InventarioService(lista);
    }

    @Test
    void camino1() { // pila de cambios vacía
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.deshacerUltimoCambio());
        assertEquals("No hay cambios para deshacer", e.getMessage());
    }

    @Test
    void camino2() throws Exception { // pila con una venta
        servicio.registrarVenta("ELE-003", 2, DatosDePrueba.DEPENDIENTE);
        MovimientoInvt m = servicio.deshacerUltimoCambio();
        assertEquals("SALIDA de 2 de ELE-003", m.descripcion());
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
        assertFalse(servicio.hayCambiosPendientes());
    }
}
