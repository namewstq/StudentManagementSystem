<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html>
<head>
    <title>我的报修 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        .page-header { 
            background: white; 
            padding: 20px; 
            border-radius: 10px; 
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .page-title { font-size: 24px; color: #333; }
        .btn { 
            padding: 10px 20px; 
            background: #667eea; 
            color: white; 
            text-decoration: none;
            border-radius: 5px; 
            border: none;
            cursor: pointer;
            font-size: 14px;
        }
        .btn:hover { background: #5568d3; }
        .filter-bar {
            background: white;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .filter-bar a {
            margin-right: 15px;
            padding: 8px 15px;
            text-decoration: none;
            color: #666;
            border-radius: 5px;
        }
        .filter-bar a.active {
            background: #667eea;
            color: white;
        }
        .order-list { background: white; border-radius: 10px; overflow: hidden; }
        .order-item { 
            padding: 20px; 
            border-bottom: 1px solid #eee;
            transition: background 0.3s;
        }
        .order-item:hover { background: #f9f9f9; }
        .order-item:last-child { border-bottom: none; }
        .order-header {
            display: flex;
            justify-content: space-between;
            margin-bottom: 15px;
        }
        .order-id { font-weight: bold; color: #333; }
        .order-status {
            padding: 5px 12px;
            border-radius: 15px;
            font-size: 12px;
        }
        .status-pending { background: #fff3cd; color: #856404; }
        .status-assigned { background: #d1ecf1; color: #0c5460; }
        .status-in_progress { background: #cce5ff; color: #004085; }
        .status-completed { background: #d4edda; color: #155724; }
        .status-cancelled { background: #f8d7da; color: #721c24; }
        .order-content { margin-bottom: 15px; }
        .order-field { margin-bottom: 8px; color: #666; }
        .order-field strong { color: #333; }
        .order-footer {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding-top: 15px;
            border-top: 1px solid #eee;
        }
        .order-time { color: #999; font-size: 13px; }
        .order-actions { display: flex; gap: 10px; }
        .btn-small {
            padding: 6px 12px;
            font-size: 13px;
        }
        .btn-danger { background: #dc3545; }
        .btn-danger:hover { background: #c82333; }
        .btn-success { background: #28a745; }
        .btn-success:hover { background: #218838; }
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
        <h1 class="page-title">📋 我的报修</h1>
        <a href="<%= request.getContextPath() %>/repair?action=create" class="btn">+ 提交报修</a>
    </div>
    
    <div class="filter-bar">
        <a href="<%= request.getContextPath() %>/repair?action=myList" 
           class="${empty param.status ? 'active' : ''}">全部</a>
        <a href="<%= request.getContextPath() %>/repair?action=myList&status=PENDING" 
           class="${param.status == 'PENDING' ? 'active' : ''}">待处理</a>
        <a href="<%= request.getContextPath() %>/repair?action=myList&status=IN_PROGRESS" 
           class="${param.status == 'IN_PROGRESS' ? 'active' : ''}">维修中</a>
        <a href="<%= request.getContextPath() %>/repair?action=myList&status=COMPLETED" 
           class="${param.status == 'COMPLETED' ? 'active' : ''}">已完成</a>
        <a href="<%= request.getContextPath() %>/repair?action=myList&status=CANCELLED" 
           class="${param.status == 'CANCELLED' ? 'active' : ''}">已取消</a>
    </div>
    
    <div class="order-list">
        <c:choose>
            <c:when test="${not empty orders}">
                <c:forEach var="order" items="${orders}">
                    <div class="order-item">
                        <div class="order-header">
                            <span class="order-id">报修单 #${order.id}</span>
                            <span class="order-status status-${order.status.toLowerCase()}">${order.statusName}</span>
                        </div>
                        
                        <div class="order-content">
                            <div class="order-field">
                                <strong>报修类别：</strong>${order.categoryName}
                            </div>
                            <div class="order-field">
                                <strong>问题描述：</strong>${order.description}
                            </div>
                            <div class="order-field">
                                <strong>宿舍号：</strong>${order.dormitoryNo}
                            </div>
                            <c:if test="${not empty order.assignedRepairmanName}">
                                <div class="order-field">
                                    <strong>维修人员：</strong>${order.assignedRepairmanName}
                                </div>
                            </c:if>
                        </div>
                        
                        <div class="order-footer">
                            <span class="order-time">
                                <fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                            </span>
                            <div class="order-actions">
                                <a href="<%= request.getContextPath() %>/repair?action=detail&id=${order.id}" 
                                   class="btn btn-small">查看详情</a>
                                <c:if test="${order.status == 'PENDING'}">
                                    <button onclick="cancelOrder(${order.id})" 
                                            class="btn btn-small btn-danger">取消报修</button>
                                </c:if>
                                <c:if test="${order.status == 'COMPLETED' && empty order.rating}">
                                    <button onclick="rateOrder(${order.id})" 
                                            class="btn btn-small btn-success">评价</button>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="empty-state">
                    <div class="empty-state-icon">📭</div>
                    <p>暂无报修记录</p>
                    <p style="margin-top: 10px;">
                        <a href="<%= request.getContextPath() %>/repair?action=create" class="btn">立即提交报修</a>
                    </p>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->

<script>
function cancelOrder(orderId) {
    if (confirm('确定要取消这个报修单吗？')) {
        var reason = prompt('请输入取消原因：');
        if (reason && reason.trim() !== '') {
            // 使用POST请求而不是GET
            var form = document.createElement('form');
            form.method = 'POST';
            form.action = '<%= request.getContextPath() %>/repair';
            
            var actionInput = document.createElement('input');
            actionInput.type = 'hidden';
            actionInput.name = 'action';
            actionInput.value = 'cancel';
            form.appendChild(actionInput);
            
            var idInput = document.createElement('input');
            idInput.type = 'hidden';
            idInput.name = 'id';
            idInput.value = orderId;
            form.appendChild(idInput);
            
            var reasonInput = document.createElement('input');
            reasonInput.type = 'hidden';
            reasonInput.name = 'reason';
            reasonInput.value = reason;
            form.appendChild(reasonInput);
            
            document.body.appendChild(form);
            form.submit();
        } else if (reason !== null) {
            alert('取消原因不能为空');
        }
    }
}

function rateOrder(orderId) {
    var rating = prompt('请评分（1-5星）：');
    if (rating && rating >= 1 && rating <= 5) {
        var feedback = prompt('请输入评价反馈（可选）：');
        window.location.href = '<%= request.getContextPath() %>/repair?action=rate&id=' + orderId + 
                              '&rating=' + rating + '&feedback=' + encodeURIComponent(feedback || '');
    } else {
        alert('请输入有效的评分（1-5）');
    }
}
</script>
</body>
</html>
