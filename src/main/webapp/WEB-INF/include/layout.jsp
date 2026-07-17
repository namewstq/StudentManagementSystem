<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
    /* 管理员侧边栏样式 */
    .admin-sidebar {
        position: fixed;
        left: 0;
        top: 0;
        width: 250px;
        height: 100vh;
        background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
        color: white;
        padding: 20px 0;
        overflow-y: auto;
        z-index: 1000;
        box-shadow: 2px 0 10px rgba(0,0,0,0.1);
        display: flex;
        flex-direction: column;
    }
    
    .admin-sidebar .sidebar-header {
        padding: 0 20px 20px;
        border-bottom: 1px solid rgba(255,255,255,0.2);
        margin-bottom: 20px;
    }
    
    .admin-sidebar .sidebar-header h2 {
        font-size: 20px;
        margin: 0 0 10px 0;
    }
    
    .admin-sidebar .sidebar-header .user-info {
        font-size: 14px;
        opacity: 0.9;
    }
    
    .admin-sidebar .sidebar-menu {
        list-style: none;
        padding: 0;
        margin: 0;
        flex: 1;
        overflow-y: auto;
    }
    
    .admin-sidebar .sidebar-menu li {
        margin: 5px 0;
    }
    
    .admin-sidebar .sidebar-menu a {
        display: flex;
        align-items: center;
        padding: 12px 20px;
        color: white;
        text-decoration: none;
        transition: all 0.3s;
        border-left: 3px solid transparent;
    }
    
    .admin-sidebar .sidebar-menu a:hover {
        background: rgba(255,255,255,0.1);
        border-left-color: white;
    }
    
    .admin-sidebar .sidebar-menu a.active {
        background: rgba(255,255,255,0.2);
        border-left-color: white;
    }
    
    .admin-sidebar .sidebar-menu .menu-icon {
        margin-right: 10px;
        font-size: 18px;
        width: 24px;
        text-align: center;
    }
    
    .admin-sidebar .sidebar-footer {
        padding: 20px;
        border-top: 1px solid rgba(255,255,255,0.2);
        background: rgba(0,0,0,0.1);
        flex-shrink: 0;
    }
    
    .admin-sidebar .sidebar-footer a {
        display: block;
        color: white;
        text-decoration: none;
        padding: 8px 0;
        text-align: center;
        transition: opacity 0.3s;
    }
    
    .admin-sidebar .sidebar-footer a:hover {
        opacity: 0.8;
    }
    
    /* 管理员主内容区 */
    .admin-main-content {
        margin-left: 250px;
        padding: 20px;
        min-height: 100vh;
        background: #f5f7fa;
    }
    
    /* 学生/维修工顶部导航样式 */
    .student-navbar {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        padding: 15px 30px;
        box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        display: flex;
        justify-content: space-between;
        align-items: center;
        position: sticky;
        top: 0;
        z-index: 1000;
    }
    
    .student-navbar .navbar-brand {
        color: white;
        font-size: 20px;
        font-weight: bold;
        text-decoration: none;
    }
    
    .student-navbar .navbar-menu {
        display: flex;
        gap: 10px;
        align-items: center;
    }
    
    .student-navbar .navbar-menu a {
        color: white;
        text-decoration: none;
        padding: 8px 15px;
        border-radius: 5px;
        transition: background 0.3s;
        white-space: nowrap;
        font-size: 14px;
    }
    
    .student-navbar .navbar-menu a:hover {
        background: rgba(255,255,255,0.2);
    }
    
    .student-navbar .navbar-menu a.active {
        background: rgba(255,255,255,0.3);
    }
    
    .student-navbar .user-info {
        color: white;
        display: flex;
        align-items: center;
        gap: 15px;
    }
    
    .student-navbar .role-badge {
        background: rgba(255,255,255,0.3);
        padding: 3px 10px;
        border-radius: 12px;
        font-size: 12px;
    }
    
    .student-navbar .btn-logout {
        background: rgba(255,255,255,0.2);
        color: white;
        border: 1px solid white;
        padding: 8px 20px;
        border-radius: 5px;
        cursor: pointer;
        text-decoration: none;
        transition: background 0.3s;
        font-size: 14px;
    }
    
    .student-navbar .btn-logout:hover {
        background: rgba(255,255,255,0.3);
    }
    
    /* 学生/维修工主内容区 */
    .student-main-content {
        max-width: 1400px;
        margin: 0 auto;
        padding: 20px;
        background: #f5f7fa;
        min-height: calc(100vh - 70px);
    }
    
    /* 响应式设计 */
    @media (max-width: 768px) {
        .admin-sidebar {
            width: 100%;
            height: auto;
            position: relative;
        }
        
        .admin-main-content {
            margin-left: 0;
        }
        
        .student-navbar {
            flex-direction: column;
            gap: 10px;
        }
        
        .student-navbar .navbar-menu {
            flex-wrap: wrap;
            justify-content: center;
        }
    }
</style>

