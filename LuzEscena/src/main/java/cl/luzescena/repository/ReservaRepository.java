package cl.luzescena.repository;

import cl.luzescena.dao.ReservaDAO;
import cl.luzescena.model.ReservaIluminacion;
import cl.luzescena.model.Organizador;
import java.util.ArrayList;

public class ReservaRepository {

    private ArrayList<ReservaIluminacion> reservas = new ArrayList<ReservaIluminacion>();
    private ArrayList<Organizador> organizadores = new ArrayList<Organizador>();

    private final ReservaDAO dao;

    public ReservaRepository(ReservaDAO dao) {
        this.dao = dao;
    }

    public void cargar() {
        reservas = new ArrayList<ReservaIluminacion>(dao.listar());
        organizadores = new ArrayList<Organizador>(dao.listarOrganizadores());
    }

    public ArrayList<ReservaIluminacion> obtenerReservas() {
        return new ArrayList<ReservaIluminacion>(reservas);
    }

    public ArrayList<Organizador> obtenerOrganizadores() {
        return new ArrayList<Organizador>(organizadores);
    }

    public boolean existeCodigo(String codigo) {
        for (ReservaIluminacion reserva : reservas) {
            if (reserva.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }
    public void agregar(ReservaIluminacion reserva) {
        if (existeCodigo(reserva.getCodigo())) {
            throw new IllegalArgumentException("ya existe una reserva con ese codigo");
        }
        dao.guardar(reserva);
        reservas.add(reserva);
    }

    public void actualizar(ReservaIluminacion reserva) {
        for (int i = 0; i < reservas.size(); i++) {
            if (reservas.get(i).getCodigo().equalsIgnoreCase(reserva.getCodigo())) {
                dao.actualizar(reserva);
                reservas.set(i, reserva);
                return;
            }
        }
        throw new IllegalArgumentException("rReseva no encontrada");
    }

    public void eliminar(ReservaIluminacion reserva) {
        if (reserva.estadoFinalizado()) {
            throw new IllegalArgumentException("Una reserva que ya finalizo no puede eliminarse");
        }
        dao.eliminar(reserva.getCodigo());
        reservas.remove(reserva);
    }

    public void agregarOrganizador(Organizador organizador) {
        for (Organizador actual : organizadores) {
            if (actual.getCodigo().equalsIgnoreCase(organizador.getCodigo())){
                throw new IllegalArgumentException("El organizador ya existe");
            }
        }
        dao.guardarOrganizador(organizador);
        organizadores.add(organizador);
    }

    public ArrayList<ReservaIluminacion> buscar(String texto){
        ArrayList<ReservaIluminacion> resultado = new ArrayList<ReservaIluminacion>();

        if (texto == null || texto.isBlank()) {
            return obtenerReservas();
        }
        texto = texto.toLowerCase();
        for (ReservaIluminacion reserva : reservas) {
            if (reserva.getCodigo().toLowerCase().contains(texto) || reserva.getOrganizador().getNombre().toLowerCase().contains(texto)){
                resultado.add(reserva);
            }
        }
        return resultado;
    }
}
