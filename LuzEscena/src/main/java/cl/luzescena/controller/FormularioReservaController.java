package cl.luzescena.controller;
import cl.luzescena.model.Organizador;
import cl.luzescena.repository.ReservaRepository;
import cl.luzescena.model.FocoLED;
import cl.luzescena.model.Proyector;
import cl.luzescena.model.ReservaIluminacion;
import javafx.scene.control.Label;
import java.util.ArrayList;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class FormularioReservaController {

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtPotencia;

    @FXML
    private ComboBox<String> cmbMontaje;

    @FXML
    private ComboBox<String> cmbResolucion;

    @FXML
    private ComboBox<String> cmbSoporte;

   @FXML
   private Button btnCancelar;

    @FXML
    private ComboBox<Organizador> cmbOrganizador;

    @FXML
    public void initialize(){
        cmbTipo.getItems().addAll(
            "FocoLED", "Proyector");

        cmbMontaje.getItems().addAll(
                "Básico", "Reforzado");

        cmbResolucion.getItems().addAll(
                "HD", "Full HD");

        cmbSoporte.getItems().addAll(
                "Mesa", "Tripode");

        cmbTipo.getSelectionModel().selectFirst();
        cmbMontaje.getSelectionModel().selectFirst();
        cmbResolucion.getSelectionModel().selectFirst();
        cmbSoporte.getSelectionModel().selectFirst();

        cmbTipo.setOnAction(event -> actualizarCampos());
        actualizarCampos();
    }

    private ReservaRepository repository;
    private ReservaIluminacion reservaEditar;

    public void setRepository(
            ReservaRepository repository
    ) {
        this.repository = repository;

        setOrganizadores(
                repository.obtenerOrganizadores()
        );
    }

    public void setReservaEditar(ReservaIluminacion reserva) {
        this.reservaEditar = reserva;

        txtCodigo.setText(reserva.getCodigo());
        txtCodigo.setDisable(true);

        txtDescripcion.setText(reserva.getDescripcion());
        txtJornadas.setText(String.valueOf(reserva.getCantidadJornadas()));

        cmbTipo.setValue(reserva.getTipo());
        cmbTipo.setDisable(true);

        for (Organizador organizador : cmbOrganizador.getItems()) {
            if (organizador.getCodigo().equalsIgnoreCase(reserva.getOrganizador().getCodigo())) {
                cmbOrganizador.setValue(organizador);
            }
        }

        if (reserva instanceof FocoLED) {
            FocoLED foco = (FocoLED) reserva;
            txtPotencia.setText(String.valueOf(foco.getPotenciaWatts()));
            cmbMontaje.setValue(foco.getMontaje());

        } else if (reserva instanceof Proyector) {
            Proyector proyector = (Proyector) reserva;
            cmbResolucion.setValue(proyector.getResolucion());
            cmbSoporte.setValue(proyector.getSoporte());
        }

        actualizarCampos();
    }

    private void actualizarCampos(){
        boolean isFoco = "FocoLED".equals(cmbTipo.getValue());

        txtPotencia.setDisable(!isFoco);
        cmbMontaje.setDisable(!isFoco);

        cmbResolucion.setDisable(isFoco);
        cmbSoporte.setDisable(isFoco);
    }

    public void setOrganizadores(
            ArrayList<Organizador> organizadores
    ) {
        cmbOrganizador.getItems().setAll(organizadores
        );

        if (!organizadores.isEmpty()) {
            cmbOrganizador.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void guardar() {
        try {
            Organizador organizador;

            String codigoOrganizador = txtCodigoOrganizador.getText().trim();

            String nombreOrganizador = txtNombreOrganizador.getText().trim();

            String correoOrganizador = txtCorreoOrganizador.getText().trim();

            boolean nuevoOrganizador = !codigoOrganizador.isBlank() || !nombreOrganizador.isBlank() || !correoOrganizador.isBlank();

            if (nuevoOrganizador) {
                organizador = new Organizador(codigoOrganizador, nombreOrganizador, correoOrganizador
                );

                repository.agregarOrganizador(organizador);

            } else {
                organizador = cmbOrganizador.getValue();

                if (organizador == null) {
                    throw new IllegalArgumentException("Seleccione un organizador");
                }
            }

            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();

            int jornadas = Integer.parseInt(txtJornadas.getText().trim());

            if (reservaEditar == null) {
                ReservaIluminacion reserva;

                if ("FocoLED".equals(cmbTipo.getValue())) {int potencia = Integer.parseInt(txtPotencia.getText().trim());

                    reserva = new FocoLED(codigo, descripcion, jornadas, organizador, potencia, cmbMontaje.getValue());

                } else {
                    reserva = new Proyector(codigo, descripcion, jornadas, organizador, cmbResolucion.getValue(), cmbSoporte.getValue());
                }

                repository.agregar(reserva);

            } else {
                reservaEditar.setDescripcion(descripcion);
                reservaEditar.setCantidadJornadas(jornadas);
                reservaEditar.setOrganizador(organizador);

                if (reservaEditar instanceof FocoLED) {
                    FocoLED foco = (FocoLED) reservaEditar;

                    int potencia =
                            Integer.parseInt(txtPotencia.getText().trim());

                    foco.setPotenciaWatts(potencia);
                    foco.setMontaje(cmbMontaje.getValue());

                } else if (reservaEditar instanceof Proyector) {
                    Proyector proyector = (Proyector) reservaEditar;
                    proyector.setResolucion(cmbResolucion.getValue());
                    proyector.setSoporte(cmbSoporte.getValue());
                }

                repository.actualizar(reservaEditar);
            }

            Stage ventana = (Stage) btnGuardar.getScene().getWindow();
            ventana.close();

        } catch (NumberFormatException error) {
            String mensaje = "Jornadas y potencia deben ser números";

            lblMensaje.setText(mensaje);

            new Alert(
                    Alert.AlertType.ERROR,
                    mensaje
            ).showAndWait();

        } catch (Exception error) {
            lblMensaje.setText(error.getMessage());

            new Alert(
                    Alert.AlertType.ERROR,
                    error.getMessage()
            ).showAndWait();
        }
    }

    @FXML
    private void cancelar(){
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    @FXML
    private TextField txtCodigo, txtDescripcion, txtJornadas;

    @FXML
    private TextField txtCodigoOrganizador;
    @FXML
    private TextField txtNombreOrganizador;
    @FXML
    private TextField txtCorreoOrganizador;

    @FXML
    private Button btnGuardar;

    @FXML
    private Label lblMensaje;

}
