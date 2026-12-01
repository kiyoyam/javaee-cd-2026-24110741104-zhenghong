<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>评价中心 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <h2>评价中心</h2>
    <div class="stats">
        <div class="stat"><span>平均分</span><strong>${average}</strong></div>
        <div class="stat"><span>收到评价</span><strong>${fn:length(received)}</strong></div>
        <div class="stat"><span>待评价</span><strong>${fn:length(pending)}</strong></div>
        <div class="stat"><span>我发出的</span><strong>${fn:length(sent)}</strong></div>
    </div>
    <c:if test="${not empty tagStats}">
        <h3>标签云</h3>
        <p class="tags">
            <c:forEach var="tag" items="${tagStats}">
                <span class="tag">${tag.key} <b>${tag.value}</b></span>
            </c:forEach>
        </p>
    </c:if>
    <h3>待评价</h3>
    <table class="list">
        <tr><th>任务</th><th>操作</th></tr>
        <c:forEach var="p" items="${pending}">
            <tr><td>${p.taskTitle}</td>
                <td><a class="btn primary" href="${pageContext.request.contextPath}/eval/form?taskId=${p.taskId}">去评价</a></td></tr>
        </c:forEach>
        <c:if test="${empty pending}"><tr><td colspan="2" class="muted">暂无待评价任务</td></tr></c:if>
    </table>
    <h3>我收到的评价</h3>
    <c:forEach var="e" items="${received}">
        <div class="eval">
            <strong>${e.anonymous == 1 ? '匿名用户' : e.evaluatorName}</strong>
            <span class="stars">${e.rating} 星</span>
            <span class="muted">速度 ${e.speedRating} · 态度 ${e.serviceRating} · 质量 ${e.qualityRating}</span>
            <p>${e.content}</p><p class="muted">${e.tags}</p>
        </div>
    </c:forEach>
    <c:if test="${empty received}"><p class="muted">还没有收到评价</p></c:if>
</main></body></html>
