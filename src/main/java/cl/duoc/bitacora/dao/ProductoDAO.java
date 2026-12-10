package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Producto;

import java.util.List;

public interface ProductoDAO {

    List<Producto> obtenerTodos() throws PersistenciaException;

    void insertar(Producto producto) throws PersistenciaException;

    void actualizar(Producto producto) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}