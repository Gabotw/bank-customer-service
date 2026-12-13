# customer-service

Gestión de clientes del banco con **Spring WebFlux + RxJava 3 + MongoDB** (base `customer_db`).

## Reglas de negocio
- Tipos: `PERSONAL` y `BUSINESS`.
- Perfiles: `STANDARD` (ambos), `VIP` (solo personal), `PYME` (solo empresarial).
- Empresarial se registra con `RUC`; personal con `DNI`, `CEX` o `PASSPORT`.
- El número de documento es único.

## Caché de datos maestros (Redis)
`findById` usa el patrón **cache-aside**: primero busca en Redis y, si no está, consulta MongoDB y guarda
el resultado (TTL configurable en `customer.cache.ttl`). Al actualizar se refresca y al eliminar se borra.
Si Redis se cae, el servicio sigue funcionando con MongoDB. Los clientes son los datos maestros que más
consultan `account-service` y `credit-service`.

## Endpoints (`/api/v1/customers`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/` | Listar clientes |
| GET | `/{id}` | Obtener por id |
| GET | `/document/{documentNumber}` | Obtener por documento |
| POST | `/` | Registrar (201) |
| PUT | `/{id}` | Actualizar |
| DELETE | `/{id}` | Eliminar (204) |

Contrato OpenAPI: `src/main/resources/openapi/customer-api.yaml`

## Ejecutar
```bash
mvn spring-boot:run        # requiere config-server y eureka-server levantados
mvn clean verify           # tests + Jacoco + Checkstyle
```

## Ejemplo
```json
POST http://localhost:8080/api/v1/customers
{
  "documentType": "DNI",
  "documentNumber": "12345678",
  "name": "Ana Peru",
  "type": "PERSONAL",
  "profile": "VIP",
  "email": "ana@mail.com",
  "phone": "999888777"
}
```
