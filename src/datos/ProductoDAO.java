package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import estructuras.ListaProductos;
import modelo.Producto;

public class ProductoDAO {

    public void cargarActivos(ListaProductos lista) throws SQLException {
        String sql = "SELECT codigo, nombre, categoria, unidad, preciocosto, precioventa, "
                + "existencia, stockmin FROM producto WHERE estado = 'ACTIVO'";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p;
                try {
                    p = new Producto(rs.getString("codigo"), rs.getString("nombre"),
                            rs.getString("categoria"), rs.getString("unidad"),
                            rs.getDouble("preciocosto"), rs.getDouble("precioventa"),
                            rs.getInt("existencia"), rs.getInt("stockmin"));
                } catch (IllegalArgumentException e) {
                    throw new SQLException("Datos inválidos en la tabla producto: " + e.getMessage(), e);
                }
                lista.insertarOrdenado(p);
            }
        }
    }

    public void insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO producto (codigo, nombre, categoria, unidad, preciocosto, "
                + "precioventa, existencia, stockmin, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setString(4, p.getUnidadMedida());
            ps.setDouble(5, p.getPrecioCosto());
            ps.setDouble(6, p.getPrecioVenta());
            ps.setInt(7, p.getExistencia());
            ps.setInt(8, p.getStockMinimo());
            ps.setString(9, p.getEstado().name());
            ps.executeUpdate();
        }
    }

    public void actualizarPrecios(String codigo, double costo, double venta) throws SQLException {
        String sql = "UPDATE producto SET preciocosto = ?, precioventa = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, costo);
            ps.setDouble(2, venta);
            ps.setString(3, codigo);
            ps.executeUpdate();
        }
    }

    public void actualizarStockMinimo(String codigo, int stockMinimo) throws SQLException {
        String sql = "UPDATE producto SET stockmin = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, stockMinimo);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }

    public boolean sumarExistencia(Connection con, String codigo, int cantidad) throws SQLException {
        String sql = "UPDATE producto SET existencia = existencia + ? "
                + "WHERE codigo = ? AND existencia + ? >= 0";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setString(2, codigo);
            ps.setInt(3, cantidad);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean tieneMovimientos(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM movimiento WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void marcarDescontinuado(String codigo) throws SQLException {
        String sql = "UPDATE producto SET estado = 'DESCONTINUADO' WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM producto WHERE codigo = ?";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }
}
