<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    String role = currentUser.getRole();
    boolean isAdmin = "ADMIN".equals(role);
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>水电账单 - 智慧公寓系统</title>
    <style>
        .page-header {
            background: white;
            padding: 20px 30px;
            border-radius: 10px;
            margin-bottom: 20px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        
        .page-header h1 { 
            font-size: 24px;
            color: #333;
            margin: 0;
        }
        
        .stats-cards {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
            margin-bottom: 20px;
        }
        
        .stat-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        
        .stat-card .label { color: #666; font-size: 14px; margin-bottom: 8px; }
        .stat-card .value { font-size: 28px; font-weight: bold; color: #333; }
        .stat-card .value.pending { color: #f59e0b; }
        .stat-card .value.paid { color: #10b981; }
        
        .content-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        
        .content-card h2 {
            color: #333;
            margin-bottom: 20px;
            padding-bottom: 10px;
            border-bottom: 2px solid #667eea;
        }
        
        table {
            width: 100%;
            border-collapse: collapse;
        }
        
        table th, table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }
        
        table th {
            background: #f8f9fa;
            color: #666;
            font-weight: 600;
        }
        
        table tr:hover { background: #f8f9fa; }
        
        .badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 600;
        }
        
        .badge-warning { background: #fff3cd; color: #856404; }
        .badge-success { background: #d4edda; color: #155724; }
        .badge-danger { background: #f8d7da; color: #721c24; }
        
        .btn {
            padding: 8px 16px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            transition: all 0.3s;
        }
        
        .btn-pay {
            background: #667eea;
            color: white;
        }
        
        .btn-pay:hover { background: #5568d3; }
        .btn-pay:disabled { background: #ccc; cursor: not-allowed; }
        
        .loading { text-align: center; padding: 40px; color: #666; }
        .error { background: #f8d7da; color: #721c24; padding: 15px; border-radius: 5px; margin-bottom: 20px; }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/layout.jsp" %>
        
        <div class="page-header">
            <h1>💧 水电账单管理</h1>
        </div>
        
        <div class="stats-cards">
            <div class="stat-card">
                <div class="label">待缴费账单</div>
                <div class="value pending" id="pendingCount">-</div>
            </div>
            <div class="stat-card">
                <div class="label">已缴费账单</div>
                <div class="value paid" id="paidCount">-</div>
            </div>
            <div class="stat-card">
                <div class="label">本月用水量</div>
                <div class="value" id="waterUsage">- 吨</div>
            </div>
            <div class="stat-card">
                <div class="label">本月用电量</div>
                <div class="value" id="elecUsage">- 度</div>
            </div>
        </div>
        
        <div class="content-card">
            <h2>📋 账单列表</h2>
            <div id="billTable">
                <div class="loading">加载中...</div>
            </div>
        </div>
    </div>

    <script>
        var API_BASE = '<%= request.getContextPath() %>/api';
        var currentUserId = <%= currentUser.getId() %>;
        var isAdmin = <%= isAdmin %>;
        
        // 加载账单数据
        async function loadBills() {
            console.log('[DEBUG] ====== 开始加载账单数据 ======');
            console.log('[DEBUG] API_BASE:', API_BASE);
            console.log('[DEBUG] currentUserId:', currentUserId);
            console.log('[DEBUG] isAdmin:', isAdmin);
            console.log('[DEBUG] Cookies:', document.cookie);
            
            try {
                // 根据用户角色选择不同的API
                var url;
                if (isAdmin) {
                    url = API_BASE + '/bills/all';
                    console.log('[DEBUG] 管理员模式 - 请求URL:', url);
                } else {
                    url = API_BASE + '/bills/student/' + currentUserId;
                    console.log('[DEBUG] 学生模式 - 请求URL:', url);
                }
                
                const response = await fetch(url, {
                    credentials: 'include' // 携带 Cookie
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                console.log('[DEBUG] 响应头:', response.headers);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if (result.success || result.code === 200) {
                    var data = result.data || result;
                    renderBills(data);
                    updateStats(data);
                } else {
                    showError('加载失败：' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('[DEBUG] 请求异常:', error);
                showError('网络错误，请稍后重试');
            }
        }
        
        // 渲染账单表格
        function renderBills(bills) {
            if (!bills || bills.length === 0) {
                document.getElementById('billTable').innerHTML = 
                    '<p style="text-align:center;color:#999;padding:40px;">暂无账单记录</p>';
                return;
            }
            
            var html = '<table><thead><tr>';
            html += '<th>账期</th>';
            if (isAdmin) {
                html += '<th>学生ID</th>';
                html += '<th>学生姓名</th>';
            }
            html += '<th>宿舍号</th>';
            html += '<th>用水量(吨)</th>';
            html += '<th>用电量(度)</th>';
            html += '<th>公摊水费</th>';
            html += '<th>公摊电费</th>';
            html += '<th>总金额</th>';
            html += '<th>截止日期</th>';
            html += '<th>状态</th>';
            html += '<th>操作</th>';
            html += '</tr></thead><tbody>';
            
            bills.forEach(function(bill) {
                var payStatus = bill.payStatus !== undefined ? bill.payStatus : 0;
                var payStatusClass = payStatus === 0 ? 'badge-warning' : 
                                    payStatus === 1 ? 'badge-success' : 'badge-danger';
                var canPay = payStatus === 0;
                var payStatusName = bill.payStatusName || (payStatus === 0 ? '未缴费' : payStatus === 1 ? '已缴费' : '已逾期');
                
                var actionButton = '';
                if (canPay && !isAdmin) {
                    // 只有学生可以缴费
                    actionButton = '<button class="btn btn-pay" onclick="payBill(' + bill.id + ', ' + bill.totalAmount + ')">立即缴费</button>';
                } else if (isAdmin) {
                    actionButton = '<span style="color:#999;">-</span>';
                } else {
                    actionButton = '<button class="btn btn-pay" disabled>已缴费</button>';
                }
                
                html += '<tr>';
                html += '<td>' + bill.period + '</td>';
                if (isAdmin) {
                    html += '<td>' + bill.studentId + '</td>';
                    html += '<td>' + (bill.studentName || '-') + '</td>';
                }
                html += '<td>' + bill.dormitoryNo + '</td>';
                html += '<td>' + bill.waterUsage + '</td>';
                html += '<td>' + bill.elecUsage + '</td>';
                html += '<td>¥' + bill.publicShareWater.toFixed(2) + '</td>';
                html += '<td>¥' + bill.publicShareElec.toFixed(2) + '</td>';
                html += '<td><strong>¥' + bill.totalAmount.toFixed(2) + '</strong></td>';
                html += '<td>' + formatDate(bill.dueDate) + '</td>';
                html += '<td><span class="badge ' + payStatusClass + '">' + payStatusName + '</span></td>';
                html += '<td>' + actionButton + '</td>';
                html += '</tr>';
            });
            
            html += '</tbody></table>';
            document.getElementById('billTable').innerHTML = html;
        }
        
        // 更新统计数据
        function updateStats(bills) {
            var pending = bills.filter(function(b) { return b.payStatus === 0; }).length;
            var paid = bills.filter(function(b) { return b.payStatus === 1; }).length;
            
            // 计算本月用量（假设最新一条是本月的）
            var waterUsage = 0, elecUsage = 0;
            if (bills.length > 0) {
                waterUsage = bills[0].waterUsage;
                elecUsage = bills[0].elecUsage;
            }
            
            document.getElementById('pendingCount').textContent = pending;
            document.getElementById('paidCount').textContent = paid;
            document.getElementById('waterUsage').textContent = waterUsage + ' 吨';
            document.getElementById('elecUsage').textContent = elecUsage + ' 度';
        }
        
        // 缴费功能
        async function payBill(billId, amount) {
            if (!confirm('确认缴费 ¥' + amount.toFixed(2) + ' 吗？')) {
                return;
            }
            
            try {
                const response = await fetch(API_BASE + '/bills', {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ billId: billId, payStatus: 1 })
                });
                
                const result = await response.json();
                
                if (result.success) {
                    alert('缴费成功！');
                    loadBills(); // 重新加载
                } else {
                    alert('缴费失败：' + result.message);
                }
            } catch (error) {
                console.error('Error:', error);
                alert('网络错误，请稍后重试');
            }
        }
        
        // 辅助函数
        function formatDate(dateStr) {
            if (!dateStr) return '未设置';
            try {
                const date = new Date(dateStr);
                if (isNaN(date.getTime())) {
                    return '无效日期';
                }
                return date.toLocaleDateString('zh-CN', {
                    year: 'numeric',
                    month: '2-digit',
                    day: '2-digit'
                });
            } catch (e) {
                return '日期错误';
            }
        }
        
        function showError(message) {
            document.getElementById('billTable').innerHTML = 
                '<div class="error">' + message + '</div>';
        }
        
        // 页面加载时初始化
        window.addEventListener('DOMContentLoaded', loadBills);
    </script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
