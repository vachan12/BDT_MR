#!/bin/bash

#Author:                             Anant/Vachan
#Creating Date:                      26-04-2026
#Description:                        Automate good bad count
#Usage:                              ./automate_goodbad_average.sh

mvn clean

mvn package

jar -tf /target/Average-1.0-SNAPSHOT.jar

yarn 


