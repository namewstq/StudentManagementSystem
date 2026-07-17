@echo off
chcp 65001 >nul
echo ========================================
echo 智慧公寓管理系统 - 构建脚本
echo ========================================
echo.

REM 检查 Maven 是否安装
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Maven，请先安装 Maven 并配置环境变量
    pause
    exit /b 1
)

echo [1/4] 清理旧的构建文件...
call mvn clean
if %errorlevel% neq 0 (
    echo [错误] 清理失败
    pause
    exit /b 1
)

echo.
echo [2/4] 编译项目...
call mvn compile
if %errorlevel% neq 0 (
    echo [错误] 编译失败
    pause
    exit /b 1
)

echo.
echo [3/4] 运行测试...
call mvn test
if %errorlevel% neq 0 (
    echo [警告] 测试失败，但继续构建
)

echo.
echo [4/4] 打包项目...
call mvn package -DskipTests
if %errorlevel% neq 0 (
    echo [错误] 打包失败
    pause
    exit /b 1
)

echo.
echo ========================================
echo 构建成功！
echo WAR 包位置: target\StudentManagementSystem-1.0-SNAPSHOT.war
echo ========================================
echo.
pause
