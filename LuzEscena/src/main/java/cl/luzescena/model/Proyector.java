package cl.luzescena.model;

public class Proyector extends ReservaIluminacion{

    private String resolucion;
    private String soporte;

    public Proyector(
            String codigo,
            String descripcion,
            int cantidadJornadas,
            Organizador organizador,
            String resolucion,
            String soporte
    ){
        super(codigo, descripcion, cantidadJornadas, organizador);
        setResolucion(resolucion);
        setSoporte(soporte);
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        validarEdicion();
        if (resolucion == null || (!resolucion.equalsIgnoreCase("HD") && !resolucion.equalsIgnoreCase("Full HD"))) {

            throw new IllegalArgumentException("La resolución debe ser HD o Full HD");
        }
        this.resolucion = resolucion;
    }

    public String getSoporte() {
        return soporte;
    }

    public void setSoporte(String soporte) {
        validarEdicion();
        if (soporte == null || (!soporte.equalsIgnoreCase("Mesa") && !soporte.equalsIgnoreCase("Tripode"))) {

            throw new IllegalArgumentException("El soporte debe ser una Mesa o Tripode");
        }
        this.soporte = soporte;
    }

    @Override
    public double calcularValor() {
        double tarifaResolucion;
        double recargoSoporte;

        if (resolucion.equalsIgnoreCase("HD")) {
            tarifaResolucion = 2000;
        }else{
            tarifaResolucion = 3500;
        }

        if (soporte.equalsIgnoreCase("Mesa")) {
            recargoSoporte = 0;
        }else {
            recargoSoporte = 500;
        }
        return getCantidadJornadas() * (tarifaResolucion + recargoSoporte);
    }

    @Override
    public String getTipo() {
        return "Proyector";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " Proyector " + getDescripcion() + " " + resolucion + " " + soporte;
    }
}
