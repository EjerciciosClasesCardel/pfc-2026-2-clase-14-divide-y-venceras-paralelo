# Ejercicio 14 — Divide y vencerás paralelo

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Cinco puntos sobre una misma forma de repartir trabajo: partir el problema en
pedazos que no dependen entre sí, resolverlos al tiempo y juntar los
resultados. Los cuatro primeros orquestan el reparto a mano con `parallel`,
sobre arreglos y sobre árboles, y el cuarto lo envuelve en un `aggregate`
propio; el quinto se lo entrega a las colecciones paralelas de Scala, y lo que
queda en manos de quien programa es elegir bien la operación que combina.

## Las piezas

### `parallel`

El paquete `common`, que ya viene en el proyecto, trae la primitiva `parallel`:

```scala
import common._

// Evalúa a y b al tiempo y devuelve la pareja de resultados.
parallel[A, B](a: => A, b: => B): (A, B)
```

Sus parámetros van por nombre: si se evaluaran antes de entrar, no quedaría
nada que repartir.

### Umbral y profundidad

Partir hasta llegar a un solo elemento crea tantas tareas como elementos, y
crear una tarea cuesta más que sumar dos enteros. Por eso el reparto se corta
en algún punto y el resto se resuelve en secuencia. Hay dos formas de cortar y
las dos aparecen en este ejercicio:

- por **umbral**: un segmento de tamaño `umbral` o menor no se parte más;
- por **profundidad**: `prof` cuenta cuántas veces se ha partido, y al llegar
  a `profMax` ya no se parte más.

### Asociatividad

`reduce` combina todos los elementos con una operación binaria `f`. La versión
secuencial va de izquierda a derecha, `f(f(f(a, b), c), d)`; la paralela junta
los resultados de las dos mitades, `f(f(a, b), f(c, d))`. Las dos coinciden
cuando `f` es asociativa: `f(f(x, y), z) = f(x, f(y, z))`. La suma, el
producto, el máximo y la concatenación lo son. La media, `(a + b) / 2`, no: su
resultado paralelo cambia según dónde se parta el arreglo, y una de las
pruebas lo muestra.

### Árboles

`Arboles.scala` define el árbol binario con valores en las hojas y su versión
anotada con conteos:

```scala
sealed trait Arbol[+A]
case class Hoja[+A](valor: A) extends Arbol[A]
case class Nodo[+A](izq: Arbol[A], der: Arbol[A]) extends Arbol[A]

sealed trait ArbolC[+A]
case class HojaC[+A](valor: A, cuenta: Int) extends ArbolC[A]
case class NodoC[+A](izq: ArbolC[A], der: ArbolC[A], cuenta: Int) extends ArbolC[A]
```

### `aggregate`

`foldLeft(z)(f)` recorre con una `f: (B, A) => B` que junta un acumulador con
un elemento. Si se parte la colección en dos mitades, cada una produce un `B`,
y `f` no sabe juntar dos `B`. `aggregate` pide la operación que falta:

```scala
aggregate(z)(seqop: (B, A) => B)(combop: (B, B) => B)
```

Cada segmento se recorre con `seqop` desde `z`, y los resultados de los
segmentos se juntan con `combop`. Para que el resultado no dependa de cómo se
partió la entrada hacen falta tres cosas: `combop` asociativa, `z` neutro de
`combop` y la compatibilidad
`seqop(combop(b1, b2), a) = combop(b1, seqop(b2, a))`. Cuando se cumplen,
`(B, combop, z)` es un monoide.

### `.par`

Con `import scala.collection.parallel.CollectionConverters._`, `xs.par`
convierte un arreglo o una lista en su colección paralela, que reparte por su
cuenta `map`, `filter`, `count`, `reduce` y `aggregate`. En ella `aggregate`
recibe `seqop` y `combop` en la misma lista de parámetros:

```scala
xs.par.aggregate(z)(seqop, combop)
```

`Acumuladores.scala` trae los dos tipos que acumulan en los puntos 4 y 5:

