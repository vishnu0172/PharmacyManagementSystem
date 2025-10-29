# Download MySQL Connector if not exists
$connectorFile = "lib\mysql-connector-j-8.4.0.jar"
if (-not (Test-Path $connectorFile)) {
    Write-Host "Downloading MySQL Connector/J..."
    $url = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar"
    Invoke-WebRequest -Uri $url -OutFile $connectorFile
}

# Create bin directory if not exists
mkdir -Force bin | Out-Null

# Compile all Java files
Write-Host "Compiling Java files..."
$classpath = "bin;$connectorFile"

# Compile in correct order
javac -cp $classpath -d bin src\com\pharmacy\model\*.java
if ($LASTEXITCODE -eq 0) {
    javac -cp $classpath -d bin src\com\pharmacy\util\*.java
    if ($LASTEXITCODE -eq 0) {
        javac -cp $classpath -d bin src\com\pharmacy\dao\*.java
        if ($LASTEXITCODE -eq 0) {
            javac -cp $classpath -d bin src\com\pharmacy\ui\*.java src\com\pharmacy\Main.java
            if ($LASTEXITCODE -eq 0) {
                Write-Host "Compilation successful!"
                Write-Host "To run the application, use:"
                Write-Host "java -cp `"bin;$connectorFile`" com.pharmacy.Main"
            }
        }
    }
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed!"
    exit 1
}