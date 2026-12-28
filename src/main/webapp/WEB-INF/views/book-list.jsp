<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="head.jspf" %>
<div class="card">
    <h1>教材列表</h1>
    <c:if test="${param.added != null}">
        <div class="alert alert-ok">发布成功，教材编号 ${param.added}，已进入列表。</div>
    </c:if>
    <form method="get" action="${pageContext.request.contextPath}/books" style="display:flex;gap:10px;margin-bottom:18px;">
        <input type="text" name="keyword" value="${keyword}" placeholder="按书名或作者搜索，例如：数据库">
        <button class="btn" type="submit" style="white-space:nowrap;">搜索</button>
        <a class="btn btn-plain" style="white-space:nowrap;" href="${pageContext.request.contextPath}/books">重置</a>
        <a class="btn btn-plain" style="white-space:nowrap;" href="${pageContext.request.contextPath}/book-add">发布教材</a>
    </form>
    <p class="muted">共 ${total} 本，当前第 ${page} / ${pageCount} 页，每页 5 本</p>
    <table>
        <tr>
            <th style="width:34%;">书名</th>
            <th>版次 / 作者</th>
            <th style="width:12%;">售价</th>
            <th style="width:12%;">成色</th>
            <th style="width:12%;">状态</th>
            <th style="width:12%;">操作</th>
        </tr>
        <c:forEach items="${books}" var="b">
            <tr>
                <td><a href="${pageContext.request.contextPath}/book?id=${b.id}" style="color:#2b5578;text-decoration:none;">${b.title}</a></td>
                <td class="muted">${b.edition} · ${b.author}</td>
                <td>￥<fmt:formatNumber value="${b.price}" pattern="0.00"/></td>
                <td class="muted">${b.condition}</td>
                <td class="status-${b.status}">${b.statusText}</td>
                <td><a class="btn btn-plain" style="padding:4px 10px;" href="${pageContext.request.contextPath}/book?id=${b.id}">查看</a></td>
            </tr>
        </c:forEach>
        <c:if test="${empty books}">
            <tr><td colspan="6" class="muted">没有匹配的教材。</td></tr>
        </c:if>
    </table>
    <div class="pager">
        <c:if test="${page > 1}">
            <a href="${pageContext.request.contextPath}/books?page=${page-1}&keyword=${keyword}">上一页</a>
        </c:if>
        <span class="muted">第 ${page} 页</span>
        <c:if test="${page < pageCount}">
            <a href="${pageContext.request.contextPath}/books?page=${page+1}&keyword=${keyword}">下一页</a>
        </c:if>
    </div>
</div>
<%@ include file="foot.jspf" %>
