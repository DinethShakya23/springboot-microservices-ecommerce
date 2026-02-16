param(
    [Parameter(Mandatory=$true)]
    [int]$Port
)

Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | 
    ForEach-Object { 
        Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue 
    }
