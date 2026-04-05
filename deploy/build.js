const fs = require('fs');
const path = require('path');

// Build script for chess game deployment
class ChessGameBuilder {
    constructor() {
        this.buildDir = path.join(__dirname, 'dist');
        this.webDir = path.join(__dirname, '..', 'web');
        this.serverDir = path.join(__dirname, '..', 'server');
    }

    async build() {
        console.log('🏗️  Building Chess Game for deployment...');
        
        // Create build directory
        await this.createBuildDirectory();
        
        // Copy web files
        await this.copyWebFiles();
        
        // Copy server files
        await this.copyServerFiles();
        
        // Create deployment configurations
        await this.createDeploymentConfigs();
        
        // Generate deployment info
        await this.generateDeploymentInfo();
        
        console.log('✅ Build completed successfully!');
        console.log('📁 Build files located in:', this.buildDir);
    }

    async createBuildDirectory() {
        if (fs.existsSync(this.buildDir)) {
            this.removeDirectory(this.buildDir);
        }
        fs.mkdirSync(this.buildDir, { recursive: true });
        console.log('📁 Created build directory');
    }

    removeDirectory(dir) {
        if (fs.existsSync(dir)) {
            fs.rmSync(dir, { recursive: true, force: true });
        }
    }

    async copyWebFiles() {
        const webBuildDir = path.join(this.buildDir, 'web');
        fs.mkdirSync(webBuildDir, { recursive: true });
        
        this.copyDirectory(this.webDir, webBuildDir);
        console.log('🌐 Copied web frontend files');
    }

    async copyServerFiles() {
        const serverBuildDir = path.join(this.buildDir, 'server');
        fs.mkdirSync(serverBuildDir, { recursive: true });
        
        // Copy Java server files
        const serverFiles = ['ChessServer.java', 'ClientHandler.java', 'Piece.java', 'PieceColor.java', 'PieceType.java'];
        serverFiles.forEach(file => {
            const srcPath = path.join(this.serverDir, file);
            if (fs.existsSync(srcPath)) {
                fs.copyFileSync(srcPath, path.join(serverBuildDir, file));
            }
        });
        
        console.log('🖥️  Copied server files');
    }

    copyDirectory(src, dest) {
        const entries = fs.readdirSync(src, { withFileTypes: true });
        
        for (const entry of entries) {
            const srcPath = path.join(src, entry.name);
            const destPath = path.join(dest, entry.name);
            
            if (entry.isDirectory()) {
                fs.mkdirSync(destPath, { recursive: true });
                this.copyDirectory(srcPath, destPath);
            } else {
                fs.copyFileSync(srcPath, destPath);
            }
        }
    }

    async createDeploymentConfigs() {
        // Docker configuration
        await this.createDockerConfig();
        
        // GitHub Pages configuration
        await this.createGitHubPagesConfig();
        
        // Netlify configuration
        await this.createNetlifyConfig();
        
        // Vercel configuration
        await this.createVercelConfig();
        
        console.log('⚙️  Created deployment configurations');
    }

    async createDockerConfig() {
        const dockerfile = `# Chess Game Docker Configuration
FROM nginx:alpine

# Copy web files to nginx
COPY web/ /usr/share/nginx/html/

# Copy nginx configuration
COPY nginx.conf /etc/nginx/nginx.conf

# Expose port 80
EXPOSE 80

# Start nginx
CMD ["nginx", "-g", "daemon off;"]`;

        const dockerCompose = `version: '3.8'
services:
  chess-web:
    build: .
    ports:
      - "80:80"
    environment:
      - NODE_ENV=production
    restart: unless-stopped

  chess-server:
    build:
      context: .
      dockerfile: Dockerfile.server
    ports:
      - "5000:5000"
    restart: unless-stopped`;

        fs.writeFileSync(path.join(this.buildDir, 'Dockerfile'), dockerfile);
        fs.writeFileSync(path.join(this.buildDir, 'docker-compose.yml'), dockerCompose);
    }

