<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="head.jspf" %>
<div class="card" style="max-width:620px;">
    <h1>发布教材</h1>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/book-add">
        <label>书名 *</label>
        <input type="text" name="title" value="${form.title}" placeholder="例如：数据库系统概论">
        <label>作者 *</label>
        <input type="text" name="author" value="${form.author}" placeholder="例如：王珊、萨师煊">
        <label>出版社</label>
        <input type="text" name="publisher" value="${form.publisher}" placeholder="例如：高等教育出版社">
        <label>版次</label>
        <input type="text" name="edition" value="${form.edition}" placeholder="例如：第5版">
        <label>售价（元）*</label>
        <input type="number" step="0.01" name="price" value="${form.price}" placeholder="例如：28.00">
        <label>成色</label>
        <input type="text" name="condition" value="${form.condition}" placeholder="例如：九成新">
        <label>卖家备注</label>
        <textarea name="description" rows="3" placeholder="例如：仅扉页有名字，内页干净">${form.description}</textarea>
        <div style="margin-top:18px;">
            <button class="btn" type="submit">提交发布</button>
            <a class="btn btn-plain" href="${pageContext.request.contextPath}/books">返回列表</a>
        </div>
    </form>
</div>
<%@ include file="foot.jspf" %>
