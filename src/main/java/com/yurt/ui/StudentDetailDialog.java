package com.yurt.ui;

import com.yurt.contract.LeaveHistoryRecord;
import com.yurt.model.Ogrenci;
import com.yurt.model.StudentDetail;
import com.yurt.model.StudentListItem;
import com.yurt.service.StudentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Personel Öğrenci Detay ekranı: öğrenci kişisel/oda bilgileri ile
 * LeaveHistoryProvider üzerinden alınan izin geçmişini gösterir.
 */
public class StudentDetailDialog extends Dialog<Void> {

    public StudentDetailDialog(StudentService studentService, int studentId) {
        StudentDetail detail = studentService.getStudentDetail(studentId);
        StudentListItem info = detail.studentInfo();
        Ogrenci o = info.getOgrenci();

        setTitle("Öğrenci Detayı ve İzin Geçmişi");
        setHeaderText(o.getAdSoyad() + " — Öğrenci No: " + o.getOgrenciNo());

        ButtonType closeType = new ButtonType("Kapat", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().add(closeType);
        getDialogPane().setPrefWidth(760);
        getDialogPane().setPrefHeight(560);

        VBox content = new VBox(14);
        content.setPadding(new Insets(12));

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(14);
        infoGrid.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints(170);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        infoGrid.getColumnConstraints().addAll(c1, c2);

        addRow(infoGrid, 0, "Kullanıcı Adı:", safe(o.getKullaniciAdi()));
        addRow(infoGrid, 1, "E-posta:", safe(o.getEmail()));
        addRow(infoGrid, 2, "Telefon:", safe(o.getTelefon()));
        addRow(infoGrid, 3, "Bölüm:", safe(o.getBolum()));
        addRow(infoGrid, 4, "Adres:", safe(o.getAdres()));
        addRow(infoGrid, 5, "Acil Durum İletişim:", safe(o.getAcilDurumIletisim()));
        addRow(infoGrid, 6, "Kayıt Tarihi:", safe(o.getKayitTarihi()));
        addRow(infoGrid, 7, "Aktif Oda / Bina:", info.getRoomNo() == null
                ? "Yerleştirilmedi"
                : safe(info.getBuildingName()) + " (" + safe(info.getBuildingCode()) + ") — Oda "
                + info.getRoomNo() + " (" + safe(info.getRoomType()) + ")");
        addRow(infoGrid, 8, "Hesap Durumu:", info.getDurumMetni());

        Label leaveTitle = new Label("İzin Geçmişi");
        leaveTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TableView<LeaveHistoryRecord> leaveTable = new TableView<>();
        leaveTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        leaveTable.setPlaceholder(new Label("Bu öğrenciye ait izin talebi bulunmamaktadır."));
        leaveTable.setPrefHeight(220);

        TableColumn<LeaveHistoryRecord, String> startCol = new TableColumn<>("Başlangıç");
        startCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().startDate())));

        TableColumn<LeaveHistoryRecord, String> endCol = new TableColumn<>("Bitiş");
        endCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().endDate())));

        TableColumn<LeaveHistoryRecord, String> reasonCol = new TableColumn<>("İzin Nedeni");
        reasonCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().reason())));

        TableColumn<LeaveHistoryRecord, String> statusCol = new TableColumn<>("Durum");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().status())));

        TableColumn<LeaveHistoryRecord, String> noteCol = new TableColumn<>("Personel Notu");
        noteCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().staffNote())));

        TableColumn<LeaveHistoryRecord, String> createdCol = new TableColumn<>("Talep Tarihi");
        createdCol.setCellValueFactory(c -> new SimpleStringProperty(safe(c.getValue().createdAt())));

        leaveTable.getColumns().addAll(List.of(startCol, endCol, reasonCol, statusCol, noteCol, createdCol));
        leaveTable.setItems(FXCollections.observableArrayList(detail.leaveHistory()));
        VBox.setVgrow(leaveTable, Priority.ALWAYS);

        content.getChildren().addAll(infoGrid, leaveTitle, leaveTable);
        getDialogPane().setContent(content);
    }

    private void addRow(GridPane grid, int row, String labelText, String valueText) {
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-weight: bold;");
        Label val = new Label(valueText);
        val.setWrapText(true);
        grid.add(lbl, 0, row);
        grid.add(val, 1, row);
    }

    private static String safe(String val) {
        return val == null || val.isBlank() ? "-" : val;
    }
}
