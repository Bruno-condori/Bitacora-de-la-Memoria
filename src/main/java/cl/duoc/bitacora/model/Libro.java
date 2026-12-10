package cl.duoc.bitacora.model;

public class Libro extends Producto implements Coleccionable {

    public static final String TIPO = "Libro";
    private static final int ANIO_LIMITE_COLECCION = 1950;
    private static final double RECARGO = 0.15;

    private String autor;

    public Libro(String titulo, int anio, double precioBase, int stock, String autor) {
        super(titulo, anio, precioBase, stock);
        setAutor(autor);
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("El autor no puede estar vacío.");
        }
        this.autor = autor.trim();
    }

    @Override
    public boolean esDeColeccion() {
        return getAnio() < ANIO_LIMITE_COLECCION;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase();
        if (esDeColeccion()) {
            precio += getPrecioBase() * RECARGO;
        }
        return precio;
    }
}