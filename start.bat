@echo off
chcp 65001 >nul
echo ========================================
echo WZ AI Test Spring Boot 项目启动脚本
echo ========================================
echo.

REM 检查Java环境
echo 正在检查Java环境...
java -version
if %errorlevel% neq 0 (
    echo [错误] Java环境未安装或配置不正确！
    pause
    exit /b 1
)
echo Java环境检查通过！
echo.

REM 设置环境变量
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_341
set PATH=%JAVA_HOME%\bin;%PATH%

REM 切换到项目目录
cd /d "%~dp0"

echo 当前目录: %CD%
echo.

echo ========================================
echo 项目说明
echo ========================================
echo 项目已转换为标准的SpringBoot项目结构
echo ========================================
echo.
echo 项目结构：
echo ├── pom.xml (Maven配置文件)
echo ├── src/
echo │   ├── main/
echo │   │   ├── java/
echo │   │   │   └── com/example/wzaitest/
echo │   │   │       ├── WzAiTestApplication.java (主启动类)
echo │   │   │       └── controller/
echo │   │   │           └── TestController.java (测试接口)
echo │   │   └── resources/
echo │   │       ├── application.properties (配置文件)
echo │   │       └── static/
echo │   │           └── login.html (登录页面)
echo └── start.bat (启动脚本)
echo.
echo ========================================
echo 可用的API接口
echo ========================================
echo GET  http://localhost:8080/api/health     - 健康检查
echo GET  http://localhost:8080/api/hello       - 问候接口
echo POST http://localhost:8080/api/echo        - 回显接口
echo POST http://localhost:8080/api/login       - 登录接口
echo GET  http://localhost:8080/api/user/{id}   - 获取用户信息
echo GET  http://localhost:8080/api/endpoints   - 接口列表
echo.
echo 登录页面：http://localhost:8080/login.html
echo.
echo ========================================
echo 启动说明
echo ========================================
echo 方式1：使用Maven (推荐)
echo     mvn clean install
echo     mvn spring-boot:run
echo.
echo 方式2：使用IDE
echo     在IDEA中直接运行 WzAiTestApplication.java
echo.
echo 方式3：手动编译运行
echo     javac -cp ".;lib/*" src/main/java/com/example/wzaitest/WzAiTestApplication.java
echo     java -cp ".;lib/*;src/main/java" com.example.wzaitest.WzAiTestApplication
echo.
echo 注意：如果Maven不可用，请先安装Maven或使用IDE直接运行
echo ========================================
echo.

pause