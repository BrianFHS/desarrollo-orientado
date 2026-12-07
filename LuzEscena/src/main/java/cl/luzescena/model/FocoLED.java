package cl.luzescena.model;

public class FocoLED extends ReservaIluminacion{

    private int potenciaWatts;
    private String montaje;

    public FocoLED(
            String codigo,
            String descripcion,
            int cantidadJornadas,
            Organizador organizador,
            int potenciaWatts,
            String montaje
    ) {
        super(codigo, descripcion, cantidadJornadas, organizador);
        setPotenciaWatts(potenciaWatts);
        setMontaje(montaje);
    }
    public int getPotenciaWatts() {
        return potenciaWatts;
    }

    public void setPotenciaWatts(int potenciaWatts) {
        validarEdicion();
        if (potenciaWatts < 1 || potenciaWatts > 500) {
            throw new IllegalArgumentException(
                    "La potencia debe ser entre 1 y 500 watts"
            );
        }
        this.potenciaWatts = potenciaWatts;
    }

    public String getMontaje() {
        return montaje;
    }

    public void setMontaje(String montaje) {
        validarEdicion();
        if (montaje == null || (!montaje.equalsIgnoreCase("Básico") &&
                !montaje.equalsIgnoreCase("Reforzado"))) {

        throw new IllegalArgumentException(
                "El montaje deber ser Básico o Reforzado"
        );
        }
        this.montaje = montaje;
    }

    @Override
    public double calcularValor() {
        double tarifa;

        if (montaje.equalsIgnoreCase("Básico")){
            tarifa = 50;
        }else {
            tarifa = 150;
        }
        return getCantidadJornadas() * potenciaWatts * tarifa;
    }

    @Override
    public String getTipo() {
        return "FocoLED";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " FocoLED " + getDescripcion() + " " + potenciaWatts + " watts " + montaje;
    }
}
