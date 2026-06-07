package controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import dao.UserDAO;
import model.User;
import util.Session;

public class ChangePasswordController {

    @FXML private PasswordField txtOldPassword;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void changePassword(ActionEvent event) {
        User currentUser = Session.getCurrentUser();

        String oldPass = txtOldPassword.getText().trim();
        String newPass = txtNewPassword.getText().trim();
        String confirm = txtConfirmPassword.getText().trim();

        if (!currentUser.getPassword().equals(oldPass)) {
            showAlert(Alert.AlertType.ERROR, "Old password is incorrect.");
            return;
        }

        if (newPass.isEmpty() || confirm.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Please fill all fields.");
            return;
        }

        if (!newPass.equals(confirm)) {
            showAlert(Alert.AlertType.ERROR, "New passwords do not match.");
            return;
        }

        currentUser.setPassword(newPass);
        if (userDAO.updateUser(currentUser)) {
            showAlert(Alert.AlertType.INFORMATION, "Password changed successfully.");
            txtOldPassword.clear();
            txtNewPassword.clear();
            txtConfirmPassword.clear();
        } else {
            showAlert(Alert.AlertType.ERROR, "Failed to update password.");
        }
    }

    @FXML
    private void goBack(ActionEvent event) {
        try {
            String page = Session.getCurrentUser().getRole().equalsIgnoreCase("ADMIN") ?
                    "/application/admin_dashboard.fxml" :
                    "/application/coordinator_dashboard.fxml";

            Parent root = FXMLLoader.load(getClass().getResource(page));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("GHADS - Dashboard");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}