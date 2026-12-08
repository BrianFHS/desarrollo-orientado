package cl.luzescena.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.luzescena.controller.MainController;
import cl.luzescena.dao.ReservaDAO;
import cl.luzescena.dao.ReservaMySQLDAO;
import cl.luzescena.repository.ReservaRepository;

public class App extends Application {
    @Override public void start(Stage stage)throws Exception{
        FXMLLoader loader=new FXMLLoader(App.class.getResource("/view/main-view.fxml"));
        Scene scene=new Scene(loader.load());
        ReservaDAO dao = new ReservaMySQLDAO();
        ReservaRepository repository =
                new ReservaRepository(dao);

        MainController controller =
                loader.getController();

        controller.setRepository(repository);

        stage.setScene(scene);
        stage.setTitle("LuzEscena");
        stage.show();
    }
    public static void main(String[] args){launch(args);}
}

