package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.conexion.ConexionBD;
import cl.duoc.bitacora.model.Comic;
import cl.duoc.bitacora.model.Libro;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Periodico;
import cl.duoc.bitacora.model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoMySqlDAO implements ProductoDAO {

    private static final String SQL_SELECT =
            "SELECT p.id, t.descripcion AS tipo, p.titulo, p.anio, p.precio_base, p.stock, "
                    + "p.autor, p.serie, p.numero_edicion, p.nombre_diario, p.edicion_rescatada "
                    + "FROM producto p JOIN tipo_producto t ON p.id_tipo = t.id_tipo "
                    + "ORDER BY p.titulo";

    private static final String SQL_INSERT =
            "INSERT INTO producto (id_tipo, titulo, anio, precio_base, stock, "
                    + "autor, serie, numero_edicion, nombre_diario, edicion_rescatada) "
                    + "VALUES ((SELECT id_tipo FROM tipo_producto WHERE descripcion = ?), "
                    + "?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE producto SET id_tipo = (SELECT id_tipo FROM tipo_producto WHERE descripcion = ?), "
                    + "titulo = ?, anio = ?, precio_base = ?, stock = ?, "
                    + "autor = ?, serie = ?, numero_edicion = ?, nombre_diario = ?, edicion_rescatada = ? "
                    + "WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM producto WHERE id = ?";

    @Override
    public List<Producto> obtenerTodos() throws PersistenciaException {
        List<Producto> productos = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron obtener los productos.", e);
        }
        return productos;
    }

    @Override
    public void insertar(Producto producto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getTipo());
            ps.setString(2, producto.getTitulo());
            ps.setInt(3, producto.getAnio());
            ps.setDouble(4, producto.getPrecioBase());
            ps.setInt(5, producto.getStock());
            asignarCamposEspecificos(ps, producto);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se pudo insertar el producto.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    producto.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el producto.", e);
        }
    }

    @Override
    public void actualizar(Producto producto) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, producto.getTipo());
            ps.setString(2, producto.getTitulo());
            ps.setInt(3, producto.getAnio());
            ps.setDouble(4, producto.getPrecioBase());
            ps.setInt(5, producto.getStock());
            asignarCamposEspecificos(ps, producto);
            ps.setInt(11, producto.getId());

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el producto a actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el producto.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);

            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se encontró el producto a eliminar.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "No se puede eliminar: el producto tiene ventas registradas.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el producto.", e);
        }
    }

    // Parámetros 6 a 10: las columnas que solo aplican a cada tipo
    private void asignarCamposEspecificos(PreparedStatement ps, Producto producto) throws SQLException {
        ps.setNull(6, Types.VARCHAR);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.INTEGER);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.BOOLEAN);

        if (producto instanceof Libro libro) {
            ps.setString(6, libro.getAutor());
        } else if (producto instanceof Comic comic) {
            ps.setString(7, comic.getSerie());
            ps.setInt(8, comic.getNumeroEdicion());
        } else if (producto instanceof Periodico periodico) {
            ps.setString(9, periodico.getNombreDiario());
            ps.setBoolean(10, periodico.isEdicionRescatada());
        }
    }

    // Convierte una fila en el objeto del tipo que corresponda
    private Producto mapear(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        String titulo = rs.getString("titulo");
        int anio = rs.getInt("anio");
        double precioBase = rs.getDouble("precio_base");
        int stock = rs.getInt("stock");

        Producto producto;
        switch (tipo) {
            case "Libro" -> producto = new Libro(titulo, anio, precioBase, stock,
                    rs.getString("autor"));
            case "Comic" -> producto = new Comic(titulo, anio, precioBase, stock,
                    rs.getString("serie"), rs.getInt("numero_edicion"));
            case "Periódico" -> producto = new Periodico(titulo, anio, precioBase, stock,
                    rs.getString("nombre_diario"), rs.getBoolean("edicion_rescatada"));
            default -> throw new SQLException("Tipo de producto desconocido: " + tipo);
        }
        producto.setId(rs.getInt("id"));
        return producto;
    }
}