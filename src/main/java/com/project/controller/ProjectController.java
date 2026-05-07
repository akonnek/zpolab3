package com.project.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.project.dao.ProjektDAO;
import com.project.model.Projekt;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.scene.control.Label;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javafx.scene.control.ButtonType;

import javafx.scene.input.MouseEvent;

public class ProjectController {

    private static final Logger logger =
            LoggerFactory.getLogger(ProjectController.class);

    // Stronicowanie i wyszukiwanie
    private String search4;
    private Integer pageNo;
    private Integer pageSize;

    // Dane tabeli
    private ObservableList<Projekt> projekty;

    // Wątki i DAO
    private ExecutorService wykonawca;
    private ProjektDAO projektDAO;

    // GUI
    @FXML
    private ChoiceBox<Integer> cbPageSizes;

    @FXML
    private TableView<Projekt> tblProjekt;

    @FXML
    private TableColumn<Projekt, Integer> colId;

    @FXML
    private TableColumn<Projekt, String> colNazwa;

    @FXML
    private TableColumn<Projekt, String> colOpis;

    @FXML
    private TableColumn<Projekt, LocalDateTime> colDataCzasUtworzenia;

    @FXML
    private TableColumn<Projekt, LocalDate> colDataOddania;
    
    @FXML
    private Label lblPageNo;

    @FXML
    private TextField txtSzukaj;

    @FXML
    private Button btnDalej;

    @FXML
    private Button btnWstecz;

    @FXML
    private Button btnPierwsza;

    @FXML
    private Button btnOstatnia;

    public ProjectController(ProjektDAO projektDAO) {

        this.projektDAO = projektDAO;

        wykonawca = Executors.newFixedThreadPool(1);
    }

    @FXML
    public void initialize() {

        search4 = "";
        pageNo = 0;
        pageSize = 10;

        cbPageSizes.getItems().addAll(5, 10, 20, 50, 100);
        cbPageSizes.setValue(pageSize);

        colId.setCellValueFactory(
                new PropertyValueFactory<Projekt, Integer>("projektId"));

        colNazwa.setCellValueFactory(
                new PropertyValueFactory<Projekt, String>("nazwa"));

        colOpis.setCellValueFactory(
                new PropertyValueFactory<Projekt, String>("opis"));

        colDataCzasUtworzenia.setCellValueFactory(
                new PropertyValueFactory<Projekt, LocalDateTime>(
                        "dataCzasUtworzenia"));

        colDataOddania.setCellValueFactory(
                new PropertyValueFactory<Projekt, LocalDate>(
                        "dataOddania"));

        projekty = FXCollections.observableArrayList();

        tblProjekt.setItems(projekty);

        wykonawca.execute(() ->
                loadPage(search4, pageNo, pageSize));

        logger.info("Inicjalizacja kontrolera");
        
        cbPageSizes.setOnAction(event -> {

            pageSize = cbPageSizes.getValue();

            pageNo = 0;

            wykonawca.execute(() ->
                    loadPage(search4, pageNo, pageSize));
        });
    }

    private void loadPage(String search4,
                          Integer pageNo,
                          Integer pageSize) {

        try {

            final List<Projekt> projektList = new ArrayList<>();

            if (search4 != null && !search4.isEmpty()) {

                projektList.addAll(
                        projektDAO.getProjektyWhereNazwaLike(
                                search4,
                                pageNo * pageSize,
                                pageSize));

            } else {

                projektList.addAll(
                        projektDAO.getProjekty(
                                pageNo * pageSize,
                                pageSize));
            }

            Platform.runLater(() -> {

                projekty.clear();

                projekty.addAll(projektList);
                
                lblPageNo.setText("strona " + (pageNo + 1));
            });

        } catch (RuntimeException e) {

            String errMsg =
                    "Błąd podczas pobierania listy projektów.";

            logger.error(errMsg, e);

            String errDetails =
                    e.getCause() != null
                            ? e.getMessage()
                            + "\n"
                            + e.getCause().getMessage()
                            : e.getMessage();

            Platform.runLater(() ->
                    showError(errMsg, errDetails));
        }
    }
    
    private int getLastPageNo() {

        int rowsNumber;

        if (search4 != null && !search4.isEmpty()) {

            rowsNumber =
                    projektDAO.getRowsNumberWhereNazwaLike(
                            search4);

        } else {

            rowsNumber =
                    projektDAO.getRowsNumber();
        }

        return (int) Math.ceil(
                (double) rowsNumber / pageSize) - 1;
    }

    private void showError(String header,
                           String content) {

        Alert alert = new Alert(AlertType.ERROR);

        alert.setTitle("Błąd");
        alert.setHeaderText(header);
        alert.setContentText(content);

        alert.showAndWait();
    }

