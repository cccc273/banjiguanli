<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>成绩管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="nav.jsp" %>
<h1>成绩列表</h1>
<p><a class="btn" href="${pageContext.request.contextPath}/score/add">录入成绩</a></p>
<table>
  <tr><th>ID</th><th>学号</th><th>姓名</th><th>课程</th><th>分数</th><th>修改人</th><th>更新时间</th><th>操作</th></tr>
  <c:forEach items="${scores}" var="sc">
    <tr>
      <td>${sc.id}</td>
      <td>${sc.studentNo}</td>
      <td>${sc.studentName}</td>
      <td>${sc.courseName}</td>
      <td>${sc.score}</td>
      <td>${sc.modifier}</td>
      <td>${sc.updateTime}</td>
      <td>
        <a class="btn" href="${pageContext.request.contextPath}/score/edit?id=${sc.id}">修改</a>
        <form style="display:inline" action="${pageContext.request.contextPath}/score/delete" method="post"
              onsubmit="return confirm('确认删除「${sc.studentName}」的「${sc.courseName}」成绩吗？');">
          <input type="hidden" name="id" value="${sc.id}">
          <button type="submit" style="padding:2px 8px;font-size:12px;background:#c00;color:#fff;border:none;border-radius:3px;">删除</button>
        </form>
      </td>
    </tr>
  </c:forEach>
</table>
</body>
</html>
