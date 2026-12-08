package cl.luzescena.dao;

import cl.luzescena.database.ConexionMySQL;
import cl.luzescena.model.FocoLED;
import cl.luzescena.model.Organizador;
import cl.luzescena.model.Proyector;
import cl.luzescena.model.ReservaIluminacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaMySQLDAO implements ReservaDAO {

    @Override
    public List<ReservaIluminacion> listar() {
        List<ReservaIluminacion> lista = new ArrayList<ReservaIluminacion>();

        String sql =
                "SELECT r.codigo, r.descripcion, "
                        + "r.cantidad_jornadas, r.estado, "
                        + "o.codigo AS codigo_organizador, "
                        + "o.nombre, o.correo, "
                        + "f.potencia_watts, f.montaje, "
                        + "p.resolucion, p.soporte, "
                        + "f.codigo_reserva AS codigo_foco, "
                        + "p.codigo_reserva AS codigo_proyector "
                        + "FROM reservas_iluminacion r "
                        + "JOIN organizadores o "
                        + "ON r.codigo_organizador = o.codigo "
                        + "LEFT JOIN focos_led f "
                        + "ON r.codigo = f.codigo_reserva "
                        + "LEFT JOIN proyectores p "
                        + "ON r.codigo = p.codigo_reserva "
                        + "ORDER BY r.codigo";

        try (
                Connection conexion = ConexionMySQL.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
                ){
            while (resultado.next()) {
                Organizador organizador = new Organizador(resultado.getString("codigo_organizador"), resultado.getString("nombre"), resultado.getString("correo"));

                ReservaIluminacion reserva;

                if(resultado.getString("codigo_foco") != null){
                    reserva = new FocoLED(resultado.getString("codigo"), resultado.getString("descripcion"), resultado.getInt("cantidad_jornadas"), organizador, resultado.getInt("potencia_watts"), resultado.getString("montaje"));
                } else if (
                        resultado.getString("codigo_proyector") != null
                ) {
                    reserva = new Proyector(resultado.getString("codigo"), resultado.getString("descripcion"), resultado.getInt("cantidad_jornadas"), organizador, resultado.getString("resolucion"), resultado.getString("soporte"));
                } else {
                    throw new PersistenciaException("Reserva sin subtipo");
                }
                String estado = resultado.getString("estado");

                if(estado.equals(ReservaIluminacion.ESTADO_PROCESO)){
                    reserva.avanzarEstado();
                } else if(estado.equals(ReservaIluminacion.ESTADO_FINALIZADO)){
                    reserva.avanzarEstado();
                    reserva.avanzarEstado();
                }
                lista.add(reserva);
            }
        } catch (SQLException error) {
            throw new PersistenciaException("Error al listar Reservas", error);
        }
        return lista;
    }

    @Override
    public void guardar(ReservaIluminacion reserva) {
        String sqlReserva = "INSERT INTO reservas_iluminacion "
                        + "(codigo, descripcion, cantidad_jornadas, "
                        + "estado, codigo_organizador) "
                        + "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conexion =
                        ConexionMySQL.getConnection()
        ) {

            try (
                    PreparedStatement sentencia = conexion.prepareStatement(sqlReserva)
                    ){
                sentencia.setString(1, reserva.getCodigo());
                sentencia.setString(2, reserva.getDescripcion());
                sentencia.setInt(3, reserva.getCantidadJornadas());
                sentencia.setString(4, reserva.getEstado());
                sentencia.setString(5, reserva.getOrganizador().getCodigo());

                if (sentencia.executeUpdate() != 1) {
                    throw new SQLException("Error al guardar Reserva");
                }
            }
            if (reserva instanceof FocoLED) {
                FocoLED foco = (FocoLED) reserva;

                String sqlFoco = "INSERT INTO focos_led "
                                + "(codigo_reserva, potencia_watts, montaje) "
                                + "VALUES (?, ?, ?)";

                try(
                        PreparedStatement sentencia = conexion.prepareStatement(sqlFoco)
                        ) {
                    sentencia.setString(1, foco.getCodigo());
                    sentencia.setInt(2, foco.getPotenciaWatts());
                    sentencia.setString(3, foco.getMontaje());

                    if (sentencia.executeUpdate() != 1){
                        throw new SQLException("No se guardo el FocoLED");
                    }
                }
            } else if (reserva instanceof Proyector) {
                Proyector proyector = (Proyector) reserva;

                String sqlProyector = "INSERT INTO proyectores "
                                      + "(codigo_reserva, resolucion, soporte) "
                                      + "VALUES (?, ?, ?)";

                try (
                        PreparedStatement sentencia = conexion.prepareStatement(sqlProyector)
                        ) {
                    sentencia.setString(1, proyector.getCodigo());
                    sentencia.setString(2, proyector.getResolucion());
                    sentencia.setString(3, proyector.getSoporte());

                    if (sentencia.executeUpdate() !=1) {
                        throw new SQLException("No se guardo el proyector");
                    }
                }
            } else {
                throw new IllegalArgumentException("Tipo de reserva desconocida");
            }
        } catch (SQLException error) {
            throw new PersistenciaException(
                    "Error al guardar Reserva",
                    error
            );
        }
    }

    @Override
    public void actualizar(ReservaIluminacion reserva) {
        String sqlReserva = "UPDATE reservas_iluminacion SET "
                + "descripcion=?, cantidad_jornadas=?, estado=?, "
                + "codigo_organizador=? WHERE codigo=?";

        try(
                Connection conexion = ConexionMySQL.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sqlReserva)
                ) {
            sentencia.setString(1, reserva.getDescripcion());
            sentencia.setInt(2, reserva.getCantidadJornadas());
            sentencia.setString(3, reserva.getEstado());
            sentencia.setString(4, reserva.getOrganizador().getCodigo());
            sentencia.setString(5, reserva.getCodigo());

            if (sentencia.executeUpdate() != 1){
                throw new PersistenciaException("Reserva no encontrada");
            }
            if (reserva instanceof FocoLED) {
                FocoLED foco = (FocoLED) reserva;

                String sqlFoco = "UPDATE focos_led SET "
                                + "potencia_watts=?, montaje=? "
                                + "WHERE codigo_reserva=?";

                try(
                        PreparedStatement actualizarFoco = conexion.prepareStatement(sqlFoco)
                        ) {
                    actualizarFoco.setInt(1, foco.getPotenciaWatts());
                    actualizarFoco.setString(2, foco.getMontaje());
                    actualizarFoco.setString(3, foco.getCodigo());

                    if (actualizarFoco.executeUpdate() != 1){
                        throw new PersistenciaException("Foco no encontrado");
                    }
                }
            } else if (reserva instanceof Proyector) {
                Proyector proyector = (Proyector) reserva;

                String sqlProyector = "UPDATE proyectores SET "
                                    + "resolucion=?, soporte=? "
                                    + "WHERE codigo_reserva=?";

                try (
                        PreparedStatement actualizarProyector = conexion.prepareStatement(sqlProyector)
                        ){
                    actualizarProyector.setString(1, proyector.getResolucion());
                    actualizarProyector.setString(2, proyector.getSoporte());
                    actualizarProyector.setString(3, proyector.getCodigo());

                    if (actualizarProyector.executeUpdate() != 1){
                        throw new PersistenciaException("Proyector no encontrado");
                    }
                }
            } else {
                throw new IllegalArgumentException("Tipo de reserva desconocida");
            }
        } catch (SQLException error) {
            throw new PersistenciaException("Error al actualizar Reserva", error);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sqlFoco = "DELETE FROM focos_led "
                        + "WHERE codigo_reserva=?";

        String sqlProyector = "DELETE FROM proyectores "
                            + "WHERE codigo_reserva=?";

        String sqlReserva = "DELETE FROM reservas_iluminacion "
                            + "WHERE codigo=?";

        try (
                Connection conexion = ConexionMySQL.getConnection();
                PreparedStatement eliminarFoco = conexion.prepareStatement(sqlFoco);
                PreparedStatement eliminarProyector = conexion.prepareStatement(sqlProyector);
                PreparedStatement eliminarReserva = conexion.prepareStatement(sqlReserva);
                ) {

            eliminarFoco.setString(1, codigo);
            eliminarFoco.executeUpdate();

            eliminarProyector.setString(1, codigo);
            eliminarProyector.executeUpdate();

            eliminarReserva.setString(1,codigo);
            if (eliminarReserva.executeUpdate() != 1) {
                throw new PersistenciaException("Reserva no encontrada");
            }
        } catch (SQLException error) {
            throw new PersistenciaException("Error al eliminar Reserva", error);
        }
    }

    @Override
    public List<Organizador> listarOrganizadores() {
        List<Organizador> lista = new ArrayList<Organizador>();

        String sql = "SELECT codigo, nombre, correo " + "FROM organizadores " + "ORDER BY codigo";

        try (
                Connection conexion = ConexionMySQL.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()
        ){
            while (resultado.next()) {
                Organizador organizador = new Organizador(resultado.getString("codigo"), resultado.getString("nombre"), resultado.getString("correo"));
                lista.add(organizador);
            }
        } catch (SQLException error){
            throw new PersistenciaException("Error al listar organizadores", error);
        }
        return lista;
    }

    @Override
    public void guardarOrganizador(Organizador organizador) {
        String sql = "INSERT INTO organizadores " + "(codigo, nombre, correo) " + "VALUES (?, ?, ?)";
        try (
                Connection conexion = ConexionMySQL.getConnection();
                PreparedStatement sentencia = conexion.prepareStatement(sql)
        ) {
            sentencia.setString(1, organizador.getCodigo());
            sentencia.setString(2, organizador.getNombre());
            sentencia.setString(3, organizador.getCorreo());

            int filas = sentencia.executeUpdate();
            if (filas != 1){
                throw new PersistenciaException("No se pudo guardar el organizador");
            }
        } catch (SQLException error){
            throw new PersistenciaException("Error al guardar organizador", error);
        }
    }
}
