@echo off
chcp 65001 >nul
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8
set DB_PASSWORD=root
set RABBITMQ_PASSWORD=guest

rem Load secrets from project-root .env (gitignored, do not commit keys)
if exist "%~dp0..\..\.env" for /f "usebackq eol=# tokens=1,* delims==" %%a in ("%~dp0..\..\.env") do set "%%a=%%b"

cd /d "%~dp0\..\..\backend"

set MODULES=gateway identity-service product-service inventory-service promotion-service trade-service aftersale-service search-service
for %%m in (%MODULES%) do (
  echo Starting %%m ...
  start "honor-%%m" cmd /k "chcp 65001 >nul && mvn -q -pl %%m spring-boot:run"
  timeout /t 8 /nobreak >nul
)
echo All backend modules starting in separate windows.
