package com.yurt.ui;

import com.yurt.model.Ogrenci;
import com.yurt.model.StudentListItem;
import com.yurt.model.StudentRegistrationRequest;
import com.yurt.model.StudentStaffUpdateRequest;
import com.yurt.service.StudentService;
import com.yurt.service.ValidationException;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Personelin yeni öğrenci kaydı oluşturması veya mevcut öğrenciyi güncellemesi için modal form.
 */
public class StudentFormDialog extends Dialog<Boolean> {

    private final StudentService studentService;
    private final StudentListItem existing;

    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final TextField studentNoField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField departmentField = new TextField();
    private final TextField addressField = new TextField();
    private final TextField emergencyField = new TextField();
    private final CheckBox activeCheckBox = new CheckBox("Aktif Hesap");
    private final Label errorLabel = new Label();

    public StudentFormDialog(StudentService studentService, StudentListItem existing) {
        this.studentService = Objects.requireNonNull(studentService, "studentService null olamaz.");
        this.existing = existing;

        boolean editMode = existing != null;
        setTitle(editMode ? "Öğrenci Bilgilerini Düzenle" : "Yeni Öğrenci Kaydı");
        setHeaderText(editMode
                ? existing.getAdSoyad() + " (" + existing.getOgrenciNo() + ")"
                : "Yeni öğrenci hesabı ve profil bilgileri");

        ButtonType saveButtonType = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);
        getDialogPane().setPrefWidth(520);

        VBox content = new VBox(12);
        content.setPadding(new Insets(12));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints(165);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        int row = 0;
        addRow(grid, row++, "Kullanıcı Adı *:", usernameField);
        if (!editMode) {
            addRow(grid, row++, "Şifre (min 6) *:", passwordField);
        }
        addRow(grid, row++, "Öğrenci No *:", studentNoField);
        addRow(grid, row++, "Ad *:", firstNameField);
        addRow(grid, row++, "Soyad *:", lastNameField);
        addRow(grid, row++, "E-posta *:", emailField);
        addRow(grid, row++, "Telefon:", phoneField);
        addRow(grid, row++, "Bölüm:", departmentField);
        addRow(grid, row++, "Adres:", addressField);
        addRow(grid, row++, "Acil Durum İletişim:", emergencyField);

        if (editMode) {
            Ogrenci o = existing.getOgrenci();
            usernameField.setText(nonNull(o.getKullaniciAdi()));
            usernameField.setDisable(true);
            studentNoField.setText(nonNull(o.getOgrenciNo()));
            firstNameField.setText(nonNull(o.getAd()));
            lastNameField.setText(nonNull(o.getSoyad()));
            emailField.setText(nonNull(o.getEmail()));
            phoneField.setText(nonNull(o.getTelefon()));
            departmentField.setText(nonNull(o.getBolum()));
            addressField.setText(nonNull(o.getAdres()));
            emergencyField.setText(nonNull(o.getAcilDurumIletisim()));
            activeCheckBox.setSelected(o.isAktif());
            grid.add(new Label("Hesap Durumu:"), 0, row);
            grid.add(activeCheckBox, 1, row);
        }

        errorLabel.setStyle("-fx-text-fill: #b91c1c; -fx-background-color: #fef2f2; -fx-padding: 8; -fx-border-color: #fecaca;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(Double.MAX_VALUE);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        content.getChildren().addAll(grid, errorLabel);
        getDialogPane().setContent(content);

        // Doğrulama hatasında diyalogun kapanmasını engelle
        Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!handleSave()) {
                event.consume();
            }
        });

        setResultConverter(buttonType -> buttonType == saveButtonType);
    }

    private boolean handleSave() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        try {
            if (existing == null) {
                studentService.createStudent(new StudentRegistrationRequest(
                        usernameField.getText(),
                        emailField.getText(),
                        passwordField.getText(),
                        firstNameField.getText(),
                        lastNameField.getText(),
                        phoneField.getText(),
                        studentNoField.getText(),
                        addressField.getText(),
                        departmentField.getText(),
                        emergencyField.getText(),
                        null
                ));
            } else {
                studentService.updateStudentByStaff(existing.getOgrenciId(), new StudentStaffUpdateRequest(
                        firstNameField.getText(),
                        lastNameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        studentNoField.getText(),
                        addressField.getText(),
                        departmentField.getText(),
                        emergencyField.getText(),
                        activeCheckBox.isSelected()
                ));
            }
            return true;
        } catch (ValidationException ex) {
            showError(ex.getMessage());
            return false;
        } catch (Exception ex) {
            showError("İşlem başarısız: " + ex.getMessage());
            return false;
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void addRow(GridPane grid, int row, String labelText, javafx.scene.Node field) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-weight: bold;");
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
    }

    private static String nonNull(String s) {
        return s == null ? "" : s;
    }
}
