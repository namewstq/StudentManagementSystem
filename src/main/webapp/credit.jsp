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
    <title>信用积分 - 智慧公寓系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: #f5f7fa; }
        
        .container { max-width: 800px; margin: 0 auto; padding: 20px; }
        
        .header {
            background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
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
        
        .score-card {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            text-align: center;
            margin-bottom: 20px;
        }
        
        .score-value {
            font-size: 72px;
            font-weight: bold;
            margin: 20px 0;
        }
        
        .score-value.excellent { color: #10b981; }
        .score-value.good { color: #3b82f6; }
        .score-value.poor { color: #ef4444; }
        
        .score-level {
            font-size: 24px;
            color: #666;
            margin-bottom: 10px;
        }
        
        .score-status {
            font-size: 16px;
            padding: 8px 16px;
            border-radius: 20px;
            display: inline-block;
        }
        
        .status-normal { background: #d4edda; color: #155724; }
        .status-limited { background: #f8d7da; color: #721c24; }
        
        .info-card {
            background: white;
            padding: 25px;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        
        .info-card h2 {
            color: #333;
            margin-bottom: 20px;
            padding-bottom: 10px;
            border-bottom: 2px solid #fa709a;
        }
        
        .rules-table {
            width: 100%;
            border-collapse: collapse;
        }
        
        .rules-table th, .rules-table td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #eee;
        }
        
        .rules-table th {
            background: #f8f9fa;
            color: #666;
            font-weight: 600;
        }
        
        .points-positive { color: #10b981; font-weight: bold; }
        .points-negative { color: #ef4444; font-weight: bold; }
        
        .loading { text-align: center; padding: 40px; color: #666; }
        .error { background: #f8d7da; color: #721c24; padding: 15px; border-radius: 5px; margin-bottom: 20px; }
    </style>
</head>
<body>
    <%@ include file="/WEB-INF/include/layout.jsp" %>
    
        <div class="score-card">
            <div class="score-level">当前信用等级</div>
            <div class="score-value" id="scoreValue">-</div>
            <div class="score-level" id="scoreLevel">-</div>
            <div class="score-status" id="scoreStatus">-</div>
        </div>
        
        <div class="info-card">
            <h2>📋 积分规则说明</h2>
            <table class="rules-table">
                <thead>
                    <tr>
                        <th>行为类型</th>
                        <th>分值变动</th>
                        <th>说明</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>新生入住初始积分</td>
                        <td class="points-positive">+100</td>
                        <td>每位新生入学时自动获得</td>
                    </tr>
                    <tr>
                        <td>首次违章使用大功率电器</td>
                        <td class="points-negative">-5</td>
                        <td>检测到违章电器使用</td>
                    </tr>
                    <tr>
                        <td>卫生整改复核通过</td>
                        <td class="points-positive">+3</td>
                        <td>宿舍卫生检查合格</td>
                    </tr>
                    <tr>
                        <td>连续三月按时缴费</td>
                        <td class="points-positive">+5</td>
                        <td>水电费无逾期记录</td>
                    </tr>
                    <tr>
                        <td>公共设施预约爽约</td>
                        <td class="points-negative">-5</td>
                        <td>预约后未使用且未取消</td>
                    </tr>
                    <tr>
                        <td>冒领他人失物</td>
                        <td class="points-negative">-10</td>
                        <td>严重违规行为</td>
                    </tr>
                    <tr>
                        <td>报修完成后好评</td>
                        <td class="points-positive">+2</td>
                        <td>对维修服务给予5星评价</td>
                    </tr>
                </tbody>
            </table>
        </div>
        
        <div class="info-card">
            <h2>💡 信用等级说明</h2>
            <table class="rules-table">
                <thead>
                    <tr>
                        <th>等级</th>
                        <th>分数范围</th>
                        <th>权限状态</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td><strong>优秀</strong></td>
                        <td>90-100分</td>
                        <td>✅ 全部权限正常</td>
                    </tr>
                    <tr>
                        <td><strong>良好</strong></td>
                        <td>70-89分</td>
                        <td>✅ 全部权限正常</td>
                    </tr>
                    <tr>
                        <td><strong>一般</strong></td>
                        <td>60-69分</td>
                        <td>⚠️ 部分功能受限</td>
                    </tr>
                    <tr>
                        <td><strong>较差</strong></td>
                        <td>0-59分</td>
                        <td>❌ 门禁、预约等功能受限</td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>

    <script>
        const API_BASE = '<%= request.getContextPath() %>/api';
        const currentUserId = <%= currentUser.getId() %>;
        
        // 加载信用积分
        async function loadCreditScore() {
            try {
                const response = await fetch(`${API_BASE}/credit/${currentUserId}`);
                const result = await response.json();
                
                if (result.success) {
                    renderCreditScore(result.data);
                } else {
                    // 如果没有信用记录，显示默认值
                    renderCreditScore({ score: 100, level: '优秀', limitStatus: 0 });
                }
            } catch (error) {
                console.error('Error:', error);
                // 显示默认值
                renderCreditScore({ score: 100, level: '优秀', limitStatus: 0 });
            }
        }
        
        // 渲染信用积分
        function renderCreditScore(data) {
            const scoreValue = document.getElementById('scoreValue');
            const scoreLevel = document.getElementById('scoreLevel');
            const scoreStatus = document.getElementById('scoreStatus');
            
            scoreValue.textContent = data.score;
            scoreLevel.textContent = data.level;
            
            // 设置颜色类
            scoreValue.className = 'score-value';
            if (data.score >= 90) {
                scoreValue.classList.add('excellent');
            } else if (data.score >= 70) {
                scoreValue.classList.add('good');
            } else {
                scoreValue.classList.add('poor');
            }
            
            // 设置状态
            if (data.limitStatus === 0) {
                scoreStatus.textContent = '✅ 全部权限正常';
                scoreStatus.className = 'score-status status-normal';
            } else {
                scoreStatus.textContent = '❌ 部分权限受限';
                scoreStatus.className = 'score-status status-limited';
            }
        }
        
        // 页面加载时初始化
        window.addEventListener('DOMContentLoaded', loadCreditScore);
    </script>
    </div> <!-- 关闭 layout.jsp 中的主内容区 -->
</body>
</html>
