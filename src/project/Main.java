/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML.java to edit this template
 */
package project;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import project.business.service.UserServices;
import project.persistence.dao.UserDAO;
import project.persistence.database.Session;
import project.persistence.dto.UserDTO;

/**
 *
 * @author josem
 */
public class Main extends Application {
    
    private final UserServices userServices = new UserServices(new UserDAO());
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        UserDTO user = userServices.login("tutoradmin01", "ctutoradmin01");
        Session.getInstance().startSession(user.getUserRole());
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/project/aplication/view/ScheduleFXML.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            primaryStage.setTitle("Sistema Gestor de Tutorías");
            primaryStage.setScene(scene);
            primaryStage.sizeToScene();
            primaryStage.show();
        } catch (IOException ioex) {
            ioex.printStackTrace();
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
