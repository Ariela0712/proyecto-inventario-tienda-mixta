package datos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String ARCHIVO = "config/bd.config";

    public static Connection obtener() throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/tienda";
        String usuario = "postgres";
        String clave = "";

        File f = new File(ARCHIVO);
        if (!f.exists()) {
            throw new SQLException("No se encontró el archivo de configuración " + ARCHIVO);
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                int igual = linea.indexOf('=');
                if (linea.isEmpty() || linea.startsWith("#") || igual < 0) {
                    continue;
                }
                String nombre = linea.substring(0, igual).trim().toLowerCase();
                String valor = linea.substring(igual + 1).trim();
                if (nombre.equals("url")) {
                    url = valor;
                } else if (nombre.equals("usuario")) {
                    usuario = valor;
                } else if (nombre.equals("clave")) {
                    clave = valor;
                }
            }
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el archivo de configuración " + ARCHIVO, e);
        }
        return DriverManager.getConnection(url, usuario, clave);
    }
}
