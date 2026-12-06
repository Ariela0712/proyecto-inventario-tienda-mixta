package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import modelo.MovimientoInvt;
import modelo.Producto;
import modelo.Usuario;
import servicio.InventarioException;
import servicio.InventarioService;

public class DialogoReportes extends JDialog {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] COLUMNAS_PRODUCTO =
            {"Código", "Nombre", "Categoría", "Existencia", "Stock mínimo", "Faltante"};

    private final InventarioService servicio;
    private final Usuario[] usuarios;

    public DialogoReportes(JFrame padre, InventarioService servicio, Usuario[] usuarios) {
        super(padre, "Reportes", true);
        this.servicio = servicio;
        this.usuarios = usuarios;

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Productos bajo el mínimo", panelBajoMinimo());
        pestanas.addTab("Valor del inventario", panelValor());
        pestanas.addTab("Productos por categoría", panelCategoria());
        pestanas.addTab("Historial de un producto", panelHistorial());
        setContentPane(pestanas);
        setSize(900, 480);
        setLocationRelativeTo(padre);
    }

    private Object[][] filasProductos(Producto[] productos) {
        Object[][] filas = new Object[productos.length][];
        for (int i=0;i<productos.length;i++) {
            Producto p = productos[i];
            int faltante = Math.max(0, p.getStockMinimo() - p.getExistencia());
            filas[i] = new Object[] {p.getCodigo(),p.getNombre(),Textos.categoria(p.getCategoria()),p.getExistencia(),p.getStockMinimo(),faltante};
        }
        return filas;
    }

    private JPanel panelBajoMinimo() {
        ModeloTabla modelo = new ModeloTabla(COLUMNAS_PRODUCTO);
        Producto[] bajo = servicio.listarBajoMinimo();
        modelo.setDatos(filasProductos(bajo));
        JLabel info = new JLabel(bajo.length == 0 ? "Ningún producto está por debajo del stock mínimo."
            : "Productos que hay que reponer: " + bajo.length);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(info, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelValor() {
        double costo = servicio.valorInventarioCosto();
        double venta = servicio.valorInventarioVenta();
        JPanel datos = new JPanel(new GridLayout(4, 2, 10, 14));
        datos.add(new JLabel("Productos activos en el catálogo:"));
        datos.add(new JLabel(String.valueOf(servicio.getLista().size())));
        datos.add(new JLabel("Valor del inventario a precio de costo:"));
        datos.add(new JLabel(Textos.dinero(costo)));
        datos.add(new JLabel("Valor del inventario a precio de venta:"));
        datos.add(new JLabel(Textos.dinero(venta)));
        datos.add(new JLabel("Ganancia posible (venta - costo):"));
        datos.add(new JLabel(Textos.dinero(venta - costo)));
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 30));
        panel.add(datos);
        return panel;
    }

    private JPanel panelCategoria() {
        String[] categorias = InventarioService.CATEGORIAS;
        String[] nombres = new String[categorias.length];
        for (int i = 0; i < categorias.length; i++) {
            nombres[i] = Textos.categoria(categorias[i]);
        }
        JComboBox<String> combo = new JComboBox<>(nombres);
        ModeloTabla modelo = new ModeloTabla(COLUMNAS_PRODUCTO);
        JLabel info = new JLabel(" ");
        JButton ver = new JButton("Mostrar");
        Runnable consultar = () -> {
            Producto[] ps = servicio.listarPorCategoria(categorias[combo.getSelectedIndex()]);
            modelo.setDatos(filasProductos(ps));
            info.setText(ps.length == 0 ? "No hay productos en esta categoría." : "Productos: " + ps.length);
        };
        ver.addActionListener(e -> consultar.run());
        combo.addActionListener(e -> consultar.run());

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Categoría:"));
        arriba.add(combo);
        arriba.add(ver);
        arriba.add(info);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        consultar.run();
        return panel;
    }

    private JPanel panelHistorial() {
        JTextField codigo = new JTextField(12);
        JButton consultar = new JButton("Consultar");
        JLabel info = new JLabel(" ");
        ModeloTabla modelo = new ModeloTabla(
                new String[] {"N.º","Fecha","Tipo","Cantidad","Usuario","Proveedor","Observación"});
        Runnable accion = () -> {
            String c = codigo.getText().trim();
            if (c.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Escriba el código del producto",
                        "Dato incompleto", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                MovimientoInvt[] movs = servicio.historial(c);
                Object[][] filas = new Object[movs.length][];
                for (int i = 0; i < movs.length; i++) {
                    MovimientoInvt m = movs[i];
                    filas[i] = new Object[] {m.getNumero(), m.getFecha().format(FORMATO_FECHA),
                            Textos.tipoMovimiento(m.getTipo()), m.getCantidad(), nombreUsuario(m.getIdUsuario()),
                            m.getCodigoProveedor() == null ? "" : m.getCodigoProveedor(),
                            m.getObservacion() == null ? "" : m.getObservacion()};
                }
                modelo.setDatos(filas);
                info.setText(movs.length == 0
                        ? "No hay movimientos registrados para " + c
                        : "Movimientos de " + c + ": " + movs.length);
            } catch (InventarioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        };
        consultar.addActionListener(e -> accion.run());
        codigo.addActionListener(e -> accion.run());

        JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
        arriba.add(new JLabel("Código del producto:"));
        arriba.add(codigo);
        arriba.add(consultar);
        arriba.add(info);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        if (servicio.hayCambiosPendientes()) {
            panel.add(new JLabel("Hay " + servicio.cantidadCambiosPendientes() + " cambio(s) sin guardar; "
                    + "el historial solo muestra los movimientos guardados."), BorderLayout.SOUTH);
        }
        return panel;
    }

    private String nombreUsuario(int id) {
        for (int i = 0; i < usuarios.length; i++) {
            if (usuarios[i].getId() == id) {
                return usuarios[i].getNombreUsuario();
            }
        }
        return String.valueOf(id);
    }
}
