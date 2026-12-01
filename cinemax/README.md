# CineMax — Versión final (Fases 1, 2 y 3)

Proyecto Spring Boot 3 (Java 17) con Thymeleaf, Bootstrap 5 y MySQL, sin Spring Security.
Autores: Nikol Moreno y Daniel Santiago Ortega — UTS 2026.

| Fase | Contenido | Historias | EARS |
|---|---|---|---|
| 1 | Acceso por roles, registro, usuarios, salas y sillas | HU-01 a HU-06 | 01 a 08 |
| 2 | Películas, funciones, cartelera, compra en línea, taquilla y mis boletas | HU-07 a HU-12 | 09 a 16 |
| 3 | Confitería con combos e inventario, validación de ingreso y reportes | HU-13 a HU-16 | 17 a 22 |

Los productos y combos de confitería tienen ilustraciones propias en `static/img/productos/`
(se eligen por el nombre del producto en `ProductoImagenes`). Para usar fotos reales,
reemplace esos archivos o cambie la ruta en esa clase.

Las películas tienen pósteres ilustrados en `static/img/peliculas/` (`PeliculaPosters`): uno propio
para cada película de la cartelera y uno por género (acción, comedia, terror, animación, suspenso,
drama, ciencia ficción, romance) para las nuevas. Si el gerente registra una URL de póster
(https://…), se usa esa imagen real.

Diseño "Gran Gala" con dos temas que se cambian con el botón ☾ / ☀ del menú:
rojo, blanco y dorado (claro) y rojo, negro y dorado (oscuro).

## 1. Base de datos

- **Instalación nueva:** ejecutar `sql/01_DDL_cinemax.sql` y luego `sql/02_DML_cinemax.sql`.
- **Si ya la tiene de fases anteriores:**
  - `sql/03_Fase2_funciones_demo.sql`: funciones para hoy, mañana y pasado mañana (ejecútelo el día de la demostración).
  - `sql/04_Fase3_combos.sql`: combos nuevos y la "Chocolatina" con stock 3 para probar EARS-18.

## 2. Ejecutar

1. En STS: Import → Existing Maven Projects (o reemplazar la carpeta anterior) → Maven → Update Project.
2. Run As → Spring Boot App y abrir http://localhost:8080.

| Rol | Correo | Contraseña | Llega a |
|---|---|---|---|
| Administrador | admin@cinemax.com | cine123 | /admin/usuarios |
| Gerente | gerente@cinemax.com | cine123 | /gerente/funciones |
| Taquillero | taquilla@cinemax.com | cine123 | /taquilla |
| Cajero | cajero@cinemax.com | cine123 | /confiteria |
| Validador | validador@cinemax.com | cine123 | /acceso |
| Cliente | cliente@cinemax.com | cine123 | /cartelera |

## 3. Demostración de la Fase 3

| # | Qué se muestra | Usuario y ruta | EARS |
|---|---|---|---|
| 1 | Vender 2 "Combo pareja": se registra la venta, se muestra el recibo con el cambio y el stock baja de 50 a 48 | Cajero · /confiteria | 17 |
| 2 | Intentar vender 4 "Chocolatina" (stock 3): se rechaza | Cajero · /confiteria | 18 |
| 3 | Ver el inventario con estado Disponible / Bajo / Agotado y reponer unidades | Cajero · /confiteria/productos | 19 |
| 4 | Consultar el código de una boleta: muestra película, sala, silla y estado | Validador · /acceso | 20 |
| 5 | Permitir el ingreso y luego intentar validarla otra vez: "La boleta ya fue utilizada" | Validador · /acceso | 21 |
| 6 | Reporte del día: boletas, ingresos, ocupación por función, confitería y más vendidos | Gerente · /gerente/reportes | 22 |
| 7 | Las pruebas JUnit pasan en verde | Run As → JUnit Test | — |
| 8 | La aplicación corre desde el JAR | `mvn clean package` y `java -jar target/cinemax-0.0.1-SNAPSHOT.jar` | — |

Guion completo sugerido: el gerente programa una función → el cliente compra 2 sillas y anota
los códigos → el taquillero ve esas sillas ocupadas → el cajero vende un combo → el validador
valida un código (y lo rechaza la segunda vez) → el gerente revisa el reporte del día.

## 4. Pruebas unitarias (sin base de datos)

- `RolInterceptorTest`: EARS-01 y EARS-04.
- `BoletaServiceTest`: EARS-13, EARS-14 y EARS-21.
- `ConfiteriaServiceTest`: EARS-17 y EARS-18.

## 5. Estructura

```
src/main/java/com/uts/cinemax/
├── config/       RolInterceptor, WebConfig, DataInitializer
├── controller/   Login, Admin, Cartelera, Gerente, Cliente, Taquilla,
│                 Confiteria, Acceso, MapaSillas
├── service/      BoletaService, ConfiteriaService, ReporteService
├── model/        las 10 entidades
└── repository/   un JpaRepository por entidad
src/main/resources/
├── static/css/cinemax.css   diseño y temas
├── static/js/cinemax.js     tema, total de la compra y cambio
└── templates/    cartelera, cliente/*, taquilla/*, gerente/*, confiteria/*, acceso/*, admin/*…
sql/              01 DDL, 02 DML, 03 funciones de demostración, 04 combos
```

## 6. Publicar en Render (con base de datos en TiDB Cloud)

El proyecto ya trae `Dockerfile`, `.dockerignore` y `.gitignore`. `application.properties` lee la
conexión de las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`, y el puerto de `PORT`.
En tu computador sigue funcionando igual con XAMPP (valores por defecto).

Variables que se configuran en Render:

| Variable | Valor |
|---|---|
| DB_URL | `jdbc:mysql://HOST_DE_TIDB:4000/cinemax_db?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3&serverTimezone=America/Bogota` |
| DB_USER | el usuario de TiDB (tiene la forma `xxxxxxxx.root`) |
| DB_PASSWORD | la contraseña de TiDB |
| SHOW_SQL | false |
| THYMELEAF_CACHE | true |
