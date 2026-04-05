# Multiplayer Chess Game

A complete multiplayer chess game built with JavaFX and socket programming.

## Features

### ✅ Core Features
- **Full Chess Rules**: All standard chess piece movements and rules
- **Multiplayer Support**: Real-time multiplayer over network
- **Beautiful UI**: Modern JavaFX interface with animations
- **Move Validation**: Complete chess logic with legal move checking
- **Game Timer**: Countdown timer for each player (10 minutes)

### 🎨 Visual Features
- **Animated Moves**: Smooth piece movement animations
- **Hover Effects**: Interactive cell highlighting
- **Move Highlighting**: Visual feedback for last move
- **Possible Moves**: Green dots showing valid moves
- **Dark Mode**: Toggle between light and dark themes
- **Sound Effects**: Move and capture sounds (optional)

### 🌐 Network Features
- **Real-time Multiplayer**: Play with friends over LAN/internet
- **Chat System**: In-game chat with opponent
- **Game Status**: Connection status and opponent status
- **Draw Requests**: Offer/accept draw proposals
- **Resignation**: Resign from game
- **Reconnection**: Handle network disconnections gracefully

### 🎮 Game Features
- **Move History**: Complete record of all moves
- **Player Timers**: Individual countdown for each player
- **Turn Indicators**: Clear visual indication of current turn
- **Game Controls**: New game, resign, draw buttons
- **Status Messages**: Real-time game status updates

## Project Structure

```
ChessGame/
├── client/
│    ├── ChessUI.java              # Basic UI implementation
│    ├── EnhancedChessUI.java      # Enhanced UI with animations
│    ├── Board.java                # Chess board logic
│    ├── Piece.java                # Chess piece definitions
│    ├── GameController.java       # Game rules and validation
│    └── NetworkClient.java        # Network communication
│
├── server/
│    ├── ChessServer.java          # Main server implementation
│    └── ClientHandler.java        # Handles individual client connections
│
└── resources/
     ├── images/                   # Chess piece images (PNG)
     └── sounds/                   # Sound effects (MP3)
```

## How to Run

### Prerequisites
- Java 11 or higher
- JavaFX SDK
- IDE (IntelliJ IDEA or Eclipse recommended)

### 1. Start the Server
```bash
cd ChessGame/server
javac *.java
java ChessServer
```
The server will start on port 5000 and wait for 2 players to connect.

### 2. Start Client Applications
Open two separate terminals and run:
```bash
cd ChessGame/client
javac -cp ".;path/to/javafx/lib/*" *.java
java -cp ".;path/to/javafx/lib/*" EnhancedChessUI
```

### 3. Connect to Server
1. Choose "Multiplayer" mode
2. Enter server details (default: localhost, port 5000)
3. Enter your player name
4. Wait for opponent to connect
5. Start playing!

## Game Controls

### Mouse Controls
- **Click Piece**: Select a piece to move
- **Click Destination**: Move selected piece
- **Hover**: Highlight cells and show possible moves

### Buttons
- **New Game**: Start a fresh game
- **Resign**: Give up and lose the game
- **Draw**: Offer a draw to opponent

### Chat
- Type messages in the chat input field
- Press Enter or click "Send" to send messages

## Chess Rules Implemented

### Basic Movement
- **Pawn**: Forward 1 square (2 on first move), diagonal capture
- **Rook**: Horizontal or vertical any distance
- **Knight**: L-shape (2+1 squares)
- **Bishop**: Diagonal any distance
- **Queen**: Combination of rook and bishop
- **King**: One square in any direction

### Special Rules (Planned)
- [ ] Castling
- [ ] En Passant
- [ ] Pawn Promotion
- [ ] Check and Checkmate detection

## Network Protocol

### Server Commands
- `START [COLOR]`: Game started with assigned color
- `MOVE [fromRow] [fromCol] [toRow] [toCol]`: Opponent move
- `MESSAGE [text]`: Status message from server
- `CHAT [message]`: Chat message from opponent
- `OPPONENT_DISCONNECTED`: Opponent left the game
- `OPPONENT_RESIGNED`: Opponent resigned
- `DRAW_REQUEST`: Opponent requests draw
- `DRAW_ACCEPTED/DRAW_DECLINED`: Draw response

### Client Commands
- `MOVE [fromRow] [fromCol] [toRow] [toCol]`: Send move to server
- `CHAT [message]`: Send chat message
- `RESIGN`: Resign from game
- `DRAW_REQUEST`: Request a draw
- `DRAW_ACCEPT/DRAW_DECLINE`: Respond to draw request
- `PING`: Keep-alive ping

## Customization

### Adding Piece Images
Place PNG images in `resources/images/` with naming convention:
- `white_pawn.png`, `black_pawn.png`
- `white_rook.png`, `black_rook.png`
- `white_knight.png`, `black_knight.png`
- `white_bishop.png`, `black_bishop.png`
- `white_queen.png`, `black_queen.png`
- `white_king.png`, `black_king.png`

### Adding Sound Effects
Place MP3 files in `resources/sounds/`:
- `move.mp3`: Piece movement sound
- `capture.mp3`: Piece capture sound

### Configuration
- **Port**: Change `PORT` constant in `ChessServer.java`
- **Timer**: Modify `player1Time` and `player2Time` in `EnhancedChessUI.java`
- **Board Colors**: Adjust color constants in UI classes

## Troubleshooting

### Common Issues

1. **JavaFX Not Found**
   - Ensure JavaFX SDK is properly installed
   - Add JavaFX libraries to classpath
   - Use correct VM arguments: `--module-path /path/to/javafx/sdk/lib --add-modules javafx.controls,javafx.fxml`

2. **Connection Refused**
   - Check if server is running
   - Verify port number (default: 5000)
   - Check firewall settings

3. **Images Not Loading**
   - Verify image files exist in correct directory
   - Check file naming convention
   - Ensure file paths are correct

4. **Sound Not Working**
   - Install JavaFX Media module
   - Check if sound files exist
   - Verify file format (MP3 supported)

## Future Enhancements

### Planned Features
- [ ] Check and Checkmate detection
- [ ] Castling implementation
- [ ] En Passant moves
- [ ] Pawn promotion
- [ ] Game replay system
- [ ] AI opponent (single player)
- [ ] Tournament mode
- [ ] Leaderboard system
- [ ] Save/Load games
- [ ] Custom board themes
- [ ] Mobile version

### Performance Improvements
- [ ] Optimize network protocol
- [ ] Add compression for large data
- [ ] Implement UDP for real-time updates
- [ ] Cache piece images
- [ ] Lazy loading for resources

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is open source and available under the MIT License.

## Support

For issues and questions:
- Check the troubleshooting section
- Review the code comments
- Test with different Java/JavaFX versions
- Verify network connectivity

---

**Enjoy playing chess! ♔♕♖♗♘♙**
