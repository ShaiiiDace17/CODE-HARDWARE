package com.pos.controller;

import com.pos.model.Product;
import com.pos.model.Transaction;
import com.pos.model.TransactionItem;
import com.pos.model.User;
import com.pos.service.ActivityLogService;
import com.pos.service.ProductService;
import com.pos.service.TransactionService;
import com.pos.service.UserService;
import com.pos.util.ReceiptPrinter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javafx.beans.property.ReadOnlyObjectWrapper;

public class AdminController {
    private Stage stage;
    private User currentUser;
    private Scene scene;

    private TableView<Product> productTable;
    private TableView<User> userTable;
    private TableView<Transaction> reportTable;

    private TextField productSearchField;
    private ObservableList<Product> productData;
    private FilteredList<Product> filteredProducts;
    private ObservableList<TransactionItem> cartItems;

    private TextField productCodeField, productNameField, priceField, quantityField, categoryField;
    private TextArea descriptionArea;
    private TextField usernameField, passwordField;
    private ComboBox<String> roleCombo;
    private ListView<String> activityLogList;

    private Label reportTotalSalesLabel, reportTotalProductsLabel, reportTotalUsersLabel;
    private Label totalStockUnitsLabel, totalRevenueLabel, totalSalesTodayLabel;
    private TabPane tabPane;

    public AdminController(Stage stage, User currentUser) {
        this.stage = stage;
        this.currentUser = currentUser;
        this.scene = createScene();
    }

    public Scene getScene() { return scene; }

    private Scene createScene() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #0b1329;");

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: #0b1329;");

        Tab dashboardTab = new Tab("📈 Admin Dashboard", createDashboardTab());
        Tab productsTab = new Tab("📦 Inventory Products", createProductsTab());
        Tab usersTab    = new Tab("👥 System Users",       createUsersTab());
        Tab reportsTab  = new Tab("📊 Receipts & Reports", createReportsTab());
        

        dashboardTab.setStyle("-fx-text-base-color: #10100f; -fx-font-weight: bold; -fx-font-size: 15px;");
        productsTab.setStyle("-fx-text-base-color: #10100f; -fx-font-weight: bold; -fx-font-size: 15px;");
        usersTab.setStyle   ("-fx-text-base-color: #10100f; -fx-font-weight: bold; -fx-font-size: 15px;");
        reportsTab.setStyle ("-fx-text-base-color: #10100f; -fx-font-weight: bold; -fx-font-size: 15px;");
        reportsTab.setStyle ("-fx-text-base-color: #10100f; -fx-font-weight: bold; -fx-font-size: 15px;");
        

        tabPane.getTabs().addAll(dashboardTab, productsTab, usersTab, reportsTab);
        root.getChildren().addAll(createHeader(), tabPane);
        VBox.setVgrow(tabPane, Priority.ALWAYS);

