import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BkashAppUI extends Application {

    // Strictly Black, White & Neon Blue Palette
    private static final String BLACK = "#000000";
    private static final String NEON_BLUE = "#00D4FF";

    private static final double WELCOME_BONUS = 50.0;
    private static final ArrayList<BkashAccount> ACCOUNTS = new ArrayList<>();

    private Stage primaryStage;
    private StackPane rootOverlay;
    private BorderPane appShell;
    private StackPane contentArea;

    private BkashAccount currentUser;
    private String sessionPin;

    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private Button headerBalanceBtn;
    private PauseTransition headerBalanceTimer;
    private boolean headerBalanceVisible = false;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        seedDummyAccounts();

        rootOverlay = new StackPane();
        rootOverlay.getStyleClass().add("app-root");

        Scene scene = new Scene(rootOverlay, 1060, 700);
        applyStylesheet(scene);

        stage.setTitle("bKash — Digital Wallet");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);

        showAuthScreen(true, null);
        stage.show();
    }

    private static void seedDummyAccounts() {
        if (!ACCOUNTS.isEmpty()) {
            return;
        }
        ACCOUNTS.add(new BkashAccount("01711000001", "Maryam Saeed", 10000.0, "12345"));
        ACCOUNTS.add(new BkashAccount("01711000002", "Khaled Rahman", 50000.0, "54321"));
        ACCOUNTS.add(new BkashAccount("01811000003", "Sadia Islam", 2500.0, "01234"));
    }

    // ==================== AUTH SCREEN (LOGIN & REGISTER) ====================

    private void showAuthScreen(boolean showLoginFirst, String prefillMobile) {
        HBox wrapper = new HBox(36);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(40));
        wrapper.getStyleClass().add("auth-backdrop");

        // Left Hero Panel
        VBox hero = new VBox(20);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPrefWidth(400);
        hero.setMaxWidth(400);

        HBox brandRow = new HBox(12);
        brandRow.setAlignment(Pos.CENTER_LEFT);

        StackPane logoBadge = createLogoMark(44);

        Label brandTitle = new Label("bKash");
        brandTitle.getStyleClass().add("hero-brand");

        Label ussdTag = new Label("*247#");
        ussdTag.getStyleClass().add("neon-pill-outline");

        brandRow.getChildren().addAll(logoBadge, brandTitle, ussdTag);

        Label headline = new Label("Instant money.\nZero friction.");
        headline.getStyleClass().add("hero-headline");

        Label subhead = new Label("Send money, recharge any operator, cash out, and track every Taka from a crisp dark workspace.");
        subhead.setWrapText(true);
        subhead.getStyleClass().add("hero-subtext");

        // Demo Quick-Fill Card
        VBox demoCard = new VBox(10);
        demoCard.getStyleClass().add("demo-card");
        demoCard.setPadding(new Insets(16));

        Label demoTitle = new Label("QUICK TEST ACCOUNTS  (CLICK TO FILL)");
        demoTitle.getStyleClass().add("section-kicker");
        demoCard.getChildren().add(demoTitle);

        // Auth Card (Right)
        VBox authCard = new VBox(20);
        authCard.getStyleClass().add("surface-card-glow");
        authCard.setPadding(new Insets(32));
        authCard.setPrefWidth(440);
        authCard.setMaxWidth(440);

        // Mode Toggle Tabs
        HBox tabBar = new HBox(8);
        tabBar.getStyleClass().add("segmented-bar");
        tabBar.setPadding(new Insets(5));

        Button loginTab = new Button("LOGIN");
        loginTab.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(loginTab, Priority.ALWAYS);

        Button registerTab = new Button("REGISTER");
        registerTab.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(registerTab, Priority.ALWAYS);

        tabBar.getChildren().addAll(loginTab, registerTab);

        // Login Form Controls
        TextField loginMobileField = createTextField("01XXXXXXXXX");
        if (prefillMobile != null) {
            loginMobileField.setText(prefillMobile);
        }
        PasswordField loginPinField = createPasswordField("5-digit PIN");
        Label loginStatus = createStatusBanner();

        Button loginSubmit = createPrimaryButton("SIGN IN");
        loginSubmit.setMaxWidth(Double.MAX_VALUE);

        Runnable doLogin = () -> {
            String mobile = loginMobileField.getText().trim();
            String pin = loginPinField.getText().trim();

            if (!BkashAccount.isValidMobileNumber(mobile)) {
                setStatus(loginStatus, "Enter a valid 11-digit mobile number starting with 01.", false);
                return;
            }
            BkashAccount acc = findAccount(mobile);
            if (acc == null) {
                setStatus(loginStatus, "Account not found. Check the number or register a new one.", false);
                return;
            }
            if (!acc.verifyPin(pin)) {
                setStatus(loginStatus, "Wrong PIN. Please try again.", false);
                loginPinField.clear();
                return;
            }

            this.currentUser = acc;
            this.sessionPin = pin;
            showAppShell();
        };

        loginSubmit.setOnAction(e -> doLogin.run());
        loginPinField.setOnAction(e -> doLogin.run());
        loginMobileField.setOnAction(e -> loginPinField.requestFocus());

        VBox loginForm = new VBox(14,
                labeledField("MOBILE NUMBER", loginMobileField),
                labeledField("5-DIGIT PIN", loginPinField),
                loginStatus,
                loginSubmit
        );

        // Register Form Controls
        TextField regNameField = createTextField("e.g. Tanvir Ahmed");
        TextField regMobileField = createTextField("01XXXXXXXXX");
        PasswordField regPinField = createPasswordField("5-digit PIN");
        PasswordField regConfirmPinField = createPasswordField("Re-enter 5-digit PIN");
        Label regStatus = createStatusBanner();

        Label bonusNote = new Label("New accounts receive a 50.00 Tk welcome bonus.");
        bonusNote.getStyleClass().add("hint-neon");

        Button regSubmit = createPrimaryButton("CREATE ACCOUNT");
        regSubmit.setMaxWidth(Double.MAX_VALUE);

        VBox registerForm = new VBox(12,
                labeledField("FULL NAME", regNameField),
                labeledField("MOBILE NUMBER", regMobileField),
                labeledField("SET 5-DIGIT PIN", regPinField),
                labeledField("CONFIRM PIN", regConfirmPinField),
                bonusNote,
                regStatus,
                regSubmit
        );

        StackPane formHolder = new StackPane(loginForm, registerForm);

        Runnable activateLoginTab = () -> {
            loginTab.getStyleClass().setAll("button", "seg-btn-active");
            registerTab.getStyleClass().setAll("button", "seg-btn");
            loginForm.setVisible(true);
            loginForm.setManaged(true);
            registerForm.setVisible(false);
            registerForm.setManaged(false);
        };

        Runnable activateRegisterTab = () -> {
            registerTab.getStyleClass().setAll("button", "seg-btn-active");
            loginTab.getStyleClass().setAll("button", "seg-btn");
            registerForm.setVisible(true);
            registerForm.setManaged(true);
            loginForm.setVisible(false);
            loginForm.setManaged(false);
        };

        loginTab.setOnAction(e -> activateLoginTab.run());
        registerTab.setOnAction(e -> activateRegisterTab.run());

        Runnable doRegister = () -> {
            String name = regNameField.getText().trim();
            String mobile = regMobileField.getText().trim();
            String pin = regPinField.getText().trim();
            String confirmPin = regConfirmPinField.getText().trim();

            if (name.isEmpty()) {
                setStatus(regStatus, "Name cannot be empty.", false);
                return;
            }
            if (!BkashAccount.isValidMobileNumber(mobile)) {
                setStatus(regStatus, "Mobile number must be 11 digits starting with 01.", false);
                return;
            }
            if (findAccount(mobile) != null) {
                setStatus(regStatus, "An account with this mobile number already exists.", false);
                return;
            }
            if (!BkashAccount.isValidPin(pin)) {
                setStatus(regStatus, "PIN must be exactly 5 digits.", false);
                return;
            }
            if (!pin.equals(confirmPin)) {
                setStatus(regStatus, "PINs do not match.", false);
                return;
            }

            BkashAccount newAcc = new BkashAccount(mobile, name, WELCOME_BONUS, pin);
            ACCOUNTS.add(newAcc);

            regNameField.clear();
            regMobileField.clear();
            regPinField.clear();
            regConfirmPinField.clear();
            clearStatus(regStatus);

            loginMobileField.setText(mobile);
            loginPinField.clear();
            activateLoginTab.run();
            setStatus(loginStatus, "Account created with 50.00 Tk bonus! Enter your PIN to sign in.", true);
            loginPinField.requestFocus();
        };

        regSubmit.setOnAction(e -> doRegister.run());
        regConfirmPinField.setOnAction(e -> doRegister.run());

        // Populate Demo Quick-Fill buttons
        String[][] demos = {
                {"Maryam Saeed", "01711000001", "12345"},
                {"Khaled Rahman", "01711000002", "54321"},
                {"Sadia Islam", "01811000003", "01234"}
        };
        for (String[] demo : demos) {
            Button demoBtn = new Button();
            demoBtn.setMaxWidth(Double.MAX_VALUE);
            demoBtn.getStyleClass().add("demo-row-btn");

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            Label nameLbl = new Label(demo[0]);
            nameLbl.getStyleClass().add("demo-name");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label credLbl = new Label(demo[1] + "  •  PIN " + demo[2]);
            credLbl.getStyleClass().add("demo-cred");
            row.getChildren().addAll(nameLbl, sp, credLbl);

            demoBtn.setGraphic(row);
            demoBtn.setOnAction(e -> {
                activateLoginTab.run();
                loginMobileField.setText(demo[1]);
                loginPinField.setText(demo[2]);
                clearStatus(loginStatus);
            });
            demoCard.getChildren().add(demoBtn);
        }

        hero.getChildren().addAll(brandRow, headline, subhead, demoCard);
        authCard.getChildren().addAll(tabBar, formHolder);

        if (showLoginFirst) {
            activateLoginTab.run();
        } else {
            activateRegisterTab.run();
        }

        wrapper.getChildren().addAll(hero, authCard);

        rootOverlay.getChildren().setAll(wrapper);
        fadeIn(wrapper);
    }

    // ==================== MAIN APP SHELL (SIDEBAR + CONTENT) ====================

    private void showAppShell() {
        appShell = new BorderPane();
        appShell.getStyleClass().add("app-shell");

        VBox sidebar = buildSidebar();
        appShell.setLeft(sidebar);

        VBox rightPane = new VBox();
        rightPane.getStyleClass().add("workspace");

        HBox topBar = buildTopBar();
        contentArea = new StackPane();
        contentArea.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        rightPane.getChildren().addAll(topBar, contentArea);
        appShell.setCenter(rightPane);

        rootOverlay.getChildren().setAll(appShell);
        navigateTo("dashboard");
        fadeIn(appShell);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.setPrefWidth(238);
        sidebar.setMinWidth(238);
        sidebar.setPadding(new Insets(24, 16, 20, 16));
        sidebar.getStyleClass().add("sidebar");

        // Brand Header
        HBox brand = new HBox(10);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 6, 14, 6));

        Label brandText = new Label("bKash");
        brandText.getStyleClass().add("sidebar-brand");
        Label tag = new Label("*247#");
        tag.getStyleClass().add("neon-pill-mini");
        brand.getChildren().addAll(createLogoMark(32), brandText, tag);

        // User Profile Box
        HBox profileBox = new HBox(12);
        profileBox.setAlignment(Pos.CENTER_LEFT);
        profileBox.setPadding(new Insets(12));
        profileBox.getStyleClass().add("profile-pill");

        String initial = currentUser.getAccountHolderName().substring(0, 1).toUpperCase();
        StackPane avatar = new StackPane();
        Circle ring = new Circle(18, Color.web(BLACK));
        ring.setStroke(Color.web(NEON_BLUE));
        ring.setStrokeWidth(1.8);
        Label initLbl = new Label(initial);
        initLbl.getStyleClass().add("avatar-letter");
        avatar.getChildren().addAll(ring, initLbl);

        VBox userMeta = new VBox(2);
        Label uName = new Label(currentUser.getAccountHolderName());
        uName.getStyleClass().add("profile-name");
        Label uMob = new Label(currentUser.getMobileNumber());
        uMob.getStyleClass().add("profile-mobile");
        userMeta.getChildren().addAll(uName, uMob);

        profileBox.getChildren().addAll(avatar, userMeta);

        Label menuKicker = new Label("MENU");
        menuKicker.getStyleClass().add("section-kicker");
        menuKicker.setPadding(new Insets(12, 8, 4, 8));

        navButtons.clear();
        VBox navList = new VBox(6);
        navList.getChildren().addAll(
                createNavButton("dashboard", "◈", "Dashboard"),
                createNavButton("send", "↗", "Send Money"),
                createNavButton("recharge", "⚡", "Mobile Recharge"),
                createNavButton("cashout", "↓", "Cash Out"),
                createNavButton("cashin", "+", "Cash In"),
                createNavButton("statement", "≡", "Mini Statement"),
                createNavButton("mybkash", "◎", "My bKash")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("⎋   Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setOnAction(e -> {
            stopHeaderBalanceTimer();
            currentUser = null;
            sessionPin = null;
            showAuthScreen(true, null);
        });

        sidebar.getChildren().addAll(brand, profileBox, menuKicker, navList, spacer, logoutBtn);
        return sidebar;
    }

    private Button createNavButton(String key, String icon, String label) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-btn");

        HBox inner = new HBox(12);
        inner.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(icon);
        iconLbl.setMinWidth(20);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.getStyleClass().add("nav-icon");

        Label textLbl = new Label(label);
        textLbl.getStyleClass().add("nav-text");

        inner.getChildren().addAll(iconLbl, textLbl);
        btn.setGraphic(inner);
        btn.setOnAction(e -> navigateTo(key));

        navButtons.put(key, btn);
        return btn;
    }

    private HBox buildTopBar() {
        HBox topBar = new HBox(16);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(18, 28, 16, 28));
        topBar.getStyleClass().add("topbar");

        Label greeting = new Label("Welcome, " + currentUser.getAccountHolderName());
        greeting.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBalanceVisible = false;
        headerBalanceBtn = new Button("৳   Tap for Balance");
        headerBalanceBtn.getStyleClass().add("balance-pill-btn");
        headerBalanceBtn.setOnAction(e -> toggleHeaderBalance());

        topBar.getChildren().addAll(greeting, spacer, headerBalanceBtn);
        return topBar;
    }

    private void toggleHeaderBalance() {
        stopHeaderBalanceTimer();
        if (headerBalanceVisible) {
            hideHeaderBalance();
            return;
        }
        String bal = fetchBalanceText(currentUser, sessionPin);
        headerBalanceBtn.setText("৳   " + bal);
        headerBalanceBtn.getStyleClass().setAll("button", "balance-pill-btn-active");
        headerBalanceVisible = true;

        headerBalanceTimer = new PauseTransition(Duration.seconds(5));
        headerBalanceTimer.setOnFinished(ev -> hideHeaderBalance());
        headerBalanceTimer.play();
    }

    private void hideHeaderBalance() {
        headerBalanceVisible = false;
        if (headerBalanceBtn != null) {
            headerBalanceBtn.setText("৳   Tap for Balance");
            headerBalanceBtn.getStyleClass().setAll("button", "balance-pill-btn");
        }
    }

    private void stopHeaderBalanceTimer() {
        if (headerBalanceTimer != null) {
            headerBalanceTimer.stop();
            headerBalanceTimer = null;
        }
    }

    private void navigateTo(String key) {
        for (Map.Entry<String, Button> entry : navButtons.entrySet()) {
            if (entry.getKey().equals(key)) {
                entry.getValue().getStyleClass().setAll("button", "nav-btn-active");
            } else {
                entry.getValue().getStyleClass().setAll("button", "nav-btn");
            }
        }

        Node view;
        switch (key) {
            case "send":
                view = buildSendMoneyView();
                break;
            case "recharge":
                view = buildMobileRechargeView();
                break;
            case "cashout":
                view = buildCashOutView();
                break;
            case "cashin":
                view = buildCashInView();
                break;
            case "statement":
                view = buildMiniStatementView();
                break;
            case "mybkash":
                view = buildMyBkashView();
                break;
            case "dashboard":
            default:
                view = buildDashboardView();
                break;
        }

        ScrollPane scroll = wrapInScrollPane(view);
        contentArea.getChildren().setAll(scroll);
        fadeIn(scroll);
    }

    // ==================== VIEW 1: DASHBOARD ====================

    private Node buildDashboardView() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(24, 28, 28, 28));

        // Hero Wallet Balance Card
        HBox walletCard = new HBox(24);
        walletCard.setAlignment(Pos.CENTER_LEFT);
        walletCard.setPadding(new Insets(26, 28, 26, 28));
        walletCard.getStyleClass().add("wallet-hero-card");

        VBox leftInfo = new VBox(8);
        Label badge = new Label("ACTIVE PERSONAL ACCOUNT");
        badge.getStyleClass().add("neon-kicker");

        Label balanceValue = new Label("•••••• Tk");
        balanceValue.getStyleClass().add("hero-balance");

        Label accountMeta = new Label(currentUser.getAccountHolderName() + "   •   " + formatMobile(currentUser.getMobileNumber()));
        accountMeta.getStyleClass().add("muted-text");

        leftInfo.getChildren().addAll(badge, balanceValue, accountMeta);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        final boolean[] revealed = {false};
        Button revealBtn = createOutlineNeonButton("Show Balance");
        revealBtn.setOnAction(e -> {
            revealed[0] = !revealed[0];
            if (revealed[0]) {
                balanceValue.setText(fetchBalanceText(currentUser, sessionPin));
                revealBtn.setText("Hide Balance");
            } else {
                balanceValue.setText("•••••• Tk");
                revealBtn.setText("Show Balance");
            }
        });

        Button quickCashIn = createPrimaryButton("+ Cash In");
        quickCashIn.setOnAction(e -> navigateTo("cashin"));

        VBox rightActions = new VBox(10, revealBtn, quickCashIn);
        rightActions.setAlignment(Pos.CENTER_RIGHT);

        walletCard.getChildren().addAll(leftInfo, spacer, rightActions);

        // Quick Actions Grid
        Label actionsKicker = new Label("QUICK ACTIONS");
        actionsKicker.getStyleClass().add("section-kicker");

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(14);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            grid.getColumnConstraints().add(cc);
        }

        grid.add(createActionTile("↗", "Send Money", "Free up to 500 Tk", () -> navigateTo("send")), 0, 0);
        grid.add(createActionTile("⚡", "Recharge", "20 – 1,000 Tk • Free", () -> navigateTo("recharge")), 1, 0);
        grid.add(createActionTile("↓", "Cash Out", "1.85% agent fee", () -> navigateTo("cashout")), 2, 0);
        grid.add(createActionTile("+", "Cash In", "Up to 25,000 Tk", () -> navigateTo("cashin")), 3, 0);

        // Recent Transactions Section
        HBox recentHeader = new HBox(12);
        recentHeader.setAlignment(Pos.CENTER_LEFT);
        Label recentKicker = new Label("RECENT ACTIVITY");
        recentKicker.getStyleClass().add("section-kicker");
        Region sp2 = new Region();
        HBox.setHgrow(sp2, Priority.ALWAYS);
        Button viewAllBtn = new Button("View Full Statement →");
        viewAllBtn.getStyleClass().add("link-neon-btn");
        viewAllBtn.setOnAction(e -> navigateTo("statement"));
        recentHeader.getChildren().addAll(recentKicker, sp2, viewAllBtn);

        VBox recentList = new VBox(10);
        List<ParsedTransaction> txs = fetchTransactions(currentUser, sessionPin);
        if (txs.isEmpty()) {
            recentList.getChildren().add(createEmptyState("No transactions yet.", "Use Send Money, Cash In, or Mobile Recharge to get started."));
        } else {
            int limit = Math.min(4, txs.size());
            for (int i = 0; i < limit; i++) {
                recentList.getChildren().add(createTransactionRow(txs.get(i)));
            }
        }

        page.getChildren().addAll(walletCard, actionsKicker, grid, recentHeader, recentList);
        return page;
    }

    private Button createActionTile(String icon, String title, String subtitle, Runnable action) {
        Button tile = new Button();
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.getStyleClass().add("action-tile");

        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(6, 4, 6, 4));

        StackPane iconCircle = new StackPane();
        Circle bg = new Circle(20, Color.web(BLACK));
        bg.setStroke(Color.web(NEON_BLUE));
        bg.setStrokeWidth(1.5);
        Label ic = new Label(icon);
        ic.getStyleClass().add("tile-icon");
        iconCircle.getChildren().addAll(bg, ic);

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("tile-title");

        Label subLbl = new Label(subtitle);
        subLbl.getStyleClass().add("tile-sub");

        box.getChildren().addAll(iconCircle, titleLbl, subLbl);
        tile.setGraphic(box);
        tile.setOnAction(e -> action.run());
        return tile;
    }

    // ==================== VIEW 2: SEND MONEY ====================

    private Node buildSendMoneyView() {
        VBox page = createFormPage("Send Money", "Transfer instantly to another bKash account. 5.00 Tk fee applies over 500 Tk.");

        VBox card = new VBox(16);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(26));
        card.setMaxWidth(580);

        TextField receiverField = createTextField("01XXXXXXXXX");

        // Quick-pick other registered accounts
        FlowPane contactsPane = new FlowPane(8, 8);
        for (BkashAccount acc : ACCOUNTS) {
            if (!acc.getMobileNumber().equals(currentUser.getMobileNumber())) {
                Button chip = new Button(acc.getAccountHolderName() + " • " + acc.getMobileNumber());
                chip.getStyleClass().add("chip-btn");
                chip.setOnAction(e -> receiverField.setText(acc.getMobileNumber()));
                contactsPane.getChildren().add(chip);
            }
        }

        TextField amountField = createTextField("0.00");
        FlowPane presets = createAmountPresets(amountField, new String[]{"100", "500", "1000", "2500"});

        // Live Fee Summary Box
        VBox summaryBox = new VBox(6);
        summaryBox.getStyleClass().add("summary-box");
        summaryBox.setPadding(new Insets(14, 16, 14, 16));

        Label sumAmount = new Label("0.00 Tk");
        Label sumFee = new Label("0.00 Tk");
        Label sumTotal = new Label("0.00 Tk");
        sumAmount.getStyleClass().add("summary-val");
        sumFee.getStyleClass().add("summary-val");
        sumTotal.getStyleClass().add("summary-total");

        summaryBox.getChildren().addAll(
                createSummaryRow("Transfer Amount", sumAmount),
                createSummaryRow("Service Fee", sumFee),
                createSummaryRow("Total Deduction", sumTotal)
        );

        amountField.textProperty().addListener((obs, oldV, newV) -> {
            double amt = parsePositiveAmount(newV);
            if (amt > 0) {
                double clean = roundToTwoDecimals(amt);
                double fee = BkashAccount.calculateSendMoneyFee(clean);
                double total = roundToTwoDecimals(clean + fee);
                sumAmount.setText(String.format("%.2f Tk", clean));
                sumFee.setText(String.format("%.2f Tk", fee));
                sumTotal.setText(String.format("%.2f Tk", total));
            } else {
                sumAmount.setText("0.00 Tk");
                sumFee.setText("0.00 Tk");
                sumTotal.setText("0.00 Tk");
            }
        });

        PasswordField pinField = createPasswordField("Enter 5-digit PIN to confirm");
        Label status = createStatusBanner();
        Button submit = createPrimaryButton("SEND MONEY");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            String receiverMob = receiverField.getText().trim();
            if (!BkashAccount.isValidMobileNumber(receiverMob)) {
                setStatus(status, "Invalid receiver mobile number. Must be 11 digits starting with 01.", false);
                return;
            }
            if (receiverMob.equals(currentUser.getMobileNumber())) {
                setStatus(status, "You cannot send money to your own account.", false);
                return;
            }
            BkashAccount receiver = findAccount(receiverMob);
            if (receiver == null) {
                setStatus(status, "Receiver bKash account not found.", false);
                return;
            }
            double amt = parsePositiveAmount(amountField.getText());
            if (amt <= 0) {
                setStatus(status, "Please enter a valid amount greater than 0 Tk.", false);
                return;
            }
            String pin = pinField.getText().trim();
            final boolean[] ok = {false};
            String output = captureOutput(() -> ok[0] = currentUser.sendMoney(receiver, amt, pin));

            if (ok[0]) {
                clearStatus(status);
                receiverField.clear();
                amountField.clear();
                pinField.clear();
                hideHeaderBalance();
                showReceiptModal("Send Money Successful", output);
            } else {
                setStatus(status, cleanErrorOutput(output), false);
                pinField.clear();
            }
        });

        card.getChildren().addAll(
                labeledField("RECEIVER MOBILE NUMBER", receiverField),
                contactsPane,
                labeledField("AMOUNT (TK)", amountField),
                presets,
                summaryBox,
                labeledField("CONFIRM 5-DIGIT PIN", pinField),
                status,
                submit
        );

        page.getChildren().add(card);
        return page;
    }

    // ==================== VIEW 3: MOBILE RECHARGE ====================

    private Node buildMobileRechargeView() {
        VBox page = createFormPage("Mobile Recharge", "Instant prepaid & postpaid recharge across all Bangladeshi operators. Zero fee.");

        VBox card = new VBox(16);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(26));
        card.setMaxWidth(580);

        String[] operators = {"GP", "Robi", "Banglalink", "Airtel", "Teletalk"};
        final String[] selectedOp = {operators[0]};
        List<Button> opBtns = new ArrayList<>();

        HBox opBar = new HBox(8);
        for (String op : operators) {
            Button opBtn = new Button(op);
            opBtn.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(opBtn, Priority.ALWAYS);
            opBtn.getStyleClass().add(op.equals(selectedOp[0]) ? "op-btn-active" : "op-btn");
            opBtn.setOnAction(e -> {
                selectedOp[0] = op;
                for (Button b : opBtns) {
                    b.getStyleClass().setAll("button", b.getText().equals(op) ? "op-btn-active" : "op-btn");
                }
            });
            opBtns.add(opBtn);
            opBar.getChildren().add(opBtn);
        }

        TextField targetField = createTextField("01XXXXXXXXX");
        Button selfBtn = new Button("Use My Number (" + currentUser.getMobileNumber() + ")");
        selfBtn.getStyleClass().add("chip-btn");
        selfBtn.setOnAction(e -> targetField.setText(currentUser.getMobileNumber()));

        TextField amountField = createTextField("20 – 1000");
        FlowPane presets = createAmountPresets(amountField, new String[]{"20", "50", "100", "200", "500"});

        PasswordField pinField = createPasswordField("Enter 5-digit PIN to confirm");
        Label status = createStatusBanner();
        Button submit = createPrimaryButton("RECHARGE NOW");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            String target = targetField.getText().trim();
            if (!BkashAccount.isValidMobileNumber(target)) {
                setStatus(status, "Invalid mobile number. Must be 11 digits starting with 01.", false);
                return;
            }
            double amt = parsePositiveAmount(amountField.getText());
            if (amt < BkashAccount.MIN_RECHARGE || amt > BkashAccount.MAX_RECHARGE) {
                setStatus(status, String.format("Recharge amount must be between %.0f Tk and %.0f Tk.",
                        BkashAccount.MIN_RECHARGE, BkashAccount.MAX_RECHARGE), false);
                return;
            }
            String pin = pinField.getText().trim();
            final boolean[] ok = {false};
            String output = captureOutput(() -> ok[0] = currentUser.mobileRecharge(selectedOp[0], target, amt, pin));

            if (ok[0]) {
                clearStatus(status);
                targetField.clear();
                amountField.clear();
                pinField.clear();
                hideHeaderBalance();
                showReceiptModal("Mobile Recharge Successful", output);
            } else {
                setStatus(status, cleanErrorOutput(output), false);
                pinField.clear();
            }
        });

        card.getChildren().addAll(
                labeledField("SELECT OPERATOR", opBar),
                labeledField("MOBILE NUMBER", targetField),
                selfBtn,
                labeledField("RECHARGE AMOUNT (20 – 1,000 TK)", amountField),
                presets,
                labeledField("CONFIRM 5-DIGIT PIN", pinField),
                status,
                submit
        );

        page.getChildren().add(card);
        return page;
    }

    // ==================== VIEW 4: CASH OUT ====================

    private Node buildCashOutView() {
        VBox page = createFormPage("Cash Out", "Withdraw cash from any bKash Agent point. Standard 1.85% fee applies.");

        VBox card = new VBox(16);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(26));
        card.setMaxWidth(580);

        TextField agentField = createTextField("Agent 11-digit number (01XXXXXXXXX)");
        Button sampleAgent = new Button("Sample Agent • 01700000999");
        sampleAgent.getStyleClass().add("chip-btn");
        sampleAgent.setOnAction(e -> agentField.setText("01700000999"));

        TextField amountField = createTextField("0.00");
        FlowPane presets = createAmountPresets(amountField, new String[]{"500", "1000", "2000", "5000"});

        VBox summaryBox = new VBox(6);
        summaryBox.getStyleClass().add("summary-box");
        summaryBox.setPadding(new Insets(14, 16, 14, 16));

        Label sumAmount = new Label("0.00 Tk");
        Label sumFee = new Label("0.00 Tk");
        Label sumTotal = new Label("0.00 Tk");
        sumAmount.getStyleClass().add("summary-val");
        sumFee.getStyleClass().add("summary-val");
        sumTotal.getStyleClass().add("summary-total");

        summaryBox.getChildren().addAll(
                createSummaryRow("Cash Out Amount", sumAmount),
                createSummaryRow("Agent Fee (1.85%)", sumFee),
                createSummaryRow("Total Deduction", sumTotal)
        );

        amountField.textProperty().addListener((obs, oldV, newV) -> {
            double amt = parsePositiveAmount(newV);
            if (amt > 0) {
                double clean = roundToTwoDecimals(amt);
                double fee = BkashAccount.calculateCashOutFee(clean);
                double total = roundToTwoDecimals(clean + fee);
                sumAmount.setText(String.format("%.2f Tk", clean));
                sumFee.setText(String.format("%.2f Tk", fee));
                sumTotal.setText(String.format("%.2f Tk", total));
            } else {
                sumAmount.setText("0.00 Tk");
                sumFee.setText("0.00 Tk");
                sumTotal.setText("0.00 Tk");
            }
        });

        PasswordField pinField = createPasswordField("Enter 5-digit PIN to confirm");
        Label status = createStatusBanner();
        Button submit = createPrimaryButton("CONFIRM CASH OUT");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            String agent = agentField.getText().trim();
            if (!BkashAccount.isValidMobileNumber(agent)) {
                setStatus(status, "Invalid agent number. Must be 11 digits starting with 01.", false);
                return;
            }
            double amt = parsePositiveAmount(amountField.getText());
            if (amt <= 0) {
                setStatus(status, "Please enter a valid amount greater than 0 Tk.", false);
                return;
            }
            String pin = pinField.getText().trim();
            final boolean[] ok = {false};
            String output = captureOutput(() -> ok[0] = currentUser.cashOut(agent, amt, pin));

            if (ok[0]) {
                clearStatus(status);
                agentField.clear();
                amountField.clear();
                pinField.clear();
                hideHeaderBalance();
                showReceiptModal("Cash Out Successful", output);
            } else {
                setStatus(status, cleanErrorOutput(output), false);
                pinField.clear();
            }
        });

        card.getChildren().addAll(
                labeledField("AGENT MOBILE NUMBER", agentField),
                sampleAgent,
                labeledField("AMOUNT (TK)", amountField),
                presets,
                summaryBox,
                labeledField("CONFIRM 5-DIGIT PIN", pinField),
                status,
                submit
        );

        page.getChildren().add(card);
        return page;
    }

    // ==================== VIEW 5: CASH IN ====================

    private Node buildCashInView() {
        VBox page = createFormPage("Cash In", "Add funds to your bKash wallet instantly. Up to 25,000 Tk per transaction, zero fee.");

        VBox card = new VBox(16);
        card.getStyleClass().add("surface-card");
        card.setPadding(new Insets(26));
        card.setMaxWidth(580);

        TextField amountField = createTextField("Max 25000");
        FlowPane presets = createAmountPresets(amountField, new String[]{"500", "1000", "5000", "10000"});

        Label freeVal = new Label("0.00 Tk (Free)");
        freeVal.getStyleClass().add("summary-total");
        VBox feeBox = new VBox(createSummaryRow("Transaction Fee", freeVal));
        feeBox.getStyleClass().add("summary-box");
        feeBox.setPadding(new Insets(12, 16, 12, 16));

        PasswordField pinField = createPasswordField("Enter 5-digit PIN to confirm");
        Label status = createStatusBanner();
        Button submit = createPrimaryButton("CASH IN NOW");
        submit.setMaxWidth(Double.MAX_VALUE);

        submit.setOnAction(e -> {
            double amt = parsePositiveAmount(amountField.getText());
            if (amt <= 0 || amt > BkashAccount.MAX_CASH_IN) {
                setStatus(status, String.format("Cash In amount must be between 0.01 Tk and %.0f Tk.", BkashAccount.MAX_CASH_IN), false);
                return;
            }
            String pin = pinField.getText().trim();
            final boolean[] ok = {false};
            String output = captureOutput(() -> ok[0] = currentUser.cashIn(amt, pin));

            if (ok[0]) {
                clearStatus(status);
                amountField.clear();
                pinField.clear();
                hideHeaderBalance();
                showReceiptModal("Cash In Successful", output);
            } else {
                setStatus(status, cleanErrorOutput(output), false);
                pinField.clear();
            }
        });

        card.getChildren().addAll(
                labeledField("AMOUNT TO ADD (TK)", amountField),
                presets,
                feeBox,
                labeledField("CONFIRM 5-DIGIT PIN", pinField),
                status,
                submit
        );

        page.getChildren().add(card);
        return page;
    }

    // ==================== VIEW 6: MINI STATEMENT ====================

    private Node buildMiniStatementView() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(24, 28, 28, 28));

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(4);
        Label title = new Label("Mini Statement");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Full history for " + currentUser.getAccountHolderName() + " (" + currentUser.getMobileNumber() + ")");
        sub.getStyleClass().add("page-sub");
        titleBox.getChildren().addAll(title, sub);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button filterAll = new Button("All");
        Button filterIn = new Button("In (+)");
        Button filterOut = new Button("Out (-)");
        filterAll.getStyleClass().add("op-btn-active");
        filterIn.getStyleClass().add("op-btn");
        filterOut.getStyleClass().add("op-btn");

        HBox filterBar = new HBox(8, filterAll, filterIn, filterOut);
        header.getChildren().addAll(titleBox, sp, filterBar);

        VBox listBox = new VBox(10);
        List<ParsedTransaction> allTxs = fetchTransactions(currentUser, sessionPin);

        filterAll.setOnAction(e -> {
            setActiveFilter(filterAll, filterIn, filterOut);
            renderTransactionList(listBox, allTxs, "ALL");
        });
        filterIn.setOnAction(e -> {
            setActiveFilter(filterIn, filterAll, filterOut);
            renderTransactionList(listBox, allTxs, "IN");
        });
        filterOut.setOnAction(e -> {
            setActiveFilter(filterOut, filterAll, filterIn);
            renderTransactionList(listBox, allTxs, "OUT");
        });

        renderTransactionList(listBox, allTxs, "ALL");

        page.getChildren().addAll(header, listBox);
        return page;
    }

    private void setActiveFilter(Button active, Button other1, Button other2) {
        active.getStyleClass().setAll("button", "op-btn-active");
        other1.getStyleClass().setAll("button", "op-btn");
        other2.getStyleClass().setAll("button", "op-btn");
    }

    private void renderTransactionList(VBox container, List<ParsedTransaction> txs, String mode) {
        container.getChildren().clear();
        int count = 0;
        for (ParsedTransaction tx : txs) {
            if ("IN".equals(mode) && !tx.credit) {
                continue;
            }
            if ("OUT".equals(mode) && tx.credit) {
                continue;
            }
            container.getChildren().add(createTransactionRow(tx));
            count++;
        }
        if (count == 0) {
            container.getChildren().add(createEmptyState("No matching transactions.", "Your transaction records will appear here automatically."));
        }
    }

    private HBox createTransactionRow(ParsedTransaction tx) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 18, 14, 18));
        row.getStyleClass().add("tx-row");

        StackPane iconPane = new StackPane();
        Circle circle = new Circle(18, Color.web(BLACK));
        circle.setStroke(tx.credit ? Color.web(NEON_BLUE) : Color.rgb(255, 255, 255, 0.35));
        circle.setStrokeWidth(1.5);
        Label arrow = new Label(tx.credit ? "↓" : "↑");
        arrow.getStyleClass().add(tx.credit ? "tx-arrow-credit" : "tx-arrow-debit");
        iconPane.getChildren().addAll(circle, arrow);

        VBox mid = new VBox(4);
        HBox topLine = new HBox(10);
        topLine.setAlignment(Pos.CENTER_LEFT);
        Label typeLbl = new Label(tx.type);
        typeLbl.getStyleClass().add("tx-type");
        Label trxPill = new Label(tx.trxId);
        trxPill.getStyleClass().add("trx-pill");
        topLine.getChildren().addAll(typeLbl, trxPill);

        Label subLine = new Label(tx.counterparty + "   •   " + tx.timestamp);
        subLine.getStyleClass().add("tx-sub");
        mid.getChildren().addAll(topLine, subLine);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        VBox right = new VBox(3);
        right.setAlignment(Pos.CENTER_RIGHT);
        Label amtLbl = new Label(tx.amountDisplay);
        amtLbl.getStyleClass().add(tx.credit ? "tx-amount-credit" : "tx-amount-debit");
        Label feeLbl = new Label("Fee: " + tx.feeDisplay);
        feeLbl.getStyleClass().add("tx-fee");
        right.getChildren().addAll(amtLbl, feeLbl);

        row.getChildren().addAll(iconPane, mid, sp, right);
        return row;
    }

    // ==================== VIEW 7: MY bKash ====================

    private Node buildMyBkashView() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(24, 28, 28, 28));

        Label title = new Label("My bKash");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Verify your balance with PIN or update your 5-digit security PIN.");
        sub.getStyleClass().add("page-sub");

        HBox columns = new HBox(20);

        // Card 1: Verified Balance Check
        VBox balCard = new VBox(16);
        balCard.getStyleClass().add("surface-card");
        balCard.setPadding(new Insets(24));
        HBox.setHgrow(balCard, Priority.ALWAYS);

        Label balHeading = new Label("Check Balance");
        balHeading.getStyleClass().add("card-heading");

        VBox accSummary = new VBox(6);
        accSummary.getStyleClass().add("summary-box");
        accSummary.setPadding(new Insets(12, 14, 12, 14));
        Label nameVal = new Label(currentUser.getAccountHolderName());
        nameVal.getStyleClass().add("summary-val");
        Label mobVal = new Label(currentUser.getMobileNumber());
        mobVal.getStyleClass().add("summary-total");
        accSummary.getChildren().addAll(
                createSummaryRow("Account Holder", nameVal),
                createSummaryRow("Mobile Number", mobVal)
        );

        PasswordField balPinField = createPasswordField("Enter 5-digit PIN");
        Label balResult = new Label("—");
        balResult.getStyleClass().add("verified-balance-val");
        Label balStatus = createStatusBanner();

        Button checkBtn = createPrimaryButton("CHECK BALANCE");
        checkBtn.setMaxWidth(Double.MAX_VALUE);
        checkBtn.setOnAction(e -> {
            String pin = balPinField.getText().trim();
            String output = captureOutput(() -> currentUser.checkBalance(pin));
            if (output.toLowerCase().contains("error")) {
                balResult.setText("—");
                setStatus(balStatus, cleanErrorOutput(output), false);
            } else {
                balResult.setText(extractBalanceFromOutput(output));
                setStatus(balStatus, "PIN verified.", true);
            }
            balPinField.clear();
        });

        balCard.getChildren().addAll(
                balHeading,
                accSummary,
                labeledField("5-DIGIT PIN", balPinField),
                balResult,
                balStatus,
                checkBtn
        );

        // Card 2: Change PIN
        VBox pinCard = new VBox(16);
        pinCard.getStyleClass().add("surface-card");
        pinCard.setPadding(new Insets(24));
        HBox.setHgrow(pinCard, Priority.ALWAYS);

        Label pinHeading = new Label("Change Security PIN");
        pinHeading.getStyleClass().add("card-heading");

        PasswordField oldPinField = createPasswordField("Current 5-digit PIN");
        PasswordField newPinField = createPasswordField("New 5-digit PIN");
        PasswordField confirmPinField = createPasswordField("Confirm new 5-digit PIN");
        Label pinStatus = createStatusBanner();

        Button updatePinBtn = createOutlineNeonButton("UPDATE PIN");
        updatePinBtn.setMaxWidth(Double.MAX_VALUE);
        updatePinBtn.setOnAction(e -> {
            String oldPin = oldPinField.getText().trim();
            String newPin = newPinField.getText().trim();
            String confirmPin = confirmPinField.getText().trim();

            if (!newPin.equals(confirmPin)) {
                setStatus(pinStatus, "New PINs do not match.", false);
                return;
            }
            final boolean[] ok = {false};
            String output = captureOutput(() -> ok[0] = currentUser.changePin(oldPin, newPin));

            if (ok[0]) {
                sessionPin = newPin;
                oldPinField.clear();
                newPinField.clear();
                confirmPinField.clear();
                setStatus(pinStatus, "Your bKash PIN has been updated.", true);
            } else {
                setStatus(pinStatus, cleanErrorOutput(output), false);
            }
        });

        pinCard.getChildren().addAll(
                pinHeading,
                labeledField("CURRENT PIN", oldPinField),
                labeledField("NEW 5-DIGIT PIN", newPinField),
                labeledField("CONFIRM NEW PIN", confirmPinField),
                pinStatus,
                updatePinBtn
        );

        columns.getChildren().addAll(balCard, pinCard);
        page.getChildren().addAll(title, sub, columns);
        return page;
    }

    // ==================== RECEIPT MODAL OVERLAY ====================

    private void showReceiptModal(String title, String rawOutput) {
        StackPane backdrop = new StackPane();
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setAlignment(Pos.CENTER);

        VBox modal = new VBox(16);
        modal.getStyleClass().add("receipt-modal");
        modal.setPadding(new Insets(28));
        modal.setMaxWidth(420);
        modal.setMaxHeight(Region.USE_PREF_SIZE);
        modal.setAlignment(Pos.CENTER);

        StackPane checkBadge = new StackPane();
        Circle c = new Circle(28, Color.web(NEON_BLUE));
        DropShadow glow = new DropShadow(22, Color.web(NEON_BLUE, 0.7));
        c.setEffect(glow);
        Label tick = new Label("✓");
        tick.getStyleClass().add("receipt-tick");
        checkBadge.getChildren().addAll(c, tick);

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("receipt-title");

        VBox details = new VBox(8);
        details.getStyleClass().add("summary-box");
        details.setPadding(new Insets(14, 16, 14, 16));

        String[] lines = rawOutput.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.contains(":") && !trimmed.startsWith("---")) {
                int idx = trimmed.indexOf(':');
                String key = trimmed.substring(0, idx).trim();
                String val = trimmed.substring(idx + 1).trim();
                Label valLbl = new Label(val);
                valLbl.getStyleClass().add(
                        key.equalsIgnoreCase("TrxID") || key.equalsIgnoreCase("New Balance")
                                ? "summary-total"
                                : "summary-val"
                );
                details.getChildren().add(createSummaryRow(key, valLbl));
            }
        }

        Button doneBtn = createPrimaryButton("DONE");
        doneBtn.setMaxWidth(Double.MAX_VALUE);
        doneBtn.setOnAction(e -> rootOverlay.getChildren().remove(backdrop));

        backdrop.setOnMouseClicked(e -> {
            if (e.getTarget() == backdrop) {
                rootOverlay.getChildren().remove(backdrop);
            }
        });

        modal.getChildren().addAll(checkBadge, titleLbl, details, doneBtn);
        backdrop.getChildren().add(modal);
        rootOverlay.getChildren().add(backdrop);
        fadeIn(backdrop);
    }

    // ==================== BACKEND BRIDGE HELPERS ====================

    private static String captureOutput(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = null;
        try {
            ps = new PrintStream(baos, true, "UTF-8");
            System.setOut(ps);
            action.run();
        } catch (UnsupportedEncodingException e) {
            System.setOut(originalOut);
            return "";
        } finally {
            System.setOut(originalOut);
            if (ps != null) {
                ps.close();
            }
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8).trim();
    }

    private static String fetchBalanceText(BkashAccount account, String pin) {
        String out = captureOutput(() -> account.checkBalance(pin));
        return extractBalanceFromOutput(out);
    }

    private static String extractBalanceFromOutput(String output) {
        if (output == null || output.isEmpty()) {
            return "0.00 Tk";
        }
        int idx = output.lastIndexOf(':');
        if (idx >= 0 && idx + 1 < output.length()) {
            return output.substring(idx + 1).trim();
        }
        return output.trim();
    }

    private static List<ParsedTransaction> fetchTransactions(BkashAccount account, String pin) {
        List<ParsedTransaction> list = new ArrayList<>();
        String raw = captureOutput(() -> account.printMiniStatement(pin));
        if (raw.isEmpty()) {
            return list;
        }
        String[] lines = raw.split("\\r?\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("TRX")) {
                continue;
            }
            String[] parts = trimmed.split("\\|");
            if (parts.length < 5) {
                continue;
            }
            String trxId = parts[0].trim();
            String timestamp = parts[1].trim();
            String type = parts[2].trim();
            String amtFeePart = parts[3].trim();
            String counterparty = parts[4].trim();

            boolean credit = amtFeePart.startsWith("+");
            String amountDisplay = amtFeePart;
            String feeDisplay = "0.00 Tk";

            int feeIdx = amtFeePart.indexOf("(Fee:");
            if (feeIdx > 0) {
                amountDisplay = amtFeePart.substring(0, feeIdx).trim();
                int closeIdx = amtFeePart.indexOf(')', feeIdx);
                if (closeIdx > feeIdx) {
                    feeDisplay = amtFeePart.substring(feeIdx + 5, closeIdx).trim();
                }
            }
            list.add(new ParsedTransaction(trxId, timestamp, type, amountDisplay, feeDisplay, credit, counterparty));
        }
        return list;
    }

    private static BkashAccount findAccount(String mobileNumber) {
        if (mobileNumber == null) {
            return null;
        }
        String cleaned = mobileNumber.trim();
        for (BkashAccount acc : ACCOUNTS) {
            if (acc.getMobileNumber().equals(cleaned)) {
                return acc;
            }
        }
        return null;
    }

    private static String cleanErrorOutput(String output) {
        if (output == null || output.isEmpty()) {
            return "Transaction could not be completed.";
        }
        String firstLine = output.split("\\r?\\n")[0].trim();
        if (firstLine.startsWith("Error:")) {
            return firstLine.substring(6).trim();
        }
        return firstLine;
    }

    private static double parsePositiveAmount(String text) {
        if (text == null || text.trim().isEmpty()) {
            return -1;
        }
        try {
            double v = Double.parseDouble(text.trim());
            if (Double.isNaN(v) || Double.isInfinite(v) || v <= 0) {
                return -1;
            }
            return v;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String formatMobile(String mob) {
        if (mob != null && mob.length() == 11) {
            return mob.substring(0, 5) + "-" + mob.substring(5);
        }
        return mob;
    }

    // ==================== UI COMPONENT FACTORIES ====================

    private VBox createFormPage(String titleText, String subtitleText) {
        VBox page = new VBox(16);
        page.setPadding(new Insets(24, 28, 28, 28));
        Label title = new Label(titleText);
        title.getStyleClass().add("page-title");
        Label sub = new Label(subtitleText);
        sub.setWrapText(true);
        sub.getStyleClass().add("page-sub");
        page.getChildren().addAll(title, sub);
        return page;
    }

    private StackPane createLogoMark(double size) {
        StackPane pane = new StackPane();
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.getStyleClass().add("logo-badge");

        DropShadow glow = new DropShadow(16, Color.web(NEON_BLUE, 0.55));
        pane.setEffect(glow);

        Label b = new Label("b");
        b.setStyle("-fx-font-size: " + Math.round(size * 0.56) + "px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        pane.getChildren().add(b);
        return pane;
    }

    private VBox labeledField(String labelText, Node control) {
        VBox box = new VBox(6);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        box.getChildren().addAll(lbl, control);
        return box;
    }

    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("neon-input");
        return tf;
    }

    private PasswordField createPasswordField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.getStyleClass().add("neon-input");
        return pf;
    }

    private Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("primary-neon-btn");
        return btn;
    }

    private Button createOutlineNeonButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("outline-neon-btn");
        return btn;
    }

    private FlowPane createAmountPresets(TextField target, String[] values) {
        FlowPane pane = new FlowPane(8, 8);
        for (String val : values) {
            Button chip = new Button(val + " Tk");
            chip.getStyleClass().add("chip-btn");
            chip.setOnAction(e -> target.setText(val));
            pane.getChildren().add(chip);
        }
        return pane;
    }

    private HBox createSummaryRow(String key, Label valLabel) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label k = new Label(key);
        k.getStyleClass().add("summary-key");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        row.getChildren().addAll(k, sp, valLabel);
        return row;
    }

    private Label createStatusBanner() {
        Label lbl = new Label();
        lbl.setWrapText(true);
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setVisible(false);
        lbl.setManaged(false);
        return lbl;
    }

    private void setStatus(Label lbl, String message, boolean positive) {
        lbl.setText((positive ? "✓  " : "!  ") + message);
        lbl.getStyleClass().setAll("label", positive ? "status-positive" : "status-notice");
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void clearStatus(Label lbl) {
        lbl.setText("");
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    private VBox createEmptyState(String heading, String detail) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(34));
        box.getStyleClass().add("empty-state");
        Label h = new Label(heading);
        h.getStyleClass().add("empty-heading");
        Label d = new Label(detail);
        d.getStyleClass().add("muted-text");
        box.getChildren().addAll(h, d);
        return box;
    }

    private ScrollPane wrapInScrollPane(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.getStyleClass().add("clean-scroll");
        return sp;
    }

    private void fadeIn(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(180), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    // ==================== PARSED TRANSACTION DTO ====================

    private static class ParsedTransaction {
        final String trxId;
        final String timestamp;
        final String type;
        final String amountDisplay;
        final String feeDisplay;
        final boolean credit;
        final String counterparty;

        ParsedTransaction(String trxId, String timestamp, String type, String amountDisplay,
                          String feeDisplay, boolean credit, String counterparty) {
            this.trxId = trxId;
            this.timestamp = timestamp;
            this.type = type;
            this.amountDisplay = amountDisplay;
            this.feeDisplay = feeDisplay;
            this.credit = credit;
            this.counterparty = counterparty;
        }
    }

    // ==================== EMBEDDED BLACK / WHITE / NEON BLUE CSS ====================

    private void applyStylesheet(Scene scene) {
        try {
            File cssFile = File.createTempFile("bkash-neon-theme-", ".css");
            cssFile.deleteOnExit();
            try (OutputStreamWriter writer = new OutputStreamWriter(
                    new FileOutputStream(cssFile), StandardCharsets.UTF_8)) {
                writer.write(THEME_CSS);
            }
            scene.getStylesheets().add(cssFile.toURI().toString());
        } catch (Exception ignored) {
            rootOverlay.setStyle("-fx-background-color: #000000;");
        }
    }

    private static final String THEME_CSS =
            ".app-root, .app-shell, .workspace, .auth-backdrop {" +
            "    -fx-background-color: #000000;" +
            "    -fx-font-family: 'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif;" +
            "}" +

            ".logo-badge {" +
            "    -fx-background-color: #00D4FF;" +
            "    -fx-background-radius: 10;" +
            "}" +
            ".hero-brand {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 32px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".hero-headline {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 36px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-line-spacing: 2px;" +
            "}" +
            ".hero-subtext {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.68);" +
            "    -fx-font-size: 14px;" +
            "    -fx-line-spacing: 3px;" +
            "}" +
            ".neon-pill-outline {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 4 10 4 10;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-width: 1.2;" +
            "    -fx-border-radius: 20;" +
            "    -fx-background-color: rgba(0, 212, 255, 0.10);" +
            "    -fx-background-radius: 20;" +
            "}" +
            ".neon-pill-mini {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 10px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 2 7 2 7;" +
            "    -fx-border-color: rgba(0, 212, 255, 0.7);" +
            "    -fx-border-width: 1;" +
            "    -fx-border-radius: 12;" +
            "    -fx-background-color: rgba(0, 212, 255, 0.10);" +
            "    -fx-background-radius: 12;" +
            "}" +

            ".surface-card {" +
            "    -fx-background-color: #0B0B0B;" +
            "    -fx-background-radius: 16;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.14);" +
            "    -fx-border-width: 1;" +
            "    -fx-border-radius: 16;" +
            "}" +
            ".surface-card-glow {" +
            "    -fx-background-color: #0B0B0B;" +
            "    -fx-background-radius: 18;" +
            "    -fx-border-color: rgba(0, 212, 255, 0.55);" +
            "    -fx-border-width: 1.3;" +
            "    -fx-border-radius: 18;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.22), 28, 0.15, 0, 0);" +
            "}" +
            ".demo-card {" +
            "    -fx-background-color: #080808;" +
            "    -fx-background-radius: 14;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.14);" +
            "    -fx-border-width: 1;" +
            "    -fx-border-radius: 14;" +
            "}" +
            ".demo-row-btn {" +
            "    -fx-background-color: #111111;" +
            "    -fx-background-radius: 9;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.08);" +
            "    -fx-border-radius: 9;" +
            "    -fx-padding: 9 12 9 12;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".demo-row-btn:hover {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.12);" +
            "    -fx-border-color: #00D4FF;" +
            "}" +
            ".demo-name {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".demo-cred {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 11px;" +
            "}" +

            ".segmented-bar {" +
            "    -fx-background-color: #000000;" +
            "    -fx-background-radius: 12;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.14);" +
            "    -fx-border-radius: 12;" +
            "}" +
            ".seg-btn {" +
            "    -fx-background-color: transparent;" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.65);" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 10 14 10 14;" +
            "    -fx-background-radius: 9;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".seg-btn:hover {" +
            "    -fx-text-fill: #FFFFFF;" +
            "}" +
            ".seg-btn-active {" +
            "    -fx-background-color: #00D4FF;" +
            "    -fx-text-fill: #000000;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 10 14 10 14;" +
            "    -fx-background-radius: 9;" +
            "    -fx-cursor: hand;" +
            "}" +

            ".field-label {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.72);" +
            "    -fx-font-size: 11px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".neon-input {" +
            "    -fx-background-color: #000000;" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-prompt-text-fill: rgba(255, 255, 255, 0.35);" +
            "    -fx-font-size: 14px;" +
            "    -fx-padding: 12 14 12 14;" +
            "    -fx-background-radius: 10;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.22);" +
            "    -fx-border-width: 1.2;" +
            "    -fx-border-radius: 10;" +
            "}" +
            ".neon-input:focused {" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.35), 12, 0.2, 0, 0);" +
            "}" +

            ".primary-neon-btn {" +
            "    -fx-background-color: #00D4FF;" +
            "    -fx-text-fill: #000000;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 13 22 13 22;" +
            "    -fx-background-radius: 10;" +
            "    -fx-cursor: hand;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.45), 16, 0.2, 0, 0);" +
            "}" +
            ".primary-neon-btn:hover {" +
            "    -fx-background-color: #33E0FF;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.72), 20, 0.3, 0, 0);" +
            "}" +
            ".primary-neon-btn:pressed {" +
            "    -fx-background-color: #00A8E8;" +
            "}" +
            ".outline-neon-btn {" +
            "    -fx-background-color: transparent;" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 11 20 11 20;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-width: 1.4;" +
            "    -fx-border-radius: 10;" +
            "    -fx-background-radius: 10;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".outline-neon-btn:hover {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.14);" +
            "}" +
            ".chip-btn {" +
            "    -fx-background-color: #121212;" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.85);" +
            "    -fx-font-size: 12px;" +
            "    -fx-padding: 6 12 6 12;" +
            "    -fx-background-radius: 18;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.18);" +
            "    -fx-border-radius: 18;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".chip-btn:hover {" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-background-color: rgba(0, 212, 255, 0.10);" +
            "}" +
            ".op-btn {" +
            "    -fx-background-color: #000000;" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 9 12 9 12;" +
            "    -fx-background-radius: 9;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.2);" +
            "    -fx-border-radius: 9;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".op-btn:hover {" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-text-fill: #00D4FF;" +
            "}" +
            ".op-btn-active {" +
            "    -fx-background-color: #00D4FF;" +
            "    -fx-text-fill: #000000;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 9 12 9 12;" +
            "    -fx-background-radius: 9;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-radius: 9;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".link-neon-btn {" +
            "    -fx-background-color: transparent;" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".link-neon-btn:hover {" +
            "    -fx-underline: true;" +
            "}" +

            ".sidebar {" +
            "    -fx-background-color: #070707;" +
            "    -fx-border-color: transparent rgba(255, 255, 255, 0.12) transparent transparent;" +
            "    -fx-border-width: 0 1 0 0;" +
            "}" +
            ".sidebar-brand {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 21px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".profile-pill {" +
            "    -fx-background-color: #101010;" +
            "    -fx-background-radius: 12;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.10);" +
            "    -fx-border-radius: 12;" +
            "}" +
            ".avatar-letter {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 14px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".profile-name {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".profile-mobile {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.55);" +
            "    -fx-font-size: 11px;" +
            "}" +
            ".nav-btn {" +
            "    -fx-background-color: transparent;" +
            "    -fx-padding: 10 12 10 12;" +
            "    -fx-background-radius: 10;" +
            "    -fx-border-color: transparent;" +
            "    -fx-border-width: 0 0 0 3;" +
            "    -fx-cursor: hand;" +
            "    -fx-alignment: CENTER_LEFT;" +
            "}" +
            ".nav-btn:hover {" +
            "    -fx-background-color: rgba(255, 255, 255, 0.06);" +
            "}" +
            ".nav-btn .nav-icon, .nav-btn .nav-text {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.72);" +
            "    -fx-font-size: 13px;" +
            "}" +
            ".nav-btn-active {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.14);" +
            "    -fx-padding: 10 12 10 12;" +
            "    -fx-background-radius: 10;" +
            "    -fx-border-color: transparent transparent transparent #00D4FF;" +
            "    -fx-border-width: 0 0 0 3;" +
            "    -fx-cursor: hand;" +
            "    -fx-alignment: CENTER_LEFT;" +
            "}" +
            ".nav-btn-active .nav-icon, .nav-btn-active .nav-text {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".logout-btn {" +
            "    -fx-background-color: transparent;" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.80);" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 10 14 10 14;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.22);" +
            "    -fx-border-radius: 10;" +
            "    -fx-background-radius: 10;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".logout-btn:hover {" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-text-fill: #00D4FF;" +
            "}" +

            ".topbar {" +
            "    -fx-background-color: #050505;" +
            "    -fx-border-color: transparent transparent rgba(255, 255, 255, 0.10) transparent;" +
            "    -fx-border-width: 0 0 1 0;" +
            "}" +
            ".topbar-title {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 17px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".balance-pill-btn {" +
            "    -fx-background-color: #000000;" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 8 18 8 18;" +
            "    -fx-background-radius: 22;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-width: 1.4;" +
            "    -fx-border-radius: 22;" +
            "    -fx-cursor: hand;" +
            "}" +
            ".balance-pill-btn:hover {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.14);" +
            "}" +
            ".balance-pill-btn-active {" +
            "    -fx-background-color: #00D4FF;" +
            "    -fx-text-fill: #000000;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 8 18 8 18;" +
            "    -fx-background-radius: 22;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-radius: 22;" +
            "    -fx-cursor: hand;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.55), 14, 0.25, 0, 0);" +
            "}" +

            ".wallet-hero-card {" +
            "    -fx-background-color: linear-gradient(to right, #0B0B0B, #001820);" +
            "    -fx-background-radius: 18;" +
            "    -fx-border-color: rgba(0, 212, 255, 0.50);" +
            "    -fx-border-width: 1.3;" +
            "    -fx-border-radius: 18;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.18), 24, 0.12, 0, 0);" +
            "}" +
            ".neon-kicker {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 11px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".hero-balance {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 36px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".action-tile {" +
            "    -fx-background-color: #0B0B0B;" +
            "    -fx-background-radius: 14;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.14);" +
            "    -fx-border-width: 1.1;" +
            "    -fx-border-radius: 14;" +
            "    -fx-padding: 14;" +
            "    -fx-cursor: hand;" +
            "    -fx-alignment: CENTER_LEFT;" +
            "}" +
            ".action-tile:hover {" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-background-color: rgba(0, 212, 255, 0.08);" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.25), 16, 0.15, 0, 0);" +
            "}" +
            ".tile-icon {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 16px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tile-title {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tile-sub {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.55);" +
            "    -fx-font-size: 11px;" +
            "}" +

            ".section-kicker {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.50);" +
            "    -fx-font-size: 11px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".page-title {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 26px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".page-sub {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.62);" +
            "    -fx-font-size: 13px;" +
            "}" +
            ".card-heading {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 17px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".muted-text {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.58);" +
            "    -fx-font-size: 12px;" +
            "}" +
            ".hint-neon {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 12px;" +
            "}" +

            ".summary-box {" +
            "    -fx-background-color: #000000;" +
            "    -fx-background-radius: 12;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.12);" +
            "    -fx-border-radius: 12;" +
            "}" +
            ".summary-key {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.62);" +
            "    -fx-font-size: 13px;" +
            "}" +
            ".summary-val {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 13px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".summary-total {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 14px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".verified-balance-val {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 28px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".status-positive {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.14);" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 10 12 10 12;" +
            "    -fx-background-radius: 9;" +
            "    -fx-border-color: rgba(0, 212, 255, 0.55);" +
            "    -fx-border-radius: 9;" +
            "}" +
            ".status-notice {" +
            "    -fx-background-color: rgba(255, 255, 255, 0.08);" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 12px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 10 12 10 12;" +
            "    -fx-background-radius: 9;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.65);" +
            "    -fx-border-radius: 9;" +
            "}" +

            ".tx-row {" +
            "    -fx-background-color: #0B0B0B;" +
            "    -fx-background-radius: 13;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.10);" +
            "    -fx-border-radius: 13;" +
            "}" +
            ".tx-row:hover {" +
            "    -fx-border-color: rgba(0, 212, 255, 0.45);" +
            "}" +
            ".tx-arrow-credit {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tx-arrow-debit {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tx-type {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 14px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".trx-pill {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 10px;" +
            "    -fx-font-weight: bold;" +
            "    -fx-padding: 2 7 2 7;" +
            "    -fx-background-color: rgba(0, 212, 255, 0.12);" +
            "    -fx-background-radius: 6;" +
            "}" +
            ".tx-sub {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.55);" +
            "    -fx-font-size: 12px;" +
            "}" +
            ".tx-amount-credit {" +
            "    -fx-text-fill: #00D4FF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tx-amount-debit {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".tx-fee {" +
            "    -fx-text-fill: rgba(255, 255, 255, 0.45);" +
            "    -fx-font-size: 11px;" +
            "}" +
            ".empty-state {" +
            "    -fx-background-color: #080808;" +
            "    -fx-background-radius: 14;" +
            "    -fx-border-color: rgba(255, 255, 255, 0.10);" +
            "    -fx-border-style: dashed;" +
            "    -fx-border-radius: 14;" +
            "}" +
            ".empty-heading {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 15px;" +
            "    -fx-font-weight: bold;" +
            "}" +

            ".modal-backdrop {" +
            "    -fx-background-color: rgba(0, 0, 0, 0.82);" +
            "}" +
            ".receipt-modal {" +
            "    -fx-background-color: #0B0B0B;" +
            "    -fx-background-radius: 20;" +
            "    -fx-border-color: #00D4FF;" +
            "    -fx-border-width: 1.5;" +
            "    -fx-border-radius: 20;" +
            "    -fx-effect: dropshadow(gaussian, rgba(0, 212, 255, 0.40), 32, 0.25, 0, 0);" +
            "}" +
            ".receipt-tick {" +
            "    -fx-text-fill: #000000;" +
            "    -fx-font-size: 26px;" +
            "    -fx-font-weight: bold;" +
            "}" +
            ".receipt-title {" +
            "    -fx-text-fill: #FFFFFF;" +
            "    -fx-font-size: 20px;" +
            "    -fx-font-weight: bold;" +
            "}" +

            ".clean-scroll {" +
            "    -fx-background-color: #000000;" +
            "    -fx-background: #000000;" +
            "}" +
            ".clean-scroll > .viewport {" +
            "    -fx-background-color: #000000;" +
            "}" +
            ".scroll-bar:vertical {" +
            "    -fx-background-color: #000000;" +
            "    -fx-pref-width: 8;" +
            "}" +
            ".scroll-bar:vertical .track {" +
            "    -fx-background-color: #000000;" +
            "}" +
            ".scroll-bar:vertical .thumb {" +
            "    -fx-background-color: rgba(0, 212, 255, 0.35);" +
            "    -fx-background-radius: 4;" +
            "}" +
            ".scroll-bar:vertical .thumb:hover {" +
            "    -fx-background-color: #00D4FF;" +
            "}" +
            ".scroll-bar .increment-button, .scroll-bar .decrement-button {" +
            "    -fx-padding: 0;" +
            "    -fx-pref-height: 0;" +
            "}";
}
