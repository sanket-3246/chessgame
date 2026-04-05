import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;
import javafx.scene.effect.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;
import java.util.Timer;
import java.util.TimerTask;

public class EnhancedChessUI extends Application {
    private static final int BOARD_SIZE = 8;
    private static final int CELL_SIZE = 80;
    private static final Color LIGHT_COLOR = Color.web("#F0D9B5");
    private static final Color DARK_COLOR = Color.web("#B58863");
    private static final Color HIGHLIGHT_COLOR = Color.web("#F6F669");
    private static final Color POSSIBLE_MOVE_COLOR = Color.web("#7CFC00", 0.5);
    private static final Color LAST_MOVE_COLOR = Color.web("#BACA44", 0.5);
    
    private GridPane boardGrid;
    private StackPane[][] cells;
    private ImageView[][] pieceViews;
    private Board board;
    private GameController gameController;
    private NetworkClient networkClient;
    
    private StackPane selectedCell;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int lastMoveFromRow = -1, lastMoveFromCol = -1;
    private int lastMoveToRow = -1, lastMoveToCol = -1;
    
    private Label statusLabel;
    private Label player1Label;
    private Label player2Label;
    private TextArea moveHistory;
    private TextArea chatArea;
    private TextField chatInput;
    private Label timerLabel;
    private Label player1Timer;
    private Label player2Timer;
    
    private boolean isDarkMode = false;
    private boolean isMultiplayer = false;
    private PieceColor playerColor;
    
    private Timer gameTimer;
    private int player1Time = 600; // 10 minutes in seconds
    private int player2Time = 600;
    private PieceColor currentPlayer = PieceColor.WHITE;
    
    private MediaPlayer moveSoundPlayer;
    private MediaPlayer captureSoundPlayer;
    
    @Override
    public void start(Stage primaryStage) {
        board = new Board();
        gameController = new GameController(board);
        
        primaryStage.setTitle("Enhanced Multiplayer Chess Game");
        primaryStage.setResizable(false);
        
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: #2C3E50;");
        
        // Create side panel
        VBox sidePanel = createEnhancedSidePanel();
        mainPane.setRight(sidePanel);
        
        // Create chess board
        boardGrid = createChessBoard();
        mainPane.setCenter(boardGrid);
        
        BorderPane.setMargin(boardGrid, new Insets(20));
        BorderPane.setMargin(sidePanel, new Insets(20, 20, 20, 0));
        
        Scene scene = new Scene(mainPane, 1100, 750);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        initializeSounds();
        startGameTimer();
        updateBoard();
        
        // Show connection dialog
        showConnectionDialog();
    }
    
    private void initializeSounds() {
        try {
            // Create placeholder sound files (would need actual sound files)
            String moveSoundPath = "file:resources/sounds/move.mp3";
            String captureSoundPath = "file:resources/sounds/capture.mp3";
            
            File moveSoundFile = new File(moveSoundPath.replace("file:", ""));
            if (moveSoundFile.exists()) {
                Media moveSound = new Media(moveSoundPath);
                moveSoundPlayer = new MediaPlayer(moveSound);
            }
            
            File captureSoundFile = new File(captureSoundPath.replace("file:", ""));
            if (captureSoundFile.exists()) {
                Media captureSound = new Media(captureSoundPath);
                captureSoundPlayer = new MediaPlayer(captureSound);
            }
        } catch (Exception e) {
            System.out.println("Sound files not found, continuing without sound");
        }
    }
    
    private void playMoveSound() {
        if (moveSoundPlayer != null) {
            moveSoundPlayer.stop();
            moveSoundPlayer.play();
        }
    }
    
    private void playCaptureSound() {
        if (captureSoundPlayer != null) {
            captureSoundPlayer.stop();
            captureSoundPlayer.play();
        }
    }
    
    private void showConnectionDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Chess Game Connection");
        dialog.setHeaderText("Choose game mode");
        
