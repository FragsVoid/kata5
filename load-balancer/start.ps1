$jar = "$PSScriptRoot\..\fibonacci-service\target\fibonacci-service-1.0.jar"

Start-Process java -ArgumentList "-jar", $jar, "v1-a", "fibonacci-v1", "8081"
Start-Process java -ArgumentList "-jar", $jar, "v1-b", "fibonacci-v1", "8082"
Start-Process java -ArgumentList "-jar", $jar, "v2-a", "fibonacci-v2", "8083"
Start-Process java -ArgumentList "-jar", $jar, "v2-b", "fibonacci-v2", "8084"
