<%--
  Created by IntelliJ IDEA.
  User: lby
  Date: 2025/11/7
  Time: 17:31
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>聊天室登录</title>
</head>
<body>
<h2>登录聊天室</h2>
<form action="login" method="post">
    用户名：<input type="text" name="username" required><br><br>
    密码：<input type="password" name="password" required><br><br>
    <input type="submit" value="登录">
</form>

<hr>
<p>还没有账号？<a href="register.jsp">注册新用户</a></p>
<p style="color:red;"><c:out value="${error}" default="" /></p>
</body>
</html>
