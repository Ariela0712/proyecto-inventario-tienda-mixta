package interfaz;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import modelo.Usuario;
import servicio.InventarioException;
import servicio.InventarioService;

public class VentanaRol extends JFrame {

    public VentanaRol(InventarioService servicio, Usuario[] usuarios) {
        super("Tienda mixta - Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("Control de inventario", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

        JComboBox<Usuario> combo = new JComboBox<>(usuarios);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,int indice,boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof Usuario) {
                    Usuario u = (Usuario) valor;
                    setText(u.getNombreUsuario() + " (" + Textos.rol(u.getRol()) + ")");
                }
                return this;
            }
        });

        JPasswordField campoClave = new JPasswordField(15);

        JButton entrar = new JButton("Entrar");
        entrar.addActionListener(e -> {
            Usuario elegido = (Usuario) combo.getSelectedItem();
            char[] clave = campoClave.getPassword();
            try {
                Usuario u = servicio.autenticar(elegido == null ? null : elegido.getNombreUsuario(),
                        new String(clave));
                new VentanaPrincipal(servicio, u, usuarios).setVisible(true);
                dispose();
            } catch (InventarioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo iniciar sesión",
                        JOptionPane.ERROR_MESSAGE);
                campoClave.setText("");
                campoClave.requestFocusInWindow();
            } finally {
                for (int i = 0; i < clave.length; i++) {
                    clave[i] = 0;
                }
            }
        });

        JPanel campos = new JPanel(new GridLayout(2, 2, 10, 10));
        campos.add(new JLabel("Usuario:"));
        campos.add(combo);
        campos.add(new JLabel("Contraseña:"));
        campos.add(campoClave);
        JPanel centro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        centro.add(campos);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER));
        sur.add(entrar);

        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        contenido.add(titulo, BorderLayout.NORTH);
        contenido.add(centro, BorderLayout.CENTER);
        contenido.add(sur, BorderLayout.SOUTH);
        setContentPane(contenido);

        getRootPane().setDefaultButton(entrar);
        pack();
        setLocationRelativeTo(null);
    }
}
