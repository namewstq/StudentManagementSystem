<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>新增学生 - 学生档案管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="container">
    <div class="card">
        <h2>新增学生</h2>
        <form action="student" method="post">
            <input type="hidden" name="action" value="add">
            <div class="form-group">
                <label for="studentId">学号</label>
                <input type="text" id="studentId" name="studentId" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="name">姓名</label>
                <input type="text" id="name" name="name" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="academy">学院</label>
                <input type="text" id="academy" name="academy" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="major">专业</label>
                <input type="text" id="major" name="major" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="grade">年级</label>
                <input type="text" id="grade" name="grade" class="form-control" required>
            </div>
            <div class="form-group">
                <label for="introduction">介绍</label>
                <textarea id="introduction" name="introduction" class="form-control" rows="4"></textarea>
            </div>
            <div class="form-group">
                <button type="submit" class="btn">提交</button>
                <a href="student?action=list" class="btn btn-secondary">返回列表</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>