package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class Ejercicio1Test extends AnyFunSuite {

  val obj = new Ejercicio1()

  // --- Pruebas de quickSortPar ---

  test("quickSortPar ordena arreglo de 5 elementos distintos") {
    val xs = Array(3, 1, 4, 5, 2)
    val res = obj.quickSortPar(xs, 3, 0)
    assert(res.toList == List(1, 2, 3, 4, 5))
  }

  test("quickSortPar maneja elementos repetidos") {
    val xs = Array(3, 1, 4, 1, 5, 9, 2, 6, 5)
    val res = obj.quickSortPar(xs, 3, 0)
    assert(res.toList == xs.sorted.toList)
  }

  test("quickSortPar coincide con quickSortSec en arreglo de 100 elementos") {
    val xs = Array.tabulate(100)(i => (100 - i) % 13)
    val parRes = obj.quickSortPar(xs, 4, 0)
    val secRes = obj.quickSortSec(xs)
    assert(parRes.toList == secRes.toList)
  }

  test("quickSortPar con profMax=0 actua de forma secuencial") {
    val xs = Array(5, 3, 8, 1, 9, 2)
    val res = obj.quickSortPar(xs, 0, 0)
    assert(res.toList == List(1, 2, 3, 5, 8, 9))
  }

  test("quickSortPar con arreglo ya ordenado retorna el mismo orden") {
    val xs = Array(1, 2, 3, 4, 5, 6, 7, 8)
    val res = obj.quickSortPar(xs, 3, 0)
    assert(res.toList == xs.toList)
  }

  test("quickSortPar con arreglo en orden inverso") {
    val xs = Array(10, 8, 6, 4, 2, 0)
    val res = obj.quickSortPar(xs, 3, 0)
    assert(res.toList == List(0, 2, 4, 6, 8, 10))
  }
}
