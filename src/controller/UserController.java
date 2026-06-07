package controller;

import dao.UserDAO;
import dao.OrganizationDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.User;
import model.Organization;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import util.Session;

public class UserController {

    @FXML
    private TextField txtUsername, txtPassword, txtFullName, txtEmail;

    @FXML
    private ComboBox<String> comboRole;

    @FXML
    private ComboBox<Organization> comboOrg;

    @FXML
    private TableView<User> tblUsers;

    @FXML
    private TableColumn<User, Integer> colId;

    @FXML
    private TableColumn<User, String> colUsername, colFullName, colEmail, colRole, colOrg;

    private UserDAO userDao = new UserDAO();
    private OrganizationDAO orgDao = new OrganizationDAO();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private ObservableList<Organization> orgList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // الأعمدة
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getUserId()).asObject());
        colUsername.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getUsername()));
        colFullName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getFullName()));
        colEmail.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getEmail()));
        colRole.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRole()));
        colOrg.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getOrgId() + ""));

        // تحميل البيانات
        loadUsers();
        loadOrganizations();

        // Roles ComboBox
        comboRole.setItems(FXCollections.observableArrayList("ADMIN","COORDINATOR"));

        // اختيار صف لملء الحقول
        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if(newSel != null){
                txtUsername.setText(newSel.getUsername());
                txtPassword.setText(newSel.getPassword());
                txtFullName.setText(newSel.getFullName());
                txtEmail.setText(newSel.getEmail());
                comboRole.setValue(newSel.getRole());
                // العثور على المنظمة المناسبة
                for(Organization o : orgList){
                    if(o.getOrgId() == newSel.getOrgId()) {
                        comboOrg.setValue(o);
                        break;
                    }
                }
            }
        });
    }

    @FXML
    private void loadUsers() {
        userList.clear();
        userList.addAll(userDao.getAllUsers());
        tblUsers.setItems(userList);
    }

    @FXML
    private void loadOrganizations() {
        orgList.clear();
        orgList.addAll(orgDao.getAllOrganizations());
        comboOrg.setItems(orgList);
    }

    @FXML
    private void addUser() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String role = comboRole.getValue();
        Organization org = comboOrg.getValue();

        if(username.isEmpty() || password.isEmpty() || fullName.isEmpty() || role == null || org == null){
            showAlert(Alert.AlertType.WARNING,"Please fill all required fields.");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        user.setOrgId(org.getOrgId());

        if(userDao.addUser(user)){
            showAlert(Alert.AlertType.INFORMATION,"User added successfully.");
            resetForm();
            loadUsers();
        } else {
            showAlert(Alert.AlertType.ERROR,"Failed to add user.");
        }
        if (password.length() < 8) {
    showAlert(Alert.AlertType.WARNING, "Password must be at least 8 characters.");
    return;
}

if (userDao.isUsernameExists(username)) {
    showAlert(Alert.AlertType.WARNING, "Username already exists.");
    return;
}

if (userDao.isEmailExists(email)) {
    showAlert(Alert.AlertType.WARNING, "Email already exists.");
    return;
}
    }

    @FXML
    private void updateUser() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if(selected == null){
            showAlert(Alert.AlertType.WARNING,"Select a user to update.");
            return;
        }

        selected.setUsername(txtUsername.getText().trim());
        selected.setPassword(txtPassword.getText().trim());
        selected.setFullName(txtFullName.getText().trim());
        selected.setEmail(txtEmail.getText().trim());
        selected.setRole(comboRole.getValue());
        Organization org = comboOrg.getValue();
        if(org != null) selected.setOrgId(org.getOrgId());

        if(userDao.updateUser(selected)){
            showAlert(Alert.AlertType.INFORMATION,"User updated successfully.");
            resetForm();
            loadUsers();
        } else {
            showAlert(Alert.AlertType.ERROR,"Failed to update user.");
        }
    }

    @FXML
    private void deleteUser() {
        User selected = tblUsers.getSelectionModel().getSelectedItem();
        if(selected == null){
            showAlert(Alert.AlertType.WARNING,"Select a user to delete.");
            return;
        }

        if(userDao.deleteUser(selected.getUserId())){
            showAlert(Alert.AlertType.INFORMATION,"User deleted successfully.");
            resetForm();
            loadUsers();
        } else {
            showAlert(Alert.AlertType.ERROR,"Failed to delete user.");
        }
    }

    @FXML
    private void resetForm() {
        txtUsername.clear();
        txtPassword.clear();
        txtFullName.clear();
        txtEmail.clear();
        comboRole.getSelectionModel().clearSelection();
        comboOrg.getSelectionModel().clearSelection();
        tblUsers.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type,String msg){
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

