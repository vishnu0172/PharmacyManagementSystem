# Run the main application
$connectorFile = "lib\mysql-connector-j-8.4.0.jar"
if (-not (Test-Path $connectorFile)) {
    Write-Host "MySQL Connector not found. Please run build.ps1 first."
    exit 1
}

Write-Host "Starting Pharmacy Management System..."
java -cp "bin;$connectorFile" com.pharmacy.Main