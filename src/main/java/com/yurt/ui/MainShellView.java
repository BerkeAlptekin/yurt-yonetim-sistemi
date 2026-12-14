package com.yurt.ui;

import com.yurt.config.SessionManager;
import com.yurt.model.AbstractUser;
import com.yurt.model.ScreenType;
import com.yurt.pattern.facade.PlacementFacade;
import com.yurt.service.AuthService;
import com.yurt.service.AuthorizationException;
import com.yurt.service.LeaveService;
import com.yurt.service.StudentService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Rol bazlı dinamik sol menüye sahip ana uygulama kabuğu.
 * 1., 2. ve 3. Kişi ekranlarını aktif kullanıcının getAllowedScreens() listesine göre bağlar.
 */
public class MainShellView {

    private final AuthService authService;
    private final StudentService studentService;
    private final PlacementFacade placementFacade;
    private final LeaveService leaveService;
    private final Runnable onLogout;
    private final BorderPane root;
    private final Map<ScreenType, Button> navButtons = new LinkedHashMap<>();

    public MainShellView(
            AuthService authService,
            StudentService studentService,
            PlacementFacade placementFacade,
            LeaveService leaveService,
            Runnable onLogout
    ) {
        this.authService = Objects.requireNonNull(authService, "authService null olamaz.");
        this.studentService = Objects.requireNonNull(studentService, "studentService null olamaz.");
        this.placementFacade = Objects.requireNonNull(placementFacade, "placementFacade null olamaz.");
        this.leaveService = Objects.requireNonNull(leaveService, "leaveService null olamaz.");
        this.onLogout = Objects.requireNonNull(onLogout, "onLogout null olamaz.");
        this.root = buildView();
    }

    public Parent getRoot() {
        return root;
    }

    private BorderPane buildView() {
        AbstractUser currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new AuthorizationException("Aktif oturum bulunamadı.");
        }

        BorderPane shell = new BorderPane();

        // Üst Çubuk
        HBox topBar = new HBox(12);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label appTitle = new Label("PRJ-2: Yurt Yönetim Sistemi");
        appTitle.getStyleClass().add("top-bar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label(currentUser.getAdSoyad());
        userLabel.getStyleClass().add("top-bar-user");

        Label roleBadge = new Label(currentUser.getRole().getDisplayName());
        roleBadge.getStyleClass().add("role-badge");

        Button logoutButton = new Button("Çıkış Yap");
        logoutButton.getStyleClass().add("btn-logout");
        logoutButton.setOnAction(e -> {
            authService.logout();
            onLogout.run();
        });

        topBar.getChildren().addAll(appTitle, spacer, userLabel, roleBadge, logoutButton);
        shell.setTop(topBar);

        // Sol Dinamik Menü
        VBox sidebar = new VBox(6);
        sidebar.getStyleClass().add("sidebar");

        Label menuHeading = new Label("YETKİLİ EKRANLAR");
        menuHeading.getStyleClass().add("sidebar-heading");
        sidebar.getChildren().add(menuHeading);

        List<ScreenType> allowedScreens = currentUser.getAllowedScreens();
        for (ScreenType screen : allowedScreens) {
            Button btn = new Button(screen.getDisplayName());
            btn.getStyleClass().add("nav-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> navigateTo(screen));
            navButtons.put(screen, btn);
            sidebar.getChildren().add(btn);
        }

        shell.setLeft(sidebar);
        this.rootRef = shell;

        if (!allowedScreens.isEmpty()) {
            navigateTo(allowedScreens.get(0));
        }

        return shell;
    }

    private BorderPane rootRef;

    private void navigateTo(ScreenType screen) {
        try {
            authService.requireScreenAccess(screen);
        } catch (AuthorizationException ex) {
            Label denied = new Label(ex.getMessage());
            denied.getStyleClass().add("banner-error");
            VBox box = new VBox(denied);
            box.setPadding(new Insets(24));
            rootRef.setCenter(box);
            return;
        }

        for (Map.Entry<ScreenType, Button> entry : navButtons.entrySet()) {
            entry.getValue().getStyleClass().remove("nav-button-active");
            if (entry.getKey() == screen) {
                entry.getValue().getStyleClass().add("nav-button-active");
            }
        }

        Node view = createScreenView(screen);
        rootRef.setCenter(view);
    }

    private Node createScreenView(ScreenType screen) {
        return switch (screen) {
            case OGRENCI_PROFIL -> new StudentProfileView(studentService, authService).getRoot();
            case PERSONEL_OGRENCI_YONETIMI -> new StaffStudentManagementView(studentService).getRoot();
            case OGRENCI_ODA_ARKADASLARIM -> new StudentRoomView(placementFacade).getRoot();
            case PERSONEL_ODA_YONETIMI -> new StaffRoomManagementView(placementFacade).getRoot();
            case PERSONEL_YERLESTIRME -> new StaffPlacementView(placementFacade, studentService).getRoot();
            case OGRENCI_IZIN_OLUSTUR -> new StudentLeaveRequestView(leaveService).getRoot();
            case OGRENCI_IZIN_GECMISI -> new StudentLeaveHistoryView(leaveService).getRoot();
            case PERSONEL_IZIN_ONAY -> new StaffLeaveApprovalView(leaveService).getRoot();
            case PERSONEL_IZIN_RAPOR -> new StaffLeaveReportView(leaveService).getRoot();
        };
    }
}
