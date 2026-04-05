# 🚀 Quick Deploy to Netlify (Easiest Method)

## 📋 Step 1: Build Your Game
```bash
cd deploy
npm run build
```

## 📋 Step 2: Deploy to Netlify

### Method A: Drag & Drop (2 minutes)
1. Go to **https://netlify.com**
2. **Drag and drop** the `deploy/dist/web` folder onto the page
3. Wait 30 seconds for deployment
4. Your game is **LIVE!** 🎉

### Method B: With Custom Domain
1. Sign up for Netlify account
2. Drag & drop `deploy/dist/web` folder
3. Go to Site settings → Domain management
4. Add your custom domain
5. Update DNS records

## 🌐 Your Game URLs

- **Temporary URL:** `https://random-name-123456.netlify.app`
- **Custom URL:** `https://your-chess-game.com` (after domain setup)

## ✅ What's Included

- 🎮 Full chess game with all features
- 📱 Mobile responsive design
- 🚀 Optimized for performance
- 🔒 HTTPS security included
- 🌍 Global CDN access
- 📊 Analytics ready

## 🎯 After Deployment

1. **Test your game** - Open the URL and play!
2. **Share with friends** - Send them the link
3. **Customize** - Edit the web files and redeploy
4. **Monitor** - Check Netlify analytics

## 🔄 Updating Your Game

1. Make changes to the source files
2. Run `npm run build` again
3. Drag & drop the new `web` folder to Netlify
4. Your game updates automatically!

## 📞 Need Help?

- Check the full [DEPLOYMENT.md](./DEPLOYMENT.md) guide
- Visit Netlify's documentation
- Test locally first with `python -m http.server 8080`

---

**🎮 Your chess game can be live in under 5 minutes!**

**Ready to deploy? Go to https://netlify.com now!**