```scala
case class MinMax(minimo: Int, maximo: Int)
case class Conteo(caracteres: Int, palabras: Int,
                  empiezaEnLetra: Boolean, terminaEnLetra: Boolean)
```

## Lo que hay que resolver

Todo va en `app/src/main/scala/taller/Ejercicio.scala`. Las funciones de los
cuatro primeros puntos usan `parallel` de `common`; una versión que ordena,
mapea, cuenta o agrega bien pero en secuencia no resuelve el punto. En el
quinto el reparto lo hace la colección paralela.

### Punto 1: quickSort con umbral y profundidad

```scala
def quickSortPar(xs: Array[Int], profMax: Int, prof: Int): Array[Int]
```

`particionar` y `quickSortSec` ya están escritas: la primera reparte el
arreglo en menores, iguales y mayores que el pivote, y la segunda ordena con
el elemento central como pivote. `quickSortPar` ordena igual, pero las dos
partes que deja el pivote se ordenan al tiempo. El reparto se corta por dos
cotas: si el arreglo tiene `umbralQuickSort` elementos o menos, o si `prof`
llegó a `profMax`, ese tramo se ordena con `quickSortSec`. Cada llamada que sí
parte baja un nivel más de profundidad.

| Llamada | Resultado |
|---|---|
| `quickSortPar(Array(3, 1, 4, 5, 2), 3, 0)` | `Array(1, 2, 3, 4, 5)` |
| `quickSortPar(Array(3, 1, 4, 1, 5, 9, 2, 6, 5), 3, 0)` | `Array(1, 1, 2, 3, 4, 5, 5, 6, 9)` |
| `quickSortPar(Array(5, 3, 8, 1, 9, 2), 0, 0)` | `Array(1, 2, 3, 5, 8, 9)` |
| `quickSortPar(Array(1, 2, 3, 4, 5, 6, 7, 8), 3, 0)` | `Array(1, 2, 3, 4, 5, 6, 7, 8)` |
| `quickSortPar(Array(10, 8, 6, 4, 2, 0), 3, 0)` | `Array(0, 2, 4, 6, 8, 10)` |
| `quickSortPar(Array[Int](), 3, 0)` | `Array()` |
| `quickSortPar(Array(7, 7, 7, 7, 7, 7, 7), 3, 0)` | `Array(7, 7, 7, 7, 7, 7, 7)` |

Hay además dos casos grandes: cien elementos con `profMax = 4`, que tienen que
coincidir con `quickSortSec`, y doscientos con negativos y `profMax = 20`, más
niveles de los que el arreglo alcanza a partir, que tienen que coincidir con
`xs.sorted`. Con `profMax = 0` nada se reparte y el resultado sigue ordenado:
las dos cotas cambian cuánto se reparte, no qué sale.

### Punto 2: `map` y `reduce` sobre segmentos de un arreglo

```scala
def mapPar[A, B: ClassTag](xs: Array[A], i: Int, j: Int, umbral: Int)(f: A => B): Array[B]
def reduceSegmento[A](xs: Array[A], i: Int, j: Int)(f: (A, A) => A): A
def reducePar[A](xs: Array[A], i: Int, j: Int, umbral: Int)(f: (A, A) => A): A
def dotPar(xs: Array[Int], ys: Array[Int], umbral: Int): Int
```

Las tres primeras trabajan sobre el segmento `[i, j)` de `xs`: desde `i`
incluido hasta `j` excluido, así que su tamaño es `j - i`. `mapPar` devuelve
un arreglo nuevo con `f` aplicada a cada elemento del segmento; un segmento de
tamaño `umbral` o menor se resuelve sin partir, y uno mayor se parte por la
mitad, `m = i + (j - i) / 2`, con las dos mitades al tiempo. El `ClassTag` de
la firma es lo que Scala pide para poder crear un arreglo de tipo `B`.

