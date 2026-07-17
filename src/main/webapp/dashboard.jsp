<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // 只允许管理员访问仪表盘
    if (!"ADMIN".equals(currentUser.getRole())) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>智慧公寓管理系统 - 仪表盘</title>
    <style>
        .page-header {
            background: white;
            padding: 30px;
            border-radius: 10px;
            margin-bottom: 30px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        }
        
        .page-header h1 { 
            font-size: 28px;
            color: #333;
            margin: 0 0 10px 0;
        }
        
        .page-header p {
            color: #666;
            opacity: 0.9;
        }
        
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }
        
        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            transition: transform 0.3s;
        }
        
        .stat-card:hover { transform: translateY(-5px); }
        
        .stat-card .icon {
            font-size: 40px;
            margin-bottom: 15px;
        }
        
        .stat-card .value {
            font-size: 32px;
            font-weight: bold;
            color: #333;
            margin-bottom: 5px;
        }
        
        .stat-card .label {
            color: #666;
            font-size: 14px;
        }
        
        .content-section {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        
        .content-section h2 {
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
        
        .badge-success { background: #d4edda; color: #155724; }
        .badge-warning { background: #fff3cd; color: #856404; }
        .badge-danger { background: #f8d7da; color: #721c24; }
        .badge-info { background: #d1ecf1; color: #0c5460; }
        
        .btn {
            padding: 8px 16px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 14px;
            transition: all 0.3s;
        }
        
        .btn-primary {
            background: #667eea;
            color: white;
        }
        
        .btn-primary:hover { background: #5568d3; }
        
        .loading {
            text-align: center;
            padding: 40px;
            color: #666;
        }
        
        .error {
            background: #f8d7da;
            color: #721c24;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        
        .charts-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
            gap: 20px;
        }
        
        .chart-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        
        .chart-card h3 {
            margin: 0 0 15px 0;
            color: #333;
            font-size: 16px;
        }
    </style>
</head>
<body>
    <!-- 引入 ECharts -->
    <script src="https://cdn.jsdelivr.net/npm/echarts@5.4.3/dist/echarts.min.js"></script>
    
    <%@ include file="/WEB-INF/include/layout.jsp" %>
    
        <div class="page-header">
            <h1>🏢 智慧公寓管理系统</h1>
            <p>攀枝花学院 - 数字化公寓管理平台 | 欢迎，<%= currentUser.getName() %></p>
        </div>
        
        <div id="statsContainer" class="stats-grid">
            <div class="loading">加载中...</div>
        </div>
        
        <div class="content-section">
            <h2>📋 待处理工单</h2>
            <div id="pendingOrders">
                <div class="loading">加载中...</div>
            </div>
        </div>
        
        <div class="content-section">
            <h2>⚠️ 违章记录</h2>
            <div id="violations">
                <div class="loading">加载中...</div>
            </div>
        </div>
        
        <div class="content-section">
            <h2>📡 设备状态</h2>
            <div id="devices">
                <div class="loading">加载中...</div>
            </div>
        </div>
        
        <div class="content-section">
            <h2>📈 数据统计</h2>
            <div class="charts-grid">
                <div class="chart-card">
                    <h3>报修工单趋势</h3>
                    <div id="repairChart" style="width: 100%; height: 300px;"></div>
                </div>
                <div class="chart-card">
                    <h3>设备状态分布</h3>
                    <div id="deviceChart" style="width: 100%; height: 300px;"></div>
                </div>
                <div class="chart-card">
                    <h3>报修类型统计</h3>
                    <div id="categoryChart" style="width: 100%; height: 300px;"></div>
                </div>
                <div class="chart-card">
                    <h3>用户角色分布</h3>
                    <div id="userRoleChart" style="width: 100%; height: 300px;"></div>
                </div>
            </div>
        </div>
    </div>

    <script>
        // API基础URL
        var API_BASE = '<%= request.getContextPath() %>/api';
        
        console.log('[DEBUG] dashboard.jsp - API_BASE:', API_BASE);
        console.log('[DEBUG] dashboard.jsp - Cookies:', document.cookie);
        
        // 加载仪表盘数据
        async function loadDashboard() {
            console.log('[DEBUG] ====== 开始加载仪表盘数据 ======');
            
            try {
                var url = API_BASE + '/dashboard';
                console.log('[DEBUG] 请求URL:', url);
                
                const response = await fetch(url, {
                    credentials: 'include' // 携带 Cookie
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if (result.success || result.code === 200) {
                    var data = result.data || result;
                    renderStats(data);
                } else {
                    showError('加载仪表盘数据失败: ' + (result.message || '未知错误'));
                }
            } catch (error) {
                console.error('[DEBUG] 仪表盘加载异常:', error);
                showError('网络错误，请稍后重试');
            }
        }
        
        // 渲染统计数据
        function renderStats(data) {
            var statsHTML = '';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">👥</div>';
            statsHTML += '    <div class="value">' + (data.totalUsers || 0) + '</div>';
            statsHTML += '    <div class="label">总用户数</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">🎓</div>';
            statsHTML += '    <div class="value">' + (data.studentCount || 0) + '</div>';
            statsHTML += '    <div class="label">学生人数</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">🔧</div>';
            statsHTML += '    <div class="value">' + (data.repairmanCount || 0) + '</div>';
            statsHTML += '    <div class="label">维修人员</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">👨‍💼</div>';
            statsHTML += '    <div class="value">' + (data.adminCount || 0) + '</div>';
            statsHTML += '    <div class="label">管理员</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">✅</div>';
            statsHTML += '    <div class="value">' + (data.activeUsers || 0) + '</div>';
            statsHTML += '    <div class="label">活跃用户</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">❌</div>';
            statsHTML += '    <div class="value">' + (data.disabledUsers || 0) + '</div>';
            statsHTML += '    <div class="label">禁用用户</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">📅</div>';
            statsHTML += '    <div class="value">' + (data.newUsersToday || 0) + '</div>';
            statsHTML += '    <div class="label">今日新增</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">📆</div>';
            statsHTML += '    <div class="value">' + (data.newUsersThisWeek || 0) + '</div>';
            statsHTML += '    <div class="label">本周新增</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">🗓️</div>';
            statsHTML += '    <div class="value">' + (data.newUsersThisMonth || 0) + '</div>';
            statsHTML += '    <div class="label">本月新增</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">🔧</div>';
            statsHTML += '    <div class="value">' + (data.totalOrders || 0) + '</div>';
            statsHTML += '    <div class="label">总工单数</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">⏳</div>';
            statsHTML += '    <div class="value">' + (data.pendingOrders || 0) + '</div>';
            statsHTML += '    <div class="label">待处理工单</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">✅</div>';
            statsHTML += '    <div class="value">' + (data.completedOrders || 0) + '</div>';
            statsHTML += '    <div class="label">已完成工单</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">⚠️</div>';
            statsHTML += '    <div class="value">' + (data.pendingViolations || 0) + '</div>';
            statsHTML += '    <div class="label">待处理违章</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">📡</div>';
            statsHTML += '    <div class="value">' + (data.onlineDevices || 0) + '/' + (data.totalDevices || 0) + '</div>';
            statsHTML += '    <div class="label">在线设备</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">💰</div>';
            statsHTML += '    <div class="value">' + (data.pendingBills || 0) + '</div>';
            statsHTML += '    <div class="label">待缴费账单</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">📢</div>';
            statsHTML += '    <div class="value">' + (data.publishedAnnouncements || 0) + '</div>';
            statsHTML += '    <div class="label">已发布公告</div>';
            statsHTML += '</div>';
            statsHTML += '<div class="stat-card">';
            statsHTML += '    <div class="icon">🏠</div>';
            statsHTML += '    <div class="value">' + (data.occupancyRate || 0) + '%</div>';
            statsHTML += '    <div class="label">宿舍入住率</div>';
            statsHTML += '</div>';
            
            document.getElementById('statsContainer').innerHTML = statsHTML;
        }
        
        // 加载待处理工单
        async function loadPendingOrders() {
            console.log('[DEBUG] ====== 开始加载待处理工单 ======');
            
            try {
                var url = API_BASE + '/repair/all';
                console.log('[DEBUG] 请求URL:', url);
                
                const response = await fetch(url, {
                    credentials: 'include'
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if ((result.success || result.code === 200) && result.data && result.data.length > 0) {
                    var data = result.data || result;
                    // 过滤出 PENDING 状态的工单
                    var pendingOrders = [];
                    for (var i = 0; i < data.length; i++) {
                        if (data[i].status === 'PENDING') {
                            pendingOrders.push(data[i]);
                        }
                    }
                    
                    if (pendingOrders.length > 0) {
                        var html = '<table><thead><tr><th>工单号</th><th>宿舍</th><th>类型</th><th>描述</th><th>创建时间</th></tr></thead><tbody>';
                        pendingOrders.slice(0, 5).forEach(function(order) {
                            html += '<tr>';
                            html += '<td>' + order.id + '</td>';
                            html += '<td>' + order.dormitoryNo + '</td>';
                            html += '<td>' + getCategoryName(order.category) + '</td>';
                            html += '<td>' + order.description + '</td>';
                            html += '<td>' + formatDate(order.createTime) + '</td>';
                            html += '</tr>';
                        });
                        html += '</tbody></table>';
                        document.getElementById('pendingOrders').innerHTML = html;
                    } else {
                        document.getElementById('pendingOrders').innerHTML = '<p style="text-align:center;color:#999;">暂无待处理工单</p>';
                    }
                } else {
                    document.getElementById('pendingOrders').innerHTML = '<p style="text-align:center;color:#999;">暂无待处理工单</p>';
                }
            } catch (error) {
                console.error('[DEBUG] 工单加载异常:', error);
                document.getElementById('pendingOrders').innerHTML = '<p style="color:red;">加载失败</p>';
            }
        }
        
        // 加载违章记录
        async function loadViolations() {
            console.log('[DEBUG] ====== 开始加载违章记录 ======');
            
            try {
                var url = API_BASE + '/violations?status=PENDING';
                console.log('[DEBUG] 请求URL:', url);
                
                const response = await fetch(url, {
                    credentials: 'include'
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if ((result.success || result.code === 200) && result.data && result.data.length > 0) {
                    var data = result.data || result;
                    var html = '<table><thead><tr><th>ID</th><th>宿舍</th><th>类型</th><th>功率</th><th>时间</th><th>状态</th></tr></thead><tbody>';
                    data.slice(0, 5).forEach(function(v) {
                        html += '<tr>';
                        html += '<td>' + v.id + '</td>';
                        html += '<td>' + v.dormitoryNo + '</td>';
                        html += '<td>' + v.violationTypeName + '</td>';
                        html += '<td>' + (v.powerValue ? v.powerValue + 'W' : '-') + '</td>';
                        html += '<td>' + formatDate(v.createTime) + '</td>';
                        html += '<td><span class="badge badge-warning">' + v.statusName + '</span></td>';
                        html += '</tr>';
                    });
                    html += '</tbody></table>';
                    document.getElementById('violations').innerHTML = html;
                } else {
                    document.getElementById('violations').innerHTML = '<p style="text-align:center;color:#999;">暂无违章记录</p>';
                }
            } catch (error) {
                console.error('[DEBUG] 违章记录加载异常:', error);
                document.getElementById('violations').innerHTML = '<p style="color:red;">加载失败</p>';
            }
        }
        
        // 加载设备状态
        async function loadDevices() {
            console.log('[DEBUG] ====== 开始加载设备状态 ======');
            
            try {
                var url = API_BASE + '/devices';
                console.log('[DEBUG] 请求URL:', url);
                
                const response = await fetch(url, {
                    credentials: 'include'
                });
                
                console.log('[DEBUG] 响应状态:', response.status);
                
                const result = await response.json();
                console.log('[DEBUG] 响应数据:', result);
                
                if ((result.success || result.code === 200) && result.data && result.data.length > 0) {
                    var data = result.data || result;
                    var html = '<table><thead><tr><th>设备ID</th><th>名称</th><th>类型</th><th>IP地址</th><th>状态</th></tr></thead><tbody>';
                    data.slice(0, 5).forEach(function(device) {
                        html += '<tr>';
                        html += '<td>' + device.deviceId + '</td>';
                        html += '<td>' + device.deviceName + '</td>';
                        html += '<td>' + device.deviceTypeName + '</td>';
                        html += '<td>' + (device.ipAddress || '-') + '</td>';
                        var statusClass = device.status == 1 ? 'badge-success' : 'badge-danger';
                        html += '<td><span class="badge ' + statusClass + '">' + device.statusName + '</span></td>';
                        html += '</tr>';
                    });
                    html += '</tbody></table>';
                    document.getElementById('devices').innerHTML = html;
                } else {
                    document.getElementById('devices').innerHTML = '<p style="text-align:center;color:#999;">暂无设备数据</p>';
                }
            } catch (error) {
                console.error('[DEBUG] 设备状态加载异常:', error);
                document.getElementById('devices').innerHTML = '<p style="color:red;">加载失败</p>';
            }
        }
        
        // 辅助函数
        function getCategoryName(category) {
            const map = {
                'ELECTRICITY': '电力',
                'WATER': '水务',
                'FURNITURE': '家具',
                'DOOR_WINDOW': '门窗',
                'NETWORK': '网络',
                'OTHER': '其他'
            };
            return map[category] || category;
        }
        
        function formatDate(dateStr) {
            if (!dateStr) return '-';
            const date = new Date(dateStr);
            return date.toLocaleString('zh-CN');
        }
        
        function showError(message) {
            document.getElementById('statsContainer').innerHTML = 
                '<div class="error">' + message + '</div>';
        }
                
        // 加载图表数据
        async function loadCharts() {
            try {
                // 加载报修工单数据
                const repairResponse = await fetch(API_BASE + '/repair/all', {
                    credentials: 'include'
                });
                const repairResult = await repairResponse.json();
                        
                if (repairResult.success || repairResult.code === 200) {
                    const orders = repairResult.data || repairResult;
                    renderRepairChart(orders);
                    renderCategoryChart(orders);
                }
                        
                // 加载设备数据
                const deviceResponse = await fetch(API_BASE + '/devices', {
                    credentials: 'include'
                });
                const deviceResult = await deviceResponse.json();
                        
                if (deviceResult.success || deviceResult.code === 200) {
                    const devices = deviceResult.data || deviceResult;
                    renderDeviceChart(devices);
                }
                
                // 加载仪表盘数据以获取用户角色分布
                const dashboardResponse = await fetch(API_BASE + '/dashboard', {
                    credentials: 'include'
                });
                const dashboardResult = await dashboardResponse.json();
                
                if ((dashboardResult.success || dashboardResult.code === 200) && dashboardResult.data) {
                    renderUserRoleChart(dashboardResult.data);
                }
            } catch (error) {
                console.error('[DEBUG] 图表加载异常:', error);
            }
        }
                
        // 渲染报修工单趋势图
        function renderRepairChart(orders) {
            const chart = echarts.init(document.getElementById('repairChart'));
                    
            // 按状态统计
            const statusCount = {
                'PENDING': 0,
                'ASSIGNED': 0,
                'IN_PROGRESS': 0,
                'COMPLETED': 0,
                'CANCELLED': 0
            };
                    
            orders.forEach(function(order) {
                if (statusCount.hasOwnProperty(order.status)) {
                    statusCount[order.status]++;
                }
            });
                    
            const option = {
                tooltip: {
                    trigger: 'item',
                    formatter: '{b}: {c} ({d}%)'
                },
                legend: {
                    orient: 'vertical',
                    left: 'left'
                },
                series: [{
                    name: '工单状态',
                    type: 'pie',
                    radius: '60%',
                    data: [
                        { value: statusCount.PENDING, name: '待处理', itemStyle: { color: '#ffc107' } },
                        { value: statusCount.ASSIGNED, name: '已指派', itemStyle: { color: '#17a2b8' } },
                        { value: statusCount.IN_PROGRESS, name: '处理中', itemStyle: { color: '#007bff' } },
                        { value: statusCount.COMPLETED, name: '已完成', itemStyle: { color: '#28a745' } },
                        { value: statusCount.CANCELLED, name: '已取消', itemStyle: { color: '#dc3545' } }
                    ],
                    emphasis: {
                        itemStyle: {
                            shadowBlur: 10,
                            shadowOffsetX: 0,
                            shadowColor: 'rgba(0, 0, 0, 0.5)'
                        }
                    }
                }]
            };
                    
            chart.setOption(option);
        }
                
        // 渲染设备状态分布图
        function renderDeviceChart(devices) {
            const chart = echarts.init(document.getElementById('deviceChart'));
                    
            let onlineCount = 0;
            let offlineCount = 0;
                    
            devices.forEach(function(device) {
                if (device.status === 1) {
                    onlineCount++;
                } else {
                    offlineCount++;
                }
            });
                    
            const option = {
                tooltip: {
                    trigger: 'item',
                    formatter: '{b}: {c} ({d}%)'
                },
                legend: {
                    orient: 'vertical',
                    left: 'left'
                },
                series: [{
                    name: '设备状态',
                    type: 'pie',
                    radius: ['40%', '70%'],
                    avoidLabelOverlap: false,
                    itemStyle: {
                        borderRadius: 10,
                        borderColor: '#fff',
                        borderWidth: 2
                    },
                    label: {
                        show: true,
                        formatter: '{b}: {c}'
                    },
                    data: [
                        { value: onlineCount, name: '在线', itemStyle: { color: '#28a745' } },
                        { value: offlineCount, name: '离线', itemStyle: { color: '#dc3545' } }
                    ]
                }]
            };
                    
            chart.setOption(option);
        }
                
        // 渲染报修类型统计图
        function renderCategoryChart(orders) {
            const chart = echarts.init(document.getElementById('categoryChart'));
                    
            const categoryCount = {};
                    
            orders.forEach(function(order) {
                const name = getCategoryName(order.category);
                categoryCount[name] = (categoryCount[name] || 0) + 1;
            });
                    
            const data = [];
            const colors = ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe', '#00f2fe'];
            let colorIndex = 0;
                    
            for (const name in categoryCount) {
                data.push({
                    name: name,
                    value: categoryCount[name],
                    itemStyle: { color: colors[colorIndex % colors.length] }
                });
                colorIndex++;
            }
                    
            const option = {
                tooltip: {
                    trigger: 'axis',
                    axisPointer: {
                        type: 'shadow'
                    }
                },
                grid: {
                    left: '3%',
                    right: '4%',
                    bottom: '3%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: data.map(item => item.name),
                    axisLabel: {
                        interval: 0,
                        rotate: 30
                    }
                },
                yAxis: {
                    type: 'value',
                    minInterval: 1
                },
                series: [{
                    name: '报修数量',
                    type: 'bar',
                    data: data,
                    itemStyle: {
                        borderRadius: [5, 5, 0, 0]
                    }
                }]
            };
                    
            chart.setOption(option);
        }
        
        // 页面加载时初始化
        window.addEventListener('DOMContentLoaded', () => {
            loadDashboard();
            loadPendingOrders();
            loadViolations();
            loadDevices();
            loadCharts();
            initWebSocket(); // 初始化 WebSocket
        });
        
        // 渲染用户角色分布图
        function renderUserRoleChart(data) {
            const chart = echarts.init(document.getElementById('userRoleChart'));
            
            const roleData = data.roleDistribution || {};
            const students = roleData.students || 0;
            const repairmen = roleData.repairmen || 0;
            const admins = roleData.admins || 0;
            
            const option = {
                tooltip: {
                    trigger: 'item',
                    formatter: '{b}: {c} ({d}%)'
                },
                legend: {
                    orient: 'vertical',
                    left: 'left'
                },
                series: [{
                    name: '用户角色',
                    type: 'pie',
                    radius: '60%',
                    data: [
                        { value: students, name: '学生', itemStyle: { color: '#667eea' } },
                        { value: repairmen, name: '维修人员', itemStyle: { color: '#f5576c' } },
                        { value: admins, name: '管理员', itemStyle: { color: '#4facfe' } }
                    ],
                    emphasis: {
                        itemStyle: {
                            shadowBlur: 10,
                            shadowOffsetX: 0,
                            shadowColor: 'rgba(0, 0, 0, 0.5)'
                        }
                    }
                }]
            };
            
            chart.setOption(option);
        }
        
        // WebSocket 连接和通知处理
        let ws = null;
        let reconnectTimer = null;
        const RECONNECT_INTERVAL = 5000; // 重连间隔 5 秒
        
        function initWebSocket() {
            if ('WebSocket' in window) {
                const userId = <%= currentUser.getId() %>;
                const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
                const host = window.location.host;
                const contextPath = '<%= request.getContextPath() %>';
                const wsUrl = protocol + '//' + host + contextPath + '/ws/notification/' + userId;
                
                console.log('[WebSocket] 正在连接:', wsUrl);
                
                try {
                    ws = new WebSocket(wsUrl);
                    
                    ws.onopen = function(event) {
                        console.log('[WebSocket] 连接成功');
                        showNotification('系统', '实时通知已启用', 'success');
                    };
                    
                    ws.onmessage = function(event) {
                        try {
                            const message = JSON.parse(event.data);
                            console.log('[WebSocket] 收到消息:', message);
                            handleMessage(message);
                        } catch (error) {
                            console.error('[WebSocket] 解析消息失败:', error);
                        }
                    };
                    
                    ws.onerror = function(error) {
                        console.error('[WebSocket] 错误:', error);
                    };
                    
                    ws.onclose = function(event) {
                        console.log('[WebSocket] 连接关闭, code:', event.code, 'reason:', event.reason);
                        // 自动重连
                        if (!event.wasClean) {
                            console.log('[WebSocket] 将在', RECONNECT_INTERVAL / 1000, '秒后尝试重连...');
                            reconnectTimer = setTimeout(initWebSocket, RECONNECT_INTERVAL);
                        }
                    };
                    
                } catch (error) {
                    console.error('[WebSocket] 连接失败:', error);
                    // 连接失败后尝试重连
                    reconnectTimer = setTimeout(initWebSocket, RECONNECT_INTERVAL);
                }
            } else {
                console.warn('[WebSocket] 浏览器不支持 WebSocket');
            }
        }
        
        // 处理收到的消息
        function handleMessage(message) {
            switch (message.type) {
                case 'SYSTEM':
                    // 系统消息（欢迎消息）
                    break;
                    
                case 'PONG':
                    // 心跳响应，无需处理
                    break;
                    
                case 'REPAIR_STATUS_CHANGE':
                    // 工单状态变更
                    handleRepairStatusChange(message);
                    break;
                    
                default:
                    console.log('[WebSocket] 未知消息类型:', message.type);
            }
        }
        
        // 处理工单状态变更
        function handleRepairStatusChange(message) {
            const title = '工单 #' + message.orderNo + ' 状态更新';
            const content = '宿舍 ' + message.dormitoryNo + ' - ' + (message.categoryName || message.category) + '\n新状态: ' + message.statusName;
            
            // 显示桌面通知
            showNotification(title, content, 'info');
            
            // 刷新页面数据
            setTimeout(() => {
                loadDashboard();
                loadPendingOrders();
                loadCharts();
            }, 1000);
        }
        
        // 显示通知
        function showNotification(title, message, type) {
            // 创建通知元素
            const notification = document.createElement('div');
            
            // 根据类型设置颜色
            let bgColor, textColor;
            if (type === 'success') {
                bgColor = '#d4edda';
                textColor = '#155724';
            } else if (type === 'error') {
                bgColor = '#f8d7da';
                textColor = '#721c24';
            } else {
                bgColor = '#d1ecf1';
                textColor = '#0c5460';
            }
            
            notification.style.cssText = 
                'position: fixed;' +
                'top: 20px;' +
                'right: 20px;' +
                'padding: 15px 20px;' +
                'background: ' + bgColor + ';' +
                'color: ' + textColor + ';' +
                'border-radius: 8px;' +
                'box-shadow: 0 4px 12px rgba(0,0,0,0.15);' +
                'z-index: 9999;' +
                'max-width: 350px;' +
                'animation: slideIn 0.3s ease-out;';
            
            notification.innerHTML = 
                '<div style="font-weight: bold; margin-bottom: 5px;">' + title + '</div>' +
                '<div style="font-size: 14px;">' + message.replace(/\n/g, '<br>') + '</div>';
            
            document.body.appendChild(notification);
            
            // 3秒后自动消失
            setTimeout(() => {
                notification.style.animation = 'slideOut 0.3s ease-in';
                setTimeout(() => {
                    document.body.removeChild(notification);
                }, 300);
            }, 3000);
        }
        
        // 添加动画样式
        const style = document.createElement('style');
        style.textContent = 
            '@keyframes slideIn {' +
                'from {' +
                    'transform: translateX(400px);' +
                    'opacity: 0;' +
                '}' +
                'to {' +
                    'transform: translateX(0);' +
                    'opacity: 1;' +
                '}' +
            '}' +
            '@keyframes slideOut {' +
                'from {' +
                    'transform: translateX(0);' +
                    'opacity: 1;' +
                '}' +
                'to {' +
                    'transform: translateX(400px);' +
                    'opacity: 0;' +
                '}' +
            '}';
        document.head.appendChild(style);
    </script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
