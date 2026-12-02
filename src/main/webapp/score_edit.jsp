<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>修改成绩</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="nav.jsp" %>
<h1>修改成绩</h1>
<c:if test="${not empty error}"><p class="error">${error}</p></c:if>
<form action="${pageContext.request.contextPath}/score/edit" method="post">
  <input type="hidden" name="id" value="${score.id}">
  <div><label>学生</label>${score.studentNo} - ${score.studentName}</div>
  <div><label>课程</label>${score.courseName}</div>
  <div><label>分数</label><input type="text" name="score" value="${score.score}"></div>
  <button type="submit">保存</button>
  <a class="btn" href="${pageContext.request.contextPath}/score/list">返回</a>
</form>
</body>
</html>
