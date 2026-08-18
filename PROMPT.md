"¿Mi modelo de abstracción y encapsulamiento en Java previene mutaciones no deseadas del estado del Sensor en un entorno concurrente?"  Sensor.java

Tu modelo tiene un buen punto de partida para encapsulamiento, pero la respuesta a la pregunta de la actividad es: **no, todavía no garantiza que se prevengan mutaciones no deseadas en un entorno concurrente**.

Voy a revisar sin reescribir tu código.

### 1. Encapsulamiento

Tienes:

```text
private String id;
private String ubicacion;
private boolean activo;
```

Esto sí constituye encapsulamiento básico: el estado no puede modificarse directamente desde otras clases.

Pero observa qué ocurre inmediatamente después:

```text
getId()       → permite consultar id
setId(...)    → permite modificar id

getUbicacion()       → permite consultar ubicación
setUbicacion(...)    → permite modificar ubicación

isActivo()       → permite consultar activo
setActivo(...)   → permite modificar activo
```

Aquí aparece la primera inconsistencia arquitectónica.

Pregúntate:

> Si `id` identifica permanentemente a un sensor dentro del sistema, ¿por qué debería existir una operación pública que permita cambiarlo después de construido?

Y otra:

> ¿El hecho de que un atributo sea `private` significa necesariamente que su estado está protegido contra modificaciones indebidas?

La respuesta a la segunda pregunta es **no**. `private` evita acceso directo; no impide que una API pública diseñada incorrectamente permita modificarlo.

### 2. Tu problema principal: mutabilidad

Actualmente tu objeto puede pasar por estados arbitrarios:

```text
Sensor creado
    │
    ├── setId(...)
    ├── setUbicacion(...)
    └── setActivo(...)
    │
    ▼
Estado completamente mutable
```

Ahora piensa en una estación de monitoreo:

```text
EstacionMonitoreo
       │
       └── Sensor
              │
       ┌──────┼──────┐
       ▼      ▼      ▼
     hilo A hilo B hilo C
```

Si varios hilos tienen una referencia al mismo `Sensor`, podrían intentar modificar `activo` simultáneamente.

La pregunta crítica es:

> ¿Qué mecanismo de tu clase garantiza que una lectura de `activo` y una modificación de `activo` sean coordinadas entre hilos?

En tu código, ninguno.

### 3. `private` no equivale a thread-safe

Esta distinción debes dominarla:

```text
Encapsulamiento
    ↓
¿Quién puede acceder al estado?

Concurrencia
    ↓
¿Qué ocurre cuando varios hilos acceden/modifican ese estado
simultáneamente?
```

Son problemas diferentes.

Tu clase tiene:

```text
private
```

pero no tiene un mecanismo explícito de sincronización o coordinación de acceso concurrente.

Por tanto:

```text
private ≠ thread-safe
```

Además, para este laboratorio hay que tener cuidado con no sobrediseñar: la guía pide que analices si tu modelo previene mutaciones no deseadas en concurrencia, pero no especifica que debas convertir `Sensor` en una clase thread-safe. 

### 4. Hay otra decisión más importante: `id`

Hazte esta pregunta:

```text
¿id es una propiedad de identidad
o una propiedad de configuración?
```

Si representa la identidad del sensor dentro del sistema:

```text
Sensor A
id = "S001"
```

y posteriormente:

```text
setId("S999")
```

¿qué pasa con cualquier estructura que haya identificado previamente al sensor como `"S001"`?

Esto puede producir inconsistencias de dominio.

Por eso quiero que determines tú mismo:

> ¿Qué atributos deberían poder cambiar después de construir el objeto y cuáles deberían quedar protegidos?

### 5. `evaluarEstado()` merece una revisión

Tu lógica actual es:

```text
activo == false → "apagado"
activo == true  → "encendido"
```

Pero el dominio posteriormente exige estados críticos basados en las lecturas:

```text
humedad < 20%
temperatura > 38°C
```



Entonces tienes una pregunta arquitectónica importante:

> ¿"encendido/apagado" y "crítico/normal" representan el mismo concepto de estado?

Probablemente no.

Puedes conceptualizarlo así:

```text
Estado operativo
├── activo
└── inactivo

Estado de medición
├── normal
└── crítico
```

