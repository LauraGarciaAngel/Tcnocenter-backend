# Tcnocenter Backend

API REST de Tcnocenter, una tienda de tecnología especializada en smartphones orientada a ofrecer una experiencia de compra clara y accesible. El proyecto está construido con Java 21, Spring Boot y PostgreSQL, y se encuentra en desarrollo.

## Módulos

- **Catálogo y productos** — consulta paginada con filtros y detalle por variantes combinadas (almacenamiento, RAM y color).
- **Maestros** — marcas, categorías, colores y etiquetas del catálogo.
- **Carrito** — gestión de ítems para usuarios registrados e invitados.
- **Pedidos** — registro de compras con control de stock e historial.
- **Reseñas** — calificaciones y comentarios de productos.
- **Contacto** — recepción y registro de mensajes de los visitantes.
- **Administración** — gestión de productos, variantes y pedidos.

## Tecnologías

- Java 21 y Spring Boot 4.2.0.
- Maven (incluye Maven Wrapper: `mvnw` / `mvnw.cmd`).
- Spring Web MVC y Spring Boot DevTools.
- PostgreSQL.
- springdoc-openapi (Swagger UI) para documentación de la API.

## Estructura del proyecto

```text
.
├── pom.xml                                        # Dependencias y configuración de Maven
├── mvnw / mvnw.cmd                                # Maven Wrapper
├── src/
│   ├── main/
│   │   ├── java/com/tcnocenter/tcnocenter_backend/
│   │   │   ├── TcnocenterBackendApplication.java  # Clase principal de Spring Boot
│   │   │   ├── config/                            # Configuración general (CORS, OpenAPI)
│   │   │   ├── controller/                        # Controladores REST públicos
│   │   │   │   └── admin/                         # Controladores REST de administración
│   │   │   ├── dto/
│   │   │   │   ├── request/                       # DTOs de entrada
│   │   │   │   └── response/                      # DTOs de salida
│   │   │   ├── exception/                         # Excepciones personalizadas y manejo global
│   │   │   ├── mapper/                            # Conversión entre entidades y DTOs
│   │   │   ├── model/
│   │   │   │   ├── entity/                        # Entidades JPA
│   │   │   │   └── enums/                         # Enumeraciones del dominio
│   │   │   ├── repository/                        # Acceso a datos con Spring Data JPA
│   │   │   └── service/                           # Interfaces de lógica de negocio
│   │   │       └── impl/                          # Implementaciones de servicios
│   │   └── resources/
│   │       ├── application.properties             # Configuración de la aplicación
│   │       └── db/migration/                      # Scripts de migración de base de datos
│   └── test/                                      # Pruebas automatizadas
```

### Capas y paquetes

- `controller/` expone los endpoints REST bajo `/api/v1` y delega el trabajo a los servicios.
- `service/` y `service/impl/` concentran las reglas de negocio y el manejo de transacciones.
- `repository/` gestiona las consultas contra PostgreSQL.
- `model/` agrupa las entidades y enumeraciones alineadas con el modelo relacional.
- `dto/` y `mapper/` separan el contrato de la API de las entidades internas de la base de datos.
- `exception/` centraliza el formato de respuestas de error de la API.

## Ejecución local

Requisitos previos: **Java 21** y **PostgreSQL**.

1. Copia `.env.example` como `.env` (no subas `.env` a Git) y configura tus credenciales de PostgreSQL junto con una clave `JWT_SECRET` en Base64 de al menos 32 bytes (256 bits). Puedes generar una clave válida así:

   ```powershell
   # Windows (PowerShell)
   $bytes = New-Object byte[] 32
   [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
   [Convert]::ToBase64String($bytes)
   ```

   ```bash
   # Linux / macOS
   openssl rand -base64 32
   ```

2. Inicia la aplicación:

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Una vez iniciada la aplicación, la documentación interactiva estará disponible en:

- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Frontend relacionado

Sitio publicado del frontend: <https://lauragarciaangel.github.io/Tcnocenter-frontend/>

## Equipo de desarrollo

Integrantes organizados alfabéticamente por nombre:

- Ana Cristina Lizarazo Páez
- Camilo Andres Ospina
- Jhoiner Andretty
- Juan Andres Bohórquez Acevedo
- Laura García Ángel
