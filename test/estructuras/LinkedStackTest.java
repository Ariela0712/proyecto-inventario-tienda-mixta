package estructuras;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LinkedStackTest {

    private LinkedStack<String> pila;

    @BeforeEach
    void preparar() {
        pila = new LinkedStack<String>();
    }

    // Pila vacía 

    @Test
    void vacia_isEmptyYTamanoCero() {
        assertTrue(pila.isEmpty());
        assertEquals(0, pila.size());
    }

    @Test
    void vacia_topYPopDevuelvenNull() {
        assertNull(pila.top());
        assertNull(pila.pop());
        assertTrue(pila.isEmpty());
        assertEquals(0, pila.size());
    }

    // Un solo elemento 

    @Test
    void unElemento_topNoLoQuita() {
        pila.push("A");
        assertFalse(pila.isEmpty());
        assertEquals("A", pila.top());
        assertEquals("A", pila.top());
        assertEquals(1, pila.size());
    }

    @Test
    void unElemento_popLoQuitaYQuedaVacia() {
        pila.push("A");
        assertEquals("A", pila.pop());
        assertTrue(pila.isEmpty());
        assertEquals(0, pila.size());
        assertNull(pila.pop());
    }

    // Varios elementos

    @Test
    void varios_salenEnOrdenLIFO() {
        pila.push("Elemento 1");
        pila.push("Elemento 2");
        pila.push("Elemento 3");
        pila.push("Elemento 4");
        assertEquals(4, pila.size());
        assertEquals("Elemento 4", pila.pop());   
        assertEquals("Elemento 3", pila.top());   
        assertEquals(3, pila.size());
        assertEquals("Elemento 3", pila.pop());
        assertEquals("Elemento 2", pila.pop());
        assertEquals("Elemento 1", pila.pop());
        assertTrue(pila.isEmpty());
    }

    @Test
    void invertirConPilaAuxiliar() {
        pila.push("1");
        pila.push("2");
        pila.push("3");
        LinkedStack<String> aux = new LinkedStack<String>();
        while (!pila.isEmpty()) {
            aux.push(pila.pop());
        }
        assertEquals("1", aux.pop());
        assertEquals("2", aux.pop());
        assertEquals("3", aux.pop());
    }
}
