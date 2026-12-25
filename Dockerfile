FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src src
COPY web web
RUN javac -d bin $(find src -name '*.java')
CMD ["java", "-cp", "bin", "com.thresholdfit.Server"]
