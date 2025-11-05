# 苍穹外卖后端启动脚本（调试模式）
# 显示完整启动日志，便于排查问题

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   苍穹外卖后端启动脚本（调试模式）" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查MySQL服务
Write-Host "步骤 1/4: 检查MySQL服务..." -ForegroundColor Yellow
try {
    $mysqlService = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue
    if ($mysqlService -and $mysqlService.Status -eq "Running") {
        Write-Host "   ✓ MySQL服务运行中" -ForegroundColor Green
    } else {
        Write-Host "   ✗ MySQL服务未运行" -ForegroundColor Red
        Write-Host "   请先启动MySQL服务: net start mysql" -ForegroundColor Yellow
        Read-Host "按回车键退出"
        exit 1
    }
} catch {
    Write-Host "   ! 无法检测MySQL服务状态，继续启动..." -ForegroundColor Yellow
}
Write-Host ""

# 2. 停止现有Java进程
Write-Host "步骤 2/4: 停止现有Java进程..." -ForegroundColor Yellow
$javaProcess = Get-Process java -ErrorAction SilentlyContinue
if ($javaProcess) {
    Stop-Process -Name java -Force
    Write-Host "   ✓ 已停止现有Java进程" -ForegroundColor Green
    Start-Sleep -Seconds 2
} else {
    Write-Host "   ✓ 无现有Java进程" -ForegroundColor Green
}
Write-Host ""

# 3. 切换到项目目录
Write-Host "步骤 3/4: 进入项目目录..." -ForegroundColor Yellow
$projectPath = "D:\gym\realwaimai\sky-take-out\sky-server"
if (Test-Path $projectPath) {
    Set-Location $projectPath
    Write-Host "   ✓ 当前目录: $projectPath" -ForegroundColor Green
} else {
    Write-Host "   ✗ 项目目录不存在: $projectPath" -ForegroundColor Red
    Read-Host "按回车键退出"
    exit 1
}
Write-Host ""

# 4. 启动Spring Boot服务
Write-Host "步骤 4/4: 启动Spring Boot服务..." -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$jarFile = "target\sky-server-1.0-SNAPSHOT.jar"
if (Test-Path $jarFile) {
    Write-Host "正在启动服务，请查看启动日志..." -ForegroundColor Green
    Write-Host "按 Ctrl+C 可停止服务" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    
    # 启动服务（前台运行，可看到日志）
    java -jar $jarFile --spring.profiles.active=dev
} else {
    Write-Host "   ✗ JAR文件不存在: $jarFile" -ForegroundColor Red
    Write-Host "   请先构建项目: mvn clean package -DskipTests" -ForegroundColor Yellow
    Read-Host "按回车键退出"
    exit 1
}

