<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login");
        return;
    }
    String announcementId = request.getParameter("id");
    if (announcementId == null) {
        response.sendRedirect("announcements.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>公告详情 - 智慧公寓管理系统</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <style>
        .announcement-detail {
            background: white;
            border-radius: 8px;
            padding: 30px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            max-width: 900px;
            margin: 20px auto;
        }
        .announcement-title {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 20px;
            padding-bottom: 20px;
            border-bottom: 2px solid #409EFF;
        }
        .announcement-meta {
            display: flex;
            gap: 20px;
            color: #909399;
            font-size: 14px;
            margin-bottom: 30px;
        }
        .announcement-content {
            line-height: 1.8;
            color: #606266;
            font-size: 16px;
            white-space: pre-wrap;
        }
        .btn-back {
            display: inline-block;
            padding: 10px 20px;
            background: #409EFF;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 14px;
            text-decoration: none;
            margin-top: 30px;
        }
        .btn-back:hover {
            background: #66B1FF;
        }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/header.jsp" %>
    
    <div class="container">
        <div class="announcement-detail" id="announcementDetail">
            <div style="text-align:center;padding:40px;">加载中...</div>
        </div>
    </div>
    
    <script>
        var API_BASE = '<%= request.getContextPath() %>/api';
        var announcementId = <%= announcementId %>;
        
        async function loadAnnouncement() {
            try {
                var url = API_BASE + '/announcements/' + announcementId;
                var response = await fetch(url, {
                    credentials: 'include'
                });
                
                var result = await response.json();
                
                if (result.success || result.code === 200) {
                    var ann = result.data;
                    renderAnnouncement(ann);
                } else {
                    showError('加载失败: ' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('Error:', error);
                showError('网络错误，请稍后重试');
            }
        }
        
        function renderAnnouncement(ann) {
            var html = '';
            html += '<div class="announcement-title">' + escapeHtml(ann.title) + '</div>';
            html += '<div class="announcement-meta">';
            html += '<span>发布者：' + escapeHtml(ann.publisher) + '</span>';
            html += '<span>发布时间：' + (ann.publishTime ? formatDate(ann.publishTime) : '-') + '</span>';
            html += '<span>阅读人数：' + ann.readCount + '人</span>';
            html += '</div>';
            html += '<div class="announcement-content">' + escapeHtml(ann.content) + '</div>';
            html += '<a href="<%= request.getContextPath() %>/announcements.jsp" class="btn-back">← 返回公告列表</a>';
            
            document.getElementById('announcementDetail').innerHTML = html;
        }
        
        function formatDate(dateStr) {
            if (!dateStr) return '-';
            var date = new Date(dateStr);
            return date.toLocaleString('zh-CN');
        }
        
        function escapeHtml(text) {
            if (!text) return '';
            var div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }
        
        function showError(message) {
            document.getElementById('announcementDetail').innerHTML = 
                '<div style="color:red;text-align:center;padding:40px;">' + message + '</div>';
        }
        
        window.addEventListener('DOMContentLoaded', loadAnnouncement);
    </script>
</body>
</html>
