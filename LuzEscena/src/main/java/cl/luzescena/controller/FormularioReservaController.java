package cl.luzescena.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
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

    private void actualizarCampos(){
        boolean isFoco = "FocoLED".equals(cmbTipo.getValue());

        txtPotencia.setDisable(!isFoco);
        cmbMontaje.setDisable(!isFoco);

        cmbResolucion.setDisable(isFoco);
        cmbSoporte.setDisable(isFoco);
    }

    @FXML
    private void cancelar(){
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

}
