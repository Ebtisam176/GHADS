package controller;

import dao.UserDAO;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import util.Session;


public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private void login() {

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        UserDAO dao = new UserDAO();
        User user = dao.login(username, password);

        if (user != null) {

    Session.setCurrentUser(user);

    try {
        Parent root;

        if (user.getRole().equalsIgnoreCase("ADMIN")) {
            root = FXMLLoader.load(
                    getClass().getResource("/application/admin_dashboard.fxml")
            );
        } else {
            root = FXMLLoader.load(
                    getClass().getResource("/application/coordinator_dashboard.fxml")
            );
        }

        Stage stage = (Stage) txtUsername.getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setTitle("GHADS - Dashboard");
        stage.show();

    } catch (IOException e) {
        e.printStackTrace();
    }

} else {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setHeaderText(null);
    alert.setContentText("Invalid Username or Password");
    alert.showAndWait();
}
    }
}