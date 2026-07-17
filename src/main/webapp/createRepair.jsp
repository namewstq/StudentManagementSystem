<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>提交报修 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 800px; margin: 30px auto; padding: 0 20px; }
        .form-card {
            background: white;
            border-radius: 15px;
            padding: 40px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }
        .page-title {
            font-size: 24px;
            color: #333;
            margin-bottom: 30px;
            padding-bottom: 15px;
            border-bottom: 2px solid #667eea;
        }
        .form-group {
            margin-bottom: 20px;
        }
        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #555;
            font-weight: bold;
        }
        .form-control {
            width: 100%;
            padding: 10px 15px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .form-control:focus {
            outline: none;
            border-color: #667eea;
        }
        textarea.form-control {
            min-height: 120px;
            resize: vertical;
        }
        .btn {
            padding: 12px 30px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.3s;
        }
        .btn:hover {
            background: #5568d3;
        }
        .btn-secondary {
            background: #6c757d;
            margin-left: 10px;
        }
        .btn-secondary:hover {
            background: #5a6268;
        }
        .alert {
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        .alert-error {
            background: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        .category-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 10px;
        }
        .category-item {
            padding: 15px;
            border: 2px solid #ddd;
            border-radius: 8px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
        }
        .category-item:hover {
            border-color: #667eea;
            background: #f0f4ff;
        }
        .category-item.selected {
            border-color: #667eea;
            background: #667eea;
            color: white;
        }
        .category-icon {
            font-size: 32px;
            margin-bottom: 5px;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/header.jsp" %>

<div class="container">
    <div class="form-card">
        <h1 class="page-title">📝 提交报修</h1>
        
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        
        <form action="<%= request.getContextPath() %>/repair" method="post">
            <input type="hidden" name="action" value="create">
            
            <div class="form-group">
                <label>报修类别 *</label>
                <div class="category-grid">
                    <div class="category-item" onclick="selectCategory(this, 'ELECTRICITY')">
                        <div class="category-icon">⚡</div>
                        <div>电力</div>
                    </div>
                    <div class="category-item" onclick="selectCategory(this, 'WATER')">
                        <div class="category-icon">💧</div>
                        <div>水务</div>
                    </div>
                    <div class="category-item" onclick="selectCategory(this, 'FURNITURE')">
                        <div class="category-icon">🪑</div>
                        <div>家具</div>
                    </div>
                    <div class="category-item" onclick="selectCategory(this, 'DOOR_WINDOW')">
                        <div class="category-icon">🚪</div>
                        <div>门窗</div>
                    </div>
                    <div class="category-item" onclick="selectCategory(this, 'NETWORK')">
                        <div class="category-icon">📶</div>
                        <div>网络</div>
                    </div>
                    <div class="category-item" onclick="selectCategory(this, 'OTHER')">
                        <div class="category-icon">🔧</div>
                        <div>其他</div>
                    </div>
                </div>
                <input type="hidden" id="category" name="category" required>
            </div>
            
            <div class="form-group">
                <label for="description">问题描述 *</label>
                <textarea id="description" name="description" class="form-control" 
                          placeholder="请详细描述您遇到的问题..." required></textarea>
            </div>
            
            <div class="form-group">
                <label>联系方式</label>
                <input type="text" class="form-control" value="${sessionScope.user.phone}" readonly>
                <small style="color: #999;">系统将使用您注册的手机号作为联系方式</small>
            </div>
            
            <div class="form-group">
                <label>宿舍号</label>
                <input type="text" class="form-control" value="${sessionScope.user.dormitoryNo}" readonly>
            </div>
            
            <div style="margin-top: 30px;">
                <button type="submit" class="btn">✅ 提交报修</button>
                <a href="<%= request.getContextPath() %>/repair?action=myList" class="btn btn-secondary">返回列表</a>
            </div>
        </form>
    </div>
</div>

<script>
function selectCategory(element, category) {
    // 移除所有选中状态
    document.querySelectorAll('.category-item').forEach(item => {
        item.classList.remove('selected');
    });
    
    // 添加选中状态
    element.classList.add('selected');
    
    // 设置隐藏字段值
    document.getElementById('category').value = category;
}

// 表单提交前验证
document.querySelector('form').addEventListener('submit', function(e) {
    var category = document.getElementById('category').value;
    if (!category) {
        e.preventDefault();
        alert('请选择报修类别');
    }
});
</script>
</body>
</html>
