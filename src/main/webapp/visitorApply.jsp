<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ page import="com.example.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    if (!"STUDENT".equals(currentUser.getRole())) {
        response.sendRedirect("dashboard.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>访客预约 - 智慧公寓管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        
        .container { max-width: 800px; margin: 0 auto; padding: 20px; }
        
        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 30px;
            border-radius: 10px;
            margin-bottom: 30px;
            text-align: center;
        }
        
        .form-card {
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        
        .form-group {
            margin-bottom: 20px;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 8px;
            color: #333;
            font-weight: 600;
        }
        
        .form-group input,
        .form-group select {
            width: 100%;
            padding: 12px;
            border: 1px solid #ddd;
            border-radius: 5px;
            font-size: 14px;
        }
        
        .form-group input:focus,
        .form-group select:focus {
            outline: none;
            border-color: #667eea;
        }
        
        .btn {
            padding: 12px 30px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 16px;
            transition: all 0.3s;
        }
        
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            width: 100%;
        }
        
        .btn-primary:hover {
            opacity: 0.9;
            transform: translateY(-2px);
        }
        
        .btn-secondary {
            background: #6c757d;
            color: white;
            margin-top: 10px;
        }
        
        .appointment-list {
            background: white;
            padding: 30px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        
        .appointment-item {
            border: 1px solid #eee;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 15px;
            transition: all 0.3s;
        }
        
        .appointment-item:hover {
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
        }
        
        .appointment-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
        }
        
        .visitor-name {
            font-size: 18px;
            font-weight: bold;
            color: #333;
        }
        
        .badge {
            padding: 5px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 600;
        }
        
        .badge-pending { background: #fff3cd; color: #856404; }
        .badge-approved { background: #d4edda; color: #155724; }
        .badge-rejected { background: #f8d7da; color: #721c24; }
        .badge-expired { background: #e2e3e5; color: #383d41; }
        .badge-used { background: #d1ecf1; color: #0c5460; }
        
        .appointment-info {
            color: #666;
            line-height: 1.8;
        }
        
        .info-row {
            display: flex;
            margin-bottom: 8px;
        }
        
        .info-label {
            width: 100px;
            color: #999;
        }
        
        .info-value {
            flex: 1;
            color: #333;
        }
        
        .qrcode-section {
            text-align: center;
            margin-top: 15px;
            padding-top: 15px;
            border-top: 1px dashed #ddd;
        }
        
        .qrcode-btn {
            background: #28a745;
            color: white;
            padding: 8px 20px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }
        
        .modal {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
            z-index: 1000;
            align-items: center;
            justify-content: center;
        }
        
        .modal.active {
            display: flex;
        }
        
        .modal-content {
            background: white;
            padding: 30px;
            border-radius: 10px;
            max-width: 400px;
            width: 90%;
            text-align: center;
        }
        
        .qrcode-image {
            width: 250px;
            height: 250px;
            margin: 20px auto;
            border: 1px solid #ddd;
        }
        
        .close-modal {
            margin-top: 15px;
            background: #6c757d;
            color: white;
            padding: 10px 30px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }
        
        .alert {
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
        
        .alert-success {
            background: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
        }
        
        .alert-error {
            background: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        
        @media (max-width: 768px) {
            .container { padding: 10px; }
            .form-card, .appointment-list { padding: 20px; }
        }
    </style>
</head>
<body>
    <%@ include file="WEB-INF/include/layout.jsp" %>
    
    <div class="container">
        <div class="header">
            <h1>👥 访客预约</h1>
            <p>请填写访客信息并提交预约申请</p>
        </div>
        
        <div id="messageArea"></div>
        
        <div class="form-card">
            <h2 style="margin-bottom: 20px; color: #333;">新建预约</h2>
            <form id="visitorForm">
                <div class="form-group">
                    <label for="visitorName">访客姓名 *</label>
                    <input type="text" id="visitorName" name="visitorName" required placeholder="请输入访客姓名">
                </div>
                
                <div class="form-group">
                    <label for="visitorIdCard">访客身份证号 *</label>
                    <input type="text" id="visitorIdCard" name="visitorIdCard" required 
                           pattern="\d{17}[\dXx]" placeholder="请输入18位身份证号" maxlength="18">
                </div>
                
                <div class="form-group">
                    <label for="visitorPhone">访客电话</label>
                    <input type="tel" id="visitorPhone" name="visitorPhone" 
                           pattern="1\d{10}" placeholder="请输入手机号" maxlength="11">
                </div>
                
                <div class="form-group">
                    <label for="visitStartTime">到访开始时间 *</label>
                    <input type="datetime-local" id="visitStartTime" name="visitStartTime" required>
                </div>
                
                <div class="form-group">
                    <label for="visitEndTime">到访结束时间 *</label>
                    <input type="datetime-local" id="visitEndTime" name="visitEndTime" required>
                </div>
                
                <button type="submit" class="btn btn-primary">提交预约申请</button>
            </form>
        </div>
        
        <div class="appointment-list">
            <h2 style="margin-bottom: 20px; color: #333;">我的预约记录</h2>
            <div id="appointmentList">
                <p style="text-align: center; color: #999; padding: 40px;">加载中...</p>
            </div>
        </div>
    </div>
    
    <!-- 二维码弹窗 -->
    <div id="qrcodeModal" class="modal">
        <div class="modal-content">
            <h3>访客二维码</h3>
            <div id="qrcodeImage" class="qrcode-image"></div>
            <p style="color: #666; margin-top: 10px;">请访客出示此二维码给门禁系统扫描</p>
            <button class="close-modal" onclick="closeModal()">关闭</button>
        </div>
    </div>
    
    <script>
        const API_BASE = '<%= request.getContextPath() %>/api';
        
        // 设置默认时间（当前时间后1小时）
        window.addEventListener('DOMContentLoaded', () => {
            const now = new Date();
            const oneHourLater = new Date(now.getTime() + 60 * 60 * 1000);
            
            document.getElementById('visitStartTime').value = formatDateTimeLocal(oneHourLater);
            document.getElementById('visitEndTime').value = formatDateTimeLocal(
                new Date(oneHourLater.getTime() + 2 * 60 * 60 * 1000)
            );
            
            loadAppointments();
        });
        
        // 表单提交
        document.getElementById('visitorForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            
            // 获取日期时间值
            const startTimeValue = document.getElementById('visitStartTime').value;
            const endTimeValue = document.getElementById('visitEndTime').value;
            
            console.log('[DEBUG] 开始时间原始值:', startTimeValue);
            console.log('[DEBUG] 结束时间原始值:', endTimeValue);
            
            // 验证日期格式
            if (!startTimeValue || !endTimeValue) {
                showMessage('请选择到访时间', 'error');
                return;
            }
            
            // 将 datetime-local 格式转换为 Date 对象
            const startDate = new Date(startTimeValue);
            const endDate = new Date(endTimeValue);
            
            console.log('[DEBUG] 开始时间Date对象:', startDate);
            console.log('[DEBUG] 结束时间Date对象:', endDate);
            
            // 验证Date对象是否有效
            if (isNaN(startDate.getTime()) || isNaN(endDate.getTime())) {
                showMessage('日期格式错误，请重新选择时间', 'error');
                return;
            }
            
            // 转换为后端需要的格式: "yyyy-MM-dd HH:mm:ss"
            const formData = {
                visitorName: document.getElementById('visitorName').value,
                visitorIdCard: document.getElementById('visitorIdCard').value,
                visitorPhone: document.getElementById('visitorPhone').value,
                visitStartTime: formatDateTime(startDate),
                visitEndTime: formatDateTime(endDate)
            };
            
            console.log('[DEBUG] 发送到后端的表单数据:', formData);
            
            try {
                const response = await fetch(API_BASE + '/visitor/apply', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    credentials: 'include',
                    body: JSON.stringify(formData)
                });
                
                const result = await response.json();
                
                if (result.success || result.code === 200) {
                    showMessage('预约申请提交成功！', 'success');
                    document.getElementById('visitorForm').reset();
                    loadAppointments();
                } else {
                    showMessage(result.message || '提交失败', 'error');
                }
            } catch (error) {
                console.error('提交失败:', error);
                showMessage('网络错误，请稍后重试', 'error');
            }
        });
        
        // 加载预约列表
        async function loadAppointments() {
            try {
                const response = await fetch(API_BASE + '/visitor/my', {
                    credentials: 'include'
                });
                
                const result = await response.json();
                
                if ((result.success || result.code === 200) && result.data) {
                    renderAppointmentList(result.data);
                } else {
                    document.getElementById('appointmentList').innerHTML = 
                        '<p style="text-align: center; color: #999;">暂无预约记录</p>';
                }
            } catch (error) {
                console.error('加载失败:', error);
                document.getElementById('appointmentList').innerHTML = 
                    '<p style="text-align: center; color: red;">加载失败</p>';
            }
        }
        
        // 渲染预约列表
        function renderAppointmentList(appointments) {
            if (appointments.length === 0) {
                document.getElementById('appointmentList').innerHTML = 
                    '<p style="text-align: center; color: #999;">暂无预约记录</p>';
                return;
            }
            
            var html = '';
            appointments.forEach(function(appt) {
                var badgeClass = getBadgeClass(appt.status);
                var statusName = appt.statusName || appt.status;
                
                html += '<div class="appointment-item">';
                html += '  <div class="appointment-header">';
                html += '    <span class="visitor-name">' + escapeHtml(appt.visitorName) + '</span>';
                html += '    <span class="badge ' + badgeClass + '">' + escapeHtml(statusName) + '</span>';
                html += '  </div>';
                html += '  <div class="appointment-info">';
                html += '    <div class="info-row">';
                html += '      <span class="info-label">身份证号：</span>';
                html += '      <span class="info-value">' + escapeHtml(maskIdCard(appt.visitorIdCard)) + '</span>';
                html += '    </div>';
                html += '    <div class="info-row">';
                html += '      <span class="info-label">到访时间：</span>';
                html += '      <span class="info-value">' + escapeHtml(formatDisplayTime(appt.visitStartTime)) + ' 至 ' + escapeHtml(formatDisplayTime(appt.visitEndTime)) + '</span>';
                html += '    </div>';
                html += '    <div class="info-row">';
                html += '      <span class="info-label">申请时间：</span>';
                html += '      <span class="info-value">' + escapeHtml(appt.createTime) + '</span>';
                html += '    </div>';
                
                // 审批备注（如果有）
                if (appt.approvalRemark) {
                    html += '    <div class="info-row">';
                    html += '      <span class="info-label">审批备注：</span>';
                    html += '      <span class="info-value">' + escapeHtml(appt.approvalRemark) + '</span>';
                    html += '    </div>';
                }
                
                html += '  </div>';
                
                // 二维码按钮（只有已批准的预约）
                if (appt.status === 'APPROVED' && appt.qrcodeToken) {
                    html += '  <div class="qrcode-section">';
                    html += '    <button class="qrcode-btn" onclick="showQrcode(\'' + escapeHtml(appt.qrcodeToken) + '\')">查看二维码</button>';
                    html += '  </div>';
                }
                
                html += '</div>';
            });
            
            document.getElementById('appointmentList').innerHTML = html;
        }
        
        // 显示二维码
        function showQrcode(token) {
            // 使用QRCode.js生成二维码（这里简化处理，实际应使用QR库）
            var qrcodeDiv = document.getElementById('qrcodeImage');
            qrcodeDiv.innerHTML = '<div style="padding: 50px; font-size: 14px; word-break: break-all;">' + escapeHtml(token) + '</div>';
            document.getElementById('qrcodeModal').classList.add('active');
        }
        
        // 关闭弹窗
        function closeModal() {
            document.getElementById('qrcodeModal').classList.remove('active');
        }
        
        // 显示消息
        function showMessage(message, type) {
            var messageArea = document.getElementById('messageArea');
            messageArea.innerHTML = '<div class="alert alert-' + type + '">' + escapeHtml(message) + '</div>';
            setTimeout(function() {
                messageArea.innerHTML = '';
            }, 3000);
        }
        
        // 辅助函数
        function escapeHtml(text) {
            if (!text) return '';
            var div = document.createElement('div');
            div.appendChild(document.createTextNode(text));
            return div.innerHTML;
        }
        
        function formatDateTimeLocal(date) {
            var year = date.getFullYear();
            var month = String(date.getMonth() + 1).padStart(2, '0');
            var day = String(date.getDate()).padStart(2, '0');
            var hours = String(date.getHours()).padStart(2, '0');
            var minutes = String(date.getMinutes()).padStart(2, '0');
            return year + '-' + month + '-' + day + 'T' + hours + ':' + minutes;
        }
        
        function formatDateTime(date) {
            var year = date.getFullYear();
            var month = String(date.getMonth() + 1).padStart(2, '0');
            var day = String(date.getDate()).padStart(2, '0');
            var hours = String(date.getHours()).padStart(2, '0');
            var minutes = String(date.getMinutes()).padStart(2, '0');
            var seconds = String(date.getSeconds()).padStart(2, '0');
            return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes + ':' + seconds;
        }
        
        function formatDisplayTime(timeStr) {
            if (!timeStr) return '-';
            return timeStr.replace('T', ' ').substring(0, 16);
        }
        
        function maskIdCard(idCard) {
            if (!idCard || idCard.length < 8) return '***';
            return idCard.substring(0, 6) + '********' + idCard.substring(idCard.length - 4);
        }
        
        function getBadgeClass(status) {
            var map = {
                'PENDING': 'badge-pending',
                'APPROVED': 'badge-approved',
                'REJECTED': 'badge-rejected',
                'EXPIRED': 'badge-expired',
                'USED': 'badge-used'
            };
            return map[status] || 'badge-pending';
        }
    </script>
</body>
</html>
