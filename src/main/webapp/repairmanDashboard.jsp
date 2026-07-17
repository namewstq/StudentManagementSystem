<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>维修工作台 - 智慧公寓</title>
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
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 20px;
            margin-bottom: 30px;
        }
        .stat-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            text-align: center;
        }
        .stat-label {
            color: #999;
            font-size: 14px;
            margin-bottom: 10px;
        }
        .stat-value {
            font-size: 32px;
            font-weight: bold;
            color: #667eea;
        }
        .section-title {
            font-size: 20px;
            color: #333;
            margin: 30px 0 15px;
            padding-bottom: 10px;
            border-bottom: 2px solid #667eea;
        }
        .order-list {
            background: white;
            border-radius: 10px;
            overflow: hidden;
            margin-bottom: 30px;
        }
        .order-item {
            padding: 20px;
            border-bottom: 1px solid #eee;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .order-item:hover {
            background: #f9f9f9;
        }
        .order-info {
            flex: 1;
        }
        .order-header {
            display: flex;
            gap: 15px;
            margin-bottom: 10px;
            align-items: center;
        }
        .order-id {
            font-weight: bold;
            color: #333;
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
        .order-detail {
            color: #666;
            font-size: 14px;
            margin-bottom: 5px;
        }
        .order-actions {
            display: flex;
            gap: 10px;
        }
        .btn {
            padding: 8px 16px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            font-size: 14px;
        }
        .btn:hover { background: #5568d3; }
        .btn-success { background: #28a745; }
        .btn-success:hover { background: #218838; }
        .btn-warning { background: #ffc107; color: #333; }
        .btn-warning:hover { background: #e0a800; }
        .empty-state {
            text-align: center;
            padding: 60px 20px;
            color: #999;
        }
        .empty-state-icon { font-size: 64px; margin-bottom: 20px; }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

    <div class="page-header">
        <h1 class="page-title">🔧 维修工作台</h1>
    </div>
    
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-label">待处理</div>
            <div class="stat-value">${pendingCount}</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">维修中</div>
            <div class="stat-value">${inProgressCount}</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">已完成</div>
            <div class="stat-value">${completedCount}</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">总报修数</div>
            <div class="stat-value">${totalCount}</div>
        </div>
    </div>
    
    <h2 class="section-title">📋 待处理报修</h2>
    <div class="order-list">
        <c:choose>
            <c:when test="${not empty pendingOrders}">
                <c:forEach var="order" items="${pendingOrders}">
                    <div class="order-item">
                        <div class="order-info">
                            <div class="order-header">
                                <span class="order-id">#${order.id}</span>
                                <span class="status-badge status-${order.status.toLowerCase()}">${order.statusName}</span>
                                <span>${order.categoryName}</span>
                            </div>
                            <div class="order-detail">
                                <strong>宿舍：</strong>${order.dormitoryNo} | 
                                <strong>报修人：</strong>${order.studentName} | 
                                <strong>电话：</strong>${order.contactPhone}
                            </div>
                            <div class="order-detail">
                                <strong>描述：</strong>${order.description}
                            </div>
                            <div class="order-detail" style="color: #999; font-size: 12px;">
                                <fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm"/>
                            </div>
                        </div>
                        <div class="order-actions">
                            <button onclick="acceptOrder(${order.id})" class="btn btn-success">接单</button>
                            <a href="${pageContext.request.contextPath}/repair?action=detail&id=${order.id}" class="btn">查看</a>
                        </div>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-state-icon">✅</div>
                    <p>暂无待处理报修</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    
    <h2 class="section-title">🔨 我的维修任务</h2>
    <div class="order-list">
        <c:choose>
            <c:when test="${not empty myOrders}">
                <c:forEach var="order" items="${myOrders}">
                    <div class="order-item">
                        <div class="order-info">
                            <div class="order-header">
                                <span class="order-id">#${order.id}</span>
                                <span class="status-badge status-${order.status.toLowerCase()}">${order.statusName}</span>
                                <span>${order.categoryName}</span>
                            </div>
                            <div class="order-detail">
                                <strong>宿舍：</strong>${order.dormitoryNo} | 
                                <strong>报修人：</strong>${order.studentName} | 
                                <strong>电话：</strong>${order.contactPhone}
                            </div>
                            <div class="order-detail">
                                <strong>描述：</strong>${order.description}
                            </div>
                        </div>
                        <div class="order-actions">
                            <c:if test="${order.status == 'ASSIGNED'}">
                                <button onclick="updateOrderStatus(${order.id}, 'IN_PROGRESS')" class="btn btn-warning">开始维修</button>
                            </c:if>
                            <c:if test="${order.status == 'IN_PROGRESS'}">
                                <button onclick="updateOrderStatus(${order.id}, 'COMPLETED')" class="btn btn-success">完成维修</button>
                            </c:if>
                            <a href="${pageContext.request.contextPath}/repair?action=detail&id=${order.id}" class="btn">查看</a>
                        </div>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-state-icon">📭</div>
                    <p>暂无维修任务</p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->

<script>
function acceptOrder(orderId) {
    console.log('[DEBUG] acceptOrder called with orderId:', orderId);
    console.log('[DEBUG] contextPath:', '${pageContext.request.contextPath}');
    
    var url = '${pageContext.request.contextPath}/repair?action=accept&id=' + orderId;
    console.log('[DEBUG] redirect URL:', url);
    
    if (confirm('确定要接这个报修单吗？')) {
        console.log('[DEBUG] User confirmed, redirecting...');
        window.location.href = url;
    } else {
        console.log('[DEBUG] User cancelled');
    }
}

function updateOrderStatus(orderId, status) {
    console.log('[DEBUG] updateOrderStatus called:', orderId, status);
    var confirmMsg = status === 'COMPLETED' ? '确定要标记为已完成吗？' : '确定要开始维修吗？';
    if (confirm(confirmMsg)) {
        window.location.href = '${pageContext.request.contextPath}/repair?action=updateStatus&id=' + orderId + '&status=' + status;
    }
}
</script>
</body>
</html>
