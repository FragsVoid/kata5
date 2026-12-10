# Kata 5 - Balanceo de carga con NGINX y Consul

Ingeniería de Software 2 (ULPGC)

Vídeo: https://youtu.be/25qWjp89-jY

## Objetivo

Usar NGINX como punto de entrada con dos rutas, cada una con su propio grupo de réplicas.
Las réplicas se registran en Consul y NGINX las descubre con el DNS SRV de Consul, así que al
parar o arrancar réplicas el reparto cambia sin tocar la configuración ni recargar NGINX.

## Requisitos

- JDK 25 y Maven.
- Docker Desktop (para NGINX y Consul).
- Dependencias del servicio: Javalin 7.2.4, Gson 2.15.0, slf4j-simple y JUnit 5 (tests).
  El cliente no usa dependencias, solo el `HttpClient` del JDK.

## Estructura

```
kata5/
├── pom.xml                 pom padre con los dos módulos
├── fibonacci-service/      réplica del servicio (se arranca varias veces)
├── fibonacci-client/       cliente de prueba
└── load-balancer/
    ├── compose.yaml        Consul y NGINX
    ├── nginx.conf          upstreams y rutas
    └── start.ps1           arranca las 4 réplicas
```

Clases del servicio:

- `Fibonacci`: calcula los `n` primeros términos. `n` va de 1 a 92 para que no se desborde el `long`.
- `Webservice`: Javalin con dos rutas. `/?n=10` devuelve la sucesión en JSON con la cabecera
  `X-Node` (id de la réplica) y `/health` devuelve `OK` para el chequeo de Consul.
- `ConsulRegistration`: registra la réplica en Consul con su id, nombre de servicio, dirección,
  puerto y un chequeo HTTP a `/health` cada 2 s.
- `Main`: recibe `<id> <servicio> <puerto>`, arranca el servicio y lo registra. Si Consul no
  responde, para el servicio.

El cliente (`fibonacci-client`) hace 6 peticiones a cada ruta, muestra qué réplica respondió a
cada una y al final un resumen por réplica.

## Topología

| Componente | Dónde corre | Puerto |
|------------|-------------|--------|
| NGINX 1.28 | Docker | 9090 → 80 |
| Consul 1.20 | Docker | 8500 (HTTP y UI), 8600 (DNS, solo dentro de la red de Docker) |
| Réplicas | Windows (`java -jar`) | 8081 a 8084 |

Las réplicas se anuncian en Consul como `host.docker.internal`, que es como los contenedores
llegan al PC. Consul resuelve ese nombre gracias a `-recursor=127.0.0.11` (el DNS de Docker).

| Ruta pública | Upstream NGINX | Servicio en Consul | Réplicas |
|--------------|----------------|--------------------|----------|
| `/api/v1/fibonacci` | `fibonacci_v1` | `fibonacci-v1` | `v1-1` (8081), `v1-2` (8082) |
| `/api/v2/fibonacci` | `fibonacci_v2` | `fibonacci-v2` | `v2-1` (8083), `v2-2` (8084) |

Cada upstream tiene `zone` y un `server service.consul service=... resolve`. El `resolver`
apunta a `consul:8600` con `valid=2s`, así que NGINX vuelve a preguntar a Consul cada 2 s.

## Cómo ejecutarlo

Desde la carpeta `kata5`, en PowerShell y con Docker Desktop abierto:

1. Compilar (también pasa los tests): panel Maven → `kata5` → Lifecycle → `package`.

2. Arrancar Consul y NGINX:
   ```
   docker compose -f load-balancer/compose.yaml up -d
   ```

3. Arrancar las réplicas (cada una se abre en su ventana):
   ```
   powershell -ExecutionPolicy Bypass -File load-balancer/start.ps1
   ```

4. Ver en http://localhost:8500/ui que los dos servicios tienen sus réplicas en verde y ejecutar
   el `Main` de `fibonacci-client`.

Para apagarlo todo, cerrar las ventanas de las réplicas y:
```
docker compose -f load-balancer/compose.yaml down
```

## Comprobaciones

**Reparto.** Con las 4 réplicas, en v1 responden `v1-1` y `v1-2`, y en v2 `v2-1` y `v2-2`.
Todas devuelven lo mismo para `n=10`:

```
/api/v1/fibonacci -> 200 v1-1 [0,1,1,2,3,5,8,13,21,34]
/api/v1/fibonacci -> 200 v1-2 [0,1,1,2,3,5,8,13,21,34]
...
Summary /api/v1/fibonacci: {v1-1=3, v1-2=3}
```

**Baja.** Al cerrar la ventana de una réplica, Consul la marca en rojo en unos segundos y deja
de salir en el DNS. Su ruta sigue funcionando con la otra réplica y la otra ruta no cambia.
Si se cierran las dos réplicas de un grupo, esa ruta devuelve `502 Bad Gateway` porque NGINX
no tiene a quién mandar la petición.

**Alta.** Con NGINX en marcha se arranca una réplica nueva en el grupo:
```
java -jar fibonacci-service/target/fibonacci-service-1.0.jar v2-3 fibonacci-v2 8085
```
A los pocos segundos empieza a recibir peticiones (y si el grupo estaba caído, la ruta vuelve
a responder 200).

Para ver qué réplicas sanas tiene Consul de un servicio:
```
curl.exe -s "http://localhost:8500/v1/health/service/fibonacci-v1?passing"
```

Entre que una réplica cambia y NGINX se entera pasan unos segundos: el chequeo es cada 2 s y
NGINX guarda la respuesta del DNS 2 s.

`FibonacciTest` prueba el cálculo: los 10 primeros términos, un solo término, el término 92 sin
desbordar, y que `n = 0` y `n = 93` fallan.

## Repeticiones

Cada repetición está en su rama (`develop-rep1`, `develop-rep2`, `develop-rep3`), empieza
borrando el código anterior y termina con merge a `develop` y después a `master`:

1. Despliegue completo con las dos rutas y el cliente.
2. Mismo despliegue; cambian los ids de las réplicas (`v1-a` → `v1-1`, etc.).
3. Mismo despliegue; el puerto público pasa de 8080 a 9090 (hecha en el vídeo).
