<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>私聊房间 - ${targetUsername}</title>
    <link rel="stylesheet" href="./css/style.css">
    <style>
        /* Private chat specific styles */
        .chat-container { display: flex; gap: 20px; }
        .chat-box {
            border: 1px solid #ccc;
            padding: 10px;
            width: 600px;
            height: 400px;
            overflow: auto;
        }
        /* ... 其他样式可以从 chat.jsp 中复制过来，例如 message-content, message-item ... */
        .message-content {
            white-space: pre-wrap;
            word-wrap: break-word;
            word-break: break-word;
            display: block;
            line-height: 1.5;
            margin-top: 3px;
        }

        .message-item {
            margin-bottom: 5px;
            padding: 5px;
            border-radius: 5px;
        }
    </style>
</head>
<body>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.Date" %>

<%-- 检查用户登录状态 --%>
<c:if test="${empty sessionScope.username}">
    <c:redirect url="index.jsp" />
</c:if>

<c:set var="username" value="${sessionScope.username}" />
<c:set var="targetUsername" value="${requestScope.targetUsername}" />
<c:set var="roomId" value="${requestScope.roomId}" />

<h2>与 <c:out value="${targetUsername}" /> 的私聊</h2>
<p><a href="${pageContext.request.contextPath}/chat">返回公共聊天室</a></p>

<form action="${pageContext.request.contextPath}/privatechat" method="post">
    <textarea id="message-input" name="message" placeholder="输入私聊消息..." rows="4" cols="50"></textarea>
    <br>
    <input type="hidden" name="roomId" value="${roomId}">
    <input type="hidden" name="targetUsername" value="${targetUsername}">
    <input type="submit" value="发送私聊">
</form>

<hr>
<div class="chat-container">
    <div class="chat-box">
        <h3>私聊记录：</h3>
    </div>
</div>

<script>
    function formatTimestamp(ts) {
        const date = new Date(ts);
        return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    }

    async function updatePrivateChat() {
        const box = document.querySelector(".chat-box");
        const currentUserName = "${username}";
        const roomId = "${roomId}";

        try {
            // 向新的私聊更新接口请求数据
            const res = await fetch("${pageContext.request.contextPath}/privateChatUpdate?roomId=" + roomId);
            if (!res.ok) return;
            const data = await res.json();

            // 更新聊天记录
            box.innerHTML = "<h3>私聊记录： (与 ${targetUsername}) </h3>";
            data.msgs.forEach(m => {
                const div = document.createElement("div");
                div.className = "message-item";

                const b = document.createElement("b");
                const timeString = formatTimestamp(m.ts);

                let userDisplay = m.user;

                // 突出显示“我”发送的消息
                if (m.user === currentUserName) {
                    userDisplay = "我";
                    div.style.backgroundColor = "#ccffcc"; // 绿色背景 (发送方)
                } else {
                    div.style.backgroundColor = "#fffacd"; // 黄色背景 (接收方)
                }

                b.textContent = userDisplay + "（" + timeString + "）：";

                const span = document.createElement("span");
                span.className = "message-content";
                span.textContent = " " + m.msg;

                div.appendChild(b);
                div.appendChild(span);
                box.appendChild(div);
            });
            box.scrollTop = box.scrollHeight;

        } catch (e) {
            console.error(e);
        }
    }

    setInterval(updatePrivateChat, 3000);
    updatePrivateChat();
</script>

</body>
</html>
