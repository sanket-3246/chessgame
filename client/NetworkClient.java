import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class NetworkClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private ChessUI chessUI;
    private ExecutorService executor;
    private boolean isConnected;
    private String playerName;
    private PieceColor playerColor;
    
    public NetworkClient(ChessUI chessUI) {
        this.chessUI = chessUI;
        this.executor = Executors.newSingleThreadExecutor();
        this.isConnected = false;
    }
    
    public boolean connectToServer(String host, int port, String playerName) {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            
            this.playerName = playerName;
            isConnected = true;
            
            // Start listening for server messages
            executor.execute(this::listenForMessages);
            
            System.out.println("Connected to server as " + playerName);
            return true;
            
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }
    
    private void listenForMessages() {
        try {
            String message;
            while (isConnected && (message = in.readLine()) != null) {
                processServerMessage(message);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.err.println("Error reading from server: " + e.getMessage());
                javafx.application.Platform.runLater(() -> {
                    chessUI.showErrorMessage("Connection to server lost");
                });
            }
        } finally {
            disconnect();
        }
    }
    
    private void processServerMessage(String message) {
        System.out.println("Server message: " + message);
        
        String[] parts = message.split(" ", 2);
        String command = parts[0];
        
        javafx.application.Platform.runLater(() -> {
            switch (command) {
                case "START":
                    if (parts.length > 1) {
                        playerColor = parts[1].equals("WHITE") ? PieceColor.WHITE : PieceColor.BLACK;
                        chessUI.setPlayerColor(playerColor);
                        chessUI.showStatusMessage("Game started! You are playing as " + 
                            (playerColor == PieceColor.WHITE ? "White" : "Black"));
                    }
                    break;
                    
                case "MOVE":
                    if (parts.length > 1) {
                        String[] moveParts = parts[1].split(" ");
                        if (moveParts.length == 4) {
                            int fromRow = Integer.parseInt(moveParts[0]);
                            int fromCol = Integer.parseInt(moveParts[1]);
                            int toRow = Integer.parseInt(moveParts[2]);
                            int toCol = Integer.parseInt(moveParts[3]);
                            chessUI.updateOpponentMove(fromRow, fromCol, toRow, toCol);
                        }
                    }
                    break;
                    
                case "MESSAGE":
                    if (parts.length > 1) {
                        chessUI.showStatusMessage(parts[1]);
                    }
                    break;
                    
                case "CHAT":
                    if (parts.length > 1) {
                        chessUI.addChatMessage(parts[1]);
                    }
                    break;
                    
                case "OPPONENT_DISCONNECTED":
                    chessUI.showErrorMessage("Opponent disconnected. Game over.");
                    break;
                    
                case "OPPONENT_RESIGNED":
                    chessUI.showStatusMessage("Opponent resigned. You win!");
                    break;
                    
                case "RESIGN_ACCEPTED":
                    chessUI.showStatusMessage("You resigned. Game over.");
                    break;
                    
                case "DRAW_REQUEST":
                    chessUI.showDrawRequest();
                    break;
                    
                case "DRAW_ACCEPTED":
                    chessUI.showStatusMessage("Draw accepted. Game ended in a draw.");
                    break;
                    
                case "DRAW_DECLINED":
                    chessUI.showStatusMessage("Draw request declined.");
                    break;
                    
                case "PONG":
                    // Ping response received
                    break;
                    
                default:
                    System.out.println("Unknown server command: " + command);
                    break;
            }
        });
    }
    
    public void sendMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isConnected && out != null) {
            String moveData = fromRow + " " + fromCol + " " + toRow + " " + toCol;
            out.println("MOVE " + moveData);
        }
    }
    
    public void sendChat(String message) {
        if (isConnected && out != null) {
            out.println("CHAT " + message);
        }
    }
    
    public void sendResign() {
        if (isConnected && out != null) {
            out.println("RESIGN");
        }
    }
    
    public void sendDrawRequest() {
        if (isConnected && out != null) {
            out.println("DRAW_REQUEST");
        }
    }
    
    public void sendDrawResponse(boolean accepted) {
        if (isConnected && out != null) {
            out.println(accepted ? "DRAW_ACCEPT" : "DRAW_DECLINE");
        }
    }
    
    public void sendPing() {
        if (isConnected && out != null) {
            out.println("PING");
        }
    }
    
    public void disconnect() {
        isConnected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
        
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public PieceColor getPlayerColor() {
        return playerColor;
    }
}
