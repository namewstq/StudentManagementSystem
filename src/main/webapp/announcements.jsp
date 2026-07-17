<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login");
        return;
    }
    String isAdmin = "ADMIN".equals(currentUser.getRole()) ? "true" : "false";
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>系统公告 - 智慧公寓管理系统</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <style>
        .announcement-card {
            background: white;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 20px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            cursor: pointer;
            transition: all 0.3s;
        }
        .announcement-card:hover {
            box-shadow: 0 4px 8px rgba(0,0,0,0.15);
            transform: translateY(-2px);
        }
        .announcement-card.unread {
            border-left: 4px solid #409EFF;
        }
        .announcement-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }
        .announcement-title {
            font-size: 18px;
            font-weight: 600;
            color: #303133;
        }
        .announcement-badge {
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 500;
        }
        .badge-important {
            background: #F56C6C;
            color: white;
        }
        .badge-normal {
            background: #409EFF;
            color: white;
        }
        .announcement-meta {
            color: #909399;
            font-size: 14px;
            margin-bottom: 10px;
        }
        .announcement-content {
            color: #606266;
            line-height: 1.6;
            display: -webkit-box;
            -webkit-line-clamp: 3;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }
        .announcement-footer {
            margin-top: 15px;
            padding-top: 15px;
            border-top: 1px solid #EBEEF5;
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 14px;
            color: #909399;
        }
        .btn-publish {
            padding: 10px 20px;
            background: #409EFF;
            color: white;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            font-size: 14px;
            margin-bottom: 20px;
        }
        .btn-publish:hover {
            background: #66B1FF;
        }
        .filter-bar {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
        }
        .filter-bar select {
            padding: 8px 12px;
            border: 1px solid #DCDFE6;
            border-radius: 4px;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/layout.jsp" %>
    
    <div class="container" style="max-width: 1200px; margin: 20px auto; padding: 0 20px;">
        <h1 style="margin-bottom: 20px;"> 系统公告</h1>
        
        <% if (isAdmin.equals("true")) { %>
            <button class="btn-publish" onclick="window.location.href='<%= request.getContextPath() %>/createAnnouncement.jsp'">
                ➕ 发布公告
            </button>
        <% } %>
        
        <div class="filter-bar">
            <select id="statusFilter" onchange="loadAnnouncements()">
                <option value="">全部状态</option>
                <option value="1">已发布</option>
                <option value="0">草稿</option>
            </select>
        </div>
        
        <div id="announcementList"></div>
    </div>
    
    <script>
        var API_BASE = '<%= request.getContextPath() %>/api';
        
        console.log('[DEBUG] announcements.jsp - API_BASE:', API_BASE);
        console.log('[DEBUG] announcements.jsp - Cookies:', document.cookie);
        
        async function loadAnnouncements() {
            console.log('[DEBUG] ====== 开始加载公告列表 ======');
            
            try {
                var statusFilter = document.getElementById('statusFilter');
                var status = statusFilter ? statusFilter.value : '';
                
                var url = API_BASE + '/announcements';
                if (status) {
                    url += '?status=' + status;
                }
                
                console.log('[DEBUG] 请求URL:', url);
                
                var response = await fetch(url, {
                    credentials: 'include'
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                var result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if (result.success || result.code === 200) {
                    var data = result.data || result;
                    renderAnnouncements(data);
                } else {
                    showError('加载公告失败: ' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('[DEBUG] 公告加载异常:', error);
                showError('网络错误，请稍后重试');
            }
        }
        
        function renderAnnouncements(announcements) {
            var container = document.getElementById('announcementList');
            
            if (!announcements || announcements.length === 0) {
                container.innerHTML = '<p style="text-align:center;color:#999;padding:40px;">暂无公告</p>';
                return;
            }
            
            var html = '';
            announcements.forEach(function(ann) {
                var unreadClass = ann.isRead ? '' : 'unread';
                var statusText = ann.status === 1 ? '已发布' : '草稿';
                var statusBadge = ann.status === 1 ? 'badge-normal' : 'badge-important';
                var publishTime = ann.publishTime ? formatDate(ann.publishTime) : '-';
                
                html += '<div class="announcement-card ' + unreadClass + '" onclick="viewAnnouncement(' + ann.id + ')">';
                html += '<div class="announcement-header">';
                html += '<span class="announcement-title">' + escapeHtml(ann.title) + '</span>';
                html += '<span class="announcement-badge ' + statusBadge + '">' + statusText + '</span>';
                html += '</div>';
                html += '<div class="announcement-meta">';
                html += '发布者：' + escapeHtml(ann.publisher) + ' | ';
                html += '发布时间：' + publishTime + ' | ';
                html += '阅读：' + ann.readCount + '人';
                html += '</div>';
                html += '<div class="announcement-content">' + escapeHtml(ann.content) + '</div>';
                html += '</div>';
            });
            
            container.innerHTML = html;
        }
        
        function viewAnnouncement(id) {
            window.location.href = 'announcementDetail.jsp?id=' + id;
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
            document.getElementById('announcementList').innerHTML = 
                '<div style="color:red;text-align:center;padding:40px;">' + message + '</div>';
        }
        
        window.addEventListener('DOMContentLoaded', loadAnnouncements);
    </script>
</body>
</html>
