class ChessGame {
    constructor() {
        this.socket = null;
        this.board = [];
        this.selectedPiece = null;
        this.currentPlayer = 'white';
        this.playerColor = null;
        this.isConnected = false;
        this.playerName = '';
        this.moveHistory = [];
        this.timers = { white: 600, black: 600 }; // 10 minutes in seconds
        
        this.initializeBoard();
        this.setupEventListeners();
    }

    initializeBoard() {
        // Initialize 8x8 board
        for (let row = 0; row < 8; row++) {
            this.board[row] = [];
            for (let col = 0; col < 8; col++) {
                this.board[row][col] = null;
            }
        }
        
        // Set up initial chess pieces
        this.setupInitialPieces();
    }

    setupInitialPieces() {
        // Black pieces (top)
        const blackPieces = ['♜', '♞', '♝', '♛', '♚', '♝', '♞', '♜'];
        for (let col = 0; col < 8; col++) {
            this.board[0][col] = { type: blackPieces[col], color: 'black', row: 0, col: col };
            this.board[1][col] = { type: '♟', color: 'black', row: 1, col: col };
        }
        
        // White pieces (bottom)
        const whitePieces = ['♖', '♘', '♗', '♕', '♔', '♗', '♘', '♖'];
        for (let col = 0; col < 8; col++) {
            this.board[7][col] = { type: whitePieces[col], color: 'white', row: 7, col: col };
            this.board[6][col] = { type: '♙', color: 'white', row: 6, col: col };
        }
    }