Si mezclas ambos conceptos dentro de `evaluarEstado()`, ¿qué debería devolver un sensor activo cuya humedad sea 12%?

```text
"encendido"
```

¿o

```text
"crítico"
```

¿o alguna combinación de ambos?

La especificación de la actividad no resuelve explícitamente esa decisión; por tanto, aquí debes justificar tu diseño en lugar de asumir una única respuesta.

### 6. Evaluación de tu diseño

```text
Encapsulamiento básico       ✓
Atributos privados           ✓
Abstracción                  ✓
Método abstracto             ✓
Herencia preparada           ✓

Control de mutabilidad       ⚠
Identidad del objeto         ⚠
Concurrencia                 ✗ no garantizada
Separación de estados        ⚠
```

Tu siguiente paso no es modificar código.

Respóndeme estas cuatro preguntas:

1. **¿Eliminarías alguno de los tres `set...()`? ¿Cuál y por qué?**

2. **¿Qué atributo consideras identidad del sensor y por qué?**

3. **Si dos hilos ejecutan simultáneamente `setActivo(true)` y `setActivo(false)`, ¿qué valor debería considerarse válido al finalizar y qué mecanismo de tu diseño lo garantiza?**

4. **¿`evaluarEstado()` debería representar el estado operativo (`activo`) o el estado de la medición (`normal/crítico`)? ¿Cómo separarías conceptualmente ambas responsabilidades?**




¿Cómo gestiona Java el despacho dinámico de métodos (Polimorfismo) internamente a diferencia de las tablas virtuales (vtable) de C++ y qué riesgos de memoria desaparecen con el Garbage Collector?"   




Tu implementación ya muestra correctamente la idea de especialización: ambas clases heredan de `Sensor` y sobrescriben `tomarLectura()`. La guía exige precisamente esa relación y el uso de `@Override`. 

Ahora, respecto a tu pregunta sobre despacho dinámico, no te voy a dar una respuesta para copiar como solución de la actividad. Vamos a construirla mediante preguntas.

### 1. El punto clave está en el tipo de referencia

Imagina conceptualmente:

```text
Sensor
  ↑
  │
SensorTemperatura
```

Y luego:

```text
referencia de tipo Sensor
        │
        ▼
objeto real SensorTemperatura
```

Pregunta:

> Si la variable está declarada conceptualmente como `Sensor`, pero el objeto que existe realmente es `SensorTemperatura`, ¿qué implementación debería ejecutarse cuando se invoca `tomarLectura()`?

Si respondes "la de `SensorTemperatura`", acabas de identificar el comportamiento fundamental del **despacho dinámico**.

### 2. Ahora compáralo con C++

En C++ seguramente has visto una estructura conceptual similar:

```text
                 objeto
                   │
                   ▼
                 vptr
                   │
                   ▼
                 vtable
                   │
          ┌────────┴────────┐
          ▼                 ▼
     función virtual    función virtual
```

Pregúntate:

> ¿Java permite que el programador manipule directamente un `vptr` o una `vtable`?

No.

Entonces:

> ¿Qué significa que Java implemente el despacho dinámico sin exponer al programador una `vtable` como mecanismo del lenguaje?

La distinción importante para tu respuesta es:

```text
C++
────────────────────────
virtual
   ↓
mecanismo basado típicamente
en vtable/vptr
   ↓
el compilador/runtime participa
en el despacho


Java
────────────────────────
métodos de instancia
   ↓
despacho dinámico gestionado
por la JVM
   ↓
el programador trabaja con
referencias y tipos
```

No afirmes que "Java no tiene tablas internas". Eso sería demasiado fuerte. La implementación concreta depende de la JVM y puede utilizar distintas estructuras y optimizaciones. Lo importante para tu actividad es que **`vtable` no es una abstracción expuesta por el lenguaje Java**.

### 3. Aplica el concepto directamente a tu código

Tienes:

```text
Sensor
   │
   ├── SensorTemperatura
   │
   └── SensorHumedadSuelo
```

Ambas clases tienen:

```text
tomarLectura()
```

pero cada una proporciona una implementación diferente.

Ahora imagina que `EstacionMonitoreo` solamente conoce:

```text
Sensor
```

y recibe objetos concretos:

```text
Sensor
 ├── SensorTemperatura
 ├── SensorHumedadSuelo
 └── SensorTemperatura
```

