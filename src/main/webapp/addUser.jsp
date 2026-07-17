<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>添加用户 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 800px; margin: 30px auto; padding: 0 20px; }
        .form-card {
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
        }
        .btn:hover { background: #5568d3; }
        .btn-secondary {
            background: #6c757d;
            margin-left: 10px;
        }
        .btn-secondary:hover { background: #5a6268; }
        select.form-control {
            height: 42px;
        }
        .role-hint {
            font-size: 12px;
            color: #999;
            margin-top: 5px;
        }
        .role-fields {
            display: none;
            margin-top: 15px;
            padding: 15px;
            background: #f9f9f9;
            border-radius: 8px;
        }
        .role-fields.active {
            display: block;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/header.jsp" %>

<div class="container">
    <div class="form-card">
        <h1 class="page-title">➕ 添加用户</h1>
        
        <form action="<%= request.getContextPath() %>/user" method="post" id="addUserForm">
            <input type="hidden" name="action" value="add">
            
            <div class="form-group">
                <label for="username">用户名（学号/工号） *</label>
                <input type="text" id="username" name="username" class="form-control" 
                       placeholder="请输入学号或工号" required>
            </div>
            
            <div class="form-group">
                <label for="password">密码 *</label>
                <input type="password" id="password" name="password" class="form-control" 
                       placeholder="请输入密码（至少6位）" required minlength="6">
            </div>
            
            <div class="form-group">
                <label for="name">姓名 *</label>
                <input type="text" id="name" name="name" class="form-control" 
                       placeholder="请输入真实姓名" required>
            </div>
            
            <div class="form-group">
                <label for="phone">手机号 *</label>
                <input type="tel" id="phone" name="phone" class="form-control" 
                       placeholder="请输入11位手机号" required pattern="[0-9]{11}">
            </div>
            
            <div class="form-group">
                <label for="idCard">身份证号 *</label>
                <input type="text" id="idCard" name="idCard" class="form-control" 
                       placeholder="请输入18位身份证号" required pattern="[0-9Xx]{18}">
            </div>
            
            <div class="form-group">
                <label for="role">角色 *</label>
                <select id="role" name="role" class="form-control" required onchange="showRoleFields()">
                    <option value="">请选择角色</option>
                    <option value="STUDENT">学生</option>
                    <option value="REPAIR">维修人员</option>
                    <option value="ADMIN">管理员</option>
                </select>
                <div class="role-hint">选择不同角色会显示对应的额外字段</div>
            </div>
            
            <!-- 学生专属字段 -->
            <div id="studentFields" class="role-fields">
                <div class="form-group">
                    <label for="dormitoryNo">宿舍号 *</label>
                    <input type="text" id="dormitoryNo" name="dormitoryNo" class="form-control" 
                           placeholder="例如：A栋-301">
                </div>
            </div>
            
            <!-- 维修人员专属字段 -->
            <div id="repairFields" class="role-fields">
                <div class="form-group">
                    <label for="department">所属部门 *</label>
                    <input type="text" id="department" name="department" class="form-control" 
                           placeholder="例如：后勤维修部">
                </div>
            </div>
            
            <div style="margin-top: 30px;">
                <button type="submit" class="btn">✅ 添加用户</button>
                <a href="<%= request.getContextPath() %>/user?action=list" class="btn btn-secondary">返回列表</a>
            </div>
        </form>
    </div>
</div>

<script>
function showRoleFields() {
    var role = document.getElementById('role').value;
    
    // 隐藏所有角色字段
    document.getElementById('studentFields').classList.remove('active');
    document.getElementById('repairFields').classList.remove('active');
    
    // 根据选择的角色显示对应字段
    if (role === 'STUDENT') {
        document.getElementById('studentFields').classList.add('active');
        document.getElementById('dormitoryNo').required = true;
        document.getElementById('department').required = false;
    } else if (role === 'REPAIR') {
        document.getElementById('repairFields').classList.add('active');
        document.getElementById('department').required = true;
        document.getElementById('dormitoryNo').required = false;
    } else {
        document.getElementById('dormitoryNo').required = false;
        document.getElementById('department').required = false;
    }
}

// 表单提交前验证
document.getElementById('addUserForm').addEventListener('submit', function(e) {
    var role = document.getElementById('role').value;
    
    if (role === 'STUDENT') {
        var dormitoryNo = document.getElementById('dormitoryNo').value;
        if (!dormitoryNo || dormitoryNo.trim() === '') {
            e.preventDefault();
            alert('请填写宿舍号');
        }
    } else if (role === 'REPAIR') {
        var department = document.getElementById('department').value;
        if (!department || department.trim() === '') {
            e.preventDefault();
            alert('请填写所属部门');
        }
    }
});
</script>
</body>
</html>
