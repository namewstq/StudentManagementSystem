<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>报修详情 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 900px; margin: 30px auto; padding: 0 20px; }
        .detail-card {
            background: white;
            border-radius: 15px;
            padding: 40px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }
        .page-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 2px solid #667eea;
        }
        .page-title {
            font-size: 24px;
            color: #333;
        }
        .status-badge {
            padding: 8px 20px;
            border-radius: 20px;
            font-size: 14px;
            font-weight: bold;
        }
        .status-pending { background: #fff3cd; color: #856404; }
        .status-assigned { background: #d1ecf1; color: #0c5460; }
        .status-in_progress { background: #cce5ff; color: #004085; }
        .status-completed { background: #d4edda; color: #155724; }
        .status-cancelled { background: #f8d7da; color: #721c24; }
        .info-section {
            margin-bottom: 30px;
        }
        .section-title {
            font-size: 18px;
            color: #333;
            margin-bottom: 15px;
            padding-bottom: 10px;
            border-bottom: 1px solid #eee;
        }
        .info-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;
        }
        .info-item {
            padding: 15px;
            background: #f9f9f9;
            border-radius: 8px;
        }
        .info-label {
            color: #999;
            font-size: 13px;
            margin-bottom: 5px;
        }
        .info-value {
            color: #333;
            font-size: 16px;
            font-weight: bold;
        }
        .description-box {
            padding: 20px;
            background: #f9f9f9;
            border-radius: 8px;
            line-height: 1.8;
            color: #333;
        }
        .btn {
            padding: 10px 20px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
            font-size: 14px;
        }
        .btn:hover {
            background: #5568d3;
        }
        .btn-danger {
            background: #dc3545;
        }
        .btn-danger:hover {
            background: #c82333;
        }
        .btn-success {
            background: #28a745;
        }
        .btn-success:hover {
            background: #218838;
        }
        .btn-secondary {
            background: #6c757d;
        }
        .btn-secondary:hover {
            background: #5a6268;
        }
        .action-buttons {
            margin-top: 30px;
            display: flex;
            gap: 10px;
        }
        .rating-display {
            font-size: 24px;
            color: #ffc107;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

    <div class="detail-card">
        <div class="page-header">
            <h1 class="page-title">📋 报修单详情 #${order.id}</h1>
            <span class="status-badge status-${order.status.toLowerCase()}">${order.statusName}</span>
        </div>
        
        <div class="info-section">
            <h3 class="section-title">基本信息</h3>
            <div class="info-grid">
                <div class="info-item">
                    <div class="info-label">报修类别</div>
                    <div class="info-value">${order.categoryName}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">宿舍号</div>
                    <div class="info-value">${order.dormitoryNo}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">联系人</div>
                    <div class="info-value">${order.studentName}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">联系电话</div>
                    <div class="info-value">${order.contactPhone}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">提交时间</div>
                    <div class="info-value">
                        <fmt:formatDate value="${order.createTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </div>
                </div>
                <div class="info-item">
                    <div class="info-label">更新时间</div>
                    <div class="info-value">
                        <fmt:formatDate value="${order.updateTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                    </div>
                </div>
            </div>
        </div>
        
        <div class="info-section">
            <h3 class="section-title">问题描述</h3>
            <div class="description-box">
                ${order.description}
            </div>
        </div>
        
        <c:if test="${not empty order.assignedRepairmanName}">
            <div class="info-section">
                <h3 class="section-title">维修信息</h3>
                <div class="info-grid">
                    <div class="info-item">
                        <div class="info-label">维修人员</div>
                        <div class="info-value">${order.assignedRepairmanName}</div>
                    </div>
                    <c:if test="${not empty order.completeTime}">
                        <div class="info-item">
                            <div class="info-label">完成时间</div>
                            <div class="info-value">
                                <fmt:formatDate value="${order.completeTime}" pattern="yyyy-MM-dd HH:mm:ss"/>
                            </div>
                        </div>
                    </c:if>
                </div>
            </div>
        </c:if>
        
        <c:if test="${not empty order.rating}">
            <div class="info-section">
                <h3 class="section-title">评价反馈</h3>
                <div class="info-grid">
                    <div class="info-item">
                        <div class="info-label">评分</div>
                        <div class="info-value rating-display">
                            <c:forEach begin="1" end="${order.rating}">★</c:forEach>
                            <c:forEach begin="${order.rating + 1}" end="5">☆</c:forEach>
                        </div>
                    </div>
                    <c:if test="${not empty order.feedback}">
                        <div class="info-item">
                            <div class="info-label">反馈内容</div>
                            <div class="info-value">${order.feedback}</div>
                        </div>
                    </c:if>
                </div>
            </div>
        </c:if>
        
        <c:if test="${order.status == 'CANCELLED' && not empty order.cancelReason}">
            <div class="info-section">
                <h3 class="section-title">取消原因</h3>
                <div class="description-box">
                    ${order.cancelReason}
                </div>
            </div>
        </c:if>
        
        <div class="action-buttons">
            <a href="<%= request.getContextPath() %>/repair?action=myList" class="btn btn-secondary">返回列表</a>
            
            <c:if test="${order.status == 'PENDING' && sessionScope.user.role == 'STUDENT'}">
                <button onclick="cancelOrder(${order.id})" class="btn btn-danger">取消报修</button>
            </c:if>
            
            <c:if test="${order.status == 'COMPLETED' && empty order.rating && sessionScope.user.role == 'STUDENT'}">
                <button onclick="rateOrder(${order.id})" class="btn btn-success">评价</button>
            </c:if>
        </div>
    </div>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->

<script>
function cancelOrder(orderId) {
    if (confirm('确定要取消这个报修单吗？')) {
        var reason = prompt('请输入取消原因：');
        if (reason) {
            window.location.href = '<%= request.getContextPath() %>/repair?action=cancel&id=' + orderId + '&reason=' + encodeURIComponent(reason);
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
