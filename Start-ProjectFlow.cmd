@echo off
setlocal
cd /d "%~dp0"
java StartProjectFlow.java
if errorlevel 1 pause
