#!/bin/bash

#Author:                             Anant/Vachan
#Creating Date:                      16-04-2026
#Description:                        Automate maven
#Usage:                              ./hdfs_web_automation.sh

mvn clean
mvn package

ls ~/hdp/pigandhive/labs/LABS_HOME/hdfs_lab/hdfs_lab1.4/HDFS_API/counties
if [ $? -eq 1 ]; then
	cp ~/shared/counties ~/hdp/pigandhive/labs/LABS_HOME/hdfs_lab/hdfs_lab1.4/HDFS_API
fi

cp ~/IdeaProjects/HDFS_API/target/Counties-1.0-SNAPSHOT.jar ~/hdp/pigandhive/labs/LABS_HOME/hdfs_lab/hdfs_lab1.4/HDFS_API
cd ~/hdp/pigandhive/labs/LABS_HOME/hdfs_lab/hdfs_lab1.4/HDFS_API
yarn jar Counties-1.0-SNAPSHOT.jar hdfs.InputCounties

hdfs dfs -ls
