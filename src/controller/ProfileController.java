package controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import util.Session;

public class ProfileController {

    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtRole;
    @FXML private TextField txtOrg;

    @FXML
    public void initialize() {
        txtFullName.setText(Session.getCurrentUser().getFullName());
        txtEmail.setText(Session.getCurrentUser().getEmail());
        txtRole.setText(Session.getCurrentUser().getRole());
        txtOrg.setText(Session.getCurrentUser().getOrgId() + ""); // أو اسمي المنظمة إذا موجود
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
}