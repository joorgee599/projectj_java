# 🔄 Flujo de Petición - Arquitectura Hexagonal

## Ejemplo: GET /api/v1/products (Listar Productos)

Este documento describe el flujo completo de una petición HTTP desde que llega al servidor hasta que retorna la respuesta al cliente.

---

## 📥 FLUJO DE IDA (Cliente → Base de Datos)

```text
[Cliente HTTP]
    │
    │ GET /api/v1/products
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🌐 CAPA API (Entry Layer)                                              │
│ Ubicación: app/products/api/controller/                                │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ProductController.java (@RestController)                              │
│  ├─ @GetMapping                                                        │
│  ├─ Método: listProducts()                                             │
│  │                                                                      │
│  ├─ 📥 RECIBE:                                                         │
│  │   └─ HttpServletRequest (implícito)                                │
│  │                                                                      │
│  ├─ 🔧 PROCESA:                                                        │
│  │   └─ listProductsUseCase.executeEnriched()                         │
│  │                                                                      │
│  └─ 📤 RETORNA:                                                        │
│      └─ ResponseEntity<ApiReturn<List<ProductResponse>>>              │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ Llama a listProductsUseCase.executeEnriched()
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ ⚙️ CAPA APPLICATION (Orchestration)                                     │
│ Ubicación: app/products/application/                                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ListProductsUseCase.java (Interface - Inbound Port)                   │
│  ├─ Método: List<ProductResponse> executeEnriched()                   │
│  └─ Contrato de entrada a la lógica de negocio                        │
│                                                                         │
│      │ implementado por                                                │
│      ▼                                                                  │
│                                                                         │
│  ProductService.java (@Service)                                        │
│  ├─ implements ListProductsUseCase                                     │
│  ├─ Método: executeEnriched()                                          │
│  │                                                                      │
│  ├─ 📥 RECIBE:                                                         │
│  │   └─ void (sin parámetros)                                         │
│  │                                                                      │
│  ├─ 🔧 PROCESA (Lógica de Negocio):                                   │
│  │   ├─ 1️⃣ List<Product> products = repositoryPort.findAll()         │
│  │   ├─ 2️⃣ Set<Long> categoryIds = extrae IDs de categorías          │
│  │   ├─ 3️⃣ Set<Long> brandIds = extrae IDs de marcas                 │
│  │   ├─ 4️⃣ Map<Long,String> categoryNames = categoryPort.obtener...  │
│  │   ├─ 5️⃣ Map<Long,String> brandNames = brandPort.obtener...        │
│  │   └─ 6️⃣ Construye List<ProductResponse> enriquecida               │
│  │                                                                      │
│  └─ 📤 RETORNA:                                                        │
│      └─ List<ProductResponse> (DTO con datos enriched)                │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ 1️⃣ Llama a repositoryPort.findAll()
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🏛️ CAPA DOMAIN (Business Logic)                                        │
│ Ubicación: app/products/domain/                                        │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ProductRepositoryPort.java (Interface - Outbound Port)                │
│  ├─ Contrato hacia la infraestructura                                  │
│  ├─ Método: List<Product> findAll()                                   │
│  │                                                                      │
│  ├─ 📥 RECIBE:                                                         │
│  │   └─ void                                                           │
│  │                                                                      │
│  └─ 📤 RETORNA:                                                        │
│      └─ List<Product> (modelo de dominio puro)                        │
│                                                                         │
│  ┌─────────────────────────────────────────────────────┐              │
│  │ Product.java (Domain Model - POJO)                  │              │
│  │ ├─ Sin anotaciones de framework                     │              │
│  │ ├─ Lógica de negocio pura                          │              │
│  │ └─ Atributos: id, name, price, categoryId, etc.    │              │
│  └─────────────────────────────────────────────────────┘              │
│                                                                         │
│  CategoryPort.java (Interface - Outbound Port)                         │
│  └─ Map<Long,String> obtenerNombresPorIds(Set<Long> ids)              │
│                                                                         │
│  BrandPort.java (Interface - Outbound Port)                            │
│  └─ Map<Long,String> obtenerNombresPorIds(Set<Long> ids)              │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ implementado por
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🔧 CAPA INFRASTRUCTURE (Technical Details)                             │
│ Ubicación: app/products/infrastructure/persistence/                    │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ProductRepositoryAdapter.java (@Component)                            │
│  ├─ implements ProductRepositoryPort                                   │
│  ├─ Ubicación: infrastructure/persistence/adapter/inbound/            │
│  │                                                                      │
│  ├─ Método: findAll()                                                  │
│  │                                                                      │
│  ├─ 🔧 PROCESA:                                                        │
│  │   ├─ 1️⃣ List<ProductJpaEntity> entities = repository.findAll()    │
│  │   ├─ 2️⃣ Mapea cada entity a Product usando mapper.toDomain()      │
│  │   └─ 3️⃣ Retorna List<Product>                                      │
│  │                                                                      │
│  ├─ Dependencias inyectadas:                                           │
│  │   ├─ SpringDataProductRepository                                    │
│  │   └─ ProductPersistenceMapper                                       │
│  │                                                                      │
│  └─ 📤 RETORNA:                                                        │
│      └─ List<Product> (modelo de dominio)                             │
│                                                                         │
│      ├──────────────────────────────────────────────┐                  │
│      │                                              │                  │
│      ▼                                              ▼                  │
│                                                                         │
│  CategoryAdapter.java (@Component)      BrandAdapter.java (@Component) │
│  ├─ implements CategoryPort             ├─ implements BrandPort       │
│  ├─ Ubicación: adapter/outbound/        └─ Ubicación: adapter/out...  │
│  └─ Consulta a microservicio/tabla de categorías/marcas               │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ Llama a repository.findAll()
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🗄️ CAPA PERSISTENCE (Spring Data)                                      │
│ Ubicación: infrastructure/persistence/repository/                      │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  SpringDataProductRepository.java (@Repository)                        │
│  ├─ extends JpaRepository<ProductJpaEntity, Long>                     │
│  ├─ Método: findAll() (heredado de JpaRepository)                     │
│  │                                                                      │
│  ├─ 🔧 PROCESA:                                                        │
│  │   └─ Ejecuta query SQL: SELECT * FROM products                     │
│  │                                                                      │
│  └─ 📤 RETORNA:                                                        │
│      └─ List<ProductJpaEntity> (entidades JPA)                        │
│                                                                         │
│  ┌─────────────────────────────────────────────────────┐              │
│  │ ProductJpaEntity.java (@Entity)                     │              │
│  │ ├─ @Table(name = "products")                        │              │
│  │ ├─ Anotaciones JPA: @Id, @Column, etc.             │              │
│  │ └─ Representa fila de la tabla productos           │              │
│  └─────────────────────────────────────────────────────┘              │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ Ejecuta SQL query
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 💾 BASE DE DATOS (PostgreSQL)                                          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  📊 Tabla: products                                                    │
│  ├─ Columnas: id, name, description, code, price, image,              │
│  │             category_id, brand_id, status, stock, created_at, ...  │
│  │                                                                      │
│  └─ Query ejecutado:                                                   │
│      SELECT * FROM products WHERE deleted_at IS NULL                   │
│                                                                         │
│  📊 Tabla: categories (consultada por CategoryAdapter)                │
│  📊 Tabla: brands (consultada por BrandAdapter)                        │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 📤 FLUJO DE VUELTA (Base de Datos → Cliente)

```text
┌─────────────────────────────────────────────────────────────────────────┐
│ 💾 BASE DE DATOS                                                        │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ 📦 RETORNA: Registros de la tabla (filas)
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🗄️ SpringDataProductRepository                                         │
├─────────────────────────────────────────────────────────────────────────┤
│  📦 Convierte filas → List<ProductJpaEntity>                           │
│     Ejemplo:                                                            │
│     [                                                                   │
│       ProductJpaEntity(id=1, name="Laptop HP", price=1500.00, ...),   │
│       ProductJpaEntity(id=2, name="Mouse Logitech", price=25.50, ...), │
│       ...                                                               │
│     ]                                                                   │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ 📦 List<ProductJpaEntity>
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🔧 ProductRepositoryAdapter                                             │
├─────────────────────────────────────────────────────────────────────────┤
│  🔄 MAPEO: ProductJpaEntity → Product (Domain Model)                   │
│     Usando: ProductPersistenceMapper.toDomain(entity)                  │
│                                                                         │
│     ┌──────────────────────┐          ┌──────────────────────┐         │
│     │ ProductJpaEntity     │          │ Product (Domain)     │         │
│     │ @Entity, @Table      │  ─────>  │ POJO sin anotaciones │         │
│     │ JPA annotations      │          │ Lógica de negocio    │         │
│     └──────────────────────┘          └──────────────────────┘         │
│                                                                         │
│  📦 Retorna: List<Product>                                             │
│     [                                                                   │
│       Product(id=1, name="Laptop HP", categoryId=5, brandId=10, ...),  │
│       Product(id=2, name="Mouse Logitech", categoryId=3, brandId=7, ...)│
│     ]                                                                   │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ 📦 List<Product> (a través de ProductRepositoryPort)
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ ⚙️ ProductService                                                       │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  🔄 ENRIQUECIMIENTO DE DATOS:                                          │
│                                                                         │
│  1️⃣ Recibe: List<Product> del repositoryPort                          │
│  2️⃣ Extrae IDs: Set<Long> categoryIds = {5, 3, ...}                   │
│  3️⃣ Extrae IDs: Set<Long> brandIds = {10, 7, ...}                     │
│                                                                         │
│  4️⃣ Consulta nombres de categorías:                                   │
│     categoryPort.obtenerNombresPorIds({5, 3, ...})                     │
│     → Map<Long, String>: {5="Laptops", 3="Accesorios", ...}            │
│                                                                         │
│  5️⃣ Consulta nombres de marcas:                                       │
│     brandPort.obtenerNombresPorIds({10, 7, ...})                       │
│     → Map<Long, String>: {10="HP", 7="Logitech", ...}                  │
│                                                                         │
│  6️⃣ Construye ProductResponse (DTO enriched):                         │
│     products.stream().map(p -> ProductResponse.builder()               │
│       .id(p.getId())                                                    │
│       .name(p.getName())                                                │
│       .categoryId(p.getCategoryId())                                    │
│       .categoryName(categoryNames.get(p.getCategoryId()))             │
│       .brandId(p.getBrandId())                                          │
│       .brandName(brandNames.get(p.getBrandId()))                       │
│       ...                                                               │
│       .build())                                                         │
│                                                                         │
│  📦 Retorna: List<ProductResponse>                                     │
│     [                                                                   │
│       ProductResponse(                                                  │
│         id=1, name="Laptop HP",                                         │
│         categoryId=5, categoryName="Laptops",                           │
│         brandId=10, brandName="HP",                                     │
│         price=1500.00, ...                                              │
│       ),                                                                │
│       ProductResponse(                                                  │
│         id=2, name="Mouse Logitech",                                    │
│         categoryId=3, categoryName="Accesorios",                        │
│         brandId=7, brandName="Logitech",                                │
│         price=25.50, ...                                                │
│       ),                                                                │
│       ...                                                               │
│     ]                                                                   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ 📦 List<ProductResponse>
    │
    ▼
