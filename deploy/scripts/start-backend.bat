@echo off
chcp 65001 >nul
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8
cd /d "%~dp0\..\..\backend"

set MODULES=gateway identity-service product-service inventory-service promotion-service trade-service aftersale-service search-service
for %%m in (%MODULES%) do (
  echo Starting %%m ...
  start "honor-%%m" cmd /k "chcp 65001 >nul && set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 && mvn -q -pl %%m -am spring-boot:run"
  timeout /t 8 /nobreak >nul
)
echo All backend modules starting in separate windows.