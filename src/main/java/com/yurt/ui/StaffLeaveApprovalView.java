
package com.yurt.ui;

import com.yurt.service.LeaveService;
import com.yurt.model.LeaveRequest;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Objects;

public class StaffLeaveApprovalView {

    private final LeaveService leaveService;
    private final ScrollPane root;

    public StaffLeaveApprovalView(LeaveService leaveService) {
        this.leaveService = Objects.requireNonNull(leaveService);
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private ScrollPane buildView() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label pageTitle = new Label("İzin Taleplerini Yönet");
        pageTitle.getStyleClass().add("page-title");

        VBox approvalCard = new VBox(14);
        approvalCard.getStyleClass().add("card");

        Label approvalTitle = new Label("Bekleyen İzin Talepleri");
        approvalTitle.getStyleClass().add("section-title");

        Label feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);

        VBox requestList = new VBox(12);

        loadRequests(requestList, feedbackLabel);

        approvalCard.getChildren().addAll(
                approvalTitle,
                feedbackLabel,
                requestList
        );

        content.getChildren().addAll(
                pageTitle,
                approvalCard
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        return scrollPane;
    }

    private void loadRequests(
            VBox requestList,
            Label feedbackLabel
    ) {

        requestList.getChildren().clear();

        List<LeaveRequest> requests =
                leaveService.getAllLeaveRequests();

        for (LeaveRequest request : requests) {

            if (!"BEKLEMEDE".equals(request.getStatus())) {
                continue;
            }

            VBox requestCard = new VBox(10);
            requestCard.getStyleClass().add("card");

            Label requestLabel = new Label(
                    "İzin Talebi #" + request.getId()
                            + "\nÖğrenci ID: " + request.getStudentId()
                            + "\nBaşlangıç: " + request.getStartDate()
                            + "\nBitiş: " + request.getEndDate()
                            + "\nSebep: " + request.getReason()
            );

            requestLabel.setWrapText(true);

            TextArea staffNoteArea = new TextArea();
            staffNoteArea.setPromptText(
                    "Personel Notu (isteğe bağlı)..."
            );
            staffNoteArea.setPrefRowCount(2);
            staffNoteArea.setWrapText(true);

            Button approveButton = new Button("Onayla");
            approveButton.getStyleClass().add("btn-primary");

            Button rejectButton = new Button("Reddet");
            rejectButton.getStyleClass().add("btn-secondary");

            HBox buttonBox = new HBox(10);
            buttonBox.getChildren().addAll(
                    approveButton,
                    rejectButton
            );

            approveButton.setOnAction(event -> {
                try {
                    boolean success =
                            leaveService.approveLeaveRequest(
                                    request.getId(),
                                    staffNoteArea.getText()
                            );

                    if (success) {
                        feedbackLabel.setText(
                                "İzin talebi başarıyla onaylandı."
                        );

                        loadRequests(requestList, feedbackLabel);
                    } else {
                        feedbackLabel.setText(
                                "İzin talebi onaylanamadı."
                        );
                    }

                } catch (Exception ex) {
                    feedbackLabel.setText(
                            "Hata: " + ex.getMessage()
                    );
                }
            });

            rejectButton.setOnAction(event -> {
                try {
                    boolean success =
                            leaveService.rejectLeaveRequest(
                                    request.getId(),
                                    staffNoteArea.getText()
                            );

                    if (success) {
                        feedbackLabel.setText(
                                "İzin talebi reddedildi."
                        );

                        loadRequests(requestList, feedbackLabel);
                    } else {
                        feedbackLabel.setText(
                                "İzin talebi reddedilemedi."
                        );
                    }

                } catch (Exception ex) {
                    feedbackLabel.setText(
                            "Hata: " + ex.getMessage()
                    );
                }
            });

            requestCard.getChildren().addAll(
                    requestLabel,
                    staffNoteArea,
                    buttonBox
            );

            requestList.getChildren().add(requestCard);
        }

        if (requestList.getChildren().isEmpty()) {
            Label emptyLabel = new Label(
                    "Bekleyen izin talebi bulunmamaktadır."
            );

            requestList.getChildren().add(emptyLabel);
        }
    }
}
