package servicio;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import estructuras.ListaProductos;
import interfaz.VentanaPrincipal;
import modelo.Producto;
import modelo.Rol;
import modelo.Usuario;

/** Datos de 02_datos_prueba.sql (productos activos) cargados en memoria, sin base de datos. */
class DatosDePrueba {

    static final Usuario DEPENDIENTE = new Usuario(3, "dependiente", Seguridad.resumenSHA256("venta123"), Rol.DEPENDIENTE);

    static ListaProductos lista() {
        ListaProductos l = new ListaProductos();
        l.insertarOrdenado(new Producto("ELE-010", "Audífonos", "ELECTRONICA", "unidad", 800, 1200, 3, 5));
        l.insertarOrdenado(new Producto("ELE-003", "Cargador USB", "ELECTRONICA", "unidad", 350, 550, 12, 4));
        l.insertarOrdenado(new Producto("ROP-001", "Camiseta de algodón", "ROPA", "unidad", 400, 650, 20, 8));
        l.insertarOrdenado(new Producto("ROP-007", "Pantalón de mezclilla", "ROPA", "unidad", 1200, 1800, 2, 5));
        l.insertarOrdenado(new Producto("ASE-004", "Jabón de baño", "ASEO", "unidad", 40, 60, 6, 10));
        l.insertarOrdenado(new Producto("ASE-002", "Detergente en polvo", "ASEO", "paquete", 150, 230, 26, 10));
        l.insertarOrdenado(new Producto("DEP-001", "Pelota de fútbol", "DEPORTIVOS", "unidad", 900, 1400, 7, 3));
        l.insertarOrdenado(new Producto("DEP-005", "Colchoneta de yoga", "DEPORTIVOS", "unidad", 1100, 1700, 4, 4));
        l.insertarOrdenado(new Producto("ALI-001", "Arroz", "ALIMENTOS", "libra", 45, 70, 148, 50));
        l.insertarOrdenado(new Producto("ALI-006", "Aceite de cocina", "ALIMENTOS", "litro", 300, 450, 0, 10));
        return l;
    }

    /**
     * Hace lo mismo que la Pantalla 2 al pulsar Aceptar (VentanaPrincipal.registrarVenta):
     * valida el código y la cantidad escritos en los campos y llama al servicio.
     */
    static Producto registrarDesdePantalla(InventarioService servicio, String codigo, String cantidad) throws Exception {
        VentanaPrincipal ventana = new VentanaPrincipal(servicio, DEPENDIENTE, new Usuario[] {DEPENDIENTE});
        try {
            invocar(ventana, "exigirCodigo", new Class<?>[] {String.class}, codigo);
            int cant = (int) invocar(ventana, "entero", new Class<?>[] {String.class, String.class},
                    cantidad, "La cantidad debe ser un número entero mayor que cero");
            return servicio.registrarVenta(codigo, cant, DEPENDIENTE);
        } finally {
            ventana.dispose();
        }
    }

    private static Object invocar(Object obj, String metodo, Class<?>[] tipos, Object... args) throws Exception {
        Method m = VentanaPrincipal.class.getDeclaredMethod(metodo, tipos);
        m.setAccessible(true);
        try {
            return m.invoke(obj, args);
        } catch (InvocationTargetException e) {
            throw (Exception) e.getCause();
        }
    }
}
