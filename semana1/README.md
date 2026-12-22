# Tarea semana 1 — Gestor de reservas de canchas (Java)

Vas a completar un programa de consola que crea, lista y cancela reservas de canchas, y que **rechaza reservas que chocan** con otras. Es la primera versión del sistema que construiremos durante el curso: en la semana 3 este mismo código pasará a ser una API web con Spring Boot.

**Plazo:** antes de la clase de la semana 2. **Tiempo estimado:** 3–4 horas (más el autoestudio).

## Antes de empezar: autoestudio (2–3 h)

Haz esto primero, en orden. Anota tus dudas para la próxima clase.

1. **Java básico** — [dev.java/learn](https://dev.java/learn/): lee "Getting Started", "Language Basics" (variables, operadores, control de flujo) y "Classes and Objects". Si prefieres español, cualquier tutorial de "Java desde cero" que cubra lo mismo sirve.
2. **Git** — [Pro Git](https://git-scm.com/book/es/v2), capítulos 1 y 2: instalar, `init`, `add`, `commit`, `push`.
3. **Repaso de estructuras** — en [VisuAlgo](https://visualgo.net/es) mira "Linked List" (pila y cola). Pregúntate: ¿cuándo conviene una lista y cuándo un diccionario (`Map`)?
4. **Ejemplos de clase** — ejecuta y lee los archivos `E01` a `E10` de la carpeta `ejemplos` (`java E05_Colecciones.java`). El `E10_Capas.java` usa el mismo patrón que esta tarea.

## Requisitos de software

- JDK 17 o superior ([Adoptium Temurin](https://adoptium.net) es gratuito).
- Maven (IntelliJ IDEA Community lo trae incluido).
- IntelliJ IDEA Community o VS Code con "Extension Pack for Java".

## Cómo está organizado el proyecto

```
src/main/java/cl/curso/reservas/
├── App.java                          ← menú de consola (YA HECHO)
├── modelo/Reserva.java               ← datos de una reserva       → TODO 1
├── repositorio/
│   ├── ReservaRepositorio.java       ← interfaz (YA HECHO)
│   └── ReservaRepositorioMemoria.java← guarda en una lista (YA HECHO)
└── servicio/
    ├── ReservaServicio.java          ← reglas de negocio          → TODO 2 y 3
    └── ReservaSolapadaException.java ← (YA HECHO)
src/test/java/...                     ← tests que deben pasar (YA HECHOS)
```

`App` le pide cosas al **servicio**, y el servicio guarda y lee a través del **repositorio**. Cada capa tiene una sola responsabilidad.

## Lo que tienes que hacer

1. **Sube el proyecto a GitHub** en un repositorio llamado `curso-web` (carpeta `semana1`).
2. **TODO 1** — `Reserva.seSolapaCon(otra)`: retorna `true` si las dos reservas son de la misma cancha, el mismo día y sus horarios se cruzan. Una reserva de 10:00 a 11:00 y otra de 11:00 a 12:00 **no** se solapan.
3. **TODO 2** — `ReservaServicio.crear(...)`: crea la reserva y la guarda solo si no se solapa con ninguna existente; si se solapa, lanza `ReservaSolapadaException`.
4. **TODO 3** — `ReservaServicio.listarPorCancha(cancha)`: retorna solo las reservas de esa cancha.
5. **Agrega 1 test propio** en `ReservaServicioTest` para un caso que no esté cubierto (por ejemplo, dos canchas distintas a la misma hora).
6. Haz **al menos 4 commits**, uno por cada paso, con mensajes claros (`Implementa seSolapaCon`).

## Cómo comprobar tu trabajo

```bash
mvn test                 # deben pasar todos los tests (hoy fallan 9: es lo esperado)
mvn compile exec:java    # ejecuta el menú
```

En IntelliJ: clic derecho sobre la carpeta `src/test/java` → *Run 'All Tests'*.

Prueba manual sugerida: crea una reserva en "Fútbol 1" de 10:00 a 11:00 y luego intenta otra de 10:30 a 11:30. Debe aparecer un error.

## Cómo se evalúa

| Criterio | Se espera |
| --- | --- |
| Funciona | Todos los tests pasan, incluido el tuyo |
| Código | Nombres claros, sin código repetido, sin modificar `App` ni el repositorio |
| Git | Al menos 4 commits con mensajes descriptivos |
| Explicación | En la próxima clase explicas en 2 minutos cómo funciona `seSolapaCon` |

## Desafío opcional

Crea `ReservaRepositorioCsv`, que implemente `ReservaRepositorio` guardando las reservas en un archivo `reservas.csv`, y cámbialo en `App` **en una sola línea**. Si lo logras sin tocar el servicio, entendiste la idea más importante de la semana.

## Si los acentos se ven raros en la consola de Windows

Ejecuta `chcp 65001` antes de correr el programa.
