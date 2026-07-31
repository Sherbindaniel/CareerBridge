@echo off
SET JAVA_HOME=C:\Program Files\Java\jdk-21.0.12
SET PATH=%JAVA_HOME%\bin;%PATH%
SET MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6-bin\3311e1d4\apache-maven-3.9.6
SET PATH=%MAVEN_HOME%\bin;%PATH%
mvn %*
