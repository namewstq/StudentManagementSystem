<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>报修管理 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 1400px; margin: 30px auto; padding: 0 20px; }
        .page-header { 
            background: white; 
            padding: 20px; 
            border-radius: 10px; 
            margin-bottom: 20px;
        }
        .page-title { font-size: 24px; color: #333; }
        .order-table {
            width: 100%;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .order-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .order-table th {
            background: #667eea;
            color: white;
            padding: 15px;
            text-align: left;
        }
        .order-table td {
            padding: 12px 15px;
            border-bottom: 1px solid #eee;
        }
        .order-table tr:hover {
            background: #f9f9f9;
        }
        .status-badge {
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
        }
        .status-pending { background: #fff3cd; color: #856404; }
        .status-assigned { background: #d1ecf1; color: #0c5460; }
        .status-in_progress { background: #cce5ff; color: #004085; }
        .status-completed { background: #d4edda; color: #155724; }
        .status-cancelled { background: #f8d7da; color: #721c24; }
        .btn {
            padding: 6px 12px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            font-size: 12px;
        }
        .btn:hover { background: #5568d3; }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #999;
            background: white;
            border-radius: 10px;
        }
        .empty-state-icon { font-size: 64px; margin-bottom: 20px; }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

    <div class="page-header">
        <h1 class="page-title">📋 报修管理</h1>
    </div>
    
    <div class="order-table">
        <c:choose>
            <c:when test="${not empty orders}">
                <table>
                    <thead>
                        <tr>
                            <th>报修单ID</th>
                            <th>学生姓名</th>
                            <th>宿舍号</th>
                            <th>报修类别</th>
                            <th>问题描述</th>
                            <th>状态</th>
                            <th>维修人员</th>
                            <th>提交时间</th>
                            <th>操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="order" items="${orders}">
                            <tr>
                                <td>#${order.id}</td>
                                <td>${order.studentName}</td>
                                <td>${order.dormitoryNo}</td>
                                <td>${order.categoryName}</td>
                                <td style="max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
                                    ${order.description}
                                </td>
                                <td>
                                    <span class="status-badge status-${order.status.toLowerCase()}">
                                        ${order.statusName}
                                    </span>
                                </td>
                                <td>${not empty order.assignedRepairmanName ? order.assignedRepairmanName : '-'}</td>
                                <td>
                                    <fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm"/>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/repair?action=detail&id=${order.id}" class="btn">查看</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-state-icon">📭</div>
                    <p>暂无报修记录</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->

</body>
</html>
