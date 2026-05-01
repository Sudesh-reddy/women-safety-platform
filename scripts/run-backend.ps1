$ErrorActionPreference = "Stop"

$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

Set-Location "C:\Users\sudesh reddy\OneDrive\Documents\women-safety-platform\backend"
& "C:\Users\sudesh reddy\apache-maven-3.9.14\bin\mvn.cmd" spring-boot:run
