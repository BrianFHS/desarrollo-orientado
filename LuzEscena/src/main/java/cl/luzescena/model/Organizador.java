package cl.luzescena.model;

public class Organizador {
    private final String codigo;
    private String nombre;
    private String correo;

    public Organizador(String codigo, String nombre, String correo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")){
            throw new IllegalArgumentException("El código debe tener formato ENT-0001");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre del organizador es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()){
            throw new IllegalArgumentException("El correo del organizador es obligatorio");
        }
        correo = correo.trim();

        if (!correo.contains("@") || !correo.contains(".")){
            throw new IllegalArgumentException("El correo debe contener @ y un punto");
        }
        this.correo = correo;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
