<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>用户管理 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 1400px; margin: 30px auto; padding: 0 20px; }
        .page-header { 
            background: white; 
            padding: 20px; 
            border-radius: 10px; 
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .page-title { font-size: 24px; color: #333; }
        .btn { 
            padding: 10px 20px; 
            background: #667eea; 
            color: white; 
            text-decoration: none;
            border-radius: 5px; 
            border: none;
            cursor: pointer;
            font-size: 14px;
        }
        .btn:hover { background: #5568d3; }
        .btn-danger { background: #dc3545; }
        .btn-danger:hover { background: #c82333; }
        .user-table {
            width: 100%;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .user-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .user-table th {
            background: #667eea;
            color: white;
            padding: 15px;
            text-align: left;
        }
        .user-table td {
            padding: 12px 15px;
            border-bottom: 1px solid #eee;
        }
        .user-table tr:hover {
            background: #f9f9f9;
        }
        .role-badge {
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
        }
        .role-student { background: #d4edda; color: #155724; }
        .role-repair { background: #cce5ff; color: #004085; }
        .role-admin { background: #fff3cd; color: #856404; }
        .status-active { color: #28a745; font-weight: bold; }
        .status-inactive { color: #dc3545; font-weight: bold; }
        .filter-bar {
            background: white;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .filter-bar select {
            padding: 8px 15px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

<div class="container">
    <div class="page-header">
        <h1 class="page-title">👥 用户管理</h1>
        <a href="<%= request.getContextPath() %>/addUser.jsp" class="btn">+ 添加用户</a>
    </div>
    
    <div class="filter-bar">
        <label>角色筛选：</label>
        <select onchange="filterByRole(this.value)">
            <option value="" ${empty selectedRole ? 'selected' : ''}>全部</option>
            <option value="STUDENT" ${selectedRole == 'STUDENT' ? 'selected' : ''}>学生</option>
            <option value="REPAIR" ${selectedRole == 'REPAIR' ? 'selected' : ''}>维修人员</option>
            <option value="ADMIN" ${selectedRole == 'ADMIN' ? 'selected' : ''}>管理员</option>
        </select>
    </div>
    
    <div class="user-table">
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>姓名</th>
                    <th>手机号</th>
                    <th>角色</th>
                    <th>宿舍号/部门</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>操作</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="user" items="${users}">
                    <tr>
                        <td>${user.id}</td>
                        <td>${user.username}</td>
                        <td>${user.name}</td>
                        <td>${user.phone}</td>
                        <td>
                            <span class="role-badge role-${user.role.toLowerCase()}">
                                ${user.role == 'STUDENT' ? '学生' : user.role == 'REPAIR' ? '维修人员' : '管理员'}
                            </span>
                        </td>
                        <td>${user.role == 'STUDENT' ? user.dormitoryNo : user.department}</td>
                        <td>
                            <span class="${user.status == 1 ? 'status-active' : 'status-inactive'}">
                                ${user.status == 1 ? '正常' : '禁用'}
                            </span>
                        </td>
                        <td>
                            ${user.createTime}
                        </td>
                        <td>
                            <button onclick="editUser(${user.id})" class="btn" style="padding: 5px 10px; font-size: 12px;">编辑</button>
                            <button onclick="deleteUser(${user.id})" class="btn btn-danger" style="padding: 5px 10px; font-size: 12px;">删除</button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script>
var CONTEXT_PATH = '<%= request.getContextPath() %>';

function filterByRole(role) {
    console.log('[Filter] Selected role:', role);
    console.log('[Filter] CONTEXT_PATH:', CONTEXT_PATH);
    
    if (role && role.trim() !== '') {
        var url = CONTEXT_PATH + '/user?action=list&role=' + role;
        console.log('[Filter] Redirecting to:', url);
        window.location.href = url;
    } else {
        var url = CONTEXT_PATH + '/user?action=list';
        console.log('[Filter] Redirecting to (all):', url);
        window.location.href = url;
    }
}

function editUser(userId) {
    window.location.href = CONTEXT_PATH + '/user?action=edit&id=' + userId;
}

function deleteUser(userId) {
    if (confirm('确定要删除这个用户吗？')) {
        window.location.href = CONTEXT_PATH + '/user?action=delete&id=' + userId;
    }
}
</script>
</body>
</html>
