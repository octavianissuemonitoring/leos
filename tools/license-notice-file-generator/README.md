Generate Notice files for Private and Trusted apps
---

## HowTo for Java components

1. Add and enable Maven plugin  `org.codehaus.mojo:license-maven-plugin` inside root pom.xml,
   and enable goal `aggregate-add-third-party`.

   Proposed configuration:
   ```xml
    <plugin>
        <groupId>org.codehaus.mojo</groupId>
        <artifactId>license-maven-plugin</artifactId>
        <version>2.0.0</version>
        <configuration>
            <skipAggregateAddThirdParty>false</skipAggregateAddThirdParty>
        </configuration>
        <executions>
            <execution>
                <id>download-licenses</id>
                <goals>
                    <goal>aggregate-add-third-party</goal>
                </goals>
            </execution>
        </executions>
    </plugin>
    ``` 

2. Go in the folder of the REST projects and trigger execution of the plugin by calling ```mvn package```
   with any additional profile or options to skip tests.

3. Save the THIRD-PARTY.txt file in a location accessible to current project.

4. Edit content inside generate THIRD-PARTY.txt files to 
   * keep only one license per dependency and 
   * make sure there are no chars like round parentheses (like ')' or '(') inside the name of the dependency.
   
   This is because implemented parser for THIRD-PART.txt uses parantheses as separators to detect license, maven
   dependency name and website.

5. Adapt class `BackEndNoticeGenerator` to use the right TXT files, execute it and monitor output.
   Code might need to be better adapted for specific needs.

## HowTo for Npm JS components
1. Add and enable dev dependency `license-checker` inside each of the Angular projects. Tests were done with version `25.0.1`.

2. For each Angular project execute following command from the folder keeping the `package.json` file:
   ```npx license-checker --production --csv --out 3rd-party-licenses.csv```

3. Save the 3rd-party-licenses.csv file in a location accessible to current project.

4. Edit content inside generated CSV files and keep only one license per dependency. 

5. Adapt class `FrontEndNoticeGenerator` to use the right CSV files, execute it and monitor output.
   Code might need to be better adapted for specific needs.
   
   
   
