package controller;

import dao.AidDAO;
import dao.FamilyDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.AidDistribution;
import model.Family;
import util.Session;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.time.LocalDate;

public class AidController {

    @FXML private ComboBox<Family> comboFamily;
    @FXML private ComboBox<String> comboAidType;
    @FXML private DatePicker dateAid;

    @FXML private TableView<AidDistribution> tblAid;

    @FXML private TableColumn<AidDistribution, Integer> colAidId;
    @FXML private TableColumn<AidDistribution, Integer> colFamily;
    @FXML private TableColumn<AidDistribution, Integer> colOrg;
    @FXML private TableColumn<AidDistribution, Integer> colCoordinator;
    @FXML private TableColumn<AidDistribution, String> colDate;
    @FXML private TableColumn<AidDistribution, String> colAidType;

    private AidDAO dao = new AidDAO();
    private FamilyDAO familyDAO = new FamilyDAO();

    private ObservableList<AidDistribution> aidList = FXCollections.observableArrayList();
    private ObservableList<Family> familyList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
         dateAid.setValue(LocalDate.now());
         
        colAidId.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getDistributionId()
                ).asObject()
        );

        colFamily.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getFamilyId()
                ).asObject()
        );

        colOrg.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getOrgId()
                ).asObject()
        );

        colCoordinator.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getDistributedBy()
                ).asObject()
        );

        colDate.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getDistributionDate().toString()
                )
        );

        colAidType.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getAidType()
                )
        );

        comboAidType.setItems(
                FXCollections.observableArrayList("Food", "Cash", "Clothes", "Medicine")
        );

        dateAid.setValue(LocalDate.now());

        loadFamilies();
        loadAid();
        
        
    }

    @FXML
    private void loadFamilies() {
        familyList.clear();
        familyList.addAll(familyDAO.getAllFamilies());
        comboFamily.setItems(familyList);
    }

    @FXML
    private void loadAid() {
        aidList.clear();
        aidList.addAll(dao.getAllAid());
        tblAid.setItems(aidList);
    }

    @FXML
    private void addAid() {

        Family family = comboFamily.getValue();
        String aidType = comboAidType.getValue();
        LocalDate date = dateAid.getValue();

        if (family == null || aidType == null || date == null) {
            showAlert(Alert.AlertType.WARNING, "Please fill all fields.");
            return;
        }

        if (!family.getVulnerabilityLevel().equals("HIGH")) {
            if (dao.checkDuplicateWithin30Days(family.getFamilyId(), aidType)) {
                showAlert(Alert.AlertType.WARNING,
                        "This family already received the same aid type within the last 30 days.");
                return;
            }
        }

        AidDistribution aid = new AidDistribution();

        aid.setFamilyId(family.getFamilyId());
        aid.setOrgId(Session.getCurrentUser().getOrgId());
        aid.setDistributedBy(Session.getCurrentUser().getUserId());
        aid.setAidType(aidType);
        aid.setDistributionDate(date);

        if (dao.addAid(aid)) {
            showAlert(Alert.AlertType.INFORMATION, "Aid distribution added successfully.");
            resetForm();
            loadAid();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to add aid distribution.");
        }
    }

    @FXML
    private void deleteAid() {

        AidDistribution selected = tblAid.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select aid record to delete.");
            return;
        }

        if (dao.deleteAid(selected.getDistributionId())) {
            showAlert(Alert.AlertType.INFORMATION, "Aid distribution deleted successfully.");
            resetForm();
            loadAid();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to delete aid distribution.");
        }
    }

    @FXML
    private void resetForm() {
        comboFamily.getSelectionModel().clearSelection();
        comboAidType.getSelectionModel().clearSelection();
        dateAid.setValue(LocalDate.now());
        tblAid.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
  @FXML
private void goBack(ActionEvent event) {
    try {
        String page;

        if (Session.getCurrentUser().getRole().equalsIgnoreCase("ADMIN")) {
            page = "admin_dashboard.fxml";
        } else {
            page = "coordinator_dashboard.fxml";
        }

        Parent root = FXMLLoader.load(
                getClass().getResource("/application/" + page)
        );

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("GHADS - Dashboard");
        stage.show();

    } catch (IOException e) {
        e.printStackTrace();
    }
}
}