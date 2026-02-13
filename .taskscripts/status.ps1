# Service status checker
$services = @(
    @{ Name = "Docker Infra";     Port = 0 },
    @{ Name = "Eureka";           Port = 8761 },
    @{ Name = "API Gateway";      Port = 8090 },
    @{ Name = "Catalog";          Port = 8081 },
    @{ Name = "User Management";  Port = 8082 },
    @{ Name = "Cart";             Port = 8083 },
    @{ Name = "Order";            Port = 8084 },
    @{ Name = "Notification";     Port = 8085 },
    @{ Name = "Frontend";         Port = 3000 }
)

Write-Host ""
Write-Host "  SERVICE              PORT    STATUS" -ForegroundColor Cyan
Write-Host "  -------------------  ------  ------" -ForegroundColor DarkGray

foreach ($s in $services) {
    if ($s.Port -eq 0) {
        $containers = docker ps --format "{{.Names}}" 2>$null
        $running = ($containers | Measure-Object).Count -gt 0
        $portStr = "  -   "
    } else {
        $conn = Get-NetTCPConnection -LocalPort $s.Port -State Listen -ErrorAction SilentlyContinue
        $running = ($conn | Measure-Object).Count -gt 0
        $portStr = $s.Port.ToString().PadLeft(5)
    }

    $status = if ($running) { "UP" } else { "DOWN" }
    $color  = if ($running) { "Green" } else { "Red" }

    Write-Host ("  {0,-20} {1}    " -f $s.Name, $portStr) -NoNewline
    Write-Host $status -ForegroundColor $color
}

# Show log files if any exist
if (Test-Path "logs") {
    $logFiles = Get-ChildItem "logs" -Filter "*.log" | Where-Object { $_.Length -gt 0 }
    if ($logFiles.Count -gt 0) {
        Write-Host ""
        Write-Host "  LOG FILES:" -ForegroundColor Cyan
        foreach ($f in $logFiles) {
            $size = if ($f.Length -gt 1MB) { "{0:N1} MB" -f ($f.Length / 1MB) } else { "{0:N0} KB" -f ($f.Length / 1KB) }
            Write-Host "    logs/$($f.Name) ($size)" -ForegroundColor DarkGray
        }
        Write-Host "    View logs: task logs -- <service-name>" -ForegroundColor DarkGray
    }
}

Write-Host ""
