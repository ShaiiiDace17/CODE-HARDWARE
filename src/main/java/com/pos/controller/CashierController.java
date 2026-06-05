package com.pos.controller;

import com.pos.model.Product;
import com.pos.model.TransactionItem;
import com.pos.model.User;
import com.pos.service.ProductService;
import com.pos.service.TransactionService;
import com.pos.util.ReceiptPrinter;
import javafx.beans.property.ReadOnlyObjectWrapper;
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
import java.util.concurrent.atomic.AtomicInteger;

public class CashierController {

    private Stage stage;
    private User currentUser;
    private Scene scene;

    private TableView<Product> productTable;
    private TableView<TransactionItem> cartTable;

    private ObservableList<Product> productData;
    private FilteredList<Product> filteredProducts;

    private TextField searchField;
    private Spinner<Integer> qtySpinner;
    private TextField cashField;
    private ComboBox<String> paymentCombo;
    private ObservableList<TransactionItem> cartItems;

    private Label subtotalLabel;
    private Label cashAmountLabel;
    private Label cartTotalLabel;
    private Label cartChangeLabel;
    private Label totalLabel;
    private Label changeLabel;
    private Label transactionIdLabel;
    private Label timeLabel;
    private Label dailySalesLabel;
    
    private static final AtomicInteger transactionCounter = new AtomicInteger(1000);

    public CashierController(Stage stage, User currentUser) {
        this.stage = stage;
        this.currentUser = currentUser;
        this.scene = createScene();
    }

    public Scene getScene() {
        return scene;
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0b1329;");

        root.setTop(createHeader());
        root.setCenter(createContent());
        root.setBottom(createFooter());

        return new Scene(root, 1500, 950);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(16, 25, 16, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #020617; -fx-border-color: #3a86ff; -fx-border-width: 0 0 2 0;");

        Label title = new Label("🛒 CASHIER SALES PANEL");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ffdf00;");

        Label operator = new Label("Cashier: " + currentUser.getUsername());
        operator.setStyle("-fx-text-fill: #abc4ff; -fx-font-size: 14px;");

        transactionIdLabel = new Label("TXN: #" + transactionCounter.incrementAndGet());
        transactionIdLabel.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 13px; -fx-font-weight: bold;");

        dailySalesLabel = new Label("Sales Today: ₱0.00");
        dailySalesLabel.setStyle("-fx-text-fill: #B8C1EC; -fx-font-size: 13px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        timeLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss")));
        timeLabel.setStyle("-fx-text-fill: #3a86ff; -fx-font-size: 13px;");

