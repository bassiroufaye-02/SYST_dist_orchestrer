# ==============================================================
# Dockerfile multi-stage pour l'application Gestion Étudiants
# ==============================================================
#
# Étape 1 (builder) : compile le projet avec Maven
# Étape 2 (runner)  : image légère JRE pour exécuter le jar
#
# ⚠ IMPORTANT - Swing et Docker :
#   Les conteneurs Linux n'ont pas d'environnement graphique.
#   Ce Dockerfile prépare le jar, mais pour la démo, lancez
#   l'application EN LOCAL (voir README.md).
# ==============================================================

# -----------------------------------------------------------
# ÉTAPE 1 : Build Maven
# Utilise l'image officielle Maven avec JDK 17
# -----------------------------------------------------------
FROM maven:3.9-eclipse-temurin-17 AS builder

# Répertoire de travail dans le conteneur de build
WORKDIR /build

# On copie d'abord le pom.xml seul pour profiter du cache Docker
# (les dépendances Maven ne sont re-téléchargées que si pom.xml change)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Puis on copie le code source et on compile
COPY src ./src
RUN mvn package -B -DskipTests

# -----------------------------------------------------------
# ÉTAPE 2 : Image d'exécution (JRE uniquement, plus légère)
# eclipse-temurin:17-jre est bien plus petit que le JDK complet
# -----------------------------------------------------------
FROM eclipse-temurin:17-jre

WORKDIR /app

# On copie uniquement le fat-jar produit par l'étape de build
COPY --from=builder /build/target/gestion-etudiants.jar ./app.jar

# Variables d'environnement par défaut (surchargées par docker-compose)
ENV DB_HOST=db \
    DB_PORT=3306 \
    DB_NAME=gestion_etudiants \
    DB_USER=root \
    DB_PASSWORD=rootpassword

# L'application Swing nécessite un affichage graphique.
# En mode conteneur pur, elle peut être utilisée comme backend
# ou avec du X11 forwarding (voir README).
# EXPOSE n'est pas nécessaire ici (pas de port réseau exposé par Swing).

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