┌─────────────────────────────────────────────────────────────────────────┐
│ 🌐 ProductController                                                    │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  🎁 ENVUELVE RESPUESTA:                                                │
│     ApiReturn.ok("Products list retrieved successfully", products)     │
│                                                                         │
│  📦 Retorna: ResponseEntity<ApiReturn<List<ProductResponse>>>          │
│     Status: 200 OK                                                      │
│     Body:                                                               │
│     {                                                                   │
│       "success": true,                                                  │
│       "message": "Products list retrieved successfully",                │
│       "data": [                                                         │
│         {                                                               │
│           "id": 1,                                                      │
│           "name": "Laptop HP",                                          │
│           "categoryId": 5,                                              │
│           "categoryName": "Laptops",                                    │
│           "brandId": 10,                                                │
│           "brandName": "HP",                                            │
│           "price": 1500.00,                                             │
│           ...                                                           │
│         },                                                              │
│         ...                                                             │
│       ]                                                                 │
│     }                                                                   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
    │
    │ HTTP Response (JSON)
    │
    ▼
[Cliente HTTP]
Recibe JSON con lista de productos enriquecidos
```

---

## 📋 Resumen de Transformaciones de Datos

```text
Base de Datos (Filas)
    ↓ JPA / Hibernate
ProductJpaEntity (@Entity, con anotaciones JPA)
    ↓ ProductPersistenceMapper.toDomain()
