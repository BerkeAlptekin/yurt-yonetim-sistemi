package com.yurt.ui;

import com.yurt.service.LeaveService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;

import java.util.Objects;

public class StudentLeaveRequestView {

    private final LeaveService leaveService;
    private final ScrollPane root;

    public StudentLeaveRequestView(LeaveService leaveService) {
        this.leaveService = Objects.requireNonNull(leaveService);
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private ScrollPane buildView() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label pageTitle = new Label("İzin Talebi Oluştur");
        pageTitle.getStyleClass().add("page-title");

        VBox formCard = new VBox(14);
        formCard.getStyleClass().add("card");
        formCard.setMaxWidth(760);

        Label formTitle = new Label("İzin Bilgileri");
        formTitle.getStyleClass().add("section-title");

        Label startDateLabel = new Label("Başlangıç Tarihi:");
        DatePicker startDatePicker = new DatePicker();

        Label endDateLabel = new Label("Bitiş Tarihi:");
        DatePicker endDatePicker = new DatePicker();

        Label reasonLabel = new Label("İzin Nedeni:");
        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("İzin nedeninizi açıklayınız...");
        reasonArea.setPrefRowCount(4);
        reasonArea.setWrapText(true);

        Button submitButton = new Button("İzin Talebi Gönder");
        submitButton.getStyleClass().add("btn-primary");
        Label feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);

        formCard.getChildren().addAll(
                formTitle,
                startDateLabel,
                startDatePicker,
                endDateLabel,
                endDatePicker,
                reasonLabel,
                reasonArea,
                submitButton,
                feedbackLabel
        );

        submitButton.setOnAction(event -> {
            try {
                leaveService.submitLeaveRequest(
                        startDatePicker.getValue(),
                        endDatePicker.getValue(),
                        reasonArea.getText()
                );

                feedbackLabel.setText("İzin talebiniz başarıyla gönderildi!");
                feedbackLabel.getStyleClass().setAll("banner-success");

                startDatePicker.setValue(null);
                endDatePicker.setValue(null);
                reasonArea.clear();

            } catch (Exception e) {
                feedbackLabel.setText("Hata: " + e.getMessage());
                feedbackLabel.getStyleClass().setAll("banner-error");
            }
        });

        content.getChildren().addAll(
                pageTitle,
                formCard
        );
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        return scrollPane;
    }
}