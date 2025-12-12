
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>用户注册</title>
</head>
<body>
<h2>注册新用户</h2>

<form action="register" method="post">
    用户名：<input type="text" name="username" required><br><br>
    密码：<input type="password" name="password" required><br><br>
    确认密码：<input type="password" name="confirm" required><br><br>
    <input type="submit" value="注册">
</form>

<hr>
<p>已有账号？<a href="index.jsp">返回登录</a></p>
<p style="color:red;"><c:out value="${error}" default="" /></p>
<p style="color:green;"><c:out value="${error}" default="" /></p>
</body>
</html>

