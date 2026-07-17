# 门禁二维码功能改进

## 改进内容

将门禁二维码从纯文本显示改为真实的二维码图片显示。

## 技术实现

### 1. 引入QRCode.js库
使用CDN引入QRCode.js库，这是一个轻量级的JavaScript二维码生成库。

```html
<script src="https://cdn.jsdelivr.net/npm/qrcodejs@1.0.0/qrcode.min.js"></script>
```

### 2. 修改页面布局
- 移除了原来的文本显示区域
- 添加了`<div id="qrcode">`容器用于显示二维码图片
- 优化了样式，使二维码显示更美观

### 3. JavaScript生成二维码
在页面加载时，使用QRCode.js库根据后端传来的Base64编码数据生成真实的二维码图片：

```javascript
window.onload = function() {
    if (qrCodeContent && qrCodeContent !== 'null') {
        new QRCode(document.getElementById("qrcode"), {
            text: qrCodeContent,      // 二维码内容（Base64编码的JSON）
            width: 230,               // 二维码宽度
            height: 230,              // 二维码高度
            colorDark : "#000000",    // 二维码颜色（黑色）
            colorLight : "#ffffff",   // 背景颜色（白色）
            correctLevel : QRCode.CorrectLevel.H  // 纠错级别（高）
        });
    }
};
```

## 功能特点

### ✅ 真实二维码
- 显示标准的QR Code二维码图片
- 可以使用手机或扫码设备扫描
- 支持高纠错级别（H级），即使部分损坏也能识别

### ✅ 自动刷新
- 二维码有效期5分钟
- 倒计时显示剩余时间
- 最后30秒变红提醒
- 过期后自动提示刷新

### ✅ 安全性
- 二维码内容包含：用户ID、用户名、宿舍号、时间戳
- Base64编码，防止直接读取
- 服务端验证时间戳，防止重放攻击
- 每次刷新生成新的二维码

## 使用方法

1. **学生登录系统**
2. **点击"门禁二维码"菜单**
3. **显示真实的二维码图片**
4. **将二维码出示给门禁扫描设备**
5. **扫描成功后即可开门**

## 测试步骤

1. 以學生身份登录（例如：用户名 20210001，密码 student123）
2. 访问门禁二维码页面
3. 检查是否显示真实的二维码图片（不是文本）
4. 使用手机微信或其他扫码工具扫描二维码
5. 应该能扫描出Base64编码的内容

## 注意事项

1. **需要网络连接**：首次加载需要从CDN下载QRCode.js库
2. **浏览器兼容性**：支持现代浏览器（Chrome、Firefox、Edge、Safari等）
3. **二维码大小**：固定为230x230像素，适合大多数扫码设备
4. **刷新机制**：建议每3-4分钟刷新一次，避免过期

## 离线部署方案

如果需要离线部署，可以：

1. 下载QRCode.js库文件
2. 放到项目的`webapp/js/`目录
3. 修改引用路径：
   ```html
   <script src="<%= request.getContextPath() %>/js/qrcode.min.js"></script>
   ```

下载地址：https://github.com/davidshimjs/qrcodejs

## 未来优化建议

1. 添加二维码刷新动画
2. 支持自定义二维码颜色主题
3. 添加扫码成功音效提示
4. 支持离线模式（缓存二维码库）
5. 添加二维码历史记录
