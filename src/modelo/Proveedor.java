package modelo;

public class Proveedor {
    private String codigo;
    private String nombre;
    private String telefono;
    private String direccion;
    private TipoProveedor tipo;

    public Proveedor(String codigo, String nombre, String telefono,String direccion, TipoProveedor tipo) {
        if (codigo == null || codigo.trim().isEmpty()){
            throw new IllegalArgumentException("El código del proveedor no puede estar vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del proveedor no puede estar vacío");
        }
        if (tipo == null){
            throw new IllegalArgumentException("Debe indicar el tipo de proveedor");
        }
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.telefono = telefono;
        this.direccion = direccion;
        this.tipo = tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public TipoProveedor getTipo() {
        return tipo;
    }

}
