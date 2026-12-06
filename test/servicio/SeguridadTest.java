package servicio;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SeguridadTest {

    @Test
    void resumenDeValorConocido() {
        // Valor oficial de SHA-256 para "abc" (estándar FIPS 180)
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Seguridad.resumenSHA256("abc"));
    }

    @Test
    void elResumenTiene64CaracteresHexadecimales() {
        String r = Seguridad.resumenSHA256("venta123");
        assertEquals(64, r.length());
        assertTrue(r.matches("[0-9a-f]{64}"));
    }

    @Test
    void lasContrasenasDePruebaCoincidenConLasDelScript() {
        // Los mismos valores que se guardan en sql/02_datos_prueba.sql
        assertEquals("4b836c08c06bfbde770ff24fb83ad54a0214c79c7d834a3da9d3481778c1eb5c",
                Seguridad.resumenSHA256("dueno123"));
        assertEquals("7439033334ff7f5d2d164c47fe54b5819c0f7cd1225ecbc3bbac5bc80206b01f",
                Seguridad.resumenSHA256("almacen123"));
        assertEquals("bc431c22f966ff587d08bec8f58b97425d05c402e54c9052888b3a3ab1b7f7a3",
                Seguridad.resumenSHA256("venta123"));
    }

    @Test
    void contrasenasDistintasDanResumenesDistintos() {
        assertNotEquals(Seguridad.resumenSHA256("venta123"), Seguridad.resumenSHA256("Venta123"));
    }

    @Test
    void coincideSoloConLaContrasenaCorrecta() {
        String guardado = Seguridad.resumenSHA256("venta123");
        assertTrue(Seguridad.coincide("venta123", guardado));
        assertFalse(Seguridad.coincide("venta124", guardado));
        assertFalse(Seguridad.coincide("", guardado));
        assertFalse(Seguridad.coincide(null, guardado));
        assertFalse(Seguridad.coincide("venta123", null));
    }

    @Test
    void autenticarSinDatosDaMensajesClaros() {
        InventarioService servicio = new InventarioService(new estructuras.ListaProductos());
        InventarioException e1 = assertThrows(InventarioException.class, () -> servicio.autenticar("", "x"));
        assertEquals("Debe seleccionar un usuario", e1.getMessage());
        InventarioException e2 = assertThrows(InventarioException.class, () -> servicio.autenticar("dueno", ""));
        assertEquals("Debe escribir la contraseña", e2.getMessage());
    }
}
