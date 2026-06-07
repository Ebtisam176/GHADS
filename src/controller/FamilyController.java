package controller;

import dao.FamilyDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.Family;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import java.time.LocalDate;
import util.Session;

public class FamilyController {

    @FXML private TextField txtHouseholdName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtLocation;
    @FXML private TextField txtFamilySize;
    @FXML private TextField txtNationalId;

    @FXML private ComboBox<String> comboLevel;
    @FXML private DatePicker dateRegistration;

    @FXML private TableView<Family> tblFamilies;

    @FXML private TableColumn<Family, Integer> colId;
    @FXML private TableColumn<Family, String> colName;
    @FXML private TableColumn<Family, String> colPhone;
    @FXML private TableColumn<Family, String> colLocation;
    @FXML private TableColumn<Family, Integer> colSize;
    @FXML private TableColumn<Family, String> colNationalId;
    @FXML private TableColumn<Family, String> colLevel;

    private FamilyDAO dao = new FamilyDAO();
    private ObservableList<Family> familyList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getFamilyId()).asObject());
        colName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getHouseholdName()));
        colPhone.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPhone()));
        colLocation.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getLocation()));
        colSize.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getFamilySize()).asObject());
        colNationalId.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNationalId()));
        colLevel.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getVulnerabilityLevel()));

        comboLevel.setItems(FXCollections.observableArrayList("HIGH", "MEDIUM", "LOW"));
        dateRegistration.setValue(LocalDate.now());

        loadFamilies();

        tblFamilies.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                txtHouseholdName.setText(selected.getHouseholdName());
                txtPhone.setText(selected.getPhone());
                txtLocation.setText(selected.getLocation());
                txtFamilySize.setText(String.valueOf(selected.getFamilySize()));
                txtNationalId.setText(selected.getNationalId());
                comboLevel.setValue(selected.getVulnerabilityLevel());
                dateRegistration.setValue(selected.getRegistrationDate());
            }
        });
    }

    @FXML
    private void loadFamilies() {
        familyList.clear();
        familyList.addAll(dao.getAllFamilies());
        tblFamilies.setItems(familyList);
    }

    @FXML
    private void addFamily() {
        if (!validateForm()) return;

        String nationalId = txtNationalId.getText().trim();

        if (dao.isNationalIdExists(nationalId)) {
            showAlert(Alert.AlertType.WARNING, "This family already exists. National ID must be unique.");
            return;
        }

        Family f = buildFamilyFromForm();
        f.setLastAidDate(null);

        if (dao.addFamily(f)) {
            showAlert(Alert.AlertType.INFORMATION, "Family added successfully.");
            resetForm();
            loadFamilies();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to add family.");
        }
    }

    @FXML
    private void updateFamily() {
        Family selected = tblFamilies.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a family to update.");
            return;
        }

        if (!validateForm()) return;

        Family f = buildFamilyFromForm();
        f.setFamilyId(selected.getFamilyId());
        f.setLastAidDate(selected.getLastAidDate());

        if (dao.updateFamily(f)) {
            showAlert(Alert.AlertType.INFORMATION, "Family updated successfully.");
            resetForm();
            loadFamilies();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to update family.");
        }
    }

    @FXML
    private void deleteFamily() {
        Family selected = tblFamilies.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Select a family to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to delete this family?");

        if (confirm.showAndWait().get() != ButtonType.OK) return;

        if (dao.deleteFamily(selected.getFamilyId())) {
            showAlert(Alert.AlertType.INFORMATION, "Family deleted successfully.");
            resetForm();
            loadFamilies();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to delete family.");
        }
    }

    @FXML
    private void resetForm() {
        txtHouseholdName.clear();
        txtPhone.clear();
        txtLocation.clear();
        txtFamilySize.clear();
        txtNationalId.clear();
        comboLevel.getSelectionModel().clearSelection();
        dateRegistration.setValue(LocalDate.now());
        tblFamilies.getSelectionModel().clearSelection();
    }

    private boolean validateForm() {
        if (txtHouseholdName.getText().trim().isEmpty()
                || txtPhone.getText().trim().isEmpty()
                || txtLocation.getText().trim().isEmpty()
                || txtFamilySize.getText().trim().isEmpty()
                || txtNationalId.getText().trim().isEmpty()
                || comboLevel.getValue() == null
                || dateRegistration.getValue() == null) {

            showAlert(Alert.AlertType.WARNING, "Please fill all fields.");
            return false;
        }

        try {
            int size = Integer.parseInt(txtFamilySize.getText().trim());
            if (size <= 0) {
                showAlert(Alert.AlertType.WARNING, "Family size must be greater than 0.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Family size must be a number.");
            return false;
        }

        return true;
    }

    private Family buildFamilyFromForm() {
        Family f = new Family();

        f.setHouseholdName(txtHouseholdName.getText().trim());
        f.setPhone(txtPhone.getText().trim());
        f.setLocation(txtLocation.getText().trim());
        f.setFamilySize(Integer.parseInt(txtFamilySize.getText().trim()));
        f.setNationalId(txtNationalId.getText().trim());
        f.setVulnerabilityLevel(comboLevel.getValue());
        f.setRegistrationDate(dateRegistration.getValue());

        return f;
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

