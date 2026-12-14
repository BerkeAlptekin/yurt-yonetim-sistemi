package com.yurt.ui;

import com.yurt.model.AbstractRoom;
import com.yurt.model.PlacementRecord;
import com.yurt.model.StudentListItem;
import com.yurt.pattern.facade.PlacementFacade;
import com.yurt.service.StudentService;
import com.yurt.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Personel Yerleştirme ve Oda Doluluk Ekranı (2. Kişi — PERSONEL_YERLESTIRME):
 * PlacementFacade kullanarak öğrenci yerleştirme, oda değişikliği, odadan çıkarma
 * ve canlı oda doluluk görünümünü yönetir.
 */
public class StaffPlacementView {

    private final PlacementFacade placementFacade;
    private final StudentService studentService;

    private final ObservableList<AbstractRoom> roomOccupancyData = FXCollections.observableArrayList();
    private final TableView<AbstractRoom> roomTable = new TableView<>(roomOccupancyData);

    private final ObservableList<PlacementRecord> placementData = FXCollections.observableArrayList();
    private final TableView<PlacementRecord> placementTable = new TableView<>(placementData);

    private final ComboBox<StudentListItem> studentCombo = new ComboBox<>();
    private final ComboBox<AbstractRoom> roomCombo = new ComboBox<>();
    private final TextField notesField = new TextField();
    private final Label feedbackLabel = new Label();
    private final VBox root;

    public StaffPlacementView(PlacementFacade placementFacade, StudentService studentService) {
        this.placementFacade = Objects.requireNonNull(placementFacade, "placementFacade null olamaz.");
        this.studentService = Objects.requireNonNull(studentService, "studentService null olamaz.");
        this.root = buildView();
        refreshAll();
    }

    public Node getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label pageTitle = new Label("Yerleştirme ve Oda Doluluk Takibi");
        pageTitle.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("Verileri Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refreshAll());
        headerRow.getChildren().addAll(pageTitle, spacer, refreshBtn);

        // Yerleştirme / Oda Değişikliği Form Kartı
        VBox formCard = new VBox(10);
        formCard.getStyleClass().add("card");

        Label formTitle = new Label("Öğrenci Yerleştirme / Oda Değişikliği (PlacementFacade)");
        formTitle.getStyleClass().add("section-title");

        configureCombos();

        HBox inputsRow = new HBox(10);
        inputsRow.setAlignment(Pos.CENTER_LEFT);
        studentCombo.setPrefWidth(290);
        roomCombo.setPrefWidth(290);
        notesField.setPromptText("Açıklama / not (isteğe bağlı)...");
        HBox.setHgrow(notesField, Priority.ALWAYS);
        inputsRow.getChildren().addAll(studentCombo, roomCombo, notesField);

        HBox buttonsRow = new HBox(10);
        buttonsRow.setAlignment(Pos.CENTER_LEFT);

        Button placeBtn = new Button("Odaya Yerleştir");
        placeBtn.getStyleClass().add("btn-primary");
        placeBtn.setOnAction(e -> handlePlaceStudent());

        Button changeBtn = new Button("Oda Değiştir");
        changeBtn.getStyleClass().add("btn-secondary");
        changeBtn.setOnAction(e -> handleChangeRoom());

        Button removeBtn = new Button("Odadan Çıkar");
        removeBtn.getStyleClass().add("btn-danger");
        removeBtn.setOnAction(e -> handleRemoveFromRoom());

        buttonsRow.getChildren().addAll(placeBtn, changeBtn, removeBtn);

        hideFeedback();
        feedbackLabel.setWrapText(true);
        feedbackLabel.setMaxWidth(Double.MAX_VALUE);

        formCard.getChildren().addAll(formTitle, inputsRow, buttonsRow, feedbackLabel);

        // Oda Doluluk Tablosu
        Label occHeading = new Label("Oda Doluluk Durumu");
        occHeading.getStyleClass().add("section-title");
        configureRoomTable();
        roomTable.setPrefHeight(200);

        // Aktif Yerleştirmeler Tablosu
        Label activeHeading = new Label("Aktif Öğrenci Yerleştirmeleri");
        activeHeading.getStyleClass().add("section-title");
        configurePlacementTable();
        VBox.setVgrow(placementTable, Priority.ALWAYS);

        container.getChildren().addAll(
                headerRow,
                formCard,
                occHeading,
                roomTable,
                activeHeading,
                placementTable
        );
        return container;
    }

