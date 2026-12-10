$jar = "$PSScriptRoot\..\fibonacci-service\target\fibonacci-service-1.0.jar"

Start-Process java -ArgumentList "-jar", $jar, "v1-1", "fibonacci-v1", "8081"
Start-Process java -ArgumentList "-jar", $jar, "v1-2", "fibonacci-v1", "8082"
Start-Process java -ArgumentList "-jar", $jar, "v2-1", "fibonacci-v2", "8083"
Start-Process java -ArgumentList "-jar", $jar, "v2-2", "fibonacci-v2", "8084"