`reduceSegmento` combina los elementos del segmento con `f` de izquierda a
derecha y sin paralelismo; `reducePar` parte igual que `mapPar`, reduce las
dos mitades al tiempo y junta los dos resultados con `f`. Ninguna de las dos
acepta un segmento vacío, `require(j > i)`, porque no habría qué devolver.

`dotPar` es la composición: con `mapPar` sobre los índices,
`xs.indices.toArray`, se arma el arreglo de productos `xs(k) * ys(k)`, y con
`reducePar` y la suma se juntan. Con arreglos vacíos vale 0 y exige que los
dos tengan el mismo tamaño.

| Llamada | Resultado |
|---|---|
| `mapPar(Array(1, 2, 3, 4, 5), 0, 5, 2)(x => x * x)` | `Array(1, 4, 9, 16, 25)` |
| `mapPar(Array(1, 2, 3, 4, 5), 1, 4, 1)(x => x * 10)` | `Array(20, 30, 40)` |
| `mapPar(Array(1, 2, 3, 4, 5), 3, 3, 1)(x => x)` | `Array()` |
| `mapPar(Array("a", "bb", "ccc"), 0, 3, 1)(_.length)` | `Array(1, 2, 3)` |
| `mapPar(Array(1, 2, 3), 0, 3, 10)(x => x + 1)` | `Array(2, 3, 4)` |
| `reduceSegmento(Array(1, 2, 3, 4, 5), 0, 5)(_ + _)` | 15 |
| `reduceSegmento(Array(1, 2, 3, 4, 5), 1, 3)(_ * _)` | 6 |
| `reduceSegmento(Array("a", "b", "c"), 0, 3)(_ + _)` | `"abc"` |
| `reduceSegmento(Array(9), 0, 1)(_ + _)` | 9 |
| `reducePar(Array(1, 2, 3, 4, 5, 6, 7, 8), 0, 8, 2)(_ + _)` | 36 |
| `reducePar(Array(3, 9, 2, 7, 5), 0, 5, 1)(math.max)` | 9 |
| `reducePar(Array(1, 2, 3, 4, 5, 6), 2, 5, 1)(_ + _)` | 12 |
| `reducePar(Array("a", "b", "c", "d", "e"), 0, 5, 2)(_ + _)` | `"abcde"` |
| `reducePar(Array(4, 8, 16, 32), 0, 4, 4)((a, b) => (a + b) / 2)` | 21 |
| `reducePar(Array(4, 8, 16, 32), 0, 4, 1)((a, b) => (a + b) / 2)` | 15 |
| `dotPar(Array(1, 2, 3), Array(4, 5, 6), 1)` | 32 |
| `dotPar(Array(2, -3, 4), Array(5, 1, -2), 2)` | -1 |
| `dotPar(Array[Int](), Array[Int](), 1)` | 0 |

La concatenación de cadenas es asociativa pero no conmutativa: `"abcde"` sale
solo si cada mitad queda en su lado. Las dos llamadas con la media son el
mismo arreglo y la misma operación con distinto umbral: con `umbral = 4` el
segmento entero se recorre en secuencia y da 21; con `umbral = 1` se parte en
`(4, 8)` y `(16, 32)`, cada mitad da 6 y 24, y la media de esos dos es 15. La
operación no es asociativa y el resultado depende de cómo se partió. Con la
suma eso no pasa: `dotPar` de `1, 2, …, 53` contra un arreglo de 53 doses vale
2862 con `umbral = 8`, aunque 53 no sea múltiplo de 8. Y
`reduceSegmento(Array(1, 2), 1, 1)`, `reducePar(Array(1, 2, 3), 2, 2, 1)` y
`dotPar(Array(1, 2), Array(1), 1)` lanzan `IllegalArgumentException`.

### Punto 3: numerar las hojas de un árbol

```scala
def contarHojas[A](t: Arbol[A]): ArbolC[A]
def asignarNumeros[A](t: ArbolC[A], inicio: Int): Arbol[Int]
def numerarHojas[A](t: Arbol[A]): Arbol[Int]
```

