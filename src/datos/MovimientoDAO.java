package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import modelo.MovimientoInvt;
import modelo.TipoMovimiento;

public class MovimientoDAO {

    public void registrarMovimiento(Connection con, MovimientoInvt m) throws SQLException {
        String sql = "INSERT INTO movimiento (tipomov, cantidad, fecha, observacion, codigo, codprov, idusuario) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getTipo().name());
            ps.setInt(2, m.getCantidad());
            ps.setTimestamp(3, Timestamp.valueOf(m.getFecha()));
            ps.setString(4, m.getObservacion());
            ps.setString(5, m.getCodigoProducto());
            ps.setString(6, m.getCodigoProveedor());
            ps.setInt(7, m.getIdUsuario());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    m.setNumero(claves.getInt("nummov"));
                }
            }
        }
    }

    public MovimientoInvt[] historialDeProducto(String codigo) throws SQLException {
        String sql = "SELECT nummov, codigo, tipomov, cantidad, fecha, idusuario, codprov, observacion "
                + "FROM movimiento WHERE codigo = ? ORDER BY fecha, nummov";
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE,
                     ResultSet.CONCUR_READ_ONLY)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.last();
                MovimientoInvt[] res = new MovimientoInvt[rs.getRow()];
                rs.beforeFirst();
                int i = 0;
                while (rs.next()) {
                    res[i++] = new MovimientoInvt(rs.getInt("nummov"), rs.getString("codigo"),
                            TipoMovimiento.valueOf(rs.getString("tipomov")), rs.getInt("cantidad"),
                            rs.getTimestamp("fecha").toLocalDateTime(), rs.getInt("idusuario"),
                            rs.getString("codprov"), rs.getString("observacion"));
                }
                return res;
            }
        }
    }
}
