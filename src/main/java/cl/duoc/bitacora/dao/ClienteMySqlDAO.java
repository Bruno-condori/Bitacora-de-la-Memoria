package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.conexion.ConexionBD;
import cl.duoc.bitacora.model.Cliente;
import cl.duoc.bitacora.model.PersistenciaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySqlDAO implements ClienteDAO {

    private static final String SQL_SELECT =
            "SELECT id, nombre, correo FROM cliente ORDER BY nombre";

    private static final String SQL_INSERT =
            "INSERT INTO cliente (nombre, correo) VALUES (?, ?)";

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("nombre"), rs.getString("correo"));
                cliente.setId(rs.getInt("id"));
                clientes.add(cliente);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron obtener los clientes.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo insertar el cliente.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un cliente con ese correo.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente.", e);
        }
    }
}