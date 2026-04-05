# Chess Game Deployment

This directory contains the built and optimized version of the Multiplayer Chess Game.

## 🚀 Quick Deployment Options

### 1. GitHub Pages (Free & Easy)
```bash
# Push to GitHub and enable GitHub Pages in repository settings
```

### 2. Netlify (Free)
```bash
# Drag and drop the 'web' folder to netlify.com
# OR connect your GitHub repository
```

### 3. Vercel (Free)
```bash
# Install Vercel CLI
npm i -g vercel

# Deploy
vercel --prod
```

### 4. Docker
```bash
# Build and run with Docker
docker-compose up -d
```

### 5. Traditional Web Server
```bash
# Upload the 'web' folder to any web server
# Apache, Nginx, or any hosting service
```

## 📁 File Structure
```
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
```

## 🔧 Configuration

### Environment Variables
- `NODE_ENV`: Set to 'production' for production deployment
- `PORT`: Web server port (default: 8080)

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

Built with ❤️ for chess enthusiasts worldwide!