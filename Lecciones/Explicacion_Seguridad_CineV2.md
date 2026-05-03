# 📘 Documento de Análisis: Arquitectura y Acceso a Datos (Cine V2)

Este documento detalla el diseño técnico y la implementación del sistema de gestión de cine, analizando la arquitectura por capas, el mapeo de datos (ORM), el uso de DTOs y la seguridad basada en JWT.

---

## 1. 🏗️ Arquitectura por Capas

La aplicación sigue una arquitectura limpia dividida en capas de responsabilidad única, lo que facilita el mantenimiento y la escalabilidad:

*   **Capa de Controlador (`controlador`)**: Es el punto de entrada de las peticiones HTTP. No contiene lógica de negocio; su función es recibir peticiones, validar entradas básicas y delegar la ejecución a la capa de servicio. Devuelve siempre **DTOs** para proteger la estructura interna.
*   **Capa de Servicio (`servicio`)**: Aquí reside la lógica de negocio. Es la capa encargada de orquestar las operaciones, gestionar transacciones (`@Transactional`) y utilizar los mappers para transformar entidades en DTOs y viceversa.
*   **Capa de Repositorio (`repositorio`)**: Utiliza **Spring Data JPA**. Define interfaces que extienden de `JpaRepository`, permitiendo realizar operaciones CRUD y consultas complejas de forma declarativa sin escribir SQL manualmente.
*   **Capa de Dominio/Entidad (`modelo`)**: Contiene las clases que representan las tablas de la base de datos. Es el corazón del sistema ORM.
*   **Capa de Seguridad (`security`)**: Gestiona la autenticación y autorización mediante filtros y configuración centralizada.

---

## 2. 🔄 DTOs y Mappers

Para cumplir con las buenas prácticas de desarrollo de APIs, se ha implementado un sistema de desacoplamiento:

*   **DTOs (Data Transfer Objects)**: Se utilizan clases específicas (como `UsuarioOutputDTO` o `LoginRequestDTO`) para transferir solo la información necesaria entre el cliente y el servidor. Esto evita problemas como la recursividad infinita en JSON y oculta campos sensibles (como la contraseña).
*   **Mappers**: He implementado mappers manuales (o mediante MapStruct si aplica) que centralizan la lógica de conversión. Por ejemplo, `UsuarioMapper` convierte un objeto `Usuario` de la base de datos en un `UsuarioOutputDTO` legible para el frontend.

---

## 3. 🗺️ Mapeo Objeto-Relacional (ORM)

La persistencia se gestiona con **Hibernate/JPA**. Los puntos clave son:

*   **Anotaciones de Mapeo**: Uso de `@Entity` para definir tablas y `@Id` con `@GeneratedValue` para la gestión automática de claves primarias.
*   **Relaciones**:
    *   **OneToMany / ManyToOne**: Por ejemplo, una `Pelicula` tiene muchas `Funciones`.
    *   **ManyToMany**: Un `Usuario` puede tener varios `Roles`, gestionado mediante una tabla intermedia `usuario_rol` definida con `@JoinTable`.
*   **Carga de Datos (Fetch Type)**: Se utiliza `FetchType.EAGER` en roles para asegurar que siempre estén disponibles al autenticar, y `LAZY` en relaciones pesadas para optimizar el rendimiento.

---

## 4. 🔐 Seguridad y Autenticación JWT

El sistema de seguridad es robusto y sigue el estándar de la industria:

*   **BCrypt**: Las contraseñas se encriptan antes de guardarse en la BD en `UsuarioService`. Nunca se almacena texto plano.
*   **Stateless JWT**:
    *   Al hacer login, el servidor genera un token firmado con una clave secreta.
    *   Este token contiene el email y los roles del usuario.
    *   El cliente debe enviar este token en el header `Authorization: Bearer <token>` para cada petición protegida.
*   **JwtAuthenticationFilter**: Un filtro intercepta cada petición, valida la firma del token y carga el contexto de seguridad si es válido.

---

## 5. 🐳 Entorno de Base de Datos (Docker)

Para garantizar que el proyecto funcione en cualquier entorno sin configuraciones locales complejas, se incluye un archivo `docker-compose.yml`. Este levanta un contenedor de **PostgreSQL** con:
*   Persistencia de datos mediante volúmenes.
*   Configuración automática de credenciales (`cine_user` / `cine_password`).
*   Acceso inmediato en el puerto `5432`.

---

## 🧪 Guía para Pruebas (Postman)

En el archivo `Lecciones/Postman_Cine_V2.json` se incluyen los tests para:
1.  **Registro de Usuario**: Comprobar en la BD que el registro funciona.
2.  **Login**: Obtener el token JWT.
3.  **CRUD Protegido**: Intentar crear una película sin token (403) y con token de Admin (201).
4.  **Validación de Roles**: Un usuario con rol `USER` no puede acceder a rutas de `ADMIN`.

---
*Este documento forma parte de la entrega RA6_AD.*
