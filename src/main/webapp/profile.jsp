<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>个人中心 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 800px; margin: 30px auto; padding: 0 20px; }
        .profile-card {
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
        .form-control[readonly] {
            background: #f5f5f5;
            cursor: not-allowed;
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
        }
        .btn:hover {
            background: #5568d3;
        }
        .info-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;
            margin-bottom: 30px;
        }
        .info-item {
            padding: 15px;
            background: #f9f9f9;
            border-radius: 8px;
        }
        .info-label {
            color: #999;
            font-size: 13px;
            margin-bottom: 5px;
        }
        .info-value {
            color: #333;
            font-size: 16px;
            font-weight: bold;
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
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/header.jsp" %>

<div class="container">
    <div class="profile-card">
        <h1 class="page-title">👤 个人中心</h1>
        
        <div id="alertBox" class="alert"></div>
        
        <div class="info-grid">
            <div class="info-item">
                <div class="info-label">用户ID</div>
                <div class="info-value">${user.id}</div>
            </div>
            <div class="info-item">
                <div class="info-label">用户名</div>
                <div class="info-value">${user.username}</div>
            </div>
            <div class="info-item">
                <div class="info-label">角色</div>
                <div class="info-value">
                    ${user.role == 'STUDENT' ? '学生' : user.role == 'REPAIR' ? '维修人员' : '管理员'}
                </div>
            </div>
            <div class="info-item">
                <div class="info-label">身份证号</div>
                <div class="info-value">${user.idCard}</div>
            </div>
            <c:if test="${user.role == 'STUDENT'}">
                <div class="info-item">
                    <div class="info-label">宿舍号</div>
                    <div class="info-value">${user.dormitoryNo}</div>
                </div>
            </c:if>
            <c:if test="${user.role == 'REPAIR'}">
                <div class="info-item">
                    <div class="info-label">所属部门</div>
                    <div class="info-value">${user.department}</div>
                </div>
            </c:if>
        </div>
        
        <form id="profileForm" onsubmit="return updateProfile(event)">
            <div class="form-group">
                <label for="name">姓名 *</label>
                <input type="text" id="name" name="name" class="form-control" 
                       value="${user.name}" required>
            </div>
            
            <div class="form-group">
                <label for="phone">手机号 *</label>
                <input type="tel" id="phone" name="phone" class="form-control" 
                       value="${user.phone}" required pattern="[0-9]{11}">
            </div>
            
            <button type="submit" class="btn">💾 保存修改</button>
        </form>
    </div>
</div>

<script>
function updateProfile(event) {
    event.preventDefault();
    
    var name = document.getElementById('name').value;
    var phone = document.getElementById('phone').value;
    
    console.log('提交数据 - name:', name, 'phone:', phone);
    
    if (!name || name.trim() === '') {
        showAlert('姓名不能为空', false);
        return false;
    }
    
    if (!phone || phone.trim() === '') {
        showAlert('手机号不能为空', false);
        return false;
    }
    
    // 使用URLSearchParams而不是FormData
    var params = new URLSearchParams();
    params.append('name', name);
    params.append('phone', phone);
    
    console.log('开始提交表单...');
    
    fetch('<%= request.getContextPath() %>/profile', {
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
                window.location.reload();
            }, 1500);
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
    
    setTimeout(function() {
        alertBox.style.display = 'none';
    }, 3000);
}
</script>
</body>
</html>
