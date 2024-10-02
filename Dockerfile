FROM tomcat:9.0.41-jdk8-openjdk
RUN cp -R /usr/local/tomcat/webapps.dist/* /usr/local/tomcat/webapps
COPY ./core/modules/web/src/etc/tomcat/tomcat-users.xml /usr/local/tomcat/conf/
COPY ./core/modules/web/src/etc/tomcat/server.xml /usr/local/tomcat/conf/
RUN mkdir $CATALINA_HOME/app_conf/
RUN mkdir $CATALINA_HOME/repository/
RUN mkdir $CATALINA_HOME/userRepo/
ADD ./core/tools/user-repo/web/target/classes/*.* $CATALINA_HOME/app_conf/
ADD ./core/tools/repository/config/target/generated-config/*.* $CATALINA_HOME/app_conf/
ADD ./core/modules/config/target/generated-config/*.* $CATALINA_HOME/app_conf/
ADD ./core/modules/web/target/*.war ${CATALINA_HOME}/webapps/
ADD ./core/tools/repository/web/target/*.war ${CATALINA_HOME}/repository/
ADD ./core/tools/user-repo/web/target/*.war ${CATALINA_HOME}/userRepo/
RUN sed -i -e 's/^shared.loader=$/shared.loader="${catalina.base}\/app_conf"/' $CATALINA_HOME/conf/catalina.properties
CMD ["catalina.sh","run"]