package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

import estructuras.ListaProductos;
import estructuras.Node;
import modelo.Producto;

public class PanelLista extends JPanel implements Scrollable {
    static final int MODO_VISITA = 1;
    static final int MODO_ENCONTRADO = 2;
    static final int MODO_NO_EXISTE = 3;

    private static final int ANCHO = 120;
    private static final int ALTO = 60;
    private static final int SEP_H = 50;
    private static final int SEP_V = 50;
    private static final int MARGEN = 24;
    private static final int TOPE = 70;

    private static final Color NORMAL = new Color(214, 234,248);
    private static final Color BAJO_MINIMO = new Color(250,190, 170);
    private static final Color VISITA = new Color(255, 236,130);
    private static final Color ENCONTRADO = new Color(165,224, 160);
    private static final Color NO_EXISTE = new Color(200,200, 200);
    private static final Color BORDE = new Color(60, 70,90);
    private static final Color SELECCION = new Color(20,90,200);

    private final ListaProductos lista;
    private String resaltado;
    private int modo;
    private String seleccionado;

    public PanelLista(ListaProductos lista) {
        this.lista = lista;
        setBackground(Color.WHITE);
        setToolTipText("");
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Producto p = productoEn(e.getX(), e.getY());
                seleccionado = (p == null) ? null : p.getCodigo();
                repaint();
            }
        });
    }

    public String getSeleccionado() { 
        return seleccionado; 
    }

    public void setSeleccionado(String codigo) {
        this.seleccionado = codigo;
        repaint();
    }

    public void mostrarVisita(String codigo){ 
        resaltar(codigo, MODO_VISITA); 
    }
    public void mostrarEncontrado(String codigo){ 
        resaltar(codigo, MODO_ENCONTRADO); 
    }
    public void mostrarNoExiste(String codigo){ 
        resaltar(codigo, MODO_NO_EXISTE); 
    }

    public void limpiarResaltado(){
        resaltado = null;
        modo = 0;
        repaint();
    }

    public void refrescar(){
        if (seleccionado != null && lista.buscar(seleccionado) == null){
            seleccionado = null;
        }
        if (resaltado != null && lista.buscar(resaltado) == null){
            resaltado = null;
        }
        revalidate();
        repaint();
    }

    private void resaltar(String codigo, int nuevoModo){
        resaltado = codigo;
        modo = nuevoModo;
        int i = 0;
        for (Node<Producto> n = lista.getFirst(); n != null; n = n.getNext(), i++) {
            if (n.getInfo().getCodigo().equals(codigo)) {
                scrollRectToVisible(rectangulo(i, columnas()));
                break;
            }
        }
        repaint();
    }

    private int anchoDisponible() {
        int w = (getParent() != null) ? getParent().getWidth() : getWidth();
        return w <= 0 ? 800 : w;
    }

    private int columnas() {
        int c = (anchoDisponible() - 2 * MARGEN + SEP_H) /(ANCHO + SEP_H);
        return Math.max(1, c);
    }

    private Rectangle rectangulo(int indice, int cols) {
        int x = MARGEN + (indice % cols) * (ANCHO + SEP_H);
        int y = TOPE + (indice / cols) * (ALTO + SEP_V);
        return new Rectangle(x, y, ANCHO, ALTO);
    }

    private Producto productoEn(int px, int py) {
        int cols = columnas();
        int i = 0;
        for (Node<Producto> n = lista.getFirst();n != null;n = n.getNext(),i++) {
            if (rectangulo(i, cols).contains(px, py)) {
                return n.getInfo();
            }
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Producto p = productoEn(e.getX(), e.getY());
        if (p == null) {
            return null;
        }
        return p.getNombre() + " - "+Textos.categoria(p.getCategoria())+ " | Mínimo: " + p.getStockMinimo()
        +" | Precio de venta: " + Textos.dinero(p.getPrecioVenta());
    }

    @Override
    public Dimension getPreferredSize() {
        int total = lista.size() + 1;
        int cols = columnas();
        int filas = (total + cols - 1) /cols;
        return new Dimension(anchoDisponible(), TOPE + filas * (ALTO + SEP_V) + MARGEN);
    }

    @Override
    protected void paintComponent(Graphics g0){
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        dibujarLeyenda(g);

        int cols = columnas();
        int i = 0;
        for (Node<Producto> n = lista.getFirst(); n != null; n = n.getNext(),i++) {
            Producto p = n.getInfo();
            Rectangle r = rectangulo(i, cols);

            Color fondo = p.estaBajoMinimo() ? BAJO_MINIMO : NORMAL;
            if (p.getCodigo().equals(resaltado)) {
                fondo = (modo == MODO_VISITA) ? VISITA : (modo == MODO_ENCONTRADO ? ENCONTRADO : NO_EXISTE);
            }
            g.setColor(fondo);
            g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);

            boolean elegido = p.getCodigo().equals(seleccionado);
            g.setColor(elegido ? SELECCION : BORDE);
            g.setStroke(new BasicStroke(elegido ? 3f : 1.5f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
            g.setStroke(new BasicStroke(1f));
            g.setColor(BORDE);
            g.drawLine(r.x, r.y + ALTO / 2, r.x + r.width, r.y + ALTO / 2);

            g.setColor(Color.BLACK);
            g.setFont(getFont().deriveFont(Font.BOLD, 14f));
            centrar(g, p.getCodigo(), r.x, r.y, r.width, ALTO / 2);
            g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            String exist = "Exist.: " + p.getExistencia() + (p.estaBajoMinimo() ? "  !" : "");
            centrar(g, exist, r.x, r.y + ALTO / 2, r.width, ALTO / 2);

            flecha(g, i, cols, r);
        }

        Rectangle fin = rectangulo(i, cols);
        g.setColor(BORDE);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {5f, 4f}, 0f));
        g.drawRoundRect(fin.x, fin.y, fin.width, fin.height, 12, 12);
        g.setStroke(new BasicStroke(1f));
        g.setFont(getFont().deriveFont(Font.ITALIC, 13f));
        centrar(g, "null", fin.x, fin.y, fin.width, fin.height);

        Rectangle primero = rectangulo(0, cols);
        g.setColor(BORDE);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        centrar(g, "primero", primero.x, primero.y - 22, primero.width, 14);
        int cx = primero.x + primero.width / 2;
        g.drawLine(cx, primero.y - 8, cx, primero.y - 2);
        punta(g, cx, primero.y - 1, SwingConstants.SOUTH);

        g.dispose();
    }

    private void flecha(Graphics2D g, int i, int cols, Rectangle r) {
        Rectangle sig = rectangulo(i + 1, cols);
        g.setColor(BORDE);
        g.setStroke(new BasicStroke(1.5f));
        if ((i + 1) % cols != 0) {
            int y = r.y + ALTO * 3 / 4;
            g.drawLine(r.x + r.width, y, sig.x - 2, y);
            punta(g, sig.x - 1, y, SwingConstants.EAST);
        } else {
            int x1 = r.x + r.width / 2;
            int x2 = sig.x + sig.width / 2;
            int yMedio = r.y + ALTO + SEP_V / 2;
            g.drawLine(x1, r.y + ALTO, x1, yMedio);
            g.drawLine(x1, yMedio, x2, yMedio);
            g.drawLine(x2, yMedio, x2, sig.y - 2);
            punta(g, x2, sig.y - 1, SwingConstants.SOUTH);
        }
        g.setStroke(new BasicStroke(1f));
    }

    private void punta(Graphics2D g, int x, int y, int direccion) {
        int[] xs;
        int[] ys;
        if (direccion == SwingConstants.EAST) {
            xs = new int[] {x, x - 8, x - 8};
            ys = new int[] {y, y - 5, y + 5};
        } else {
            xs = new int[] {x, x - 5, x + 5};
            ys = new int[] {y, y - 8, y - 8};
        }
        g.fillPolygon(xs, ys, 3);
    }

    private void centrar(Graphics2D g, String texto, int x, int y, int ancho, int alto) {
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (ancho - fm.stringWidth(texto)) / 2;
        int ty = y + (alto - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(texto, tx, ty);
    }

    private void dibujarLeyenda(Graphics2D g) {
        Color[] colores = {NORMAL, BAJO_MINIMO, VISITA, ENCONTRADO, NO_EXISTE};
        String[] textos = {"Normal", "Bajo el mínimo", "Visitando", "Encontrado", "Fin de búsqueda (no existe)"};
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        FontMetrics fm = g.getFontMetrics();
        int x = MARGEN;
        for (int k = 0; k < colores.length; k++) {
            g.setColor(colores[k]);
            g.fillRect(x, 10, 14, 14);
            g.setColor(BORDE);
            g.drawRect(x, 10, 14, 14);
            g.setColor(Color.BLACK);
            g.drawString(textos[k], x + 20, 22);
            x += 20 + fm.stringWidth(textos[k]) + 22;
        }
    }

    @Override public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(800, 400); 
    }
    @Override public int getScrollableUnitIncrement(Rectangle r, int orientacion, int dir) {
        return 30; 
    }
    @Override public int getScrollableBlockIncrement(Rectangle r, int orientacion, int dir) { 
        return 150; 
    }
    @Override public boolean getScrollableTracksViewportWidth() { 
        return true; 
    }
    @Override public boolean getScrollableTracksViewportHeight() { 
        return false; 
    }
}
