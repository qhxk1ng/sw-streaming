#!/bin/bash
echo "Running on " $OS
echo "Executing: Red5 Service Kill"
export JAVA_HOME=`/usr/libexec/java_home` 
export RED5_HOME=~/Documents/tools/red5-server
PATH=$JAVA_HOME:$RED5_HOME:$PATH
cd ~/Documents/tools/red5-server
./red5 stop
cd ~/Downloads/red5-stuff/red5-development-series-master/code-examples/server-side/red5-plugin-examples/red5-template-plugin
mvn clean package
FILE=~/Downloads/red5-stuff/red5-development-series-master/code-examples/server-side/red5-plugin-examples/red5-template-plugin/target/swms-plugin-template-1.0.0.jar
if [ -f "$FILE" ]; then
    echo "$FILE exists."
    mv $FILE ~/Documents/tools/red5-server/plugins/
    sleep 8
    cd ~/Documents/tools/red5-server
    ./red5 start
else 
    echo "$FILE does not exist."
fi

