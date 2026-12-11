@echo off
setlocal
where javac >nul 2>nul || (echo [ZimCut] javac not found - install JDK 21 and add it to PATH & exit /b 1)

if exist build rmdir /s /q build
mkdir build

echo [ZimCut] compiling...
javac -encoding UTF-8 -d build ZimCut.java || (echo [ZimCut] compile failed & exit /b 1)

echo [ZimCut] packaging...
jar --create --file ZimCut.jar --main-class ZimCut -C build . -C . icon.png || (echo [ZimCut] jar failed & exit /b 1)

echo [ZimCut] done: ZimCut.jar
echo [ZimCut] run: java -jar ZimCut.jar
endlocal
