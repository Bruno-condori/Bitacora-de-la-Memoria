package cl.duoc.bitacora.model;

public abstract class Producto {

    private int id;
    private String titulo;
    private int anio;
    private double precioBase;
    private int stock;

    protected Producto(String titulo, int anio, double precioBase, int stock) {
        setTitulo(titulo);
        setAnio(anio);
        setPrecioBase(precioBase);
        setStock(stock);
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if (precioBase <= 0) {
            throw new IllegalArgumentException("El precio base debe ser mayor que cero.");
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public void descontarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad > stock) {
            throw new StockInsuficienteException(
                    "Stock insuficiente de \"" + titulo + "\": disponible " + stock
                            + ", solicitado " + cantidad + ".");
        }
        stock -= cantidad;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioFinal();

    public double calcularPrecioFinal(int cantidad) {
        return calcularPrecioFinal() * cantidad;
    }
}
