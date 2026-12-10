package cl.duoc.bitacora.conexion;

import java.sql.Connection;

public class PruebaConexion {

    public static void main(String[] args) throws Exception {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión abierta: " + !con.isClosed());
        }
    }
}