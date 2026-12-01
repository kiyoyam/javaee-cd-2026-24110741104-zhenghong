<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>工作台 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <div class="hero">
        <div><h2>你好，${sessionScope.loginUser.displayName}</h2>
            <p>当前余额 ￥<fmt:formatNumber value="${sessionScope.loginUser.balance}" pattern="0.00"/>
                　信用评分 ${sessionScope.loginUser.rating}</p></div>
    </div>
    <div class="stats">
        <div class="stat"><span>进行中的接单</span><strong>${fn:length(activeTasks)}</strong></div>
        <div class="stat"><span>今日接单</span><strong>${todayCount}</strong></div>
        <div class="stat"><span>已完成</span><strong>${doneCount}</strong></div>
        <div class="stat"><span>累计收入</span><strong>￥<fmt:formatNumber value="${income}" pattern="0.00"/></strong></div>
        <div class="stat"><span>待评价</span><strong>${fn:length(pendingEvaluations)}</strong></div>
    </div>
    <c:if test="${not empty pendingEvaluations}">
        <div class="toast ok">有 ${fn:length(pendingEvaluations)} 个已完成任务待评价，
            <a href="${pageContext.request.contextPath}/eval/center">去评价</a></div>
    </c:if>
    <h3>我进行中的接单</h3>
    <table class="list">
        <tr><th>任务</th><th>报酬</th><th>状态</th><th>操作</th></tr>
        <c:forEach var="t" items="${activeTasks}">
            <tr><td>${t.title}</td>
                <td>￥<fmt:formatNumber value="${t.reward}" pattern="0.00"/></td>
                <td><span class="status ${t.status}">${t.statusText}</span></td>
                <td><a class="btn" href="${pageContext.request.contextPath}/task/detail?id=${t.id}">查看</a></td></tr>
        </c:forEach>
        <c:if test="${empty activeTasks}"><tr><td colspan="4" class="muted">手上的单都处理完了，去广场接一单吧</td></tr></c:if>
    </table>
</main></body></html>
