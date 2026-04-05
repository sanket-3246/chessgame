import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String playerName;
    private ChessServer server;
    private PieceColor playerColor;
    private boolean isConnected;
    
    public ClientHandler(Socket socket, String playerName, ChessServer server) {
        this.socket = socket;
        this.playerName = playerName;
        this.server = server;
        this.isConnected = true;
        
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            System.err.println("Error setting up client handler: " + e.getMessage());
            isConnected = false;
        }
    }
    
    @Override
    public void run() {
        try {
            String inputLine;
            while (isConnected && (inputLine = in.readLine()) != null) {
                processMessage(inputLine);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.err.println("Error reading from client: " + e.getMessage());
            }
        } finally {
            disconnect();
        }
    }
    
    private void processMessage(String message) {
        System.out.println(playerName + " sent: " + message);
        
        String[] parts = message.split(" ", 2);
        String command = parts[0];
        
        switch (command) {
            case "MOVE":
                if (parts.length > 1) {
                    server.handleMove(this, parts[1]);
                }
                break;
                
            case "CHAT":
                if (parts.length > 1) {
                    server.handleChat(this, parts[1]);
                }
                break;
                
            case "RESIGN":
                server.handleResignation(this);
                break;
                
            case "DRAW_REQUEST":
                server.handleDrawRequest(this);
                break;
                
            case "DRAW_ACCEPT":
                server.handleDrawResponse(this, true);
                break;
                
            case "DRAW_DECLINE":
                server.handleDrawResponse(this, false);
                break;
                
            case "PING":
                sendMessage("PONG");
                break;
                
            default:
                System.out.println("Unknown command: " + command);
                break;
        }
    }
    
    public void sendMessage(String message) {
        if (isConnected && out != null) {
            out.println(message);
        }
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public PieceColor getColor() {
        return playerColor;
    }
    
    public void setColor(PieceColor color) {
        this.playerColor = color;
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    private void disconnect() {
        isConnected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing client connection: " + e.getMessage());
        }
        
        server.handleDisconnect(this);
    }
}
