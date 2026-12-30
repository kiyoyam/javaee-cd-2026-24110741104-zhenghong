<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>任务广场 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap">
    <h2>任务广场</h2>
    <form class="filters" method="get" action="${pageContext.request.contextPath}/task/list">
        <input name="keyword" value="${param.keyword}" placeholder="搜索标题/描述">
        <select name="category">
            <option value="">全部分类</option>
            <option value="PICKUP">代取快递</option>
            <option value="BUY">代买餐食</option>
            <option value="DELIVERY">送件</option>
            <option value="HELP">其他</option>
        </select>
        <select name="status">
            <option value="">全部状态</option>
            <option value="PENDING">待接单</option>
            <option value="ACCEPTED">已接单</option>
            <option value="IN_PROGRESS">配送中</option>
            <option value="COMPLETED">已完成</option>
        </select>
        <select name="sort">
            <option value="">最新发布</option>
            <option value="reward">报酬最高</option>
            <option value="deadline">即将截止</option>
        </select>
        <button class="btn primary" type="submit">查询</button>
        <a class="btn" href="${pageContext.request.contextPath}/task/publish">发布任务</a>
        <c:url var="exportUrl" value="/export/tasks.csv">
            <c:param name="keyword" value="${param.keyword}"/>
            <c:param name="category" value="${param.category}"/>
            <c:param name="status" value="${param.status}"/>
            <c:param name="sort" value="${param.sort}"/>
        </c:url>
        <a class="btn" href="${exportUrl}" title="沿用当前筛选与排序条件，最多导出 500 条">导出 CSV</a>
    </form>
    <p class="muted">共 ${total} 条任务</p>
    <div class="cards">
        <c:forEach var="t" items="${tasks}">
            <div class="card">
                <div class="card-head">
                    <span class="status ${t.status}">${t.statusText}</span>
                    <c:if test="${t.urgent}"><span class="badge urgent">加急</span></c:if>
                    <span class="reward">￥<fmt:formatNumber value="${t.reward}" pattern="0.00"/></span>
                </div>
                <h3><a href="${pageContext.request.contextPath}/task/detail?id=${t.id}">${t.title}</a></h3>
                <p class="muted">取：${t.pickupAddress}　送：${t.deliveryAddress}</p>
                <p class="muted">发布者：${t.publisherName}　${t.deadlineHint}</p>
            </div>
        </c:forEach>
        <c:if test="${empty tasks}"><p class="muted">暂无任务</p></c:if>
    </div>
    <p class="pager">
        <c:forEach begin="1" end="${pages}" var="i">
            <a class="btn ${i == page ? 'primary' : ''}"
               href="${pageContext.request.contextPath}/task/list?page=${i}&keyword=${param.keyword}&category=${param.category}&status=${param.status}&sort=${param.sort}">${i}</a>
        </c:forEach>
    </p>
</main></body></html>
