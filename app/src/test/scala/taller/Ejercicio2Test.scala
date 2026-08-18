package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class Ejercicio2Test extends AnyFunSuite {

  val obj = new Ejercicio2()

  // --- Pruebas de contarHojas ---

  test("contarHojas cuenta 1 en hoja simple") {
    val t: Arbol[Int] = Hoja(42)
    val c = obj.contarHojas(t)
    assert(obj.cuentaDe(c) == 1)
  }

  test("contarHojas cuenta 2 en arbol con dos hojas") {
    val t: Arbol[Char] = Nodo(Hoja('a'), Hoja('b'))
    val c = obj.contarHojas(t)
    assert(obj.cuentaDe(c) == 2)
  }

  test("contarHojas cuenta 4 en arbol equilibrado de cuatro hojas") {
    val t: Arbol[Int] = Nodo(Nodo(Hoja(1), Hoja(2)), Nodo(Hoja(3), Hoja(4)))
    val c = obj.contarHojas(t)
    assert(obj.cuentaDe(c) == 4)
  }

  // --- Pruebas de numerarHojas ---

  test("numerarHojas asigna 0 a la unica hoja") {
    val t: Arbol[String] = Hoja("x")
    assert(obj.numerarHojas(t) == Hoja(0))
  }

  test("numerarHojas asigna 0 y 1 de izquierda a derecha") {
    val t: Arbol[Char] = Nodo(Hoja('a'), Hoja('b'))
    val esperado: Arbol[Int] = Nodo(Hoja(0), Hoja(1))
    assert(obj.numerarHojas(t) == esperado)
  }

  test("numerarHojas asigna 0,1,2,3 en arbol equilibrado") {
    val t: Arbol[Char] = Nodo(Nodo(Hoja('a'), Hoja('b')), Nodo(Hoja('c'), Hoja('d')))
    val esperado: Arbol[Int] = Nodo(Nodo(Hoja(0), Hoja(1)), Nodo(Hoja(2), Hoja(3)))
    assert(obj.numerarHojas(t) == esperado)
  }

  test("numerarHojas en arbol desequilibrado a la derecha") {
    val t: Arbol[String] = Nodo(Hoja("x"), Nodo(Hoja("y"), Hoja("z")))
    val esperado: Arbol[Int] = Nodo(Hoja(0), Nodo(Hoja(1), Hoja(2)))
    assert(obj.numerarHojas(t) == esperado)
  }

  test("numerarHojas en arbol desequilibrado a la izquierda") {
    val t: Arbol[Int] = Nodo(Nodo(Hoja(10), Hoja(20)), Hoja(30))
    val esperado: Arbol[Int] = Nodo(Nodo(Hoja(0), Hoja(1)), Hoja(2))
    assert(obj.numerarHojas(t) == esperado)
  }
}
