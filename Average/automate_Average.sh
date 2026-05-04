#!/bin/bash

#Author:                             Anant/Vachan
#Creating Date:                      26-04-2026
#Description:                        Automate maven
#Usage:                              ./automate_average.sh

export HADOOP_HOME=/home/talentum/hadoop

export PATH=$PATH:$HADOOP_HOME/bin:$HADOOP_HOME/sbin

cd "$(dirname "$0")"

hdfs dfs -test -e counties

if [ $? -eq 0 ]; then
	hdfs dfs -rm -R counties 
fi
hdfs dfs -put ~/hdp/pigandhive/labs/LABS_HOME/counties

/usr/bin/mvn -X clean

/usr/bin/mvn -X package

echo "=====================Calculating Average=========================="

yarn jar target/Average-1.0-SNAPSHOT.jar average.AverageJob

if [ $? -eq 0 ]; then
	echo "Execution successful"
else
	echo "Execution unsuccessful"
fi 

echo "Output: "
hdfs dfs -ls average
if [ $? -eq 0 ]; then
	hdfs dfs -cat average/part-r-00000
	echo "Execution of Average Successful"
else
	echo "Faulty Output"
fi

echo "=====================Appending Good and Bad=========================="

yarn jar target/Average-1.0-SNAPSHOT.jar average1.AverageJobGoodBad

hdfs dfs -cat average/goodbadappend/part-r-00000

echo "Execution to append Good and Bad Successful"


echo "=====================Counting Good and Bad=========================="

yarn jar target/Average-1.0-SNAPSHOT.jar average1.AverageJobCountGoodBad

hdfs dfs -cat average/goodbadcount/part-r-00000

echo "Execution to count Good and Bad Successful"


