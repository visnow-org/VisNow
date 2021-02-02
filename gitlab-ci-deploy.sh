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

echo " "
if [ $CI_COMMIT_SHA == $LAST_DAILY_BUILD ]
then
    echo "Deployment unncessary. Daily build up to date."
    echo " "
else
    echo "Deployment ncessary. Daily build outdated."
    echo " "

    echo "Building VisNow..."
    mvn dependency:copy-dependencies -DoutputDirectory=./deps -Dhttps.protocols=TLSv1.2
    mvn dependency:copy-dependencies -DoutputDirectory=./deps -Dhttps.protocols=TLSv1.2 -Dclassifier=sources
    mkdir -p ../JSciC/target
    cp ./deps/JSciC* ../JSciC/target/
    ls ../JSciC/target/
    mkdir -p ../JViA/target
    cp ./deps/JViA* ../JViA/target/
    ls ../JViA/target/
    ant jar -v -Dlibs.CopyLibs.classpath=/root/org-netbeans-modules-java-j2seproject-copylibstask.jar
    echo " "
    echo "Listing dist"
    ls -la dist
    echo " "
    echo "Listing dist/lib"
    ls -la dist/lib
    echo " "
    echo "Usage of dist"
    du -k dist
    echo " "

    echo "Building installer for Linux..."
    /root/installbuilder/bin/builder build ./visnow.xml linux-x64 --verbose --license /root/installbuilder/license/license_visnow_org.xml
    echo " "

    echo "Building installer for Windows..."
    /root/installbuilder/bin/builder build ./visnow.xml windows-x64 --verbose --license /root/installbuilder/license/license_visnow_org.xml
    echo " "

    echo "Building installer for macOS..."
    /root/installbuilder/bin/builder build ./visnow.xml osx --verbose --license /root/installbuilder/license/license_visnow_org.xml
    rm -rf installers/VisNow-*-installer.app
    echo " "

    ls -la installers
    du -k installers
    echo " "
    
    echo "Uploading installers to FTP..."  
    ftp-upload --passive -h ${FTP_URL} -u ${FTP_USER} --password ${FTP_PASSWORD} -d /www/download/daily installers/VisNow-*-installer.*
    echo " "
fi








