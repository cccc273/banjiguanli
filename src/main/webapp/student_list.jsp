<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>学生管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="nav.jsp" %>
<h1>学生列表</h1>
<c:if test="${not empty flashError}"><p class="error">${flashError}</p><% session.removeAttribute("flashError"); %></c:if>
<p><a class="btn" href="${pageContext.request.contextPath}/student/add">新增学生</a></p>
<table>
  <tr><th>ID</th><th>学号</th><th>姓名</th><th>班级</th><th>创建时间</th><th>操作</th></tr>
  <c:forEach items="${students}" var="s">
    <tr>
      <td>${s.id}</td>
      <td>${s.studentNo}</td>
      <td>${s.name}</td>
      <td>${s.className}</td>
      <td>${s.createTime}</td>
      <td>
        <a class="btn" href="${pageContext.request.contextPath}/student/edit?id=${s.id}">编辑</a>
        <form style="display:inline" action="${pageContext.request.contextPath}/student/delete" method="post"
              onsubmit="return confirm('确认删除学生「${s.name}」吗？如存在关联成绩将无法删除');">
          <input type="hidden" name="id" value="${s.id}">
          <button type="submit" style="padding:2px 8px;font-size:12px;background:#c00;color:#fff;border:none;border-radius:3px;">删除</button>
        </form>
      </td>
    </tr>
  </c:forEach>
</table>
</body>
</html>
