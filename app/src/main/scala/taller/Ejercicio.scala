package taller

import common._
import scala.reflect.ClassTag
import scala.collection.parallel.CollectionConverters._

class Ejercicio() {

  // Punto 1. QuickSort paralelo con umbral y cota de profundidad.

  // Arreglos de este tamaño o menores se ordenan sin partir.
  val umbralQuickSort = 4

  // Reparte xs en tres grupos según el pivote: menores, iguales y mayores.
  // Ya está escrita.
  def particionar(xs: Array[Int], pivote: Int): (Array[Int], Array[Int], Array[Int]) = {
    val menores = xs.filter(_ < pivote)
    val iguales = xs.filter(_ == pivote)
    val mayores = xs.filter(_ > pivote)
    (menores, iguales, mayores)
  }

  // QuickSort secuencial con el elemento central como pivote. Ya está escrita.
  def quickSortSec(xs: Array[Int]): Array[Int] =
    if (xs.length <= 1) xs
    else {
      val pivote = xs(xs.length / 2)
      val (men, igu, may) = particionar(xs, pivote)
      quickSortSec(men) ++ igu ++ quickSortSec(may)
    }

  // Ordena xs. Las dos partes que deja el pivote se ordenan en paralelo
  // mientras el arreglo pase del umbral y la profundidad prof no haya
  // llegado a profMax; en cuanto una de las dos cotas se alcanza, el
  // tramo se ordena con quickSortSec.
  def quickSortPar(xs: Array[Int], profMax: Int, prof: Int): Array[Int] = {
    Array[Int]() // Completar
  }

  // Punto 2. map y reduce paralelos sobre segmentos de un arreglo.

  // Devuelve un arreglo nuevo con f aplicada a cada elemento del segmento
  // [i, j) de xs. Un segmento de tamaño umbral o menor se resuelve sin
  // partir; uno mayor se parte por la mitad y las dos mitades se resuelven
  // en paralelo.
  def mapPar[A, B: ClassTag](xs: Array[A], i: Int, j: Int, umbral: Int)(f: A => B): Array[B] = {
    Array[B]() // Completar
  }

  // Combina con f los elementos del segmento [i, j) de xs, de izquierda a
  // derecha y sin paralelismo. El segmento no puede ser vacío: require(j > i).
  def reduceSegmento[A](xs: Array[A], i: Int, j: Int)(f: (A, A) => A): A = {
    xs(i) // Completar
  }

  // Combina con f los elementos del segmento [i, j) de xs. Un segmento de
  // tamaño umbral o menor se combina con reduceSegmento; uno mayor se
  // parte por la mitad, cada mitad se reduce en paralelo y los dos
  // resultados se combinan con f. El segmento no puede ser vacío.
  def reducePar[A](xs: Array[A], i: Int, j: Int, umbral: Int)(f: (A, A) => A): A = {
    xs(i) // Completar
  }

  // Producto punto de xs y ys, que tienen el mismo tamaño: la suma de los
  // productos posición a posición. Se arma con mapPar y reducePar, con el
  // mismo umbral para los dos. Con arreglos vacíos vale 0.
  def dotPar(xs: Array[Int], ys: Array[Int], umbral: Int): Int = {
    0 // Completar
  }

  // Punto 3. Numeración de hojas: subir los conteos y bajar los índices.

  // Conteo de hojas anotado en la raíz de un ArbolC. Ya está escrita.
  def cuentaDe[A](t: ArbolC[A]): Int = t match {
    case HojaC(_, c) => c
    case NodoC(_, _, c) => c
  }

  // Anota cada nodo del árbol con el número de hojas de su subárbol. Los dos
  // hijos de un nodo se recorren en paralelo.
  def contarHojas[A](t: Arbol[A]): ArbolC[A] = {
    ??? // Completar
  }

  // Reemplaza el valor de cada hoja por su número de orden de izquierda a
  // derecha: la hoja más a la izquierda recibe inicio, la siguiente
  // inicio + 1 y así hasta la última. Las anotaciones del árbol permiten
  // resolver los dos hijos de un nodo en paralelo.
  def asignarNumeros[A](t: ArbolC[A], inicio: Int): Arbol[Int] = {
    Hoja(-1) // Completar
  }

  // Numera las hojas de t desde 0, con las dos fases anteriores.
  def numerarHojas[A](t: Arbol[A]): Arbol[Int] = {
    Hoja(-1) // Completar
  }

  // Punto 4. aggregate paralelo: contar y mínimo-máximo en una pasada.

  // Reduce el segmento [i, j) de xs a un valor de tipo B. Un segmento de
  // tamaño umbral o menor se recorre de izquierda a derecha empezando en z
  // y agregando cada elemento con seqop; uno mayor se parte por la mitad,
  // las dos mitades se resuelven en paralelo y sus resultados se juntan
  // con combop. Con un segmento vacío devuelve z.
  def aggregatePar[A, B](xs: Array[A], i: Int, j: Int, umbral: Int)(z: B)
                        (seqop: (B, A) => B)(combop: (B, B) => B): B = {
    z // Completar
  }

  // Cuántos elementos de xs cumplen p. Se escribe con aggregatePar.
  def contarPar[A](xs: Array[A], umbral: Int)(p: A => Boolean): Int = {
    0 // Completar
  }

  // Junta dos resúmenes de mínimo y máximo en uno.
  def combinarMinMax(a: MinMax, b: MinMax): MinMax = {
    a // Completar
  }

  // Mínimo y máximo de xs en una sola pasada con aggregatePar. Con el
  // arreglo vacío devuelve el neutro MinMax(Int.MaxValue, Int.MinValue).
  def minMaxPar(xs: Array[Int], umbral: Int): MinMax = {
    MinMax(0, 0) // Completar
  }

  // Punto 5. Colecciones paralelas: contar palabras con .par y aggregate.

  // El resumen del texto vacío: el neutro de combinarConteos.
  def conteoCero: Conteo = {
    Conteo(0, 0, true, true) // Completar
  }

  // El resumen de un texto de un solo carácter. Una palabra es una racha de
  // caracteres que no son espacio en blanco (Char.isWhitespace).
  def conteoDe(c: Char): Conteo = {
    Conteo(1, 0, false, false) // Completar
  }

  // El resumen del texto que resulta de pegar el bloque a seguido del
  // bloque b. Tiene que dar lo mismo que resumir ese texto de una vez.
  def combinarConteos(a: Conteo, b: Conteo): Conteo = {
    a // Completar
  }

  // Resumen de todo el texto, recorrido como colección paralela de
  // caracteres (texto.toCharArray.par) con aggregate.
  def conteoPar(texto: String): Conteo = {
    conteoCero // Completar
  }

  // Número de palabras del texto, a partir de conteoPar.
  def contarPalabrasPar(texto: String): Int = {
    0 // Completar
  }

  // Número de palabras del texto, recorriéndolo en secuencia, de
  // izquierda a derecha, con los mismos resúmenes.
  def contarPalabrasSec(texto: String): Int = {
    0 // Completar
  }
}
