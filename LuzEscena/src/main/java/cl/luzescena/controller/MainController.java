package cl.luzescena.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    @FXML
    private Label lblEstado;

    @FXML
    public void initialize(){
        lblEstado.setText("Aplicación lista");
    }
}
