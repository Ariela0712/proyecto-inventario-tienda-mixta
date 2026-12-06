package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import estructuras.ListaProductos;
import modelo.Producto;

/** Casos de prueba de caja negra de la sección «Guardar cambios» que no escriben en la base de datos. */
class CasosPruebaGuardarCambiosTest {

    private ListaProductos lista;
    private InventarioService servicio;

    @BeforeEach
    void preparar() {
        lista = DatosDePrueba.lista();
        servicio = new InventarioService(lista);
    }

    @Test
    void cp2SinVentasPendientes() throws Exception {
        assertEquals(0, servicio.guardarCambios());
    }

    // Se vende un producto que solo existe en memoria: el guardado falla (no hay fila que actualizar
    // o no hay conexión), se hace rollback y no se escribe nada en la base de datos.
    @Test
    void cp3FallaLaBaseDeDatos() throws Exception {
        lista.insertarOrdenado(new Producto("ZZZ-001", "Solo en memoria", "ASEO", "unidad", 10, 15, 5, 1));
        servicio.registrarVenta("ZZZ-001", 2, DatosDePrueba.DEPENDIENTE);
        InventarioException e = assertThrows(InventarioException.class, () -> servicio.guardarCambios());
        assertEquals("No se pudieron guardar los cambios. Intente de nuevo", e.getMessage());
        assertEquals(1, servicio.cantidadCambiosPendientes());
        assertEquals(3, lista.buscar("ZZZ-001").getExistencia());
    }
}
