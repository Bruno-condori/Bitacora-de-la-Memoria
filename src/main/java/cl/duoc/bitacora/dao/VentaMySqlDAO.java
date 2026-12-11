package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.conexion.ConexionBD;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.StockInsuficienteException;
import cl.duoc.bitacora.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class VentaMySqlDAO implements VentaDAO {

    private static final String SQL_DESCONTAR_STOCK =
            "UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ?";

    private static final String SQL_INSERT_VENTA =
            "INSERT INTO venta (id_cliente, id_producto, cantidad, precio_unitario, fecha) "
                    + "VALUES (?, ?, ?, ?, ?)";

    @Override
    public void registrar(Venta venta) throws PersistenciaException, StockInsuficienteException {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement psStock = con.prepareStatement(SQL_DESCONTAR_STOCK)) {
                psStock.setInt(1, venta.getCantidad());
                psStock.setInt(2, venta.getProducto().getId());
                psStock.setInt(3, venta.getCantidad());
                if (psStock.executeUpdate() != 1) {
                    throw new StockInsuficienteException(
                            "Stock insuficiente de \"" + venta.getProducto().getTitulo()
                                    + "\" para vender " + venta.getCantidad() + " unidad(es).");
                }
            }

            try (PreparedStatement psVenta =
                         con.prepareStatement(SQL_INSERT_VENTA, Statement.RETURN_GENERATED_KEYS)) {
                psVenta.setInt(1, venta.getCliente().getId());
                psVenta.setInt(2, venta.getProducto().getId());
                psVenta.setInt(3, venta.getCantidad());
                psVenta.setDouble(4, venta.getPrecioUnitario());
                psVenta.setTimestamp(5, Timestamp.valueOf(venta.getFecha()));

                if (psVenta.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo registrar la venta.");
                }
                try (ResultSet claves = psVenta.getGeneratedKeys()) {
                    if (claves.next()) {
                        venta.setId(claves.getInt(1));
                    }
                }
            }

            con.commit();

        } catch (SQLException e) {
            revertir(con);
            throw new PersistenciaException("No se pudo registrar la venta.", e);
        } catch (StockInsuficienteException | PersistenciaException e) {
            revertir(con);
            throw e;
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    private void revertir(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                // Si falla el rollback no hay nada más que hacer
            }
        }
    }
}