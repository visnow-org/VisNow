#!/bin/bash

echo "Running VisNow installer deployment script..."
echo " "

LAST_DAILY_BUILD="<none>"
if [ -f "last_daily_build" ]
then 
    LAST_DAILY_BUILD=`cat last_daily_build`
fi

echo "LAST_DAILY_BUILD=$LAST_DAILY_BUILD"
echo "CI_COMMIT_SHA=$CI_COMMIT_SHA"

if [ $CI_COMMIT_SHA == $LAST_DAILY_BUILD ]
then
    echo "Deployment unncessary. Daily build up to date."
else
    echo "Deployment ncessary. Daily build outdated."
    echo " "

    echo "Building installer for Linux..."
    #/root/installbuilder/bin/builder build ./visnow.xml linux-x64 --verbose --license /root/installbuilder/license/license_visnow_org.xml
    echo " "

    echo "Building installer for Windows..."
    #/root/installbuilder/bin/builder build ./visnow.xml windows-x64 --verbose --license /root/installbuilder/license/license_visnow_org.xml
    echo " "

    echo "Building installer for macOS..."
    #/root/installbuilder/bin/builder build ./visnow.xml osx --verbose --license /root/installbuilder/license/license_visnow_org.xml
    #rm -rf installers/VisNow-*-installer.app
    echo " "

    #ls -la installers

    echo "Uploading installers to FTP..."  
    #ftp-upload --passive -h ${FTP_URL} -u ${FTP_USER} --password ${FTP_PASSWORD} -d /www/download/daily installers/VisNow-*-installer.*
    echo " "

fi







