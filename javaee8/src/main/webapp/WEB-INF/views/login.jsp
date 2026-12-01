<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>登录 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="login-body">
<div class="login-card">
    <h1>校园跑腿任务发布与接单系统</h1>
    <p class="sub">JavaEE 8 · Servlet + JSP + JDBC · Tomcat 9</p>
    <c:if test="${not empty error}"><div class="toast err">${error}</div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/auth/login">
        <input type="hidden" name="redirect" value="${param.redirect}">
        <label>账号<input name="username" placeholder="请输入账号" required></label>
        <label>密码<input name="password" type="password" placeholder="请输入密码" required></label>
        <button class="btn primary block" type="submit">登 录</button>
    </form>
    <p class="sub"><a href="${pageContext.request.contextPath}/auth/register">注册账号</a></p>
</div>
</body></html>
