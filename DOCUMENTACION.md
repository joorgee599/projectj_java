# Documentación de Arquitectura de Dominio (Estándar Hexagonal)

Este documento sirve como una guía exhaustiva para los desarrolladores que trabajan en cualquier dominio (módulo) dentro del proyecto. Describe la arquitectura del **Estándar Hexagonal**, las convenciones de nomenclatura y los patrones técnicos que garantizan una base de código escalable y mantenible.

---

## 🏗️ Visión General Arquitectónica

![Hexagonal Architecture](hexagonal_architecture.svg)

El proyecto está construido sobre la **Arquitectura Hexagonal** (Puertos y Adaptadores). El objetivo principal es proteger la **Capa de Dominio** (Lógica de Negocio) de influencias externas como frameworks, bases de datos o detalles de la interfaz de usuario.

### 🧩 Estructura de Alto Nivel (Mermaid)

```mermaid
graph TD
    subgraph "Capas Externas (Infraestructura)"
        API[API / Controladores]
        DB[(Base de Datos / Persistencia)]
        EXT[APIs Externas / Módulos]
    end

    subgraph "Núcleo de Aplicación"
        UC[Casos de Uso / Interfaces]
        SVC[Servicios / Implementación]
    end

    subgraph "Capa de Dominio"
        MODEL[Modelos de Dominio / POJOs]
        PORTS[Puertos / Interfaces]
        EXC[Excepciones]
    end

    %% Flujo
    API --> UC
    UC --- SVC
    SVC --> MODEL
    SVC --> PORTS
    PORTS --> DB
    PORTS --> EXT
    SVC -.-> EXC
```

---

## 📂 Estructura de Carpetas y Responsabilidades

Cada módulo (ej., `products`, `users`, `brands`) debe seguir exactamente esta estructura de carpetas:

```text
{dominio}/
├── api/                             # Capa de Entrada (REST / API)
│   ├── controller/                  # Controladores REST
│   ├── dto/                         # Objetos de Transferencia de Datos (DTOs)
│   │   ├── request/                 # Récords de Petición
│   │   └── response/                # Récords de Respuesta (Inmutables)
│   ├── handler/                     # Manejadores de Excepciones (Mapeo Global)
│   └── mapper/                      # Mapeadores de API (Dominio <-> Petición/Respuesta)
├── application/                     # Capa de Aplicación (Orquestación)
│   ├── service/                     # Implementaciones de Servicios
│   └── usecase/                     # Interfaces de Casos de Uso (Puertos de Entrada)
├── domain/                          # Capa de Dominio (Lógica de Negocio)
│   ├── exception/                   # Excepciones de Dominio y Mensajes de Error
│   ├── model/                       # Modelos de Dominio (POJOs)
│   └── port/                        # Puertos de Dominio (Definición de Salidas)
│       └── out/                     # Interfaces de Puertos de Salida
└── infrastructure/                  # Capa de Infraestructura (Detalles)
    └── persistence/                 # Lógica de Persistencia
        ├── adapter/                 # Adaptadores Hexagonales (Entrada/Primarios)
        ├── entity/                  # Entidades JPA (Mapeo de Base de Datos)
        ├── mapper/                  # Mapeadores de Persistencia (Dominio <-> Entidad)
        └── repository/              # Interfaces de Repositorio de Spring Data
```

---

## 🛠️ Componentes y Estructura del Código

### 1. Capa de Dominio (`domain/`)
El "Corazón" del sistema. Nunca debe depender de la infraestructura o frameworks (excepto utilidades como Lombok).

- **Modelos (`model/`)**: POJOs simples que representan el estado.
    - *Ejemplo:* `Product.java` con atributos como `id`, `name`, `price`.
- **Puertos (`port/out/`)**: Interfaces que definen qué necesita hacer el dominio, pero no cómo.
    - *Ejemplo:* `ProductRepositoryPort` define `findAll()`.
- **Excepciones (`exception/`)**: 
    - **Clase de Excepción**: Extiende `RuntimeException`, generalmente contiene un `HttpStatus`.
    - **Mensajes de Excepción**: Enums con mensajes legibles para humanos.

### 2. Capa de Aplicación (`application/`)
El coordinador de la lógica.

- **Casos de Uso (`usecase/`)**: Interfaces que representan una acción (Puertos de Entrada).
    - *Ejemplo:* `ListProductsUseCase` define la acción de negocio de listado.
- **Servicios (`service/`)**: Implementaciones de Casos de Uso. Coordinan modelos y llaman a puertos.
    - **Regla Crítica**: Los servicios NO deben importar repositorios directamente; deben llamar a un `Port` local.

### 3. Capa de Infraestructura (`infrastructure/`)
La implementación de los detalles técnicos.

- **Entidad de Persistencia (`entity/`)**: Clases JPA anotadas con `@Entity`.
- **Adaptadores (`adapter/`)**: Implementan los Puertos de Dominio utilizando tecnologías específicas (ej., Spring Data JPA).
- **Mapeadores (`mapper/`)**: Se utilizan librerías como MapStruct para convertir entre `Entidad <-> Dominio`.

### 4. Capa de API (`api/`)
La interfaz para el mundo exterior.

- **Controladores (`controller/`)**: Exponen endpoints REST.
- **DTOs (`dto/`)**: 
    - **Peticiones (Requests)**: Objetos validados para datos entrantes.
    - **Respuestas (Responses)**: **Records** de Java para inmutabilidad y rendimiento.
