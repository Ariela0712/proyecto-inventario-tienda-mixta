package estructuras;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/** Caja blanca: caminos básicos de LinkedStack.pop(). */
class PopCajaBlancaTest {

    @Test
    void camino1() { // pila vacía
        LinkedStack<String> pila = new LinkedStack<>();
        assertNull(pila.pop());
        assertEquals(0, pila.size());
    }

    @Test
    void camino2() { // pila con un elemento
        LinkedStack<String> pila = new LinkedStack<>();
        pila.push("SALIDA de 2 de ELE-003");
        assertEquals("SALIDA de 2 de ELE-003", pila.pop());
        assertTrue(pila.isEmpty());
        assertEquals(0, pila.size());
    }
}
