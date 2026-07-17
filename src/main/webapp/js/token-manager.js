/**
 * Token管理工具类
 * 负责Access Token和Refresh Token的存储、刷新和管理
 */
const TokenManager = (function() {
    // 动态获取上下文路径（兼容不同部署路径）
    const CONTEXT_PATH = window.location.pathname.match(/^\/[^\/]+(?=\/|$)/)?.[0] || '';
    
    const ACCESS_TOKEN_KEY = 'accessToken';
    const REFRESH_TOKEN_KEY = 'refreshToken';
    const TOKEN_EXPIRY_KEY = 'tokenExpiry';
    
    // Access Token有效期（毫秒），默认2小时
    const ACCESS_TOKEN_DURATION = 2 * 60 * 60 * 1000;
    
    // Refresh Token提前刷新的时间（毫秒），默认5分钟
    const REFRESH_BEFORE_EXPIRY = 5 * 60 * 1000;
    
    let refreshTimer = null;
    
    /**
     * 保存Token
     */
    function saveTokens(accessToken, refreshToken) {
        localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
        localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
        
        // 计算过期时间
        const expiryTime = Date.now() + ACCESS_TOKEN_DURATION;
        localStorage.setItem(TOKEN_EXPIRY_KEY, expiryTime.toString());
        
        // 启动自动刷新定时器
        startAutoRefresh();
    }
    
    /**
     * 获取Access Token
     */
    function getAccessToken() {
        return localStorage.getItem(ACCESS_TOKEN_KEY);
    }
    
    /**
     * 获取Refresh Token
     */
    function getRefreshToken() {
        return localStorage.getItem(REFRESH_TOKEN_KEY);
    }
    
    /**
     * 检查Token是否即将过期
     */
    function isTokenExpiringSoon() {
        const expiryTime = localStorage.getItem(TOKEN_EXPIRY_KEY);
        if (!expiryTime) return true;
        
        const now = Date.now();
        const expiry = parseInt(expiryTime);
        
        // 如果距离过期时间不足5分钟，认为即将过期
        return (expiry - now) < REFRESH_BEFORE_EXPIRY;
    }
    
    /**
     * 清除Token
     */
    function clearTokens() {
        localStorage.removeItem(ACCESS_TOKEN_KEY);
        localStorage.removeItem(REFRESH_TOKEN_KEY);
        localStorage.removeItem(TOKEN_EXPIRY_KEY);
        
        // 停止自动刷新定时器
        stopAutoRefresh();
    }
    
    /**
     * 刷新Token
     */
    async function refreshToken() {
        const refreshToken = getRefreshToken();
        
        if (!refreshToken) {
            console.error('没有Refresh Token，请重新登录');
            redirectToLogin();
            return false;
        }
        
        try {
            const response = await fetch(CONTEXT_PATH + '/api/auth/refresh', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    refreshToken: refreshToken
                })
            });
            
            const result = await response.json();
            
            if (result.code === 200 && result.data) {
                // 保存新的Token
                saveTokens(result.data.accessToken, result.data.refreshToken);
                console.log('Token刷新成功');
                return true;
            } else {
                console.error('Token刷新失败:', result.message);
                clearTokens();
                redirectToLogin();
                return false;
            }
        } catch (error) {
            console.error('Token刷新请求失败:', error);
            return false;
        }
    }
    
    /**
     * 启动自动刷新定时器
     */
    function startAutoRefresh() {
        // 先停止现有的定时器
        stopAutoRefresh();
        
        // 计算下次刷新的时间
        const expiryTime = localStorage.getItem(TOKEN_EXPIRY_KEY);
        if (!expiryTime) return;
        
        const now = Date.now();
        const expiry = parseInt(expiryTime);
        const timeUntilRefresh = expiry - now - REFRESH_BEFORE_EXPIRY;
        
        if (timeUntilRefresh > 0) {
            console.log(`将在 ${Math.floor(timeUntilRefresh / 1000)} 秒后自动刷新Token`);
            refreshTimer = setTimeout(() => {
                refreshToken().then(success => {
                    if (success) {
                        // 刷新成功后继续设置下一次刷新
                        startAutoRefresh();
                    }
                });
            }, timeUntilRefresh);
        }
    }
    
    /**
     * 停止自动刷新定时器
     */
    function stopAutoRefresh() {
        if (refreshTimer) {
            clearTimeout(refreshTimer);
            refreshTimer = null;
        }
    }
    
    /**
     * 跳转到登录页
     */
    function redirectToLogin() {
        window.location.href = CONTEXT_PATH + '/login.jsp';
    }
    
    /**
     * 初始化Token管理器
     */
    function init() {
        // 页面加载时检查是否有Token
        const accessToken = getAccessToken();
        const refreshToken = getRefreshToken();
        
        if (accessToken && refreshToken) {
            // 检查Token是否即将过期
            if (isTokenExpiringSoon()) {
                // 立即刷新
                refreshToken().then(success => {
                    if (success) {
                        startAutoRefresh();
                    }
                });
            } else {
                // 启动自动刷新
                startAutoRefresh();
            }
        }
    }
    
    /**
     * 为fetch请求添加Authorization头
     */
    function addAuthHeader(headers = {}) {
        const token = getAccessToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        return headers;
    }
    
    /**
     * 带认证的fetch请求（自动处理Token刷新）
     */
    async function authenticatedFetch(url, options = {}) {
        // 添加Authorization头
        options.headers = addAuthHeader(options.headers || {});
        
        let response = await fetch(url, options);
        
        // 如果返回401，尝试刷新Token后重试
        if (response.status === 401) {
            const refreshed = await refreshToken();
            if (refreshed) {
                // 使用新Token重试请求
                options.headers = addAuthHeader(options.headers || {});
                response = await fetch(url, options);
            }
        }
        
        return response;
    }
    
    // 公开API
    return {
        init: init,
        saveTokens: saveTokens,
        getAccessToken: getAccessToken,
        getRefreshToken: getRefreshToken,
        clearTokens: clearTokens,
        refreshToken: refreshToken,
        addAuthHeader: addAuthHeader,
        authenticatedFetch: authenticatedFetch,
        isTokenExpiringSoon: isTokenExpiringSoon
    };
})();

// 页面加载完成后初始化Token管理器
document.addEventListener('DOMContentLoaded', function() {
    TokenManager.init();
});
