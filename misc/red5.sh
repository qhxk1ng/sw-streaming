#!/bin/bash
echo "Running on " $OS
echo "Executing: Red5 Service Build"
export JAVA_HOME=`/usr/libexec/java_home`
export RED5_HOME=~/Documents/tools/red5-server
PATH=$JAVA_HOME:$RED5_HOME:$PATH
cd ~/Documents/tools/red5-server
./red5 stop
cd ~/SmallWorlds/server
mvn clean package
FILE=~/SmallWorlds/server/target/swms-server-0.7.jar
if [ -f "$FILE" ]; then
    echo "$FILE exists."
    mv $FILE ~/Documents/tools/red5-server/plugins/
    sleep 8
    cd ~/Documents/tools/red5-server
    ./red5 start
    exit 0
else
    echo "$FILE does not exist."
fi
exit 0