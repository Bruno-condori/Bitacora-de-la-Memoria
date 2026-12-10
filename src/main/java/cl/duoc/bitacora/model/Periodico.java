package cl.duoc.bitacora.model;

public class Periodico extends Producto implements Coleccionable {

    public static final String TIPO = "Periódico";
    private static final double RECARGO = 0.20;

    private String nombreDiario;
    private boolean edicionRescatada;

    public Periodico(String titulo, int anio, double precioBase, int stock,
                     String nombreDiario, boolean edicionRescatada) {
        super(titulo, anio, precioBase, stock);
        setNombreDiario(nombreDiario);
        this.edicionRescatada = edicionRescatada;
    }

    public String getNombreDiario() {
        return nombreDiario;
    }

    public void setNombreDiario(String nombreDiario) {
        if (nombreDiario == null || nombreDiario.isBlank()) {
            throw new IllegalArgumentException("El nombre del diario no puede estar vacío.");
        }
        this.nombreDiario = nombreDiario.trim();
    }

    public boolean isEdicionRescatada() {
        return edicionRescatada;
    }

    public void setEdicionRescatada(boolean edicionRescatada) {
        this.edicionRescatada = edicionRescatada;
    }

    @Override
    public boolean esDeColeccion() {
        return edicionRescatada;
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