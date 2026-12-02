<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<div class="nav">
  <a href="${pageContext.request.contextPath}/student/list">学生管理</a> |
  <a href="${pageContext.request.contextPath}/score/list">成绩管理</a> |
  当前用户：${sessionScope.loginUser.realName} |
  <a href="${pageContext.request.contextPath}/logout">注销</a>
</div>
