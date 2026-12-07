package cl.luzescena.model;

public abstract class ReservaIluminacion implements Resumible{

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_PROCESO = "EN PROCESO";
    public static final String ESTADO_FINALIZADO = "FINALIZADO";

    private final String codigo;
    private String descripcion;
    private int cantidadJornadas;
    private String estado;
    private Organizador organizador;

    protected ReservaIluminacion(
            String codigo, String descripcion, int cantidadJornadas, Organizador organizador
    ) {
        if(codigo == null || !codigo.matches("LUZ-\\d{4}")){
            throw new IllegalArgumentException(
                    "El código debe tener formato LUZ-000*"
            );
        }

        this.codigo = codigo;
        setDescripcion(descripcion);
        setCantidadJornadas(cantidadJornadas);
        setOrganizador(organizador);
        this.estado = ESTADO_PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()){
            throw new IllegalArgumentException(
                    "La descripcion es obligatoria"
            );
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadJornadas() {
        return cantidadJornadas;
    }

    public void setCantidadJornadas(int cantidadJornadas) {
        if (cantidadJornadas < 1 || cantidadJornadas > 100){
            throw new IllegalArgumentException(
                    "La cantidad de jornadas debe estar entre 1 y 100"
            );
        }
        this.cantidadJornadas = cantidadJornadas;
    }

    public String getEstado() {
        return estado;
    }

    public Organizador getOrganizador() {
        return organizador;
    }

    public void setOrganizador(Organizador organizador) {
        if (organizador == null){
            throw new IllegalArgumentException(
                    "El organizador es obligatoria"
            );
        }
        this.organizador = organizador;
    }

    public abstract double calcularValor();

    public abstract String getTipo();
}
