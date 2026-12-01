<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>我的接单 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <h2>我的接单</h2>
    <p class="filters">
        <a class="btn ${empty param.status ? 'primary' : ''}" href="${pageContext.request.contextPath}/my/accepted">全部</a>
        <a class="btn ${param.status == 'ACTIVE' ? 'primary' : ''}" href="${pageContext.request.contextPath}/my/accepted?status=ACTIVE">进行中</a>
        <a class="btn ${param.status == 'COMPLETED' ? 'primary' : ''}" href="${pageContext.request.contextPath}/my/accepted?status=COMPLETED">已完成</a>
        <a class="btn ${param.status == 'CANCELLED' ? 'primary' : ''}" href="${pageContext.request.contextPath}/my/accepted?status=CANCELLED">已取消</a>
    </p>
    <table class="list">
        <tr><th>任务</th><th>报酬</th><th>状态</th><th>操作</th></tr>
        <c:forEach var="t" items="${tasks}">
            <tr><td><a href="${pageContext.request.contextPath}/task/detail?id=${t.id}">${t.title}</a></td>
                <td>￥<fmt:formatNumber value="${t.reward}" pattern="0.00"/></td>
                <td><span class="status ${t.status}">${t.statusText}</span></td>
                <td>
                    <c:if test="${t.status == 'COMPLETED'}">
                        <a class="btn" href="${pageContext.request.contextPath}/eval/form?taskId=${t.id}">去评价</a>
                    </c:if>
                </td></tr>
        </c:forEach>
        <c:if test="${empty tasks}"><tr><td colspan="4" class="muted">暂无接单记录</td></tr></c:if>
    </table>
</main></body></html>
