FROM openjdk:17

COPY target/api-catalog-*.jar application/api-catalog.jar

CMD java --add-opens java.base/java.lang=ALL-UNNAMED -jar application/api-catalog.jar --spring.config.location=classpath:/application-docker.yml

EXPOSE 6070 