### Using clearlydefined.io

    POST https://api.clearlydefined.io/notices
    {
      "coordinates": [
        "maven/mavencentral/antlr/antlr/2.7.7",
        "maven/mavencentral/com.fasterxml/classmate/1.5.1",
        "maven/mavencentral/com.fasterxml.jackson.core/jackson-annotations/2.13.3",
        "maven/mavencentral/com.fasterxml.jackson.core/jackson-core/2.13.3",
        "maven/mavencentral/com.fasterxml.jackson.core/jackson-databind/2.13.3",
        "maven/mavencentral/com.fasterxml.jackson.datatype/jackson-datatype-jdk8/2.13.3",
        "maven/mavencentral/com.fasterxml.jackson.datatype/jackson-datatype-jsr310/2.13.3",
        "maven/mavencentral/com.fasterxml.jackson.module/jackson-module-parameter-names/2.13.3",
        "maven/mavencentral/com.github.ulisesbocchio/jasypt-spring-boot/3.0.3",
        "maven/mavencentral/com.github.ulisesbocchio/jasypt-spring-boot-starter/3.0.3",
        "maven/mavencentral/com.h2database/h2/2.1.214",
        "maven/mavencentral/com.jayway.jsonpath/json-path/2.7.0",
        "maven/mavencentral/com.opencsv/opencsv/5.6",
        "maven/mavencentral/com.sun.istack/istack-commons-runtime/3.0.7",
        "maven/mavencentral/com.sun.mail/javax.mail/1.6.2",
        "maven/mavencentral/com.sun.xml.fastinfoset/FastInfoset/1.2.15",
        "maven/mavencentral/com.vaadin.external.google/android-json/0.0.20131108.vaadin1",
        "maven/mavencentral/com.zaxxer/HikariCP/4.0.3",
        "maven/mavencentral/com.zaxxer/SparseBitSet/1.2",
        "maven/mavencentral/commons-fileupload/commons-fileupload/1.4",
        "maven/mavencentral/commons-io/commons-io/2.11.0",
        "maven/mavencentral/io.micrometer/micrometer-core/1.9.1",
        "maven/mavencentral/jakarta.activation/jakarta.activation-api/1.2.2",
        "maven/mavencentral/jakarta.annotation/jakarta.annotation-api/1.3.5",
        "maven/mavencentral/jakarta.persistence/jakarta.persistence-api/2.2.3",
        "maven/mavencentral/jakarta.transaction/jakarta.transaction-api/1.3.3",
        "maven/mavencentral/jakarta.validation/jakarta.validation-api/2.0.2",
        "maven/mavencentral/jakarta.xml.bind/jakarta.xml.bind-api/2.3.3",
        "maven/mavencentral/javax/javaee-api/8.0.1",
        "maven/mavencentral/javax.activation/activation/1.1",
        "maven/mavencentral/javax.activation/javax.activation-api/1.2.0",
        "maven/mavencentral/javax.el/javax.el-api/3.0.0",
        "maven/mavencentral/javax.servlet/javax.servlet-api/4.0.0",
        "maven/mavencentral/javax.xml.bind/jaxb-api/2.3.1",
        "maven/mavencentral/net.bytebuddy/byte-buddy/1.12.9",
        "maven/mavencentral/net.bytebuddy/byte-buddy-agent/1.12.9",
        "maven/mavencentral/net.minidev/accessors-smart/2.4.7",
        "maven/mavencentral/net.minidev/json-smart/2.4.7",
        "maven/mavencentral/org.apache.commons/commons-collections4/4.4",
        "maven/mavencentral/org.apache.commons/commons-lang3/3.11",
        "maven/mavencentral/org.apache.commons/commons-math3/3.6.1",
        "maven/mavencentral/org.apache.commons/commons-text/1.9",
        "maven/mavencentral/org.apache.logging.log4j/log4j-api/2.17.2",
        "maven/mavencentral/org.apache.logging.log4j/log4j-core/2.17.2",
        "maven/mavencentral/org.apache.logging.log4j/log4j-jul/2.17.2",
        "maven/mavencentral/org.apache.logging.log4j/log4j-slf4j-impl/2.17.2",
        "maven/mavencentral/org.apache.poi/poi/4.1.2",
        "maven/mavencentral/org.apache.tomcat/tomcat-annotations-api/9.0.64",
        "maven/mavencentral/org.apache.tomcat.embed/tomcat-embed-core/9.0.64",
        "maven/mavencentral/org.apache.tomcat.embed/tomcat-embed-el/9.0.64",
        "maven/mavencentral/org.apache.tomcat.embed/tomcat-embed-jasper/9.0.64",
        "maven/mavencentral/org.apache.tomcat.embed/tomcat-embed-websocket/9.0.64",
        "maven/mavencentral/org.apiguardian/apiguardian-api/1.1.2",
        "maven/mavencentral/org.aspectj/aspectjweaver/1.9.7",
        "maven/mavencentral/org.assertj/assertj-core/3.22.0",
        "maven/mavencentral/org.eclipse.jdt/ecj/3.18.0",
        "maven/mavencentral/org.glassfish.jaxb/jaxb-runtime/2.3.1",
        "maven/mavencentral/org.glassfish.jaxb/txw2/2.3.1",
        "maven/mavencentral/org.glassfish.web/javax.el/2.2.6",
        "maven/mavencentral/org.hamcrest/hamcrest/2.2",
        "maven/mavencentral/org.hdrhistogram/HdrHistogram/2.1.12",
        "maven/mavencentral/org.hibernate/hibernate-core/5.6.9.Final",
        "maven/mavencentral/org.hibernate.common/hibernate-commons-annotations/5.1.2.Final",
        "maven/mavencentral/org.hibernate.orm/hibernate-jpamodelgen/6.0.0.Alpha8",
        "maven/mavencentral/org.hibernate.validator/hibernate-validator/6.2.3.Final",
        "maven/mavencentral/org.jasypt/jasypt/1.9.3",
        "maven/mavencentral/org.jboss/jandex/2.4.2.Final",
        "maven/mavencentral/org.jboss.logging/jboss-logging/3.4.1.Final",
        "maven/mavencentral/org.junit.jupiter/junit-jupiter/5.8.2",
        "maven/mavencentral/org.junit.jupiter/junit-jupiter-api/5.8.2",
        "maven/mavencentral/org.junit.jupiter/junit-jupiter-engine/5.8.2",
        "maven/mavencentral/org.junit.jupiter/junit-jupiter-params/5.8.2",
        "maven/mavencentral/org.junit.platform/junit-platform-commons/1.8.2",
        "maven/mavencentral/org.junit.platform/junit-platform-engine/1.8.2",
        "maven/mavencentral/org.junit.platform/junit-platform-launcher/1.8.2",
        "maven/mavencentral/org.jvnet.staxex/stax-ex/1.8",
        "maven/mavencentral/org.latencyutils/LatencyUtils/2.0.3",
        "maven/mavencentral/org.liquibase/liquibase-core/4.12.0",
        "maven/mavencentral/org.mockito/mockito-core/4.5.1",
        "maven/mavencentral/org.mockito/mockito-junit-jupiter/4.5.1",
        "maven/mavencentral/org.objenesis/objenesis/3.2",
        "maven/mavencentral/org.opentest4j/opentest4j/1.2.0",
        "maven/mavencentral/org.ow2.asm/asm/9.1",
        "maven/mavencentral/org.skyscreamer/jsonassert/1.5.0",
        "maven/mavencentral/org.slf4j/jul-to-slf4j/1.7.36",
        "maven/mavencentral/org.slf4j/slf4j-api/1.7.33",
        "maven/mavencentral/org.springframework/spring-aop/5.3.21",
        "maven/mavencentral/org.springframework/spring-aspects/5.3.21",
        "maven/mavencentral/org.springframework/spring-beans/5.3.21",
        "maven/mavencentral/org.springframework/spring-context/5.3.21",
        "maven/mavencentral/org.springframework/spring-context-support/5.3.21",
        "maven/mavencentral/org.springframework/spring-core/5.3.21",
        "maven/mavencentral/org.springframework/spring-expression/5.3.21",
        "maven/mavencentral/org.springframework/spring-jcl/5.3.21",
        "maven/mavencentral/org.springframework/spring-jdbc/5.3.21",
        "maven/mavencentral/org.springframework/spring-orm/5.3.21",
        "maven/mavencentral/org.springframework/spring-test/5.3.21",
        "maven/mavencentral/org.springframework/spring-tx/5.3.21",
        "maven/mavencentral/org.springframework/spring-web/5.3.21",
        "maven/mavencentral/org.springframework/spring-webmvc/5.3.21",
        "maven/mavencentral/org.springframework.boot/spring-boot/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-actuator/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-actuator-autoconfigure/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-autoconfigure/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-actuator/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-aop/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-data-jpa/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-jdbc/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-json/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-log4j2/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-security/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-test/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-tomcat/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-validation/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-starter-web/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-test/2.7.1",
        "maven/mavencentral/org.springframework.boot/spring-boot-test-autoconfigure/2.7.1",
        "maven/mavencentral/org.springframework.data/spring-data-commons/2.7.1",
        "maven/mavencentral/org.springframework.data/spring-data-jpa/2.7.1",
        "maven/mavencentral/org.springframework.restdocs/spring-restdocs-core/2.0.6.RELEASE",
        "maven/mavencentral/org.springframework.restdocs/spring-restdocs-mockmvc/2.0.6.RELEASE",
        "maven/mavencentral/org.springframework.security/spring-security-config/5.7.2",
        "maven/mavencentral/org.springframework.security/spring-security-core/5.7.2",
        "maven/mavencentral/org.springframework.security/spring-security-crypto/5.7.2",
        "maven/mavencentral/org.springframework.security/spring-security-test/5.7.2",
        "maven/mavencentral/org.springframework.security/spring-security-web/5.7.2",
        "maven/mavencentral/org.xmlunit/xmlunit-core/2.9.0",
        "maven/mavencentral/org.yaml/snakeyaml/1.30",
        "maven/mavencentral/javax.servlet/jstl/1.2"
      ],
      "renderer": "json",
      "options": {}
    }