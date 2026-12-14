package com.yurt.ui;

import com.yurt.contract.SearchStrategy;
import com.yurt.model.AbstractRoom;
import com.yurt.model.Building;
import com.yurt.pattern.facade.PlacementFacade;
import com.yurt.pattern.strategy.SearchByBuildingStrategy;
import com.yurt.pattern.strategy.SearchByRoomNoStrategy;
import com.yurt.service.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Personel Oda Yönetimi Ekranı (2. Kişi — PERSONEL_ODA_YONETIMI):
 * AbstractRoom (StandartOda/OzelOda) CRUD ve SearchStrategy tabanlı arama sunar.
 */
public class StaffRoomManagementView {

    private final PlacementFacade placementFacade;
    private final ObservableList<AbstractRoom> tableData = FXCollections.observableArrayList();
    private final TableView<AbstractRoom> tableView = new TableView<>(tableData);
    private final ComboBox<SearchStrategy<AbstractRoom>> strategyCombo = new ComboBox<>();
    private final TextField searchField = new TextField();
    private final Label feedbackLabel = new Label();
    private final VBox root;

    public StaffRoomManagementView(PlacementFacade placementFacade) {
        this.placementFacade = Objects.requireNonNull(placementFacade, "placementFacade null olamaz.");
        this.root = buildView();
        refreshTable();
    }

    public Node getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(14);
        container.setPadding(new Insets(24));

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label pageTitle = new Label("Oda Yönetimi");
        pageTitle.getStyleClass().add("page-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newRoomBtn = new Button("+ Yeni Oda");
        newRoomBtn.getStyleClass().add("btn-primary");
        newRoomBtn.setOnAction(e -> openRoomDialog(null));

        headerRow.getChildren().addAll(pageTitle, spacer, newRoomBtn);

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        strategyCombo.getItems().addAll(
                new SearchByRoomNoStrategy(),
                new SearchByBuildingStrategy()
        );
        strategyCombo.getSelectionModel().selectFirst();
        strategyCombo.setPrefWidth(205);

        searchField.setPromptText("Oda no veya bina adı/kodu ile ara (ör. 101, A-BLOK)...");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setOnAction(e -> refreshTable());

        Button searchBtn = new Button("Ara");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> refreshTable());

