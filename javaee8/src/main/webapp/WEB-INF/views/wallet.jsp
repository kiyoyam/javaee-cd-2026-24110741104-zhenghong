<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>钱包结算 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <h2>我的钱包</h2>
    <div class="stats">
        <div class="stat"><span>可用余额</span><strong>￥<fmt:formatNumber value="${walletUser.balance}" pattern="0.00"/></strong></div>
        <div class="stat"><span>冻结中</span><strong>￥<fmt:formatNumber value="${walletUser.frozenBalance}" pattern="0.00"/></strong></div>
        <div class="stat"><span>累计收入</span><strong>￥<fmt:formatNumber value="${income}" pattern="0.00"/></strong></div>
    </div>
    <div class="two">
        <form class="form" method="post" action="${pageContext.request.contextPath}/auth/recharge">
            <h3>模拟充值</h3>
            <label>金额<input name="amount" type="number" min="0.01" step="0.01" value="50.00"></label>
            <button class="btn primary" type="submit">充值</button>
        </form>
        <form class="form" method="post" action="${pageContext.request.contextPath}/wallet/withdraw">
            <h3>申请提现</h3>
            <label>申请金额<input name="amount" type="number" min="1.01" step="0.01" value="20.00"></label>
            <p class="muted">手续费按申请金额的 1% 计算、最低 1.00 元，从申请金额中内扣；实际到账 = 申请金额 − 手续费。管理员通过后不退回，驳回则全额退回。</p>
            <button class="btn" type="submit">提交申请</button>
        </form>
    </div>
    <h3>结算记录</h3>
    <table class="list">
        <tr><th>时间</th><th>类型</th><th>任务</th><th>金额</th></tr>
        <c:forEach var="s" items="${settlements}">
            <tr><td>${s.createTimeText}</td>
                <td>${s.type}</td><td>${s.taskTitle}</td>
                <td>￥<fmt:formatNumber value="${s.amount}" pattern="0.00"/></td></tr>
        </c:forEach>
        <c:if test="${empty settlements}"><tr><td colspan="4" class="muted">暂无结算记录</td></tr></c:if>
    </table>
    <h3>提现记录</h3>
    <table class="list">
        <tr><th>时间</th><th>申请金额</th><th>手续费</th><th>到账金额</th><th>状态</th><th>备注</th></tr>
        <c:forEach var="w" items="${withdrawals}">
            <tr><td>${w.createTimeText}</td>
                <td>￥<fmt:formatNumber value="${w.amount}" pattern="0.00"/></td>
                <td>￥<fmt:formatNumber value="${w.fee}" pattern="0.00"/></td>
                <td>￥<fmt:formatNumber value="${w.actualAmount}" pattern="0.00"/></td>
                <td>${w.statusText}</td><td>${w.remark}</td></tr>
        </c:forEach>
        <c:if test="${empty withdrawals}"><tr><td colspan="6" class="muted">暂无提现记录</td></tr></c:if>
    </table>
</main></body></html>
