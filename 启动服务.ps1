Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  在线学习资源共享平台 - 服务启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/4] 清理并编译后端项目..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-Command", "cd backend; mvn clean compile -q" -Wait -NoNewWindow

Write-Host "[完成] 编译成功" -ForegroundColor Green
Write-Host ""

Write-Host "[2/4] 启动后端服务 (Spring Boot)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd backend; mvn spring-boot:run" -WindowStyle Normal

Write-Host "[3/4] 等待 8 秒让后端启动..." -ForegroundColor Gray
Start-Sleep -Seconds 8

Write-Host "[4/4] 启动前端服务 (Vite)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd frontend; npm run dev" -WindowStyle Normal

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  服务启动完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "后端地址: http://localhost:8085/api" -ForegroundColor White
Write-Host "前端地址: http://localhost:5173/ (如果被占用会自动切换端口)" -ForegroundColor White
Write-Host ""
Write-Host "提示：两个服务窗口可以单独关闭" -ForegroundColor Gray
Write-Host ""
Read-Host "按回车键关闭此窗口（服务将继续运行）"
