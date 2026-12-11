package cl.duoc.bitacora.repository;

import cl.duoc.bitacora.dao.ClienteDAO;
import cl.duoc.bitacora.dao.ClienteMySqlDAO;
import cl.duoc.bitacora.dao.ProductoDAO;
import cl.duoc.bitacora.dao.ProductoMySqlDAO;
import cl.duoc.bitacora.dao.VentaDAO;
import cl.duoc.bitacora.dao.VentaMySqlDAO;
import cl.duoc.bitacora.model.Cliente;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Producto;
import cl.duoc.bitacora.model.StockInsuficienteException;
import cl.duoc.bitacora.model.Venta;

import java.util.List;

public class BitacoraRepository {

    private final ProductoDAO productoDAO;
    private final ClienteDAO clienteDAO;
    private final VentaDAO ventaDAO;

    public BitacoraRepository() {
        this(new ProductoMySqlDAO(), new ClienteMySqlDAO(), new VentaMySqlDAO());
    }

    public BitacoraRepository(ProductoDAO productoDAO, ClienteDAO clienteDAO, VentaDAO ventaDAO) {
        this.productoDAO = productoDAO;
        this.clienteDAO = clienteDAO;
        this.ventaDAO = ventaDAO;
    }

    public List<Producto> obtenerProductos() throws PersistenciaException {
        return productoDAO.obtenerTodos();
    }

    public void agregarProducto(Producto producto) throws PersistenciaException {
        productoDAO.insertar(producto);
    }

    public void actualizarProducto(Producto producto) throws PersistenciaException {
        productoDAO.actualizar(producto);
    }

    public void eliminarProducto(int id) throws PersistenciaException {
        productoDAO.eliminar(id);
    }

    public List<Cliente> obtenerClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void agregarCliente(Cliente cliente) throws PersistenciaException {
        clienteDAO.insertar(cliente);
    }

    public void registrarVenta(Venta venta)
            throws PersistenciaException, StockInsuficienteException {
        ventaDAO.registrar(venta);
    }
}