        ButtonType singlePlayerButton = new ButtonType("Single Player");
        ButtonType multiplayerButton = new ButtonType("Multiplayer");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        dialog.getDialogPane().getButtonTypes().addAll(singlePlayerButton, multiplayerButton, cancelButton);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == multiplayerButton) {
                showMultiplayerConnectionDialog();
            } else if (response == singlePlayerButton) {
                isMultiplayer = false;
                showStatusMessage("Single player game started");
            }
        });
    }
    
    private void showMultiplayerConnectionDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Connect to Server");
        dialog.setHeaderText("Enter server details");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField hostField = new TextField("localhost");
        TextField portField = new TextField("5000");
        TextField nameField = new TextField("Player");
        
        grid.add(new Label("Host:"), 0, 0);
        grid.add(hostField, 1, 0);
        grid.add(new Label("Port:"), 0, 1);
        grid.add(portField, 1, 1);
        grid.add(new Label("Name:"), 0, 2);
        grid.add(nameField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        
        ButtonType connectButton = new ButtonType("Connect");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(connectButton, cancelButton);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == connectButton) {
                connectToServer(hostField.getText(), 
                              Integer.parseInt(portField.getText()), 
                              nameField.getText());
            }
        });
    }
    
    private void connectToServer(String host, int port, String playerName) {
        networkClient = new NetworkClient(this);
        if (networkClient.connectToServer(host, port, playerName)) {
            isMultiplayer = true;
            showStatusMessage("Connected to server as " + playerName);
        } else {
            showErrorMessage("Failed to connect to server");
            isMultiplayer = false;
        }
    }
    
    private GridPane createChessBoard() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(10));
        grid.setHgap(0);
        grid.setVgap(0);
        
        cells = new StackPane[BOARD_SIZE][BOARD_SIZE];
        pieceViews = new ImageView[BOARD_SIZE][BOARD_SIZE];
        
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                StackPane cell = createCell(row, col);
                cells[row][col] = cell;
                grid.add(cell, col, row);
            }
        }
        
        // Add board border with shadow effect
        Rectangle border = new Rectangle(BOARD_SIZE * CELL_SIZE, BOARD_SIZE * CELL_SIZE);
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web("#8B4513"));
        border.setStrokeWidth(3);
        border.setEffect(new DropShadow(20, Color.BLACK));
        
        StackPane boardWrapper = new StackPane(grid, border);
        return new GridPane() {{
            add(boardWrapper, 0, 0);
        }};
    }
    
    private StackPane createCell(int row, int col) {
        StackPane cell = new StackPane();
        cell.setPrefSize(CELL_SIZE, CELL_SIZE);
        
        Rectangle tile = new Rectangle(CELL_SIZE, CELL_SIZE);
        Color tileColor = ((row + col) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
        tile.setFill(tileColor);
        
        cell.getChildren().add(tile);
        
        // Enhanced hover effect with scale animation
        ScaleTransition hoverScale = new ScaleTransition(Duration.millis(100), cell);
        cell.setOnMouseEntered(e -> {
            if (cell != selectedCell) {
                hoverScale.setToX(1.05);
                hoverScale.setToY(1.05);
                hoverScale.play();
                tile.setOpacity(0.8);
            }
        });
        
        cell.setOnMouseExited(e -> {
            if (cell != selectedCell) {
                hoverScale.setToX(1.0);
                hoverScale.setToY(1.0);
                hoverScale.play();
                tile.setOpacity(1.0);
            }
        });
        
        cell.setOnMouseClicked(e -> handleCellClick(row, col));
        
        return cell;
    }
    
    private void handleCellClick(int row, int col) {
        if (isMultiplayer && networkClient != null) {
            // In multiplayer, check if it's the player's turn
            if (currentPlayer != playerColor) {
                showStatusMessage("Not your turn!");
                return;
            }
        }
        
        if (selectedCell == null) {
            // Select piece
            Piece piece = board.getPiece(row, col);
            if (piece != null) {
                if (isMultiplayer && piece.getColor() != playerColor) {
                    showStatusMessage("You can only move your own pieces!");
                    return;
                }
                
                selectedCell = cells[row][col];
                selectedRow = row;
                selectedCol = col;
                highlightCell(row, col, true);
                showPossibleMoves(row, col);
                
                // Add selection animation
                ScaleTransition selectAnimation = new ScaleTransition(Duration.millis(200), selectedCell);
                selectAnimation.setToX(1.1);
                selectAnimation.setToY(1.1);
                selectAnimation.play();
            }
        } else {
            // Try to move piece
            if (gameController.isValidMove(selectedRow, selectedCol, row, col)) {
                boolean isCapture = board.getPiece(row, col) != null;
                animateMove(selectedRow, selectedCol, row, col);
                
                if (isCapture) {
                    playCaptureSound();
                } else {
                    playMoveSound();
                }
            } else {
                // Invalid move - show shake animation
                ShakeTransition shake = new ShakeTransition(selectedCell);
                shake.play();
            }
            clearSelection();
        }
    }
    
    private void animateMove(int fromRow, int fromCol, int toRow, int toCol) {
        ImageView pieceView = pieceViews[fromRow][fromCol];
        if (pieceView != null) {
            // Create a temporary piece for animation
            ImageView animatingPiece = new ImageView(pieceView.getImage());
            animatingPiece.setFitWidth(60);
            animatingPiece.setFitHeight(60);
            animatingPiece.setPreserveRatio(true);
            
            // Position the animating piece
            StackPane sourceCell = cells[fromRow][fromCol];
            StackPane targetCell = cells[toRow][toCol];
            
            // Add to scene for animation
            boardGrid.getChildren().add(animatingPiece);
            
            // Calculate positions
            double startX = sourceCell.getLayoutX() + CELL_SIZE / 2 - 30;
            double startY = sourceCell.getLayoutY() + CELL_SIZE / 2 - 30;
            double endX = targetCell.getLayoutX() + CELL_SIZE / 2 - 30;
            double endY = targetCell.getLayoutY() + CELL_SIZE / 2 - 30;
            
            animatingPiece.setLayoutX(startX);
            animatingPiece.setLayoutY(startY);
            
            // Animate the move
            TranslateTransition move = new TranslateTransition(Duration.seconds(0.4), animatingPiece);
            move.setToX(endX - startX);
            move.setToY(endY - startY);
            move.setInterpolator(Interpolator.EASE_BOTH);
            
            move.setOnFinished(e -> {
                // Update board state
                board.movePiece(fromRow, fromCol, toRow, toCol);
                updateBoard();
                
                // Remove animating piece
                boardGrid.getChildren().remove(animatingPiece);
                
                // Update last move highlight
                updateLastMoveHighlight(fromRow, fromCol, toRow, toCol);
                
                // Add to move history
                String moveText = getMoveNotation(fromRow, fromCol, toRow, toCol);
                moveHistory.appendText(moveText + "\n");
                
                // Update status
                showStatusMessage("Move: " + moveText);
                
                // Send move to network if multiplayer
                if (isMultiplayer && networkClient != null) {
                    networkClient.sendMove(fromRow, fromCol, toRow, toCol);
                }
                
                // Switch current player
                currentPlayer = (currentPlayer == PieceColor.WHITE) ? PieceColor.BLACK : PieceColor.WHITE;
            });
            
            move.play();
        }
    }
    
    private void updateLastMoveHighlight(int fromRow, int fromCol, int toRow, int toCol) {
        // Clear previous last move highlights
        if (lastMoveFromRow != -1) {
            Rectangle lastMoveTile = (Rectangle) cells[lastMoveFromRow][lastMoveFromCol].getChildren().get(0);
            Color originalColor = ((lastMoveFromRow + lastMoveFromCol) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
            lastMoveTile.setFill(originalColor);
        }
        if (lastMoveToRow != -1) {
            Rectangle lastMoveTile = (Rectangle) cells[lastMoveToRow][lastMoveToCol].getChildren().get(0);
            Color originalColor = ((lastMoveToRow + lastMoveToCol) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
            lastMoveTile.setFill(originalColor);
        }
        
        // Highlight new last move
        Rectangle fromTile = (Rectangle) cells[fromRow][fromCol].getChildren().get(0);
        Rectangle toTile = (Rectangle) cells[toRow][toCol].getChildren().get(0);
        fromTile.setFill(LAST_MOVE_COLOR);
        toTile.setFill(LAST_MOVE_COLOR);
        
        lastMoveFromRow = fromRow;
        lastMoveFromCol = fromCol;
        lastMoveToRow = toRow;
        lastMoveToCol = toCol;
    }
    
    // Shake animation for invalid moves
    private class ShakeTransition extends Transition {
        private final StackPane node;
        private double startX;
        
        public ShakeTransition(StackPane node) {
            this.node = node;
            setCycleDuration(Duration.millis(500));
            setCycleCount(4);
            setAutoReverse(true);
        }
        
        @Override
        protected void interpolate(double frac) {
            double offset = Math.sin(frac * Math.PI * 2) * 5;
            node.setTranslateX(offset);
        }
        
        @Override
        public void play() {
            startX = node.getTranslateX();
            super.play();
        }
        
        @Override
        public void stop() {
            super.stop();
            node.setTranslateX(startX);
        }
    }
    
    private void startGameTimer() {
        gameTimer = new Timer();
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    if (currentPlayer == PieceColor.WHITE) {
                        player1Time--;
                        if (player1Time <= 0) {
                            showStatusMessage("White's time expired! Black wins!");
                            gameTimer.cancel();
                        }
                    } else {
                        player2Time--;
                        if (player2Time <= 0) {
                            showStatusMessage("Black's time expired! White wins!");
                            gameTimer.cancel();
                        }
                    }
                    updateTimerDisplay();
                });
            }
        }, 1000, 1000);
    }
    
    private void updateTimerDisplay() {
        player1Timer.setText(formatTime(player1Time));
        player2Timer.setText(formatTime(player2Time));
        
        // Highlight current player's timer
        if (currentPlayer == PieceColor.WHITE) {
            player1Timer.setTextFill(Color.web("#E74C3C"));
            player2Timer.setTextFill(Color.WHITE);
        } else {
            player2Timer.setTextFill(Color.web("#E74C3C"));
            player1Timer.setTextFill(Color.WHITE);
        }
    }
    
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
    
    private VBox createEnhancedSidePanel() {
        VBox sidePanel = new VBox(15);
        sidePanel.setPrefWidth(300);
        sidePanel.setStyle("-fx-background-color: #34495E; -fx-background-radius: 10;");
        sidePanel.setPadding(new Insets(20));
        
        // Title with gradient effect
        Label title = new Label("♔ Chess Game ♚");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#F39C12"));
        title.setEffect(new DropShadow());
        
        // Player info with timers
        VBox player1Box = createPlayerInfoBox("Player 1", Color.WHITE);
        VBox player2Box = createPlayerInfoBox("Player 2", Color.BLACK);
        
        player1Label = (Label) player1Box.getChildren().get(0);
        player2Label = (Label) player2Box.getChildren().get(0);
        player1Timer = (Label) player1Box.getChildren().get(1);
        player2Timer = (Label) player2Box.getChildren().get(1);
        
        // Game controls
        HBox controlsBox = createGameControls();
        
        // Status with animation
        statusLabel = new Label("Game started");
        statusLabel.setFont(Font.font("Arial", 14));
        statusLabel.setTextFill(Color.web("#E74C3C"));
        statusLabel.setWrapText(true);
        statusLabel.setEffect(new DropShadow());
        
        // Move history
        Label historyLabel = new Label("Move History:");
        historyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        historyLabel.setTextFill(Color.WHITE);
        
        moveHistory = new TextArea();
        moveHistory.setPrefHeight(150);
        moveHistory.setEditable(false);
        moveHistory.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white; -fx-border-color: #7F8C8D;");
        
        // Chat section
        Label chatLabel = new Label("Chat:");
        chatLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        chatLabel.setTextFill(Color.WHITE);
        
        chatArea = new TextArea();
        chatArea.setPrefHeight(100);
        chatArea.setEditable(false);
        chatArea.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white; -fx-border-color: #7F8C8D;");
        
        HBox chatInputBox = new HBox(5);
        chatInput = new TextField();
        chatInput.setPromptText("Type message...");
        chatInput.setStyle("-fx-background-color: #ECF0F1;");
        
        Button sendButton = new Button("Send");
        sendButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white;");
        sendButton.setOnAction(e -> sendChatMessage());
        
        chatInput.setOnAction(e -> sendChatMessage());
        chatInputBox.getChildren().addAll(chatInput, sendButton);
        
        sidePanel.getChildren().addAll(title, player1Box, player2Box, controlsBox, 
                                     new Separator(), statusLabel, historyLabel, moveHistory,
                                     new Separator(), chatLabel, chatArea, chatInputBox);
        
        return sidePanel;
    }
    
    private VBox createPlayerInfoBox(String playerName, Color pieceColor) {
        VBox box = new VBox(5);
        box.setStyle("-fx-background-color: #2C3E50; -fx-background-radius: 5; -fx-padding: 10;");
        
        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.WHITE);
        
        Label timerLabel = new Label("10:00");
        timerLabel.setFont(Font.font("Monaco", 18));
        timerLabel.setTextFill(Color.WHITE);
        
        // Add piece icon
        Label pieceIcon = new Label(pieceColor == Color.WHITE ? "♔" : "♚");
        pieceIcon.setFont(Font.font(30));
        pieceIcon.setTextFill(pieceColor);
        
        HBox contentBox = new HBox(10, pieceIcon, new VBox(nameLabel, timerLabel));
        box.getChildren().add(contentBox);
        
        return box;
    }
    
    private HBox createGameControls() {
        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);
        
        Button resignButton = new Button("Resign");
        resignButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white;");
        resignButton.setOnAction(e -> handleResign());
        
        Button drawButton = new Button("Draw");
        drawButton.setStyle("-fx-background-color: #F39C12; -fx-text-fill: white;");
        drawButton.setOnAction(e -> handleDrawRequest());
        
        Button newGameButton = new Button("New Game");
        newGameButton.setStyle("-fx-background-color: #27AE60; -fx-text-fill: white;");
        newGameButton.setOnAction(e -> startNewGame());
        
        controls.getChildren().addAll(resignButton, drawButton, newGameButton);
        return controls;
    }
    
    private void sendChatMessage() {
        String message = chatInput.getText().trim();
        if (!message.isEmpty()) {
            if (isMultiplayer && networkClient != null) {
                networkClient.sendChat(message);
            } else {
                addChatMessage("You: " + message);
            }
            chatInput.clear();
        }
    }
    
    private void handleResign() {
        if (isMultiplayer && networkClient != null) {
            networkClient.sendResign();
        } else {
            showStatusMessage("You resigned!");
        }
    }
    
    private void handleDrawRequest() {
        if (isMultiplayer && networkClient != null) {
            networkClient.sendDrawRequest();
        } else {
            showStatusMessage("Draw requested (single player)");
        }
    }
    
    private void startNewGame() {
        board = new Board();
        gameController = new GameController(board);
        currentPlayer = PieceColor.WHITE;
        player1Time = 600;
        player2Time = 600;
        moveHistory.clear();
        chatArea.clear();
        updateBoard();
        updateTimerDisplay();
        showStatusMessage("New game started!");
        
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        startGameTimer();
    }
    
    // Public methods for network client to call
    public void setPlayerColor(PieceColor color) {
        this.playerColor = color;
    }
    
    public void showStatusMessage(String message) {
        statusLabel.setText(message);
        
        // Add fade animation for status updates
        FadeTransition fade = new FadeTransition(Duration.millis(500), statusLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.3);
        fade.setCycleCount(2);
        fade.setAutoReverse(true);
        fade.play();
    }
    
    public void showErrorMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }
    
    public void showDrawRequest() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Draw Request");
        alert.setHeaderText("Opponent requests a draw");
        alert.setContentText("Do you accept the draw?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK && isMultiplayer && networkClient != null) {
                networkClient.sendDrawResponse(true);
            } else if (isMultiplayer && networkClient != null) {
                networkClient.sendDrawResponse(false);
            }
        });
    }
    
    public void addChatMessage(String message) {
        chatArea.appendText(message + "\n");
    }
    
    public void updateOpponentMove(int fromRow, int fromCol, int toRow, int toCol) {
        animateMove(fromRow, fromCol, toRow, toCol);
    }
    
    // Rest of the methods from original ChessUI...
    private void highlightCell(int row, int col, boolean highlight) {
        Rectangle tile = (Rectangle) cells[row][col].getChildren().get(0);
        if (highlight) {
            tile.setStroke(HIGHLIGHT_COLOR);
            tile.setStrokeWidth(3);
        } else {
            tile.setStroke(Color.TRANSPARENT);
        }
    }
    
    private void showPossibleMoves(int row, int col) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (gameController.isValidMove(row, col, r, c)) {
                    Rectangle tile = (Rectangle) cells[r][c].getChildren().get(0);
                    tile.setFill(POSSIBLE_MOVE_COLOR);
                }
            }
        }
    }
    
    private void clearSelection() {
        if (selectedCell != null) {
            highlightCell(selectedRow, selectedCol, false);
            
            // Reset scale animation
            ScaleTransition deselectAnimation = new ScaleTransition(Duration.millis(200), selectedCell);
            deselectAnimation.setToX(1.0);
            deselectAnimation.setToY(1.0);
            deselectAnimation.play();
            
            selectedCell = null;
            selectedRow = -1;
            selectedCol = -1;
        }
        
        // Reset all tile colors
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Rectangle tile = (Rectangle) cells[row][col].getChildren().get(0);
                if (!(row == lastMoveFromRow && col == lastMoveFromCol) && 
                    !(row == lastMoveToRow && col == lastMoveToCol)) {
                    Color tileColor = ((row + col) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
                    tile.setFill(tileColor);
                }
                tile.setOpacity(1.0);
            }
        }
    }
    
    private String getMoveNotation(int fromRow, int fromCol, int toRow, int toCol) {
        char cols[] = {'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h'};
        char rows[] = {'8', '7', '6', '5', '4', '3', '2', '1'};
        
        Piece piece = board.getPiece(toRow, toCol);
        String pieceSymbol = "";
        if (piece != null) {
            switch (piece.getType()) {
                case KING: pieceSymbol = "K"; break;
                case QUEEN: pieceSymbol = "Q"; break;
                case ROOK: pieceSymbol = "R"; break;
                case BISHOP: pieceSymbol = "B"; break;
                case KNIGHT: pieceSymbol = "N"; break;
                case PAWN: pieceSymbol = ""; break;
            }
        }
        
        return pieceSymbol + cols[fromCol] + rows[fromRow] + " - " + cols[toCol] + rows[toRow];
    }
    
    private void updateBoard() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                updateCell(row, col);
            }
        }
    }
    
    private void updateCell(int row, int col) {
        StackPane cell = cells[row][col];
        
        // Remove old piece view if exists
        if (pieceViews[row][col] != null) {
            cell.getChildren().remove(pieceViews[row][col]);
        }
        
        Piece piece = board.getPiece(row, col);
        if (piece != null) {
            try {
                String imagePath = "file:resources/images/" + piece.getImageFileName();
                Image pieceImage = new Image(imagePath);
                ImageView pieceView = new ImageView(pieceImage);
                pieceView.setFitWidth(60);
                pieceView.setFitHeight(60);
                pieceView.setPreserveRatio(true);
                pieceView.setEffect(new DropShadow(5, Color.BLACK));
                
                cell.getChildren().add(pieceView);
                pieceViews[row][col] = pieceView;
            } catch (Exception e) {
                // If image not found, create text representation
                Label pieceLabel = new Label(getPieceSymbol(piece));
                pieceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 40));
                pieceLabel.setTextFill(piece.getColor() == PieceColor.WHITE ? Color.WHITE : Color.BLACK);
                pieceLabel.setEffect(new DropShadow());
                cell.getChildren().add(pieceLabel);
                pieceViews[row][col] = null;
            }
        } else {
            pieceViews[row][col] = null;
        }
    }
    
    private String getPieceSymbol(Piece piece) {
        String symbol = "";
        switch (piece.getType()) {
            case KING: symbol = "♔"; break;
            case QUEEN: symbol = "♕"; break;
            case ROOK: symbol = "♖"; break;
            case BISHOP: symbol = "♗"; break;
            case KNIGHT: symbol = "♘"; break;
            case PAWN: symbol = "♙"; break;
        }
        return piece.getColor() == PieceColor.WHITE ? symbol : symbol.toLowerCase();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
