package com.project.app;

import java.time.LocalDate;

import com.project.controller.ProjectController;
import com.project.dao.ProjektDAO;
import com.project.dao.ProjektDAOImpl;
import com.project.datasource.DbInitializer;
import com.project.model.Projekt;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ProjectClientApplication extends Application {

    private Parent root;
    private FXMLLoader loader;

    public static void main(String[] args) {

        DbInitializer.init();

        ProjektDAO dao = new ProjektDAOImpl();

        dao.setProjekt(
                new Projekt(
                        "Projekt 2",
                        "Opis 2",
                        null,
                        LocalDate.now()));

        dao.setProjekt(
                new Projekt(
                        "Projekt 3",
                        "Opis 3",
                        null,
                        LocalDate.now()));

        dao.setProjekt(
                new Projekt(
                        "Projekt 4",
                        "Opis 4",
                        null,
                        LocalDate.now()));

        dao.setProjekt(
                new Projekt(
                        "Projekt 5",
                        "Opis 5",
                        null,
                        LocalDate.now()));
        
        dao.setProjekt(
                new Projekt(
                        "Projekt 6",
                        "Opis 6",
                        null,
                        LocalDate.now()));
        
        dao.setProjekt(
                new Projekt(
                        "Projekt 7",
                        "Opis 7",
                        null,
                        LocalDate.now()));
        
        dao.setProjekt(
                new Projekt(
                        "Projekt 8",
                        "Opis 8",
                        null,
                        LocalDate.now()));

        launch(ProjectClientApplication.class, args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        loader = new FXMLLoader();

        loader.setLocation(
                getClass().getResource("/fxml/ProjectFrame.fxml"));

        ProjektDAO projektDAO = new ProjektDAOImpl();

        loader.setControllerFactory(
                controllerClass ->
                        new ProjectController(projektDAO));

        root = loader.load();

        primaryStage.setTitle("Projekty");

        Scene scene = new Scene(root);

        scene.getStylesheets().add(
                getClass()
                        .getResource("/css/application.css")
                        .toExternalForm());

        ProjectController controller = loader.getController();

        primaryStage.setOnCloseRequest(event -> {

            controller.shutdown();

            Platform.exit();
        });

        primaryStage.setScene(scene);

        primaryStage.sizeToScene();

        primaryStage.show();
    }
}