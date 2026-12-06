package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Proveedor;
import modelo.TipoProveedor;

public class ProveedorDAO {

    public void insertar(Proveedor p) throws SQLException {
        String sql = "INSERT INTO proveedor (codprov, nomprov, tipo, telefono, direccion) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getTipo().name());
            ps.setString(4, p.getTelefono());
            ps.setString(5, p.getDireccion());
            ps.executeUpdate();
        }
    }

    public Proveedor buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT codprov, nomprov, tipo, telefono, direccion FROM proveedor WHERE codprov = ?";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
                return null;
            }
        }
    }

    public Proveedor[] listarTodos() throws SQLException {
        String sql = "SELECT codprov, nomprov, tipo, telefono, direccion FROM proveedor ORDER BY codprov";
        try (Connection con = ConexionBD.obtener();
            PreparedStatement ps = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = ps.executeQuery()) {
            rs.last();
            Proveedor[] res = new Proveedor[rs.getRow()];
            rs.beforeFirst();
            int i = 0;
            while (rs.next()) {
                res[i++] = leer(rs);
            }
            return res;
        }
    }

    private Proveedor leer(ResultSet rs) throws SQLException {
        try {
            return new Proveedor(rs.getString("codprov"), rs.getString("nomprov"),rs.getString("telefono"), rs.getString("direccion"),
            TipoProveedor.valueOf(rs.getString("tipo")));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Datos inválidos en la tabla proveedor: " + e.getMessage(), e);
        }
    }
}
