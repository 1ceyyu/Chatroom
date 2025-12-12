<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>聊天室</title>
    <link rel="stylesheet" href="./css/style.css">
</head>
<body>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>--%>
<%--<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>--%>
<%@ page import="java.util.Date" %>

<c:set var="username" value="${sessionScope.username}" />

<h2>欢迎你，<c:out value="${username}" /></h2>

<form action="${pageContext.request.contextPath}/chat" method="post" onsubmit="isSubmitting = true;">
    <textarea id="message-input" name="message" placeholder="输入消息..." rows="4" cols="50"></textarea>
    <br>
    <input type="submit" value="发送">
</form>

<hr>
<div class="chat-container">
    <div class="chat-box">
        <h3>聊天记录：</h3>
    </div>

    <div class="user-list">
        <h3>在线用户：</h3>
    </div>
</div>

<form action="${pageContext.request.contextPath}/logout" method="post" onsubmit="isSubmitting = true;">
    <input type="submit" value="退出聊天室">
</form>


<script>
    let isSubmitting = false;
    window.addEventListener("beforeunload", function() {
        if (!isSubmitting) {
            navigator.sendBeacon("${pageContext.request.contextPath}/logout");
        }
    });
</script>

<script>
    function formatTimestamp(ts) {
        const date = new Date(ts);
        // 使用 toLocaleTimeString 获取 HH:MM:SS 格式
        return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    }

    function setRecipient(username) {
        if (username === "${username}") {
            alert("不能给自己发送私聊！");
            return;
        }
        isSubmitting = true;
        window.location.href = "${pageContext.request.contextPath}/privatechat?target=" + username;
    }


    async function updateChat() {
        const box = document.querySelector(".chat-box");
        const userList = document.querySelector(".user-list");
        const currentUserName = "${username}";

        try {
            const res = await fetch("${pageContext.request.contextPath}/chatUpdate");
            if (!res.ok) {
                console.error("Failed to fetch chat update:", res.status);
                return;
            }
            const data = await res.json();

            // 确保 data.msgs 是一个数组
            if (!Array.isArray(data.msgs)) {
                console.error("Received data.msgs is not an array:", data);
                return;
            }

            // 更新聊天记录
            box.innerHTML = "<h3>聊天记录：</h3>";
            data.msgs.forEach(m => {
                // 鲁棒性检查：确保 m 和 m.user 存在
                if (!m || !m.user || !m.msg) {
                    console.warn("Skipping incomplete message:", m);
                    return; // 跳过不完整的消息
                }

                const div = document.createElement("div");
                div.className = "message-item";

                // 使用一个安全的默认值，以防 m.ts 丢失
                const timeString = formatTimestamp(m.ts || Date.now());
                const isSystemMessage = m.type === "system" || m.user === "System";
                if (isSystemMessage) {
                    div.style.textAlign = "center";
                    div.style.color = "#0066cc";
                    div.style.fontWeight = "bold";
                    div.style.fontStyle = "italic";
                    div.style.margin = "10px 0";
                    div.style.padding = "5px";
                    div.style.backgroundColor = "#e6f3ff";
                    div.style.borderLeft = "3px solid #0066cc";
                    div.style.borderRadius = "0 5px 5px 0";
                    const systemText = document.createElement("span");
                    systemText.innerHTML = "📢 " + m.msg;
                    div.appendChild(systemText);
                } else {
                    let pmMarker = "";
                    // m.recipient 存在时才进行私聊判断
                    if (m.recipient && m.recipient === currentUserName) {
                        pmMarker = " (私聊给你) ";
                        div.style.color = "darkred";
                    }

                    const b = document.createElement("b");
                    b.textContent = m.user + pmMarker + "（" + timeString + "）：";
                    b.style.cursor = "pointer";
                    b.onclick = () => setRecipient(m.user);

                    const span = document.createElement("span");
                    span.className = "message-content";
                    span.textContent = " " + m.msg;

                    div.appendChild(b);
                    div.appendChild(span);
                }
                box.appendChild(div);
            });
            box.scrollTop = box.scrollHeight;

            // 更新在线用户列表 (这部分代码是健壮的，保持不变)
            userList.innerHTML = "<h3>在线用户：</h3>";
            // 确保 data.online 是一个数组
            if (Array.isArray(data.online)) {
                data.online.forEach(u => {
                    if (u === "System") return;//不显示系统用户
                    const p = document.createElement("p");
                    const userSpan = document.createElement("span");
                    userSpan.textContent = "🟢 " + u;
                    userSpan.style.cursor = "pointer";
                    userSpan.onclick = () => setRecipient(u);
                    p.appendChild(userSpan);
                    userList.appendChild(p);
                });
            }
        } catch (e) {
            console.error("Fatal error during chat update:", e);
        }
    }

    setInterval(updateChat, 3000);
    updateChat();
</script>

</body>
</html>