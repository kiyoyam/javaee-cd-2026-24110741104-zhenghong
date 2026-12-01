<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>出错了 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body class="login-body">
<div class="login-card">
    <h1>操作未完成</h1>
    <p class="sub">${requestScope['javax.servlet.error.message']}</p>
    <p><a class="btn primary" href="${pageContext.request.contextPath}/task/list">返回任务广场</a></p>
</div>
</body></html>
