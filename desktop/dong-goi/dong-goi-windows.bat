@echo off
REM Dong goi BlueMoon Desktop cho Windows bang jpackage.
REM Can: JDK 17+ (co jpackage), Maven. Muon tao .exe can WiX Toolset 3.x trong PATH;
REM neu khong co WiX, dung kieu app-image (thu muc chay duoc, khong can cai dat).
REM Dung: dong-goi-windows.bat [app-image|exe|msi]   (mac dinh app-image)
REM Khong chua mat khau: cau hinh CSDL nhap o lan chay dau hoac qua bien moi truong.
setlocal
set KIEU=%1
if "%KIEU%"=="" set KIEU=app-image
set GOC=%~dp0..\..
set PHIEN_BAN_SO=0.4.0

echo == 1. Build backend ==
pushd "%GOC%" && call mvn -q -DskipTests package || goto :loi
popd
echo == 2. Build vo desktop (tren Windows Maven tu lay JavaFX ban -win) ==
pushd "%GOC%\desktop" && call mvn -q -DskipTests package || goto :loi
popd

set DAU_VAO=%GOC%\desktop\target\jpackage-input
if exist "%DAU_VAO%" rmdir /s /q "%DAU_VAO%"
if exist "%GOC%\desktop\target\dist" rmdir /s /q "%GOC%\desktop\target\dist"
mkdir "%DAU_VAO%\backend"
copy "%GOC%\desktop\target\bluemoon-desktop.jar" "%DAU_VAO%\" >nul
xcopy /e /i /q "%GOC%\desktop\target\lib" "%DAU_VAO%\lib" >nul
for %%f in ("%GOC%\target\bluemoon-nhom12-*.jar") do copy "%%f" "%DAU_VAO%\backend\bluemoon-backend.jar" >nul

echo == 3. jpackage (%KIEU%) ==
jpackage --type %KIEU% ^
  --name BlueMoon ^
  --app-version %PHIEN_BAN_SO% ^
  --vendor "Nhom 12 CNPM" ^
  --description "BlueMoon - quan ly cu dan va thu phi chung cu" ^
  --input "%DAU_VAO%" ^
  --main-jar bluemoon-desktop.jar ^
  --main-class com.bluemoon.desktop.KhoiChay ^
  --add-modules java.se,jdk.unsupported,jdk.zipfs,jdk.localedata,jdk.jsobject,jdk.xml.dom,jdk.net,jdk.management,jdk.crypto.ec,jdk.charsets ^
  --jlink-options "--strip-debug --no-man-pages --no-header-files" ^
  --java-options "-Dfile.encoding=UTF-8" ^
  --java-options "-Duser.timezone=Asia/Ho_Chi_Minh" ^
  --win-menu --win-shortcut --win-dir-chooser ^
  --dest "%GOC%\desktop\target\dist" || goto :loi
echo Xong: %GOC%\desktop\target\dist
exit /b 0
:loi
echo Dong goi that bai.
exit /b 1
