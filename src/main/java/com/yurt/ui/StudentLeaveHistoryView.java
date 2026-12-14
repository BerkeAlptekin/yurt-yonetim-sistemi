
package com.yurt.ui;

import com.yurt.service.LeaveService;
import com.yurt.model.LeaveRequest;
import com.yurt.model.NotificationRecord;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;

public class StudentLeaveHistoryView {

    private final LeaveService leaveService;
    private final ScrollPane root;

    public StudentLeaveHistoryView(LeaveService leaveService) {
        this.leaveService = Objects.requireNonNull(leaveService);
        this.root = buildView();
    }

    public Node getRoot() {
        return root;
    }

    private ScrollPane buildView() {

        VBox content = new VBox(18);
        content.setPadding(new Insets(24));

        Label pageTitle = new Label("İzinlerim ve Bildirimlerim");
        pageTitle.getStyleClass().add("page-title");

        // İZİN GEÇMİŞİ
        VBox historyCard = new VBox(14);
        historyCard.getStyleClass().add("card");

        Label historyTitle = new Label("İzin Geçmişi");
        historyTitle.getStyleClass().add("section-title");

        VBox historyList = new VBox(12);

        List<LeaveRequest> requests =
                leaveService.getMyLeaveHistory();

        if (requests.isEmpty()) {
            historyList.getChildren().add(
                    new Label("Henüz izin talebiniz bulunmamaktadır.")
            );
        }

        for (LeaveRequest request : requests) {

            VBox requestCard = new VBox(8);
            requestCard.getStyleClass().add("card");

            requestCard.getChildren().addAll(
                    new Label("İzin Talebi #" + request.getId()),
                    new Label("Başlangıç Tarihi: " + request.getStartDate()),
                    new Label("Bitiş Tarihi: " + request.getEndDate()),
                    new Label("İzin Nedeni: " + request.getReason()),
                    new Label("Durum: " + request.getStatus()),
                    new Label("Personel Notu: " + request.getStaffNote())
            );

            historyList.getChildren().add(requestCard);
        }

        historyCard.getChildren().addAll(
                historyTitle,
                historyList
        );

        // BİLDİRİMLER
        VBox notificationCard = new VBox(14);
        notificationCard.getStyleClass().add("card");

        Label notificationTitle = new Label("Bildirimlerim");
        notificationTitle.getStyleClass().add("section-title");

        VBox notificationList = new VBox(12);

        List<NotificationRecord> notifications =
                leaveService.getMyNotifications();

        if (notifications.isEmpty()) {
            notificationList.getChildren().add(
                    new Label("Henüz bildiriminiz bulunmamaktadır.")
            );
        }

        for (NotificationRecord notification : notifications) {

            VBox item = new VBox(8);
            item.getStyleClass().add("card");

            Label title = new Label(notification.title());
            Label message = new Label(notification.message());
            Label date = new Label(
                    "Tarih: " + notification.createdAt()
            );

            Label readStatus = new Label(
                    notification.isRead() ? "Okundu" : "Okunmadı"
            );

            item.getChildren().addAll(
                    title,
                    message,
                    date,
                    readStatus
            );

            if (!notification.isRead()) {

                Button readButton =
                        new Button("Okundu Olarak İşaretle");

                readButton.getStyleClass().add("btn-secondary");

                readButton.setOnAction(event -> {

                    boolean success =
                            leaveService.markMyNotificationAsRead(
                                    notification.id()
                            );

                    if (success) {
                        readStatus.setText("Okundu");
                        readButton.setDisable(true);
                    }
                });

                item.getChildren().add(readButton);
            }

            notificationList.getChildren().add(item);
        }

        notificationCard.getChildren().addAll(
                notificationTitle,
                notificationList
        );

        content.getChildren().addAll(
                pageTitle,
                historyCard,
                notificationCard
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        return scrollPane;
    }
}