        return new Scene(root, 1400, 900);
    }

    private HBox createHeader() {
        HBox header = new HBox(25);
        header.setPadding(new Insets(18, 30, 18, 30));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #020617; -fx-border-color: #3a86ff; -fx-border-width: 0 0 2 0;");

        Label titleLabel = new Label("💎 POS ADMIN CONTROL CENTER");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #ffdf00;");

        Label operatorLabel = new Label("Operator: " + currentUser.getUsername() + " [ADMIN]");
        operatorLabel.setStyle("-fx-text-fill: #abc4ff; -fx-font-size: 14px;");

        Label timeLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
        timeLabel.setStyle("-fx-text-fill: #3a86ff; -fx-font-size: 13px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("🚪 LOGOUT");
        logoutBtn.setPrefWidth(140);
        logoutBtn.setPrefHeight(38);
        logoutBtn.setStyle("-fx-background-color: #ff007f; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> stage.setScene(new LoginController(stage).getScene()));

        header.getChildren().addAll(titleLabel, operatorLabel, timeLabel, spacer, logoutBtn);
        return header;
    }

    private VBox createDashboardTab() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(18));

        Label dashboardTotalProductsLabel = new Label("0 Items");
        totalStockUnitsLabel = new Label("0");
        totalSalesTodayLabel = new Label("₱0.00");
        totalRevenueLabel = new Label("₱0.00");
        Label dashboardTotalUsersLabel = new Label("0 Profiles");

        HBox cards = new HBox(12);
        cards.getChildren().addAll(
                createCard("Total Products", dashboardTotalProductsLabel, "#3a86ff"),
                createCard("Total Stock Units", totalStockUnitsLabel, "#00e676"),
                createCard("Sales Today", totalSalesTodayLabel, "#ffd60a"),
                createCard("Total Revenue", totalRevenueLabel, "#ff4d6d"),
                createCard("Registered Users", dashboardTotalUsersLabel, "#abc4ff")
        );

        // Recent transactions table
        Label recentTitle = new Label("Recent Transactions");
        recentTitle.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 14px; -fx-font-weight: bold;");

        TableView<Transaction> recentTable = new TableView<>();
        recentTable.setPrefHeight(220);
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionDate()));
        dateCol.setPrefWidth(200);
        TableColumn<Transaction, String> txnCol = new TableColumn<>("Txn ID");
        txnCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTransactionId())));
        txnCol.setPrefWidth(140);
        TableColumn<Transaction, String> opCol = new TableColumn<>("Operator");
        opCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCashierName()));
        opCol.setPrefWidth(180);
        TableColumn<Transaction, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("₱%,.2f", c.getValue().getTotal())));
        totalCol.setPrefWidth(140);
        recentTable.getColumns().addAll(dateCol, txnCol, opCol, totalCol);
        styleTable(recentTable);

        // Low stock alerts
        Label lowStockTitle = new Label("Low Stock Alerts");
        lowStockTitle.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 14px; -fx-font-weight: bold;");
        ListView<String> lowStockList = new ListView<>();
        lowStockList.setPrefHeight(140);

        Button refreshBtn = new Button("🔄 Refresh Dashboard");
        refreshBtn.setStyle("-fx-background-color: #3a86ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> {
            // reload stats
            ObservableList<Transaction> txns = FXCollections.observableArrayList(TransactionService.getAllTransactions());
            FXCollections.sort(txns, (a,b) -> b.getTransactionDate().compareTo(a.getTransactionDate()));
            recentTable.setItems(txns);
            double gross = txns.stream().mapToDouble(Transaction::getTotal).sum();
            totalRevenueLabel.setText(String.format("₱%,.2f", gross));
            dashboardTotalProductsLabel.setText(ProductService.getAllProducts().size() + " Items");
            dashboardTotalUsersLabel.setText(UserService.getAllUsers().size() + " Profiles");
            int stockUnits = ProductService.getAllProducts().stream().mapToInt(Product::getQuantity).sum();
            totalStockUnitsLabel.setText(String.valueOf(stockUnits));
            // sales today
            String today = java.time.LocalDate.now().toString();
            double todaySales = txns.stream().filter(t -> t.getTransactionDate() != null && t.getTransactionDate().startsWith(today)).mapToDouble(Transaction::getTotal).sum();
            totalSalesTodayLabel.setText(String.format("₱%,.2f", todaySales));

            lowStockList.getItems().clear();
            ProductService.getAllProducts().stream().filter(p -> p.getQuantity() <= 5).forEach(p ->
                    lowStockList.getItems().add(p.getProductName() + " — " + p.getQuantity() + " left")
            );
        });

        HBox topRow = new HBox(12, cards, refreshBtn);
        HBox.setHgrow(cards, Priority.ALWAYS);

        vbox.getChildren().addAll(topRow, recentTitle, recentTable, lowStockTitle, lowStockList);
        // initial load
        refreshBtn.fire();
        return vbox;
    }

    private VBox createProductsTab() {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(15));

        productData = FXCollections.observableArrayList(ProductService.getAllProducts());
        filteredProducts = new FilteredList<>(productData, p -> true);
        cartItems = FXCollections.observableArrayList();

        productSearchField = new TextField();
        productSearchField.setPromptText("Search products...");
        applyFieldStyle(productSearchField);
        productSearchField.setMaxWidth(Double.MAX_VALUE);
        productSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts());

        Button searchBtn = new Button("🔍 SEARCH");
        searchBtn.setStyle("-fx-background-color: #3a86ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12 20; -fx-background-radius: 8; -fx-cursor: hand;");
        searchBtn.setOnAction(e -> filterProducts());

        HBox searchRow = new HBox(10, productSearchField, searchBtn);
        HBox.setHgrow(productSearchField, Priority.ALWAYS);

        productTable = new TableView<>();
        productTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #3a86ff; -fx-border-width: 1; -fx-table-cell-border-color: #2a3a5c;");
        productTable.setFixedCellSize(42);
        productTable.setItems(filteredProducts);
        HBox.setHgrow(productTable, Priority.ALWAYS);

        styleTable(productTable);

        TableColumn<Product, String> codeCol = new TableColumn<>("SKU Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("productCode"));
        codeCol.setPrefWidth(120);
        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(250);
        TableColumn<Product, Double> priceCol = new TableColumn<>("Unit Price (₱)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(130);
        TableColumn<Product, Integer> qtyCol = new TableColumn<>("Stock");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(100);

        productTable.getColumns().addAll(codeCol, nameCol, priceCol, qtyCol);

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                productCodeField.setText(newSel.getProductCode());
                productNameField.setText(newSel.getProductName());
                priceField.setText(String.valueOf(newSel.getPrice()));
                quantityField.setText(String.valueOf(newSel.getQuantity()));
                categoryField.setText(newSel.getCategory());
                descriptionArea.setText(newSel.getDescription());
            }
        });

        VBox form = new VBox(12);
        form.setPrefWidth(420);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: #1c2541; -fx-background-radius: 12; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 12;");

        Label formTitle = new Label("📝 Product Editor");
        formTitle.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 16px; -fx-font-weight: bold;");

        productCodeField = new TextField(); productCodeField.setPromptText("SKU Code"); applyFieldStyle(productCodeField);
        productNameField = new TextField(); productNameField.setPromptText("Product Name"); applyFieldStyle(productNameField);
        priceField       = new TextField(); priceField.setPromptText("Price (₱)"); applyFieldStyle(priceField);
        quantityField    = new TextField(); quantityField.setPromptText("Stock Units"); applyFieldStyle(quantityField);
        categoryField    = new TextField(); categoryField.setPromptText("Category"); applyFieldStyle(categoryField);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description...");
        descriptionArea.setPrefHeight(70);
        descriptionArea.setWrapText(true);
        descriptionArea.setStyle("-fx-control-inner-background: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");

        Button addBtn = new Button("✨ ADD ITEM");
        addBtn.setStyle("-fx-background-color: #00ff66; -fx-text-fill: #0b1329; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 8; -fx-padding: 10;");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> handleAddProduct());

        Button updateBtn = new Button("⚙️ UPDATE");
        updateBtn.setStyle("-fx-background-color: #3a86ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 8; -fx-padding: 10;");
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setOnAction(e -> handleUpdateProduct());

        Button deleteBtn = new Button("🗑️ DELETE");
        deleteBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 8; -fx-padding: 10;");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> handleDeleteProduct());

        HBox btnRow = new HBox(10, addBtn, updateBtn, deleteBtn);

        form.getChildren().addAll(formTitle, productCodeField, productNameField, priceField,
                quantityField, categoryField, descriptionArea, btnRow);

        VBox leftPane = new VBox(10, searchRow, productTable);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        HBox split = new HBox(15, leftPane, form);
        VBox.setVgrow(split, Priority.ALWAYS);
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        vbox.getChildren().add(split);

        loadProductData();
        return vbox;
    }

    private VBox createUsersTab() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        userTable = new TableView<>();
        userTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #3a86ff;");
        styleTable(userTable);
        HBox.setHgrow(userTable, Priority.ALWAYS);

        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        userCol.setPrefWidth(220);
        TableColumn<User, String> passCol = new TableColumn<>("Password");
        passCol.setCellValueFactory(new PropertyValueFactory<>("password"));
        passCol.setPrefWidth(220);
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(180);
        TableColumn<User, Boolean> activeCol = new TableColumn<>("Status");
        activeCol.setCellValueFactory(new PropertyValueFactory<>("active"));
        activeCol.setPrefWidth(100);

        userTable.getColumns().addAll(userCol, passCol, roleCol, activeCol);

        VBox uForm = new VBox(12);
        uForm.setPrefWidth(380);
        uForm.setPadding(new Insets(20));
        uForm.setStyle("-fx-background-color: #1c2541; -fx-background-radius: 12; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 12;");

        Label uTitle = new Label("👤 Register New User");
        uTitle.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 16px; -fx-font-weight: bold;");

        usernameField = new TextField(); usernameField.setPromptText("Username"); applyFieldStyle(usernameField);
        passwordField = new TextField(); passwordField.setPromptText("Password"); applyFieldStyle(passwordField);

        roleCombo = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "CASHIER", "CUSTOMER"));
        roleCombo.setValue("CASHIER");
        roleCombo.setMaxWidth(Double.MAX_VALUE);
        roleCombo.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");

        Button saveUserBtn = new Button("🔐 REGISTER USER");
        saveUserBtn.setMaxWidth(Double.MAX_VALUE);
        saveUserBtn.setStyle("-fx-background-color: #3a86ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-cursor: hand; -fx-background-radius: 8; -fx-font-size: 13px;");
        saveUserBtn.setOnAction(e -> handleAddUser());

        Button deleteUserBtn = new Button("🗑️ DELETE SELECTED");
        deleteUserBtn.setMaxWidth(Double.MAX_VALUE);
        deleteUserBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12; -fx-cursor: hand; -fx-background-radius: 8;");
        deleteUserBtn.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                UserService.deleteUser(selected.getUserId());
                loadUserData();
            }
        });

        uForm.getChildren().addAll(uTitle, usernameField, passwordField, roleCombo, saveUserBtn, deleteUserBtn);

        HBox split = new HBox(15, userTable, uForm);
        VBox.setVgrow(split, Priority.ALWAYS);
        HBox.setHgrow(userTable, Priority.ALWAYS);
        vbox.getChildren().add(split);

        loadUserData();
        return vbox;
    }

    private VBox createReportsTab() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));

        HBox summaryGrid = new HBox(20);
        summaryGrid.setAlignment(Pos.CENTER);

        reportTotalSalesLabel = new Label("₱0.00");
        reportTotalProductsLabel = new Label("0 Items");
        reportTotalUsersLabel = new Label("0 Users");

        VBox c1 = createCard("💰 TOTAL GROSS SALES", reportTotalSalesLabel, "#00ff66");
        VBox c2 = createCard("📦 INVENTORY ITEMS", reportTotalProductsLabel, "#3a86ff");
        VBox c3 = createCard("👥 SYSTEM ACCOUNTS", reportTotalUsersLabel, "#ff007f");
        summaryGrid.getChildren().addAll(c1, c2, c3);
        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);

        reportTable = new TableView<>();
        reportTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #ffdf00; -fx-border-width: 1.5;");
        styleTable(reportTable);
        VBox.setVgrow(reportTable, Priority.ALWAYS);

        TableColumn<Transaction, String> timeCol = new TableColumn<>("📅 Timestamp");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("transactionDate"));
        timeCol.setPrefWidth(220);

        TableColumn<Transaction, String> opCol = new TableColumn<>("👤 Operator");
        opCol.setCellValueFactory(new PropertyValueFactory<>("cashierName"));
        opCol.setPrefWidth(180);

        TableColumn<Transaction, Double> cashCol = new TableColumn<>("💵 Total Amount");
        cashCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        cashCol.setPrefWidth(180);

        TableColumn<Transaction, String> methodCol = new TableColumn<>("💳 Payment");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        methodCol.setPrefWidth(120);

        TableColumn<Transaction, String> statusCol = new TableColumn<>("✅ Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        TableColumn<Transaction, String> detailsCol = new TableColumn<>("📋 Details");
        detailsCol.setCellValueFactory(data -> {
            String details = data.getValue().getItems().stream()
                    .map(item -> String.format("%s x%d", item.getProductName(), item.getQuantity()))
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("POS Direct Sale");
            return new SimpleStringProperty(details);
        });
        detailsCol.setPrefWidth(300);

        reportTable.getColumns().addAll(timeCol, opCol, cashCol, methodCol, statusCol, detailsCol);

        Label ledgerLabel = new Label("📝 Transaction Audit Logs:");
        ledgerLabel.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 14px; -fx-font-weight: bold;");

        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #3a86ff; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 8; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> loadReportStats());

        HBox logHeader = new HBox(10, ledgerLabel, refreshBtn);
        logHeader.setAlignment(Pos.CENTER_LEFT);

        vbox.getChildren().addAll(summaryGrid, logHeader, reportTable);
        loadReportStats();
        return vbox;
    }

    private VBox createActivityTab() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(20));
        Label title = new Label("🧾 Activity Log");
        title.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 16px; -fx-font-weight: bold;");

        activityLogList = new ListView<>();
        activityLogList.setStyle("-fx-background-color: #1a2035; -fx-border-color: #3a86ff; -fx-border-width: 1.5;");
        VBox.setVgrow(activityLogList, Priority.ALWAYS);

        Button clearLogsBtn = new Button("🧹 Clear Logs");
        clearLogsBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        clearLogsBtn.setOnAction(e -> {
            ActivityLogService.clearLogs();
            loadActivityLogs();
        });

        vbox.getChildren().addAll(title, activityLogList, clearLogsBtn);
        loadActivityLogs();
        return vbox;
    }

    private void handleDirectPurchase() {
        showAlert("Unavailable", "Direct purchase is handled in the Cashier module.");
    }

    private void showReceipt(String itemName, int qty, double unitPrice, double total, double cash, double change) {
        // Redirect to unified ReceiptPrinter
        String txn = "TXN-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        java.util.List<com.pos.model.TransactionItem> items = new java.util.ArrayList<>();
        items.add(new com.pos.model.TransactionItem(0,0,0,itemName,unitPrice,qty,total));
        ReceiptPrinter.showReceipt(currentUser.getUsername(), txn, "Cash", items, cash, change);
    }

    private <T> void styleTable(TableView<T> table) {
        table.setStyle(
            "-fx-background-color: #1a2035;" +
            "-fx-border-color: #3a86ff;" +
            "-fx-border-width: 1.5;" +
            "-fx-table-cell-border-color: #2a3a5c;"
        );
        table.widthProperty().addListener((obs, oldVal, newVal) -> {
            javafx.scene.Node header = table.lookup("TableHeaderRow");
            if (header != null) {
                header.setStyle("-fx-background-color: #0b1329; -fx-border-color: #3a86ff; -fx-border-width: 0 0 1 0;");
            }
        });
    }

    private void applyFieldStyle(TextField f) {
        f.setStyle(
            "-fx-background-color: #0b1329;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #4a5568;" +
            "-fx-border-color: #3a86ff;" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10;"
        );
    }

    private VBox createCard(String title, Label val, String color) {
        VBox v = new VBox(8);
        v.setPadding(new Insets(20));
        v.setStyle(
            "-fx-background-color: #1c2541;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + color + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 12;"
        );
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #abc4ff; -fx-font-size: 12px; -fx-font-weight: bold;");
        val.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 28px; -fx-font-weight: bold;");
        v.getChildren().addAll(t, val);
        return v;
    }

    private void showAlert(String header, String content) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(header); a.setHeaderText(null); a.setContentText(content);
        a.showAndWait();
    }

    private void loadProductData() {
        if (productData == null) {
            productData = FXCollections.observableArrayList(ProductService.getAllProducts());
            filteredProducts = new FilteredList<>(productData, p -> true);
            if (productTable != null) {
                productTable.setItems(filteredProducts);
            }
        } else {
            productData.setAll(ProductService.getAllProducts());
        }
        filterProducts();
    }

    private void loadUserData() {
        userTable.setItems(FXCollections.observableArrayList(UserService.getAllUsers()));
    }

    private void loadActivityLogs() {
        if (activityLogList != null) {
            activityLogList.setItems(FXCollections.observableArrayList(ActivityLogService.getLogs()));
        }
    }

    private void loadReportStats() {
        ObservableList<Transaction> list =
                FXCollections.observableArrayList(TransactionService.getAllTransactions());
        reportTable.setItems(list);
        double gross = list.stream().mapToDouble(Transaction::getTotal).sum();
        reportTotalSalesLabel.setText(String.format("₱%,.2f", gross));
        reportTotalProductsLabel.setText(ProductService.getAllProducts().size() + " Items");
        reportTotalUsersLabel.setText(UserService.getAllUsers().size() + " Profiles");
        loadActivityLogs();
    }

    private void filterProducts() {
        if (filteredProducts == null) {
            return;
        }
        String query = productSearchField.getText();
        if (query == null || query.isBlank()) {
            filteredProducts.setPredicate(p -> true);
            return;
        }
        String lower = query.toLowerCase();
        filteredProducts.setPredicate(product ->
                product.getProductName().toLowerCase().contains(lower) ||
                        product.getProductCode().toLowerCase().contains(lower) ||
                        (product.getCategory() != null && product.getCategory().toLowerCase().contains(lower))
        );
    }

    private void handleAddToCart() {
        showAlert("Unavailable", "Cart functionality is not available in Admin. Use Cashier for sales processing.");
    }

    private void handleRemoveCartItem() {
        showAlert("Unavailable", "Cart functionality is not available in Admin.");
    }

    private void handleCancelCart() {
        showAlert("Unavailable", "Cart functionality is not available in Admin.");
    }

    private void handleCartCheckout() {
        showAlert("Unavailable", "Checkout is processed in the Cashier module.");
    }

    private void updateSalesSummary() {
        // Admin does not expose cart sales summary. Use Reports tab for sales analytics.
    }

    private void applyNumericOnly(TextField field, boolean allowDecimal) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                return;
            }
            String pattern = allowDecimal ? "\\d*(\\.\\d*)?" : "\\d*";
            if (!newValue.matches(pattern)) {
                field.setText(oldValue);
            }
        });
    }

    private void handleAddProduct() {
        try {
            ProductService.addProduct(
                    productCodeField.getText(), productNameField.getText(), categoryField.getText(),
                    Double.parseDouble(priceField.getText()), Integer.parseInt(quantityField.getText()),
                    descriptionArea.getText());
            loadProductData(); clearProductForm(); loadReportStats();
        } catch (Exception e) { showAlert("Error", "Susiha ang gipangbutang nga records."); }
    }

    private void handleUpdateProduct() {
        Product s = productTable.getSelectionModel().getSelectedItem();
        if (s != null) {
            ProductService.updateProduct(s.getProductId(), productNameField.getText(), categoryField.getText(),
                    Double.parseDouble(priceField.getText()), Integer.parseInt(quantityField.getText()),
                    descriptionArea.getText());
            loadProductData(); loadReportStats();
        }
    }

    private void handleDeleteProduct() {
        Product s = productTable.getSelectionModel().getSelectedItem();
        if (s != null) {
            ProductService.deleteProduct(s.getProductId());
            loadProductData(); clearProductForm(); loadReportStats();
        }
    }

    private void handleAddUser() {
        String uname = usernameField.getText().trim();
        String pword = passwordField.getText().trim();
        String role  = roleCombo.getValue() == null ? "CUSTOMER" : roleCombo.getValue().trim().toUpperCase();
        if (uname.isEmpty() || pword.isEmpty()) { showAlert("Error", "Username ug Password kinahanglan."); return; }
        boolean success = UserService.addUser(uname, pword, role, "");
        if (success) {
            loadUserData(); usernameField.clear(); passwordField.clear(); loadReportStats();
        } else {
            showAlert("Error", "Dili ma-save ang user. Basin duplicate username.");
        }
    }

    private void clearProductForm() {
        productCodeField.clear(); productNameField.clear(); priceField.clear();
        quantityField.clear(); categoryField.clear(); descriptionArea.clear();
    }
}