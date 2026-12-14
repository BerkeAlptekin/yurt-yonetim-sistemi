package com.yurt.ui;

import com.yurt.model.AbstractRoom;
import com.yurt.model.PlacementRecord;
import com.yurt.model.RoommateInfo;
import com.yurt.pattern.facade.PlacementFacade;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Öğrenci "Odam ve Oda Arkadaşlarım" Ekranı (2. Kişi — OGRENCI_ODA_ARKADASLARIM):
 * Öğrenciye yalnızca kendi kaldığı yurt/oda bilgisi ile aynı odadaki öğrencilerin
 * izin verilen temel bilgilerini (öğrenci no, ad soyad, bölüm) gösterir.
 */
public class StudentRoomView {

    private final PlacementFacade placementFacade;
    private final VBox root;

    public StudentRoomView(PlacementFacade placementFacade) {
        this.placementFacade = Objects.requireNonNull(placementFacade, "placementFacade null olamaz.");
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private VBox buildView() {
        VBox container = new VBox(16);
        container.setPadding(new Insets(24));

        Label pageTitle = new Label("Odam ve Oda Arkadaşlarım");
        pageTitle.getStyleClass().add("page-title");

        Optional<PlacementRecord> ownPlacement = placementFacade.getOwnActivePlacement();
        if (ownPlacement.isEmpty()) {
            VBox emptyCard = new VBox(10);
            emptyCard.getStyleClass().add("card");
            emptyCard.setMaxWidth(680);

            Label emptyTitle = new Label("Aktif Oda Yerleştirmesi Bulunmuyor");
            emptyTitle.getStyleClass().add("section-title");
            Label emptyDesc = new Label("Henüz bir yurt odasına yerleştirilmediniz. Oda atamanız için yurt personeli ile iletişime geçiniz.");
            emptyDesc.getStyleClass().add("muted-text");
            emptyDesc.setWrapText(true);

            emptyCard.getChildren().addAll(emptyTitle, emptyDesc);
            container.getChildren().addAll(pageTitle, emptyCard);
            return container;
        }

        PlacementRecord placement = ownPlacement.get();
        AbstractRoom room = placement.getRoom();
        int activeCount = placementFacade.getActiveOccupantCount(room.getId());

        VBox roomCard = new VBox(12);
        roomCard.getStyleClass().add("card");
        roomCard.setMaxWidth(760);

        Label roomHeading = new Label("Kaldığım Yurt ve Oda Bilgileri");
        roomHeading.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints(180);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        addRow(grid, 0, "Yurt / Bina:", safe(room.getBina()) + " (" + safe(room.getBinaKodu()) + ")");
        addRow(grid, 1, "Oda Numarası:", safe(room.getOdaNo()) + " (" + room.getKat() + ". Kat)");
        addRow(grid, 2, "Oda Tipi:", safe(room.getRoomType()));
        addRow(grid, 3, "Kapasite / Doluluk:", activeCount + " / " + room.getKapasite()
                + " (%" + room.getOccupancyPercent(activeCount) + ")");
        addRow(grid, 4, "Özellikler:", safe(room.getOzellikler()));
        addRow(grid, 5, "Yerleşme Tarihi:", safe(placement.getStartDate()));

        roomCard.getChildren().addAll(roomHeading, grid);

        VBox matesCard = new VBox(10);
        matesCard.getStyleClass().add("card");
        matesCard.setMaxWidth(760);

        Label matesHeading = new Label("Oda Arkadaşlarım (Yalnızca İzin Verilen Temel Bilgiler)");
        matesHeading.getStyleClass().add("section-title");

        TableView<RoommateInfo> matesTable = new TableView<>();
        matesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        matesTable.setPlaceholder(new Label("Bu odada başka öğrenci bulunmamaktadır."));
        matesTable.setPrefHeight(220);

        TableColumn<RoommateInfo, String> noCol = new TableColumn<>("Öğrenci No");
        noCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().studentNo())));

        TableColumn<RoommateInfo, String> nameCol = new TableColumn<>("Ad Soyad");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().adSoyad())));

        TableColumn<RoommateInfo, String> deptCol = new TableColumn<>("Bölüm");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().bolum())));

        matesTable.getColumns().addAll(List.of(noCol, nameCol, deptCol));
        matesTable.setItems(FXCollections.observableArrayList(placementFacade.getOwnRoommates()));

        matesCard.getChildren().addAll(matesHeading, matesTable);
        container.getChildren().addAll(pageTitle, roomCard, matesCard);
        return container;
    }

    private void addRow(GridPane grid, int row, String labelText, String valueText) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        Label val = new Label(valueText);
        val.setWrapText(true);
        grid.add(lbl, 0, row);
        grid.add(val, 1, row);
    }

    private static String safe(String val) {
        return val == null || val.isBlank() ? "-" : val;
    }
}
