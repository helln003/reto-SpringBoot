# Servicio de Facturación — Spring Boot (Reto Spring Avanzado)

API de generación de facturas mejorada con: procesamiento **asíncrono** (v2),
**pruebas unitarias** con JUnit, **autenticación/autorización con JWT** y
**scripts** de arranque/paro con generación de bitácora.

## Requisitos
- Java 21
- Maven (incluido vía wrapper `mvnw` / `mvnw.cmd`)

## Compilar y empaquetar
```bash
./mvnw clean package
```
El jar se genera en `target/facturacion-0.0.1-SNAPSHOT.jar`.

## Ejecutar las pruebas
```bash
./mvnw test
```

## Iniciar / detener con los scripts
```bash
# Linux / Mac
./bin/iniciar.sh
./bin/detener.sh
```
```bat
REM Windows
bin\iniciar.bat
bin\detener.bat
```
El script de inicio ejecuta el jar y guarda la consola en `bin/facturacion.log`.

## Autenticación
Las credenciales son **developer / 12345**.

1. Obtener token:
   ```
   POST /autenticar
   Body (JSON): { "usuario": "developer", "contraseña": "12345" }
   ```
   Devuelve un token JWT (texto plano).

2. Usar el token en el resto de endpoints:
   ```
   Authorization: Bearer <token>
   ```

## Endpoints

| Método | Ruta                       | Requiere token | Descripción                                            |
|--------|----------------------------|:--------------:|--------------------------------------------------------|
| POST   | `/autenticar`              | No             | Genera un token JWT.                                    |
| GET    | `/actuator/health`         | No             | Estado del servicio.                                    |
| POST   | `/v1/factura`              | Sí             | Genera la factura de forma **síncrona** (201).         |
| POST   | `/v2/factura`              | Sí             | Inicia la factura **asíncrona** (202 + header Location).|
| GET    | `/v2/factura/{idFactura}`  | Sí             | Consulta: 200 (lista) / 204 (en proceso) / 404 (no existe). |

## JSON de ejemplo para crear una factura
```json
{
    "cliente": "egarza",
    "direccionCliente": {
        "pais": "MX", "estado": "NUEVO LEON", "municipio": "MONTERREY",
        "ciudad": "MONTERREY", "calle": "Eugenio Garza Sada",
        "numero": "2501 Sur", "telefono": "81 8358 2000", "codigoPostal": "64700"
    },
    "articulos": [
        { "producto": "PANTALON", "cantidad": 2, "precioUnitario": 4.55 },
        { "producto": "CAMISA",   "cantidad": 3, "precioUnitario": 7.88 }
    ]
}
```
