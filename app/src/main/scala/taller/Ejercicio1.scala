package taller
import common._

class Ejercicio1 {

  // Umbral de tamano: arreglos con <= umbral elementos se ordenan secuencialmente.
  val umbral = 4

  // Particiona xs en tres grupos respecto al pivote.
  // Ya implementada: no modificar.
  def particionar(xs: Array[Int], pivote: Int): (Array[Int], Array[Int], Array[Int]) = {
    val menores = xs.filter(_ < pivote)
    val iguales = xs.filter(_ == pivote)
    val mayores = xs.filter(_ > pivote)
    (menores, iguales, mayores)
  }

  // QuickSort secuencial.  Pivote = elemento central del arreglo.
  // Ya implementada: no modificar.
  def quickSortSec(xs: Array[Int]): Array[Int] =
    if (xs.length <= 1) xs
    else {
      val pivote = xs(xs.length / 2)
      val (men, igu, may) = particionar(xs, pivote)
      quickSortSec(men) ++ igu ++ quickSortSec(may)
    }

  // QuickSort paralelo con control de profundidad.
  //
  // Reglas:
  //   - Si xs.length <= umbral O prof >= profMax: llama a quickSortSec.
  //   - De lo contrario: elije el pivote (xs(xs.length / 2)), particiona,
  //     ordena las mitades "menores" y "mayores" EN PARALELO incrementando prof,
  //     y concatena: resultado_menores ++ iguales ++ resultado_mayores.
  //
  // Debe usar parallel de common._ en la rama recursiva.
  def quickSortPar(xs: Array[Int], profMax: Int, prof: Int): Array[Int] = {
    ???
  }
}
