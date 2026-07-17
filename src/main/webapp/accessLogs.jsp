<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>开门记录 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        .page-header { 
            background: white; 
            padding: 20px; 
            border-radius: 10px; 
            margin-bottom: 20px;
        }
        .page-title { font-size: 24px; color: #333; }
        .log-table {
            width: 100%;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .log-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .log-table th {
            background: #667eea;
            color: white;
            padding: 15px;
            text-align: left;
            font-weight: bold;
        }
        .log-table td {
            padding: 12px 15px;
            border-bottom: 1px solid #eee;
        }
        .log-table tr:hover {
            background: #f9f9f9;
        }
        .log-table tr:last-child td {
            border-bottom: none;
        }
        .result-success {
            color: #28a745;
            font-weight: bold;
        }
        .result-failed {
            color: #dc3545;
            font-weight: bold;
        }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #999;
            background: white;
            border-radius: 10px;
        }
        .empty-state-icon { font-size: 64px; margin-bottom: 20px; }
        .stats-bar {
            display: flex;
            gap: 20px;
            margin-bottom: 20px;
        }
        .stat-card {
            flex: 1;
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .stat-label {
            color: #999;
            font-size: 14px;
            margin-bottom: 5px;
        }
        .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #667eea;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

<div class="container">
    <div class="page-header">
        <h1 class="page-title">📝 开门记录</h1>
    </div>
    
    <c:choose>
        <c:when test="${not empty logs}">
            <div class="stats-bar">
                <div class="stat-card">
                    <div class="stat-label">总记录数</div>
                    <div class="stat-value">${logs.size()}</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">最近开门时间</div>
                    <div class="stat-value" style="font-size: 18px;">
                        <fmt:formatDate value="${logs[0].accessTime}" pattern="MM-dd HH:mm"/>
                    </div>
                </div>
            </div>
            
            <div class="log-table">
                <table>
                    <thead>
                        <tr>
                            <th>序号</th>
                            <th>用户名</th>
                            <th>宿舍号</th>
                            <th>开门方式</th>
                            <th>开门时间</th>
                            <th>结果</th>
                            <th>IP地址</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="log" items="${logs}" varStatus="status">
                            <tr>
                                <td>${status.count}</td>
                                <td>${log.username}</td>
                                <td>${log.dormitoryNo}</td>
                                <td>${log.accessTypeName}</td>
                                <td>
                                    <fmt:formatDate value="${log.accessTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                                </td>
                                <td>
                                    <span class="result-${log.accessResult.toLowerCase()}">
                                        ${log.accessResultName}
                                    </span>
                                </td>
                                <td>${log.ipAddress}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="empty-state">
                <div class="empty-state-icon">📭</div>
                <p>暂无开门记录</p>
                <p style="margin-top: 10px; color: #666;">使用门禁二维码开门后，记录将显示在这里</p>
            </div>
        </c:otherwise>
    </c:choose>
</div>

</body>
</html>
