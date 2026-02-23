# Build
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /build
COPY RainOrShine.java .
RUN javac --release 25 --enable-preview RainOrShine.java

# Prepare
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=builder /build/RainOrShine.class .

# Run
ENTRYPOINT ["java", "--enable-preview", "RainOrShine"]
