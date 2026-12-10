package cl.duoc.bitacora.model;

import java.time.LocalDateTime;

public class Venta {

    private int id;
    private Cliente cliente;
    private Producto producto;
    private int cantidad;
    private double precioUnitario;
    private LocalDateTime fecha;

    // Venta nueva: toma el precio final actual del producto y la fecha de ahora
    public Venta(Cliente cliente, Producto producto, int cantidad) {
        this(cliente, producto, cantidad, producto.calcularPrecioFinal(), LocalDateTime.now());
    }

    // Venta ya guardada (al leerla de la base de datos)
    public Venta(Cliente cliente, Producto producto, int cantidad,
                 double precioUnitario, LocalDateTime fecha) {
        setCliente(cliente);
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioUnitario(precioUnitario);
        setFecha(fecha);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("La venta debe tener un cliente.");
        }
        this.cliente = cliente;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("La venta debe tener un producto.");
        }
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double precioUnitario) {
        if (precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor que cero.");
        }
        this.precioUnitario = precioUnitario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La venta debe tener una fecha.");
        }
        this.fecha = fecha;
    }

    public double calcularTotal() {
        return precioUnitario * cantidad;
    }
}