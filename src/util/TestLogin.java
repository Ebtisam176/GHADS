import dao.UserDAO;
import model.User;
import util.Session;

public class TestLogin {

    public static void main(String[] args) {

        UserDAO dao = new UserDAO();

        User user = dao.login("admin", "admin12345");

        if (user != null) {

            Session.setCurrentUser(user);

            System.out.println("Welcome "
                    + Session.getCurrentUser().getFullName());

            System.out.println("Role: "
                    + Session.getCurrentUser().getRole());
        }
    }
}