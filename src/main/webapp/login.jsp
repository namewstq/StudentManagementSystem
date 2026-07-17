<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>登录 - 攀枝花学院智慧公寓</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/validate.js"></script>
    <script src="js/token-manager.js"></script>
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            font-family: 'Microsoft YaHei', Arial, sans-serif;
        }
        .login-card {
            max-width: 400px;
            margin: 100px auto;
            padding: 40px;
            background: white;
            border-radius: 10px;
            box-shadow: 0 10px 25px rgba(0,0,0,0.2);
        }
        .login-card h2 {
            text-align: center;
            color: #333;
            margin-bottom: 30px;
        }
        .system-name {
            text-align: center;
            color: #666;
            font-size: 14px;
            margin-top: 10px;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 5px;
            color: #555;
        }
        .form-control {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .btn {
            width: 100%;
            padding: 12px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.3s;
        }
        .btn:hover {
            background: #5568d3;
        }
        .error {
            color: red;
            margin-top: 15px;
            text-align: center;
        }
        .remember-me {
            display: flex;
            align-items: center;
        }
        .remember-me input[type="checkbox"] {
            margin-right: 5px;
        }
    </style>
</head>
<body>
<div class="container">
    <div class="login-card">
        <h2>🏠 智慧公寓管理系统</h2>
        <p class="system-name">攀枝花学院</p>
        <form id="loginForm">
            <div class="form-group">
                <label for="username">用户名（学号/工号）</label>
                <input type="text" id="username" name="username" class="form-control" 
                       placeholder="请输入学号或工号" required>
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input type="password" id="password" name="password" class="form-control" 
                       placeholder="请输入密码" required>
            </div>
            <div class="form-group remember-me">
                <input type="checkbox" id="remember" name="remember">
                <label for="remember" style="display: inline; margin-left: 5px;">记住我 (三天免登录)</label>
            </div>
            <button type="submit" class="btn" id="loginBtn">登录</button>
        </form>
        <div id="errorArea" class="error" style="display: none;"></div>
        <div style="margin-top: 20px; padding: 15px; background: #f5f5f5; border-radius: 5px; font-size: 12px;">
            <strong>测试账号：</strong><br>
            学生：20210001 / student123<br>
            维修：repair001 / repair123<br>
            管理：admin / admin123
        </div>
    </div>
</div>

<script>
    // 处理表单提交
    document.getElementById('loginForm').addEventListener('submit', async function(e) {
        e.preventDefault();
        
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;
        const loginBtn = document.getElementById('loginBtn');
        const errorArea = document.getElementById('errorArea');
        
        // 禁用按钮，显示加载状态
        loginBtn.disabled = true;
        loginBtn.textContent = '登录中...';
        errorArea.style.display = 'none';
        
        try {
            const response = await fetch('${pageContext.request.contextPath}/api/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });
            
            const result = await response.json();
            
            console.log('登录响应:', result);
            console.log('用户角色:', result.data?.user?.role);
            
            if (result.code === 200 && result.data) {
                // 保存Token
                TokenManager.saveTokens(
                    result.data.accessToken, 
                    result.data.refreshToken
                );
                
                // 根据角色跳转（trim处理可能的空格）
                const role = (result.data.user.role || '').trim().toUpperCase();
                let redirectUrl = '${pageContext.request.contextPath}/';
                
                console.log('处理后的角色:', role);
                
                switch(role) {
                    case 'STUDENT':
                        redirectUrl += 'repair?action=myList';
                        break;
                    case 'REPAIR':
                        redirectUrl += 'repair?action=pending';
                        break;
                    case 'ADMIN':
                        redirectUrl += 'user?action=list';
                        break;
                    default:
                        redirectUrl += 'dashboard.jsp';
                }
                
                console.log('✅ 登录成功，跳转到:', redirectUrl);
                
                // 延迟500ms跳转，确保Token已保存
                setTimeout(() => {
                    window.location.href = redirectUrl;
                }, 500);
            } else {
                // 显示错误信息
                errorArea.textContent = result.message || '登录失败';
                errorArea.style.display = 'block';
                loginBtn.disabled = false;
                loginBtn.textContent = '登录';
            }
        } catch (error) {
            console.error('登录请求失败:', error);
            errorArea.textContent = '网络错误，请稍后重试';
            errorArea.style.display = 'block';
            loginBtn.disabled = false;
            loginBtn.textContent = '登录';
        }
    });
</script>
</body>
</html>