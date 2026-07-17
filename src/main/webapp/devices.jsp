<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    
    // 只允许管理员访问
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
    <title>设备管理 - 智慧公寓</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 1400px; margin: 30px auto; padding: 0 20px; }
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
        .btn-danger { background: #dc3545; }
        .btn-danger:hover { background: #c82333; }
        .btn-success { background: #28a745; }
        .btn-success:hover { background: #218838; }
        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-bottom: 20px;
        }
        .stat-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            text-align: center;
        }
        .stat-value { font-size: 32px; font-weight: bold; color: #667eea; margin: 10px 0; }
        .stat-label { color: #666; font-size: 14px; }
        .filter-bar {
            background: white;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
            display: flex;
            gap: 15px;
            align-items: center;
        }
        .filter-bar select, .filter-bar input {
            padding: 8px 15px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .device-table {
            width: 100%;
            background: white;
            border-radius: 10px;
            overflow: hidden;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .device-table table {
            width: 100%;
            border-collapse: collapse;
        }
        .device-table th {
            background: #667eea;
            color: white;
            padding: 15px;
            text-align: left;
        }
        .device-table td {
            padding: 12px 15px;
            border-bottom: 1px solid #eee;
        }
        .device-table tr:hover {
            background: #f9f9f9;
        }
        .badge {
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
        }
        .badge-online { background: #d4edda; color: #155724; }
        .badge-offline { background: #f8d7da; color: #721c24; }
        .modal {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
            z-index: 1000;
        }
        .modal-content {
            background: white;
            padding: 30px;
            border-radius: 10px;
            max-width: 500px;
            margin: 100px auto;
        }
        .modal-header {
            font-size: 20px;
            margin-bottom: 20px;
            color: #333;
        }
        .form-group {
            margin-bottom: 15px;
        }
        .form-group label {
            display: block;
            margin-bottom: 5px;
            color: #666;
        }
        .form-group input, .form-group select {
            width: 100%;
            padding: 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        .modal-footer {
            margin-top: 20px;
            display: flex;
            gap: 10px;
            justify-content: flex-end;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

    <div class="page-header">
        <h1 class="page-title">📡 设备管理</h1>
        <button class="btn" onclick="showAddModal()">+ 添加设备</button>
    </div>

    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-label">总设备数</div>
            <div class="stat-value" id="totalDevices">0</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">在线设备</div>
            <div class="stat-value" style="color: #28a745;" id="onlineDevices">0</div>
        </div>
        <div class="stat-card">
            <div class="stat-label">离线设备</div>
            <div class="stat-value" style="color: #dc3545;" id="offlineDevices">0</div>
        </div>
    </div>
    
    <div class="filter-bar">
        <label>设备类型：</label>
        <select id="typeFilter" onchange="loadDevices()">
            <option value="">全部</option>
            <option value="METER">水电表</option>
            <option value="DOOR">门禁</option>
            <option value="SENSOR">传感器</option>
            <option value="GATEWAY">网关</option>
        </select>
        <label>状态：</label>
        <select id="statusFilter" onchange="loadDevices()">
            <option value="">全部</option>
            <option value="1">在线</option>
            <option value="0">离线</option>
        </select>
    </div>
    
    <div class="device-table">
        <table>
            <thead>
                <tr>
                    <th>设备ID</th>
                    <th>设备名称</th>
                    <th>设备类型</th>
                    <th>IP地址</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>操作</th>
                </tr>
            </thead>
            <tbody id="deviceTableBody">
                <tr><td colspan="7" style="text-align: center; padding: 20px;">加载中...</td></tr>
            </tbody>
        </table>
    </div>
</div>

<!-- 添加设备模态框 -->
<div id="addModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">添加设备</div>
        <div class="form-group">
            <label>设备ID *</label>
            <input type="text" id="newDeviceId" placeholder="例如：DEV001">
        </div>
        <div class="form-group">
            <label>设备名称</label>
            <input type="text" id="newDeviceName" placeholder="例如：A栋水电表">
        </div>
        <div class="form-group">
            <label>设备类型 *</label>
            <select id="newDeviceType">
                <option value="">请选择</option>
                <option value="METER">水电表</option>
                <option value="DOOR">门禁</option>
                <option value="SENSOR">传感器</option>
                <option value="GATEWAY">网关</option>
            </select>
        </div>
        <div class="form-group">
            <label>IP地址</label>
            <input type="text" id="newIpAddress" placeholder="例如：192.168.1.100">
        </div>
        <div class="modal-footer">
            <button class="btn" style="background: #6c757d;" onclick="closeModal()">取消</button>
            <button class="btn btn-success" onclick="addDevice()">确认添加</button>
        </div>
    </div>
</div>

<script>
var API_BASE = '<%= request.getContextPath() %>/api/devices';

// 页面加载
document.addEventListener('DOMContentLoaded', function() {
    loadDevices();
});

// 加载设备列表
async function loadDevices() {
    var url = API_BASE;
    var params = [];
    
    var type = document.getElementById('typeFilter').value;
    var status = document.getElementById('statusFilter').value;
    
    console.log('[DEBUG] 类型过滤器:', type);
    console.log('[DEBUG] 状态过滤器:', status);
    
    if (type) params.push('type=' + encodeURIComponent(type));
    if (status) params.push('status=' + encodeURIComponent(status));
    
    if (params.length > 0) {
        url += '?' + params.join('&');
    }
    
    console.log('[DEBUG] 请求URL:', url);
    
    try {
        const response = await fetch(url, {
            credentials: 'include'
        });
        
        console.log('[DEBUG] 响应状态:', response.status);
        
        const result = await response.json();
        console.log('[DEBUG] 响应数据:', result);
        
        if (result.success) {
            renderTable(result.data);
            updateStats(result.data);
        } else {
            showError('加载失败：' + result.message);
        }
    } catch (error) {
        console.error('[DEBUG] 请求异常:', error);
        showError('网络错误：' + error.message);
    }
}

// 渲染表格
function renderTable(devices) {
    var tbody = document.getElementById('deviceTableBody');
    
    if (!devices || devices.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" style="text-align: center; padding: 20px;">暂无数据</td></tr>';
        return;
    }
    
    var html = '';
    devices.forEach(function(device) {
        var typeName = getDeviceTypeName(device.deviceType);
        var statusBadge = device.status === 1 ? 
            '<span class="badge badge-online">在线</span>' : 
            '<span class="badge badge-offline">离线</span>';
        
        html += '<tr>';
        html += '<td>' + device.deviceId + '</td>';
        html += '<td>' + (device.deviceName || '-') + '</td>';
        html += '<td>' + typeName + '</td>';
        html += '<td>' + (device.ipAddress || '-') + '</td>';
        html += '<td>' + statusBadge + '</td>';
        html += '<td>' + formatDateTime(device.createTime) + '</td>';
        html += '<td>';
        html += '<button class="btn btn-success" style="padding: 5px 10px; font-size: 12px;" onclick="toggleStatus(\'' + device.deviceId + '\', ' + (device.status === 1 ? 0 : 1) + ')">' + (device.status === 1 ? '离线' : '在线') + '</button> ';
        html += '<button class="btn btn-danger" style="padding: 5px 10px; font-size: 12px;" onclick="deleteDevice(\'' + device.deviceId + '\')">删除</button>';
        html += '</td>';
        html += '</tr>';
    });
    
    tbody.innerHTML = html;
}

// 更新统计
function updateStats(devices) {
    var total = devices.length;
    var online = devices.filter(d => d.status === 1).length;
    var offline = total - online;
    
    document.getElementById('totalDevices').textContent = total;
    document.getElementById('onlineDevices').textContent = online;
    document.getElementById('offlineDevices').textContent = offline;
}

// 获取设备类型名称
function getDeviceTypeName(type) {
    var names = {
        'METER': '水电表',
        'DOOR': '门禁',
        'SENSOR': '传感器',
        'GATEWAY': '网关'
    };
    return names[type] || type || '-';
}

// 格式化时间
function formatDateTime(dateStr) {
    if (!dateStr) return '-';
    var date = new Date(dateStr);
    return date.toLocaleString('zh-CN');
}

// 显示错误
function showError(message) {
    document.getElementById('deviceTableBody').innerHTML = 
        '<tr><td colspan="7" style="text-align: center; padding: 20px; color: red;">' + message + '</td></tr>';
}

// 切换设备状态
async function toggleStatus(deviceId, newStatus) {
    if (!confirm('确定要' + (newStatus === 1 ? '上线' : '下线') + '该设备吗？')) {
        return;
    }
    
    try {
        const response = await fetch(API_BASE + '/' + deviceId + '/status', {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ status: newStatus })
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert('操作成功！');
            loadDevices();
        } else {
            alert('操作失败：' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('网络错误');
    }
}

// 删除设备
async function deleteDevice(deviceId) {
    if (!confirm('确定要删除该设备吗？此操作不可恢复！')) {
        return;
    }
    
    try {
        const response = await fetch(API_BASE + '/' + deviceId, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert('删除成功！');
            loadDevices();
        } else {
            alert('删除失败：' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('网络错误');
    }
}

// 显示添加模态框
function showAddModal() {
    document.getElementById('addModal').style.display = 'block';
}

// 关闭模态框
function closeModal() {
    document.getElementById('addModal').style.display = 'none';
    // 清空表单
    document.getElementById('newDeviceId').value = '';
    document.getElementById('newDeviceName').value = '';
    document.getElementById('newDeviceType').value = '';
    document.getElementById('newIpAddress').value = '';
}

// 添加设备
async function addDevice() {
    var deviceId = document.getElementById('newDeviceId').value.trim();
    var deviceName = document.getElementById('newDeviceName').value.trim();
    var deviceType = document.getElementById('newDeviceType').value;
    var ipAddress = document.getElementById('newIpAddress').value.trim();
    
    if (!deviceId || !deviceType) {
        alert('请填写设备ID和选择设备类型！');
        return;
    }
    
    try {
        const response = await fetch(API_BASE, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                deviceId: deviceId,
                deviceName: deviceName,
                deviceType: deviceType,
                ipAddress: ipAddress
            })
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert('添加成功！');
            closeModal();
            loadDevices();
        } else {
            alert('添加失败：' + result.message);
        }
    } catch (error) {
        console.error('Error:', error);
        alert('网络错误');
    }
}
</script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
