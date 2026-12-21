FROM tomcat:9.0-jdk17

ENV CATALINA_OPTS="-Xms64m -Xmx256m"

RUN rm -rf /usr/local/tomcat/webapps/*

WORKDIR /app
COPY . .

RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes /usr/local/tomcat/webapps/ROOT/WEB-INF/lib && \
    if [ -d "src/main/webapp" ]; then cp -r src/main/webapp/* /usr/local/tomcat/webapps/ROOT/; \
    elif [ -d "WebContent" ]; then cp -r WebContent/* /usr/local/tomcat/webapps/ROOT/; fi

RUN find src -name "*.java" > sources.txt && \
    javac -encoding UTF-8 -cp "/usr/local/tomcat/lib/*:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" \
    -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes @sources.txt

EXPOSE 8080

CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]