<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>${editMode ? '编辑学生' : '新增学生'}</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="nav.jsp" %>
<h1>${editMode ? '编辑学生' : '新增学生'}</h1>
<c:if test="${not empty error}"><p class="error">${error}</p></c:if>
<form action="${pageContext.request.contextPath}${editMode ? '/student/edit' : '/student/add'}" method="post">
  <c:if test="${editMode}"><input type="hidden" name="id" value="${student.id}"></c:if>
  <div><label>学号</label><input type="text" name="studentNo" value="${student.studentNo}" required></div>
  <div><label>姓名</label><input type="text" name="name" value="${student.name}" required></div>
  <div><label>班级</label><input type="text" name="className" value="${student.className}"></div>
  <button type="submit">保存</button>
  <a class="btn" href="${pageContext.request.contextPath}/student/list">返回</a>
</form>
</body>
</html>
