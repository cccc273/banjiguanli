<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>登录 - 班级学生成绩管理</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <h1>班级学生成绩管理</h1>
  <form action="${pageContext.request.contextPath}/login" method="post">
    <div>
      <label>用户名</label>
      <input type="text" name="username" value="admin">
    </div>
    <div>
      <label>密码</label>
      <input type="password" name="password" value="123456">
    </div>
    <c:if test="${not empty error}">
      <p class="error">${error}</p>
    </c:if>
    <button type="submit">登录</button>
  </form>
</body>
</html>
