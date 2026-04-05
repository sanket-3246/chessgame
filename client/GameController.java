import java.util.ArrayList;
import java.util.List;

public class GameController {
    private Board board;
    private PieceColor currentPlayer;
    private boolean isGameOver;
    private List<String> moveHistory;
    
    public GameController(Board board) {
        this.board = board;
        this.currentPlayer = PieceColor.WHITE;
        this.isGameOver = false;
        this.moveHistory = new ArrayList<>();
    }
    
    public boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isGameOver) return false;
        
        Piece piece = board.getPiece(fromRow, fromCol);
        if (piece == null) return false;
        
        // Check if it's the current player's piece
        if (piece.getColor() != currentPlayer) return false;
        
        // Check if destination is within bounds
        if (!board.isValidPosition(toRow, toCol)) return false;
        
        // Check if destination has same color piece
        Piece destPiece = board.getPiece(toRow, toCol);
        if (destPiece != null && destPiece.getColor() == piece.getColor()) return false;
        
        // Check piece-specific movement rules
        return isValidPieceMove(piece, fromRow, fromCol, toRow, toCol);
    }
    
    private boolean isValidPieceMove(Piece piece, int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = toRow - fromRow;
        int colDiff = toCol - fromCol;
        int absRowDiff = Math.abs(rowDiff);
        int absColDiff = Math.abs(colDiff);
        
        switch (piece.getType()) {
            case PAWN:
                return isValidPawnMove(piece, fromRow, fromCol, toRow, toCol, rowDiff, colDiff);
            case ROOK:
                return isValidRookMove(fromRow, fromCol, toRow, toCol, rowDiff, colDiff);
            case KNIGHT:
                return isValidKnightMove(absRowDiff, absColDiff);
            case BISHOP:
                return isValidBishopMove(fromRow, fromCol, toRow, toCol, rowDiff, colDiff);
            case QUEEN:
                return isValidQueenMove(fromRow, fromCol, toRow, toCol, rowDiff, colDiff);
            case KING:
                return isValidKingMove(absRowDiff, absColDiff);
            default:
                return false;
        }
    }
    
    private boolean isValidPawnMove(Piece pawn, int fromRow, int fromCol, int toRow, int toCol, int rowDiff, int colDiff) {
        int direction = pawn.getColor() == PieceColor.WHITE ? -1 : 1;
        
        // Forward move
        if (colDiff == 0) {
            if (rowDiff == direction && board.getPiece(toRow, toCol) == null) {
                return true;
            }
            // Initial two-square move
            if (!pawn.hasMoved() && rowDiff == 2 * direction && 
                board.getPiece(toRow, toCol) == null && 
                board.getPiece(fromRow + direction, fromCol) == null) {
                return true;
            }
        }
        // Capture move
        else if (absColDiff == 1 && rowDiff == direction) {
            Piece destPiece = board.getPiece(toRow, toCol);
            return destPiece != null && destPiece.getColor() != pawn.getColor();
        }
        
        return false;
    }
    
    private boolean isValidRookMove(int fromRow, int fromCol, int toRow, int toCol, int rowDiff, int colDiff) {
        // Rook moves in straight lines
        if (rowDiff != 0 && colDiff != 0) return false;
        
        // Check path is clear
        return isPathClear(fromRow, fromCol, toRow, toCol);
    }
    
    private boolean isValidKnightMove(int absRowDiff, int absColDiff) {
        // Knight moves in L-shape
        return (absRowDiff == 2 && absColDiff == 1) || (absRowDiff == 1 && absColDiff == 2);
    }
    
    private boolean isValidBishopMove(int fromRow, int fromCol, int toRow, int toCol, int rowDiff, int colDiff) {
        // Bishop moves diagonally
        if (absRowDiff != absColDiff) return false;
        
        // Check path is clear
        return isPathClear(fromRow, fromCol, toRow, toCol);
    }
    
    private boolean isValidQueenMove(int fromRow, int fromCol, int toRow, int toCol, int rowDiff, int colDiff) {
        // Queen combines rook and bishop moves
        if (rowDiff != 0 && colDiff != 0 && Math.abs(rowDiff) != Math.abs(colDiff)) return false;
        
        // Check path is clear
        return isPathClear(fromRow, fromCol, toRow, toCol);
    }
    
    private boolean isValidKingMove(int absRowDiff, int absColDiff) {
        // King moves one square in any direction
        return absRowDiff <= 1 && absColDiff <= 1;
    }
    
    private boolean isPathClear(int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.compare(toRow, fromRow);
        int colStep = Integer.compare(toCol, fromCol);
        
        int currentRow = fromRow + rowStep;
        int currentCol = fromCol + colStep;
        
        while (currentRow != toRow || currentCol != toCol) {
            if (board.getPiece(currentRow, currentCol) != null) {
                return false;
            }
            currentRow += rowStep;
            currentCol += colStep;
        }
        
        return true;
    }
    
    public void makeMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isValidMove(fromRow, fromCol, toRow, toCol)) {
            Piece capturedPiece = board.getPiece(toRow, toCol);
            board.movePiece(fromRow, fromCol, toRow, toCol);
            
            // Record move
            String moveNotation = getMoveNotation(fromRow, fromCol, toRow, toCol, capturedPiece);
            moveHistory.add(moveNotation);
            
            // Switch player
            currentPlayer = (currentPlayer == PieceColor.WHITE) ? PieceColor.BLACK : PieceColor.WHITE;
            
            // Check for check/checkmate
            checkGameStatus();
        }
    }
    
    private String getMoveNotation(int fromRow, int fromCol, int toRow, int toCol, Piece capturedPiece) {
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
        
        String captureSymbol = capturedPiece != null ? "x" : "-";
        return pieceSymbol + cols[fromCol] + rows[fromRow] + captureSymbol + cols[toCol] + rows[toRow];
    }
    
    private void checkGameStatus() {
        // Simplified check - in real chess, you'd check for check/checkmate
        // For now, just check if king is captured
        boolean whiteKingExists = false;
        boolean blackKingExists = false;
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getType() == PieceType.KING) {
                    if (piece.getColor() == PieceColor.WHITE) {
                        whiteKingExists = true;
                    } else {
                        blackKingExists = true;
                    }
                }
            }
        }
        
        if (!whiteKingExists || !blackKingExists) {
            isGameOver = true;
        }
    }
    
    public PieceColor getCurrentPlayer() {
        return currentPlayer;
    }
    
    public boolean isGameOver() {
        return isGameOver;
    }
    
    public List<String> getMoveHistory() {
        return moveHistory;
    }
    
    public void resetGame() {
        board = new Board();
        currentPlayer = PieceColor.WHITE;
        isGameOver = false;
        moveHistory.clear();
    }
    
    // Additional chess rules can be implemented here:
    // - Castling
    // - En passant
    // - Pawn promotion
    // - Check and checkmate detection
    
    public boolean isInCheck(PieceColor kingColor) {
        // Find king position
        int kingRow = -1, kingCol = -1;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == kingColor) {
                    kingRow = row;
                    kingCol = col;
                    break;
                }
            }
        }
        
        if (kingRow == -1) return false;
        
        // Check if any opponent piece can attack the king
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() != kingColor) {
                    if (isValidPieceMove(piece, row, col, kingRow, kingCol)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
}
