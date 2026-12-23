FROM eclipse-temurin:11-jdk AS build
WORKDIR /app
COPY . .
# Sem testes aqui pois o CI já os executa antes de qualquer deploy
RUN ./mvnw -B -ntp package -DskipTests

# Imagem final só com o necessário para executar, sem Maven nem código-fonte
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# O plano grátis do Render tem 512 MB e 0,1 de CPU. Metade da memória fica para o restante da JVM, e as opções
# de CPU priorizam subir rápido em vez do desempenho máximo
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=50 -XX:+UseSerialGC -XX:TieredStopAtLevel=1"

USER nobody
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
