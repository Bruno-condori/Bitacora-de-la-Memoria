package cl.duoc.bitacora.dao;

import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.StockInsuficienteException;
import cl.duoc.bitacora.model.Venta;

public interface VentaDAO {

    void registrar(Venta venta) throws PersistenciaException, StockInsuficienteException;
}