Pregunta:

> ¿Necesita `EstacionMonitoreo` hacer una conversión explícita de cada objeto hacia `SensorTemperatura` o `SensorHumedadSuelo` para llamar a `tomarLectura()`?

Si tu respuesta es **no**, ¿qué mecanismo permite que la llamada termine en la implementación correcta?

Ahí tienes el núcleo de tu explicación de polimorfismo.

### 4. Ahora la parte de Garbage Collector

Aquí debes evitar una afirmación incorrecta.

El Garbage Collector **no elimina todos los problemas de memoria**.

Lo que cambia principalmente es quién gestiona la recuperación de objetos que ya no son alcanzables.

Compara conceptualmente:

```text
C++
────────────────
new
 ↓
objeto
 ↓
delete
 ↓
memoria liberada
```

frente a:

```text
Java
────────────────
new
 ↓
objeto
 ↓
ya no existen referencias alcanzables
 ↓
GC puede recuperar memoria
```

Ahora identifica los riesgos que disminuyen o desaparecen gracias a la gestión automática de memoria.

Pregúntate:

> ¿Qué ocurre en C++ si olvidas liberar memoria reservada dinámicamente?

Eso apunta a:

```text
memory leak
```

Otra pregunta:

> ¿Qué ocurre si intentas utilizar memoria después de haberla liberado?

Eso apunta a:

```text
use-after-free
dangling pointer
```

Otra:

> ¿Qué ocurre si liberas dos veces el mismo bloque?

Eso apunta a:

```text
double free
```

Estos son precisamente tipos de errores de gestión manual de memoria que Java evita mediante su modelo de referencias y Garbage Collector.

Pero hay una distinción crítica:

```text
GC
│
├── reduce/elimina ciertos errores
│   de liberación manual
│
└── NO significa
    ├── memoria infinita
    ├── ausencia de leaks lógicos
    ├── ausencia de OutOfMemoryError
    └── ausencia de problemas de rendimiento
```

Por ejemplo, si tu programa conserva referencias innecesarias a objetos, esos objetos siguen siendo alcanzables y el GC no puede considerarlos basura.

### 5. Ahora revisemos tu código

Hay una decisión interesante aquí:

```text
SensorTemperatura
    │
    └── celsius

SensorHumedadSuelo
    │
    └── humedadPct
```

Ambos atributos son privados, lo cual mantiene el encapsulamiento.

Pero fíjate en esta secuencia conceptual:

```text
tomarLectura()
      │
      ▼
modifica celsius/humedadPct
      │
      ▼
getCelsius()/getHumedadPct()
      │
      ▼
otro objeto observa el estado
```

Preguntas de revisión:

1. ¿Qué representa `celsius`: la última lectura registrada o una configuración del sensor?

2. ¿Tiene sentido almacenar la última lectura como estado interno?

3. ¿Qué ocurriría si dos hilos ejecutaran simultáneamente `tomarLectura()` sobre el mismo sensor?

4. ¿Podrías observar una situación donde un hilo lea `celsius` mientras otro está actualizándolo?

5. Si la respuesta es sí, ¿tu implementación actual garantiza consistencia concurrente?

6. ¿La actividad realmente exige resolver concurrencia mediante sincronización, o solamente te pide analizar si existen mutaciones no deseadas? Revisa el enunciado antes de introducir complejidad innecesaria. 

Y una última cuestión importante: `ThreadLocalRandom` es apropiado para generar valores aleatorios por hilo, pero **no convierte automáticamente el objeto `SensorTemperatura` en thread-safe**.

### Tu siguiente ejercicio

Antes de crear `EstacionMonitoreo`, explícame con tus propias palabras estas tres cosas:

```text
1. Referencia Sensor
        ↓
   objeto SensorTemperatura
        ↓
   ¿qué método se ejecuta y por qué?


2. C++ virtual/vtable
        VS
   Java despacho dinámico/JVM


3. Garbage Collector
        ↓
   ¿qué errores de memoria manual
   de C++ deja de tener que gestionar
   explícitamente el programador?
```

Después de eso pasamos al componente más importante de la actividad: `List<Sensor>` y cómo conseguir que `EstacionMonitoreo` procese ambos tipos **sin preguntar qué clase concreta tiene cada sensor**. La guía considera ese punto el Hito 3. 





