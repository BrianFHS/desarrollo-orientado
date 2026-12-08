package cl.luzescena.controller;

import cl.luzescena.model.ReservaIluminacion;
import cl.luzescena.repository.ReservaRepository;
import javafx.scene.control.TableRow;

import javafx.beans.property.SimpleDoubleProperty;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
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

    private ReservaRepository repository;

    @FXML
    private void abrirFormulario(){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/form-reserva-view.fxml"));

            Stage ventana = new Stage();
            ventana.setTitle("Nueva reserva");
            ventana.setScene(new Scene(loader.load()));
            FormularioReservaController controller =
                    loader.getController();

            controller.setRepository(repository);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();
            cargarDatos();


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
        tablaReservas.setRowFactory(tabla -> new TableRow<ReservaIluminacion>() {

            @Override
            protected void updateItem(ReservaIluminacion reserva, boolean vacia) {
                super.updateItem(reserva, vacia);

                if (vacia || reserva == null) {
                    setStyle("");

                } else if (reserva.getEstado().equals("PENDIENTE")) {
                    setStyle("-fx-background-color: #fff3bf;" + "-fx-text-background-color: black;");

                } else if (reserva.getEstado().equals("EN PROCESO")) {
                    setStyle("-fx-background-color: #cfe8ff;" + "-fx-text-background-color: black;");

                } else {
                    setStyle("-fx-background-color: #d3f9d8;" + "-fx-text-background-color: black;");
                }
            }
        });
        lblEstado.setText("Aplicación");
    }

    public void setRepository(
            ReservaRepository repository
    ) {
        this.repository = repository;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repository.cargar();

            datos.setAll(
                    repository.obtenerReservas()
            );

            lblEstado.setText(
                    "Reservas cargadas: " + datos.size()
            );

        } catch (Exception error) {
            lblEstado.setText(
                    "Error al cargar reservas"
            );
        }
    }

    @FXML
    private void buscar() {
        datos.setAll(
                repository.buscar(txtBuscar.getText())
        );

        lblEstado.setText(
                "Reservas encontradas: " + datos.size()
        );
    }

    @FXML
    private void eliminar() {
        ReservaIluminacion reserva =
                tablaReservas.getSelectionModel().getSelectedItem();

        if (reserva == null) {
            lblEstado.setText("Seleccione una reserva");
            return;
        }

        if (reserva.estadoFinalizado()) {
            lblEstado.setText("Una reserva finalizada no puede eliminarse");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar reserva");
        confirmacion.setContentText("¿Desea eliminar la reserva " + reserva.getCodigo() + "?");

        ButtonType respuesta = confirmacion
                .showAndWait()
                .orElse(ButtonType.CANCEL);

        if (respuesta != ButtonType.OK) {
            lblEstado.setText("Eliminación cancelada");
            return;
        }

        try {
            repository.eliminar(reserva);
            cargarDatos();
            lblEstado.setText("Reserva eliminada");

        } catch (Exception error) {
            lblEstado.setText(error.getMessage());
        }
    }

    @FXML
    private void avanzarEstado() {
        ReservaIluminacion reserva =
                tablaReservas.getSelectionModel().getSelectedItem();

        if (reserva == null) {
            lblEstado.setText("Seleccione una reserva");
            return;
        }

        try {
            reserva.avanzarEstado();
            repository.actualizar(reserva);
            cargarDatos();

            lblEstado.setText(
                    "Nuevo estado: " + reserva.getEstado()
            );

        } catch (Exception error) {
            lblEstado.setText(error.getMessage());
        }
    }

    @FXML
    private void editar() {
        ReservaIluminacion reserva = tablaReservas.getSelectionModel().getSelectedItem();

        if (reserva == null) {
            lblEstado.setText("Seleccione una reserva");
            return;
        }

        if (reserva.estadoFinalizado()) {
            lblEstado.setText("Una reserva finalizada no puede modificarse");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/form-reserva-view.fxml"));

            Stage ventana = new Stage();
            ventana.setTitle("Editar reserva");
            ventana.setScene(new Scene(loader.load()));

            FormularioReservaController controller = loader.getController();

            controller.setRepository(repository);
            controller.setReservaEditar(reserva);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            cargarDatos();

        } catch (IOException error) {
            lblEstado.setText("Error al abrir formulario");
        }
    }
}