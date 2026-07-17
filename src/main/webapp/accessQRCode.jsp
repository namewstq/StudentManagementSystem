<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>门禁二维码 - 智慧公寓</title>
    <!-- 引入 QRCode.js 库 -->
    <script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f5f5; }
        .container { max-width: 600px; margin: 30px auto; padding: 0 20px; }
        .qrcode-card {
            background: white;
            border-radius: 15px;
            padding: 40px;
            text-align: center;
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }
        .qrcode-title {
            font-size: 24px;
            color: #333;
            margin-bottom: 10px;
        }
        .dormitory-info {
            font-size: 18px;
            color: #667eea;
            margin-bottom: 30px;
            font-weight: bold;
        }
        .qrcode-display {
            width: 250px;
            height: 250px;
            margin: 0 auto 30px;
            background: white;
            border: 2px solid #667eea;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            position: relative;
            padding: 10px;
        }
        #qrcode {
            width: 100%;
            height: 100%;
        }
        #qrcode img {
            width: 100%;
            height: 100%;
        }
        .countdown {
            font-size: 48px;
            color: #667eea;
            font-weight: bold;
            margin-bottom: 10px;
        }
        .countdown-label {
            color: #999;
            margin-bottom: 30px;
        }
        .btn-refresh {
            padding: 12px 30px;
            background: #667eea;
            color: white;
            border: none;
            border-radius: 5px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.3s;
        }
        .btn-refresh:hover {
            background: #5568d3;
        }
        .btn-refresh:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        .tips {
            margin-top: 30px;
            padding: 20px;
            background: #f9f9f9;
            border-radius: 10px;
            text-align: left;
        }
        .tips h3 {
            color: #333;
            margin-bottom: 10px;
            font-size: 16px;
        }
        .tips ul {
            color: #666;
            padding-left: 20px;
        }
        .tips li {
            margin-bottom: 8px;
            line-height: 1.6;
        }
        .error-message {
            background: #fff3cd;
            color: #856404;
            padding: 15px;
            border-radius: 5px;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
<%@ include file="/WEB-INF/include/layout.jsp" %>

    <div class="qrcode-card">
        <h1 class="qrcode-title">🚪 门禁二维码</h1>
        
        <c:if test="${not empty error}">
            <div class="error-message">${error}</div>
        </c:if>
        
        <c:if test="${empty error}">
            <div class="dormitory-info">${dormitoryNo}</div>
            
            <div class="qrcode-display">
                <div id="qrcode"></div>
            </div>
            
            <div class="countdown" id="countdown">${expireSeconds}</div>
            <div class="countdown-label">秒后过期</div>
            
            <button class="btn-refresh" id="refreshBtn" onclick="refreshQRCode()">
                🔄 刷新二维码
            </button>
            
            <div class="tips">
                <h3>💡 使用说明：</h3>
                <ul>
                    <li>请将此二维码出示给门禁扫描设备</li>
                    <li>二维码有效期为5分钟，过期后请刷新</li>
                    <li>请妥善保管，不要泄露给他人</li>
                    <li>如遇到问题，请联系宿舍管理员</li>
                </ul>
            </div>
        </c:if>
    </div>
</div>

<script>
var expireSeconds = ${empty expireSeconds ? 300 : expireSeconds};
var countdown = expireSeconds;
var qrCodeContent = '${qrCode}';

// 生成真实二维码
window.onload = function() {
    if (qrCodeContent && qrCodeContent !== 'null') {
        new QRCode(document.getElementById("qrcode"), {
            text: qrCodeContent,
            width: 230,
            height: 230,
            colorDark : "#000000",
            colorLight : "#ffffff",
            correctLevel : QRCode.CorrectLevel.H
        });
    }
};

var timer = setInterval(function() {
    countdown--;
    document.getElementById('countdown').textContent = countdown;
    
    if (countdown <= 0) {
        clearInterval(timer);
        document.getElementById('countdown').textContent = '已过期';
        document.getElementById('countdown').style.color = '#dc3545';
        document.getElementById('refreshBtn').disabled = false;
        alert('二维码已过期，请点击刷新按钮重新生成');
    }
    
    // 最后30秒变红提醒
    if (countdown <= 30 && countdown > 0) {
        document.getElementById('countdown').style.color = '#ff6b6b';
    }
}, 1000);

function refreshQRCode() {
    window.location.reload();
}
</script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
