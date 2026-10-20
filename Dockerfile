
FROM tomcat:10.1-jdk21-temurin

# Disable Tomcat's shutdown port to avoid port misrouting
RUN sed -i 's/<Server port="8005" shutdown="SHUTDOWN">/<Server port="-1" shutdown="SHUTDOWN">/' /usr/local/tomcat/conf/server.xml

# Create application directories
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    /usr/local/tomcat/webapps/ROOT/WEB-INF/lib

# Copy website pages
COPY web/ /usr/local/tomcat/webapps/ROOT/

# Copy deployment configuration
COPY web.xml /usr/local/tomcat/webapps/ROOT/WEB-INF/web.xml

# Compile Java servlet source files
COPY src/ /tmp/campus-src/
RUN javac -cp "/usr/local/tomcat/lib/servlet-api.jar" \
    -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
    /tmp/campus-src/*.java

# Include the MySQL JDBC driver
COPY lib/mysql-connector-j-26.7.0.jar \
    /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/

EXPOSE 8080
