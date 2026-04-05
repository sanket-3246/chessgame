public enum PieceType {
    PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
}

public enum PieceColor {
    WHITE, BLACK
}

public class Piece {
    private PieceType type;
    private PieceColor color;
    private boolean hasMoved;
    
    public Piece(PieceType type, PieceColor color) {
        this.type = type;
        this.color = color;
        this.hasMoved = false;
    }
    
    public PieceType getType() {
        return type;
    }
    
    public PieceColor getColor() {
        return color;
    }
    
    public boolean hasMoved() {
        return hasMoved;
    }
    
    public void setHasMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }
    
    public String getImageFileName() {
        String colorStr = color == PieceColor.WHITE ? "white" : "black";
        String typeStr = "";
        
        switch (type) {
            case PAWN: typeStr = "pawn"; break;
            case ROOK: typeStr = "rook"; break;
            case KNIGHT: typeStr = "knight"; break;
            case BISHOP: typeStr = "bishop"; break;
            case QUEEN: typeStr = "queen"; break;
            case KING: typeStr = "king"; break;
        }
        
        return colorStr + "_" + typeStr + ".png";
    }
    
    @Override
    public String toString() {
        return color + " " + type;
    }
}
