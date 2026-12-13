package com.yurt.ui;

import com.yurt.service.AuthException;
import com.yurt.service.AuthService;
import com.yurt.service.ValidationException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Çoklu kimlik bilgisi (kullanıcı adı, e-posta, öğrenci no veya personel no) ile giriş ekranı.
 */
public class LoginView {

    private final AuthService authService;
    private final Runnable onLoginSuccess;
    private final StackPane root;

    public LoginView(AuthService authService, Runnable onLoginSuccess) {
        this.authService = Objects.requireNonNull(authService, "authService null olamaz.");
        this.onLoginSuccess = Objects.requireNonNull(onLoginSuccess, "onLoginSuccess null olamaz.");
        this.root = buildView();
    }

    public Parent getRoot() {
        return root;
    }

    private StackPane buildView() {
        StackPane container = new StackPane();
        container.getStyleClass().add("login-root");
        container.setPadding(new Insets(24));

        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setMaxWidth(440);
        card.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Yurt Yönetim Sistemi");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Kullanıcı adı, e-posta, öğrenci no veya personel no ile giriş yapın.");
        subtitle.getStyleClass().add("muted-text");
        subtitle.setWrapText(true);

        Label identifierLabel = new Label("Kimlik Bilgisi");
        identifierLabel.getStyleClass().add("field-label");
        TextField identifierField = new TextField();
        identifierField.setPromptText("Örn: ogr1, ogr1@yurt.edu.tr, 20240001 veya personel1");

        Label passwordLabel = new Label("Şifre");
        passwordLabel.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Şifrenizi giriniz");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("banner-error");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button loginButton = new Button("Giriş Yap");
        loginButton.getStyleClass().add("btn-primary");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setDefaultButton(true);

        Runnable attemptLogin = () -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            try {
                authService.login(identifierField.getText(), passwordField.getText());
                onLoginSuccess.run();
            } catch (ValidationException | AuthException ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            } catch (Exception ex) {
                errorLabel.setText("Beklenmeyen bir hata oluştu: " + ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            }
        };

        loginButton.setOnAction(e -> attemptLogin.run());

        VBox demoBox = new VBox(4);
        demoBox.getStyleClass().add("demo-box");
        Label demoTitle = new Label("Demo Hesapları (Şifre: 123456)");
        demoTitle.getStyleClass().add("field-label");
        Label staffDemo = new Label("Personel: personel1  |  personel@yurt.edu.tr  |  PRS-1001");
        staffDemo.getStyleClass().add("muted-text");
        Label studentDemo = new Label("Öğrenciler: ogr1 (20240001), ogr2 (20240002), ogr3 (20240003)");
        studentDemo.getStyleClass().add("muted-text");
        studentDemo.setWrapText(true);
        demoBox.getChildren().addAll(demoTitle, staffDemo, studentDemo);

        card.getChildren().addAll(
                title,
                subtitle,
                identifierLabel,
                identifierField,
                passwordLabel,
                passwordField,
                errorLabel,
                loginButton,
                demoBox
        );

        container.getChildren().add(card);
        return container;
    }
}
