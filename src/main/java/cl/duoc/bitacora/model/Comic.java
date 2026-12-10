package cl.duoc.bitacora.model;

public class Comic extends Producto implements Coleccionable {

    public static final String TIPO = "Comic";
    private static final int ANIO_LIMITE_COLECCION = 1990;
    private static final double RECARGO = 0.25;

    private String serie;
    private int numeroEdicion;

    public Comic(String titulo, int anio, double precioBase, int stock, String serie, int numeroEdicion) {
        super(titulo, anio, precioBase, stock);
        setSerie(serie);
        setNumeroEdicion(numeroEdicion);
    }

    public String getSerie() {
        return serie;
    }

    public void setSerie(String serie) {
        if (serie == null || serie.isBlank()) {
            throw new IllegalArgumentException("La serie no puede estar vacía.");
        }
        this.serie = serie.trim();
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        this.numeroEdicion = numeroEdicion;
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
