<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ page import="java.io.BufferedReader" %>
<%@ page import="java.io.FileReader" %>
<%
    String countFile = "D:/users/java web/01-Test/StudentManagementSystem/src/main/webapp/logincount.txt";
    int loginCount = 0;
    try (BufferedReader reader = new BufferedReader(new FileReader(countFile))) {
        String line = reader.readLine();
        if (line != null) loginCount = Integer.parseInt(line);
    } catch (Exception e) {
// ignore
    }
    request.setAttribute("loginCount", loginCount);
%>
<html>
<head>
    <title>学生列表</title>
    <link rel="stylesheet" href="css/style.css">
    <script src="js/validate.js"></script>
</head>
<body>
<div class="sidebar">
    <h3>菜单</h3>
    <a href="student?action=list"><i class="fas fa-list"></i> 学生列表</a>
    <c:if test="${sessionScope.user.role == 'admin' || sessionScope.user.role == 'teacher'}">
        <a href="addStudent.jsp"><i class="fas fa-plus"></i> 新增学生</a>
        <a href="student?action=export"><i class="fas fa-file-export"></i> 导出Excel</a>
    </c:if>
    <c:if test="${sessionScope.user.role == 'admin'}">
        <a href="user?action=list"><i class="fas fa-users"></i> 用户管理</a>
    </c:if>
    <a href="/logout"><i class="fas fa-sign-out-alt"></i> 退出</a>
</div>
<div class="main-content">
    <div class="card">
        <h2>学生列表</h2>
        <div class="stats">
            <div class="stat-card">
                <div class="number">${applicationScope.online}</div>
                <div class="label">在线人数</div>
            </div>
            <div class="stat-card">
                <div class="number">${loginCount}</div>
                <div class="label">登录次数</div>
            </div>
        </div>
        <c:if test="${sessionScope.user == null}">
            <a href="login.jsp">请登录</a>
        </c:if>
        <c:if test="${sessionScope.user != null}">
            <span>欢迎, ${sessionScope.user.username} (角色: ${sessionScope.user.role})</span>
            <form action="student" method="get">
                <input type="hidden" name="action" value="list">
                <div class="form-group">
                    <label for="search">搜索</label>
                    <input id="search" name="search" value="${search}" class="form-control" placeholder="搜索姓名或学号">
                    <small>支持多关键词搜索: 使用+分隔多个关键词，使用引号包裹包含+的短语</small>
                </div>
                <button type="submit" class="btn">搜索</button>
            </form>
            <c:if test="${sessionScope.user.role == 'admin' || sessionScope.user.role == 'teacher'}">
                <%-- 批量导入表单 --%>
                <form action="student" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="batchAdd">
                    <div class="form-group">
                        <label for="file">选择CSV文件进行批量导入:</label>
                        <input type="file" id="file" name="file" accept=".csv" class="form-control" required>
                        <small>CSV格式: 学号,姓名,学院,专业,年级,介绍</small>
                    </div>
                    <button type="submit" class="btn">批量导入</button>
                </form>
            </c:if>
            <c:if test="${sessionScope.user.role == 'admin' || sessionScope.user.role == 'teacher'}">
<%--                <div class="nav-links">--%>
<%--                    <a href="addStudent.jsp">新增学生</a>--%>
<%--                    <a href="student?action=export">导出Excel</a>--%>
<%--                </div>--%>
            </c:if>
            <form action="student" method="post">
                <input type="hidden" name="action" value="batchDelete">
                <table>
                    <thead>
                    <tr>
                        <th><input type="checkbox" class="checkbox" onclick="toggleSelectAll(this)"></th>
                        <th>
                            <a href="?action=list&sortBy=studentId&sortDir=${sortBy eq 'studentId' and sortDir ne 'desc' ? 'desc' : 'asc'}&search=${search}">
                                学号 ${sortBy eq 'studentId' ? (sortDir ne 'desc' ? '↑' : '↓') : ''}
                            </a>
                        </th>
                        <th>
                            <a href="?action=list&sortBy=name&sortDir=${sortBy eq 'name' and sortDir ne 'desc' ? 'desc' : 'asc'}&search=${search}">
                                姓名 ${sortBy eq 'name' ? (sortDir ne 'desc' ? '↑' : '↓') : ''}
                            </a>
                        </th>
                        <th>学院</th>
                        <th>专业</th>
                        <th>年级</th>
                        <th>介绍</th>
                        <th>发布者</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="student" items="${students}">
                        <tr>
                            <td><input type="checkbox" class="checkbox" name="ids" value="${student.id}"></td>
                            <td>${student.studentId}</td>
                            <td>${student.name}</td>
                            <td>${student.academy}</td>
                            <td>${student.major}</td>
                            <td>${student.grade}</td>
                            <td>${student.introduction}</td>
                            <td>${student.publisherUsername}</td>
                            <td class="action-buttons">
                                <a href="student?action=edit&id=${student.id}">编辑</a>
                                <a href="student?action=delete&id=${student.id}" class="btn-danger">删除</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                <button type="submit" class="btn btn-danger">批量删除</button>
            </form>
            <div class="pagination">
                <c:forEach begin="1" end="${total div size + (total mod size > 0 ? 1 : 0)}" var="p">
                    <a href="student?action=list&page=${p}&search=${search}&sortBy=${sortBy}&sortDir=${sortDir}">${p}</a>
                </c:forEach>
            </div>
            <c:if test="${sessionScope.user.role == 'admin'}">
                <a href="user?action=list">用户管理</a>
            </c:if>
            <a href="changePassword.jsp">修改密码</a>
        </c:if>
    </div>
</div>
<script>
    function toggleSelectAll(checkbox) {
        document.querySelectorAll('input[name="ids"]').forEach(cb => cb.checked = checkbox.checked);
    }
</script>
</body>
</html>