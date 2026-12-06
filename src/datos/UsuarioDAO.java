package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Rol;
import modelo.Usuario;

public class UsuarioDAO {

    private static final String COLUMNAS = "idusuario,nombre,contrasenahash, rol";

    public Usuario[] listarTodos() throws SQLException {
        String sql = "SELECT "+COLUMNAS+" FROM usuario ORDER BY idusuario";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = ps.executeQuery()) {
            rs.last();
            Usuario[] res = new Usuario[rs.getRow()];
            rs.beforeFirst();
            int i = 0;
            while (rs.next()) {
                res[i++] = leer(rs);
            }
            return res;
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT "+COLUMNAS+" FROM usuario WHERE idusuario = ?";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
                return null;
            }
        }
    }

    public Usuario buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT "+COLUMNAS+" FROM usuario WHERE nombre = ?";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
                return null;
            }
        }
    }

    private Usuario leer(ResultSet rs) throws SQLException {
        try {
            return new Usuario(rs.getInt("idusuario"), rs.getString("nombre"),
                    rs.getString("contrasenahash"), Rol.valueOf(rs.getString("rol")));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Datos inválidos en la tabla usuario: "+e.getMessage(), e);
        }
    }
}
