<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="head.jspf" %>
<div class="card" style="max-width:420px;margin:40px auto;">
    <h1>登录</h1>
    <c:if test="${param.needLogin == '1'}">
        <div class="alert alert-error">请先登录后再访问该页面。</div>
    </c:if>
    <c:if test="${param.logout == '1'}">
        <div class="alert alert-ok">已退出登录。</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <label>用户名</label>
        <input type="text" name="username" value="${username}" placeholder="student01 / seller01">
        <label>口令</label>
        <input type="password" name="password" placeholder="123456">
        <div style="margin-top:20px;">
            <button class="btn" type="submit">登录</button>
            <a class="muted" style="margin-left:12px;" href="${pageContext.request.contextPath}/books">先去逛逛</a>
        </div>
    </form>
    <p class="muted" style="margin-top:18px;">演示账号：student01 / 123456（买家）、seller01 / 123456（卖家）</p>
</div>
<%@ include file="foot.jspf" %>
