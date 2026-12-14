package com.yurt.ui;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.StudentListItem;
import com.yurt.pattern.strategy.SearchStudentByNameStrategy;
import com.yurt.pattern.strategy.SearchStudentByNoStrategy;
import com.yurt.pattern.strategy.SearchStudentByRoomStrategy;
import com.yurt.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Yurt personelinin öğrenci CRUD, arama ve öğrenci detay + izin geçmişi işlemlerini yürüttüğü ekran.
 */
public class StaffStudentManagementView {

    private final StudentService studentService;
    private final ObservableList<StudentListItem> tableData = FXCollections.observableArrayList();
    private final TableView<StudentListItem> tableView = new TableView<>(tableData);
    private final Label feedbackLabel = new Label();
    private final ComboBox<SearchStrategy<StudentListItem>> strategyCombo = new ComboBox<>();
    private final TextField searchField = new TextField();
    private final VBox root;

    public StaffStudentManagementView(StudentService studentService) {
        this.studentService = Objects.requireNonNull(studentService, "studentService null olamaz.");
        this.root = buildView();
        refreshTable(null);
    }

    public Node getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));

        // Başlık ve Arama Araç Çubuğu
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label pageTitle = new Label("Öğrenci Yönetimi");
        pageTitle.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newStudentBtn = new Button("+ Yeni Öğrenci");
        newStudentBtn.getStyleClass().add("btn-primary");
        newStudentBtn.setOnAction(e -> openCreateDialog());

        headerRow.getChildren().addAll(pageTitle, spacer, newStudentBtn);

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        strategyCombo.getItems().add(null);
        strategyCombo.getItems().addAll(
                new SearchStudentByNameStrategy(),
                new SearchStudentByNoStrategy(),
                new SearchStudentByRoomStrategy()
        );
        strategyCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(SearchStrategy<StudentListItem> strategy) {
                return strategy == null ? "Tüm Alanlarda Ara" : strategy.getStrategyName();
            }

            @Override
            public SearchStrategy<StudentListItem> fromString(String s) {
                return null;
            }
        });
        strategyCombo.getSelectionModel().selectFirst();
        strategyCombo.setPrefWidth(200);

        searchField.setPromptText("Ad, soyad, öğrenci no veya oda no ile ara (ör. 101, Kaya, 20240001)...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setOnAction(e -> refreshTable(searchField.getText()));

        Button searchBtn = new Button("Ara");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> refreshTable(searchField.getText()));

        Button clearBtn = new Button("Temizle");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> {
            strategyCombo.getSelectionModel().selectFirst();
            searchField.clear();
            refreshTable(null);
        });

        searchBar.getChildren().addAll(strategyCombo, searchField, searchBtn, clearBtn);

        hideFeedback();
        feedbackLabel.setWrapText(true);
        feedbackLabel.setMaxWidth(Double.MAX_VALUE);

        configureTable();
        VBox.setVgrow(tableView, Priority.ALWAYS);

        // Alt İşlem Çubuğu
        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        Button detailBtn = new Button("Detay & İzin Geçmişi");
        detailBtn.getStyleClass().add("btn-primary");
        detailBtn.setOnAction(e -> openDetailDialog());

        Button editBtn = new Button("Düzenle");
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setOnAction(e -> openEditDialog());

        Button deleteBtn = new Button("Sil");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> deleteSelectedStudent());

        Button refreshBtn = new Button("Listeyi Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refreshTable(searchField.getText()));

        actionBar.getChildren().addAll(detailBtn, editBtn, deleteBtn, refreshBtn);

        container.getChildren().addAll(headerRow, searchBar, feedbackLabel, tableView, actionBar);
        return container;
    }

    private void configureTable() {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableView.setPlaceholder(new Label("Kayıtlı öğrenci bulunamadı."));

        TableColumn<StudentListItem, String> noCol = new TableColumn<>("Öğrenci No");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getOgrenciNo())));

        TableColumn<StudentListItem, String> nameCol = new TableColumn<>("Ad Soyad");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getAdSoyad())));

        TableColumn<StudentListItem, String> userCol = new TableColumn<>("Kullanıcı Adı");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getKullaniciAdi())));

        TableColumn<StudentListItem, String> emailCol = new TableColumn<>("E-posta");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getEmail())));

        TableColumn<StudentListItem, String> phoneCol = new TableColumn<>("Telefon");
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getTelefon())));

        TableColumn<StudentListItem, String> deptCol = new TableColumn<>("Bölüm");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getBolum())));

        TableColumn<StudentListItem, String> roomCol = new TableColumn<>("Oda / Bina");
        roomCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getOdaBilgisi())));

        TableColumn<StudentListItem, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getDurumMetni())));

        tableView.getColumns().addAll(List.of(noCol, nameCol, userCol, emailCol, phoneCol, deptCol, roomCol, statusCol));

        tableView.setRowFactory(tv -> {
            TableRow<StudentListItem> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    openDetailDialog();
                }
            });
            return row;
        });
    }

    private void refreshTable(String keyword) {
        try {
            List<StudentListItem> rows;
            if (keyword == null || keyword.isBlank()) {
                rows = studentService.getAllStudents();
            } else {
                SearchStrategy<StudentListItem> selectedStrategy = strategyCombo.getValue();
                rows = selectedStrategy == null
                        ? studentService.searchStudents(keyword)
                        : studentService.searchStudents(selectedStrategy, keyword);
            }
            tableData.setAll(rows);
        } catch (Exception ex) {
            showError("Öğrenci listesi yüklenemedi: " + ex.getMessage());
        }
    }

    private void openCreateDialog() {
        hideFeedback();
        StudentFormDialog dialog = new StudentFormDialog(studentService, null);
        Optional<Boolean> result = dialog.showAndWait();
        if (result.isPresent() && result.get()) {
            refreshTable(searchField.getText());
            showSuccess("Yeni öğrenci kaydı başarıyla oluşturuldu.");
        }
    }

    private void openEditDialog() {
        hideFeedback();
        StudentListItem selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Düzenlemek için tablodan bir öğrenci seçiniz.");
            return;
        }
        StudentFormDialog dialog = new StudentFormDialog(studentService, selected);
        Optional<Boolean> result = dialog.showAndWait();
        if (result.isPresent() && result.get()) {
            refreshTable(searchField.getText());
            showSuccess("Öğrenci bilgileri güncellendi.");
        }
    }

    private void openDetailDialog() {
        hideFeedback();
        StudentListItem selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Detay görüntülemek için tablodan bir öğrenci seçiniz.");
            return;
        }
        try {
            StudentDetailDialog dialog = new StudentDetailDialog(studentService, selected.getOgrenciId());
            dialog.showAndWait();
        } catch (Exception ex) {
            showError("Öğrenci detayı açılamadı: " + ex.getMessage());
        }
    }

    private void deleteSelectedStudent() {
        hideFeedback();
        StudentListItem selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Silmek için tablodan bir öğrenci seçiniz.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Öğrenci Kaydını Sil");
        confirm.setHeaderText(selected.getAdSoyad() + " (" + selected.getOgrenciNo() + ") silinsin mi?");
        confirm.setContentText("Bu işlem öğrencinin kullanıcı kaydını, aktif/geçmiş yerleştirmelerini ve izin taleplerini kalıcı olarak siler.");

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            try {
                studentService.deleteStudent(selected.getOgrenciId());
                refreshTable(searchField.getText());
                showSuccess("Öğrenci kaydı silindi.");
            } catch (Exception ex) {
                showError("Öğrenci silinemedi: " + ex.getMessage());
            }
        }
    }

    private void hideFeedback() {
        feedbackLabel.setVisible(false);
        feedbackLabel.setManaged(false);
    }

    private void showError(String msg) {
        feedbackLabel.getStyleClass().removeAll("banner-success", "banner-error");
        feedbackLabel.getStyleClass().add("banner-error");
        feedbackLabel.setText(msg);
        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
    }

    private void showSuccess(String msg) {
        feedbackLabel.getStyleClass().removeAll("banner-success", "banner-error");
        feedbackLabel.getStyleClass().add("banner-success");
        feedbackLabel.setText(msg);
        feedbackLabel.setVisible(true);
        feedbackLabel.setManaged(true);
    }

    private static String safe(String val) {
        return val == null || val.isBlank() ? "-" : val;
    }
}
