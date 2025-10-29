# Check if MySQL is installed and running
$mysqlService = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue
if (-not $mysqlService) {
    Write-Host "MySQL service not found. Please install MySQL Server first."
    exit 1
}

if ($mysqlService.Status -ne "Running") {
    Write-Host "Starting MySQL service..."
    Start-Service $mysqlService.Name
}

# Import the database schema
Write-Host "Creating database and tables..."
Write-Host "Enter your MySQL root password:"
mysql -u root -p < "db\schema.sql"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Database setup completed successfully!"
} else {
    Write-Host "Database setup failed!"
}