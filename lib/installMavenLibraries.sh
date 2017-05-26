#!/bin/bash

repo=/home/piotrw/.m2/repository
dir=/home/piotrw/NetBeansProjectsCurrent/VisNowMaven/lib

name=pixelmed
version=20160907
mvn install:install-file \
    -Dfile=${dir}/pixelmed.jar \
    -DgroupId=com.pixelmed \
    -DartifactId=pixelmed \
    -Dname=pixelmed.jar \
    -Dversion=${version} \
    -Dversion=${version} \
    -Dpackaging=jar \
    -DperformRelease=true \
    -DcreateChecksum=true \
    -DpomFile=${dir}/pixelmed.pom \
    -DlocalRepositoryPath=${repo}
    
name=openhaptics
version=1.0
mvn install:install-file \
    -Dfile=${dir}/openhaptics.jar \
    -DgroupId=com.geomagic.openhaptics \
    -DartifactId=openhaptics \
    -Dname=openhaptics.jar \
    -Dversion=${version} \
    -Dversion=${version} \
    -Dpackaging=jar \
    -DperformRelease=true \
    -DcreateChecksum=true \
    -DpomFile=${dir}/openhaptics.pom \
    -DlocalRepositoryPath=${repo}
    
name=vtk
version=5.4
mvn install:install-file \
    -Dfile=${dir}/vtk.jar \
    -DgroupId=org.vtk \
    -DartifactId=vtk \
    -Dname=vtk.jar \
    -Dversion=${version} \
    -Dversion=${version} \
    -Dpackaging=jar \
    -DperformRelease=true \
    -DcreateChecksum=true \
    -DpomFile=${dir}/vtk.pom \
    -DlocalRepositoryPath=${repo}
    
name=AbsoluteLayout
version=RELEASE802
mvn install:install-file \
    -Dfile=${dir}/AbsoluteLayout.jar \
    -DgroupId=org.netbeans.external \
    -DartifactId=AbsoluteLayout \
    -Dname=AbsoluteLayout.jar \
    -Dversion=${version} \
    -Dversion=${version} \
    -Dpackaging=jar \
    -DperformRelease=true \
    -DcreateChecksum=true \
    -DpomFile=${dir}/AbsoluteLayout.pom \
    -DlocalRepositoryPath=${repo}