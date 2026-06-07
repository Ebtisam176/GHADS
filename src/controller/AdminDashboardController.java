package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import util.Session;

public class AdminDashboardController {

    private void openPage(ActionEvent event, String pageName, String title) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/application/" + pageName)
            );

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(title);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openOrganizations(ActionEvent event) {
        openPage(event, "organizations.fxml", "GHADS - Organizations");
    }

    @FXML
    private void openUsers(ActionEvent event) {
        openPage(event, "users.fxml", "GHADS - Users");
    }

    @FXML
    private void openFamilies(ActionEvent event) {
        openPage(event, "families.fxml", "GHADS - Families");
    }

    @FXML
    private void openAid(ActionEvent event) {
        openPage(event, "aid.fxml", "GHADS - Aid Distribution");
    }

    @FXML
    private void logout(ActionEvent event) {
        Session.logout();
        openPage(event, "login.fxml", "GHADS - Login");
    }
}