# Clase 14 — Divide y vencerás paralelo

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Dos algoritmos que se parten en subproblemas independientes: un ordenamiento
sobre arreglos y un recorrido sobre árboles. En los dos, la estructura de
dividir y vencer es la que permite repartir el trabajo.

## Primitivas disponibles

El paquete `common` (ya incluido) expone:

```scala
import common._

// Ejecuta a y b en paralelo; retorna (resultadoA, resultadoB)
parallel[A, B](a: => A, b: => B): (A, B)

// Version con cuatro ramas paralelas
parallel[A, B, C, D](a: => A, b: => B, c: => C, d: => D): (A, B, C, D)

// Crea una tarea que corre en segundo plano; .join() espera el resultado
task[A](cuerpo: => A): ForkJoinTask[A]
```

## Tipos de árbol disponibles

Definidos en `Arboles.scala` (paquete `taller`):

```scala
sealed trait Arbol[+A]
case class Hoja[+A](valor: A)                          extends Arbol[A]
case class Nodo[+A](izq: Arbol[A], der: Arbol[A])     extends Arbol[A]

// Árbol anotado con el conteo de hojas de cada subárbol (Ejercicio 2)
sealed trait ArbolC[+A]
case class HojaC[+A](valor: A, cuenta: Int)                          extends ArbolC[A]
case class NodoC[+A](izq: ArbolC[A], der: ArbolC[A], cuenta: Int)   extends ArbolC[A]
```

---

## Ejercicio 1 — QuickSort paralelo con control de profundidad

**Archivo:** `Ejercicio1.scala`

Se proveen implementadas las funciones `particionar` y `quickSortSec`.  
El estudiante debe implementar únicamente `quickSortPar`.

### Descripción

Implementar `quickSortPar(xs: Array[Int], profMax: Int, prof: Int): Array[Int]`
usando el enfoque de **divide y vencerás por profundidad y umbral**:

- Si `xs.length <= umbral` **o** `prof >= profMax`: ordena con `quickSortSec`.
- En caso contrario: elige el pivote (`xs(xs.length / 2)`), particiona en tres
  grupos (menores, iguales, mayores), ordena las mitades **en paralelo**
  incrementando `prof`, y concatena los resultados.

**Requisito:** usar `parallel` de `common._` en la rama recursiva.  
Sin `parallel`, el ejercicio no cuenta.

### Pruebas

Implementar en `Ejercicio1Test.scala` al menos **3 pruebas** que verifiquen:

1. Que el resultado es equivalente al de `quickSortSec` para el mismo arreglo.
2. Que `quickSortPar` con `profMax = 0` produce el mismo resultado que `quickSortSec`.
3. Un caso con elementos repetidos.

---

## Ejercicio 2 — Numeración de hojas en paralelo

**Archivo:** `Ejercicio2.scala`

Dado un árbol binario con valores en las hojas, asignar a cada hoja su **número
de orden** en el recorrido de izquierda a derecha: la hoja más a la izquierda
recibe el índice 0, la siguiente el 1, y así sucesivamente.

Este problema tiene **dependencias entre hojas** (cada hoja necesita saber
cuántas hojas hay a su izquierda) pero es **paralelizable** mediante la misma
estructura upsweep/downsweep del scan paralelo visto en clase.

### Funciones a implementar

#### `contarHojas[A](t: Arbol[A]): ArbolC[A]` (análogo al upsweep)

Recorre el árbol de abajo hacia arriba anotando en cada nodo el número total
de hojas en su subárbol.

- `Hoja(v)` → `HojaC(v, 1)`
- `Nodo(l, r)` → recorrer `l` y `r` **en paralelo**, luego:  
  `NodoC(la, ra, cuentaDe(la) + cuentaDe(ra))`

#### `asignarNumeros[A](t: ArbolC[A], inicio: Int): Arbol[Int]` (análogo al downsweep)

Recorre el árbol anotado propagando hacia abajo el índice inicial de cada subárbol.

- `HojaC(v, _)` → `Hoja(inicio)`
- `NodoC(l, r, _)` → recorrer `l` con `inicio` y `r` con `inicio + cuentaDe(l)` **en paralelo**,  
  luego: `Nodo(resL, resR)`

#### `numerarHojas[A](t: Arbol[A]): Arbol[Int]`

Combina las dos fases anteriores comenzando desde el índice 0.

**Requisito:** usar `parallel` de `common._` dentro de `contarHojas` y `asignarNumeros`.  
Sin `parallel`, el ejercicio no cuenta.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
./gradlew test --tests taller.Ejercicio1Test   # solo el ejercicio 1
./gradlew test --tests taller.Ejercicio2Test   # solo el ejercicio 2
```

Las pruebas ya están escritas y arrancan en rojo: su trabajo es ponerlas en
verde. El informe completo queda en
`app/build/reports/tests/test/index.html`.

## Cómo se entrega

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. En la tarea de la sesión en el campus, pegue la dirección de su fork y el
   hash del último commit, que sale con `git rev-parse HEAD`.

La calificación se hace sobre el commit reportado, no sobre lo que esté en el
fork el día de la revisión.

## Restricciones

Este curso trabaja sin estado mutable. Usar `var`, `while`, `return` o
cualquier variable que cambie deja la nota en 3.0 como máximo, aunque todas
las pruebas pasen. Y las versiones paralelas tienen que usar de verdad
`parallel`: una que calcule el resultado correcto de forma secuencial no
resuelve el ejercicio.
