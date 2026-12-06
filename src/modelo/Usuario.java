package modelo;

public class Usuario{
    private int id;
    private String nombreUsuario;
    private String contrasenaHash;
    private Rol rol;

    public Usuario(int id, String nombreUsuario,String contrasenaHash,Rol rol) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío");
        }
        if(contrasenaHash == null || contrasenaHash.trim().isEmpty()){
            throw new IllegalArgumentException("Falta el resumen de la contraseña del usuario");
        }
        if(rol == null){
            throw new IllegalArgumentException("Debe indicar el rol del usuario");
        }
        this.id = id;
        this.nombreUsuario = nombreUsuario.trim();
        this.contrasenaHash =contrasenaHash.trim();
        this.rol = rol;
    }

    public int getId() {
        return id;
    }
    public String getNombreUsuario(){
        return nombreUsuario; 
    }
    public String getContrasenaHash(){
        return contrasenaHash; 
    }
    public Rol getRol(){
        return rol; 
    }

    
}