Product (Domain Model - POJO puro)
    ↓ ProductService (enriquece con CategoryPort y BrandPort)
ProductResponse (DTO - record, datos enriched)
    ↓ ApiReturn.ok()
ResponseEntity<ApiReturn<List<ProductResponse>>> (HTTP Response)
    ↓ Jackson (serialización JSON)
JSON (enviado al cliente)
```

---

## 🎯 Principios Arquitectónicos Aplicados

### 1. **Arquitectura Hexagonal (Ports & Adapters)**
```text
Domain (núcleo)
  ├─ Inbound Port: ListProductsUseCase (entrada)
  └─ Outbound Port: ProductRepositoryPort (salida)
       │
       └─ implementado por → ProductRepositoryAdapter (Infraestructura)
```

### 2. **Dependency Inversion Principle**
```text
❌ MAL: Service → Repository (dependencia directa)
✅ BIEN: Service → Port (Interface) ← Adapter → Repository
```

### 3. **Separación de Capas**
- **API**: DTOs (ProductResponse) - datos para presentación
- **Application**: Orquestación de lógica de negocio
- **Domain**: Modelo puro (Product) - sin dependencias de framework
- **Infrastructure**: Detalles técnicos (JPA, BD, APIs externas)

### 4. **Mapeo entre Capas**
```text
Controller → DTO (ProductResponse)
    ↕
