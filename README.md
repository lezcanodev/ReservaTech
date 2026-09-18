# ReservaTech independiente

Java 20, Maven 3.9.x y PostgreSQL local. Sin Docker ni proyecto padre.
Compatible con el contrato UDP JSON de ProyectoJava.rar (el archivo con ConsultaClimaController, ServicioConsultaClima y ClimaTechDAO).

## Ejecutar

1. Descomprimí en una carpeta nueva. Abrí PowerShell en ReservaTech, donde está pom.xml.
2. Comprobá java -version y mvn -version: Maven debe usar el JDK 20.
3. Compilá:

```powershell
mvn clean package
```

4. Con PostgreSQL iniciado y tu base reservatech disponible, configurá y ejecutá:

```powershell
$env:DB_PASSWORD="TU_PASSWORD"
$env:CLIMATECH_HOST="192.168.1.50"
$env:CLIMATECH_UDP_PORT="5001"
java -jar target/reservatech-1.0.0.jar
```

Usá localhost si ClimaTech está en tu misma PC; de lo contrario, la IP de tu compañero.
Él debe iniciar el ClimaTech original y permitir UDP 5001 desde tu equipo.
El error del servidor TCP de aquel proyecto es independiente del servicio UDP: verificá que UDP siga activo.
Este proyecto no modifica ni inicia ClimaTech.

5. En otra terminal en ReservaTech:

```powershell
java -cp target/reservatech-1.0.0.jar py.una.reservatech.client.ReservaTechClient
```

Comandos:

```text
LISTAR_CANCHAS
LISTAR_DISPONIBILIDAD|1|AAAA-MM-DD
CONSULTAR|1|AAAA-MM-DD|18:00|19:00
RESERVAR|1|AAAA-MM-DD|18:00|19:00|Juan Perez
```

Usá una fecha entre hoy y los próximos seis días.
No uses el ClimaTech de texto separado por barras de la entrega anterior.

## Base existente

Podés conservar la base reservatech que ya funciona, incluidas las columnas latitud, longitud, fecha_alquiler, hora_inicio y hora_fin agregadas en la conversación.
Si empezás desde cero, creá la base reservatech en pgAdmin y la aplicación creará las tablas.
El esquema de referencia está en database/reservatech_schema.sql.
Variables opcionales: DB_HOST (localhost), DB_PORT (5432), DB_USER (postgres), RESERVATECH_DB_NAME (reservatech).
Las variables se configuran en la terminal que inicia el servidor.

## Contrato de ClimaTech original

Solicitud UDP, puerto 5001:

```json
{"servicio":"clima_actual","ubicacion":{"latitud":-25.2637,"longitud":-57.5759},"unidad_temperatura":"celsius"}
```

Respuesta:

```json
{"ubicacion":"Estación Asunción Centro","fecha_hora_medicion":"2026-09-17 12:00:00.0","temperatura":28.5,"sensacion_termica":30.0,"condicion":"Despejado","probabilidad_lluvia":10}
```

Errores: {"error":"mensaje"}. Tiempo de espera predeterminado: 10 segundos (CLIMATECH_TIMEOUT_MS).
No requiere TCP 5002 ni acceso de ReservaTech a la base climatech.
El cliente admite números enteros y decimales y envía coordenadas Double, como requiere el controlador original.
ClimaTech selecciona la estación por cercanía; no devuelve id_estacion. En consultas_clima.id_estacion_clima se conserva la referencia configurada de la cancha, no un ID confirmado por el servicio.
La salida TCP muestra UBICACION_CLIMA y FECHA_MEDICION.

El clima es la última medición almacenada, no un pronóstico para el horario reservado. El seed original genera valores aleatorios; un rechazo por lluvia o tormenta puede ser correcto.

## Pruebas

mvn test ejecuta pruebas del contrato JSON mediante un servidor UDP simulado, números enteros, acentos, respuesta de error, respuesta incompleta y timeout.
Estas pruebas no sustituyen la integración con PostgreSQL y el servidor real de tu compañero.
El entorno de preparación tiene Java 17; no se validó aquí Maven con JDK 20. El pom configura release 20.
