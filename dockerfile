
# ==========================================
# ETAPA 1: BUILD
# ==========================================
FROM eclipse-temurin:27-jdk AS build

WORKDIR /app

# Copia os arquivos necessários para o Maven Wrapper
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Garante permissão de execução no Linux
RUN chmod +x mvnw

# Baixa as dependências para aproveitar o cache
RUN ./mvnw -B dependency:go-offline

# Copia o código-fonte
COPY src ./src

# Compila e empacota a aplicação
RUN ./mvnw -B clean package -DskipTests


# ==========================================
# ETAPA 2: EXECUÇÃO
# ==========================================
FROM eclipse-temurin:27-jre

WORKDIR /app

# Executa a aplicação sem privilégios de root
COPY --from=build --chown=10001:10001 /app/target/*.jar app.jar

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
