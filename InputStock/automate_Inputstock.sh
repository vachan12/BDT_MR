#!/bin/bash

#Author: 		vachan/Anant
#Creation date:		16-04-2026
#modification date:	16-04-2026
#Description:		Automate the build and run of InputStock Application
#Usage:			./automate_Inputstock
echo "deleting target folder ..."
/usr/bin/mvn clean
echo "creating target folder ...."
/usr/bin/mvn package

cp target/InputStock-1.0-SNAPSHOT.jar ~/hdp/pigandhive/labs/LABS_HOME/demos
cd ~/hdp/pigandhive/labs/LABS_HOME/demos/

test -d STOCKS
if [ $? -eq 1 ]
then
cp -r ~/shared/STOCKS .
fi

#echo "Copying STOCKS"


echo "running jar file......."
yarn jar InputStock-1.0-SNAPSHOT.jar hdfs.InputStockClass

echo "File stocks.csv created at HDFS home folder"
hdfs dfs -ls

echo "shell script ran successfully ! Process complete..."
