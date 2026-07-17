<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
        response.sendError(403, "权限不足");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>发布公告 - 智慧公寓管理系统</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <style>
        .form-container {
            max-width: 800px;
            margin: 20px auto;
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 500;
            color: #303133;
        }
        .form-group input,
        .form-group textarea,
        .form-group select {
            width: 100%;
            padding: 10px;
            border: 1px solid #DCDFE6;
            border-radius: 4px;
            font-size: 14px;
        }
        .form-group textarea {
            min-height: 200px;
            resize: vertical;
        }
        .form-actions {
            display: flex;
            gap: 10px;
            justify-content: flex-end;
        }
        .btn {
            padding: 10px 20px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 14px;
        }
        .btn-primary {
            background: #409EFF;
            color: white;
        }
        .btn-secondary {
            background: #909399;
            color: white;
        }
        .btn:hover {
            opacity: 0.9;
        }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/header.jsp" %>
    
    <div class="container">
        <div class="form-container">
            <h2 style="margin-bottom: 30px;">发布公告</h2>
            
            <form id="announcementForm">
                <div class="form-group">
                    <label>公告标题 *</label>
                    <input type="text" name="title" required placeholder="请输入公告标题">
                </div>
                
                <div class="form-group">
                    <label>公告内容 *</label>
                    <textarea name="content" required placeholder="请输入公告内容"></textarea>
                </div>
                
                <div class="form-group">
                    <label>发布范围</label>
                    <select name="rangeType">
                        <option value="1">全校</option>
                        <option value="2">指定楼栋</option>
                        <option value="3">指定年级</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label>状态</label>
                    <select name="status">
                        <option value="0">草稿</option>
                        <option value="1">立即发布</option>
                    </select>
                </div>
                
                <div class="form-actions">
                    <button type="button" class="btn btn-secondary" onclick="history.back()">取消</button>
                    <button type="submit" class="btn btn-primary">发布</button>
                </div>
            </form>
        </div>
    </div>
    
    <script>
        var API_BASE = '<%= request.getContextPath() %>/api';
        
        document.getElementById('announcementForm').addEventListener('submit', async function(e) {
            e.preventDefault();
            
            var formData = new FormData(this);
            var data = {
                title: formData.get('title'),
                content: formData.get('content'),
                rangeType: parseInt(formData.get('rangeType')),
                status: parseInt(formData.get('status')),
                publisher: '<%= currentUser.getName() %>'
            };
            
            try {
                var response = await fetch(API_BASE + '/announcements', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(data)
                });
                
                var result = await response.json();
                
                if (result.success || result.code === 200) {
                    alert('发布成功！');
                    window.location.href = '<%= request.getContextPath() %>/announcements.jsp';
                } else {
                    alert('发布失败：' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('Error:', error);
                alert('网络错误，请稍后重试');
            }
        });
    </script>
</body>
</html>
