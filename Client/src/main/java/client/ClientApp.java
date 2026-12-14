package client;
import views.LoginView;

public class ClientApp {
    public static void main(String[] args) {
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
        new javafx.embed.swing.JFXPanel();
    }
}