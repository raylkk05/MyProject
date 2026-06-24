import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class StockManagementGUI extends Application {

    // ===== Theme Colors =====
    private static final String APP_BG       = "#EEF1F8";
    private static final String NAV_BG       = "#6D79E2";
    private static final String SIDEBAR_BG   = "#FBFCFF";
    private static final String CARD_BG      = "#FFFFFF";
    private static final String CARD_INNER   = "#F9FAFE";
    private static final String BORDER       = "#E4E8F2";
    private static final String TEXT         = "#313A50";
    private static final String MUTED        = "#778095";
    private static final String ACCENT       = "#7B84E7";
    private static final String DANGER       = "#AA2828";
    private static final String DANGER_HOVER = "#8C1919";

    // ===== State =====
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private UserInfo currentUser;

    // ===== UI Labels =====
    private final Label timeLabel         = new Label();
    private final Label userLabel         = new Label("Account: -");
    private final Label userIdLabel       = new Label("ID: -");
    private final Label productCountLabel = new Label("0 products");
    private final Label statusLabel       = new Label("System ready");
    private final TextArea detailArea     = new TextArea();
    private final TableView<Product> productTable = new TableView<>();

    // =================================================================
    //  START
    // =================================================================
    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + APP_BG + ";");
        root.setTop(createTopNav());
        root.setCenter(createBody());

        Scene scene = new Scene(root, 1360, 780);
        stage.setTitle("Stock Management System");
        stage.setScene(scene);
        stage.show();

        setupTable();
        installTableEvents();
        installClearSelectionHandler(root);
        startClock();

        Platform.runLater(() -> {
            showStartupDialog(stage);
            refreshTable();
        });
    }

    // =================================================================
    //  TOP NAV
    // =================================================================
    private Node createTopNav() {
        BorderPane top = new BorderPane();
        top.setPadding(new Insets(10, 16, 10, 16));
        top.setStyle("-fx-background-color: " + NAV_BG + ";");

        VBox brandWrap = new VBox(2);
        Label title = new Label("Stock Management System");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("Arial", 16));
        title.setStyle("-fx-font-weight: bold;");
        Label subtitle = new Label("Inventory Dashboard");
        subtitle.setTextFill(Color.web("#EAEFFF"));
        subtitle.setFont(Font.font("Arial", 11));
        brandWrap.getChildren().addAll(title, subtitle);

        HBox right = new HBox(12);
        right.setAlignment(Pos.CENTER_RIGHT);
        timeLabel.setTextFill(Color.WHITE);
        timeLabel.setFont(Font.font("Arial", 12));
        Label accountTag = new Label("Account");
        accountTag.setTextFill(Color.WHITE);
        accountTag.setStyle(
            "-fx-background-color: #919AF1;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 6 10 6 10;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );
        right.getChildren().addAll(timeLabel, accountTag);

        top.setLeft(brandWrap);
        top.setRight(right);
        return top;
    }

    // =================================================================
    //  BODY
    // =================================================================
    private Node createBody() {
        BorderPane body = new BorderPane();
        body.setPadding(new Insets(16));
        body.setStyle("-fx-background-color: " + APP_BG + ";");
        body.setLeft(createSidebar());

        VBox main = new VBox(16);
        main.getChildren().addAll(createHeaderStatsCard(), createMainContent());
        BorderPane.setMargin(main, new Insets(0, 0, 0, 16));
        body.setCenter(main);
        return body;
    }

    // =================================================================
    //  SIDEBAR — menu options 1-4 + 0 (Exit), matching the guideline
    // =================================================================
    private Node createSidebar() {
        VBox side = new VBox();
        side.setPrefWidth(220);
        side.setPadding(new Insets(18, 16, 18, 16));
        side.setSpacing(8);
        side.setStyle(
            "-fx-background-color: " + SIDEBAR_BG + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        // Section heading
        Label sectionTitle = new Label("Menu");
        sectionTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label sectionSub = new Label("Select an action");
        sectionSub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        VBox header = new VBox(2, sectionTitle, sectionSub);

        // Menu buttons — exactly matching guideline options 1-4
        Button btn1 = sideButton("1.  View Products");
        Button btn2 = sideButton("2.  Add Stock");
        Button btn3 = sideButton("3.  Deduct Stock");
        Button btn4 = sideButton("4.  Discontinue Product");

        btn1.setOnAction(e -> viewProducts());
        btn2.setOnAction(e -> addStockDialog());
        btn3.setOnAction(e -> deductStockDialog());
        btn4.setOnAction(e -> discontinueProductDialog());

        // Account info card
        VBox accountCard = new VBox(6);
        accountCard.setPadding(new Insets(12));
        accountCard.setStyle(
            "-fx-background-color: " + CARD_INNER + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );
        Label accountTitle = new Label("Current User");
        accountTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        userLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT + ";");
        userIdLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        accountCard.getChildren().addAll(accountTitle, userLabel, userIdLabel);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Option 0 — Exit
        Button exitBtn = dangerButton("0.  Exit");
        exitBtn.setOnAction(e -> exitSystem());

        side.getChildren().addAll(
            header, createGap(8),
            btn1, btn2, btn3, btn4,
            spacer, accountCard, exitBtn
        );
        return side;
    }

    // =================================================================
    //  HEADER STATS CARD
    // =================================================================
    private Node createHeaderStatsCard() {
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setStyle(
            "-fx-background-color: " + CARD_BG + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        VBox left = new VBox(6);
        Label big = new Label("Inventory Stock");
        big.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label members = new Label(
            "Members: Leow Wei Ru  |  Raymond Lor Kim Kee  |  Tan Wei Yew  |  Tang Shi Yan");
        members.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        left.getChildren().addAll(big, members);

        HBox right = new HBox(10);
        right.getChildren().addAll(
            statBox("Products", productCountLabel),
            statBox("Status",   statusLabel)
        );

        card.setLeft(left);
        card.setRight(right);
        return card;
    }

    // =================================================================
    //  MAIN CONTENT — table + detail panel
    // =================================================================
    private Node createMainContent() {
        HBox content = new HBox(16);
        VBox tableCard   = createTableCard();
        VBox detailsCard = createDetailsCard();
        HBox.setHgrow(tableCard, Priority.ALWAYS);
        content.getChildren().addAll(tableCard, detailsCard);
        return content;
    }

    private VBox createTableCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(16));
        card.setStyle(
            "-fx-background-color: " + CARD_BG + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        BorderPane header = new BorderPane();
        VBox left = new VBox(3);
        Label title = new Label("Inventory Table");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label sub = new Label("Select a row to preview details — double-click for full view");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");
        left.getChildren().addAll(title, sub);

        // Add Product button in table header — guideline: user can add products
        Button addProductBtn = actionButton("Add Product");
        addProductBtn.setOnAction(e -> addProductDialog());

        header.setLeft(left);
        header.setRight(addProductBtn);

        productTable.setItems(productList);
        productTable.setPrefHeight(480);
        VBox.setVgrow(productTable, Priority.ALWAYS);

        card.getChildren().addAll(header, productTable);
        return card;
    }

    private VBox createDetailsCard() {
        VBox card = new VBox(10);
        card.setPrefWidth(320);
        card.setPadding(new Insets(16));
        card.setStyle(
            "-fx-background-color: " + CARD_BG + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        Label title = new Label("Product Preview");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label sub = new Label("Click a row to preview details");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED + ";");

        detailArea.setEditable(false);
        detailArea.setWrapText(true);
        detailArea.setText("No product selected.\n\nSelect a row from the table to view its details.");
        detailArea.setStyle(
            "-fx-control-inner-background: " + CARD_INNER + ";" +
            "-fx-font-family: monospace;" +
            "-fx-font-size: 12px;"
        );
        VBox.setVgrow(detailArea, Priority.ALWAYS);

        Button open = actionButton("View Full Detail");
        open.setOnAction(e -> viewSelectedProductDialog());
        HBox bottom = new HBox(open);
        bottom.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(title, sub, detailArea, bottom);
        return card;
    }

    // =================================================================
    //  TABLE SETUP
    // =================================================================
    private void setupTable() {
        // Index column — matches guideline "index value of products array"
        TableColumn<Product, Integer> indexCol = new TableColumn<>("Index");
        indexCol.setCellValueFactory(cell ->
            new ReadOnlyObjectWrapper<>(productList.indexOf(cell.getValue())));

        TableColumn<Product, Integer> codeCol = new TableColumn<>("Item No.");
        codeCol.setCellValueFactory(cell ->
            new ReadOnlyObjectWrapper<>(cell.getValue().getItemNum()));

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getName()));

        TableColumn<Product, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(resolveTypeName(cell.getValue())));

        TableColumn<Product, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(cell ->
            new ReadOnlyObjectWrapper<>(cell.getValue().getQuantity()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Price (RM)");
        priceCol.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(String.format("%.2f", cell.getValue().getPrice())));

        TableColumn<Product, String> invCol = new TableColumn<>("Inv. Value (RM)");
        invCol.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(String.format("%.2f", cell.getValue().getInventoryValue())));

        TableColumn<Product, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell ->
            new ReadOnlyStringWrapper(cell.getValue().getStatus() ? "Active" : "Discontinued"));

        // Colour discontinued rows light red
        productTable.setRowFactory(tv -> new TableRow<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (!item.getStatus()) {
                    setStyle("-fx-background-color: #FDECEA;");
                } else {
                    setStyle("");
                }
            }
        });

        productTable.getColumns().addAll(
            indexCol, codeCol, nameCol, typeCol, qtyCol, priceCol, invCol, statusCol);
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        productTable.setPlaceholder(new Label("No products yet. Click 'Add Product' to begin."));
        productTable.setItems(productList);
    }

    private void installTableEvents() {
        productTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> updateDetailPreview());

        productTable.setRowFactory(tv -> {
            TableRow<Product> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getButton() == MouseButton.PRIMARY
                        && event.getClickCount() == 2) {
                    viewSelectedProductDialog();
                }
            });
            return row;
        });
    }

    private String resolveTypeName(Product p) {
        if (p instanceof CustomProduct) {
            String type = ((CustomProduct) p).getProductType();
            if (type != null && !type.trim().isEmpty()) return type;
        }
        return p.getClass().getSimpleName();
    }

    // =================================================================
    //  CLOCK
    // =================================================================
    private void startClock() {
        Timeline timer = new Timeline(
            new KeyFrame(Duration.seconds(0), e ->
                timeLabel.setText(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))),
            new KeyFrame(Duration.seconds(1))
        );
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    // =================================================================
    //  LOGIN DIALOG
    //  Guideline: prompt user for full name, generate user ID
    // =================================================================
    private void showStartupDialog(Stage owner) {
        while (true) {
            TextInputDialog dialog = new TextInputDialog("");
            dialog.initOwner(owner);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Welcome");
            dialog.setHeaderText(
                "Welcome to the Stock Management System\n" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n\n" +
                "Group Members:\n" +
                "  1. Leow Wei Ru\n" +
                "  2. Raymond Lor Kim Kee\n" +
                "  3. Tan Wei Yew\n" +
                "  4. Tang Shi Yan"
            );
            dialog.setContentText("Please enter your full name:");

            Optional<String> result = dialog.showAndWait();

            if (!result.isPresent()) {
                Platform.exit();
                return;
            }

            String fullName = result.get().trim();

            if (fullName.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Name cannot be empty.");
                continue;
            }
            if (!fullName.matches("[a-zA-Z ]+")) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                    "Invalid input! Name can only contain letters and spaces.");
                continue;
            }

            currentUser = new UserInfo(fullName);
            userLabel.setText("Account: " + currentUser.getName());
            userIdLabel.setText("ID: " + currentUser.getUserID());
            statusLabel.setText("Ready");
            break;
        }
    }

    // =================================================================
    //  ADD PRODUCT DIALOG
    //  Guideline: choose between Refrigerator (1) or TV (2) or Custom (3)
    //  Only 1 or 2 allowed per guideline — error shown otherwise
    // =================================================================
    private void addProductDialog() {
        // Step 1 — choose product type (guideline: 1=Refrigerator, 2=TV)
        Dialog<ButtonType> typeDlg = new Dialog<>();
        typeDlg.setTitle("Add New Product");
        typeDlg.setHeaderText("Select product type to add:");
        typeDlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ToggleGroup group = new ToggleGroup();
        RadioButton rb1 = new RadioButton("1.  Refrigerator");
        RadioButton rb2 = new RadioButton("2.  TV");
        RadioButton rb3 = new RadioButton("3.  Custom Product");
        rb1.setToggleGroup(group); rb1.setSelected(true);
        rb2.setToggleGroup(group);
        rb3.setToggleGroup(group);
        rb1.setFont(Font.font("Arial", 13));
        rb2.setFont(Font.font("Arial", 13));
        rb3.setFont(Font.font("Arial", 13));

        VBox typeBox = new VBox(10, rb1, rb2, rb3);
        typeBox.setPadding(new Insets(12));
        typeDlg.getDialogPane().setContent(typeBox);

        Optional<ButtonType> typeResult = typeDlg.showAndWait();
        if (!typeResult.isPresent() || typeResult.get() != ButtonType.OK) return;

        String selectedType;
        if (rb1.isSelected())      selectedType = "Refrigerator";
        else if (rb2.isSelected()) selectedType = "TV";
        else                       selectedType = "Custom Product";

        // Step 2 — common fields
        Dialog<ButtonType> commonDlg = new Dialog<>();
        commonDlg.setTitle("Add " + selectedType);
        commonDlg.setHeaderText("Enter basic product information:");
        commonDlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fCode  = new TextField(); fCode.setPromptText("e.g. 101");
        TextField fName  = new TextField(); fName.setPromptText("e.g. Samsung");
        TextField fQty   = new TextField(); fQty.setPromptText("e.g. 10");
        TextField fPrice = new TextField(); fPrice.setPromptText("e.g. 1299.99");

        GridPane g = createFormGrid();
        g.add(new Label("Item Number:"),  0, 0); g.add(fCode,  1, 0);
        g.add(new Label("Product Name:"), 0, 1); g.add(fName,  1, 1);
        g.add(new Label("Quantity:"),     0, 2); g.add(fQty,   1, 2);
        g.add(new Label("Price (RM):"),   0, 3); g.add(fPrice, 1, 3);
        commonDlg.getDialogPane().setContent(g);

        Optional<ButtonType> commonResult = commonDlg.showAndWait();
        if (!commonResult.isPresent() || commonResult.get() != ButtonType.OK) return;

        // Validate — empty check BEFORE parseInt
        String codeText  = fCode.getText().trim();
        String name      = fName.getText().trim();
        String qtyText   = fQty.getText().trim();
        String priceText = fPrice.getText().trim();

        if (codeText.isEmpty() || name.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please fill in all fields.");
            return;
        }

        int itemNum; int qty; double price;
        try {
            itemNum = Integer.parseInt(codeText);
            qty     = Integer.parseInt(qtyText);
            price   = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error",
                "Item number and quantity must be whole numbers. Price must be a number.");
            return;
        }

        if (itemNum < 0 || qty < 0 || price < 0) {
            showAlert(Alert.AlertType.ERROR, "Input Error",
                "Item number, quantity and price cannot be negative.");
            return;
        }

        // Duplicate item number check
        for (Product p : productList) {
            if (p.getItemNum() == itemNum) {
                showAlert(Alert.AlertType.ERROR, "Duplicate Item Number",
                    "Item number " + itemNum + " already exists. Please use a different number.");
                return;
            }
        }

        // Step 3 — type-specific fields
        Product newProduct = createProduct(selectedType, itemNum, name, qty, price);
        if (newProduct == null) return;

        productList.add(newProduct);
        productTable.refresh();
        selectProduct(newProduct);
        productCountLabel.setText(productList.size() + " products");
        statusLabel.setText("Product added");
        showAlert(Alert.AlertType.INFORMATION, "Success",
            selectedType + " '" + name + "' added successfully!");
    }

    // =================================================================
    //  CREATE PRODUCT — type-specific input
    //  Guideline order:
    //    Refrigerator: name > door design > color > capacity > qty > price > item no
    //    TV: name > screen type > resolution > display size > qty > price > item no
    // =================================================================
    private Product createProduct(String selectedType, int itemNum, String name,
                                  int quantity, double price) {
        if ("Refrigerator".equals(selectedType)) {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Refrigerator Details");
            dialog.setHeaderText("Enter Refrigerator-specific details:");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField fDoor  = new TextField(); fDoor.setPromptText("e.g. French Door");
            TextField fColor = new TextField(); fColor.setPromptText("e.g. Silver");
            TextField fCap   = new TextField(); fCap.setPromptText("e.g. 450.0");

            GridPane grid = createFormGrid();
            grid.add(new Label("Door Design:"),       0, 0); grid.add(fDoor,  1, 0);
            grid.add(new Label("Color:"),             0, 1); grid.add(fColor, 1, 1);
            grid.add(new Label("Capacity (Litres):"), 0, 2); grid.add(fCap,   1, 2);
            dialog.getDialogPane().setContent(grid);

            Optional<ButtonType> result = dialog.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK) return null;

            if (fDoor.getText().trim().isEmpty() || fColor.getText().trim().isEmpty()
                    || fCap.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please fill in all fields.");
                return null;
            }

            try {
                double cap = Double.parseDouble(fCap.getText().trim());
                return new Refrigerator(itemNum, name,
                    fDoor.getText().trim(), fColor.getText().trim(), cap, quantity, price);
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Capacity must be a valid number.");
                return null;
            }
        }

        if ("TV".equals(selectedType)) {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("TV Details");
            dialog.setHeaderText("Enter TV-specific details:");
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField fScreen = new TextField(); fScreen.setPromptText("e.g. OLED");
            TextField fRes    = new TextField(); fRes.setPromptText("e.g. 4K UHD");
            TextField fSize   = new TextField(); fSize.setPromptText("e.g. 55 inch");

            GridPane grid = createFormGrid();
            grid.add(new Label("Screen Type:"),  0, 0); grid.add(fScreen, 1, 0);
            grid.add(new Label("Resolution:"),   0, 1); grid.add(fRes,    1, 1);
            grid.add(new Label("Display Size:"), 0, 2); grid.add(fSize,   1, 2);
            dialog.getDialogPane().setContent(grid);

            Optional<ButtonType> result = dialog.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK) return null;

            if (fScreen.getText().trim().isEmpty() || fRes.getText().trim().isEmpty()
                    || fSize.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Please fill in all fields.");
                return null;
            }

            return new TV(itemNum, name, quantity, price,
                fScreen.getText().trim(), fRes.getText().trim(), fSize.getText().trim());
        }

        // Custom Product
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Custom Product Details");
        dialog.setHeaderText("Enter custom product details:");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField fProdType  = new TextField(); fProdType.setPromptText("e.g. Air Conditioner");
        TextField fAttrCount = new TextField(); fAttrCount.setPromptText("e.g. 2");

        GridPane grid = createFormGrid();
        grid.add(new Label("Product Type Label:"),   0, 0); grid.add(fProdType,  1, 0);
        grid.add(new Label("Number of Attributes:"), 0, 1); grid.add(fAttrCount, 1, 1);
        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) return null;

        int count;
        try {
            count = Integer.parseInt(fAttrCount.getText().trim());
            if (count < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error",
                "Number of attributes must be a valid non-negative integer.");
            return null;
        }

        String[] attrNames  = new String[count];
        String[] attrValues = new String[count];

        for (int i = 0; i < count; i++) {
            Dialog<ButtonType> aDlg = new Dialog<>();
            aDlg.setTitle("Attribute " + (i + 1));
            aDlg.setHeaderText("Enter attribute " + (i + 1) + " details:");
            aDlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            TextField fAName = new TextField();
            TextField fAVal  = new TextField();
            GridPane ag = createFormGrid();
            ag.add(new Label("Attribute Name:"),  0, 0); ag.add(fAName, 1, 0);
            ag.add(new Label("Attribute Value:"), 0, 1); ag.add(fAVal,  1, 1);
            aDlg.getDialogPane().setContent(ag);

            Optional<ButtonType> aResult = aDlg.showAndWait();
            if (!aResult.isPresent() || aResult.get() != ButtonType.OK) return null;

            attrNames[i]  = fAName.getText().trim();
            attrValues[i] = fAVal.getText().trim();
        }

        return new CustomProduct(itemNum, name, quantity, price,
            fProdType.getText().trim(), attrNames, attrValues);
    }

    // =================================================================
    //  MENU OPTION 1 — View Products
    //  Guideline: display index + name of each product
    // =================================================================
    private void viewProducts() {
        if (productList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "View Products", "No products in the system.");
            return;
        }
        statusLabel.setText("Viewing products");
        // Table already shows all products.
        // Show a summary dialog listing index + name (matches console guideline)
        StringBuilder sb = new StringBuilder();
        sb.append("Index  |  Item No.  |  Name  |  Status\n");
        sb.append("------------------------------------------\n");
        for (int i = 0; i < productList.size(); i++) {
            Product p = productList.get(i);
            sb.append(String.format("[%d]  %s  -  %s  (%s)%n",
                i, p.getItemNum(), p.getName(),
                p.getStatus() ? "Active" : "Discontinued"));
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("View Products");
        alert.setHeaderText("All Products in System");
        TextArea area = new TextArea(sb.toString());
        area.setEditable(false);
        area.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");
        area.setPrefSize(450, 300);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    // =================================================================
    //  MENU OPTION 2 — Add Stock
    //  Guideline: display product list by index, user picks index,
    //             enter quantity >= 0, update stock
    // =================================================================
    private void addStockDialog() {
        if (productList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Add Stock", "No products in the system.");
            return;
        }

        // Show product list and let user pick by index
        int index = pickProductByIndex("Add Stock",
            "Select the index of the product to add stock to:");
        if (index < 0) return;

        Product selected = productList.get(index);

        if (!selected.getStatus()) {
            showAlert(Alert.AlertType.WARNING, "Not Allowed",
                "Cannot add stock to a discontinued product.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Stock");
        dialog.setHeaderText(
            "Product: " + selected.getName() +
            "\nCurrent Quantity: " + selected.getQuantity());
        dialog.setContentText("Enter quantity to add (0 or above):");

        Optional<String> result = dialog.showAndWait();
        if (!result.isPresent()) return;

        try {
            int qty = Integer.parseInt(result.get().trim());
            if (qty < 0) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                    "Quantity must be 0 or greater.");
                return;
            }
            selected.addStock(qty);
            refreshTable();
            selectProduct(selected);
            statusLabel.setText("Stock updated");
            showAlert(Alert.AlertType.INFORMATION, "Stock Updated",
                "Updated quantity for " + selected.getName() + ": " + selected.getQuantity());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter a valid whole number.");
        }
    }

    // =================================================================
    //  MENU OPTION 3 — Deduct Stock
    //  Guideline: value must be 0 or greater and not exceed current qty
    // =================================================================
    private void deductStockDialog() {
        if (productList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Deduct Stock", "No products in the system.");
            return;
        }

        int index = pickProductByIndex("Deduct Stock",
            "Select the index of the product to deduct stock from:");
        if (index < 0) return;

        Product selected = productList.get(index);

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Deduct Stock");
        dialog.setHeaderText(
            "Product: " + selected.getName() +
            "\nCurrent Quantity: " + selected.getQuantity());
        dialog.setContentText("Enter quantity to deduct:");

        Optional<String> result = dialog.showAndWait();
        if (!result.isPresent()) return;

        try {
            int qty = Integer.parseInt(result.get().trim());
            if (qty < 0) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                    "Value must be 0 or greater.");
                return;
            }
            if (qty > selected.getQuantity()) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                    "Cannot deduct " + qty + ". Only " + selected.getQuantity() + " in stock.");
                return;
            }
            selected.deductStock(qty);
            refreshTable();
            selectProduct(selected);
            statusLabel.setText("Stock deducted");
            showAlert(Alert.AlertType.INFORMATION, "Stock Updated",
                "Updated quantity for " + selected.getName() + ": " + selected.getQuantity());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please enter a valid whole number.");
        }
    }

    // =================================================================
    //  MENU OPTION 4 — Discontinue Product
    //  Guideline: set product status to false
    // =================================================================
    private void discontinueProductDialog() {
        if (productList.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Discontinue", "No products in the system.");
            return;
        }

        int index = pickProductByIndex("Discontinue Product",
            "Select the index of the product to discontinue:");
        if (index < 0) return;

        Product selected = productList.get(index);

        if (!selected.getStatus()) {
            showAlert(Alert.AlertType.INFORMATION, "Notice",
                selected.getName() + " is already discontinued.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Discontinue");
        confirm.setHeaderText("Discontinue '" + selected.getName() + "'?");
        confirm.setContentText("The product status will be set to Discontinued.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            selected.setStatus(false);
            refreshTable();
            selectProduct(selected);
            statusLabel.setText("Product discontinued");
            showAlert(Alert.AlertType.INFORMATION, "Done",
                selected.getName() + " is now Discontinued.");
        }
    }

    // =================================================================
    //  HELPER — Pick product by index
    //  Guideline: display index + name, user selects by index number
    // =================================================================
    private int pickProductByIndex(String title, String headerText) {
        // Build the product list string (index + name), same as console version
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < productList.size(); i++) {
            Product p = productList.get(i);
            sb.append("[").append(i).append("] ")
              .append(p.getName())
              .append(" (Item No: ").append(p.getItemNum()).append(")")
              .append(" | Qty: ").append(p.getQuantity())
              .append(" | ").append(p.getStatus() ? "Active" : "Discontinued")
              .append("\n");
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(title);
        dlg.setHeaderText(headerText);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextArea listArea = new TextArea(sb.toString());
        listArea.setEditable(false);
        listArea.setPrefHeight(160);
        listArea.setStyle("-fx-font-family: monospace; -fx-font-size: 12px;");

        TextField indexField = new TextField();
        indexField.setPromptText("Enter index number (e.g. 0)");

        VBox content = new VBox(8,
            new Label("Products:"), listArea,
            new Label("Enter index:"), indexField
        );
        content.setPadding(new Insets(10));
        dlg.getDialogPane().setContent(content);

        Optional<ButtonType> result = dlg.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) return -1;

        try {
            int index = Integer.parseInt(indexField.getText().trim());
            if (index < 0 || index >= productList.size()) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                    "Invalid index! Please enter a number between 0 and "
                    + (productList.size() - 1) + ".");
                return -1;
            }
            return index;
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error",
                "Please enter a valid index number.");
            return -1;
        }
    }

    // =================================================================
    //  VIEW FULL DETAIL DIALOG
    // =================================================================
    private void viewSelectedProductDialog() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                "Please select a product from the table first.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Product Details");
        alert.setHeaderText(selected.getName() + " — Full Details");

        TextArea area = new TextArea(selected.toString());
        area.setEditable(false);
        area.setWrapText(true);
        area.setStyle("-fx-font-family: monospace; -fx-font-size: 13px;");
        area.setPrefSize(500, 360);

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    // =================================================================
    //  DETAIL PREVIEW (right panel — updates on row click)
    // =================================================================
    private void updateDetailPreview() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            detailArea.setText(
                "No product selected.\n\nSelect a row from the table to view its details.");
        } else {
            detailArea.setText(selected.toString());
            detailArea.positionCaret(0);
        }
    }

    // =================================================================
    //  MENU OPTION 0 — Exit
    //  Guideline: display generated user ID and name when user exits
    // =================================================================
    private void exitSystem() {
        Alert dlg = new Alert(Alert.AlertType.INFORMATION);
        dlg.setTitle("Exit");
        dlg.setHeaderText("Thank you for using the Stock Management System!");
        dlg.setContentText(
            "User Name : " + (currentUser != null ? currentUser.getName() : "-") + "\n" +
            "User ID   : " + (currentUser != null ? currentUser.getUserID() : "-")
        );
        dlg.showAndWait();
        Platform.exit();
    }

    // =================================================================
    //  HELPERS
    // =================================================================
    private void refreshTable() {
        productTable.setItems(productList);
        productTable.refresh();
        productCountLabel.setText(productList.size() + " products");
        updateDetailPreview();
    }

    private void selectProduct(Product product) {
        productTable.getSelectionModel().select(product);
        updateDetailPreview();
    }

    private void installClearSelectionHandler(Node rootNode) {
        rootNode.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            Node clickedNode = (Node) event.getTarget();
            if (isNodeInsideTable(clickedNode) || isInteractiveControl(clickedNode)) return;
            productTable.getSelectionModel().clearSelection();
            updateDetailPreview();
        });
    }

    private boolean isNodeInsideTable(Node node) {
        while (node != null) {
            if (node == productTable) return true;
            node = node.getParent();
        }
        return false;
    }

    private boolean isInteractiveControl(Node node) {
        while (node != null) {
            if (node instanceof ButtonBase || node instanceof TextInputControl ||
                node instanceof ComboBoxBase || node instanceof TableView ||
                node instanceof TableRow || node instanceof TableCell ||
                node instanceof ScrollBar) return true;
            node = node.getParent();
        }
        return false;
    }

    private VBox statBox(String title, Label valueLabel) {
        VBox box = new VBox(6);
        box.setPrefSize(150, 68);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle(
            "-fx-background-color: " + CARD_INNER + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 10;" +
            "-fx-background-radius: 10;"
        );
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-text-fill: " + MUTED + ";");
        valueLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        box.getChildren().addAll(t, valueLabel);
        return box;
    }

    private Button sideButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        String base  = "-fx-background-color: " + CARD_BG  + "; -fx-text-fill: " + TEXT +
                       "; -fx-font-size: 13px; -fx-border-color: " + BORDER +
                       "; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 12 10 12;";
        String hover = "-fx-background-color: #F0F3FF; -fx-text-fill: " + TEXT +
                       "; -fx-font-size: 13px; -fx-border-color: " + BORDER +
                       "; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 12 10 12;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private Button actionButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + ACCENT + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 12 8 12;"
        );
        return btn;
    }

    private Button dangerButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        String base  = "-fx-background-color: " + DANGER +
                       "; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
                       " -fx-background-radius: 8; -fx-padding: 10 12 10 12;";
        String hover = "-fx-background-color: " + DANGER_HOVER +
                       "; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
                       " -fx-background-radius: 8; -fx-padding: 10 12 10 12;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e  -> btn.setStyle(base));
        return btn;
    }

    private GridPane createFormGrid() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10);
        g.setPadding(new Insets(12));
        return g;
    }

    private Region createGap(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        return r;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // =================================================================
    //  MAIN
    // =================================================================
    public static void main(String[] args) {
        launch(args);
    }
}