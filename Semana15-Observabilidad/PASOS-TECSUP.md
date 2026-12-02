# Semana 15: Observabilidad (Actuator, Prometheus y Grafana)

Los 7 servicios ya tienen Actuator, `micrometer-registry-prometheus` y el bloque `management` en su yml.
Falta ejecutar Prometheus y conectar Grafana.

## 1. Bases de datos (MySQL de XAMPP)
Ejecutar en SQLyog:

```sql
CREATE DATABASE IF NOT EXISTS bd_categoria_dev;
CREATE DATABASE IF NOT EXISTS bd_producto_dev;
CREATE DATABASE IF NOT EXISTS bd_cliente_dev;
CREATE DATABASE IF NOT EXISTS bd_pedido_dev;
```

Las tablas las crea JPA al levantar cada servicio.

## 2. Levantar los servicios en IntelliJ (en este orden)
1. `ConfigServerApplication` (8888) - necesita internet, lee la configuracion de GitHub (`config-repo-LAB14-WEB`)
2. `EurekaServerApplication` (8761)
3. `CategoriaServiceApplication` (8082)
4. `ProductoServiceApplication` (8083)
5. `ClienteServiceApplication` (8081)
6. `PedidoServiceApplication` (8084)
7. `GatewayServiceApplication` (8080)

Probar: `http://localhost:8083/actuator`, `http://localhost:8083/actuator/health`,
`http://localhost:8083/actuator/metrics` y `http://localhost:8083/actuator/prometheus`.

## 3. Prometheus
1. Descargar `prometheus-3.16.0.windows-amd64.zip` de https://prometheus.io/download/ y descomprimirlo en `C:\Prometheus`.
2. Reemplazar `C:\Prometheus\prometheus.yml` por el `prometheus.yml` de esta carpeta (tiene un job por servicio).
3. En una consola:
   ```
   cd C:\Prometheus
   prometheus.exe --config.file=prometheus.yml
   ```
4. Abrir `http://localhost:9090`, ejecutar la consulta `up` y revisar `http://localhost:9090/targets` (los servicios deben salir en UP).

## 4. Grafana
1. Instalar Grafana para Windows y abrir `http://localhost:3000` (admin / admin, pide cambiar la clave).
2. Connections -> Data sources -> Add data source -> Prometheus.
3. URL: `http://localhost:9090` -> Save & test (debe decir "Successfully queried the Prometheus API").
4. Explore -> consulta `up` para ver los servicios.

Nota: los `GET /{id}` de cliente, categoria y producto tienen las demoras de la semana 14 (5 y 10 segundos).
