<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>注册 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="login-body">
<div class="login-card">
    <h1>注册账号</h1>
    <c:if test="${not empty error}"><div class="toast err">${error}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/auth/register">
        <label>账号<input name="username" required minlength="3"></label>
        <label>密码<input name="password" type="password" required minlength="6"></label>
        <label>昵称<input name="nickname"></label>
        <label>手机号<input name="phone"></label>
        <button class="btn primary block" type="submit">注 册</button>
    </form>
    <p class="sub"><a href="${pageContext.request.contextPath}/auth/login">返回登录</a></p>
</div>
</body></html>
