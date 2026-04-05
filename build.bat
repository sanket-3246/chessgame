@echo off
echo Building Multiplayer Chess Game...

REM Create directories for compiled classes
if not exist client\build mkdir client\build
if not exist server\build mkdir server\build

echo.
echo Compiling server classes...
cd server
javac -d ..\server\build *.java
if %ERRORLEVEL% neq 0 (
    echo Error compiling server classes
    pause
    exit /b 1
)
cd ..

echo.
echo Compiling client classes...
cd client
javac -d ..\client\build -cp ".;..\client\build" *.java
if %ERRORLEVEL% neq 0 (
    echo Error compiling client classes
    pause
    exit /b 1
)
cd ..

echo.
echo Creating JAR files...

REM Create server JAR
cd server
echo Main-Class: ChessServer > manifest.txt
jar cvfm ChessServer.jar manifest.txt -C build .
del manifest.txt
cd ..

REM Create client JAR
cd client
echo Main-Class: EnhancedChessUI > manifest.txt
jar cvfm ChessClient.jar manifest.txt -C build .
del manifest.txt
cd ..

echo.
echo Build completed successfully!
echo.
echo To run the game:
echo 1. Start server: java -jar server\ChessServer.jar
echo 2. Start clients: java -jar client\ChessClient.jar
echo.
pause
