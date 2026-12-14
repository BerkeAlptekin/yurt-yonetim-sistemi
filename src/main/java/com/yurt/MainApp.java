package com.yurt;

import com.yurt.config.DatabaseConnection;
import com.yurt.config.SessionManager;
import com.yurt.dao.PlacementDAO;
import com.yurt.dao.RoomDAO;
import com.yurt.dao.StudentDAO;
import com.yurt.dao.UserDAO;
import com.yurt.pattern.facade.PlacementFacade;
import com.yurt.service.AuthService;
import com.yurt.service.LeaveService;
import com.yurt.service.StudentService;
import com.yurt.ui.LoginView;
import com.yurt.ui.MainShellView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

/**
 * PRJ-2: Yurt Yönetim Sistemi JavaFX ana uygulama giriş noktası.
 */
public class MainApp extends Application {

    private Stage primaryStage;
    private AuthService authService;
    private StudentService studentService;
    private PlacementFacade placementFacade;
    private LeaveService leaveService;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        try {
            DatabaseConnection.getInstance().initializeDatabase(true);
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Veritabanı Başlatma Hatası");
            alert.setHeaderText("Veritabanı bağlantısı veya şema kurulumu başarısız oldu.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        UserDAO userDAO = new UserDAO();
        StudentDAO studentDAO = new StudentDAO();
        RoomDAO roomDAO = new RoomDAO();
        PlacementDAO placementDAO = new PlacementDAO();

        this.authService = new AuthService(userDAO);
        this.leaveService = new LeaveService();
        this.studentService = new StudentService(studentDAO, userDAO, authService, leaveService);
        this.placementFacade = new PlacementFacade(roomDAO, placementDAO, studentDAO, authService);

        stage.setTitle("PRJ-2: Yurt Yönetim Sistemi");
        showLoginScreen();
        stage.show();
    }

    public void showLoginScreen() {
        LoginView loginView = new LoginView(authService, this::showMainShell);
        setScene(loginView.getRoot(), 960, 640);
        primaryStage.setMinWidth(840);
        primaryStage.setMinHeight(560);
    }

    public void showMainShell() {
        if (!SessionManager.getInstance().isLoggedIn()) {
            showLoginScreen();
            return;
        }
        MainShellView shellView = new MainShellView(
                authService,
                studentService,
                placementFacade,
                leaveService,
                this::showLoginScreen
        );
        setScene(shellView.getRoot(), 1160, 740);
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(640);
    }

    private void setScene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        URL cssUrl = MainApp.class.getResource("/css/app.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        primaryStage.setScene(scene);
    }

    @Override
    public void stop() {
        SessionManager.getInstance().logout();
        DatabaseConnection.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
