package estructuras;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import modelo.Producto;

class ListaProductosTest {

    private ListaProductos lista;

    @BeforeEach
    void preparar() {
        lista = new ListaProductos();
    }

    private Producto prod(String codigo, String categoria, int existencia, int minimo) {
        return new Producto(codigo, "Producto " + codigo, categoria, "unidad", 10, 15, existencia, minimo);
    }

    //Estructura vacía
    
    @Test
    void vacia_estaVaciaYSinElementos() {
        assertTrue(lista.isEmpty());
        assertEquals(0, lista.size());
        assertNull(lista.getFirst());
    }

    @Test
    void vacia_buscarDevuelveNull() {
        assertNull(lista.buscar("ASE-004"));
    }

    @Test
    void vacia_eliminarDevuelveFalse() {
        assertFalse(lista.eliminar("ASE-004"));
        assertTrue(lista.isEmpty());
    }

    @Test
    void vacia_listarBajoMinimoDevuelveArregloVacio() {
        assertEquals(0, lista.listarBajoMinimo().length);
    }

    @Test
    void vacia_listarPorCategoriaDevuelveArregloVacio() {
        assertEquals(0, lista.listarPorCategoria("ASEO").length);
    }

    @Test
    void vacia_valorDelInventarioEsCero() {
        assertEquals(0.0, lista.valorInventarioCosto());
        assertEquals(0.0, lista.valorInventarioVenta());
    }

    @Test
    void vacia_caminoDeBusquedaEsVacio() {
        assertEquals(0, lista.caminoDeBusqueda("ASE-004").length);
    }