    public void shutdown() {

        if (wykonawca != null) {

            wykonawca.shutdown();

            try {

                if (!wykonawca.awaitTermination(
                        5,
                        TimeUnit.SECONDS)) {

                    wykonawca.shutdownNow();
                }

            } catch (InterruptedException e) {

                wykonawca.shutdownNow();
            }
        }
    }

    @FXML
    private void onActionBtnSzukaj(ActionEvent event) {

        search4 = txtSzukaj.getText();

        pageNo = 0;

        wykonawca.execute(() ->
                loadPage(search4, pageNo, pageSize));
    }

    @FXML
    private void onActionBtnDalej(ActionEvent event) {

        pageNo++;

        wykonawca.execute(() ->
                loadPage(search4, pageNo, pageSize));
    }

    @FXML
    private void onActionBtnWstecz(ActionEvent event) {

        if (pageNo > 0) {

            pageNo--;

            wykonawca.execute(() ->
                    loadPage(search4, pageNo, pageSize));
        }
    }

    @FXML
    private void onActionBtnPierwsza(ActionEvent event) {

        pageNo = 0;

        wykonawca.execute(() ->
                loadPage(search4, pageNo, pageSize));
    }

    @FXML
    private void onActionBtnOstatnia(ActionEvent event) {

        pageNo = getLastPageNo();

        if (pageNo < 0)
            pageNo = 0;

        wykonawca.execute(() ->
                loadPage(search4, pageNo, pageSize));
    }

    @FXML
    private void onActionBtnDodaj(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader();

            loader.setLocation(
                    getClass().getResource(
                            "/fxml/ProjektDialog.fxml"));

            loader.setControllerFactory(
                    controllerClass ->
                            new ProjektDialogController(
                                    projektDAO));

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Nowy projekt");

            stage.initModality(Modality.APPLICATION_MODAL);

            stage.setScene(new Scene(root));

            ProjektDialogController controller =
                    loader.getController();

            controller.setStage(stage);

            stage.showAndWait();

            wykonawca.execute(() ->
                    loadPage(search4, pageNo, pageSize));

        } catch (Exception e) {

            logger.error("Błąd otwierania okna", e);

            showError(
                    "Błąd",
                    e.getMessage());
        }
    }
    
    @FXML
    private void onActionBtnUsun(ActionEvent event) {

        Projekt projekt =
                tblProjekt.getSelectionModel()
                        .getSelectedItem();

        if (projekt == null) {

            showError(
                    "Brak wyboru",
                    "Wybierz projekt do usunięcia.");

            return;
        }

        Alert alert =
                new Alert(AlertType.CONFIRMATION);

        alert.setTitle("Potwierdzenie");

        alert.setHeaderText(
                "Usunąć projekt?");

        alert.setContentText(
                projekt.getNazwa());

        if (alert.showAndWait().orElse(
                ButtonType.CANCEL) == ButtonType.OK) {

            wykonawca.execute(() -> {

                try {

                    projektDAO.deleteProjekt(
                            projekt.getProjektId());

                    loadPage(
                            search4,
                            pageNo,
                            pageSize);

                } catch (RuntimeException e) {

                    logger.error(
                            "Błąd usuwania projektu",
                            e);

                    Platform.runLater(() ->
                            showError(
                                    "Błąd usuwania",
                                    e.getMessage()));
                }
            });
        }
    }
    
    @FXML
    private void onMouseClickedTblProjekt(
            MouseEvent event) {

        if (event.getClickCount() == 2) {

            Projekt projekt =
                    tblProjekt.getSelectionModel()
                            .getSelectedItem();

            if (projekt == null)
                return;

            try {

                FXMLLoader loader =
                        new FXMLLoader();

                loader.setLocation(
                        getClass().getResource(
                                "/fxml/ProjektDialog.fxml"));

                loader.setControllerFactory(
                        controllerClass ->
                                new ProjektDialogController(
                                        projektDAO));

                Parent root = loader.load();

                Stage stage = new Stage();

                stage.setTitle("Edycja projektu");

                stage.initModality(
                        Modality.APPLICATION_MODAL);

                stage.setScene(
                        new Scene(root));

                ProjektDialogController controller =
                        loader.getController();

                controller.setStage(stage);

                controller.setProjekt(projekt);

                stage.showAndWait();

                wykonawca.execute(() ->
                        loadPage(
                                search4,
                                pageNo,
                                pageSize));

            } catch (Exception e) {

                logger.error(
                        "Błąd edycji projektu",
                        e);

                showError(
                        "Błąd",
                        e.getMessage());
            }
        }
    }
}