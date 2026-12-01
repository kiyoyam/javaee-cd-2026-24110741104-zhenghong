<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>发布任务 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap narrow">
    <h2>发布任务</h2>
    <p class="muted">发布时冻结报酬，任务完成后结算给跑腿员，取消则原路退回。</p>
    <form class="form" method="post" action="${pageContext.request.contextPath}/task/publish">
        <label>任务标题<input name="title" required maxlength="100"></label>
        <label>任务分类
            <select name="category">
                <option value="PICKUP">代取快递</option>
                <option value="BUY">代买餐食</option>
                <option value="DELIVERY">送件</option>
                <option value="HELP">其他</option>
            </select></label>
        <label>报酬金额<input name="reward" type="number" min="0.01" step="0.01" value="5.00" required></label>
        <label>取件地址<input name="pickupAddress" required></label>
        <label>送达地址<input name="deliveryAddress" required></label>
        <label>截止时间<input name="deadline" type="datetime-local"></label>
        <label>任务描述<textarea name="description" rows="4"></textarea></label>
        <button class="btn primary" type="submit">发布任务</button>
    </form>
</main></body></html>
