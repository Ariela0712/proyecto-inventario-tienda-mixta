package estructuras;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import modelo.Producto;

/** Caja blanca: caminos básicos de ListaProductos.actualizarExistencia(String, int). */
class ActualizarExistenciaCajaBlancaTest {

    @Test
    void camino1() { // el producto no está en la lista (lista vacía)
        ListaProductos l = new ListaProductos();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> l.actualizarExistencia("ELE-003", -2));
        assertEquals("No existe un producto con el código ELE-003", e.getMessage());
    }

    @Test
    void camino2() { // la existencia quedaría negativa
        ListaProductos l = new ListaProductos();
        Producto p = new Producto("ELE-003", "Cargador USB", "ELECTRONICA", "unidad", 350, 550, 12, 4);
        l.insertarOrdenado(p);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> l.actualizarExistencia("ELE-003", -13));
        assertEquals("Existencia insuficiente: hay 12 unidades disponibles", e.getMessage());
        assertEquals(12, p.getExistencia());
    }

    @Test
    void camino3() { // se actualiza la existencia
        ListaProductos l = new ListaProductos();
        Producto p = new Producto("ELE-003", "Cargador USB", "ELECTRONICA", "unidad", 350, 550, 12, 4);
        l.insertarOrdenado(p);
        l.actualizarExistencia("ELE-003", -2);
        assertEquals(10, p.getExistencia());
    }
}