    @Test
    void vacia_actualizarExistenciaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> lista.actualizarExistencia("ASE-004", 5));
    }

    // Un solo elemento

    @Test
    void unElemento_insertarYEncontrar() {
        Producto p = prod("ASE-004", "ASEO", 6, 10);
        lista.insertarOrdenado(p);
        assertFalse(lista.isEmpty());
        assertEquals(1, lista.size());
        assertSame(p, lista.buscar("ASE-004"));
        assertSame(p, lista.getFirst().getInfo());
    }

    @Test
    void unElemento_buscarInexistenteDevuelveNull() {
        lista.insertarOrdenado(prod("ELE-010", "ELECTRONICA", 3, 5));
        assertNull(lista.buscar("ASE-004"));   // menor: se sobrepasa de inmediato
        assertNull(lista.buscar("ROP-001"));   // mayor: se llega al final
    }

    @Test
    void unElemento_eliminarDejaVacia() {
        lista.insertarOrdenado(prod("ASE-004", "ASEO", 6, 10));
        assertTrue(lista.eliminar("ASE-004"));
        assertTrue(lista.isEmpty());
        assertEquals(0, lista.size());
        assertNull(lista.buscar("ASE-004"));
    }

    @Test
    void unElemento_eliminarInexistenteNoCambiaNada() {
        lista.insertarOrdenado(prod("ASE-004", "ASEO", 6, 10));
        assertFalse(lista.eliminar("ZZZ-999"));
        assertEquals(1, lista.size());
    }

    @Test
    void unElemento_actualizarExistenciaSumaYResta() {
        lista.insertarOrdenado(prod("ASE-004", "ASEO", 6, 10));
        lista.actualizarExistencia("ASE-004", 24);
        assertEquals(30, lista.buscar("ASE-004").getExistencia());
        lista.actualizarExistencia("ASE-004", -5);
        assertEquals(25, lista.buscar("ASE-004").getExistencia());
    }

    @Test
    void unElemento_caminoDeBusquedaContieneElNodo() {
        lista.insertarOrdenado(prod("ASE-004", "ASEO", 6, 10));
        String[] camino = lista.caminoDeBusqueda("ASE-004");
        assertEquals(1, camino.length);
        assertEquals("ASE-004", camino[0]);
    }

    // Varios elementos 

    @Test
    void insertarEnDesordenMantieneElOrden() {
        lista.insertarOrdenado(prod("C", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("B", "ASEO", 1, 1));
        assertEquals(3, lista.size());
        assertEquals("A", lista.getFirst().getInfo().getCodigo());
        assertEquals("B", lista.getFirst().getNext().getInfo().getCodigo());
        assertEquals("C", lista.getFirst().getNext().getNext().getInfo().getCodigo());
    }

    @Test
    void codigoDuplicadoLanzaExcepcion() {
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("B", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("C", "ASEO", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> lista.insertarOrdenado(prod("A", "ASEO", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> lista.insertarOrdenado(prod("B", "ASEO", 1, 1)));
        assertThrows(IllegalArgumentException.class, () -> lista.insertarOrdenado(prod("C", "ASEO", 1, 1)));
        assertEquals(3, lista.size());
    }

    @Test
    void eliminarCabezaIntermedioYFinal() {
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("B", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("C", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("D", "ASEO", 1, 1));
        assertTrue(lista.eliminar("B"));   // intermedio
        assertTrue(lista.eliminar("D"));   // final
        assertTrue(lista.eliminar("A"));   // cabeza
        assertEquals(1, lista.size());
        assertEquals("C", lista.getFirst().getInfo().getCodigo());
    }

    @Test
    void existenciaNegativaLanzaExcepcionYNoCambia() {
        lista.insertarOrdenado(prod("ELE-010", "ELECTRONICA", 3, 5));
        assertThrows(IllegalArgumentException.class, () -> lista.actualizarExistencia("ELE-010", -4));
        assertEquals(3, lista.buscar("ELE-010").getExistencia());
    }

    @Test
    void caminoDeBusquedaSeCortaAlSobrepasarElCodigo() {
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("C", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("E", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("G", "ASEO", 1, 1));

        String[] encontrado = lista.caminoDeBusqueda("C");
        assertEquals(2, encontrado.length);
        assertEquals("A", encontrado[0]);
        assertEquals("C", encontrado[1]);

        // "D" no existe: se visita A, C y E (E ya sobrepasa a D) y no se llega a G
        String[] inexistente = lista.caminoDeBusqueda("D");
        assertEquals(3, inexistente.length);
        assertEquals("E", inexistente[2]);

        // Mayor que todos: se recorre toda la lista
        assertEquals(4, lista.caminoDeBusqueda("Z").length);
    }

    // Casos base de la búsqueda recursiva: primero, intermedio, último, menor que todos y mayor que todos
    @Test
    void buscarRecursivo_todosLosCasos() {
        lista.insertarOrdenado(prod("B", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("D", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("F", "ASEO", 1, 1));
        assertEquals("B", lista.buscar("B").getCodigo());   // el primero
        assertEquals("D", lista.buscar("D").getCodigo());   // intermedio
        assertEquals("F", lista.buscar("F").getCodigo());   // el último
        assertNull(lista.buscar("A"));                      // menor que todos: para en el primer nodo
        assertNull(lista.buscar("C"));                      // entre dos: para al sobrepasarlo
        assertNull(lista.buscar("Z"));                      // mayor que todos: llega a null
    }

    @Test
    void valorRecursivoCoincideConLaSumaNodoANodo() {
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("B", "ASEO", 2, 1));
        lista.insertarOrdenado(prod("C", "ASEO", 3, 1));
        double costo = 0;
        double venta = 0;
        for (Node<Producto> n = lista.getFirst(); n != null; n = n.getNext()) {
            costo += n.getInfo().valorCosto();
            venta += n.getInfo().valorVenta();
        }
        assertEquals(costo, lista.valorInventarioCosto(), 0.001);   // 60
        assertEquals(venta, lista.valorInventarioVenta(), 0.001);   // 90
    }

    @Test
    void listarBajoMinimoUsaComparacionEstricta() {
        lista.insertarOrdenado(prod("A", "ASEO", 5, 5));          // igual al mínimo: no cuenta
        lista.insertarOrdenado(prod("B", "ASEO", 4, 5));          // bajo mínimo
        lista.insertarOrdenado(prod("ELE-010", "ELECTRONICA", 3, 5));
        lista.actualizarExistencia("ELE-010", -2);                // 3 - 2 = 1 < 5

        Producto[] bajo = lista.listarBajoMinimo();
        assertEquals(2, bajo.length);
        assertEquals("B", bajo[0].getCodigo());
        assertEquals("ELE-010", bajo[1].getCodigo());
        assertEquals(1, lista.buscar("ELE-010").getExistencia());
    }

    @Test
    void listarPorCategoriaFiltraCorrectamente() {
        lista.insertarOrdenado(prod("A", "ASEO", 1, 1));
        lista.insertarOrdenado(prod("B", "ROPA", 1, 1));
        lista.insertarOrdenado(prod("C", "ASEO", 1, 1));
        Producto[] aseo = lista.listarPorCategoria("ASEO");
        assertEquals(2, aseo.length);
        assertEquals("A", aseo[0].getCodigo());
        assertEquals("C", aseo[1].getCodigo());
        assertEquals(0, lista.listarPorCategoria("DEPORTIVOS").length);
    }

    @Test
    void valorDelInventarioSumaCostoYVenta() {
        // costo 10 y venta 15 por unidad
        lista.insertarOrdenado(prod("A", "ASEO", 2, 1));   
        lista.insertarOrdenado(prod("B", "ASEO", 3, 1));   
        assertEquals(50.0, lista.valorInventarioCosto(), 0.001);
        assertEquals(75.0, lista.valorInventarioVenta(), 0.001);
    }

    @Test
    void productoRechazaPrecioDeVentaMenorOIgualAlCosto() {
        assertThrows(IllegalArgumentException.class,
                () -> new Producto("X", "n", "ASEO", "u", 10, 10, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new Producto("X", "n", "ASEO", "u", 10, 9, 1, 1));
    }
}
