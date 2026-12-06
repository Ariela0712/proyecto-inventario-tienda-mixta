package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.Producto;

/** Casos de prueba de caja negra de la sección «Registrar venta». */
class CasosPruebaRegistrarVentaTest {

    private ListaProductos lista;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        lista = DatosDePrueba.lista();
        servicio = new InventarioService(lista);
    }

    private String error(String codigo, String cantidad) {
        Exception e = assertThrows(Exception.class, () -> DatosDePrueba.registrarDesdePantalla(servicio, codigo, cantidad));
        assertTrue(e instanceof InventarioException || e instanceof IllegalArgumentException);
        assertEquals(0, servicio.cantidadCambiosPendientes());
        return e.getMessage();
    }

    @Test
    void cp1VentaValida() throws Exception {
        Producto p = DatosDePrueba.registrarDesdePantalla(servicio, "ELE-003", "2");
        assertEquals(10, p.getExistencia());
        assertFalse(p.estaBajoMinimo());
        assertEquals(1, servicio.cantidadCambiosPendientes());
        assertEquals("SALIDA de 2 de ELE-003", servicio.ultimoCambio().descripcion());
    }

    @Test
    void cp2QuedaBajoMinimo() throws Exception {
        Producto p = DatosDePrueba.registrarDesdePantalla(servicio, "DEP-005", "1");
        assertEquals(3, p.getExistencia());
        assertTrue(p.estaBajoMinimo());
        assertEquals(4, p.getStockMinimo());
        assertEquals(1, servicio.cantidadCambiosPendientes());
    }

    @Test
    void cp4CodigoVacio() {
        assertEquals("Debe indicar el código del producto", error("", "2"));
        assertEquals("Debe indicar el código del producto", error("   ", "2"));
    }

    @Test
    void cp5ProductoInexistente() {
        assertEquals("No existe un producto con el código ELE-999", error("ELE-999", "1"));
    }

    @Test
    void cp6ProductoDescontinuado() {
        assertEquals("No existe un producto con el código ROP-009", error("ROP-009", "1"));
    }

    @Test
    void cp7CantidadVacia() {
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", ""));
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
    }

    @Test
    void cp8CantidadNoNumerica() {
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", "dos"));
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", "2.5"));
    }

    @Test
    void cp9CantidadNoPositiva() {
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", "0"));
        assertEquals("La cantidad debe ser un número entero mayor que cero", error("ELE-003", "-3"));
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
    }

    @Test
    void cp10ExistenciaInsuficiente() {
        assertEquals("Existencia insuficiente: hay 12 unidades disponibles", error("ELE-003", "13"));
        assertEquals(12, lista.buscar("ELE-003").getExistencia());
    }

    @Test
    void cp11ProductoSinExistencia() {
        assertEquals("Existencia insuficiente: hay 0 unidades disponibles", error("ALI-006", "1"));
    }
}
