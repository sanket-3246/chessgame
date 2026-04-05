import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ConsoleChessClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    private String playerName;
    private boolean isConnected = false;

    public ConsoleChessClient() {
        scanner = new Scanner(System.in);
    }

    public void connectToServer(String host, int port) {
        try {
            socket = new Socket(host, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            isConnected = true;
            
            System.out.println("Connected to chess server at " + host + ":" + port);
            
            // Start listening for server messages
            new Thread(this::listenToServer).start();
            
        } catch (IOException e) {
            System.out.println("Failed to connect to server: " + e.getMessage());
        }
    }

    private void listenToServer() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                handleServerMessage(message);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.out.println("Lost connection to server: " + e.getMessage());
            }
        }
    }

    private void handleServerMessage(String message) {
        System.out.println("Server: " + message);
        
        if (message.startsWith("START")) {
            String[] parts = message.split(" ");
            String color = parts.length > 1 ? parts[1] : "UNKNOWN";
            System.out.println("Game started! You are playing as " + color);
        }
    }

    public void sendMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (isConnected) {
            out.println("MOVE " + fromRow + " " + fromCol + " " + toRow + " " + toCol);
        }
    }

    public void sendChat(String message) {
        if (isConnected) {
            out.println("CHAT " + message);
        }
    }

    public void resign() {
        if (isConnected) {
            out.println("RESIGN");
        }
    }

    public void requestDraw() {
        if (isConnected) {
            out.println("DRAW_REQUEST");
        }
    }

    public void disconnect() {
        isConnected = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing connection: " + e.getMessage());
        }
    }

    public void start() {
        System.out.println("=== Console Chess Client ===");
        System.out.print("Enter your name: ");
        playerName = scanner.nextLine();
        
        System.out.print("Enter server host (default: localhost): ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) {
            host = "localhost";
        }
        
        System.out.print("Enter server port (default: 5000): ");
        String portStr = scanner.nextLine().trim();
        int port = 5000;
        if (!portStr.isEmpty()) {
            try {
                port = Integer.parseInt(portStr);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port, using 5000");
            }
        }
        
        connectToServer(host, port);
        
        if (isConnected) {
            System.out.println("\nCommands:");
            System.out.println("  move <fromRow> <fromCol> <toRow> <toCol> - Make a move");
            System.out.println("  chat <message> - Send chat message");
            System.out.println("  resign - Resign from game");
            System.out.println("  draw - Request a draw");
            System.out.println("  quit - Exit the game");
            System.out.println("\nWaiting for game to start...");
            
            String input;
            while (isConnected && !(input = scanner.nextLine()).equalsIgnoreCase("quit")) {
                handleUserInput(input);
            }
        }
        
        disconnect();
        System.out.println("Goodbye!");
    }

    private void handleUserInput(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        if (parts.length == 0) return;
        
        String command = parts[0].toLowerCase();
        
        switch (command) {
            case "move":
                if (parts.length > 1) {
                    String[] moveParts = parts[1].split("\\s+");
                    if (moveParts.length == 4) {
                        try {
                            int fromRow = Integer.parseInt(moveParts[0]);
                            int fromCol = Integer.parseInt(moveParts[1]);
                            int toRow = Integer.parseInt(moveParts[2]);
                            int toCol = Integer.parseInt(moveParts[3]);
                            sendMove(fromRow, fromCol, toRow, toCol);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid move format. Use: move <fromRow> <fromCol> <toRow> <toCol>");
                        }
                    } else {
                        System.out.println("Invalid move format. Use: move <fromRow> <fromCol> <toRow> <toCol>");
                    }
                } else {
                    System.out.println("Usage: move <fromRow> <fromCol> <toRow> <toCol>");
                }
                break;
                
            case "chat":
                if (parts.length > 1) {
                    sendChat(parts[1]);
                } else {
                    System.out.println("Usage: chat <message>");
                }
                break;
                
            case "resign":
                resign();
                break;
                
            case "draw":
                requestDraw();
                break;
                
            default:
                System.out.println("Unknown command: " + command);
                System.out.println("Available commands: move, chat, resign, draw, quit");
                break;
        }
    }

    public static void main(String[] args) {
        ConsoleChessClient client = new ConsoleChessClient();
        client.start();
    }
}
