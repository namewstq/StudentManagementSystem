// 页面卸载时发送请求通知服务器用户离开
window.addEventListener('beforeunload', function(e) {
    // 创建一个异步请求通知服务器
    var xhr = new XMLHttpRequest();
    xhr.open('POST', '/logout', false); // 使用同步请求确保发送成功
    xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');
    try {
        xhr.send();
    } catch (e) {
        // 忽略错误
    }
});

// 为退出链接添加特殊处理
document.addEventListener('DOMContentLoaded', function() {
    var logoutLinks = document.querySelectorAll('a[href="/logout"]');
    logoutLinks.forEach(function(link) {
        link.addEventListener('click', function(event) {
            event.preventDefault(); // 阻止默认跳转行为
            
            // 发送退出请求
            var xhr = new XMLHttpRequest();
            xhr.open('POST', '/logout', false); // 使用同步请求
            xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');
            try {
                xhr.send();
            } catch (e) {
                // 忽略错误
            }
            
            // 跳转到登录页面
            window.location.href = 'login.jsp';
        });
    });
});