# ========================================================
# 班级学生成绩管理 - Dockerfile
# 基线：JavaEE8 + Tomcat9 + JDK11（严格 javax.*，无 jakarta.*）
# ========================================================
# 使用官方 Tomcat 9 + JDK 11 镜像，与 pom.xml 中的 Java 11 / Servlet 4.0 完全对齐
FROM tomcat:9.0-jdk11

# 维护者声明
LABEL maintainer="chenchen <chenchen@example.com>" \
      description="班级学生成绩管理系统 - JavaEE8 + Tomcat9" \
      version="1.0.0"

# 工作目录
WORKDIR /usr/local/tomcat

# ---- 1. 关闭 Tomcat 的示例应用，减小攻击面 ----
RUN rm -rf webapps/ROOT webapps/docs webapps/examples webapps/host-manager webapps/manager \
 && mkdir -p webapps/banjiguanli

# ---- 2. 复制 WAR 包与外置配置 ----
# 先构建 WAR（mvn clean package），再把 target/banjiguanli.war 复制到镜像
COPY target/banjiguanli.war /usr/local/tomcat/webapps/banjiguanli.war

# ---- 3. 暴露 Tomcat 默认端口 ----
EXPOSE 8080

# ---- 4. 启动命令 ----
# Tomcat 9 启动脚本，保持前台运行，便于 docker logs 查看
CMD ["catalina.sh", "run"]
