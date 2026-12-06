package servicio;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import datos.ConexionBD;
import modelo.Rol;
import modelo.Usuario;

class AutenticacionBDTest {

    private InventarioService servicio;

    @BeforeEach
    void preparar() throws Exception {
        try (Connection con = ConexionBD.obtener()) {
            assumeTrue(con != null);
        } catch (SQLException e) {
            assumeTrue(false, "No hay conexión con la base de datos: "+ e.getMessage());
        }
        servicio = new InventarioService();
    }

    @Test
    void contrasenaCorrectaDevuelveElUsuarioConSuRol() throws Exception {
        Usuario u = servicio.autenticar("dependiente", "venta123");
        assertEquals("dependiente", u.getNombreUsuario());
        assertEquals(Rol.DEPENDIENTE, u.getRol());
        assertNotEquals("venta123", u.getContrasenaHash());
        assertEquals(Seguridad.resumenSHA256("venta123"), u.getContrasenaHash());
    }

    @Test
    void contrasenaIncorrectaSeRechaza() {
        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.autenticar("dependiente", "otra"));
        assertEquals("Usuario o contraseña incorrectos", e.getMessage());
    }

    @Test
    void usuarioInexistenteDaElMismoMensaje() {
        InventarioException e = assertThrows(InventarioException.class,
                () -> servicio.autenticar("nadie", "venta123"));
        assertEquals("Usuario o contraseña incorrectos", e.getMessage());
    }

    @Test
    void cadaRolEntraConSuContrasena() throws Exception {
        assertEquals(Rol.DUENO, servicio.autenticar("dueno", "dueno123").getRol());
        assertEquals(Rol.ALMACENERO, servicio.autenticar("almacenero", "almacen123").getRol());
    }
}