<c:choose>
    <c:when test="${sessionScope.user.role == 'ADMIN'}">
        <!-- 管理员侧边栏布局 -->
        <div class="admin-sidebar">
            <div class="sidebar-header">
                <h2>🏠 智慧公寓</h2>
                <div class="user-info">
                    <div>${sessionScope.user.name}</div>
                    <div style="font-size: 12px; opacity: 0.8;">管理员</div>
                </div>
            </div>
            
            <ul class="sidebar-menu">
                <li>
                    <a href="<%= request.getContextPath() %>/dashboard.jsp" 
                       class="${pageContext.request.servletPath eq '/dashboard.jsp' ? 'active' : ''}">
                        <span class="menu-icon">📊</span>
                        <span>仪表盘</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/user?action=list"
                       class="${param.action eq 'list' && pageContext.request.servletPath eq '/user' ? 'active' : ''}">
                        <span class="menu-icon">👥</span>
                        <span>用户管理</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/repair?action=list"
                       class="${pageContext.request.servletPath eq '/repairList.jsp' ? 'active' : ''}">
                        <span class="menu-icon">🔧</span>
                        <span>报修管理</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/bills.jsp"
                       class="${pageContext.request.servletPath eq '/bills.jsp' ? 'active' : ''}">
                        <span class="menu-icon">💧</span>
                        <span>水电账单</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/violations.jsp"
                       class="${pageContext.request.servletPath eq '/violations.jsp' ? 'active' : ''}">
                        <span class="menu-icon">⚠️</span>
                        <span>违章监控</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/devices.jsp"
                       class="${pageContext.request.servletPath eq '/devices.jsp' ? 'active' : ''}">
                        <span class="menu-icon">📡</span>
                        <span>设备管理</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/access?action=logs"
                       class="${pageContext.request.servletPath eq '/accessLogs.jsp' ? 'active' : ''}">
                        <span class="menu-icon">🚪</span>
                        <span>门禁日志</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/announcements.jsp"
                       class="${pageContext.request.servletPath eq '/announcements.jsp' ? 'active' : ''}">
                        <span class="menu-icon">📢</span>
                        <span>系统公告</span>
                    </a>
                </li>
                <li>
                    <a href="<%= request.getContextPath() %>/credit.jsp"
                       class="${pageContext.request.servletPath eq '/credit.jsp' ? 'active' : ''}">
                        <span class="menu-icon">⭐</span>
                        <span>信用积分</span>
                    </a>
                </li>
            </ul>
            
            <div class="sidebar-footer">
                <a href="<%= request.getContextPath() %>/profile">个人中心</a>
                <a href="<%= request.getContextPath() %>/changePassword">修改密码</a>
                <a href="<%= request.getContextPath() %>/logout" style="margin-top: 10px; border-top: 1px solid rgba(255,255,255,0.2); padding-top: 10px;">退出登录</a>
            </div>
        </div>
        
        <div class="admin-main-content">
            <!-- 页面内容将在这里插入 -->
    </c:when>
    
    <c:otherwise>
        <!-- 学生/维修工顶部导航布局 -->
        <nav class="student-navbar">
            <a href="#" class="navbar-brand">🏠 智慧公寓</a>
            
            <div class="navbar-menu">
                <c:choose>
                    <c:when test="${sessionScope.user.role == 'STUDENT'}">
                        <a href="<%= request.getContextPath() %>/announcements.jsp"
                           class="${pageContext.request.servletPath eq '/announcements.jsp' ? 'active' : ''}">📢 公告</a>
                        <a href="<%= request.getContextPath() %>/repair?action=myList"
                           class="${pageContext.request.servletPath eq '/myRepairList.jsp' ? 'active' : ''}">🔧 我的报修</a>
                        <a href="<%= request.getContextPath() %>/bills.jsp"
                           class="${pageContext.request.servletPath eq '/bills.jsp' ? 'active' : ''}">💧 水电账单</a>
                        <a href="<%= request.getContextPath() %>/visitorApply.jsp"
                           class="${pageContext.request.servletPath eq '/visitorApply.jsp' ? 'active' : ''}">👥 访客预约</a>
                        <a href="<%= request.getContextPath() %>/credit.jsp"
                           class="${pageContext.request.servletPath eq '/credit.jsp' ? 'active' : ''}">⭐ 信用积分</a>
                        <a href="<%= request.getContextPath() %>/access?action=qrcode"
                           class="${pageContext.request.servletPath eq '/accessQRCode.jsp' ? 'active' : ''}">🚪 门禁二维码</a>
                        <a href="<%= request.getContextPath() %>/access?action=logs"
                           class="${pageContext.request.servletPath eq '/accessLogs.jsp' ? 'active' : ''}">📋 开门记录</a>
                    </c:when>
                    <c:when test="${sessionScope.user.role == 'REPAIR'}">
                        <a href="<%= request.getContextPath() %>/announcements.jsp"
                           class="${pageContext.request.servletPath eq '/announcements.jsp' ? 'active' : ''}">📢 公告</a>
                        <a href="<%= request.getContextPath() %>/repair?action=pending"
                           class="${pageContext.request.servletPath eq '/repairList.jsp' ? 'active' : ''}">🔧 待处理报修</a>
                        <a href="<%= request.getContextPath() %>/repair?action=myList"
                           class="${pageContext.request.servletPath eq '/myRepairList.jsp' ? 'active' : ''}">📋 我的工单</a>
                        <a href="<%= request.getContextPath() %>/credit.jsp"
                           class="${pageContext.request.servletPath eq '/credit.jsp' ? 'active' : ''}">⭐ 信用积分</a>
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
                    </c:choose>
                </span>
                <a href="<%= request.getContextPath() %>/logout" class="btn-logout">退出</a>
            </div>
        </nav>
        
        <div class="student-main-content">
            <!-- 页面内容将在这里插入 -->
    </c:otherwise>
</c:choose>
