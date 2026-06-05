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

public class CustomerController {

    private Stage stage;
    private User currentUser;
    private Scene scene;

    private TableView<Product> productTable;
    private TableView<TransactionItem> cartTable;

    private ObservableList<Product> productData;
    private FilteredList<Product> filteredProducts;

    private TextField searchField;
    private Spinner<Integer> qtySpinner;
    private ObservableList<TransactionItem> cartItems;
    
    private Label subtotalLabel;
    private Label cashAmountLabel;
    private Label cartTotalLabel;
    private Label cartChangeLabel;
    private Label totalLabel;
    private Label changeLabel;
    private Label timeLabel;
    private ComboBox<String> categoryCombo;

    public CustomerController(Stage stage, User currentUser) {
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
        header.setStyle("-fx-background-color: #020617; -fx-border-color: #00ff66; -fx-border-width: 0 0 2 0;");

        Label title = new Label("🛍️ CUSTOMER SHOPPING PORTAL");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ffdf00;");

        Label user = new Label("Welcome, " + currentUser.getUsername());
        user.setStyle("-fx-text-fill: #abc4ff; -fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        timeLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        timeLabel.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 13px;");

        Button logoutBtn = new Button("🚪 LOGOUT");
        logoutBtn.setPrefWidth(140);
        logoutBtn.setPrefHeight(38);
        logoutBtn.setStyle("-fx-background-color: #ff007f; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 24; -fx-background-radius: 8; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> stage.setScene(new LoginController(stage).getScene()));

        header.getChildren().addAll(title, user, spacer, timeLabel, logoutBtn);
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #0b1329;");

        productData = FXCollections.observableArrayList(ProductService.getAllProducts());
        filteredProducts = new FilteredList<>(productData, p -> true);
        cartItems = FXCollections.observableArrayList();

        // ===== FILTER & SEARCH ROW =====
        searchField = new TextField();
        searchField.setPromptText("🔍 Search products...");
        searchField.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #00ff66; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 12; -fx-font-size: 13px;");
        searchField.setPrefHeight(45);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        categoryCombo = new ComboBox<>();
        categoryCombo.setItems(FXCollections.observableArrayList("All Categories", "Tools", "Fasteners", "Measuring", "Saws", "Safety", "Lumber", "Machinery", "Power Equipment"));
        categoryCombo.setValue("All Categories");
        categoryCombo.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #00ff66; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        categoryCombo.setPrefWidth(180);
        categoryCombo.setOnAction(e -> filterProducts());

        Button clearSearchBtn = new Button("✖");
        clearSearchBtn.setStyle("-fx-background-color: #ff4d6d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 16; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 16px;");
        clearSearchBtn.setOnAction(e -> { searchField.clear(); categoryCombo.setValue("All Categories"); filterProducts(); });

        HBox filterRow = new HBox(10, new Label("Category:"), categoryCombo, searchField, clearSearchBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        filterRow.setPadding(new Insets(12));
        filterRow.setStyle("-fx-background-color: #1c2541; -fx-border-color: #00ff66; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");

        // ===== PRODUCT TABLE =====
        productTable = new TableView<>();
        productTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #00ff66; -fx-border-width: 2; -fx-table-cell-border-color: #2a3a5c;");
        productTable.setItems(filteredProducts);
        productTable.setFixedCellSize(46);
        styleTable(productTable);
        VBox.setVgrow(productTable, Priority.ALWAYS);

        TableColumn<Product, String> codeCol = new TableColumn<>("SKU");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("productCode"));
        codeCol.setPrefWidth(110);

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(340);

        TableColumn<Product, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        categoryCol.setPrefWidth(140);

        TableColumn<Product, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(120);

        TableColumn<Product, Integer> qtyCol = new TableColumn<>("Available");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(100);

        productTable.getColumns().addAll(codeCol, nameCol, categoryCol, priceCol, qtyCol);

        // update product details panel when selection changes
        // ===== PRODUCT DETAILS PANEL =====
        Label pdName = new Label("Select a product to view details");
        pdName.setWrapText(true);
        pdName.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 14px;");

        Label pdCategory = new Label("");
        pdCategory.setStyle("-fx-text-fill: #B8C1EC;");

        Label pdPrice = new Label("");
        pdPrice.setStyle("-fx-text-fill: #00E676; -fx-font-weight: bold; -fx-font-size: 16px;");

        Label pdStock = new Label("");
        pdStock.setStyle("-fx-text-fill: #FFD60A;");

        TextArea pdDesc = new TextArea();
        pdDesc.setEditable(false);
        pdDesc.setWrapText(true);
        pdDesc.setPrefHeight(140);
        pdDesc.setStyle("-fx-control-inner-background: #0B132B; -fx-text-fill: white; -fx-border-color: transparent;");

        // update product details panel when selection changes
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                pdName.setText(newSel.getProductName());
                pdCategory.setText("Category: " + (newSel.getCategory()==null?"N/A":newSel.getCategory()));
                pdPrice.setText(String.format("₱%,.2f", newSel.getPrice()));
                pdStock.setText("Available: " + newSel.getQuantity());
                pdDesc.setText(newSel.getDescription()==null?"No description available":newSel.getDescription());
            }
        });

        VBox detailsPanel = new VBox(12);
        detailsPanel.setPadding(new Insets(12));
        detailsPanel.setStyle("-fx-background-color: #1c2541; -fx-border-color: #3a86ff; -fx-border-width: 1.5; -fx-border-radius: 10; -fx-background-radius: 10;");
        detailsPanel.setPrefWidth(360);

        Label detailsTitle = new Label("Product Details");
        detailsTitle.setStyle("-fx-text-fill: #3A86FF; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region imgPlaceholder = new Region();
        imgPlaceholder.setPrefSize(220, 140);
        imgPlaceholder.setStyle("-fx-background-color: #273248; -fx-border-color: #2D4EA2; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;");

        detailsPanel.getChildren().addAll(detailsTitle, imgPlaceholder, pdName, pdCategory, pdPrice, pdStock, pdDesc);

        // ===== CART SECTION =====
        Label cartTitle = new Label("🛒 My Shopping Cart");
        cartTitle.setStyle("-fx-text-fill: #00ff66; -fx-font-size: 18px; -fx-font-weight: bold;");

        cartTable = new TableView<>();
        cartTable.setStyle("-fx-background-color: #1a2035; -fx-border-color: #3a86ff; -fx-border-width: 1.5;");
        cartTable.setItems(cartItems);
        cartTable.setFixedCellSize(42);
        cartTable.setPrefHeight(220);

        TableColumn<TransactionItem, String> cartNameCol = new TableColumn<>("Product");
        cartNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductName()));
        cartNameCol.setPrefWidth(240);

        TableColumn<TransactionItem, Integer> cartQtyCol = new TableColumn<>("Qty");
        cartQtyCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantity()));
        cartQtyCol.setPrefWidth(80);

        TableColumn<TransactionItem, Double> cartPriceCol = new TableColumn<>("Price");
        cartPriceCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getPrice()));
        cartPriceCol.setPrefWidth(120);

        TableColumn<TransactionItem, Double> cartSubtotalCol = new TableColumn<>("Subtotal");
        cartSubtotalCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getSubtotal()));
        cartSubtotalCol.setPrefWidth(150);

        cartTable.getColumns().addAll(cartNameCol, cartQtyCol, cartPriceCol, cartSubtotalCol);

        // ===== CONTROLS =====
        qtySpinner = new Spinner<>(1, 999, 1);
        qtySpinner.setStyle("-fx-background-color: #0b1329; -fx-text-fill: white; -fx-border-color: #00ff66; -fx-border-width: 1.5; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12; -fx-font-size: 14px;");
        qtySpinner.setPrefWidth(180);

        // Customer checkout will ask for payment method at time of purchase (no persistent cash field)

        Button addToCartBtn = new Button("➕ ADD TO CART");
        addToCartBtn.setStyle("-fx-background-color: #ffea00; -fx-text-fill: #0b1329; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        addToCartBtn.setMaxWidth(Double.MAX_VALUE);
        addToCartBtn.setOnAction(e -> handleAddToCart());

        Button removeBtn = new Button("❌ REMOVE");
        removeBtn.setStyle("-fx-background-color: #ff4dcd; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> handleRemoveCartItem());

        Button clearCartBtn = new Button("🧹 CLEAR CART");
        clearCartBtn.setStyle("-fx-background-color: #fb1f0b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        clearCartBtn.setMaxWidth(Double.MAX_VALUE);
        clearCartBtn.setOnAction(e -> handleCancelCart());

        Button buyBtn = new Button("💳 CHECKOUT");
        buyBtn.setStyle("-fx-background-color: #00ff66; -fx-text-fill: #0b1329; -fx-font-weight: bold; -fx-padding: 11 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
        buyBtn.setMaxWidth(Double.MAX_VALUE);
        buyBtn.setOnAction(e -> handleBuy());

        HBox qtyRow = new HBox(10, createLabel("Qty:"), qtySpinner);
        qtyRow.setAlignment(Pos.CENTER_LEFT);

        GridPane buttonGrid = new GridPane();
        buttonGrid.setHgap(8);
        buttonGrid.setVgap(8);
        buttonGrid.add(addToCartBtn, 0, 0);
        buttonGrid.add(removeBtn, 1, 0);
        buttonGrid.add(clearCartBtn, 0, 1);
        buttonGrid.add(buyBtn, 1, 1);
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

        VBox cartSection = new VBox(12, cartTitle, cartTable, summaryGrid, qtyRow, allButtonRows);
        cartSection.setPadding(new Insets(14));
        cartSection.setStyle("-fx-background-color: #1c2541; -fx-border-color: #ffdf00; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");

        // ===== MAIN LAYOUT =====
        HBox mainLayout = new HBox(14);
        VBox productPane = new VBox(10, filterRow, productTable);
        VBox.setVgrow(productTable, Priority.ALWAYS);
        HBox.setHgrow(productPane, Priority.ALWAYS);
        HBox.setHgrow(cartSection, Priority.NEVER);

        mainLayout.getChildren().addAll(productPane, cartSection, detailsPanel);
        VBox.setVgrow(mainLayout, Priority.ALWAYS);

        content.getChildren().addAll(mainLayout);
        return content;
    }

    private HBox createFooter() {
        HBox footer = new HBox(30);
        footer.setPadding(new Insets(14, 25, 14, 25));
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setStyle("-fx-background-color: #1c2541; -fx-border-color: #00ff66; -fx-border-width: 2 0 0 0;");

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
        String category = categoryCombo.getValue();

        if ((query == null || query.isBlank()) && (category == null || category.equals("All Categories"))) {
            filteredProducts.setPredicate(p -> true);
            return;
        }

        String lower = (query == null) ? "" : query.trim().toLowerCase();
        String selectedCategory = (category == null || category.equals("All Categories")) ? "" : category;

        filteredProducts.setPredicate(product -> {
            boolean matchesSearch = lower.isEmpty() ||
                    product.getProductName().toLowerCase().contains(lower) ||
                    product.getProductCode().toLowerCase().contains(lower) ||
                    (product.getCategory() != null && product.getCategory().toLowerCase().contains(lower));

            boolean matchesCategory = selectedCategory.isEmpty() ||
                    (product.getCategory() != null && product.getCategory().equals(selectedCategory));

            return matchesSearch && matchesCategory;
        });
    }

    private void handleAddToCart() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Select Product", "Please select a product from the catalog.");
            return;
        }
        try {
            int qty = qtySpinner.getValue();
            if (qty <= 0) {
                showAlert("Invalid Quantity", "Quantity must be greater than zero.");
                return;
            }
            if (qty > selected.getQuantity()) {
                showAlert("Out of Stock", "Not enough stock available. Available: " + selected.getQuantity());
                return;
            }
            TransactionItem existing = cartItems.stream()
                    .filter(item -> item.getProductId() == selected.getProductId())
                    .findFirst().orElse(null);
            if (existing != null) {
                int newQty = existing.getQuantity() + qty;
                if (newQty > selected.getQuantity()) {
                    showAlert("Out of Stock", "Not enough stock for total quantity.");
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
            showAlert("Added", "✓ " + selected.getProductName() + " added to cart!");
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

    private void handleBuy() {
        if (cartItems.isEmpty()) {
            showAlert("Empty Cart", "Add products to your cart before checkout.");
            return;
        }
        // Ask for payment method at checkout
        ChoiceDialog<String> methodDialog = new ChoiceDialog<>("Cash", "Cash", "GCash", "Credit/Debit Card");
        methodDialog.setTitle("Select Payment Method");
        methodDialog.setHeaderText(null);
        methodDialog.setContentText("Choose payment method:");
        java.util.Optional<String> methodOpt = methodDialog.showAndWait();
        if (!methodOpt.isPresent()) return;
        String method = methodOpt.get();

        double total = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        double cash = 0.0;
        double change = 0.0;
        if (method.equals("Cash")) {
            TextInputDialog cashInput = new TextInputDialog();
            cashInput.setTitle("Cash Tender");
            cashInput.setHeaderText(null);
            cashInput.setContentText(String.format("Total: ₱%,.2f. Enter cash amount:", total));
            java.util.Optional<String> cashOpt = cashInput.showAndWait();
            if (!cashOpt.isPresent()) return;
            try {
                cash = Double.parseDouble(cashOpt.get().trim());
            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid cash amount.");
                return;
            }
            change = cash - total;
            if (change < 0) { showAlert("Insufficient Funds", "Cash provided is less than total."); return; }
        }

        for (TransactionItem item : cartItems) {
            Product product = ProductService.getProductById(item.getProductId());
            if (product != null) {
                ProductService.updateProduct(product.getProductId(), product.getProductName(), product.getCategory(), product.getPrice(), product.getQuantity() - item.getQuantity(), product.getDescription());
            }
        }

        TransactionService.addTransaction(total, total, currentUser.getUsername(), new ArrayList<>(cartItems));
        String txn = "TXN-" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        ReceiptPrinter.showReceipt(currentUser.getUsername(), txn, method, new ArrayList<>(cartItems), cash, change);
        cartItems.clear();
        qtySpinner.getValueFactory().setValue(1);
        updateTotals();
        loadProducts();
    }

    private void updateTotals() {
        double subtotal = cartItems.stream().mapToDouble(TransactionItem::getSubtotal).sum();
        subtotalLabel.setText(String.format("₱%,.2f", subtotal));
        cartTotalLabel.setText(String.format("₱%,.2f", subtotal));
        totalLabel.setText(String.format("TOTAL: ₱%,.2f", subtotal));
        cashAmountLabel.setText("₱0.00");
        cartChangeLabel.setText("₱0.00");
        changeLabel.setText("CHANGE: ₱0.00");
    }

    private <T> void styleTable(TableView<T> table) {
        table.setStyle(
                "-fx-background-color: #1a2035;" +
                "-fx-border-color: #00ff66;" +
                "-fx-border-width: 2;" +
                "-fx-table-cell-border-color: #2a3a5c;"
        );
        table.widthProperty().addListener((obs, oldVal, newVal) -> {
            javafx.scene.Node header = table.lookup("TableHeaderRow");
            if (header != null) {
                header.setStyle("-fx-background-color: #0b1329; -fx-border-color: #00ff66; -fx-border-width: 0 0 2 0; -fx-font-size: 13px; -fx-font-weight: bold;");
            }
        });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
