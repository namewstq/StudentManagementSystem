<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<head>
    <title>用户信息诊断</title>
    <style>
        body { font-family: Arial, sans-serif; padding: 20px; }
        .info { background: #f5f5f5; padding: 20px; border-radius: 8px; margin: 20px 0; }
        .success { color: green; }
        .error { color: red; }
        table { border-collapse: collapse; width: 100%; }
        td, th { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #4CAF50; color: white; }
    </style>
</head>
<body>
    <h1>🔍 用户信息诊断</h1>
    
    <div class="info">
        <h2>会话信息</h2>
        <table>
            <tr>
                <th>项目</th>
                <th>值</th>
            </tr>
            <tr>
                <td>Session ID</td>
                <td>${pageContext.session.id}</td>
            </tr>
            <tr>
                <td>Session 创建时间</td>
                <td>${pageContext.session.creationTime}</td>
            </tr>
            <tr>
                <td>最后访问时间</td>
                <td>${pageContext.session.lastAccessedTime}</td>
            </tr>
        </table>
    </div>
    
    <c:choose>
        <c:when test="${not empty sessionScope.user}">
            <div class="info">
                <h2 class="success">✅ 已登录 - 用户信息</h2>
                <table>
                    <tr>
                        <th>字段</th>
                        <th>值</th>
                    </tr>
                    <tr>
                        <td>ID</td>
                        <td>${sessionScope.user.id}</td>
                    </tr>
                    <tr>
                        <td>用户名</td>
                        <td>${sessionScope.user.username}</td>
                    </tr>
                    <tr>
                        <td>姓名</td>
                        <td>${sessionScope.user.name}</td>
                    </tr>
                    <tr>
                        <td>角色</td>
                        <td><strong style="color: ${sessionScope.user.role == 'REPAIR' ? 'green' : 'red'}">
                            ${sessionScope.user.role}
                            <c:if test="${sessionScope.user.role == 'REPAIR'}">✅</c:if>
                            <c:if test="${sessionScope.user.role != 'REPAIR'}">❌ 应该是 REPAIR</c:if>
                        </strong></td>
                    </tr>
                    <tr>
                        <td>宿舍号</td>
                        <td>${sessionScope.user.dormitoryNo}</td>
                    </tr>
                    <tr>
                        <td>电话</td>
                        <td>${sessionScope.user.phone}</td>
                    </tr>
                </table>
                
                <h3>📋 建议操作</h3>
                <c:choose>
                    <c:when test="${sessionScope.user.role == 'REPAIR'}">
                        <p class="success">✅ 角色正确！您可以：</p>
                        <ul>
                            <li><a href="<%= request.getContextPath() %>/repair?action=pending">访问维修工作台</a></li>
                            <li><a href="<%= request.getContextPath() %>/repair?action=myList">查看我的报修</a></li>
                        </ul>
                    </c:when>
                    <c:otherwise>
                        <p class="error">❌ 角色不正确！当前角色是: ${sessionScope.user.role}</p>
                        <p>需要在数据库中更新角色为 'REPAIR'：</p>
                        <pre>UPDATE users SET role='REPAIR' WHERE id=${sessionScope.user.id};</pre>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <c:otherwise>
            <div class="info">
                <h2 class="error">❌ 未登录</h2>
                <p>请先登录系统</p>
                <a href="<%= request.getContextPath() %>/login.jsp">去登录</a>
            </div>
        </c:otherwise>
    </c:choose>
    
    <div class="info">
        <h2>🔗 快速链接</h2>
        <ul>
            <li><a href="<%= request.getContextPath() %>/login.jsp">登录页面</a></li>
            <li><a href="<%= request.getContextPath() %>/dashboard.jsp">仪表盘</a></li>
            <li><a href="<%= request.getContextPath() %>/logout">退出登录</a></li>
        </ul>
    </div>
</body>
</html>
