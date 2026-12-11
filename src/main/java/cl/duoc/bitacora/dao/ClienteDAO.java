package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.model.Cliente;
import cl.duoc.bitacora.model.PersistenciaException;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}