    private void configureCombos() {
        studentCombo.setPromptText("Öğrenci seçiniz...");
        studentCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(StudentListItem item) {
                if (item == null) {
                    return "";
                }
                return item.getOgrenciNo() + " - " + item.getAdSoyad() + " [" + item.getOdaBilgisi() + "]";
            }

            @Override
            public StudentListItem fromString(String s) {
                return null;
            }
        });

        roomCombo.setPromptText("Hedef oda seçiniz...");
        roomCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(AbstractRoom room) {
                if (room == null) {
                    return "";
                }
                int active = placementFacade.getActiveOccupantCount(room.getId());
                return room.getBinaKodu() + " / Oda " + room.getOdaNo()
                        + " (" + active + "/" + room.getKapasite() + " - " + room.getRoomType() + ")";
            }

            @Override
            public AbstractRoom fromString(String s) {
                return null;
            }
        });
    }

    private void configureRoomTable() {
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        roomTable.setPlaceholder(new Label("Oda bulunamadı."));

        TableColumn<AbstractRoom, String> buildingCol = new TableColumn<>("Bina");
        buildingCol.setCellValueFactory(c -> new SimpleStringProperty(
                safe(c.getValue().getBinaKodu()) + " - " + safe(c.getValue().getBina())));

        TableColumn<AbstractRoom, String> noCol = new TableColumn<>("Oda No");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getOdaNo())));

        TableColumn<AbstractRoom, String> typeCol = new TableColumn<>("Tip");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getRoomType())));

        TableColumn<AbstractRoom, String> occCol = new TableColumn<>("Dolu / Kapasite");
        occCol.setCellValueFactory(c -> {
            AbstractRoom r = c.getValue();
            int active = placementFacade.getActiveOccupantCount(r.getId());
            return new SimpleStringProperty(active + " / " + r.getKapasite());
        });

        TableColumn<AbstractRoom, String> freeCol = new TableColumn<>("Boş Yatak");
        freeCol.setCellValueFactory(c -> {
            AbstractRoom r = c.getValue();
            int free = Math.max(0, r.getKapasite() - placementFacade.getActiveOccupantCount(r.getId()));
            return new SimpleStringProperty(String.valueOf(free));
        });

        TableColumn<AbstractRoom, String> pctCol = new TableColumn<>("Doluluk %");
        pctCol.setCellValueFactory(c -> new SimpleStringProperty(
                "%" + placementFacade.getRoomOccupancyPercent(c.getValue())));

        roomTable.getColumns().addAll(List.of(buildingCol, noCol, typeCol, occCol, freeCol, pctCol));
    }

    private void configurePlacementTable() {
        placementTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        placementTable.setPlaceholder(new Label("Aktif yerleştirme kaydı bulunmamaktadır."));

        TableColumn<PlacementRecord, String> noCol = new TableColumn<>("Öğrenci No");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getStudentNo())));

        TableColumn<PlacementRecord, String> nameCol = new TableColumn<>("Ad Soyad");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getStudentName())));

        TableColumn<PlacementRecord, String> roomCol = new TableColumn<>("Bina / Oda");
        roomCol.setCellValueFactory(c -> {
            AbstractRoom r = c.getValue().getRoom();
            return new SimpleStringProperty(safe(r.getBinaKodu()) + " / Oda " + safe(r.getOdaNo()));
        });

        TableColumn<PlacementRecord, String> typeCol = new TableColumn<>("Oda Tipi");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getRoom().getRoomType())));

        TableColumn<PlacementRecord, String> dateCol = new TableColumn<>("Başlangıç");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getStartDate())));

        TableColumn<PlacementRecord, String> noteCol = new TableColumn<>("Not");
        noteCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getNotes())));

        placementTable.getColumns().addAll(List.of(noCol, nameCol, roomCol, typeCol, dateCol, noteCol));
    }

    private void handlePlaceStudent() {
        hideFeedback();
        StudentListItem student = studentCombo.getValue();
        AbstractRoom room = roomCombo.getValue();
        if (student == null || room == null) {
            showError("Yerleştirme için hem öğrenci hem de hedef oda seçiniz.");
            return;
        }
        try {
            PlacementRecord created = placementFacade.placeStudent(
                    student.getOgrenciId(),
                    room.getId(),
                    LocalDate.now().toString(),
                    notesField.getText()
            );
            notesField.clear();
            refreshAll();
            showSuccess(created.getStudentName() + " → " + created.getRoom().getBinaKodu()
                    + " / Oda " + created.getRoom().getOdaNo() + " odasına yerleştirildi.");
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("Yerleştirme başarısız: " + ex.getMessage());
        }
    }

    private void handleChangeRoom() {
        hideFeedback();
        StudentListItem student = studentCombo.getValue();
        AbstractRoom newRoom = roomCombo.getValue();
        if (student == null || newRoom == null) {
            showError("Oda değişikliği için hem öğrenci hem de yeni oda seçiniz.");
            return;
        }
        try {
            PlacementRecord changed = placementFacade.changeRoom(
                    student.getOgrenciId(),
                    newRoom.getId(),
                    LocalDate.now().toString(),
                    notesField.getText()
            );
            notesField.clear();
            refreshAll();
            showSuccess(changed.getStudentName() + " → " + changed.getRoom().getBinaKodu()
                    + " / Oda " + changed.getRoom().getOdaNo() + " odasına taşındı.");
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("Oda değişikliği başarısız: " + ex.getMessage());
        }
    }

    private void handleRemoveFromRoom() {
        hideFeedback();
        StudentListItem student = studentCombo.getValue();
        if (student == null) {
            showError("Odadan çıkarmak için bir öğrenci seçiniz.");
            return;
        }
        try {
            placementFacade.removeStudentFromRoom(student.getOgrenciId(), LocalDate.now().toString());
            refreshAll();
            showSuccess(student.getAdSoyad() + " aktif oda kaydından çıkarıldı.");
        } catch (ValidationException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError("İşlem başarısız: " + ex.getMessage());
        }
    }

    private void refreshAll() {
        try {
            List<AbstractRoom> rooms = placementFacade.getAllRooms();
            List<StudentListItem> students = studentService.getAllStudents();
            List<PlacementRecord> placements = placementFacade.getAllActivePlacements();

            roomOccupancyData.setAll(rooms);
            placementData.setAll(placements);

            Integer selectedStudentId = studentCombo.getValue() == null ? null : studentCombo.getValue().getOgrenciId();
            Integer selectedRoomId = roomCombo.getValue() == null ? null : roomCombo.getValue().getId();

            studentCombo.setItems(FXCollections.observableArrayList(students));
            roomCombo.setItems(FXCollections.observableArrayList(rooms));

            if (selectedStudentId != null) {
                students.stream().filter(s -> s.getOgrenciId() == selectedStudentId).findFirst()
                        .ifPresent(studentCombo::setValue);
            }
            if (selectedRoomId != null) {
                rooms.stream().filter(r -> r.getId() == selectedRoomId).findFirst()
                        .ifPresent(roomCombo::setValue);
            }
        } catch (Exception ex) {
            showError("Veriler yenilenemedi: " + ex.getMessage());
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