        Button logoutBtn = new Button("🚪 LOGOUT");
        logoutBtn.setPrefWidth(140);
        logoutBtn.setPrefHeight(38);
        logoutBtn.setStyle("-fx-background-color: #ff007f; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> stage.setScene(new LoginController(stage).getScene()));

        header.getChildren().addAll(title, operator, transactionIdLabel, dailySalesLabel, spacer, timeLabel, logoutBtn);
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #0b1329;");

        productData = FXCollections.observableArrayList(ProductService.getAllProducts());
        filteredProducts = new FilteredList<>(productData, p -> true);
        cartItems = FXCollections.observableArrayList();

        // ===== SEARCH ROW =====
        searchField = new TextField();
        searchField.setPromptText("🔍 Search products by name, code, or category...");
        searchField.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 14; -fx-font-size: 14px;");
        searchField.setPrefHeight(48);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button clearSearchBtn = new Button("✖");
        clearSearchBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 16; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 16px;");
        clearSearchBtn.setOnAction(e -> { searchField.clear(); filterProducts(); });

        HBox searchRow = new HBox(10, searchField, clearSearchBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        searchRow.setPadding(new Insets(10));
        searchRow.setStyle("-fx-background-color: #1c2541; -fx-border-color: #3a86ff; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");

        // ===== PRODUCT TABLE =====
        productTable = new TableView<>();
        productTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #3a86ff; -fx-border-width: 2; -fx-table-cell-border-color: #2a3a5c;");
        productTable.setItems(filteredProducts);
        productTable.setFixedCellSize(48);
        styleTable(productTable);
        VBox.setVgrow(productTable, Priority.ALWAYS);

        TableColumn<Product, String> codeCol = new TableColumn<>("SKU Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("productCode"));
        codeCol.setPrefWidth(130);

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(320);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(140);

        TableColumn<Product, Integer> qtyCol = new TableColumn<>("Stock");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(100);

        productTable.getColumns().addAll(codeCol, nameCol, priceCol, qtyCol);

        // ===== CART SECTION =====
        Label cartTitle = new Label("🛒 Order Cart");
        cartTitle.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 18px; -fx-font-weight: bold;");

        cartTable = new TableView<>();
        cartTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #ffdf00; -fx-border-width: 1.5;");
        cartTable.setItems(cartItems);
        cartTable.setFixedCellSize(42);
        cartTable.setPrefHeight(280);

        TableColumn<TransactionItem, String> cartNameCol = new TableColumn<>("Product");
        cartNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductName()));
        cartNameCol.setPrefWidth(220);

        TableColumn<TransactionItem, Integer> cartQtyCol = new TableColumn<>("Qty");
        cartQtyCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantity()));
        cartQtyCol.setPrefWidth(80);

        TableColumn<TransactionItem, Double> cartPriceCol = new TableColumn<>("Price");
        cartPriceCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrice()));
        cartPriceCol.setPrefWidth(120);

        TableColumn<TransactionItem, Double> cartSubtotalCol = new TableColumn<>("Subtotal");
        cartSubtotalCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSubtotal()));
        cartSubtotalCol.setPrefWidth(140);

        cartTable.getColumns().addAll(cartNameCol, cartQtyCol, cartPriceCol, cartSubtotalCol);

        // ===== CONTROLS =====
        qtySpinner = new Spinner<>(1, 999, 1);
        qtySpinner.setStyle("-fx-background-color: #0b1329; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");
        qtySpinner.setPrefWidth(100);
        qtySpinner.setMaxWidth(100);
        qtySpinner.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12; -fx-font-size: 14px;");

        cashField = new TextField();
        cashField.setPromptText("Cash Amount (₱)");
        cashField.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12; -fx-font-size: 14px;");
        cashField.setPrefWidth(180);
        cashField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                updateTotals();
                return;
            }
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                cashField.setText(oldValue);
            } else {
                updateTotals();
            }
        });

        paymentCombo = new ComboBox<>(FXCollections.observableArrayList("Cash", "GCash", "Credit/Debit Card"));
        paymentCombo.setValue("Cash");
        paymentCombo.setPrefWidth(180);
        paymentCombo.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8;");

        Button addToCartBtn = new Button("➕ ADD TO CART");
        addToCartBtn.setStyle("-fx-background-color: #00ff66; -fx-text-fill: #0b1329; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        addToCartBtn.setMaxWidth(Double.MAX_VALUE);
        addToCartBtn.setOnAction(e -> handleAddToCart());

        Button removeBtn = new Button("❌ REMOVE");
        removeBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> handleRemoveCartItem());

        Button clearCartBtn = new Button("🧹 CLEAR CART");
        clearCartBtn.setStyle("-fx-background-color: #ff007f; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        clearCartBtn.setMaxWidth(Double.MAX_VALUE);
        clearCartBtn.setOnAction(e -> handleCancelCart());

        Button checkoutBtn = new Button("💳 CHECKOUT");
        checkoutBtn.setStyle("-fx-background-color: #ffdf00; -fx-text-fill: #0b1329; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setOnAction(e -> handleCheckout());

        HBox qtyRow = new HBox(10, createLabel("Qty:"), qtySpinner);
        qtyRow.setAlignment(Pos.CENTER_LEFT);

        HBox cashRow = new HBox(10, createLabel("Cash:"), cashField, createLabel("Payment:"), paymentCombo);
        cashRow.setAlignment(Pos.CENTER_LEFT);

        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(8);
        buttonGrid.setVgap(8);
        buttonGrid.add(addToCartBtn, 0, 0);
        buttonGrid.add(removeBtn, 1, 0);
        buttonGrid.add(clearCartBtn, 0, 1);
        buttonGrid.add(checkoutBtn, 1, 1);
        buttonGrid.getColumnConstraints().add(new ColumnConstraints(100, 150, Double.MAX_VALUE, Priority.ALWAYS, HPos.CENTER, true));
        buttonGrid.getColumnConstraints().add(new ColumnConstraints(100, 150, Double.MAX_VALUE, Priority.ALWAYS, HPos.CENTER, true));
        VBox allButtonRows = new VBox(buttonGrid);
        allButtonRows.setStyle("-fx-padding: 8 30 8 30;");

        subtotalLabel = new Label("₱0.00");
        subtotalLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label subtotalText = createLabel("Subtotal:");

        cashAmountLabel = new Label("₱0.00");
        cashAmountLabel.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label cashAmountText = createLabel("Cash:");

        cartTotalLabel = new Label("₱0.00");
        cartTotalLabel.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label totalText = createLabel("Total:");

        cartChangeLabel = new Label("₱0.00");
        cartChangeLabel.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 14px; -fx-font-weight: bold;");
        Label changeText = createLabel("Change:");

        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(16);
        summaryGrid.setVgap(8);
        summaryGrid.addRow(0, subtotalText, subtotalLabel);
        summaryGrid.addRow(1, cashAmountText, cashAmountLabel);
        summaryGrid.addRow(2, totalText, cartTotalLabel);
        summaryGrid.addRow(3, changeText, cartChangeLabel);

        VBox cartSection = new VBox(12, cartTitle, cartTable, summaryGrid, qtyRow, cashRow, allButtonRows);
        cartSection.setPadding(new Insets(14));
        cartSection.setStyle("-fx-background-color: #1c2541; -fx-border-color: #ffdf00; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        cartSection.setPrefWidth(650);

        // ===== MAIN LAYOUT =====
        HBox mainLayout = new HBox(14);
        VBox productPane = new VBox(10, searchRow, productTable);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        HBox.setHgrow(productPane, Priority.ALWAYS);
        HBox.setHgrow(cartSection, Priority.NEVER);

        mainLayout.getChildren().addAll(productPane, cartSection);
        VBox.setVgrow(mainLayout, Priority.ALWAYS);

        content.getChildren().addAll(mainLayout);
        return content;
    }

    private HBox createFooter() {
        HBox footer = new HBox(30);
        footer.setPadding(new Insets(14, 25, 14, 25));
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setStyle("-fx-background-color: #1c2541; -fx-border-color: #3a86ff; -fx-border-width: 2 0 0 0;");

        totalLabel = new Label("TOTAL: ₱0.00");
        totalLabel.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 18px; -fx-font-weight: bold;");

        changeLabel = new Label("CHANGE: ₱0.00");
        changeLabel.setStyle("-fx-text-fill: #ffdf00; -fx-font-size: 18px; -fx-font-weight: bold;");

        footer.getChildren().addAll(totalLabel, changeLabel);
        return footer;
    }

    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #abc4ff; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private void loadProducts() {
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

    private void filterProducts() {
        if (filteredProducts == null || searchField == null) {
            return;
        }
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            filteredProducts.setPredicate(p -> true);
            return;
        }
        String lower = query.trim().toLowerCase();
        filteredProducts.setPredicate(product ->
                product.getProductName().toLowerCase().contains(lower) ||
                        product.getProductCode().toLowerCase().contains(lower) ||
                        (product.getCategory() != null && product.getCategory().toLowerCase().contains(lower))
        );
    }

    private void handleAddToCart() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select Product", "Please select a product from the table.");
            return;
        }
        try {
            int qty = qtySpinner.getValue();
            if (qty <= 0) {
                showAlert("Invalid Quantity", "Quantity must be greater than zero.");
                return;
            }
            if (qty > selected.getQuantity()) {
                showAlert("Insufficient Stock", "Not enough stock available.");
                return;
            }
            TransactionItem existing = cartItems.stream()
                    .filter(item -> item.getProductId() == selected.getProductId())
                    .findFirst().orElse(null);
            if (existing != null) {
                int newQty = existing.getQuantity() + qty;
                if (newQty > selected.getQuantity()) {
                    showAlert("Insufficient Stock", "Not enough stock for total quantity.");
                    return;
                }
                existing.setQuantity(newQty);
                existing.setSubtotal(existing.getPrice() * newQty);
                cartTable.refresh();
            } else {
                cartItems.add(new TransactionItem(0, 0, selected.getProductId(), selected.getProductName(), selected.getPrice(), qty, selected.getPrice() * qty));
            }
            updateTotals();
            qtySpinner.getValueFactory().setValue(1);
        } catch (Exception e) {
            showAlert("Error", "Failed to add product to cart.");
        }
    }

    private void handleRemoveCartItem() {
        TransactionItem item = cartTable.getSelectionModel().getSelectedItem();
        if (item != null) {
            cartItems.remove(item);
            updateTotals();
        }
    }

    private void handleCancelCart() {
        if (!cartItems.isEmpty()) {
            cartItems.clear();
            updateTotals();
        }
    }

    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            showAlert("Empty Cart", "Add products to the cart before checkout.");
            return;
        }
        try {
            double cash = Double.parseDouble(cashField.getText().trim());
            double total = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
            double change = cash - total;
            if (change < 0) {
                showAlert("Insufficient Cash", String.format("Total amount: ₱%,.2f\nPlease provide sufficient cash.", total));
                return;
            }
            for (TransactionItem item : cartItems) {
                Product product = ProductService.getProductById(item.getProductId());
                if (product != null) {
                    ProductService.updateProduct(product.getProductId(), product.getProductName(), product.getCategory(), product.getPrice(), product.getQuantity() - item.getQuantity(), product.getDescription());
                }
            }
                TransactionService.addTransaction(total, total, currentUser.getUsername(), new ArrayList<>(cartItems));
                String txn = "TXN-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
                String payment = paymentCombo == null ? "Cash" : paymentCombo.getValue();
                ReceiptPrinter.showReceipt(currentUser.getUsername(), txn, payment, new ArrayList<>(cartItems), cash, change);
            cartItems.clear();
            cashField.clear();
            qtySpinner.getValueFactory().setValue(1);
            transactionIdLabel.setText("TXN: #" + transactionCounter.incrementAndGet());
                // update daily sales summary
                double todaySales = TransactionService.getAllTransactions().stream()
                    .filter(t -> t.getTransactionDate().startsWith(java.time.LocalDate.now().toString()))
                    .mapToDouble(t -> t.getTotal()).sum();
                dailySalesLabel.setText(String.format("Sales Today: ₱%,.2f", todaySales));
            updateTotals();
            loadProducts();
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid cash amount. Please enter a valid number.");
        }
    }

    private void updateTotals() {
        double subtotal = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        subtotalLabel.setText(String.format("₱%,.2f", subtotal));
        cartTotalLabel.setText(String.format("₱%,.2f", subtotal));
        totalLabel.setText(String.format("TOTAL: ₱%,.2f", subtotal));
        try {
            double cash = Double.parseDouble(cashField.getText().trim());
            cashAmountLabel.setText(String.format("₱%,.2f", cash));
            double change = cash - subtotal;
            cartChangeLabel.setText(String.format("₱%,.2f", Math.max(0, change)));
            changeLabel.setText(String.format("CHANGE: ₱%,.2f", Math.max(0, change)));
        } catch (NumberFormatException e) {
            cashAmountLabel.setText("₱0.00");
            cartChangeLabel.setText("₱0.00");
            changeLabel.setText("CHANGE: ₱0.00");
        }
    }

    private <T> void styleTable(TableView<T> table) {
        table.setStyle(
                "-fx-background-color: #1a2035;" +
                "-fx-border-color: #3a86ff;" +
                "-fx-border-width: 2;" +
                "-fx-table-cell-border-color: #2a3a5c;"
        );
        table.widthProperty().addListener((obs, oldVal, newVal) -> {
            javafx.scene.Node header = table.lookup("TableHeaderRow");
            if (header != null) {
                header.setStyle("-fx-background-color: #0b1329; -fx-border-color: #3a86ff; -fx-border-width: 0 0 2 0; -fx-font-size: 13px; -fx-font-weight: bold;");
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
