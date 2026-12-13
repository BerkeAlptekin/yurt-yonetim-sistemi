package com.yurt.ui;

import com.yurt.model.ScreenType;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * 2. ve 3. Kişi modüllerinin Faz 3 entegrasyonu için dinamik menüye hazır yer tutucu ekranı.
 */
public class ModulePlaceholderView {

    private final VBox root;

    public ModulePlaceholderView(
            ScreenType screen,
            String ownerLabel,
            String branchName,
            String patternsDescription
    ) {
        this.root = new VBox(16);
        this.root.setPadding(new Insets(24));

        Label pageTitle = new Label(screen.getDisplayName());
        pageTitle.getStyleClass().add("page-title");

        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setMaxWidth(680);

        Label infoTitle = new Label("Modül Entegrasyon Noktası (Faz 3 Birleştirme Bekleniyor)");
        infoTitle.getStyleClass().add("section-title");

        Label owner = new Label("Sorumlu Üye / Dal: " + ownerLabel + " (" + branchName + ")");
        Label patterns = new Label("Tasarım Desenleri / Soyutlama: " + patternsDescription);
        patterns.setWrapText(true);

        Label note = new Label(
                "Bu ekran rol bazlı menü sözleşmesine (ScreenType) bağlıdır. " +
                "İlgili ekip üyesinin dalı birleştirildiğinde doğrudan gerçek ekran bileşeni ile değiştirilecektir."
        );
        note.getStyleClass().add("muted-text");
        note.setWrapText(true);

        card.getChildren().addAll(infoTitle, owner, patterns, note);
        this.root.getChildren().addAll(pageTitle, card);
    }

    public Node getRoot() {
        return root;
    }
}
