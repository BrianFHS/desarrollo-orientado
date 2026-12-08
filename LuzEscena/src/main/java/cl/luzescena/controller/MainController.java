package cl.luzescena.controller;

import cl.luzescena.model.ReservaIluminacion;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<ReservaIluminacion> tablaReservas;

    @FXML
    private TableColumn<ReservaIluminacion, String> colCodigo;

    @FXML
    private TableColumn<ReservaIluminacion, String> colTipo;

    @FXML
    private TableColumn<ReservaIluminacion, String> colOrganizador;

    @FXML
    private TableColumn<ReservaIluminacion, String> colEstado;

    @FXML
    private TableColumn<ReservaIluminacion, Number> colValor;

    @FXML
    private Label lblEstado;

    @FXML
    private void abrirFormulario(){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/formulario_reserva.fxml"));

            Stage ventana = new Stage();
            ventana.setTitle("Nueva reserva");
            ventana.setScene(new Scene(loader.load()));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

        } catch(IOException error){
            lblEstado.setText("Error al abrir formulario");

            new Alert(Alert.AlertType.ERROR, error.getMessage()).showAndWait();
        }

    }

    private final ObservableList<ReservaIluminacion> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize(){
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));

        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));

        colOrganizador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrganizador().getNombre()));

        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));

        colValor.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularValor()));

        tablaReservas.setItems(datos);
        lblEstado.setText("Aplicación");
    }
}