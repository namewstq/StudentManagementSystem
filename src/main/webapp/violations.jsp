<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    String role = currentUser.getRole();
    boolean isAdmin = "ADMIN".equals(role);
    
    // 只允许管理员访问违章监控页面
    if (!isAdmin) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>违章监控 - 智慧公寓系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; }
        
        .container { max-width: 1200px; margin: 0 auto; padding: 20px; }
        
        .header {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: white;
            padding: 20px 30px;
            border-radius: 10px;
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        
        .header h1 { font-size: 24px; }
        
        .back-btn {
            background: rgba(255,255,255,0.2);
            color: white;
            padding: 8px 16px;
            border-radius: 5px;
            text-decoration: none;
            transition: all 0.3s;
        }
        
        .back-btn:hover { background: rgba(255,255,255,0.3); }
        
        .alert-banner {
            background: #fff3cd;
            border-left: 4px solid #f59e0b;
            padding: 15px 20px;
            margin-bottom: 20px;
            border-radius: 5px;
        }
        
        .alert-banner strong { color: #856404; }
        
        .content-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        
        .content-card h2 {
            color: #333;
            margin-bottom: 20px;
            padding-bottom: 10px;
            border-bottom: 2px solid #f5576c;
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
        .badge-danger { background: #f8d7da; color: #721c24; }
        .badge-gray { background: #e2e8f0; color: #64748b; }
        
        .btn {
            padding: 6px 12px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 13px;
            transition: all 0.3s;
            margin-right: 5px;
        }
        
        .btn-confirm { background: #10b981; color: white; }
        .btn-confirm:hover { background: #059669; }
        
        .btn-false { background: #6b7280; color: white; }
        .btn-false:hover { background: #4b5563; }
        
        .power-high { color: #ef4444; font-weight: bold; }
        .power-normal { color: #10b981; }
        
        .loading { text-align: center; padding: 40px; color: #666; }
        .error { background: #f8d7da; color: #721c24; padding: 15px; border-radius: 5px; margin-bottom: 20px; }
        
        .filter-bar {
            margin-bottom: 20px;
            display: flex;
            gap: 10px;
        }
        
        .filter-bar select {
            padding: 8px 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/layout.jsp" %>
    
        <div class="alert-banner">
            <strong>🔔 监控说明：</strong>系统实时监测宿舍用电功率，超过阈值（800W）持续10秒将自动记录违章。请及时处理待确认的违章记录。
        </div>
        
        <% if (isAdmin) { %>
        <div class="filter-bar">
            <select id="statusFilter" onchange="loadViolations()">
                <option value="">全部状态</option>
                <option value="0">待处理</option>
                <option value="1">已确认</option>
                <option value="2">误报</option>
            </select>
        </div>
        <% } %>
        
        <div class="content-card">
            <h2>📋 违章记录列表</h2>
            <div id="violationTable">
                <div class="loading">加载中...</div>
            </div>
        </div>
    </div>

    <script>
        const API_BASE = '<%= request.getContextPath() %>/api';
        const isAdmin = <%= isAdmin %>;
        
        console.log('[DEBUG] violations.jsp - API_BASE:', API_BASE);
        console.log('[DEBUG] violations.jsp - isAdmin:', isAdmin);
        
        // 加载违章记录
        async function loadViolations() {
            console.log('[DEBUG] ====== 开始加载违章记录 ======');
            console.log('[DEBUG] Cookies:', document.cookie);
            console.log('[DEBUG] API_BASE 值:', API_BASE);
            
            try {
                var statusFilter = document.getElementById('statusFilter');
                var status = statusFilter ? statusFilter.value : '';
                
                var url = API_BASE + '/violations';
                if (status) {
                    url += '?status=' + status;
                }
                
                console.log('[DEBUG] 请求URL:', url);
                
                const response = await fetch(url, {
                    credentials: 'include' // 携带 Cookie
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if (result.success || result.code === 200) {
                    var data = result.data || result;
                    renderViolations(data);
                } else {
                    showError('加载违章记录失败: ' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('[DEBUG] 请求异常:', error);
                showError('网络错误，请稍后重试');
            }
        }
        
        // 渲染违章表格
        function renderViolations(violations) {
            if (!violations || violations.length === 0) {
                document.getElementById('violationTable').innerHTML = 
                    '<p style="text-align:center;color:#999;padding:40px;">暂无违章记录</p>';
                return;
            }
            
            var html = '<table><thead><tr>';
            html += '<th>ID</th>';
            html += '<th>学生</th>';
            html += '<th>宿舍号</th>';
            html += '<th>违章类型</th>';
            html += '<th>描述</th>';
            html += '<th>功率/阈值</th>';
            html += '<th>状态</th>';
            html += '<th>检测时间</th>';
            html += '<th>处理人</th>';
            html += '<th>处理时间</th>';
            if (isAdmin) {
                html += '<th>操作</th>';
            }
            html += '</tr></thead><tbody>';
            
            violations.forEach(function(v) {
                var statusClass = v.status === 'PENDING' ? 'badge-warning' : 
                                 v.status === 'CONFIRMED' ? 'badge-danger' : 'badge-gray';
                var powerInfo = (v.powerValue && v.threshold) ? 
                    '<span class="power-high">' + v.powerValue + 'W</span> / ' + v.threshold + 'W' : '-';
                
                html += '<tr>';
                html += '<td>' + v.id + '</td>';
                html += '<td>' + (v.studentName || '-') + '</td>';
                html += '<td><strong>' + v.dormitoryNo + '</strong></td>';
                html += '<td>' + v.violationTypeName + '</td>';
                html += '<td>' + (v.description || '-') + '</td>';
                html += '<td>' + powerInfo + '</td>';
                var statusText = '未知';
                if (v.status === 'PENDING') statusText = '待处理';
                else if (v.status === 'CONFIRMED') statusText = '已确认';
                else if (v.status === 'FALSE_ALARM') statusText = '误报';
                else if (v.status) statusText = v.status;
                
                html += '<td><span class="badge ' + statusClass + '">' + statusText + '</span></td>';
                html += '<td>' + formatDateTime(v.createTime) + '</td>';
                html += '<td>' + (v.handlerName || '-') + '</td>';
                html += '<td>' + (v.handleTime ? formatDateTime(v.handleTime) : '-') + '</td>';
                
                if (isAdmin && v.status === 'PENDING') {
                    html += '<td>';
                    html += '<button class="btn btn-confirm" onclick="handleViolation(' + v.id + ', \'confirm\')">确认</button>';
                    html += '<button class="btn btn-false" onclick="handleViolation(' + v.id + ', \'false\')">误报</button>';
                    html += '</td>';
                }
                
                html += '</tr>';
            });
            
            html += '</tbody></table>';
            document.getElementById('violationTable').innerHTML = html;
        }
        
        // 处理违章
        async function handleViolation(id, action) {
            console.log('[Violation] handleViolation called with id:', id, 'action:', action);
            console.log('[Violation] API_BASE:', API_BASE);
            
            if (!id || id === 'undefined') {
                alert('违章记录ID无效');
                return;
            }
            
            if (action === 'confirm' && !confirm('确认此违章记录吗？')) {
                return;
            }
            
            if (action === 'false' && !confirm('标记为误报吗？')) {
                return;
            }
            
            try {
                var url = API_BASE + '/violations/' + id;
                var method = 'PUT';
                var body = {};
                
                if (action === 'confirm') {
                    url += '/handle';
                    body = { handlerId: <%= currentUser.getId() %>, handlerName: '<%= currentUser.getName() %>' };
                } else if (action === 'false') {
                    url += '/false-alarm';
                }
                
                console.log('[Violation] Request URL:', url);
                console.log('[Violation] Request Body:', JSON.stringify(body));
                
                const response = await fetch(url, {
                    method: method,
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(body)
                });
                
                const result = await response.json();
                
                if (result.success) {
                    alert('操作成功！');
                    loadViolations(); // 重新加载
                } else {
                    alert('操作失败：' + result.message);
                }
            } catch (error) {
                console.error('[Violation] Error:', error);
                alert('网络错误，请稍后重试');
            }
        }
        
        // 辅助函数
        function formatDateTime(dateStr) {
            if (!dateStr) return '-';
            const date = new Date(dateStr);
            return date.toLocaleString('zh-CN');
        }
        
        function showError(message) {
            document.getElementById('violationTable').innerHTML = 
                `<div class="error">${message}</div>`;
        }
        
        // 页面加载时初始化
        window.addEventListener('DOMContentLoaded', loadViolations);
        
        // 每30秒自动刷新
        setInterval(loadViolations, 30000);
    </script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
