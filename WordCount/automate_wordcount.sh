#!/bin/bash

#Author:                             Anant/Vachan
#Creating Date:                      16-04-2026
#Description:                        Automate maven
#Usage:                              ./automate_wordcount.sh
mvn clean
mvn package

cp ~/IdeaProjects/WordCount/target/WordCount-1.0-SNAPSHOT.jar ~/hdp/pigandhive/labs/LABS_HOME/mr_lab/mr_lab1.1
cd ~/hdp/pigandhive/labs/LABS_HOME/mr_lab/mr_lab1.1

yarn jar WordCount-1.0-SNAPSHOT.jar wordcount.WordCountJob constitution.txt wordcount_output 


hdfs dfs -ls


hdfs dfs -ls wordcount_output

hdfs dfs -cat wordcount_output/part-r-00000

