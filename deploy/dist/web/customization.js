// Chess Game Customization Module
class ChessGameCustomizer {
    constructor() {
        this.settings = {
            siteName: 'Multiplayer Chess Game',
            siteDescription: 'Play chess online with friends',
            author: 'Chess Game Developer',
            theme: 'default',
            enableAnalytics: true,
            enableSound: true,
            enableChat: true,
            gameTimer: 600, // 10 minutes
            allowSpectators: false
        };
        
        this.loadCustomizations();
    }

    loadCustomizations() {
        // Load saved settings from localStorage
        const saved = localStorage.getItem('chessGameSettings');
        if (saved) {
            this.settings = { ...this.settings, ...JSON.parse(saved) };
        }
        
        // Apply customizations
        this.applyCustomizations();
    }

    applyCustomizations() {
        // Update page title
        document.title = this.settings.siteName;
        
        // Update meta tags
        this.updateMetaTags();
        
        // Apply theme
        this.applyTheme();
        
        // Initialize analytics
        if (this.settings.enableAnalytics) {
            this.initializeAnalytics();
        }
        
        // Add custom CSS
        this.addCustomStyles();
    }

    updateMetaTags() {
        // Update or create meta tags
        this.setMetaTag('description', this.settings.siteDescription);
        this.setMetaTag('author', this.settings.author);
        this.setMetaTag('keywords', 'chess, multiplayer, online game, play chess');
        
        // Open Graph tags for social sharing
        this.setMetaProperty('og:title', this.settings.siteName);
        this.setMetaProperty('og:description', this.settings.siteDescription);
        this.setMetaProperty('og:type', 'website');
        this.setMetaProperty('og:image', 'https://reliable-vacherin-cb02f7.netlify.app/chess-preview.png');
        
        // Twitter Card tags
        this.setMetaName('twitter:card', 'summary_large_image');
        this.setMetaName('twitter:title', this.settings.siteName);
        this.setMetaName('twitter:description', this.settings.siteDescription);
    }

    setMetaTag(name, content) {
        let meta = document.querySelector(`meta[name="${name}"]`);
        if (!meta) {
            meta = document.createElement('meta');
            meta.name = name;
            document.head.appendChild(meta);
        }
        meta.content = content;
    }

    setMetaProperty(property, content) {
        let meta = document.querySelector(`meta[property="${property}"]`);
        if (!meta) {
            meta = document.createElement('meta');
            meta.setAttribute('property', property);
            document.head.appendChild(meta);
        }
        meta.content = content;
    }

    setMetaName(name, content) {
        let meta = document.querySelector(`meta[name="${name}"]`);
        if (!meta) {
            meta = document.createElement('meta');
            meta.name = name;
            document.head.appendChild(meta);
        }
        meta.content = content;
    }

    applyTheme() {
        const body = document.body;
        body.className = body.className.replace(/theme-\w+/g, '');
        body.classList.add(`theme-${this.settings.theme}`);
        
        // Apply custom theme colors
        if (this.settings.theme === 'dark') {
            this.applyDarkTheme();
        } else if (this.settings.theme === 'blue') {
            this.applyBlueTheme();
        }
    }

    applyDarkTheme() {
        const style = document.createElement('style');
        style.textContent = `
            body.theme-dark {
                background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
            }
            .panel {
                background: #0f3460;
                color: #e8e8e8;
            }
            .chess-cell.light {
                background: #e8e8e8;
            }
            .chess-cell.dark {
                background: #4a4a4a;
            }
        `;
        document.head.appendChild(style);
    }

    applyBlueTheme() {
        const style = document.createElement('style');
        style.textContent = `
            body.theme-blue {
                background: linear-gradient(135deg, #667eea 0%, #4c51bf 100%);
            }
            .player-card {
                background: linear-gradient(135deg, #4299e1, #3182ce);
            }
        `;
        document.head.appendChild(style);
    }

    addCustomStyles() {
        const customCSS = `
            /* Custom animations */
            @keyframes pieceAppear {
                from { transform: scale(0) rotate(180deg); opacity: 0; }
                to { transform: scale(1) rotate(0deg); opacity: 1; }
            }
            
            .chess-piece {
                animation: pieceAppear 0.3s ease-out;
            }
            
            /* Custom scrollbar */
            .chat-messages::-webkit-scrollbar,
            .move-list::-webkit-scrollbar {
                width: 6px;
            }
            
            .chat-messages::-webkit-scrollbar-track,
            .move-list::-webkit-scrollbar-track {
                background: #f1f1f1;
                border-radius: 3px;
            }
            
            .chat-messages::-webkit-scrollbar-thumb,
            .move-list::-webkit-scrollbar-thumb {
                background: #888;
                border-radius: 3px;
            }
            
            /* Floating action button */
            .fab {
                position: fixed;
                bottom: 20px;
                right: 20px;
                width: 56px;
                height: 56px;
                background: #667eea;
                color: white;
                border: none;
                border-radius: 50%;
                font-size: 24px;
                cursor: pointer;
                box-shadow: 0 4px 12px rgba(0,0,0,0.3);
                transition: all 0.3s;
                z-index: 1000;
            }
            
            .fab:hover {
                transform: scale(1.1);
                box-shadow: 0 6px 20px rgba(0,0,0,0.4);
            }
            
            /* Settings panel */
            .settings-panel {
                position: fixed;
                top: 50%;
                left: 50%;
                transform: translate(-50%, -50%);
                background: white;
                border-radius: 12px;
                padding: 24px;
                box-shadow: 0 20px 60px rgba(0,0,0,0.3);
                z-index: 2000;
                max-width: 400px;
                width: 90%;
                display: none;
            }
            
            .settings-panel.show {
                display: block;
                animation: slideIn 0.3s ease-out;
            }
            
            @keyframes slideIn {
                from { transform: translate(-50%, -50%) scale(0.8); opacity: 0; }
                to { transform: translate(-50%, -50%) scale(1); opacity: 1; }
            }
            
            .overlay {
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0,0,0,0.5);
                z-index: 1999;
                display: none;
            }
            
            .overlay.show {
                display: block;
            }
        `;
        
        const styleElement = document.createElement('style');
        styleElement.textContent = customCSS;
        document.head.appendChild(styleElement);
    }

