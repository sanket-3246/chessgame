import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;

public class ChessUI extends Application {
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
    
    private StackPane selectedCell;
    private int selectedRow = -1;
    private int selectedCol = -1;
    
    private Label statusLabel;
    private Label player1Label;
    private Label player2Label;
    private TextArea moveHistory;
    private Label timerLabel;
    
    private boolean isDarkMode = false;
    
    @Override
    public void start(Stage primaryStage) {
        board = new Board();
        gameController = new GameController(board);
        
        primaryStage.setTitle("Multiplayer Chess Game");
        primaryStage.setResizable(false);
        
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-background-color: #2C3E50;");
        
        // Create side panel
        VBox sidePanel = createSidePanel();
        mainPane.setRight(sidePanel);
        
        // Create chess board
        boardGrid = createChessBoard();
        mainPane.setCenter(boardGrid);
        
        BorderPane.setMargin(boardGrid, new Insets(20));
        BorderPane.setMargin(sidePanel, new Insets(20, 20, 20, 0));
        
        Scene scene = new Scene(mainPane, 900, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        updateBoard();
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
        
        // Add board border
        Rectangle border = new Rectangle(BOARD_SIZE * CELL_SIZE, BOARD_SIZE * CELL_SIZE);
        border.setFill(Color.TRANSPARENT);
        border.setStroke(Color.web("#8B4513"));
        border.setStrokeWidth(3);
        border.setEffect(new DropShadow());
        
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
        
        // Add hover effect
        cell.setOnMouseEntered(e -> {
            if (cell != selectedCell) {
                tile.setOpacity(0.8);
            }
        });
        
        cell.setOnMouseExited(e -> {
            if (cell != selectedCell) {
                tile.setOpacity(1.0);
            }
        });
        
        // Add click handler
        cell.setOnMouseClicked(e -> handleCellClick(row, col));
        
        return cell;
    }
    
    private void handleCellClick(int row, int col) {
        if (selectedCell == null) {
            // Select piece
            Piece piece = board.getPiece(row, col);
            if (piece != null) {
                selectedCell = cells[row][col];
                selectedRow = row;
                selectedCol = col;
                highlightCell(row, col, true);
                showPossibleMoves(row, col);
            }
        } else {
            // Try to move piece
            if (gameController.isValidMove(selectedRow, selectedCol, row, col)) {
                movePiece(selectedRow, selectedCol, row, col);
            }
            clearSelection();
        }
    }
    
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
            selectedCell = null;
            selectedRow = -1;
            selectedCol = -1;
        }
        
        // Reset all tile colors
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Rectangle tile = (Rectangle) cells[row][col].getChildren().get(0);
                Color tileColor = ((row + col) % 2 == 0) ? LIGHT_COLOR : DARK_COLOR;
                tile.setFill(tileColor);
                tile.setOpacity(1.0);
            }
        }
    }
    
    private void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        // Animate the move
        ImageView pieceView = pieceViews[fromRow][fromCol];
        if (pieceView != null) {
            TranslateTransition move = new TranslateTransition(Duration.seconds(0.3), pieceView);
            double deltaX = (toCol - fromCol) * CELL_SIZE;
            double deltaY = (toRow - fromRow) * CELL_SIZE;
            move.setToX(deltaX);
            move.setToY(deltaY);
            move.play();
            
            move.setOnFinished(e -> {
                // Update board state
                board.movePiece(fromRow, fromCol, toRow, toCol);
                updateBoard();
                
                // Add to move history
                String moveText = getMoveNotation(fromRow, fromCol, toRow, toCol);
                moveHistory.appendText(moveText + "\n");
                
                // Update status
                statusLabel.setText("Move completed: " + moveText);
            });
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
                pieceView.setEffect(new DropShadow());
                
                cell.getChildren().add(pieceView);
                pieceViews[row][col] = pieceView;
            } catch (Exception e) {
                // If image not found, create text representation
                Label pieceLabel = new Label(getPieceSymbol(piece));
                pieceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 40));
                pieceLabel.setTextFill(piece.getColor() == PieceColor.WHITE ? Color.WHITE : Color.BLACK);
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
    
    private VBox createSidePanel() {
        VBox sidePanel = new VBox(15);
        sidePanel.setPrefWidth(250);
        sidePanel.setStyle("-fx-background-color: #34495E; -fx-background-radius: 10;");
        sidePanel.setPadding(new Insets(20));
        
        // Title
        Label title = new Label("Chess Game");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        
        // Player info
        player1Label = new Label("Player 1: White");
        player1Label.setFont(Font.font("Arial", 16));
        player1Label.setTextFill(Color.WHITE);
        
        player2Label = new Label("Player 2: Black");
        player2Label.setFont(Font.font("Arial", 16));
        player2Label.setTextFill(Color.WHITE);
        
        // Timer
        timerLabel = new Label("Time: 10:00");
        timerLabel.setFont(Font.font("Arial", 18));
        timerLabel.setTextFill(Color.web("#F39C12"));
        
        // Status
        statusLabel = new Label("Game started");
        statusLabel.setFont(Font.font("Arial", 14));
        statusLabel.setTextFill(Color.web("#E74C3C"));
        statusLabel.setWrapText(true);
        
        // Move history
        Label historyLabel = new Label("Move History:");
        historyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        historyLabel.setTextFill(Color.WHITE);
        
        moveHistory = new TextArea();
        moveHistory.setPrefHeight(200);
        moveHistory.setEditable(false);
        moveHistory.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: white;");
        
        sidePanel.getChildren().addAll(title, player1Label, player2Label, timerLabel, 
                                     new Separator(), statusLabel, historyLabel, moveHistory);
        
        return sidePanel;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
