package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.Estado;
import modelo.Producto;

/** Caja blanca: caminos básicos de InventarioService.registrarVenta(String, int, Usuario). */
class RegistrarVentaCajaBlancaTest {

    private ListaProductos lista;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        lista = DatosDePrueba.lista();
        servicio = new InventarioService(lista);
    }

    private String error(String codigo, int cantidad) {
        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.registrarVenta(codigo, cantidad, DatosDePrueba.DEPENDIENTE));
        assertEquals(0, servicio.cantidadCambiosPendientes());
        return e.getMessage();
    }

    @Test
    void camino1() throws Exception { // venta válida
        Producto p = servicio.registrarVenta("ELE-003", 2, DatosDePrueba.DEPENDIENTE);
        assertEquals(10, p.getExistencia());
        assertEquals(1, servicio.cantidadCambiosPendientes());
    }

    @Test
    void camino2() { // el producto no existe
        assertEquals("No existe un producto con el código ELE-999", error("ELE-999", 1));
    }

    @Test
    void camino3() { // el producto está descontinuado
        lista.buscar("ELE-010").setEstado(Estado.DESCONTINUADO);
        assertEquals("El producto está descontinuado y no se puede vender", error("ELE-010", 1));
    }

    @Test
    void camino4() { // cantidad no mayor que cero
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", 0));
    }

    @Test
    void camino5() { // cantidad mayor que la existencia
        assertEquals("Existencia insuficiente: hay 12 unidades disponibles", error("ELE-003", 13));
    }
}
