<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="head.jspf" %>
<div class="card" style="max-width:720px;">
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <c:choose>
        <c:when test="${empty book}">
            <h1>教材不存在</h1>
            <a class="btn btn-plain" href="${pageContext.request.contextPath}/books">返回列表</a>
        </c:when>
        <c:otherwise>
            <h1>${book.title}</h1>
            <table style="margin-bottom:18px;">
                <tr><th style="width:22%;">作者</th><td>${book.author}</td></tr>
                <tr><th>出版社 / 版次</th><td>${book.publisher} · ${book.edition}</td></tr>
                <tr><th>售价</th><td style="color:#b0561a;font-weight:600;">￥<fmt:formatNumber value="${book.price}" pattern="0.00"/></td></tr>
                <tr><th>成色</th><td>${book.condition}</td></tr>
                <tr><th>卖家</th><td>${book.sellerName}</td></tr>
                <tr><th>状态</th><td class="status-${book.status}">${book.statusText}</td></tr>
                <tr><th>卖家备注</th><td class="muted">${book.description}</td></tr>
            </table>
            <c:if test="${book.status == 0}">
                <form method="post" action="${pageContext.request.contextPath}/buy">
                    <input type="hidden" name="bookId" value="${book.id}">
                    <button class="btn" type="submit">立即下单</button>
                    <span class="muted" style="margin-left:10px;">下单后教材状态变为“已预订”，可在“我的订单”确认收货</span>
                </form>
            </c:if>
            <c:if test="${book.status != 0}">
                <p class="muted">该教材当前为“${book.statusText}”，不可下单。</p>
            </c:if>
            <p style="margin-top:18px;"><a class="btn btn-plain" href="${pageContext.request.contextPath}/books">返回列表</a></p>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="foot.jspf" %>
