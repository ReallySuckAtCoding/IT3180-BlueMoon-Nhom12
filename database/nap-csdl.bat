@echo off
rem Nap CSDL BlueMoon tu dau den Sprint 5 (XOA bluemoon_db cu). Dung: database\nap-csdl.bat [mysql-user]
rem Can mysql.exe trong PATH. Mat khau hoi moi lan chay (khong luu vao file).
setlocal
cd /d "%~dp0"
set U=%1
if "%U%"=="" set U=root
set /p MYSQL_PWD=Mat khau MySQL cua %U%: 
mysql -u %U% -e "DROP DATABASE IF EXISTS bluemoon_db;" || goto loi
for %%f in (schema_sprint1.sql seed_sprint1.sql schema_sprint2.sql seed_sprint2.sql schema_sprint3.sql seed_sprint3.sql) do (
  echo -- %%f
  mysql -u %U% --default-character-set=utf8mb4 < %%f || goto loi
)
for %%f in (schema_sprint4.sql schema_sprint5_01_kiem_toan.sql schema_sprint5_02_dot_tam_vang.sql schema_sprint5_03_ky_thu.sql schema_sprint5_04_thong_bao.sql) do (
  echo -- %%f
  mysql -u %U% --default-character-set=utf8mb4 bluemoon_db < %%f || goto loi
)
echo Da nap 11 script (Sprint 1-5).
set MYSQL_PWD=
exit /b 0
:loi
set MYSQL_PWD=
echo LOI khi nap CSDL. Xem thong bao phia tren.
exit /b 1
