package controller;

import dao.OrganizationDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Organization;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import util.Session;

public class OrganizationController {

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtType;

    @FXML
    private TextField txtContactInfo;

    @FXML
    private TableView<Organization> tblOrganizations;

    @FXML
    private TableColumn<Organization, Integer> colId;

    @FXML
    private TableColumn<Organization, String> colName;

    @FXML
    private TableColumn<Organization, String> colType;

    @FXML
    private TableColumn<Organization, String> colContact;

    private OrganizationDAO dao = new OrganizationDAO();
    private ObservableList<Organization> orgList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getOrgId()).asObject());
        colName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));
        colType.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getType()));
        colContact.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getContactInfo()));

        loadTable();

        tblOrganizations.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtName.setText(newSel.getName());
                txtType.setText(newSel.getType());
                txtContactInfo.setText(newSel.getContactInfo());
            }
        });
    }

    @FXML
    private void loadTable() {
        orgList.clear();
        orgList.addAll(dao.getAllOrganizations());
        tblOrganizations.setItems(orgList);
    }

    @FXML
    private void addOrganization() {
        String name = txtName.getText().trim();
        String type = txtType.getText().trim();
        String contact = txtContactInfo.getText().trim();

        if (name.isEmpty() || type.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Name and Type are required.");
            return;
        }

        Organization org = new Organization();
        org.setName(name);
        org.setType(type);
        org.setContactInfo(contact);

        if (dao.addOrganization(org)) {
            showAlert(Alert.AlertType.INFORMATION, "Organization added successfully.");
            resetForm();
            loadTable();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to add organization.");
        }
    }

    @FXML
    private void updateOrganization() {
        Organization selected = tblOrganizations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select an organization to update.");
            return;
        }

        selected.setName(txtName.getText().trim());
        selected.setType(txtType.getText().trim());
        selected.setContactInfo(txtContactInfo.getText().trim());

        if (dao.updateOrganization(selected)) {
            showAlert(Alert.AlertType.INFORMATION, "Organization updated successfully.");
            resetForm();
            loadTable();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to update organization.");
        }
    }

    @FXML
    private void deleteOrganization() {
        Organization selected = tblOrganizations.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select an organization to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete this organization?");
        if (confirm.showAndWait().get() != ButtonType.OK) return;

        if (dao.deleteOrganization(selected.getOrgId())) {
            showAlert(Alert.AlertType.INFORMATION, "Organization deleted successfully.");
            resetForm();
            loadTable();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to delete organization.");
        }
    }

    @FXML
    private void resetForm() {
        txtName.clear();
        txtType.clear();
        txtContactInfo.clear();
        tblOrganizations.getSelectionModel().clearSelection();
    }

    @FXML
    private void refreshTable() {
        loadTable();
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
