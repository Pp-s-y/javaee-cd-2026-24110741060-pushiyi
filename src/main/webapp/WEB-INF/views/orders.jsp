<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="head.jspf" %>
<div class="card">
    <h1>我的订单</h1>
    <c:if test="${param.created != null}">
        <div class="alert alert-ok">下单成功，订单号 ${param.created}，教材已锁定为“已预订”。</div>
    </c:if>
    <c:if test="${param.done != null}">
        <div class="alert alert-ok">订单 ${param.done} 已确认收货，教材状态转为“已售出”。</div>
    </c:if>
    <c:if test="${not empty sessionScope.orderError}">
        <div class="alert alert-error">${sessionScope.orderError}</div>
        <c:remove var="orderError" scope="session"/>
    </c:if>
    <table>
        <tr>
            <th style="width:10%;">订单号</th>
            <th>教材</th>
            <th style="width:14%;">成交价</th>
            <th style="width:14%;">下单时间</th>
            <th style="width:12%;">状态</th>
            <th style="width:14%;">操作</th>
        </tr>
        <c:forEach items="${orders}" var="o">
            <tr>
                <td>${o.id}</td>
                <td><a href="${pageContext.request.contextPath}/book?id=${o.bookId}" style="color:#2b5578;text-decoration:none;">${o.bookTitle}</a></td>
                <td>￥<fmt:formatNumber value="${o.price}" pattern="0.00"/></td>
                <td class="muted">${o.createdAt}</td>
                <td class="status-${o.status}">${o.statusText}</td>
                <td>
                    <c:if test="${o.status == 0}">
                        <form method="post" action="${pageContext.request.contextPath}/order-confirm" style="margin:0;">
                            <input type="hidden" name="orderId" value="${o.id}">
                            <button class="btn" style="padding:4px 10px;" type="submit">确认收货</button>
                        </form>
                    </c:if>
                    <c:if test="${o.status != 0}"><span class="muted">—</span></c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty orders}">
            <tr><td colspan="6" class="muted">还没有订单，去<a href="${pageContext.request.contextPath}/books">教材列表</a>看看。</td></tr>
        </c:if>
    </table>
</div>
<%@ include file="foot.jspf" %>
