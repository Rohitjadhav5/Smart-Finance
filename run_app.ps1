Write-Host "🚀 Starting Smart Finance System..." -ForegroundColor Green

# Start Backend in a new window
Write-Host "Starting Backend Service..." -ForegroundColor Cyan
Start-Process cmd -ArgumentList "/c title Smart Finance Backend & mvn spring-boot:run" -WorkingDirectory "$PSScriptRoot"

# Start Frontend in a new window
Write-Host "Starting Frontend UI..." -ForegroundColor Cyan
Start-Process cmd -ArgumentList "/c title Smart Finance Frontend & cd frontend & npm run dev" -WorkingDirectory "$PSScriptRoot"

Write-Host "✅ Both services are starting in separate windows!" -ForegroundColor Green
Write-Host "Backend API: http://localhost:8080"
Write-Host "Frontend UI: http://localhost:5173"
