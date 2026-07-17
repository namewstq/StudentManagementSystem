<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>修改密码 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 600px; margin: 30px auto; padding: 0 20px; }
        .password-card {
            background: white;
            border-radius: 15px;
            padding: 40px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }
        .page-title {
            font-size: 24px;
            color: #333;
            margin-bottom: 30px;
            padding-bottom: 15px;
            border-bottom: 2px solid #667eea;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #555;
            font-weight: bold;
        }
        .form-control {
            width: 100%;
            padding: 10px 15px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .form-control:focus {
            outline: none;
            border-color: #667eea;
        }
        .btn {
            padding: 12px 30px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.3s;
            width: 100%;
        }
        .btn:hover {
            background: #5568d3;
        }
        .alert {
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
            display: none;
        }
        .alert-success {
            background: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
        }
        .alert-error {
            background: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        .tips {
            margin-top: 20px;
            padding: 15px;
            background: #f9f9f9;
            border-radius: 8px;
            font-size: 13px;
            color: #666;
        }
        .tips strong {
            color: #333;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/header.jsp" %>

<div class="container">
    <div class="password-card">
        <h1 class="page-title">🔐 修改密码</h1>
        
        <div id="alertBox" class="alert"></div>
        
        <form id="passwordForm" onsubmit="return changePassword(event)">
            <div class="form-group">
                <label for="oldPassword">原密码 *</label>
                <input type="password" id="oldPassword" name="oldPassword" class="form-control" 
                       required>
            </div>
            
            <div class="form-group">
                <label for="newPassword">新密码 *</label>
                <input type="password" id="newPassword" name="newPassword" class="form-control" 
                       required minlength="6">
            </div>
            
            <div class="form-group">
                <label for="confirmPassword">确认新密码 *</label>
                <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" 
                       required minlength="6">
            </div>
            
            <button type="submit" class="btn">✅ 确认修改</button>
        </form>
        
        <div class="tips">
            <strong>💡 密码要求：</strong><br>
            • 密码长度不能少于6位<br>
            • 建议包含字母和数字的组合<br>
            • 定期更换密码以保证账户安全
        </div>
    </div>
</div>

<script>
function changePassword(event) {
    event.preventDefault();
    
    var oldPassword = document.getElementById('oldPassword').value;
    var newPassword = document.getElementById('newPassword').value;
    var confirmPassword = document.getElementById('confirmPassword').value;
    
    console.log('修改密码 - oldPassword:', oldPassword);
    console.log('修改密码 - newPassword:', newPassword);
    console.log('修改密码 - confirmPassword:', confirmPassword);
    
    if (!oldPassword || oldPassword.trim() === '') {
        showAlert('请输入原密码', false);
        return false;
    }
    
    if (!newPassword || newPassword.trim() === '') {
        showAlert('请输入新密码', false);
        return false;
    }
    
    if (!confirmPassword || confirmPassword.trim() === '') {
        showAlert('请确认新密码', false);
        return false;
    }
    
    if (newPassword !== confirmPassword) {
        showAlert('两次输入的新密码不一致', false);
        return false;
    }
    
    if (newPassword.length < 6) {
        showAlert('新密码长度不能少于6位', false);
        return false;
    }
    
    // 使用URLSearchParams而不是FormData,因为后端需要form-urlencoded格式
    var params = new URLSearchParams();
    params.append('oldPassword', oldPassword);
    params.append('newPassword', newPassword);
    params.append('confirmPassword', confirmPassword);
    
    console.log('开始提交密码修改请求...');
    
    fetch('<%= request.getContextPath() %>/changePassword', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
        },
        body: params
    })
    .then(response => {
        console.log('响应状态:', response.status);
        return response.json();
    })
    .then(data => {
        console.log('服务器响应:', data);
        showAlert(data.message, data.success);
        if (data.success) {
            setTimeout(function() {
                window.location.href = '<%= request.getContextPath() %>/login.jsp';
            }, 2000);
        }
    })
    .catch(error => {
        console.error('请求错误:', error);
        showAlert('网络错误,请稍后重试', false);
    });
    
    return false;
}

function showAlert(message, isSuccess) {
    var alertBox = document.getElementById('alertBox');
    alertBox.textContent = message;
    alertBox.className = 'alert ' + (isSuccess ? 'alert-success' : 'alert-error');
    alertBox.style.display = 'block';
    
    if (isSuccess) {
        setTimeout(function() {
            alertBox.style.display = 'none';
        }, 2000);
    }
}
</script>
</body>
</html>
