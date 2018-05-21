@echo off

set JAVA_HOME=$JAVA_HOME
set PATH=%JAVA_HOME%\bin;%PATH%
set VN_PATH=$INSTALL_PATH

java -jar "%VN_PATH%\Uninstaller\uninstaller.jar" 

