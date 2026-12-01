# 课程基线：JavaEE 8 + Tomcat 9 + JDK 8
FROM tomcat:9.0-jdk8-temurin
ENV TZ=Asia/Shanghai
RUN rm -rf /usr/local/tomcat/webapps/*
COPY target/campus-errand.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