Dado un árbol con valores en las hojas, se quiere reemplazar cada valor por el
número de orden de su hoja de izquierda a derecha: la primera recibe 0, la
siguiente 1 y así hasta la última. Cada hoja necesita saber cuántas hojas hay
a su izquierda, y eso parece pedir un recorrido en secuencia. El scan paralelo
resuelve la misma dependencia en dos pasadas, y aquí se repite esa forma:

- `contarHojas` sube: anota cada nodo con el número de hojas de su subárbol,
  recorriendo los dos hijos al tiempo. `cuentaDe`, que ya está escrita, lee la
  anotación de la raíz de un `ArbolC`.
- `asignarNumeros` baja: recibe el árbol anotado y el índice que le toca a su
  primera hoja, y reparte índices a los dos hijos al tiempo. Lo que subió en
  la primera pasada es lo que permite saber, sin recorrer otra vez la rama
  izquierda, en qué índice arranca la derecha.
- `numerarHojas` encadena las dos desde 0.

| Llamada | Resultado |
|---|---|
| `cuentaDe(contarHojas(Hoja(42)))` | 1 |
| `cuentaDe(contarHojas(Nodo(Hoja('a'), Hoja('b'))))` | 2 |
| `cuentaDe(contarHojas(Nodo(Nodo(Hoja(1), Hoja(2)), Nodo(Hoja(3), Hoja(4)))))` | 4 |
| `contarHojas(Nodo(Hoja('a'), Nodo(Hoja('b'), Hoja('c'))))` | `NodoC(HojaC('a', 1), NodoC(HojaC('b', 1), HojaC('c', 1), 2), 3)` |
| `asignarNumeros(NodoC(HojaC('a', 1), HojaC('b', 1), 2), 5)` | `Nodo(Hoja(5), Hoja(6))` |
| `asignarNumeros(NodoC(NodoC(HojaC(1, 1), HojaC(2, 1), 2), HojaC(3, 1), 3), 10)` | `Nodo(Nodo(Hoja(10), Hoja(11)), Hoja(12))` |
| `numerarHojas(Hoja("x"))` | `Hoja(0)` |
| `numerarHojas(Nodo(Hoja('a'), Hoja('b')))` | `Nodo(Hoja(0), Hoja(1))` |
| `numerarHojas(Nodo(Nodo(Hoja('a'), Hoja('b')), Nodo(Hoja('c'), Hoja('d'))))` | `Nodo(Nodo(Hoja(0), Hoja(1)), Nodo(Hoja(2), Hoja(3)))` |
| `numerarHojas(Nodo(Hoja("x"), Nodo(Hoja("y"), Hoja("z"))))` | `Nodo(Hoja(0), Nodo(Hoja(1), Hoja(2)))` |
| `numerarHojas(Nodo(Nodo(Hoja(10), Hoja(20)), Hoja(30)))` | `Nodo(Nodo(Hoja(0), Hoja(1)), Hoja(2))` |

Hay también un peine de seis hojas, donde cada nodo lleva una hoja a la
derecha y el resto del árbol a la izquierda, cuyas hojas tienen que quedar
numeradas de 0 a 5. La llamada con `inicio = 10` separa dos versiones: la que
suma la cuenta de la rama izquierda al bajar por la derecha da 12 en la última
hoja, y la que solo suma uno da 11.

### Punto 4: `aggregate` a mano

```scala
def aggregatePar[A, B](xs: Array[A], i: Int, j: Int, umbral: Int)(z: B)
                      (seqop: (B, A) => B)(combop: (B, B) => B): B
def contarPar[A](xs: Array[A], umbral: Int)(p: A => Boolean): Int
def combinarMinMax(a: MinMax, b: MinMax): MinMax
def minMaxPar(xs: Array[Int], umbral: Int): MinMax
```

`aggregatePar` sigue el mismo reparto por umbral del punto 2: un segmento de
tamaño `umbral` o menor se recorre de izquierda a derecha, empezando en `z` y
agregando cada elemento con `seqop`; uno mayor se parte por la mitad, las
mitades se resuelven al tiempo y sus resultados se juntan con `combop`. A
diferencia de `reducePar`, el segmento vacío sí tiene respuesta: `z`.