    async createGitHubPagesConfig() {
        const workflow = `name: Deploy to GitHub Pages

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout
      uses: actions/checkout@v3
      
    - name: Setup Node.js
      uses: actions/setup-node@v3
      with:
        node-version: '18'
        
    - name: Build
      run: |
        mkdir -p dist
        cp -r web/* dist/
        
    - name: Deploy to GitHub Pages
      uses: peaceiris/actions-gh-pages@v3
      if: github.ref == 'refs/heads/main'
      with:
        github_token: \${{ secrets.GITHUB_TOKEN }}
        publish_dir: ./dist`;

        const workflowsDir = path.join(this.buildDir, '.github', 'workflows');
        fs.mkdirSync(workflowsDir, { recursive: true });
        fs.writeFileSync(path.join(workflowsDir, 'deploy.yml'), workflow);
    }

    async createNetlifyConfig() {
        const netlifyToml = `[build]
  publish = "web"
  command = "echo 'No build command needed'"

[build.environment]
  NODE_VERSION = "18"

[[redirects]]
  from = "/*"
  to = "/index.html"
  status = 200

[context.production]
  command = "echo 'Production deploy'"

[context.deploy-preview]
  command = "echo 'Preview deploy'"`;

        fs.writeFileSync(path.join(this.buildDir, 'netlify.toml'), netlifyToml);
    }

    async createVercelConfig() {
        const vercelJson = `{
  "version": 2,
  "builds": [
    {
      "src": "web/**/*",
      "use": "@vercel/static"
    }
  ],
  "routes": [
    {
      "src": "/(.*)",
      "dest": "/web/$1"
    }
  ]
}`;

        fs.writeFileSync(path.join(this.buildDir, 'vercel.json'), vercelJson);
    }

    async generateDeploymentInfo() {
        const readme = `# Chess Game Deployment

This directory contains the built and optimized version of the Multiplayer Chess Game.

## 🚀 Quick Deployment Options

### 1. GitHub Pages (Free & Easy)
\`\`\`bash
# Push to GitHub and enable GitHub Pages in repository settings
\`\`\`

### 2. Netlify (Free)
\`\`\`bash
# Drag and drop the 'web' folder to netlify.com
# OR connect your GitHub repository
\`\`\`

### 3. Vercel (Free)
\`\`\`bash
# Install Vercel CLI
npm i -g vercel

# Deploy
vercel --prod
\`\`\`

### 4. Docker
\`\`\`bash
# Build and run with Docker
docker-compose up -d
\`\`\`

### 5. Traditional Web Server
\`\`\`bash
# Upload the 'web' folder to any web server
# Apache, Nginx, or any hosting service
\`\`\`

## 📁 File Structure
\`\`\`
dist/
├── web/                 # Frontend files
│   ├── index.html      # Main game page
│   ├── style.css       # Styles
│   └── script.js       # Game logic
├── server/             # Backend Java files
├── Dockerfile          # Docker configuration
├── docker-compose.yml  # Docker Compose setup
├── netlify.toml        # Netlify config
├── vercel.json         # Vercel config
└── .github/            # GitHub Actions
\`\`\`

## 🔧 Configuration

### Environment Variables
- \`NODE_ENV\`: Set to 'production' for production deployment
- \`PORT\`: Web server port (default: 8080)

### Server Configuration
- Java Server: Runs on port 5000
- Web Frontend: Runs on port 8080 (or configured port)

## 🌐 Access URLs
- Local: http://localhost:8080
- Production: https://your-domain.com

## 📱 Features
- ✅ Responsive design
- ✅ Works on all devices
- ✅ No build process required
- ✅ Optimized for performance
- ✅ SEO friendly

## 🛠️ Support
For deployment issues:
1. Check file permissions
2. Verify server configuration
3. Ensure port availability
4. Review deployment logs

---

Built with ❤️ for chess enthusiasts worldwide!`;

        fs.writeFileSync(path.join(this.buildDir, 'README.md'), readme);
    }
}

// Run the build
if (require.main === module) {
    const builder = new ChessGameBuilder();
    builder.build().catch(console.error);
}

module.exports = ChessGameBuilder;
