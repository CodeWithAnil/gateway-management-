FROM eclipse-temurin:17
ADD build/libs/*.jar plasma-lms-api-gateway-service.jar
ENTRYPOINT ["java","-jar","/plasma-lms-api-gateway-service.jar"]
EXPOSE 8091