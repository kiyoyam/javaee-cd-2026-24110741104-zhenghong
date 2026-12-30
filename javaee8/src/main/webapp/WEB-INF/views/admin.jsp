<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>管理后台 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <h2>管理后台</h2>
    <h3>用户（${fn:length(users)}）</h3>
    <table class="list">
        <tr><th>ID</th><th>账号</th><th>昵称</th><th>角色</th><th>余额</th><th>状态</th><th>操作</th></tr>
        <c:forEach var="u" items="${users}">
            <tr><td>${u.id}</td><td>${u.username}</td><td>${u.displayName}</td><td>${u.role}</td>
                <td>￥<fmt:formatNumber value="${u.balance}" pattern="0.00"/></td>
                <td>${u.status == 1 ? '正常' : '禁用'}</td>
                <td><form method="post" action="${pageContext.request.contextPath}/admin/user/status">
                    <input type="hidden" name="id" value="${u.id}">
                    <input type="hidden" name="status" value="${u.status == 1 ? 0 : 1}">
                    <button class="btn" type="submit">${u.status == 1 ? '禁用' : '启用'}</button>
                </form></td></tr>
        </c:forEach>
    </table>

    <h3>任务（${fn:length(tasks)}）</h3>
    <p class="filters">
        <a class="btn ${empty taskStatus ? 'primary' : ''}" href="${pageContext.request.contextPath}/admin">全部</a>
        <a class="btn ${taskStatus == 'PENDING' ? 'primary' : ''}" href="${pageContext.request.contextPath}/admin?taskStatus=PENDING">待接单</a>
        <a class="btn ${taskStatus == 'IN_PROGRESS' ? 'primary' : ''}" href="${pageContext.request.contextPath}/admin?taskStatus=IN_PROGRESS">配送中</a>
        <a class="btn ${taskStatus == 'COMPLETED' ? 'primary' : ''}" href="${pageContext.request.contextPath}/admin?taskStatus=COMPLETED">已完成</a>
        <a class="btn ${taskStatus == 'CANCELLED' ? 'primary' : ''}" href="${pageContext.request.contextPath}/admin?taskStatus=CANCELLED">已取消</a>
    </p>
    <table class="list">
        <tr><th>ID</th><th>标题</th><th>发布者</th><th>跑腿员</th><th>报酬</th><th>状态</th></tr>
        <c:forEach var="t" items="${tasks}">
            <tr><td>${t.id}</td><td>${t.title}</td><td>${t.publisherName}</td>
                <td>${empty t.runnerName ? '-' : t.runnerName}</td>
                <td>￥<fmt:formatNumber value="${t.reward}" pattern="0.00"/></td>
                <td><span class="status ${t.status}">${t.statusText}</span></td></tr>
        </c:forEach>
    </table>

    <h3>提现审批</h3>
    <table class="list">
        <tr><th>ID</th><th>用户</th><th>申请金额</th><th>手续费</th><th>到账金额</th><th>状态</th><th>操作</th></tr>
        <c:forEach var="w" items="${withdrawals}">
            <tr><td>${w.id}</td><td>${w.username}</td>
                <td>￥<fmt:formatNumber value="${w.amount}" pattern="0.00"/></td>
                <td>￥<fmt:formatNumber value="${w.fee}" pattern="0.00"/></td>
                <td>￥<fmt:formatNumber value="${w.actualAmount}" pattern="0.00"/></td>
                <td>${w.statusText}</td>
                <td>
                    <c:if test="${w.status == 'PENDING'}">
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/withdrawal/approve">
                            <input type="hidden" name="id" value="${w.id}">
                            <button class="btn success" type="submit">通过</button>
                        </form>
                        <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/withdrawal/reject">
                            <input type="hidden" name="id" value="${w.id}">
                            <input type="hidden" name="remark" value="材料不全">
                            <button class="btn danger" type="submit">驳回</button>
                        </form>
                    </c:if>
                </td></tr>
        </c:forEach>
        <c:if test="${empty withdrawals}"><tr><td colspan="7" class="muted">暂无提现申请</td></tr></c:if>
    </table>

    <h3>结算记录</h3>
    <table class="list">
        <tr><th>ID</th><th>任务</th><th>金额</th><th>类型</th><th>时间</th></tr>
        <c:forEach var="s" items="${settlements}">
            <tr><td>${s.id}</td><td>${s.taskTitle}</td>
                <td>￥<fmt:formatNumber value="${s.amount}" pattern="0.00"/></td>
                <td>${s.type}</td>
                <td>${s.createTimeText}</td></tr>
        </c:forEach>
    </table>
</main></body></html>
