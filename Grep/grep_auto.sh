#!/bin/bash

#Author:                vachan/Anant
#Creation date:         18-04-2026
#modification date:     18-04-2026
#Description:           Automate the build and run of Grep Application
#Usage:                 ./grep_auto

echo "Searching for Constitution.txt in hdfs"
hdfs dfs -test -e constitution.txt
if [ $? -eq 1 ]; then
	hdfs dfs -copyFromLocal ~/shared/constitution.txt
fi
echo "deleting target folder ..."
/usr/bin/mvn clean
echo "creating target folder ...."
/usr/bin/mvn package

cp ~/IdeaProjects/Grep/target/Grep-1.0-SNAPSHOT.jar ~/hdp/pigandhive/labs/LABS_HOME/grepfolder
cd ~/hdp/pigandhive/labs/LABS_HOME/grepfolder

echo "searching for search word....."
yarn jar Grep-1.0-SNAPSHOT.jar constitution.txt grep_output the
if [ $? -eq 0  ]
then
	echo "Grep ran successfully!"
else
	echo "Grep did not run"
fi
