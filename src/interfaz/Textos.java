package interfaz;

import modelo.Rol;
import modelo.TipoMovimiento;
import modelo.TipoProveedor;

public class Textos {

    public static String rol(Rol r) {
        switch (r) {
            case DUENO: return "Dueño";
            case ALMACENERO: return "Almacenero";
            default: return "Dependiente";
        }
    }

    public static String tipoProveedor(TipoProveedor t) {
        switch (t) {
            case MIPYME: return "Mipyme";
            case TRABAJADOR_CUENTA_PROPIA: return "Trabajador por cuenta propia";
            default: return "Entidad estatal";
        }
    }

    public static String tipoMovimiento(TipoMovimiento t) {
        switch (t) {
            case ENTRADA: return "Entrada";
            case SALIDA: return "Salida";
            default: return "Ajuste";
        }
    }

    public static String categoria(String c) {
        switch (c) {
            case "ELECTRONICA": return "Electrónica";
            case "ROPA": return "Ropa";
            case "ASEO": return "Aseo";
            case "DEPORTIVOS": return "Deportivos";
            case "ALIMENTOS": return "Alimentos";
            default: return c;
        }
    }

    public static String dinero(double valor) {
        return String.format("%,.2f CUP", valor);
    }
}
