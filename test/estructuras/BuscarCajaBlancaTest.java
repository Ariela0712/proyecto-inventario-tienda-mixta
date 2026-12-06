package estructuras;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import modelo.Producto;

/** Caja blanca: caminos básicos de ListaProductos.buscar(Node, String). */
class BuscarCajaBlancaTest {

    private static Producto producto(String codigo) {
        return new Producto(codigo, "Producto " + codigo, "ASEO", "unidad", 10, 15, 5, 1);
    }

    @Test
    void camino1() { // lista vacía
        assertNull(new ListaProductos().buscar("ELE-003"));
    }

    @Test
    void camino2() { // el código está en el nodo visitado
        ListaProductos l = new ListaProductos();
        Producto p = producto("ELE-003");
        l.insertarOrdenado(p);
        assertSame(p, l.buscar("ELE-003"));
    }

    @Test
    void camino3() { // el nodo visitado es mayor: se detiene sin recorrer el resto
        ListaProductos l = new ListaProductos();
        l.insertarOrdenado(producto("ELE-003"));
        assertNull(l.buscar("ASE-004"));
    }

    @Test
    void camino4() { // el nodo visitado es menor: sigue con el siguiente
        ListaProductos l = new ListaProductos();
        l.insertarOrdenado(producto("ASE-004"));
        Producto p = producto("ELE-003");
        l.insertarOrdenado(p);
        assertSame(p, l.buscar("ELE-003"));
    }
}
