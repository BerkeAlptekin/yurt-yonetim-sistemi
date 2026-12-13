package com.yurt.ui;

import com.yurt.model.Ogrenci;
import com.yurt.model.StudentListItem;
import com.yurt.model.StudentProfileUpdateRequest;
import com.yurt.service.AuthService;
import com.yurt.service.StudentService;
import com.yurt.service.ValidationException;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Öğrenci rolündeki kullanıcının kendi profilini görüntüleyip yetkili iletişim/adres
 * alanlarını ve şifresini güncelleyebildiği ekran.
 */
public class StudentProfileView {

    private final StudentService studentService;
    private final AuthService authService;
    private final ScrollPane root;

    public StudentProfileView(StudentService studentService, AuthService authService) {
        this.studentService = Objects.requireNonNull(studentService, "studentService null olamaz.");
        this.authService = Objects.requireNonNull(authService, "authService null olamaz.");
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private ScrollPane buildView() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label pageTitle = new Label("Profilim");
        pageTitle.getStyleClass().add("page-title");

        StudentListItem profile = studentService.getOwnProfile();
        Ogrenci ogrenci = profile.getOgrenci();

        // 1. Kart: Salt-Okunur Kimlik ve Oda Bilgileri
        VBox identityCard = new VBox(12);
        identityCard.getStyleClass().add("card");
        identityCard.setMaxWidth(760);

        Label identityHeading = new Label("Kimlik ve Yurt Yerleşim Bilgileri");
        identityHeading.getStyleClass().add("section-title");

        GridPane identityGrid = createTwoColumnGrid();
        addReadOnlyField(identityGrid, 0, "Ad Soyad:", ogrenci.getAdSoyad());
        addReadOnlyField(identityGrid, 1, "Kullanıcı Adı:", ogrenci.getKullaniciAdi());
        addReadOnlyField(identityGrid, 2, "Öğrenci No:", ogrenci.getOgrenciNo());
        addReadOnlyField(identityGrid, 3, "Bölüm:", safeText(ogrenci.getBolum()));
        addReadOnlyField(identityGrid, 4, "Kayıt Tarihi:", safeText(ogrenci.getKayitTarihi()));

        String odaText = profile.getRoomNo() == null
                ? "Henüz bir odaya yerleştirilmedi"
                : safeText(profile.getBuildingName()) + " (" + safeText(profile.getBuildingCode()) + ") - Oda "
                + profile.getRoomNo() + " [" + safeText(profile.getRoomType()) + ", Kapasite: " + profile.getRoomCapacity() + "]";
        addReadOnlyField(identityGrid, 5, "Aktif Oda / Yurt:", odaText);

        identityCard.getChildren().addAll(identityHeading, identityGrid);

        // 2. Kart: Güncellenebilir İletişim ve Adres Bilgileri
        VBox contactCard = new VBox(12);
        contactCard.getStyleClass().add("card");
        contactCard.setMaxWidth(760);

        Label contactHeading = new Label("İletişim ve Adres Bilgileri (Yetkili Alanlar)");
        contactHeading.getStyleClass().add("section-title");

        TextField emailField = new TextField(safeText(ogrenci.getEmail()));
        TextField phoneField = new TextField(safeText(ogrenci.getTelefon()));
        TextField addressField = new TextField(safeText(ogrenci.getAdres()));
        TextField emergencyField = new TextField(safeText(ogrenci.getAcilDurumIletisim()));

        GridPane contactGrid = createTwoColumnGrid();
        addEditableRow(contactGrid, 0, "E-posta:", emailField);
        addEditableRow(contactGrid, 1, "Telefon:", phoneField);
        addEditableRow(contactGrid, 2, "Adres:", addressField);
        addEditableRow(contactGrid, 3, "Acil Durum İletişim:", emergencyField);

        Label contactFeedback = createFeedbackLabel();
        Button updateProfileBtn = new Button("Bilgileri Güncelle");
        updateProfileBtn.getStyleClass().add("btn-primary");
        updateProfileBtn.setOnAction(e -> {
            hideFeedback(contactFeedback);
            try {
                StudentListItem updated = studentService.updateOwnProfile(new StudentProfileUpdateRequest(
                        emailField.getText(),
                        phoneField.getText(),
                        addressField.getText(),
                        emergencyField.getText()
                ));
                Ogrenci u = updated.getOgrenci();
                emailField.setText(safeText(u.getEmail()));
                phoneField.setText(safeText(u.getTelefon()));
                addressField.setText(safeText(u.getAdres()));
                emergencyField.setText(safeText(u.getAcilDurumIletisim()));
                showSuccess(contactFeedback, "İletişim ve adres bilgileriniz başarıyla güncellendi.");
            } catch (ValidationException ex) {
                showError(contactFeedback, ex.getMessage());
            } catch (Exception ex) {
                showError(contactFeedback, "Güncelleme sırasında hata oluştu: " + ex.getMessage());
            }
        });

        HBox contactActions = new HBox(updateProfileBtn);
        contactCard.getChildren().addAll(contactHeading, contactGrid, contactFeedback, contactActions);

        // 3. Kart: Şifre Değiştirme
        VBox passwordCard = new VBox(12);
        passwordCard.getStyleClass().add("card");
        passwordCard.setMaxWidth(760);

        Label passwordHeading = new Label("Şifre Değiştir");
        passwordHeading.getStyleClass().add("section-title");

        PasswordField currentPassField = new PasswordField();
        PasswordField newPassField = new PasswordField();
        PasswordField confirmPassField = new PasswordField();

        GridPane passwordGrid = createTwoColumnGrid();
        addEditableRow(passwordGrid, 0, "Mevcut Şifre:", currentPassField);
        addEditableRow(passwordGrid, 1, "Yeni Şifre (en az 6 karakter):", newPassField);
        addEditableRow(passwordGrid, 2, "Yeni Şifre (Tekrar):", confirmPassField);

        Label passwordFeedback = createFeedbackLabel();
        Button changePassBtn = new Button("Şifreyi Güncelle");
        changePassBtn.getStyleClass().add("btn-secondary");
        changePassBtn.setOnAction(e -> {
            hideFeedback(passwordFeedback);
            if (!newPassField.getText().equals(confirmPassField.getText())) {
                showError(passwordFeedback, "Yeni şifre ve tekrar alanı eşleşmiyor.");
                return;
            }
            try {
                authService.changeOwnPassword(currentPassField.getText(), newPassField.getText());
                currentPassField.clear();
                newPassField.clear();
                confirmPassField.clear();
                showSuccess(passwordFeedback, "Şifreniz başarıyla güncellendi.");
            } catch (ValidationException ex) {
                showError(passwordFeedback, ex.getMessage());
            } catch (Exception ex) {
                showError(passwordFeedback, "Şifre güncellenemedi: " + ex.getMessage());
            }
        });

        passwordCard.getChildren().addAll(passwordHeading, passwordGrid, passwordFeedback, changePassBtn);

        content.getChildren().addAll(pageTitle, identityCard, contactCard, passwordCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private GridPane createTwoColumnGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        ColumnConstraints col1 = new ColumnConstraints(210);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col1, col2);
        return grid;
    }

    private void addReadOnlyField(GridPane grid, int row, String labelText, String value) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        Label val = new Label(value);
        val.setWrapText(true);
        grid.add(lbl, 0, row);
        grid.add(val, 1, row);
    }

    private void addEditableRow(GridPane grid, int row, String labelText, Node input) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        grid.add(lbl, 0, row);
        grid.add(input, 1, row);
    }

    private Label createFeedbackLabel() {
        Label lbl = new Label();
        lbl.setWrapText(true);
        lbl.setMaxWidth(Double.MAX_VALUE);
        hideFeedback(lbl);
        return lbl;
    }

    private void hideFeedback(Label lbl) {
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    private void showError(Label lbl, String msg) {
        lbl.getStyleClass().removeAll("banner-success", "banner-error");
        lbl.getStyleClass().add("banner-error");
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void showSuccess(Label lbl, String msg) {
        lbl.getStyleClass().removeAll("banner-success", "banner-error");
        lbl.getStyleClass().add("banner-success");
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private static String safeText(String val) {
        return val == null || val.isBlank() ? "-" : val;
    }
}