    initializeAnalytics() {
        // Google Analytics (replace with your tracking ID)
        const gaId = 'G-XXXXXXXXXX'; // Replace with your actual GA ID
        
        const script = document.createElement('script');
        script.async = true;
        script.src = `https://www.googletagmanager.com/gtag/js?id=${gaId}`;
        document.head.appendChild(script);
        
        const configScript = document.createElement('script');
        configScript.textContent = `
            window.dataLayer = window.dataLayer || [];
            function gtag(){dataLayer.push(arguments);}
            gtag('js', new Date());
            gtag('config', '${gaId}');
        `;
        document.head.appendChild(configScript);
    }

    showSettings() {
        // Create settings panel
        const overlay = document.createElement('div');
        overlay.className = 'overlay show';
        
        const panel = document.createElement('div');
        panel.className = 'settings-panel show';
        panel.innerHTML = `
            <h2>Game Settings</h2>
            <div class="form-group">
                <label>Site Name:</label>
                <input type="text" id="siteName" value="${this.settings.siteName}">
            </div>
            <div class="form-group">
                <label>Theme:</label>
                <select id="theme">
                    <option value="default" ${this.settings.theme === 'default' ? 'selected' : ''}>Default</option>
                    <option value="dark" ${this.settings.theme === 'dark' ? 'selected' : ''}>Dark</option>
                    <option value="blue" ${this.settings.theme === 'blue' ? 'selected' : ''}>Blue</option>
                </select>
            </div>
            <div class="form-group">
                <label>
                    <input type="checkbox" id="enableSound" ${this.settings.enableSound ? 'checked' : ''}>
                    Enable Sound
                </label>
            </div>
            <div class="form-group">
                <label>
                    <input type="checkbox" id="enableChat" ${this.settings.enableChat ? 'checked' : ''}>
                    Enable Chat
                </label>
            </div>
            <div class="form-group">
                <label>Game Timer (minutes):</label>
                <input type="number" id="gameTimer" value="${this.settings.gameTimer / 60}" min="1" max="60">
            </div>
            <div class="form-actions">
                <button class="btn btn-primary" onclick="chessCustomizer.saveSettings()">Save</button>
                <button class="btn btn-secondary" onclick="chessCustomizer.closeSettings()">Cancel</button>
            </div>
        `;
        
        document.body.appendChild(overlay);
        document.body.appendChild(panel);
        
        // Close on overlay click
        overlay.addEventListener('click', () => this.closeSettings());
    }

    saveSettings() {
        this.settings.siteName = document.getElementById('siteName').value;
        this.settings.theme = document.getElementById('theme').value;
        this.settings.enableSound = document.getElementById('enableSound').checked;
        this.settings.enableChat = document.getElementById('enableChat').checked;
        this.settings.gameTimer = parseInt(document.getElementById('gameTimer').value) * 60;
        
        // Save to localStorage
        localStorage.setItem('chessGameSettings', JSON.stringify(this.settings));
        
        // Apply changes
        this.applyCustomizations();
        
        this.closeSettings();
        
        // Show success message
        this.showNotification('Settings saved successfully!');
    }

    closeSettings() {
        const overlay = document.querySelector('.overlay');
        const panel = document.querySelector('.settings-panel');
        
        if (overlay) overlay.remove();
        if (panel) panel.remove();
    }

    showNotification(message) {
        const notification = document.createElement('div');
        notification.style.cssText = `
            position: fixed;
            top: 20px;
            right: 20px;
            background: #48bb78;
            color: white;
            padding: 12px 20px;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.2);
            z-index: 3000;
            animation: slideInRight 0.3s ease-out;
        `;
        notification.textContent = message;
        
        document.body.appendChild(notification);
        
        setTimeout(() => {
            notification.style.animation = 'slideOutRight 0.3s ease-out';
            setTimeout(() => notification.remove(), 300);
        }, 3000);
    }

    addFloatingActionButton() {
        const fab = document.createElement('button');
        fab.className = 'fab';
        fab.innerHTML = '⚙️';
        fab.title = 'Settings';
        fab.addEventListener('click', () => this.showSettings());
        
        document.body.appendChild(fab);
    }
}

// Initialize customizer when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.chessCustomizer = new ChessGameCustomizer();
    
    // Add floating action button after a short delay
    setTimeout(() => {
        window.chessCustomizer.addFloatingActionButton();
    }, 1000);
});