Service → Domain Model (Product)
    ↕
Adapter → Entity (ProductJpaEntity)
```

---

## 🔍 Flujo Simplificado (Vista Rápida)

```text
1. Cliente → ProductController
2. Controller → ListProductsUseCase.executeEnriched()
3. UseCase (impl: ProductService) → ProductRepositoryPort.findAll()
4. Port (impl: ProductRepositoryAdapter) → SpringDataProductRepository.findAll()
5. Repository → Database (SELECT * FROM products)
6. Database → Repository: List<ProductJpaEntity>
7. Repository → Adapter: List<ProductJpaEntity>
8. Adapter → Domain: List<Product> (vía mapper)
9. Domain → Service: List<Product>
10. Service → CategoryPort + BrandPort (enrichment)
11. Service → Controller: List<ProductResponse>
12. Controller → Cliente: JSON (200 OK)
```

---

## 📚 Componentes Clave

| Componente | Ubicación | Responsabilidad |
|------------|-----------|-----------------|
| `ProductController` | `api/controller/` | Punto de entrada HTTP |
| `ProductResponse` | `api/dto/response/` | DTO de salida (record) |
| `ListProductsUseCase` | `application/usecase/` | Contrato del caso de uso |
| `ProductService` | `application/service/` | Implementación de lógica de negocio |
| `Product` | `domain/model/` | Modelo de dominio (POJO) |
| `ProductRepositoryPort` | `domain/port/out/` | Contrato hacia persistencia |
| `CategoryPort` | `domain/port/out/` | Contrato hacia categorías |
| `BrandPort` | `domain/port/out/` | Contrato hacia marcas |
| `ProductRepositoryAdapter` | `infrastructure/persistence/adapter/inbound/` | Implementa persistencia |
| `CategoryAdapter` | `infrastructure/adapter/external/` | Implementa consulta externa |
| `BrandAdapter` | `infrastructure/adapter/external/` | Implementa consulta externa |
| `ProductJpaEntity` | `infrastructure/persistence/entity/` | Entidad JPA |
| `SpringDataProductRepository` | `infrastructure/persistence/repository/` | Repository de Spring Data |

---

✅ **Arquitectura limpia, desacoplada y mantenible**
