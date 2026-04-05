public class Board {
    private Piece[][] board;
    private static final int SIZE = 8;
    
    public Board() {
        board = new Piece[SIZE][SIZE];
        initializeBoard();
    }
    
    private void initializeBoard() {
        // Initialize pawns
        for (int col = 0; col < SIZE; col++) {
            board[1][col] = new Piece(PieceType.PAWN, PieceColor.BLACK);
            board[6][col] = new Piece(PieceType.PAWN, PieceColor.WHITE);
        }
        
        // Initialize other pieces
        // Black pieces (row 0)
        board[0][0] = new Piece(PieceType.ROOK, PieceColor.BLACK);
        board[0][1] = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
        board[0][2] = new Piece(PieceType.BISHOP, PieceColor.BLACK);
        board[0][3] = new Piece(PieceType.QUEEN, PieceColor.BLACK);
        board[0][4] = new Piece(PieceType.KING, PieceColor.BLACK);
        board[0][5] = new Piece(PieceType.BISHOP, PieceColor.BLACK);
        board[0][6] = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
        board[0][7] = new Piece(PieceType.ROOK, PieceColor.BLACK);
        
        // White pieces (row 7)
        board[7][0] = new Piece(PieceType.ROOK, PieceColor.WHITE);
        board[7][1] = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board[7][2] = new Piece(PieceType.BISHOP, PieceColor.WHITE);
        board[7][3] = new Piece(PieceType.QUEEN, PieceColor.WHITE);
        board[7][4] = new Piece(PieceType.KING, PieceColor.WHITE);
        board[7][5] = new Piece(PieceType.BISHOP, PieceColor.WHITE);
        board[7][6] = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board[7][7] = new Piece(PieceType.ROOK, PieceColor.WHITE);
    }
    
    public Piece getPiece(int row, int col) {
        if (isValidPosition(row, col)) {
            return board[row][col];
        }
        return null;
    }
    
    public void setPiece(int row, int col, Piece piece) {
        if (isValidPosition(row, col)) {
            board[row][col] = piece;
        }
    }
    
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }
    
    public void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        if (isValidPosition(fromRow, fromCol) && isValidPosition(toRow, toCol)) {
            Piece piece = board[fromRow][fromCol];
            if (piece != null) {
                piece.setHasMoved(true);
            }
            board[toRow][toCol] = piece;
            board[fromRow][fromCol] = null;
        }
    }
    
    public Piece[][] getBoardState() {
        return board;
    }
    
    public void printBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                Piece piece = board[row][col];
                if (piece == null) {
                    System.out.print(". ");
                } else {
                    char pieceChar = getPieceChar(piece);
                    System.out.print(pieceChar + " ");
                }
            }
            System.out.println();
        }
    }
    
    private char getPieceChar(Piece piece) {
        char base = piece.getColor() == PieceColor.WHITE ? 'w' : 'b';
        
        switch (piece.getType()) {
            case PAWN: return 'p';
            case ROOK: return 'r';
            case KNIGHT: return 'n';
            case BISHOP: return 'b';
            case QUEEN: return 'q';
            case KING: return 'k';
            default: return '?';
        }
    }
}
