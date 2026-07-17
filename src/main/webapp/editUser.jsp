<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>编辑用户 - 智慧公寓</title>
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
        .btn:hover { background: #5568d3; }
        .btn-secondary {
            background: #6c757d;
            margin-left: 10px;
        }
        .btn-secondary:hover { background: #5a6268; }
        select.form-control {
            height: 42px;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/header.jsp" %>

<div class="container">
    <div class="form-card">
        <h1 class="page-title">✏️ 编辑用户</h1>
        
        <form action="<%= request.getContextPath() %>/user" method="post">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="id" value="${user.id}">
            
            <div class="form-group">
                <label>用户ID</label>
                <input type="text" class="form-control" value="${user.id}" readonly>
            </div>
            
            <div class="form-group">
                <label>用户名</label>
                <input type="text" class="form-control" value="${user.username}" readonly>
            </div>
            
            <div class="form-group">
                <label for="name">姓名 *</label>
                <input type="text" id="name" name="name" class="form-control" 
                       value="${user.name}" required>
            </div>
            
            <div class="form-group">
                <label for="phone">手机号 *</label>
                <input type="tel" id="phone" name="phone" class="form-control" 
                       value="${user.phone}" required>
            </div>
            
            <div class="form-group">
                <label for="idCard">身份证号 *</label>
                <input type="text" id="idCard" name="idCard" class="form-control" 
                       value="${user.idCard}" required>
            </div>
            
            <div class="form-group">
                <label for="role">角色</label>
                <select id="role" name="role" class="form-control" disabled>
                    <option value="STUDENT" ${user.role == 'STUDENT' ? 'selected' : ''}>学生</option>
                    <option value="REPAIR" ${user.role == 'REPAIR' ? 'selected' : ''}>维修人员</option>
                    <option value="ADMIN" ${user.role == 'ADMIN' ? 'selected' : ''}>管理员</option>
                </select>
                <input type="hidden" name="role" value="${user.role}">
            </div>
            
            <c:if test="${user.role == 'STUDENT'}">
                <div class="form-group">
                    <label for="dormitoryNo">宿舍号</label>
                    <input type="text" id="dormitoryNo" name="dormitoryNo" class="form-control" 
                           value="${user.dormitoryNo}">
                </div>
            </c:if>
            
            <c:if test="${user.role == 'REPAIR'}">
                <div class="form-group">
                    <label for="department">所属部门</label>
                    <input type="text" id="department" name="department" class="form-control" 
                           value="${user.department}">
                </div>
            </c:if>
            
            <div class="form-group">
                <label for="status">状态</label>
                <select id="status" name="status" class="form-control">
                    <option value="1" ${user.status == 1 ? 'selected' : ''}>正常</option>
                    <option value="0" ${user.status == 0 ? 'selected' : ''}>禁用</option>
                </select>
            </div>
            
            <div style="margin-top: 30px;">
                <button type="submit" class="btn">💾 保存修改</button>
                <a href="<%= request.getContextPath() %>/user?action=list" class="btn btn-secondary">返回列表</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>
