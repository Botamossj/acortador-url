# Acortador de URLs (Opportunity)

Aplicación Java EE multi-módulo (Gradle) para acortar y redirigir URLs.

## Módulos

- **redirect-ejb** — Entidades JPA y DAO (`Codes`)
- **redirect-web** — REST API (`/L`) y codificación/decodificación de URLs cortas
- **redirect-ear** — Empaquetado EAR para despliegue en servidor de aplicaciones (JBoss/WildFly)

## Requisitos

- Java 8+
- Gradle (wrapper incluido: `gradlew.bat`)
- PostgreSQL vía JNDI `java:/OpportunityDS` en el servidor

## Compilar

```bash
gradlew.bat build
```

## API

- `GET /L` — redirección por defecto (fallback)
- Endpoints REST en `ShortController` para crear y resolver URLs cortas
