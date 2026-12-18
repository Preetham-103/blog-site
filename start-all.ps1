# Starts the whole Blog Site, each part in its own PowerShell window.
# Order: the three services, then the gateway, then Angular.
$root = $PSScriptRoot

foreach ($svc in 'user-service', 'blog-service', 'engagement-service', 'api-gateway') {
    Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$root\$svc'; .\mvnw.cmd spring-boot:run"
    Start-Sleep -Seconds 3
}

Start-Process powershell -ArgumentList '-NoExit', '-Command', "Set-Location '$root\blog-ui'; npm start"

Write-Host 'Starting... open http://localhost:4200 once all windows say "Started" / "Local:".'
