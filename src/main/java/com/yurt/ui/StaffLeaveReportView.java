
package com.yurt.ui;

import com.yurt.model.LeaveRequest;
import com.yurt.service.LeaveService;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class StaffLeaveReportView {

    private final LeaveService leaveService;
    private final ScrollPane root;

    public StaffLeaveReportView(LeaveService leaveService) {
        this.leaveService = Objects.requireNonNull(leaveService);
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private ScrollPane buildView() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label title = new Label("İzinli Öğrenci Raporu");
        title.getStyleClass().add("page-title");

        VBox reportCard = new VBox(14);
        reportCard.getStyleClass().add("card");

        Label sectionTitle = new Label("Tarih Aralığı Seç");
        sectionTitle.getStyleClass().add("section-title");

        DatePicker startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Başlangıç Tarihi");

        DatePicker endDatePicker = new DatePicker();
        endDatePicker.setPromptText("Bitiş Tarihi");

        HBox dateBox = new HBox(10);
        dateBox.getChildren().addAll(
                startDatePicker,
                endDatePicker
        );

        Button reportButton = new Button("Raporu Görüntüle");
        reportButton.getStyleClass().add("btn-primary");

        Label feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);

        VBox resultList = new VBox(12);

        reportButton.setOnAction(event -> {

            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (startDate == null || endDate == null) {
                feedbackLabel.setText(
                        "Lütfen başlangıç ve bitiş tarihlerini seçin."
                );
                return;
            }

            if (endDate.isBefore(startDate)) {
                feedbackLabel.setText(
                        "Bitiş tarihi başlangıç tarihinden önce olamaz."
                );
                return;
            }

            try {

                List<LeaveRequest> requests =
                        leaveService.getLeaveReport(
                                startDate,
                                endDate
                        );

                resultList.getChildren().clear();

                if (requests.isEmpty()) {
                    resultList.getChildren().add(
                            new Label("Bu tarih aralığında izin kaydı bulunamadı.")
                    );

                    feedbackLabel.setText("Rapor oluşturuldu.");
                    return;
                }

                for (LeaveRequest request : requests) {

                    VBox itemCard = new VBox(8);
                    itemCard.getStyleClass().add("card");

                    Label studentLabel = new Label(
                            "Öğrenci ID: " + request.getStudentId()
                    );

                    Label dateLabel = new Label(
                            "Tarih: " + request.getStartDate()
                                    + " - " + request.getEndDate()
                    );

                    Label reasonLabel = new Label(
                            "Sebep: " + request.getReason()
                    );
                    reasonLabel.setWrapText(true);

                    Label statusLabel = new Label(
                            "Durum: " + request.getStatus()
                    );

                    itemCard.getChildren().addAll(
                            studentLabel,
                            dateLabel,
                            reasonLabel,
                            statusLabel
                    );

                    resultList.getChildren().add(itemCard);
                }

                feedbackLabel.setText(
                        "Rapor oluşturuldu. Toplam kayıt: "
                                + requests.size()
                );

            } catch (Exception ex) {
                feedbackLabel.setText(
                        "Hata: " + ex.getMessage()
                );
            }
        });

        reportCard.getChildren().addAll(
                sectionTitle,
                dateBox,
                reportButton,
                feedbackLabel,
                resultList
        );

        content.getChildren().addAll(
                title,
                reportCard
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        return scrollPane;
    }
}