- **Mapeadores (`mapper/`)**: Convierten `Dominio <-> Respuesta/Petición`.

---

## 🔄 Flujo de Interacción (Flujo de Datos)

Este diagrama muestra cómo viajan los datos a través de las capas cuando se realiza una petición GET:

```mermaid
sequenceDiagram
    participant Cliente
    participant Controlador
    participant MapperAPI as API Mapper
    participant Servicio
    participant Port as Puerto de Dominio
    participant Adaptador as Adaptador de Infraestructura
    participant DB as Base de Datos

    Cliente->>Controlador: GET /api/v1/{dominio}
    Controlador->>Servicio: llamar useCase.execute()
    activate Servicio
    Servicio->>Port: llamar repositoryPort.findAll()
    Port->>Adaptador: implementación
    Adaptador->>DB: Consulta SQL
    DB-->>Adaptador: List<Entity>
    Adaptador->>Servicio: retornar List<DomainModel>
    deactivate Servicio
    Controlador->>MapperAPI: toResponseList(domainModels)
    MapperAPI-->>Controlador: List<ResponseRecord>
    Controlador-->>Cliente: 200 OK (ApiReturn)
```

---

## 📏 Convenciones de Nomenclatura

1.  **Paquetes**: Nombres en singular (ej., `service`, `port`, `mapper`).
2.  **Modelos de Dominio**: Sustantivo en singular (ej., `User`, `Product`).
3.  **Entidades de Persistencia**: Sufijo `JpaEntity` o `Entity` (ej., `ProductJpaEntity`).
4.  **Casos de Uso**: Sufijo `UseCase` (ej., `CreateUserUseCase`).
5.  **Adaptadores**: Sufijo `Adapter` (ej., `UserRepositoryAdapter`).
6.  **Puertos**: Sufijo `Port` (ej., `BrandPort`).
7.  **DTOs**: Sufijo `Request` o `Response` (ej., `LoginResponse`).

---

## � Comunicación entre Dominios (Interacción de Módulos)

Cuando un dominio necesita información de otro, sigue el **Patrón de Desacoplamiento**. El Dominio A nunca habla directamente con la lógica o BD del Dominio B.

```mermaid
graph LR
    subgraph Domain_A["Dominio A (ej., Productos)"]
        ServiceA[Servicio A]
        PortA[Puerto de Salida A]
    end

    subgraph Domain_B["Dominio B (ej., Categorías)"]
        UseCaseB[Caso de Uso Entrada B]
        ServiceB[Servicio B]
    end

    subgraph Infrastructure_Adapter["Capa de Infraestructura"]
        Adapter[Adaptador A -> B]
    end

    %% Flujo de Interacción
    ServiceA --> PortA
    PortA --> Adapter
    Adapter --> UseCaseB
    UseCaseB --> ServiceB
```

> [!IMPORTANT]
> Este patrón garantiza que si el Módulo B cambia su persistencia interna o estructura, el Módulo A no se verá afectado siempre que se respete la interfaz del Caso de Uso.

---

## 🔄 Ciclo de Vida del Objeto de Dominio (Diagrama de Estados)

La mayoría de los objetos de dominio siguen un ciclo de vida de estado administrado. Este diagrama representa el flujo estándar para una entidad de negocio (como un Producto o un Usuario):

```mermaid
stateDiagram-v2
    [*] --> Draft: Creación Inicial (Inactivo)
    Draft --> Active: Publicado / Verificado
    Active --> Active: Actualización (Stock, Precio, Nombre)
    Active --> OutOfStock: stock == 0
    OutOfStock --> Active: stock > 0
    Active --> Deleted: Borrado Lógico
    OutOfStock --> Deleted: Borrado Lógico
    Deleted --> [*]: Purga Permanente
```

---

## 🔍 Patrones Técnicos Estándar

### 1. Inmutabilidad con Java Records
Utilizamos **Java Records** para todos los DTOs de respuesta. Esto asegura que los datos no puedan ser modificados una vez que salen de la capa de servicio, evitando efectos secundarios.
```java
public record ProductResponse(Long id, String name, BigDecimal price) {}
```

### 2. MapStruct para Mapeos Limpios
Para evitar el código repetitivo manual (getters/setters), usamos **MapStruct**.
- **Interfaces**: Definen el contrato de mapeo.
- **Modelo de Componente**: Establecido en "spring" para inyección de dependencias.
```java
@Mapper(componentModel = "spring")
public interface ProductApiMapper {
    ProductResponse toResponse(Product domain);
}
```

### 3. Patrón Builder (Lombok)
Para la creación de objetos complejos, usamos `@Builder`. Esto es especialmente útil en Modelos de Dominio y DTOs de Petición.
```java
Product model = Product.builder()
    .name("Nueva Laptop")
    .price(new BigDecimal("1200"))
    .build();
```

---

## �💡 Material de Apoyo para Desarrolladores

- **Comunicación entre Dominios**: Si el módulo A necesita el módulo B, el módulo A define un `Port` en su dominio, y la infraestructura del módulo A tiene un adaptador que llama al `UseCase` del módulo B.
- **Uso de Records**: Preferir siempre `record` para DTOs para asegurar la integridad de los datos.
- **Flujo de Dependencias**: Siempre apunta **Hacia Adentro**. Infraestructura -> Dominio. Nunca Dominio -> Infraestructura.
- **Manejo de Errores**: Utilizar el paquete `domain/exception` para definir errores específicos del negocio que el `api/handler` traducirá luego a respuestas HTTP estandarizadas.
