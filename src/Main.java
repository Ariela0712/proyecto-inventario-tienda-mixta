import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import interfaz.VentanaRol;
import modelo.Usuario;
import servicio.InventarioException;
import servicio.InventarioService;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");

        SwingUtilities.invokeLater(() -> {
            try {
                InventarioService servicio = new InventarioService();
                Usuario[] usuarios = servicio.listarUsuarios();
                if (usuarios.length == 0) {
                    throw new InventarioException("No hay usuarios en la base de datos. "
                            + "Ejecute el script sql/02_datos_prueba.sql");
                }
                new VentanaRol(servicio, usuarios).setVisible(true);
            } catch (InventarioException e) {
                String mensaje = e.getMessage();
                if (e.getCause() != null) {
                    mensaje += "\n\nDetalle: " + e.getCause().getMessage();
                }
                JOptionPane.showMessageDialog(null, mensaje, "No se pudo iniciar la aplicación",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
