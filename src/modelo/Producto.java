package modelo;

public class Producto {
    private String codigo;
    private String nombre;
    private String categoria;
    private String unidadMedida;
    private double precioCosto;
    private double precioVenta;
    private int existencia;
    private int stockMinimo;
    private Estado estado;

    public Producto(String codigo,String nombre,String categoria,String unidadMedida,double precioCosto,double precioVenta,int existencia,int stockMinimo){
        if (codigo == null || codigo.trim().isEmpty()){
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (categoria == null || categoria.trim().isEmpty()){
            throw new IllegalArgumentException("La categoría no puede estar vacía");
        }
        if (unidadMedida == null || unidadMedida.trim().isEmpty()){
            throw new IllegalArgumentException("La unidad de medida no puede estar vacía");
        }
        if (precioCosto <=0){
            throw new IllegalArgumentException("El precio de costo debe ser mayor que cero");
        }
        if (precioVenta <= precioCosto){
            throw new IllegalArgumentException("El precio de venta debe ser mayor que el precio de costo");
        }
        if (existencia < 0){
            throw new IllegalArgumentException("La existencia no puede ser negativa");
        }
        if (stockMinimo <0){
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.categoria = categoria.trim();
        this.unidadMedida = unidadMedida.trim();
        this.precioCosto = precioCosto;
        this.precioVenta = precioVenta;
        this.existencia = existencia;
        this.stockMinimo = stockMinimo;
        this.estado = Estado.ACTIVO;
    }

    public String getCodigo() {
        return codigo;
    }
    public String getNombre() { 
        return nombre; 
    }
    public String getCategoria() {
        return categoria; 
    }
    public String getUnidadMedida() {
        return unidadMedida; 
    }
    public double getPrecioCosto() {
        return precioCosto; 
    }
    public double getPrecioVenta() {
        return precioVenta; 
    }
    public int getExistencia() { 
        return existencia; 
    }
    public int getStockMinimo() { 
        return stockMinimo; 
    }
    public Estado getEstado() {
        return estado; }

    public void modificarPrecios(double precioCosto,double precioVenta) {
        if (precioCosto <=0) {
            throw new IllegalArgumentException("El precio de costo debe ser mayor que cero");
        }
        if (precioVenta <= precioCosto) {
            throw new IllegalArgumentException("El precio de venta debe ser mayor que el precio de costo");
        }
        this.precioCosto = precioCosto;
        this.precioVenta = precioVenta;
    }

    public void setStockMinimo(int stockMinimo) {
        if (stockMinimo < 0) {
            throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        }
        this.stockMinimo = stockMinimo;
    }

    public void setExistencia(int existencia) {
        if (existencia < 0) {
            throw new IllegalArgumentException("La existencia no puede ser negativa");
        }
        this.existencia = existencia;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public boolean estaBajoMinimo() {
        return existencia < stockMinimo;
    }

    public double valorCosto() {
        return precioCosto * existencia;
    }

    public double valorVenta() {
        return precioVenta * existencia;
    }
}
