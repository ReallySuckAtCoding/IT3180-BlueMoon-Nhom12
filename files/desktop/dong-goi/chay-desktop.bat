@echo off
REM Chay vo desktop tu ma nguon. Can da build: mvn package o goc va o desktop\.
REM Thong tin CSDL: dat DB_URL/DB_USERNAME/DB_PASSWORD hoac nhap o hop thoai lan dau.
set GOC=%~dp0..\..
java -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Ho_Chi_Minh -jar "%GOC%\desktop\target\bluemoon-desktop.jar" %*
