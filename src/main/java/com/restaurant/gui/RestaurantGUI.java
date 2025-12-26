package com.restaurant.gui;

import com.restaurant.domain.catalog.MenuCatalog;
import com.restaurant.domain.database.DatabaseManager;
import com.restaurant.domain.decorator.*;
import com.restaurant.domain.history.OrderHistoryManager;
import com.restaurant.domain.model.*;
import com.restaurant.domain.model.MenuItem;
import com.restaurant.domain.observer.Kitchen;
import com.restaurant.domain.observer.Waiter;
import com.restaurant.domain.service.AutocompleteService;
import com.restaurant.domain.service.OrderService;
import com.restaurant.domain.datastructure.Trie.AutocompleteResult;
import com.restaurant.domain.strategy.discount.*;
import com.restaurant.domain.strategy.payment.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RestaurantGUI extends Application {

    private OrderService orderService;
    private Customer currentCustomer;
    private List<OrderedItem> cartItems = new ArrayList<>();
    private DatabaseManager dbManager;
    private MenuCatalog menuCatalog = MenuCatalog.getInstance();
    private OrderHistoryManager historyManager = OrderHistoryManager.getInstance();
    private AutocompleteService autocompleteService = AutocompleteService.getInstance();
    private StyleHelper styleHelper;

    private ListView<String> cartListView;
    private Label totalLabel;
    private Label subtotalLabel;
    private Label discountLabel;
    private ComboBox<String> discountCombo;
    private ComboBox<String> paymentCombo;
    private VBox menuItemsContainer;

    // Color constants
    private static final String PRIMARY_COLOR = "#1a1a2e";
    private static final String SECONDARY_COLOR = "#16213e";
    private static final String ACCENT_COLOR = "#e94560";
    private static final String SUCCESS_COLOR = "#00bf63";
    private static final String CARD_BG = "#0f3460";
    private static final String TEXT_LIGHT = "#eaeaea";
    private static final String TEXT_MUTED = "#a0a0a0";

    @Override
    public void start(Stage primaryStage) {
        dbManager = DatabaseManager.getInstance();
        styleHelper = new StyleHelper();
        
        primaryStage.setTitle("Restaurant Management System");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        VBox header = createHeader();
        mainLayout.setTop(header);

        TabPane tabPane = createStyledTabPane();
        tabPane.getTabs().addAll(
                createNewOrderTab(),
                createMenuSearchTab(),
                createOrderHistoryTab(),
                createCustomerListTab()
        );
        mainLayout.setCenter(tabPane);

        Scene scene = new Scene(mainLayout, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    private TabPane createStyledTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        return tabPane;
    }

    private VBox createHeader() {
        VBox header = new VBox(5);
        header.setPadding(new Insets(10, 15, 10, 15));
        header.setStyle("-fx-background-color: linear-gradient(to right, " + SECONDARY_COLOR + ", " + CARD_BG + ");");
        header.setEffect(new DropShadow(8, Color.BLACK));

        Label title = new Label("Restaurant Management System");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);

        header.getChildren().add(title);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    // ===================== MENU SEARCH TAB =====================
    
    private Tab createMenuSearchTab() {
        Tab tab = new Tab("Menu Search");
        tab.setClosable(false);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label title = new Label("Menu Search");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        VBox autocompleteSection = createSection("Quick Search");
        
        TextField autocompleteField = createStyledTextField("Start typing menu item name...");
        autocompleteField.setPrefWidth(400);
        
        ListView<String> suggestionsListView = new ListView<>();
        suggestionsListView.setPrefHeight(150);
        suggestionsListView.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background-radius: 8;");
        
        Button addFromSuggestionBtn = createStyledButton("Add Selected to Cart", SUCCESS_COLOR);
        addFromSuggestionBtn.setDisable(true);
        
        autocompleteField.textProperty().addListener((observable, oldValue, newValue) -> {
            List<AutocompleteResult> suggestions = autocompleteService.getSuggestions(newValue, 10);
            suggestionsListView.getItems().clear();
            for (AutocompleteResult result : suggestions) {
                suggestionsListView.getItems().add(result.toString());
            }
        });
        
        suggestionsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            addFromSuggestionBtn.setDisable(newVal == null);
        });
        
        addFromSuggestionBtn.setOnAction(e -> {
            String selected = suggestionsListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String itemName = selected.split(" - \\$")[0];
                MenuItem item = menuCatalog.getItemByName(itemName);
                if (item != null) {
                    OrderedItem orderedItem = new OrderedItem(item, 1);
                    if (isAddOnsApplicable(item)) {
                        showAddOnsDialog(orderedItem);
                    } else {
                        addToCart(orderedItem);
                    }
                }
            }
        });
        
        suggestionsListView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                addFromSuggestionBtn.fire();
            }
        });
        
        autocompleteSection.getChildren().addAll(autocompleteField, suggestionsListView, addFromSuggestionBtn);

        VBox categorySection = createSection("Browse by Category");
        
        HBox categoryBox = new HBox(10);
        categoryBox.setAlignment(Pos.CENTER_LEFT);
        
        Button burgersBtn = createStyledButton("Burgers", CARD_BG);
        Button pizzasBtn = createStyledButton("Pizzas", CARD_BG);
        Button drinksBtn = createStyledButton("Drinks", CARD_BG);
        Button sidesBtn = createStyledButton("Sides", CARD_BG);
        Button showAllBtn = createStyledButton("Show All", ACCENT_COLOR);
        
        categoryBox.getChildren().addAll(burgersBtn, pizzasBtn, drinksBtn, sidesBtn, showAllBtn);

        ListView<String> categoryResultsListView = new ListView<>();
        categoryResultsListView.setPrefHeight(200);
        categoryResultsListView.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background-radius: 8;");
        
        Label resultCountLabel = new Label("Items: 0");
        resultCountLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        resultCountLabel.setTextFill(Color.web(TEXT_MUTED));
        
        Button addFromCategoryBtn = createStyledButton("Add Selected to Cart", SUCCESS_COLOR);
        addFromCategoryBtn.setDisable(true);

        burgersBtn.setOnAction(e -> displayCategoryItems(categoryResultsListView, "Burgers", resultCountLabel));
        pizzasBtn.setOnAction(e -> displayCategoryItems(categoryResultsListView, "Pizzas", resultCountLabel));
        drinksBtn.setOnAction(e -> displayCategoryItems(categoryResultsListView, "Drinks", resultCountLabel));
        sidesBtn.setOnAction(e -> displayCategoryItems(categoryResultsListView, "Sides", resultCountLabel));
        showAllBtn.setOnAction(e -> {
            List<MenuItem> allItems = menuCatalog.getAllItems();
            displaySearchResults(categoryResultsListView, allItems, resultCountLabel);
        });
        
        categoryResultsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            addFromCategoryBtn.setDisable(newVal == null);
        });
        
        addFromCategoryBtn.setOnAction(e -> {
            String selected = categoryResultsListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String itemName = selected.split(" \\| \\$")[0].trim();
                MenuItem item = menuCatalog.getItemByName(itemName);
                if (item != null) {
                    OrderedItem orderedItem = new OrderedItem(item, 1);
                    if (isAddOnsApplicable(item)) {
                        showAddOnsDialog(orderedItem);
                    } else {
                        addToCart(orderedItem);
                    }
                }
            }
        });
        
        categoryResultsListView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                addFromCategoryBtn.fire();
            }
        });

        categorySection.getChildren().addAll(categoryBox, categoryResultsListView, resultCountLabel, addFromCategoryBtn);

        layout.getChildren().addAll(title, autocompleteSection, categorySection);
        
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background: " + PRIMARY_COLOR + ";");
        
        tab.setContent(scrollPane);
        return tab;
    }

    private void displayCategoryItems(ListView<String> listView, String category, Label countLabel) {
        List<MenuItem> items = menuCatalog.getItemsByCategory(category);
        displaySearchResults(listView, items, countLabel);
    }

    private void displaySearchResults(ListView<String> listView, List<MenuItem> items, Label countLabel) {
        listView.getItems().clear();
        for (MenuItem item : items) {
            listView.getItems().add(String.format("%-30s | $%.2f", item.getName(), item.getPrice()));
        }
        countLabel.setText("Items: " + items.size());
    }

    // ===================== ORDER HISTORY TAB =====================
    
    private Tab createOrderHistoryTab() {
        Tab tab = new Tab("Order History");
        tab.setClosable(false);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label title = new Label("Order History");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        VBox controlsSection = createSection("Controls");
        
        HBox sortBox = new HBox(8);
        sortBox.setAlignment(Pos.CENTER_LEFT);
        Label sortLabel = createFieldLabel("Sort by:");
        Button sortByDateDesc = createStyledButton("Newest", ACCENT_COLOR);
        Button sortByDateAsc = createStyledButton("Oldest", CARD_BG);
        Button sortByTotalDesc = createStyledButton("Highest $", CARD_BG);
        Button sortByTotalAsc = createStyledButton("Lowest $", CARD_BG);
        Button sortByName = createStyledButton("Name", CARD_BG);
        Button refreshBtn = createStyledButton("Refresh", SUCCESS_COLOR);
        sortBox.getChildren().addAll(sortLabel, sortByDateDesc, sortByDateAsc, sortByTotalDesc, sortByTotalAsc, sortByName, refreshBtn);
        
        controlsSection.getChildren().add(sortBox);

        VBox tableSection = createSection("Orders");
        
        TableView<DatabaseManager.OrderRecord> ordersTable = new TableView<>();
        ordersTable.setPrefHeight(350);
        ordersTable.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 10;");
        setupOrdersTableColumns(ordersTable);

        tableSection.getChildren().add(ordersTable);

        HBox statsBox = new HBox(30);
        statsBox.setPadding(new Insets(12));
        statsBox.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 10;");
        Label totalOrdersLabel = new Label("Total Orders: 0");
        Label totalRevenueLabel = new Label("Total Revenue: $0.00");
        Label avgOrderLabel = new Label("Average Order: $0.00");
        totalOrdersLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        totalRevenueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        avgOrderLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        totalOrdersLabel.setTextFill(Color.WHITE);
        totalRevenueLabel.setTextFill(Color.web(SUCCESS_COLOR));
        avgOrderLabel.setTextFill(Color.web(TEXT_MUTED));
        statsBox.getChildren().addAll(totalOrdersLabel, totalRevenueLabel, avgOrderLabel);

        loadOrdersFromDb(ordersTable, "date_desc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel);

        sortByDateDesc.setOnAction(e -> loadOrdersFromDb(ordersTable, "date_desc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));
        sortByDateAsc.setOnAction(e -> loadOrdersFromDb(ordersTable, "date_asc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));
        sortByTotalDesc.setOnAction(e -> loadOrdersFromDb(ordersTable, "total_desc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));
        sortByTotalAsc.setOnAction(e -> loadOrdersFromDb(ordersTable, "total_asc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));
        sortByName.setOnAction(e -> loadOrdersFromDb(ordersTable, "name", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));
        refreshBtn.setOnAction(e -> loadOrdersFromDb(ordersTable, "date_desc", totalOrdersLabel, totalRevenueLabel, avgOrderLabel));

        layout.getChildren().addAll(title, controlsSection, tableSection, statsBox);
        
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background: " + PRIMARY_COLOR + ";");
        
        tab.setContent(scrollPane);
        return tab;
    }

    private void setupOrdersTableColumns(TableView<DatabaseManager.OrderRecord> table) {
        TableColumn<DatabaseManager.OrderRecord, String> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(data -> {
            String id = data.getValue().orderId;
            return new javafx.beans.property.SimpleStringProperty(id.length() > 8 ? id.substring(0, 8) + "..." : id);
        });
        orderIdCol.setPrefWidth(90);

        TableColumn<DatabaseManager.OrderRecord, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
            data.getValue().customerName != null ? data.getValue().customerName : "Guest"));
        customerCol.setPrefWidth(120);

        TableColumn<DatabaseManager.OrderRecord, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().orderType));
        typeCol.setPrefWidth(90);

        TableColumn<DatabaseManager.OrderRecord, String> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty("$" + String.format("%.2f", data.getValue().total)));
        totalCol.setPrefWidth(80);

        TableColumn<DatabaseManager.OrderRecord, String> paymentCol = new TableColumn<>("Payment");
        paymentCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().paymentMethod));
        paymentCol.setPrefWidth(100);

        TableColumn<DatabaseManager.OrderRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().createdAt));
        dateCol.setPrefWidth(150);

        table.getColumns().addAll(orderIdCol, customerCol, typeCol, totalCol, paymentCol, dateCol);
    }

    private void loadOrdersFromDb(TableView<DatabaseManager.OrderRecord> table, String sortType, 
                                   Label totalOrdersLabel, Label totalRevenueLabel, Label avgOrderLabel) {
        try {
            List<DatabaseManager.OrderRecord> orders;
            switch (sortType) {
                case "date_asc": orders = dbManager.getOrdersSortedByDateAsc(100); break;
                case "total_desc": orders = dbManager.getOrdersSortedByTotalDesc(100); break;
                case "total_asc": orders = dbManager.getOrdersSortedByTotalAsc(100); break;
                case "name": orders = dbManager.getOrdersSortedByCustomerName(100); break;
                default: orders = dbManager.getOrdersSortedByDateDesc(100); break;
            }
            table.getItems().clear();
            table.getItems().addAll(orders);
            
            totalOrdersLabel.setText("Total Orders: " + dbManager.getOrderCount());
            totalRevenueLabel.setText(String.format("Total Revenue: $%.2f", dbManager.getTotalRevenue()));
            avgOrderLabel.setText(String.format("Average Order: $%.2f", dbManager.getAverageOrderValue()));
        } catch (SQLException e) {
            showAlert("Error", "Failed to load orders: " + e.getMessage());
        }
    }

    // ===================== NEW ORDER TAB =====================

    private Tab createNewOrderTab() {
        Tab tab = new Tab("New Order");
        tab.setClosable(false);

        HBox layout = new HBox(15);
        layout.setPadding(new Insets(15));
        layout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createRightPanel();

        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        layout.getChildren().addAll(leftPanel, rightPanel);
        tab.setContent(layout);
        return tab;
    }

    private VBox createLeftPanel() {
        VBox panel = new VBox(15);
        panel.setPrefWidth(500);
        panel.setPadding(new Insets(12));
        panel.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 12;");
        panel.setEffect(new DropShadow(8, Color.rgb(0, 0, 0, 0.3)));

        VBox customerSection = createSection("Customer Information");
        GridPane customerGrid = new GridPane();
        customerGrid.setHgap(12);
        customerGrid.setVgap(10);

        TextField nameField = createStyledTextField("Customer Name");
        TextField phoneField = createStyledTextField("Phone Number");
        TextField emailField = createStyledTextField("Email (optional)");
        TextField addressField = createStyledTextField("Address (optional)");

        customerGrid.add(createFieldLabel("Name:"), 0, 0);
        customerGrid.add(nameField, 1, 0);
        customerGrid.add(createFieldLabel("Phone:"), 0, 1);
        customerGrid.add(phoneField, 1, 1);
        customerGrid.add(createFieldLabel("Email:"), 0, 2);
        customerGrid.add(emailField, 1, 2);
        customerGrid.add(createFieldLabel("Address:"), 0, 3);
        customerGrid.add(addressField, 1, 3);

        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(phoneField, Priority.ALWAYS);
        GridPane.setHgrow(emailField, Priority.ALWAYS);
        GridPane.setHgrow(addressField, Priority.ALWAYS);

        Button saveCustomerBtn = createStyledButton("Save Customer", SUCCESS_COLOR);
        saveCustomerBtn.setOnAction(e -> {
            if (nameField.getText().trim().isEmpty() || phoneField.getText().trim().isEmpty()) {
                showAlert("Error", "Name and Phone are required!");
                return;
            }
            currentCustomer = new Customer(nameField.getText().trim(), phoneField.getText().trim(), 
                emailField.getText().trim(), addressField.getText().trim());
            try {
                int id = dbManager.saveCustomer(currentCustomer);
                currentCustomer.setCustomerId(id);
                showAlert("Success", "Customer saved successfully!");
            } catch (SQLException ex) {
                showAlert("Error", "Failed to save customer: " + ex.getMessage());
            }
        });

        customerSection.getChildren().addAll(customerGrid, saveCustomerBtn);

        VBox orderTypeSection = createSection("Order Type");
        ComboBox<OrderType> orderTypeCombo = new ComboBox<>();
        orderTypeCombo.getItems().addAll(OrderType.values());
        orderTypeCombo.setValue(OrderType.DINE_IN);
        orderTypeCombo.setPrefWidth(180);
        orderTypeCombo.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 8;");
        orderTypeCombo.setOnAction(e -> {
            orderService = new OrderService(orderTypeCombo.getValue());
            orderService.registerObserver(new Kitchen("Main Kitchen"));
            orderService.registerObserver(new Waiter("Server"));
        });

        orderService = new OrderService(OrderType.DINE_IN);
        orderService.registerObserver(new Kitchen("Main Kitchen"));
        orderService.registerObserver(new Waiter("Server"));
        orderTypeSection.getChildren().add(orderTypeCombo);

        VBox menuSection = createSection("Menu Items");
        menuItemsContainer = new VBox(10);
        
        // Add ALL menu items - Burgers
        for (MenuItem item : menuCatalog.getItemsByCategory("Burgers")) {
            menuItemsContainer.getChildren().add(createMenuItemCard(item.getName(), item.getPrice(), "Burger"));
        }
        // Pizzas
        for (MenuItem item : menuCatalog.getItemsByCategory("Pizzas")) {
            menuItemsContainer.getChildren().add(createMenuItemCard(item.getName(), item.getPrice(), "Pizza"));
        }
        // Drinks
        for (MenuItem item : menuCatalog.getItemsByCategory("Drinks")) {
            menuItemsContainer.getChildren().add(createMenuItemCard(item.getName(), item.getPrice(), "Drink"));
        }
        // Sides
        for (MenuItem item : menuCatalog.getItemsByCategory("Sides")) {
            menuItemsContainer.getChildren().add(createMenuItemCard(item.getName(), item.getPrice(), "Side"));
        }

        ScrollPane menuScroll = new ScrollPane(menuItemsContainer);
        menuScroll.setFitToWidth(true);
        menuScroll.setPrefHeight(300);
        menuScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        menuSection.getChildren().add(menuScroll);

        panel.getChildren().addAll(customerSection, orderTypeSection, menuSection);
        return panel;
    }

    private HBox createMenuItemCard(String name, double price, String category) {
        HBox card = new HBox(10);
        card.setPadding(new Insets(10));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background-radius: 8;");
        card.setEffect(new DropShadow(4, Color.rgb(0, 0, 0, 0.2)));

        Label categoryLabel = new Label("[" + category + "]");
        categoryLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        categoryLabel.setTextFill(Color.web(ACCENT_COLOR));
        categoryLabel.setMinWidth(50);

        VBox info = new VBox(2);
        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        nameLabel.setTextFill(Color.WHITE);

        Label priceLabel = new Label("$" + String.format("%.2f", price));
        priceLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        priceLabel.setTextFill(Color.web(SUCCESS_COLOR));
        info.getChildren().addAll(nameLabel, priceLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Spinner<Integer> qtySpinner = new Spinner<>(1, 10, 1);
        qtySpinner.setPrefWidth(60);
        qtySpinner.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        Button addBtn = new Button("+ Add");
        addBtn.setStyle("-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: white; " +
            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12; -fx-cursor: hand;");
        addBtn.setOnAction(e -> {
            MenuItem item = menuCatalog.getItemByName(name);
            if (item != null) {
                OrderedItem orderedItem = new OrderedItem(item, qtySpinner.getValue());
                if (isAddOnsApplicable(item)) {
                    showAddOnsDialog(orderedItem);
                } else {
                    addToCart(orderedItem);
                }
            }
        });

        card.getChildren().addAll(categoryLabel, info, spacer, qtySpinner, addBtn);
        return card;
    }

    private void showAddOnsDialog(OrderedItem orderedItem) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Customize Your Order");
        dialog.setHeaderText("Select add-ons for: " + orderedItem.getItem().getName());

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");
        dialogPane.setPrefWidth(350);

        VBox content = new VBox(12);
        content.setPadding(new Insets(15));
        content.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");

        Label headerLabel = new Label("Available Add-ons");
        headerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        headerLabel.setTextFill(Color.WHITE);

        CheckBox italianCheck = createStyledCheckBox("Italian Style (+$2.0)");
        CheckBox easternCheck = createStyledCheckBox("Eastern Style (+$5.5)");
        CheckBox classicCheck = createStyledCheckBox("Classic Style (+$3.0)");
        CheckBox cheeseCheck = createStyledCheckBox("Extra Cheese (+$1.5)");
        CheckBox garlicCheck = createStyledCheckBox("Garlic Sauce (+$1.5)");

        content.getChildren().addAll(headerLabel, italianCheck, easternCheck, classicCheck, cheeseCheck, garlicCheck);
        dialogPane.setContent(content);
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                MenuItem item = orderedItem.getItem();
                if (italianCheck.isSelected()) orderedItem.addAddOn(new ItalianStyle(item));
                if (easternCheck.isSelected()) orderedItem.addAddOn(new EasternStyle(item));
                if (classicCheck.isSelected()) orderedItem.addAddOn(new ClassicStyle(item));
                if (cheeseCheck.isSelected()) orderedItem.addAddOn(new ExtraCheese(item));
                if (garlicCheck.isSelected()) orderedItem.addAddOn(new GarlicSauce(item));
                addToCart(orderedItem);
            }
        });
    }

    private CheckBox createStyledCheckBox(String text) {
        CheckBox cb = new CheckBox(text);
        cb.setFont(Font.font("Segoe UI", 13));
        cb.setTextFill(Color.WHITE);
        return cb;
    }

    private void addToCart(OrderedItem item) {
        cartItems.add(item);
        orderService.addItem(item);
        updateCart();
        showAlert("Success", "Item added to cart!");
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPrefWidth(450);
        panel.setPadding(new Insets(12));
        panel.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 12;");
        panel.setEffect(new DropShadow(8, Color.rgb(0, 0, 0, 0.3)));

        VBox cartSection = createSection("Shopping Cart");
        cartListView = new ListView<>();
        cartListView.setPrefHeight(180);
        cartListView.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background-radius: 8;");

        Button clearCartBtn = createStyledButton("Clear Cart", ACCENT_COLOR);
        clearCartBtn.setOnAction(e -> {
            cartItems.clear();
            orderService = new OrderService(orderService.getOrder().getOrderType());
            orderService.registerObserver(new Kitchen("Main Kitchen"));
            orderService.registerObserver(new Waiter("Server"));
            updateCart();
        });
        cartSection.getChildren().addAll(cartListView, clearCartBtn);

        VBox pricingSection = createSection("Order Total");
        subtotalLabel = new Label("Subtotal: $0.00");
        subtotalLabel.setFont(Font.font("Segoe UI", 13));
        subtotalLabel.setTextFill(Color.web(TEXT_MUTED));

        discountLabel = new Label("Discount: -$0.00");
        discountLabel.setFont(Font.font("Segoe UI", 13));
        discountLabel.setTextFill(Color.web(ACCENT_COLOR));

        Separator priceSeparator = new Separator();
        priceSeparator.setStyle("-fx-background-color: " + TEXT_MUTED + ";");

        totalLabel = new Label("Total: $0.00");
        totalLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        totalLabel.setTextFill(Color.web(SUCCESS_COLOR));
        pricingSection.getChildren().addAll(subtotalLabel, discountLabel, priceSeparator, totalLabel);

        VBox discountSection = createSection("Discount");
        discountCombo = new ComboBox<>();
        discountCombo.getItems().addAll("No Discount", "Flat $5", "10% Off", "Member 15%");
        discountCombo.setValue("No Discount");
        discountCombo.setPrefWidth(180);
        discountCombo.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 8;");
        discountCombo.setOnAction(e -> {
            switch (discountCombo.getValue()) {
                case "No Discount": orderService.setDiscountStrategy(new NoDiscount()); break;
                case "Flat $5": orderService.setDiscountStrategy(new FlatDiscount(5)); break;
                case "10% Off": orderService.setDiscountStrategy(new PercentageDiscount(10)); break;
                case "Member 15%": orderService.setDiscountStrategy(new MemberDiscount()); break;
            }
            updateCart();
        });
        discountSection.getChildren().add(discountCombo);

        VBox paymentSection = createSection("Payment Method");
        paymentCombo = new ComboBox<>();
        paymentCombo.getItems().addAll("Cash", "Credit Card", "Debit Card", "PayPal", "Apple Pay", "Google Pay");
        paymentCombo.setValue("Cash");
        paymentCombo.setPrefWidth(180);
        paymentCombo.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 8;");
        paymentSection.getChildren().add(paymentCombo);

        Button placeOrderBtn = createStyledButton("Place Order", SUCCESS_COLOR);
        placeOrderBtn.setPrefWidth(Double.MAX_VALUE);
        placeOrderBtn.setOnAction(e -> {
            if (cartItems.isEmpty()) {
                showAlert("Error", "Cart is empty!");
                return;
            }
            switch (paymentCombo.getValue()) {
                case "Cash": orderService.setPaymentStrategy(new CashPayment()); break;
                case "Credit Card": orderService.setPaymentStrategy(new CreditCardPayment()); break;
                case "Debit Card": orderService.setPaymentStrategy(new DebitCardPayment()); break;
                case "PayPal": orderService.setPaymentStrategy(new DigitalWalletPayment(DigitalPaymentType.PAYPAL)); break;
                case "Apple Pay": orderService.setPaymentStrategy(new DigitalWalletPayment(DigitalPaymentType.APPLE_PAY)); break;
                case "Google Pay": orderService.setPaymentStrategy(new DigitalWalletPayment(DigitalPaymentType.GOOGLE_PAY)); break;
            }

            double total = 0;
            List<String> orderedItemNames = new ArrayList<>();
            for (OrderedItem item : cartItems) {
                total += item.calculateTotal();
                orderedItemNames.add(item.getItem().getName() + " x" + item.getQuantity());
            }

            String customerName = currentCustomer != null ? currentCustomer.getName() : "Guest";
            String orderType = orderService.getOrder().getOrderType().toString();
            historyManager.createOrder(customerName, orderType, total, paymentCombo.getValue(), orderedItemNames);

            orderService.processPayment();
            orderService.placeOrder();
            
            showAlert("Success", "Order placed successfully!\nTotal: $" + String.format("%.2f", total));
            
            cartItems.clear();
            orderService = new OrderService(orderService.getOrder().getOrderType());
            orderService.registerObserver(new Kitchen("Main Kitchen"));
            orderService.registerObserver(new Waiter("Server"));
            updateCart();
        });

        panel.getChildren().addAll(cartSection, pricingSection, discountSection, paymentSection, placeOrderBtn);
        return panel;
    }

    private void updateCart() {
        cartListView.getItems().clear();
        double subtotal = 0;
        for (OrderedItem item : cartItems) {
            double itemTotal = item.calculateTotal();
            subtotal += itemTotal;
            cartListView.getItems().add(String.format("%s x%d - $%.2f", item.getItem().getName(), item.getQuantity(), itemTotal));
        }
        subtotalLabel.setText(String.format("Subtotal: $%.2f", subtotal));
        double discount = subtotal - orderService.calculateFinalTotal();
        if (discount < 0) discount = 0;
        discountLabel.setText(String.format("Discount: -$%.2f", discount));
        totalLabel.setText(String.format("Total: $%.2f", subtotal - discount));
    }

    // ===================== CUSTOMER LIST TAB =====================

    private Tab createCustomerListTab() {
        Tab tab = new Tab("Customers");
        tab.setClosable(false);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");

        Label title = new Label("Customer Directory");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        HBox searchBox = new HBox(12);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(10));
        searchBox.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 10;");

        TextField searchField = createStyledTextField("Search by name or phone...");
        searchField.setPrefWidth(300);
        Button searchBtn = createStyledButton("Search", ACCENT_COLOR);
        Button showAllBtn = createStyledButton("Show All", CARD_BG);
        searchBox.getChildren().addAll(searchField, searchBtn, showAllBtn);

        TableView<Customer> customerTable = new TableView<>();
        customerTable.setStyle("-fx-background-color: " + SECONDARY_COLOR + "; -fx-background-radius: 10;");
        customerTable.setPrefHeight(400);

        TableColumn<Customer, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getCustomerId())));
        idCol.setPrefWidth(50);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        nameCol.setPrefWidth(150);

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getPhone()));
        phoneCol.setPrefWidth(120);

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getEmail() != null ? data.getValue().getEmail() : "N/A"));
        emailCol.setPrefWidth(180);

        TableColumn<Customer, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getAddress() != null ? data.getValue().getAddress() : "N/A"));
        addressCol.setPrefWidth(220);

        customerTable.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, addressCol);
        loadAllCustomers(customerTable);

        searchBtn.setOnAction(e -> {
            String searchTerm = searchField.getText().trim();
            if (!searchTerm.isEmpty()) searchCustomers(customerTable, searchTerm);
        });
        showAllBtn.setOnAction(e -> { searchField.clear(); loadAllCustomers(customerTable); });
        searchField.setOnAction(e -> searchBtn.fire());

        Label countLabel = new Label("Total Customers: 0");
        countLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        countLabel.setTextFill(Color.web(TEXT_MUTED));
        customerTable.getItems().addListener((javafx.collections.ListChangeListener.Change<? extends Customer> c) -> 
            countLabel.setText("Total Customers: " + customerTable.getItems().size()));

        VBox.setVgrow(customerTable, Priority.ALWAYS);
        layout.getChildren().addAll(title, searchBox, customerTable, countLabel);
        
        ScrollPane scrollPane = new ScrollPane(layout);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-background: " + PRIMARY_COLOR + ";");
        
        tab.setContent(scrollPane);
        return tab;
    }

    private void loadAllCustomers(TableView<Customer> table) {
        try {
            table.getItems().clear();
            table.getItems().addAll(dbManager.getAllCustomers());
        } catch (SQLException e) {
            showAlert("Error", "Failed to load customers: " + e.getMessage());
        }
    }

    private void searchCustomers(TableView<Customer> table, String searchTerm) {
        try {
            List<Customer> customers = dbManager.searchCustomers(searchTerm);
            table.getItems().clear();
            table.getItems().addAll(customers);
            if (customers.isEmpty()) showAlert("Info", "No customers found matching: " + searchTerm);
        } catch (SQLException e) {
            showAlert("Error", "Failed to search customers: " + e.getMessage());
        }
    }

    // ===================== HELPER METHODS =====================

    /**
     * Check if add-ons are applicable for this menu item.
     * Add-ons are only available for Burgers and Pizzas.
     */
    private boolean isAddOnsApplicable(MenuItem item) {
        String itemName = item.getName().toLowerCase();
        return itemName.contains("burger") || itemName.contains("pizza");
    }

    private VBox createSection(String title) {
        VBox section = new VBox(10);
        section.setPadding(new Insets(12));
        section.setStyle("-fx-background-color: " + CARD_BG + "; -fx-background-radius: 10;");
        Label sectionTitle = new Label(title);
        sectionTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        sectionTitle.setTextFill(Color.WHITE);
        section.getChildren().add(sectionTitle);
        return section;
    }

    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: " + TEXT_LIGHT + "; " +
            "-fx-prompt-text-fill: " + TEXT_MUTED + "; -fx-background-radius: 6; -fx-border-radius: 6; " +
            "-fx-border-color: " + CARD_BG + "; -fx-padding: 8;");
        return field;
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Segoe UI", 12));
        label.setTextFill(Color.web(TEXT_MUTED));
        return label;
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 12px; " +
            "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 16; -fx-cursor: hand;");
        btn.setEffect(new DropShadow(4, Color.rgb(0, 0, 0, 0.3)));
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", 20%); -fx-text-fill: white; " +
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 16; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 16; -fx-cursor: hand;"));
        return btn;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");
        if (dialogPane.lookup(".content.label") != null) {
            dialogPane.lookup(".content.label").setStyle("-fx-text-fill: " + TEXT_LIGHT + ";");
        }
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
