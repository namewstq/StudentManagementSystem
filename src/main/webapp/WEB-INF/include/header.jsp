<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
    .navbar {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        padding: 15px 30px;
        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .navbar-brand {
        color: white;
        font-size: 20px;
        font-weight: bold;
        text-decoration: none;
    }
    .navbar-menu {
        display: flex;
        gap: 20px;
        align-items: center;
    }
    .navbar-menu a {
        color: white;
        text-decoration: none;
        padding: 8px 15px;
        border-radius: 5px;
        transition: background 0.3s;
        white-space: nowrap;
    }
    .navbar-menu a:hover {
        background: rgba(255,255,255,0.2);
    }
    .user-info {
        color: white;
        display: flex;
        align-items: center;
        gap: 15px;
    }
    .user-name {
        font-weight: bold;
    }
    .role-badge {
        background: rgba(255,255,255,0.3);
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
    }
    .btn-logout {
        background: rgba(255,255,255,0.2);
        color: white;
        border: 1px solid white;
        padding: 8px 20px;
        border-radius: 5px;
        cursor: pointer;
        text-decoration: none;
        transition: background 0.3s;
    }
    .btn-logout:hover {
        background: rgba(255,255,255,0.3);
    }
</style>

<nav class="navbar">
    <a href="#" class="navbar-brand">🏠 智慧公寓管理系统</a>
    
    <div class="navbar-menu">
        <c:choose>
            <c:when test="${sessionScope.user.role == 'STUDENT'}">
                <a href="<%= request.getContextPath() %>/announcements.jsp">📢 系统公告</a>
                <a href="<%= request.getContextPath() %>/repair?action=myList">我的报修</a>
                <a href="<%= request.getContextPath() %>/bills.jsp">💧 水电账单</a>
                <a href="<%= request.getContextPath() %>/visitorApply.jsp">👥 访客预约</a>
                <a href="<%= request.getContextPath() %>/credit.jsp">⭐ 信用积分</a>
                <a href="<%= request.getContextPath() %>/access?action=qrcode">门禁二维码</a>
                <a href="<%= request.getContextPath() %>/access?action=logs">开门记录</a>
            </c:when>
            <c:when test="${sessionScope.user.role == 'REPAIR'}">
                <a href="<%= request.getContextPath() %>/announcements.jsp">📢 系统公告</a>
                <a href="<%= request.getContextPath() %>/repair?action=pending">待处理报修</a>
                <a href="<%= request.getContextPath() %>/credit.jsp">⭐ 信用积分</a>
            </c:when>
            <c:when test="${sessionScope.user.role == 'ADMIN'}">
                <a href="<%= request.getContextPath() %>/announcements.jsp">📢 系统公告</a>
                <a href="<%= request.getContextPath() %>/user?action=list">用户管理</a>
                <a href="<%= request.getContextPath() %>/repair?action=list">报修管理</a>
                <a href="<%= request.getContextPath() %>/bills.jsp">💧 水电账单</a>
                <a href="<%= request.getContextPath() %>/violations.jsp">⚠️ 违章监控</a>
                <a href="<%= request.getContextPath() %>/devices.jsp">📡 设备管理</a>
                <a href="<%= request.getContextPath() %>/access?action=logs">门禁日志</a>
            </c:when>
        </c:choose>
        
        <a href="<%= request.getContextPath() %>/profile">个人中心</a>
        <a href="<%= request.getContextPath() %>/changePassword">修改密码</a>
    </div>
    
    <div class="user-info">
        <span class="user-name">${sessionScope.user.name}</span>
        <span class="role-badge">
            <c:choose>
                <c:when test="${sessionScope.user.role == 'STUDENT'}">学生</c:when>
                <c:when test="${sessionScope.user.role == 'REPAIR'}">维修人员</c:when>
                <c:when test="${sessionScope.user.role == 'ADMIN'}">管理员</c:when>
            </c:choose>
        </span>
        <a href="<%= request.getContextPath() %>/logout" class="btn-logout">退出登录</a>
    </div>
</nav>
