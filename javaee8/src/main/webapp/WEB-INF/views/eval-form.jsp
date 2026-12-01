<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><meta charset="UTF-8"><title>评价任务 - 校园跑腿</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css"></head>
<body><%@ include file="/WEB-INF/views/includes/nav.jspf" %>
<main class="wrap narrow">
    <h2>评价任务：${task.title}</h2>
    <form class="form" method="post" action="${pageContext.request.contextPath}/eval/submit">
        <input type="hidden" name="taskId" value="${task.id}">
        <label>总评分（1—5 星）
            <select name="rating"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select>
        </label>
        <label>配送速度<select name="speedRating"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select></label>
        <label>服务态度<select name="serviceRating"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select></label>
        <label>完成质量<select name="qualityRating"><option>5</option><option>4</option><option>3</option><option>2</option><option>1</option></select></label>
        <label>快捷标签<input name="tags" placeholder="准时送达,态度好"></label>
        <label>评价内容<textarea name="content" rows="3" maxlength="500"></textarea></label>
        <label class="inline"><input type="checkbox" name="anonymous" value="1"> 匿名评价</label>
        <button class="btn primary" type="submit">提交评价</button>
    </form>
</main></body></html>