        Button clearBtn = new Button("Temizle");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            refreshTable();
        });

        searchBar.getChildren().addAll(strategyCombo, searchField, searchBtn, clearBtn);

        hideFeedback();
        feedbackLabel.setWrapText(true);
        feedbackLabel.setMaxWidth(Double.MAX_VALUE);

        configureTable();
        VBox.setVgrow(tableView, Priority.ALWAYS);

        HBox actionBar = new HBox(10);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        Button editBtn = new Button("Oda Düzenle");
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setOnAction(e -> {
            AbstractRoom selected = tableView.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Düzenlemek için tablodan bir oda seçiniz.");
                return;
            }
            openRoomDialog(selected);
        });

        Button deleteBtn = new Button("Oda Sil");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> deleteSelectedRoom());

        Button refreshBtn = new Button("Listeyi Yenile");
        refreshBtn.getStyleClass().add("btn-secondary");
        refreshBtn.setOnAction(e -> refreshTable());

        actionBar.getChildren().addAll(editBtn, deleteBtn, refreshBtn);

        container.getChildren().addAll(headerRow, searchBar, feedbackLabel, tableView, actionBar);
        return container;
    }

    private void configureTable() {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableView.setPlaceholder(new Label("Kayıtlı oda bulunamadı."));

        TableColumn<AbstractRoom, String> buildingCol = new TableColumn<>("Bina");
        buildingCol.setCellValueFactory(c -> new SimpleStringProperty(
                safe(c.getValue().getBinaKodu()) + " - " + safe(c.getValue().getBina())));

        TableColumn<AbstractRoom, String> noCol = new TableColumn<>("Oda No");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getOdaNo())));

        TableColumn<AbstractRoom, String> typeCol = new TableColumn<>("Oda Tipi");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getRoomType())));

        TableColumn<AbstractRoom, String> floorCol = new TableColumn<>("Kat");
        floorCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getKat())));

        TableColumn<AbstractRoom, String> occCol = new TableColumn<>("Doluluk");
        occCol.setCellValueFactory(c -> {
            AbstractRoom r = c.getValue();
            int active = placementFacade.getActiveOccupantCount(r.getId());
            int pct = r.getOccupancyPercent(active);
            return new SimpleStringProperty(active + " / " + r.getKapasite() + " (%" + pct + ")");
        });

        TableColumn<AbstractRoom, String> featuresCol = new TableColumn<>("Özellikler");
        featuresCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().getOzellikler())));

        TableColumn<AbstractRoom, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAktif() ? "Aktif" : "Pasif"));

        tableView.getColumns().addAll(List.of(buildingCol, noCol, typeCol, floorCol, occCol, featuresCol, statusCol));
    }

    private void refreshTable() {
        try {
            String keyword = searchField.getText();
            List<AbstractRoom> rooms = (keyword == null || keyword.isBlank())
                    ? placementFacade.getAllRooms()
                    : placementFacade.searchRooms(strategyCombo.getValue(), keyword);
            tableData.setAll(rooms);
        } catch (Exception ex) {
            showError("Oda listesi yüklenemedi: " + ex.getMessage());
        }
    }

    private void openRoomDialog(AbstractRoom existing) {
        hideFeedback();
        boolean editMode = existing != null;

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle(editMode ? "Oda Bilgilerini Düzenle" : "Yeni Oda Oluştur");
        dialog.setHeaderText(editMode ? existing.toString() : "Yeni yurt odası tanımlayın");

        ButtonType saveType = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveType, cancelType);
        dialog.getDialogPane().setPrefWidth(480);

        List<Building> buildings = placementFacade.getAllBuildings();
        ComboBox<Building> buildingCombo = new ComboBox<>(FXCollections.observableArrayList(buildings));
        buildingCombo.setMaxWidth(Double.MAX_VALUE);
        if (!buildings.isEmpty()) {
            buildingCombo.getSelectionModel().selectFirst();
        }

        TextField roomNoField = new TextField();
        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("STANDART", "OZEL"));
        typeCombo.getSelectionModel().selectFirst();
        TextField floorField = new TextField("1");
        TextField capacityField = new TextField("2");
        TextField featuresField = new TextField();
        CheckBox activeCheck = new CheckBox("Aktif Oda");
        activeCheck.setSelected(true);

        if (editMode) {
            for (Building b : buildings) {
                if (b.getId() == existing.getBuildingId()) {
                    buildingCombo.setValue(b);
                    break;
                }
            }
            roomNoField.setText(existing.getOdaNo());
            typeCombo.setValue(existing.getRoomTypeCode());
            floorField.setText(String.valueOf(existing.getKat()));
            capacityField.setText(String.valueOf(existing.getKapasite()));
            featuresField.setText(existing.getOzellikler() == null ? "" : existing.getOzellikler());
            activeCheck.setSelected(existing.isAktif());
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints(140);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        int row = 0;
        grid.add(new Label("Bina *:"), 0, row);
        grid.add(buildingCombo, 1, row++);
        grid.add(new Label("Oda No *:"), 0, row);
        grid.add(roomNoField, 1, row++);
        grid.add(new Label("Oda Tipi *:"), 0, row);
        grid.add(typeCombo, 1, row++);
        grid.add(new Label("Kat *:"), 0, row);
        grid.add(floorField, 1, row++);
        grid.add(new Label("Kapasite *:"), 0, row);
        grid.add(capacityField, 1, row++);
        grid.add(new Label("Özellikler:"), 0, row);
        grid.add(featuresField, 1, row++);
        if (editMode) {
            grid.add(new Label("Durum:"), 0, row);
            grid.add(activeCheck, 1, row);
        }

        Label dialogError = new Label();
        dialogError.setStyle("-fx-text-fill: #b91c1c; -fx-background-color: #fef2f2; -fx-padding: 8; -fx-border-color: #fecaca;");
        dialogError.setWrapText(true);
        dialogError.setVisible(false);
        dialogError.setManaged(false);

        VBox box = new VBox(12, grid, dialogError);
        box.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(box);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveType);
        saveBtn.addEventFilter(ActionEvent.ACTION, event -> {
            dialogError.setVisible(false);
            dialogError.setManaged(false);
            try {
                Building selectedBuilding = buildingCombo.getValue();
                if (selectedBuilding == null) {
                    throw new ValidationException("Lütfen bir bina seçiniz.");
                }
                int floor;
                int capacity;
                try {
                    floor = Integer.parseInt(floorField.getText().trim());
                    capacity = Integer.parseInt(capacityField.getText().trim());
                } catch (NumberFormatException nfe) {
                    throw new ValidationException("Kat ve kapasite alanları geçerli tam sayı olmalıdır.");
                }

                if (editMode) {
                    placementFacade.updateRoom(
                            existing.getId(),
                            selectedBuilding.getId(),
                            roomNoField.getText(),
                            typeCombo.getValue(),
                            floor,
                            capacity,
                            featuresField.getText(),
                            activeCheck.isSelected()
                    );
                } else {
                    placementFacade.createRoom(
                            selectedBuilding.getId(),
                            roomNoField.getText(),
                            typeCombo.getValue(),
                            floor,
                            capacity,
                            featuresField.getText()
                    );
                }
            } catch (Exception ex) {
                dialogError.setText(ex.getMessage());
                dialogError.setVisible(true);
                dialogError.setManaged(true);
                event.consume();
            }
        });

        dialog.setResultConverter(bt -> bt == saveType);
        Optional<Boolean> result = dialog.showAndWait();
        if (result.isPresent() && result.get()) {
            refreshTable();
            showSuccess(editMode ? "Oda bilgileri güncellendi." : "Yeni oda başarıyla oluşturuldu.");
        }
    }

    private void deleteSelectedRoom() {
        hideFeedback();
        AbstractRoom selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Silmek için tablodan bir oda seçiniz.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Oda Kaydını Sil");
        confirm.setHeaderText(selected.toString() + " silinsin mi?");
        confirm.setContentText("Aktif öğrencisi veya geçmiş yerleştirmesi olan odalar silinemez.");

        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            try {
                placementFacade.deleteRoom(selected.getId());
                refreshTable();
                showSuccess("Oda kaydı silindi.");
            } catch (Exception ex) {
                showError(ex.getMessage());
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
