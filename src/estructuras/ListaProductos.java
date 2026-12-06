package estructuras;

import modelo.Producto;

public class ListaProductos {
    private Node<Producto> first;
    private int size;

    public ListaProductos() {
        this.first = null;
        this.size = 0;
    }

    public Node<Producto> getFirst() { 
        return first; 
    }
    public int size() { 
        return size; 
    }
    public boolean isEmpty() { 
        return first == null; 
    }

    public void insertarOrdenado(Producto p) {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        String codigo = p.getCodigo();
        Node<Producto> nuevo = new Node<Producto>(p);
        if (first == null || codigo.compareTo(first.info.getCodigo())<0){
            nuevo.next = first;
            first = nuevo;
            size++;
            return;
        }
        if (codigo.compareTo(first.info.getCodigo()) == 0){
            throw new IllegalArgumentException("Ya existe un producto con el código "+codigo);
        }
        Node<Producto> cursor = first;
        while (cursor.next != null && cursor.next.info.getCodigo().compareTo(codigo) <0){
            cursor = cursor.next;
        }
        if (cursor.next != null && cursor.next.info.getCodigo().compareTo(codigo) == 0){
            throw new IllegalArgumentException("Ya existe un producto con el código "+codigo);
        }
        nuevo.next = cursor.next;
        cursor.next = nuevo;
        size++;
    }

    public Producto buscar(String codigo) {
        return buscar(first, codigo);
    }

    private Producto buscar(Node<Producto> nodo,String codigo){
        if (nodo == null) {
            return null;
        }
        int comp = nodo.info.getCodigo().compareTo(codigo);
        if (comp == 0) {
            return nodo.info;
        }
        if (comp > 0) {
            return null;
        }
        return buscar(nodo.next, codigo);
    }

    public boolean eliminar(String codigo){
        if (first == null) {
            return false;
        }
        int comp = first.info.getCodigo().compareTo(codigo);
        if (comp == 0){
            first = first.next;
            size--;
            return true;
        }
        if (comp > 0) {
            return false;
        }
        Node<Producto> cursor = first;
        while (cursor.next != null){
            int c =cursor.next.info.getCodigo().compareTo(codigo);
            if (c == 0){
                cursor.next = cursor.next.next;
                size--;
                return true;
            }
            if (c >0) {
                return false;
            }
            cursor = cursor.next;
        }
        return false;
    }

    public void actualizarExistencia(String codigo,int cantidad){
        Producto p = buscar(codigo);
        if (p == null) {
            throw new IllegalArgumentException("No existe un producto con el código "+codigo);
        }
        int nueva = p.getExistencia() +cantidad;
        if (nueva < 0) {
            throw new IllegalArgumentException("Existencia insuficiente: hay "+p.getExistencia()+" unidades disponibles");
        }
        p.setExistencia(nueva);
    }

    public Producto[] listarBajoMinimo(){
        int cant = 0;
        for (Node<Producto> c = first;c != null;c = c.next){
            if (c.info.estaBajoMinimo()){
                cant++;
            }
        }
        Producto[] bajo = new Producto[cant];
        int i = 0;
        for (Node<Producto> c = first;c != null;c = c.next){
            if (c.info.estaBajoMinimo()) {
                bajo[i++]= c.info;
            }
        }
        return bajo;
    }

    public Producto[] listarPorCategoria(String categoria){
        int cant = 0;
        for (Node<Producto> c = first;c != null;c = c.next){
            if (c.info.getCategoria().equalsIgnoreCase(categoria)){
                cant++;
            }
        }
        Producto[] cat = new Producto[cant];
        int i = 0;
        for (Node<Producto> c = first;c != null;c = c.next){
            if (c.info.getCategoria().equalsIgnoreCase(categoria)) {
                cat[i++] = c.info;
            }
        }
        return cat;
    }

    public double valorInventarioCosto() {
        return sumarCosto(first);
    }

    public double valorInventarioVenta() {
        return sumarVenta(first);
    }

    private double sumarCosto(Node<Producto> nodo){
        if (nodo == null) {
            return 0;
        }
        return nodo.info.valorCosto() + sumarCosto(nodo.next);
    }

    private double sumarVenta(Node<Producto> nodo) {
        if (nodo == null) {
            return 0;
        }
        return nodo.info.valorVenta() + sumarVenta(nodo.next);
    }

    public String[] caminoDeBusqueda(String codigo) {
        int cant = 0;
        for(Node<Producto> c =first;c != null;c = c.next){
            cant++;
            if(c.info.getCodigo().compareTo(codigo)>= 0){
                break;
            }
        }
        String[] camino = new String[cant];
        int i = 0;
        for (Node<Producto> c = first;c != null && i <cant;c = c.next){
            camino[i++] = c.info.getCodigo();
        }
        return camino;
    }
}