`contarPar` cuenta cuántos elementos cumplen `p` y se escribe con
`aggregatePar`; el acumulador es un entero y los elementos son de cualquier
tipo, y esa es la asimetría que `foldLeft` no deja repartir. Antes de
escribirla conviene responder cuál es su monoide: qué tipo acumula, qué
operación lo junta y cuál es su neutro.

`minMaxPar` devuelve el mínimo y el máximo de `xs` en una sola pasada.
`combinarMinMax` junta dos resúmenes y es el `combop`; el neutro es
`MinMax(Int.MaxValue, Int.MinValue)`, y eso es lo que sale con el arreglo vacío.
Dos recorridos separados, uno para el mínimo y otro para el máximo, leen el
arreglo dos veces; con `aggregate` se lee una.

| Llamada | Resultado |
|---|---|
| `aggregatePar(Array(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), 0, 10, 3)(0)(_ + _)(_ + _)` | 55 |
| `aggregatePar(Array(1, 2, 3, 4, 5, 6), 2, 5, 1)(0)(_ + _)(_ + _)` | 12 |
| `aggregatePar(Array("hola", "a", "mundo"), 0, 3, 1)(0)((acc, s) => acc + s.length)(_ + _)` | 10 |
| `aggregatePar(Array('a', 'b', 'c', 'd', 'e'), 0, 5, 2)("")((s, c) => s + c)(_ + _)` | `"abcde"` |
| `aggregatePar(Array(1, 2, 3), 1, 1, 1)(7)(_ + _)(_ + _)` | 7 |
| `contarPar(Array.range(1, 10001), 100)(_ % 2 == 0)` | 5000 |
| `contarPar(Array(-3, 5, 0, 7, -1), 1)(_ > 0)` | 2 |
| `contarPar(Array[Int](), 1)(_ > 0)` | 0 |
| `contarPar(Array("sol", "luna", "mar"), 1)(_.length == 3)` | 2 |
| `combinarMinMax(MinMax(3, 8), MinMax(1, 5))` | `MinMax(1, 8)` |
| `combinarMinMax(MinMax(Int.MaxValue, Int.MinValue), MinMax(4, 4))` | `MinMax(4, 4)` |
| `minMaxPar(Array(5, -2, 9, 0, 3), 2)` | `MinMax(-2, 9)` |
| `minMaxPar(Array(-5, -1, -9), 1)` | `MinMax(-9, -1)` |
| `minMaxPar(Array(7), 1)` | `MinMax(7, 7)` |
| `minMaxPar(Array[Int](), 1)` | `MinMax(Int.MaxValue, Int.MinValue)` |

El tercer caso acumula enteros a partir de cadenas: `seqop` recibe un `Int` y
un `String`, y `combop` dos `Int`. El cuarto arma una cadena carácter por
carácter, y `"abcde"` sale solo si cada segmento conserva su lugar. Hay además
mil elementos que son una permutación de 0 a 999, con `umbral = 16`, cuyo
resumen es `MinMax(0, 999)`.

### Punto 5: contar palabras con `.par`

```scala
def conteoCero: Conteo
def conteoDe(c: Char): Conteo
def combinarConteos(a: Conteo, b: Conteo): Conteo
def conteoPar(texto: String): Conteo
def contarPalabrasPar(texto: String): Int
def contarPalabrasSec(texto: String): Int
```

Contar las palabras de un texto carácter por carácter parece tarea de un solo
recorrido: hay que saber si el carácter anterior era espacio. Para repartirlo
entre varios bloques, cada bloque se resume en un `Conteo` y los resúmenes se
juntan. Sumar las palabras de dos bloques no basta: si el primero termina a
mitad de palabra y el segundo arranca con el resto de esa misma palabra, los
dos la contaron y hay que descontar una. Por eso el resumen guarda si el
bloque empieza y si termina tocando una letra, además de cuántos caracteres
tiene; con ese dato se distingue el bloque vacío de uno hecho solo de espacios.

