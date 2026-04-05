import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ChessServer {
    private static final int PORT = 5000;
    private ServerSocket serverSocket;
    private ExecutorService executor;
    private ClientHandler player1;
    private ClientHandler player2;
    private boolean isGameActive;
    
    public ChessServer() {
        executor = Executors.newFixedThreadPool(2);
        isGameActive = false;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Chess Server started on port " + PORT);
            System.out.println("Waiting for players to connect...");
            
            // Wait for two players
            Socket player1Socket = serverSocket.accept();
            player1 = new ClientHandler(player1Socket, "Player 1", this);
            executor.execute(player1);
            System.out.println("Player 1 connected");
            
            Socket player2Socket = serverSocket.accept();
            player2 = new ClientHandler(player2Socket, "Player 2", this);
            executor.execute(player2);
            System.out.println("Player 2 connected");
            
            // Start the game
            initializeGame();
            
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }
    
    private void initializeGame() {
        isGameActive = true;
        System.out.println("Game started!");
        
        // Assign colors
        player1.setColor(PieceColor.WHITE);
        player2.setColor(PieceColor.BLACK);
        
        // Send initial game state
        player1.sendMessage("START WHITE");
        player2.sendMessage("START BLACK");
        
        // Notify who goes first
        player1.sendMessage("MESSAGE Your turn (White)");
        player2.sendMessage("MESSAGE Waiting for opponent (Black)");
    }
    
    public void handleMove(ClientHandler sender, String moveData) {
        if (!isGameActive) return;
        
        ClientHandler receiver = (sender == player1) ? player2 : player1;
        
        System.out.println(sender.getPlayerName() + " move: " + moveData);
        
        // Forward move to opponent
        receiver.sendMessage("MOVE " + moveData);
        
        // Update turn indicators
        if (sender == player1) {
            player1.sendMessage("MESSAGE Waiting for opponent");
            player2.sendMessage("MESSAGE Your turn");
        } else {
            player2.sendMessage("MESSAGE Waiting for opponent");
            player1.sendMessage("MESSAGE Your turn");
        }
    }
    
    public void handleChat(ClientHandler sender, String message) {
        if (!isGameActive) return;
        
        ClientHandler receiver = (sender == player1) ? player2 : player1;
        receiver.sendMessage("CHAT " + sender.getPlayerName() + ": " + message);
    }
    
    public void handleDisconnect(ClientHandler disconnectedPlayer) {
        System.out.println(disconnectedPlayer.getPlayerName() + " disconnected");
        
        if (isGameActive) {
            ClientHandler remainingPlayer = (disconnectedPlayer == player1) ? player2 : player1;
            if (remainingPlayer != null) {
                remainingPlayer.sendMessage("OPPONENT_DISCONNECTED");
                remainingPlayer.sendMessage("MESSAGE Opponent disconnected. Game over.");
            }
        }
        
        isGameActive = false;
    }
    
    public void handleResignation(ClientHandler resigningPlayer) {
        if (!isGameActive) return;
        
        ClientHandler winner = (resigningPlayer == player1) ? player2 : player1;
        String winnerColor = (winner == player1) ? "White" : "Black";
        
        System.out.println(resigningPlayer.getPlayerName() + " resigned");
        
        resigningPlayer.sendMessage("RESIGN_ACCEPTED");
        resigningPlayer.sendMessage("MESSAGE You resigned. " + winnerColor + " wins!");
        
        winner.sendMessage("OPPONENT_RESIGNED");
        winner.sendMessage("MESSAGE Opponent resigned. You win!");
        
        isGameActive = false;
    }
    
    public void handleDrawRequest(ClientHandler requestingPlayer) {
        if (!isGameActive) return;
        
        ClientHandler otherPlayer = (requestingPlayer == player1) ? player2 : player1;
        otherPlayer.sendMessage("DRAW_REQUEST");
        otherPlayer.sendMessage("MESSAGE Opponent requests a draw. Type 'accept' to accept.");
    }
    
    public void handleDrawResponse(ClientHandler respondingPlayer, boolean accepted) {
        if (!isGameActive) return;
        
        ClientHandler requestingPlayer = (respondingPlayer == player1) ? player2 : player1;
        
        if (accepted) {
            requestingPlayer.sendMessage("DRAW_ACCEPTED");
            requestingPlayer.sendMessage("MESSAGE Draw accepted. Game ended in a draw.");
            respondingPlayer.sendMessage("DRAW_ACCEPTED");
            respondingPlayer.sendMessage("MESSAGE Draw accepted. Game ended in a draw.");
            isGameActive = false;
        } else {
            requestingPlayer.sendMessage("DRAW_DECLINED");
            requestingPlayer.sendMessage("MESSAGE Opponent declined draw request.");
        }
    }
    
    public void stop() {
        try {
            isGameActive = false;
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            if (executor != null) {
                executor.shutdown();
            }
            System.out.println("Server stopped");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        ChessServer server = new ChessServer();
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        
        server.start();
    }
}
