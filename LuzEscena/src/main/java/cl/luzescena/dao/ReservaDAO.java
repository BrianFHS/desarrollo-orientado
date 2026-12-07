package cl.luzescena.dao;

import cl.luzescena.model.ReservaIluminacion;
import cl.luzescena.model.Organizador;

import java.util.List;

public interface ReservaDAO {
    List<ReservaIluminacion> listar();
    void guardar(ReservaIluminacion reserva);
    void actualizar(ReservaIluminacion reserva);
    void eliminar(String codigo);
    List<Organizador> listarOrganizadores();
    void guardarOrganizador(Organizador organizador);
}
