package com.project.controller;

import java.time.LocalDate;

import com.project.dao.ProjektDAO;
import com.project.model.Projekt;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ProjektDialogController {

    private ProjektDAO projektDAO;

    private Stage stage;
    
    private Projekt projekt;

    @FXML
    private TextField txtNazwa;

    @FXML
    private TextArea txtOpis;

    @FXML
    private DatePicker dpDataOddania;

    public ProjektDialogController(ProjektDAO projektDAO) {

        this.projektDAO = projektDAO;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
    
    public void setProjekt(Projekt projekt) {

        this.projekt = projekt;

        txtNazwa.setText(
                projekt.getNazwa());

        txtOpis.setText(
                projekt.getOpis());

        dpDataOddania.setValue(
                projekt.getDataOddania());
    }

    @FXML
    private void onActionBtnZapisz() {

        if (projekt == null) {

            projekt = new Projekt();
        }

        projekt.setNazwa(
                txtNazwa.getText());

        projekt.setOpis(
                txtOpis.getText());

        projekt.setDataOddania(
                dpDataOddania.getValue());

        projektDAO.setProjekt(projekt);

        stage.close();
    }

    @FXML
    private void onActionBtnAnuluj() {

        stage.close();
    }
}