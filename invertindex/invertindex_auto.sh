#!/bin/bash

hdfs dfs -test -e hortonworks.txt

if [ $? -eq 1 ]; then
	hdfs dfs -put ~/shared/InvertedIndex/hortonworks.txt 
fi

/usr/bin/mvn -X clean

/usr/bin/mvn -X package


#cp ~/IdeaProjects/invertindex/target/invertindex-1.0-SNAPSHOT.jar ~/hdp/pigandhive/labs/LABS_HOME/inverted_folder

yarn jar target/invertindex-1.0-SNAPSHOT.jar hortonworks.txt inverted_output

if [ $? -eq 0 ]; then
	echo "Execution successful"
else
	echo "Execution unsuccessful"
fi 
