#!/bin/bash
echo "Running on " $OS
echo "Executing: Red5 Service Build"
export JAVA_HOME=`/opt/homebrew/opt/openjdk@23/bin/java`
export RED5_HOME=~/SmallWorlds/boarhat_swms/red5-server
PATH=$JAVA_HOME:$RED5_HOME:$PATH
cd ~/SmallWorlds/boarhat_swms/server
mvn clean package
FILE=~/SmallWorlds/boarhat_swms/server/target/swms-server-0.7.jar
if [ -f "$FILE" ]; then
    echo "$FILE exists."
    mv $FILE ~/SmallWorlds/boarhat_swms/red5-server/plugins/
    exit 0
else
    echo "$FILE does not exist."
fi
exit 0