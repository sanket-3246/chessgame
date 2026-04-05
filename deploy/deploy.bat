@echo off
echo ========================================
echo   Chess Game Deployment Script
echo ========================================
echo.

REM Check if Node.js is installed
node --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ❌ Node.js is not installed. Please install Node.js first.
    echo    Download from: https://nodejs.org/
    pause
    exit /b 1
)

echo ✅ Node.js found
echo.

REM Install dependencies if needed
if not exist node_modules (
    echo 📦 Installing dependencies...
    npm install
    if %ERRORLEVEL% neq 0 (
        echo ❌ Failed to install dependencies
        pause
        exit /b 1
    )
    echo ✅ Dependencies installed
)

echo.
echo 🏗️  Building project for deployment...
npm run build
if %ERRORLEVEL% neq 0 (
    echo ❌ Build failed
    pause
    exit /b 1
)

echo.
echo ✅ Build completed successfully!
echo.
echo 📁 Deployment files are ready in: deploy\dist\
echo.
echo ========================================
echo   Choose Deployment Option:
echo ========================================
echo.
echo 1. 🌐 Deploy to Netlify (Easiest)
echo 2. 🚀 Deploy to Vercel 
echo 3. 📦 Deploy to GitHub Pages
echo 4. 🐳 Deploy with Docker
echo 5. 📁 Open build folder
echo 6. 🌍 Start local server
echo.
set /p choice="Select option (1-6): "

if "%choice%"=="1" goto netlify
if "%choice%"=="2" goto vercel  
if "%choice%"=="3" goto github
if "%choice%"=="4" goto docker
if "%choice%"=="5" goto openfolder
if "%choice%"=="6" goto localserver

echo ❌ Invalid choice
pause
exit /b 1

:netlify
echo.
echo 🌐 Deploying to Netlify...
echo.
echo 📋 Instructions for Netlify:
echo 1. Go to https://netlify.com
echo 2. Drag and drop the 'deploy\dist\web' folder
echo 3. Your site will be live instantly!
echo.
echo 🌍 Opening Netlify...
start https://netlify.com
goto end

:vercel
echo.
echo 🚀 Deploying to Vercel...
echo.
echo 📋 Installing Vercel CLI...
npm install -g vercel
echo.
echo 🚀 Starting deployment...
cd deploy\dist
vercel --prod
cd ..\..
goto end

:github
echo.
echo 📦 Deploying to GitHub Pages...
echo.
echo 📋 Instructions for GitHub Pages:
echo 1. Push your code to GitHub
echo 2. Go to repository Settings ^> Pages
echo 3. Select source: Deploy from a branch
echo 4. Choose branch: main, folder: /root
echo 5. Save and wait for deployment
echo.
echo 🌍 Opening GitHub...
start https://github.com
goto end

:docker
echo.
echo 🐳 Deploying with Docker...
echo.
echo 📋 Building Docker image...
cd deploy\dist
docker build -t chess-game .
if %ERRORLEVEL% neq 0 (
    echo ❌ Docker build failed
    pause
    exit /b 1
)
echo.
echo 🚀 Starting container...
docker run -p 80:80 chess-game
echo.
echo ✅ Chess game is running on http://localhost
cd ..\..
goto end

:openfolder
echo.
echo 📁 Opening build folder...
explorer deploy\dist
goto end

:localserver
echo.
echo 🌍 Starting local server...
cd deploy\dist\web
python -m http.server 8080
echo.
echo ✅ Server running on http://localhost:8080
start http://localhost:8080
cd ..\..\..
goto end

:end
echo.
echo ✅ Deployment process completed!
echo.
echo 🎮 Your Chess Game is ready to play!
echo.
pause
