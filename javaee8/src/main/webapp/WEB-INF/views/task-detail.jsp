<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>${task.title} - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <p class="muted"><a href="${pageContext.request.contextPath}/task/list">← 返回任务广场</a></p>
    <h2>${task.title} <span class="status ${task.status}">${task.statusText}</span></h2>
    <table class="detail">
        <tr><th>报酬</th><td class="reward">￥<fmt:formatNumber value="${task.reward}" pattern="0.00"/></td>
            <th>发布者</th><td>${task.publisherName}</td></tr>
        <tr><th>取件地址</th><td>${task.pickupAddress}</td><th>送达地址</th><td>${task.deliveryAddress}</td></tr>
        <tr><th>截止时间</th><td>${task.deadlineText}</td>
            <th>跑腿员</th><td>${empty task.runnerName ? '待接单' : task.runnerName}</td></tr>
        <tr><th>发布时间</th><td>${task.createTimeText}</td>
            <th>完成时间</th><td>${task.completeTimeText}</td></tr>
        <tr><th>任务描述</th><td colspan="3">${empty task.description ? '无' : task.description}</td></tr>
    </table>

    <div class="ops">
        <c:if test="${task.status == 'PENDING' and task.myRole == 'NONE'}">
            <form method="post" action="${pageContext.request.contextPath}/task/accept">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn primary" type="submit">立即接单</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'PENDING' and task.myRole == 'PUBLISHER'}">
            <form method="post" action="${pageContext.request.contextPath}/task/cancel">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn danger" type="submit">取消任务</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'ACCEPTED' and task.myRole == 'RUNNER'}">
            <form method="post" action="${pageContext.request.contextPath}/task/start">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn primary" type="submit">开始配送</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'ACCEPTED' and task.myRole == 'PUBLISHER'}">
            <form method="post" action="${pageContext.request.contextPath}/task/cancel">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn danger" type="submit">取消任务</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'IN_PROGRESS' and task.myRole == 'RUNNER'}">
            <form method="post" action="${pageContext.request.contextPath}/task/finish">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn success" type="submit">标记送达</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'FINISHED' and task.myRole == 'PUBLISHER'}">
            <form method="post" action="${pageContext.request.contextPath}/task/confirm">
                <input type="hidden" name="id" value="${task.id}">
                <button class="btn success" type="submit">确认完成并结算</button>
            </form>
        </c:if>
        <c:if test="${task.status == 'COMPLETED' and task.myRole != 'NONE'}">
            <a class="btn" href="${pageContext.request.contextPath}/eval/form?taskId=${task.id}">我要评价</a>
        </c:if>
    </div>

    <h3>任务评价</h3>
    <c:forEach var="e" items="${evaluations}">
        <div class="eval">
            <strong>${e.anonymous == 1 ? '匿名用户' : e.evaluatorName}</strong>
            <span class="stars">${e.rating} 星</span>
            <p>${e.content}</p>
            <p class="muted">${e.tags}</p>
        </div>
    </c:forEach>
    <c:if test="${empty evaluations}"><p class="muted">暂无评价</p></c:if>
</main></body></html>
