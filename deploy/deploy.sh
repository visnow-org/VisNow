#!/bin/bash
echo " "
echo "Running VisNow build deployment script"
echo " "

INSTALLBUILDER_FILE="installbuilder-20.12.0.tgz"
INSTALLBUILDER_SRC_URL="https://visnow.org/travis"

echo "Checking installbuilder..."
if [[ -d "$HOME/installbuilder" ]]
then
    echo "OK"
else
    echo "Not found. Downloading installbuilder...
    wget ${INSTALLBUILDER_SRC_URL}/${INSTALLBUILDER_FILE}

    echo "Unpacking installbuilder..."
    tar xzvf ${INSTALLBUILDER_FILE} --directory $HOME
    rm ${INSTALLBUILDER_FILE}
    echo "Control #1"
    pwd
    ls
    echo "Control #1"
    ls $HOME
    echo "Control #1"
    ls $HOME/installbuilder
fi

echo Running installbuilder
$HOME/installbuilder/bin/builder

echo Uploading artifacts to visnow.org FTP
#??

echo " "
echo "VisNow deployment script complete."
echo " "

     
