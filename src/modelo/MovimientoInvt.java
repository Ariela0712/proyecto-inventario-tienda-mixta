package modelo;

import java.time.LocalDateTime;

public class MovimientoInvt {
    private int numero;
    private String codigoProducto;
    private TipoMovimiento tipo;
    private int cantidad;
    private LocalDateTime fecha;
    private int idUsuario;
    private String codigoProveedor;
    private String observacion;

    public MovimientoInvt(String codigoProducto,TipoMovimiento tipo,int cantidad,int idUsuario,String codigoProveedor,String observacion){
        if(codigoProducto == null || codigoProducto.trim().isEmpty()){
            throw new IllegalArgumentException("Debe indicar el producto");
        }
        if (tipo == null){
            throw new IllegalArgumentException("Debe indicar el tipo de movimiento");
        }
        if (cantidad == 0){
            throw new IllegalArgumentException("La cantidad no puede ser cero");
        }
        if (tipo != TipoMovimiento.AJUSTE && cantidad <0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        if (tipo == TipoMovimiento.ENTRADA && codigoProveedor == null){
            throw new IllegalArgumentException("Toda entrada debe estar asociada a un proveedor");
        }
        if (tipo != TipoMovimiento.ENTRADA && codigoProveedor != null){
            throw new IllegalArgumentException("Solo las entradas llevan proveedor");
        }
        this.numero = 0;
        this.codigoProducto = codigoProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.fecha = LocalDateTime.now();
        this.idUsuario = idUsuario;
        this.codigoProveedor = codigoProveedor;
        this.observacion = observacion;
    }

    public MovimientoInvt(int numero,String codigoProducto,TipoMovimiento tipo,int cantidad, LocalDateTime fecha,int idUsuario,String codigoProveedor,String observacion){
        this.numero = numero;
        this.codigoProducto = codigoProducto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.idUsuario = idUsuario;
        this.codigoProveedor = codigoProveedor;
        this.observacion = observacion;
    }

    public int getNumero(){
        return numero; 
    }
    public String getCodigoProducto() { 
        return codigoProducto; 
    }
    public TipoMovimiento getTipo() {
        return tipo; 
    }
    public int getCantidad() {
        return cantidad; 
    }
    public LocalDateTime getFecha(){
        return fecha; 
    }
    public int getIdUsuario(){ 
        return idUsuario; 
    }
    public String getCodigoProveedor(){ 
        return codigoProveedor; 
    }
    public String getObservacion() { 
        return observacion; 
    }

    public void setNumero(int numero) {
        this.numero = numero; 
    }

    public int efectoEnExistencia() {
        if (tipo == TipoMovimiento.SALIDA) {
            return -cantidad;
        }
        return cantidad;
    }

    public String descripcion() {
        return tipo.name() +" de "+cantidad+" de "+codigoProducto;
    }
}
