# 🚀 Chess Game Deployment Guide

This guide will help you deploy your Multiplayer Chess Game to various platforms and make it accessible to players worldwide.

## 📋 Prerequisites

- Node.js 14+ installed
- Git (for GitHub deployment)
- Docker (optional, for containerized deployment)

## 🏗️ Quick Start

### Option 1: Use the Automated Deployment Script (Windows)

```bash
# Navigate to the deploy folder
cd deploy

# Run the deployment script
deploy.bat
```

This script will:
- Build the project for production
- Present you with multiple deployment options
- Guide you through the chosen deployment method

### Option 2: Manual Build and Deploy

```bash
# Install dependencies
npm install

# Build for production
npm run build

# Deploy using your preferred method
```

## 🌐 Deployment Options

### 1. Netlify (Recommended - Easiest)

**Free hosting with automatic deployments**

#### Method A: Drag & Drop
1. Run `npm run build`
2. Go to [netlify.com](https://netlify.com)
3. Drag the `deploy/dist/web` folder onto the page
4. Your site is live instantly!

#### Method B: Git Integration
1. Push your code to GitHub
2. Connect your repository to Netlify
3. Set build command: `npm run build`
4. Set publish directory: `deploy/dist/web`
5. Deploy automatically on every push

**Your site will be available at:** `https://your-game-name.netlify.app`

---

### 2. Vercel (Excellent Performance)

**Free hosting with optimal performance**

```bash
# Install Vercel CLI
npm install -g vercel

# Deploy from the build directory
cd deploy/dist
vercel --prod
```

**Your site will be available at:** `https://your-game-name.vercel.app`

---

### 3. GitHub Pages (Free Static Hosting)

**Perfect for open source projects**

#### Setup:
1. Push your code to GitHub
2. Go to repository **Settings** → **Pages**
3. Select source: **Deploy from a branch**
4. Choose branch: **main**, folder: **/(root)**
5. Save and wait for deployment

#### Alternative: GitHub Actions
The project includes a GitHub Actions workflow that automatically deploys to GitHub Pages when you push to the main branch.

**Your site will be available at:** `https://yourusername.github.io/chess-game`

---

### 4. Docker Deployment

**For self-hosting and production environments**

```bash
# Build Docker image
cd deploy/dist
docker build -t chess-game .

# Run container
docker run -p 80:80 chess-game

# Or use Docker Compose
docker-compose up -d
```

**Access at:** `http://localhost` or `http://your-server-ip`

---

### 5. Traditional Web Hosting

**For shared hosting, VPS, or dedicated servers**

1. Upload the `deploy/dist/web` folder to your web server
2. Ensure the server supports static file hosting
3. Configure your domain to point to the uploaded files

**Supported hosting types:**
- Apache
- Nginx
- CPanel
- Plesk
- Any static file hosting service

---

## 🔧 Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `NODE_ENV` | `development` | Set to `production` for production |
| `PORT` | `8080` | Web server port |
| `SERVER_HOST` | `localhost` | Game server host |
| `SERVER_PORT` | `5000` | Game server port |

### Custom Domain Setup

#### Netlify
1. Go to Site settings → Domain management
2. Add your custom domain
3. Configure DNS records as instructed

#### Vercel
1. Go to Project settings → Domains
2. Add your custom domain
3. Configure DNS records

#### GitHub Pages
1. Create a `CNAME` file in the web folder
2. Add your domain name to the CNAME file
3. Configure DNS with your provider

---

## 📊 Performance Optimization

The build process automatically optimizes:

- **Minified CSS and JavaScript**
- **Gzip compression enabled**
- **Browser caching headers**
- **Image optimization**
- **Static asset caching**

### CDN Integration

For better performance, consider using a CDN:

```html
<!-- Add to index.html for CDN resources -->
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://cdnjs.cloudflare.com">
```

---

## 🔒 Security Considerations

### Production Security Headers

The deployment includes security headers:

- `X-Frame-Options: SAMEORIGIN`
- `X-XSS-Protection: 1; mode=block`
- `X-Content-Type-Options: nosniff`
- `Content-Security-Policy` configured

### HTTPS Setup

All deployment platforms provide free SSL certificates:
- Netlify: Automatic HTTPS
- Vercel: Automatic HTTPS  
- GitHub Pages: Automatic HTTPS
- Docker: Configure with Let's Encrypt

---

## 📱 Mobile Optimization

The deployed game is fully responsive and works on:

- ✅ iOS Safari
- ✅ Android Chrome
- ✅ Tablets (iPad, Android tablets)
- ✅ Desktop browsers

---

## 🐛 Troubleshooting

### Common Issues

#### Build Fails
```bash
# Clear npm cache
npm cache clean --force

# Reinstall dependencies
rm -rf node_modules package-lock.json
npm install
```

#### Deployment Fails
1. Check build logs for errors
2. Verify all files are in the correct directories
3. Ensure file permissions are correct
4. Check platform-specific requirements

#### Game Doesn't Load
1. Check browser console for errors
2. Verify all files are accessible
3. Check network requests in developer tools
4. Ensure JavaScript is enabled

#### Server Connection Issues
1. Verify the Java server is running on port 5000
2. Check firewall settings
3. Ensure CORS is configured properly
4. Test with local connection first

### Platform-Specific Help

#### Netlify Issues
- Check the deploy logs in Netlify dashboard
- Verify the publish directory is correct
- Ensure all files are included in Git

#### Vercel Issues
- Check Vercel deployment logs
- Verify `vercel.json` configuration
- Ensure build command is correct

#### Docker Issues
```bash
# Check container logs
docker logs chess-game

# Debug container
docker run -it --entrypoint /bin/sh chess-game
```

---

## 📈 Monitoring and Analytics

### Adding Analytics

#### Google Analytics
Add to `index.html` before closing `</head>`:
```html
<!-- Google Analytics -->
<script async src="https://www.googletagmanager.com/gtag/js?id=GA_MEASUREMENT_ID"></script>
<script>
  window.dataLayer = window.dataLayer || [];
  function gtag(){dataLayer.push(arguments);}
  gtag('js', new Date());
  gtag('config', 'GA_MEASUREMENT_ID');
</script>
```

#### Other Analytics Services
- Plausible (privacy-focused)
- Hotjar (heatmaps)
- Mixpanel (user analytics)

---

## 🔄 Continuous Deployment

### GitHub Actions (Automatic)

The project includes GitHub Actions for:
- Automatic testing
- Building on push
- Deploying to GitHub Pages
- Deployment to other platforms

### Manual Deployment

For manual deployments:
```bash
# Build and deploy
npm run build
npm run deploy
```

---

## 📞 Support

### Deployment Help
- Check platform documentation
- Review build logs
- Test locally first
- Check community forums

### Game Issues
- Verify server connection
- Check browser compatibility
- Test with different devices
- Review game logic

---

## 🎉 Success!

Once deployed, your chess game will be:

- ✅ Live on the internet
- ✅ Accessible from any device
- ✅ Optimized for performance
- ✅ Secure with HTTPS
- ✅ Ready for players worldwide

**Share your game URL and start playing chess with friends!**

---

**Built with ❤️ for the chess community worldwide!**