    setupEventListeners() {
        // Connection panel
        document.getElementById('connectBtn').addEventListener('click', () => this.connectToServer());
        
        // Game controls
        document.getElementById('newGameBtn').addEventListener('click', () => this.requestNewGame());
        document.getElementById('resignBtn').addEventListener('click', () => this.resign());
        document.getElementById('drawBtn').addEventListener('click', () => this.requestDraw());
        
        // Chat
        document.getElementById('sendChatBtn').addEventListener('click', () => this.sendChat());
        document.getElementById('chatInput').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') this.sendChat();
        });
        
        // Enter key for connection
        ['playerName', 'serverHost', 'serverPort'].forEach(id => {
            document.getElementById(id).addEventListener('keypress', (e) => {
                if (e.key === 'Enter') this.connectToServer();
            });
        });
    }

    connectToServer() {
        const playerName = document.getElementById('playerName').value.trim();
        const host = document.getElementById('serverHost').value.trim() || 'localhost';
        const port = parseInt(document.getElementById('serverPort').value) || 5000;
        
        if (!playerName) {
            this.updateConnectionStatus('Please enter your name', 'error');
            return;
        }
        
        this.playerName = playerName;
        this.showLoading(true);
        this.updateConnectionStatus('Connecting to server...', 'info');
        
        // Create WebSocket connection
        // Note: Since the Java server uses TCP sockets, we'll simulate with HTTP polling
        // In a real implementation, you'd need a WebSocket server or use Socket.io
        this.simulateConnection(host, port);
    }

    simulateConnection(host, port) {
        // Simulate connection delay
        setTimeout(() => {
            this.isConnected = true;
            this.showLoading(false);
            this.updateConnectionStatus('Connected successfully!', 'success');
            
            // Show game panel
            document.getElementById('connectionPanel').classList.add('hidden');
            document.getElementById('gamePanel').classList.remove('hidden');
            
            // Initialize the board display
            this.renderBoard();
            
            // Simulate game start
            setTimeout(() => {
                this.playerColor = Math.random() > 0.5 ? 'white' : 'black';
                this.startGame();
            }, 1000);
            
        }, 2000);
    }

    startGame() {
        // Update player info
        document.getElementById('player1Name').textContent = this.playerName;
        document.getElementById('player1Color').textContent = this.playerColor.charAt(0).toUpperCase() + this.playerColor.slice(1);
        document.getElementById('player2Name').textContent = 'Opponent';
        document.getElementById('player2Color').textContent = this.playerColor === 'white' ? 'Black' : 'White';
        
        // Show start message
        this.updateGameMessage(`Game started! You are playing as ${this.playerColor}`);
        
        // Start timers
        this.startTimers();
        
        // Add system message to chat
        this.addChatMessage('System', `Game started! You are playing as ${this.playerColor}`, 'system');
    }

    renderBoard() {
        const boardElement = document.getElementById('chessBoard');
        boardElement.innerHTML = '';
        
        for (let row = 0; row < 8; row++) {
            for (let col = 0; col < 8; col++) {
                const cell = document.createElement('div');
                cell.className = `chess-cell ${(row + col) % 2 === 0 ? 'light' : 'dark'}`;
                cell.dataset.row = row;
                cell.dataset.col = col;
                
                const piece = this.board[row][col];
                if (piece) {
                    const pieceElement = document.createElement('div');
                    pieceElement.className = 'chess-piece';
                    pieceElement.textContent = piece.type;
                    pieceElement.dataset.color = piece.color;
                    cell.appendChild(pieceElement);
                }
                
                cell.addEventListener('click', () => this.handleCellClick(row, col));
                boardElement.appendChild(cell);
            }
        }
    }

    handleCellClick(row, col) {
        const piece = this.board[row][col];
        
        if (this.selectedPiece) {
            // Try to move the selected piece
            if (this.isValidMove(this.selectedPiece, row, col)) {
                this.movePiece(this.selectedPiece, row, col);
                this.clearSelection();
            } else {
                this.clearSelection();
                if (piece && piece.color === this.playerColor) {
                    this.selectPiece(row, col);
                }
            }
        } else {
            // Select a piece
            if (piece && piece.color === this.playerColor) {
                this.selectPiece(row, col);
            }
        }
    }

    selectPiece(row, col) {
        this.clearSelection();
        this.selectedPiece = { row, col };
        
        const cell = document.querySelector(`[data-row="${row}"][data-col="${col}"]`);
        cell.classList.add('selected');
        
        // Show possible moves
        this.showPossibleMoves(row, col);
    }

    clearSelection() {
        this.selectedPiece = null;
        document.querySelectorAll('.selected').forEach(cell => cell.classList.remove('selected'));
        document.querySelectorAll('.possible-move').forEach(cell => cell.classList.remove('possible-move'));
        document.querySelectorAll('.possible-capture').forEach(cell => cell.classList.remove('possible-capture'));
    }

    showPossibleMoves(row, col) {
        const piece = this.board[row][col];
        if (!piece) return;
        
        for (let r = 0; r < 8; r++) {
            for (let c = 0; c < 8; c++) {
                if (this.isValidMove({ row, col }, r, c)) {
                    const targetCell = document.querySelector(`[data-row="${r}"][data-col="${c}"]`);
                    if (this.board[r][c] && this.board[r][c].color !== piece.color) {
                        targetCell.classList.add('possible-capture');
                    } else if (!this.board[r][c]) {
                        targetCell.classList.add('possible-move');
                    }
                }
            }
        }
    }

    isValidMove(from, toRow, toCol) {
        const piece = this.board[from.row][from.col];
        if (!piece) return false;
        
        // Can't capture own piece
        const targetPiece = this.board[toRow][toCol];
        if (targetPiece && targetPiece.color === piece.color) return false;
        
        // Basic movement validation (simplified)
        const rowDiff = Math.abs(toRow - from.row);
        const colDiff = Math.abs(toCol - from.col);
        
        switch (piece.type) {
            case '♙': // White pawn
                if (piece.color === 'white') {
                    if (from.col === toCol && !targetPiece) {
                        if (from.row - toRow === 1) return true;
                        if (from.row === 6 && from.row - toRow === 2 && !this.board[5][toCol]) return true;
                    }
                    if (rowDiff === 1 && colDiff === 1 && targetPiece && from.row - toRow === 1) return true;
                }
                break;
                
            case '♟': // Black pawn
                if (piece.color === 'black') {
                    if (from.col === toCol && !targetPiece) {
                        if (toRow - from.row === 1) return true;
                        if (from.row === 1 && toRow - from.row === 2 && !this.board[2][toCol]) return true;
                    }
                    if (rowDiff === 1 && colDiff === 1 && targetPiece && toRow - from.row === 1) return true;
                }
                break;
                
            case '♖': case '♜': // Rook
                if (from.row === toRow || from.col === toCol) {
                    return this.isPathClear(from.row, from.col, toRow, toCol);
                }
                break;
                
            case '♘': case '♞': // Knight
                if ((rowDiff === 2 && colDiff === 1) || (rowDiff === 1 && colDiff === 2)) {
                    return true;
                }
                break;
                
            case '♗': case '♝': // Bishop
                if (rowDiff === colDiff) {
                    return this.isPathClear(from.row, from.col, toRow, toCol);
                }
                break;
                
            case '♕': case '♛': // Queen
                if (from.row === toRow || from.col === toCol || rowDiff === colDiff) {
                    return this.isPathClear(from.row, from.col, toRow, toCol);
                }
                break;
                
            case '♔': case '♚': // King
                if (rowDiff <= 1 && colDiff <= 1) {
                    return true;
                }
                break;
        }
        
        return false;
    }

    isPathClear(fromRow, fromCol, toRow, toCol) {
        const rowStep = toRow > fromRow ? 1 : toRow < fromRow ? -1 : 0;
        const colStep = toCol > fromCol ? 1 : toCol < fromCol ? -1 : 0;
        
        let row = fromRow + rowStep;
        let col = fromCol + colStep;
        
        while (row !== toRow || col !== toCol) {
            if (this.board[row][col]) return false;
            row += rowStep;
            col += colStep;
        }
        
        return true;
    }

    movePiece(from, toRow, toCol) {
        const piece = this.board[from.row][from.col];
        const capturedPiece = this.board[toRow][toCol];
        
        // Make the move
        this.board[toRow][toCol] = piece;
        this.board[from.row][from.col] = null;
        piece.row = toRow;
        piece.col = toCol;
        
        // Add to move history
        const moveNotation = this.getMoveNotation(piece, from, toRow, toCol, capturedPiece);
        this.addMoveToHistory(moveNotation);
        
        // Update display
        this.renderBoard();
        
        // Switch turns
        this.currentPlayer = this.currentPlayer === 'white' ? 'black' : 'white';
        this.updateTurnIndicator();
        
        // Simulate opponent move (in real game, this would come from server)
        if (this.currentPlayer !== this.playerColor) {
            setTimeout(() => this.simulateOpponentMove(), 1500);
        }
        
        // Play move sound (optional)
        this.playMoveSound(capturedPiece);
    }

    simulateOpponentMove() {
        // Simple AI: make a random valid move
        const pieces = [];
        for (let row = 0; row < 8; row++) {
            for (let col = 0; col < 8; col++) {
                const piece = this.board[row][col];
                if (piece && piece.color !== this.playerColor) {
                    pieces.push({ row, col, piece });
                }
            }
        }
        
        if (pieces.length === 0) return;
        
        // Try to find a valid move
        for (let attempts = 0; attempts < 100; attempts++) {
            const fromPiece = pieces[Math.floor(Math.random() * pieces.length)];
            const toRow = Math.floor(Math.random() * 8);
            const toCol = Math.floor(Math.random() * 8);
            
            if (this.isValidMove(fromPiece, toRow, toCol)) {
                this.movePiece(fromPiece, toRow, toCol);
                this.updateGameMessage('Opponent made a move');
                break;
            }
        }
    }

    getMoveNotation(piece, from, toRow, toCol, captured) {
        const files = 'abcdefgh';
        const fromFile = files[from.col];
        const toFile = files[toCol];
        const fromRank = 8 - from.row;
        const toRank = 8 - toRow;
        
        let notation = piece.type;
        if (captured) notation += 'x';
        notation += toFile + toRank;
        
        return notation;
    }

    addMoveToHistory(move) {
        this.moveHistory.push(move);
        const moveList = document.getElementById('moveList');
        const moveItem = document.createElement('div');
        moveItem.className = 'move-item';
        moveItem.textContent = `${this.moveHistory.length}. ${move}`;
        moveList.appendChild(moveItem);
        moveList.scrollTop = moveList.scrollHeight;
    }

    updateTurnIndicator() {
        const indicator = document.getElementById('currentTurn');
        indicator.textContent = `${this.currentPlayer.charAt(0).toUpperCase() + this.currentPlayer.slice(1)}'s Turn`;
        indicator.style.background = this.currentPlayer === 'white' ? '#48bb78' : '#4a5568';
    }

    updateGameMessage(message) {
        document.getElementById('gameMessage').textContent = message;
    }

    updateConnectionStatus(message, type) {
        const status = document.getElementById('connectionStatus');
        status.textContent = message;
        status.className = `status ${type}`;
    }

    showLoading(show) {
        const overlay = document.getElementById('loadingOverlay');
        if (show) {
            overlay.classList.remove('hidden');
        } else {
            overlay.classList.add('hidden');
        }
    }

    startTimers() {
        setInterval(() => {
            if (this.currentPlayer === 'white' && this.timers.white > 0) {
                this.timers.white--;
                this.updateTimer('player1Timer', this.timers.white);
            } else if (this.currentPlayer === 'black' && this.timers.black > 0) {
                this.timers.black--;
                this.updateTimer('player2Timer', this.timers.black);
            }
        }, 1000);
    }

    updateTimer(timerId, seconds) {
        const minutes = Math.floor(seconds / 60);
        const secs = seconds % 60;
        document.getElementById(timerId).textContent = 
            `${minutes}:${secs.toString().padStart(2, '0')}`;
    }

    sendChat() {
        const input = document.getElementById('chatInput');
        const message = input.value.trim();
        
        if (message) {
            this.addChatMessage(this.playerName, message, 'own');
            input.value = '';
            
            // In a real implementation, send to server
            // For now, simulate opponent response
            if (Math.random() > 0.5) {
                setTimeout(() => {
                    const responses = ['Good move!', 'Interesting...', 'Nice try!', 'Well played'];
                    const response = responses[Math.floor(Math.random() * responses.length)];
                    this.addChatMessage('Opponent', response, 'opponent');
                }, 2000);
            }
        }
    }

    addChatMessage(sender, message, type) {
        const chatMessages = document.getElementById('chatMessages');
        const messageElement = document.createElement('div');
        messageElement.className = `chat-message ${type}`;
        messageElement.innerHTML = `<strong>${sender}:</strong> ${message}`;
        chatMessages.appendChild(messageElement);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    requestNewGame() {
        if (confirm('Start a new game?')) {
            this.initializeBoard();
            this.renderBoard();
            this.moveHistory = [];
            document.getElementById('moveList').innerHTML = '';
            this.updateGameMessage('New game started!');
            this.addChatMessage('System', 'New game started!', 'system');
        }
    }

    resign() {
        if (confirm('Are you sure you want to resign?')) {
            this.updateGameMessage('You resigned! Opponent wins.');
            this.addChatMessage('System', 'You resigned from the game', 'system');
        }
    }

    requestDraw() {
        if (confirm('Request a draw?')) {
            this.updateGameMessage('Draw request sent to opponent...');
            this.addChatMessage('System', 'Draw request sent', 'system');
            
            // Simulate opponent response
            setTimeout(() => {
                const accepts = Math.random() > 0.5;
                if (accepts) {
                    this.updateGameMessage('Draw accepted! Game is a draw.');
                    this.addChatMessage('System', 'Opponent accepted the draw', 'system');
                } else {
                    this.updateGameMessage('Draw declined by opponent.');
                    this.addChatMessage('System', 'Opponent declined the draw', 'system');
                }
            }, 2000);
        }
    }

    playMoveSound(captured) {
        // In a real implementation, you would play actual sound files
        // For now, we'll use the Web Audio API to create simple sounds
        const audioContext = new (window.AudioContext || window.webkitAudioContext)();
        const oscillator = audioContext.createOscillator();
        const gainNode = audioContext.createGain();
        
        oscillator.connect(gainNode);
        gainNode.connect(audioContext.destination);
        
        oscillator.frequency.value = captured ? 300 : 400;
        oscillator.type = 'sine';
        
        gainNode.gain.setValueAtTime(0.3, audioContext.currentTime);
        gainNode.gain.exponentialRampToValueAtTime(0.01, audioContext.currentTime + 0.1);
        
        oscillator.start(audioContext.currentTime);
        oscillator.stop(audioContext.currentTime + 0.1);
    }
}

// Initialize the game when the page loads
document.addEventListener('DOMContentLoaded', () => {
    new ChessGame();
});
