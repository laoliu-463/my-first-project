# 快速安装Redis for Windows脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Redis 快速安装脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Redis下载地址
$redisUrl = "https://github.com/tporadowski/redis/releases/download/v5.0.14.1/Redis-x64-5.0.14.1.zip"
$redisZip = "Redis.zip"
$redisDir = "D:\gym\realwaimai\redis"

Write-Host "1. 下载Redis..." -ForegroundColor Yellow
Invoke-WebRequest -Uri $redisUrl -OutFile $redisZip

Write-Host "2. 解压Redis..." -ForegroundColor Yellow
Expand-Archive -Path $redisZip -DestinationPath $redisDir -Force

Write-Host "3. 清理临时文件..." -ForegroundColor Yellow
Remove-Item $redisZip

Write-Host "" 
Write-Host "✅ Redis安装完成！" -ForegroundColor Green
Write-Host ""
Write-Host "启动Redis：" -ForegroundColor Cyan
Write-Host "  cd $redisDir" -ForegroundColor White
Write-Host "  .\redis-server.exe" -ForegroundColor White
Write-Host ""

# 询问是否立即启动
$start = Read-Host "是否立即启动Redis? (Y/N)"
if ($start -eq "Y" -or $start -eq "y") {
    Write-Host "正在启动Redis..." -ForegroundColor Yellow
    Start-Process -FilePath "$redisDir\redis-server.exe" -WorkingDirectory $redisDir
    Write-Host "✅ Redis已启动！" -ForegroundColor Green
}

