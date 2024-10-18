FROM public.ecr.aws/docker/library/maven:3.6.3-openjdk-8
WORKDIR /app
RUN mkdir -p /app/core
#RUN mkdir -p /app/core/tools/user-repo/web/target/classes/
#RUN mkdir -p /app/core/tools/repository/web/target/
#RUN mkdir -p /app/core/tools/repository/config/target/generated-config/
#RUN mkdir -p /app/core/modules/web/target/
#RUN mkdir -p /app/core/modules/config/target/generated-config/
ADD . /app/core
WORKDIR /app/core
RUN mvn clean install -DskipTests
#ADD ./core/tools/user-repo/web/target/*.war /app/core/tools/user-repo/web/target/
#ADD ./core/tools/user-repo/web/target/classes/*.* /app/core/tools/user-repo/web/target/classes/
#ADD ./core/tools/repository/web/target/*.war /app/core/tools/repository/web/target/
#ADD ./core/tools/repository/config/target/generated-config/*.* /app/core/tools/repository/config/target/generated-config/
#ADD ./modules/web/target/*.war /app/core/modules/web/target/
#ADD ./modules/config/target/generated-config/*.* /app/core/modules/config/target/generated-config/
WORKDIR /app/core/tools/user-repo
RUN mvn clean install -DskipTests
WORKDIR /app/core/tools/repository
RUN mvn clean install -DskipTests
#WORKDIR /app/core
#RUN mvn clean install
#WORKDIR /app/core/tools/user-repo/web
#RUN mvn spring-boot:run -Dspring-boot.run.profiles=h2 &
#WORKDIR /app/core/tools/repository/web
#RUN mvn spring-boot:run -Dspring-boot.run.directories=../config/target/generated-config &
#WORKDIR /app/core/modules/web
#RUN mvn jetty:run-war &
#RUN sleep 40
WORKDIR /app/core/modules/web
EXPOSE 8080 9095 9097
#WORKDIR /app/core/tools/user-repo/web
#CMD ["mvn", "spring-boot:run", "--args=--spring-boot.run.profiles='h2'"]
#WORKDIR /app/core/tools/repository/web
#CMD ["mvn", "spring-boot:run", "--args=--spring-boot.run.directories='../config/target/generated-config'"]
#WORKDIR /app/core/modules/web
#CMD ["mvn", "jetty:run-war"]
#RUN sleep 40

RUN echo '#!/bin/bash\n\
mvn -f /app/core/tools/user-repo/web/pom.xml spring-boot:run -Dspring-boot.run.profiles=h2 &\n\
mvn -f /app/core/tools/repository/web/pom.xml spring-boot:run -Dspring-boot.run.directories=/app/core/tools/repository/config/target/generated-config &\n\
mvn -f /app/core/modules/web/pom.xml jetty:run-war\n' > /app/start.sh

# Give execution permission to the script
RUN chmod +x /app/start.sh
# Use the entrypoint script as the container's entrypoint
ENTRYPOINT ["/app/start.sh"]
