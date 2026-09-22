package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class EjercicioTest extends AnyFunSuite {
  val objEjer = new Ejercicio()

  // Punto 1: quickSortPar

  test("quickSortPar ordena un arreglo de cinco elementos distintos") {
    val xs = Array(3, 1, 4, 5, 2)
    assert(objEjer.quickSortPar(xs, 3, 0).toList == List(1, 2, 3, 4, 5))
  }

  test("quickSortPar conserva los elementos repetidos") {
    val xs = Array(3, 1, 4, 1, 5, 9, 2, 6, 5)
    assert(objEjer.quickSortPar(xs, 3, 0).toList == xs.sorted.toList)
  }

  test("quickSortPar coincide con quickSortSec en un arreglo de cien elementos") {
    val xs = Array.tabulate(100)(i => (100 - i) % 13)
    assert(objEjer.quickSortPar(xs, 4, 0).toList == objEjer.quickSortSec(xs).toList)
  }

  test("quickSortPar con profMax = 0 ordena sin partir") {
    val xs = Array(5, 3, 8, 1, 9, 2)
    assert(objEjer.quickSortPar(xs, 0, 0).toList == List(1, 2, 3, 5, 8, 9))
  }

  test("quickSortPar deja igual un arreglo ya ordenado") {
    val xs = Array(1, 2, 3, 4, 5, 6, 7, 8)
    assert(objEjer.quickSortPar(xs, 3, 0).toList == xs.toList)
  }

  test("quickSortPar con un arreglo en orden inverso") {
    val xs = Array(10, 8, 6, 4, 2, 0)
    assert(objEjer.quickSortPar(xs, 3, 0).toList == List(0, 2, 4, 6, 8, 10))
  }

  test("quickSortPar con el arreglo vacío y con todos los elementos iguales") {
    assert(objEjer.quickSortPar(Array[Int](), 3, 0).toList == Nil)
    assert(objEjer.quickSortPar(Array(7, 7, 7, 7, 7, 7, 7), 3, 0).toList == List.fill(7)(7))
  }

  test("quickSortPar con negativos y más profundidad de la que el arreglo admite") {
    val xs = Array.tabulate(200)(i => (i * 37) % 101 - 50)
    assert(objEjer.quickSortPar(xs, 20, 0).toList == xs.sorted.toList)
  }

  // Punto 2: mapPar, reduceSegmento, reducePar y dotPar

  test("mapPar aplica f a todo el arreglo partiéndolo en segmentos de dos") {
    assert(objEjer.mapPar(Array(1, 2, 3, 4, 5), 0, 5, 2)(x => x * x).toList == List(1, 4, 9, 16, 25))
  }

  test("mapPar sobre un segmento interior y sobre un segmento vacío") {
    val xs = Array(1, 2, 3, 4, 5)
    assert(objEjer.mapPar(xs, 1, 4, 1)(x => x * 10).toList == List(20, 30, 40))
    assert(objEjer.mapPar(xs, 3, 3, 1)(x => x).toList == Nil)
  }

  test("mapPar cambia el tipo de los elementos y respeta un umbral mayor que el arreglo") {
    assert(objEjer.mapPar(Array("a", "bb", "ccc"), 0, 3, 1)(_.length).toList == List(1, 2, 3))
    assert(objEjer.mapPar(Array(1, 2, 3), 0, 3, 10)(x => x + 1).toList == List(2, 3, 4))
  }

  test("mapPar con mil elementos coincide con el map secuencial") {
    val xs = Array.tabulate(1000)(k => k + 1)
    assert(objEjer.mapPar(xs, 0, 1000, 8)(x => x * 2).toList == xs.map(_ * 2).toList)
  }

  test("reduceSegmento combina de izquierda a derecha") {
    assert(objEjer.reduceSegmento(Array(1, 2, 3, 4, 5), 0, 5)(_ + _) == 15)
    assert(objEjer.reduceSegmento(Array(1, 2, 3, 4, 5), 1, 3)(_ * _) == 6)
    assert(objEjer.reduceSegmento(Array("a", "b", "c"), 0, 3)(_ + _) == "abc")
    assert(objEjer.reduceSegmento(Array(9), 0, 1)(_ + _) == 9)
  }

  test("reduceSegmento y reducePar rechazan el segmento vacío") {
    assertThrows[IllegalArgumentException](objEjer.reduceSegmento(Array(1, 2), 1, 1)(_ + _))
    assertThrows[IllegalArgumentException](objEjer.reducePar(Array(1, 2, 3), 2, 2, 1)(_ + _))
  }

  test("reducePar con la suma y con el máximo") {
    assert(objEjer.reducePar(Array(1, 2, 3, 4, 5, 6, 7, 8), 0, 8, 2)(_ + _) == 36)
    assert(objEjer.reducePar(Array(3, 9, 2, 7, 5), 0, 5, 1)(math.max) == 9)
    assert(objEjer.reducePar(Array(1, 2, 3, 4, 5, 6), 2, 5, 1)(_ + _) == 12)
  }

  test("reducePar conserva el orden con una operación asociativa no conmutativa") {
    assert(objEjer.reducePar(Array("a", "b", "c", "d", "e"), 0, 5, 2)(_ + _) == "abcde")
  }

  test("reducePar con la media depende del umbral porque la media no es asociativa") {
    val xs = Array(4, 8, 16, 32)
    val media = (a: Int, b: Int) => (a + b) / 2
    assert(objEjer.reducePar(xs, 0, 4, 4)(media) == 21)
    assert(objEjer.reducePar(xs, 0, 4, 1)(media) == 15)
  }

  test("dotPar es map seguido de reduce") {
    assert(objEjer.dotPar(Array(1, 2, 3), Array(4, 5, 6), 1) == 32)
    assert(objEjer.dotPar(Array(2, -3, 4), Array(5, 1, -2), 2) == -1)
    assert(objEjer.dotPar(Array[Int](), Array[Int](), 1) == 0)
  }

  test("dotPar con 53 elementos, que no es múltiplo del umbral") {
    val xs = Array.tabulate(53)(k => k + 1)
    val ys = Array.fill(53)(2)
    assert(objEjer.dotPar(xs, ys, 8) == 2862)
    assertThrows[IllegalArgumentException](objEjer.dotPar(Array(1, 2), Array(1), 1))
  }

  // Punto 3: contarHojas, asignarNumeros y numerarHojas

  test("contarHojas cuenta 1 en una hoja sola") {
    val t: Arbol[Int] = Hoja(42)
    assert(objEjer.cuentaDe(objEjer.contarHojas(t)) == 1)
  }

  test("contarHojas cuenta 2 en un árbol con dos hojas") {
    val t: Arbol[Char] = Nodo(Hoja('a'), Hoja('b'))
    assert(objEjer.cuentaDe(objEjer.contarHojas(t)) == 2)
  }

  test("contarHojas cuenta 4 en un árbol equilibrado de cuatro hojas") {
    val t: Arbol[Int] = Nodo(Nodo(Hoja(1), Hoja(2)), Nodo(Hoja(3), Hoja(4)))
    assert(objEjer.cuentaDe(objEjer.contarHojas(t)) == 4)
  }

  test("contarHojas anota cada subárbol, no solo la raíz") {
    val t: Arbol[Char] = Nodo(Hoja('a'), Nodo(Hoja('b'), Hoja('c')))
    val esperado: ArbolC[Char] = NodoC(HojaC('a', 1), NodoC(HojaC('b', 1), HojaC('c', 1), 2), 3)
    assert(objEjer.contarHojas(t) == esperado)
  }

  test("asignarNumeros arranca en el inicio que recibe") {
    val t: ArbolC[Char] = NodoC(HojaC('a', 1), HojaC('b', 1), 2)
    assert(objEjer.asignarNumeros(t, 5) == Nodo(Hoja(5), Hoja(6)))
  }

  test("asignarNumeros desplaza la rama derecha con la cuenta de la izquierda") {
    val t: ArbolC[Int] = NodoC(NodoC(HojaC(1, 1), HojaC(2, 1), 2), HojaC(3, 1), 3)
    val esperado: Arbol[Int] = Nodo(Nodo(Hoja(10), Hoja(11)), Hoja(12))
    assert(objEjer.asignarNumeros(t, 10) == esperado)
  }

  test("numerarHojas asigna 0 a la única hoja") {
    val t: Arbol[String] = Hoja("x")
    assert(objEjer.numerarHojas(t) == Hoja(0))
  }

  test("numerarHojas asigna 0 y 1 de izquierda a derecha") {
    val t: Arbol[Char] = Nodo(Hoja('a'), Hoja('b'))
    val esperado: Arbol[Int] = Nodo(Hoja(0), Hoja(1))
    assert(objEjer.numerarHojas(t) == esperado)
  }

  test("numerarHojas asigna 0, 1, 2 y 3 en un árbol equilibrado") {
    val t: Arbol[Char] = Nodo(Nodo(Hoja('a'), Hoja('b')), Nodo(Hoja('c'), Hoja('d')))
    val esperado: Arbol[Int] = Nodo(Nodo(Hoja(0), Hoja(1)), Nodo(Hoja(2), Hoja(3)))
    assert(objEjer.numerarHojas(t) == esperado)
  }

  test("numerarHojas en un árbol cargado a la derecha") {
    val t: Arbol[String] = Nodo(Hoja("x"), Nodo(Hoja("y"), Hoja("z")))
    val esperado: Arbol[Int] = Nodo(Hoja(0), Nodo(Hoja(1), Hoja(2)))
    assert(objEjer.numerarHojas(t) == esperado)
  }

  test("numerarHojas en un árbol cargado a la izquierda") {
    val t: Arbol[Int] = Nodo(Nodo(Hoja(10), Hoja(20)), Hoja(30))
    val esperado: Arbol[Int] = Nodo(Nodo(Hoja(0), Hoja(1)), Hoja(2))
    assert(objEjer.numerarHojas(t) == esperado)
  }

  test("numerarHojas en un peine de seis hojas") {
    val peine = List('b', 'c', 'd', 'e', 'f').foldLeft(Hoja('a'): Arbol[Char])((t, c) => Nodo(t, Hoja(c)))
    val esperado = List(1, 2, 3, 4, 5).foldLeft(Hoja(0): Arbol[Int])((t, k) => Nodo(t, Hoja(k)))
    assert(objEjer.cuentaDe(objEjer.contarHojas(peine)) == 6)
    assert(objEjer.numerarHojas(peine) == esperado)
  }

  // Punto 4: aggregatePar, contarPar, combinarMinMax y minMaxPar

  test("aggregatePar suma con seqop y combop iguales") {
    assert(objEjer.aggregatePar(Array(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), 0, 10, 3)(0)(_ + _)(_ + _) == 55)
    assert(objEjer.aggregatePar(Array(1, 2, 3, 4, 5, 6), 2, 5, 1)(0)(_ + _)(_ + _) == 12)
  }

  test("aggregatePar acumula en un tipo distinto al de los elementos") {
    assert(objEjer.aggregatePar(Array("hola", "a", "mundo"), 0, 3, 1)(0)((acc, s) => acc + s.length)(_ + _) == 10)
  }

  test("aggregatePar conserva el orden de los segmentos") {
    assert(objEjer.aggregatePar(Array('a', 'b', 'c', 'd', 'e'), 0, 5, 2)("")((s, c) => s + c)(_ + _) == "abcde")
  }

  test("aggregatePar con un segmento vacío devuelve z y con uno de un elemento lo combina") {
    assert(objEjer.aggregatePar(Array(1, 2, 3), 1, 1, 1)(7)(_ + _)(_ + _) == 7)
    assert(objEjer.aggregatePar(Array(1, 2, 3), 1, 2, 1)(7)(_ + _)(_ + _) == 9)
  }

  test("contarPar cuenta los pares entre 1 y 10000") {
    assert(objEjer.contarPar(Array.range(1, 10001), 100)(_ % 2 == 0) == 5000)
  }

  test("contarPar con pocos elementos, con el arreglo vacío y con cadenas") {
    assert(objEjer.contarPar(Array(-3, 5, 0, 7, -1), 1)(_ > 0) == 2)
    assert(objEjer.contarPar(Array[Int](), 1)(_ > 0) == 0)
    assert(objEjer.contarPar(Array("sol", "luna", "mar"), 1)(_.length == 3) == 2)
  }

  test("combinarMinMax junta dos resúmenes y respeta el neutro") {
    assert(objEjer.combinarMinMax(MinMax(3, 8), MinMax(1, 5)) == MinMax(1, 8))
    assert(objEjer.combinarMinMax(MinMax(Int.MaxValue, Int.MinValue), MinMax(4, 4)) == MinMax(4, 4))
  }

  test("minMaxPar encuentra el mínimo y el máximo en una pasada") {
    assert(objEjer.minMaxPar(Array(5, -2, 9, 0, 3), 2) == MinMax(-2, 9))
    assert(objEjer.minMaxPar(Array(-5, -1, -9), 1) == MinMax(-9, -1))
    assert(objEjer.minMaxPar(Array(7), 1) == MinMax(7, 7))
  }

  test("minMaxPar con el arreglo vacío devuelve el neutro y con mil elementos acierta") {
    assert(objEjer.minMaxPar(Array[Int](), 1) == MinMax(Int.MaxValue, Int.MinValue))
    assert(objEjer.minMaxPar(Array.tabulate(1000)(k => (k * 7919) % 1000), 16) == MinMax(0, 999))
  }

  // Punto 5: conteoDe, combinarConteos, conteoPar y contarPalabras

  test("conteoDe distingue una letra de un espacio") {
    assert(objEjer.conteoDe('a') == Conteo(1, 1, true, true))
    assert(objEjer.conteoDe(' ') == Conteo(1, 0, false, false))
    assert(objEjer.conteoDe('\n') == Conteo(1, 0, false, false))
  }

  test("conteoCero es neutro por los dos lados") {
    val x = Conteo(3, 1, false, true)
    assert(objEjer.combinarConteos(objEjer.conteoCero, x) == x)
    assert(objEjer.combinarConteos(x, objEjer.conteoCero) == x)
  }

  test("combinarConteos descuenta la palabra partida por la frontera") {
    assert(objEjer.combinarConteos(Conteo(2, 1, true, true), Conteo(2, 1, true, true)) == Conteo(4, 1, true, true))
    assert(objEjer.combinarConteos(Conteo(2, 1, true, true), Conteo(3, 1, false, true)) == Conteo(5, 2, true, true))
  }

  test("combinarConteos no confunde un bloque de espacios con el bloque vacío") {
    assert(objEjer.combinarConteos(Conteo(1, 0, false, false), Conteo(2, 1, true, true)) == Conteo(3, 1, false, true))
  }

  test("combinarConteos es asociativa") {
    val a = Conteo(2, 1, true, true)
    val b = Conteo(1, 0, false, false)
    val c = Conteo(2, 1, true, true)
    val izq = objEjer.combinarConteos(objEjer.combinarConteos(a, b), c)
    val der = objEjer.combinarConteos(a, objEjer.combinarConteos(b, c))
    assert(izq == der)
    assert(izq == Conteo(5, 2, true, true))
  }

  test("conteoPar resume la frase completa") {
    val r = objEjer.conteoPar("el lenguaje funcional Scala combina datos y tareas")
    assert(r == Conteo(50, 8, true, true))
  }

  test("contarPalabrasPar con espacios sobrantes, con solo espacios y con el texto vacío") {
    assert(objEjer.contarPalabrasPar("  hola   mundo  ") == 2)
    assert(objEjer.contarPalabrasPar("hola") == 1)
    assert(objEjer.contarPalabrasPar("   ") == 0)
    assert(objEjer.contarPalabrasPar("") == 0)
  }

  test("contarPalabrasSec cuenta igual que la versión paralela en textos cortos") {
    assert(objEjer.contarPalabrasSec("uno dos tres") == 3)
    assert(objEjer.contarPalabrasSec("") == 0)
    assert(objEjer.contarPalabrasSec("  hola   mundo  ") == objEjer.contarPalabrasPar("  hola   mundo  "))
  }

  test("contarPalabrasPar coincide con la versión secuencial en un texto largo") {
    val texto = List.fill(500)("dividir y vencer").mkString("  ")
    assert(objEjer.contarPalabrasPar(texto) == 1500)
    assert(objEjer.contarPalabrasPar(texto) == objEjer.contarPalabrasSec(texto))
    assert(objEjer.contarPalabrasPar(texto) == texto.split("\\s+").count(_.nonEmpty))
  }
}
