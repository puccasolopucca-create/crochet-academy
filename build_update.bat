@echo off
cd /d "%~dp0"
echo start > update_build_log.txt
call gradlew.bat :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease --console=plain >> update_build_log.txt 2>&1
echo EXIT=%ERRORLEVEL% >> update_build_log.txt