- `conteoCero` es el resumen del texto vacío y el neutro de `combinarConteos`.
- `conteoDe(c)` es el resumen de un texto de un carácter. Una palabra es una
  racha de caracteres que no son espacio en blanco, y `c.isWhitespace` decide.
- `combinarConteos(a, b)` es el resumen del texto que resulta de pegar el
  bloque `a` seguido del bloque `b`, y tiene que coincidir con el resumen que
  saldría de recorrer ese texto de una vez. Es el `combop`.
- `conteoPar` recorre `texto.toCharArray.par` con `aggregate`: el `seqop`
  agrega un carácter a un resumen, el `combop` junta dos resúmenes.
- `contarPalabrasPar` lee las palabras de ese resumen. `contarPalabrasSec`
  llega al mismo número recorriendo el texto en secuencia, de izquierda a
  derecha, con los mismos resúmenes.

Antes de escribir `conteoPar` conviene comprobar las tres condiciones de
`aggregate` sobre `combinarConteos` y `conteoCero`; las pruebas las revisan
con bloques concretos.

| Llamada | Resultado |
|---|---|
| `conteoDe('a')` | `Conteo(1, 1, true, true)` |
| `conteoDe(' ')` | `Conteo(1, 0, false, false)` |
| `combinarConteos(conteoCero, Conteo(3, 1, false, true))` | `Conteo(3, 1, false, true)` |
| `combinarConteos(Conteo(3, 1, false, true), conteoCero)` | `Conteo(3, 1, false, true)` |
| `combinarConteos(Conteo(2, 1, true, true), Conteo(2, 1, true, true))` | `Conteo(4, 1, true, true)` |
| `combinarConteos(Conteo(2, 1, true, true), Conteo(3, 1, false, true))` | `Conteo(5, 2, true, true)` |
| `combinarConteos(Conteo(1, 0, false, false), Conteo(2, 1, true, true))` | `Conteo(3, 1, false, true)` |
| `conteoPar("el lenguaje funcional Scala combina datos y tareas")` | `Conteo(50, 8, true, true)` |
| `contarPalabrasPar("  hola   mundo  ")` | 2 |
| `contarPalabrasPar("hola")` | 1 |
| `contarPalabrasPar("   ")` | 0 |
| `contarPalabrasPar("")` | 0 |
| `contarPalabrasSec("uno dos tres")` | 3 |

`Conteo(2, 1, true, true)` es el resumen de `"ab"`; `Conteo(3, 1, false, true)`,
el de `" cd"`; `Conteo(1, 0, false, false)`, el de un espacio solo. Pegar
`"ab"` con `"cd"` da una palabra; pegar `"ab"` con `" cd"` da dos. Las pruebas
también comprueban que `combinarConteos` es asociativa sobre esos tres bloques
y que, en un texto de 500 repeticiones de `"dividir y vencer"` separadas por
dos espacios, `contarPalabrasPar` y `contarPalabrasSec` dan 1500, lo mismo que
`texto.split("\\s+").count(_.nonEmpty)`.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel
app/src/main/scala/taller/
    App.scala            programa de arranque
    Arboles.scala        Arbol y ArbolC
    Acumuladores.scala   MinMax y Conteo
    Ejercicio.scala      aquí van los cinco puntos

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    EjercicioTest.scala   los casos de las cinco tablas
```

Su código va en `main`. Las pruebas viven aparte y no se tocan.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
```

Las pruebas arrancan en rojo y el trabajo es ponerlas en verde. El informe
completo queda en `app/build/reports/tests/test/index.html`.

## Cómo se trabaja

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. Verifique en **Actions** que la última ejecución quedó en verde.

## Restricciones

Este curso trabaja sin estado mutable: nada de `var`, `while`, `return` ni
variables que cambien. El resultado correcto por el camino equivocado no
cuenta como resultado correcto.
