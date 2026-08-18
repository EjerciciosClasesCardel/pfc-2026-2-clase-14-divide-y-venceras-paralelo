package taller
import common._

class Ejercicio2 {

  // Extrae el conteo de hojas anotado en la raiz del ArbolC.
  // Ya implementada: no modificar.
  def cuentaDe[A](t: ArbolC[A]): Int = t match {
    case HojaC(_, c) => c
    case NodoC(_, _, c) => c
  }

  // Fase 1 - contarHojas (analogo al upsweep del scan paralelo):
  // Recorre el arbol y anota en cada nodo el numero total de hojas
  // en su subarbol.  Para Hoja(v) el conteo es 1.
  // Para Nodo(l, r) recorre l y r EN PARALELO, luego combina los conteos.
  //
  // Debe usar parallel de common._ para recorrer los hijos en paralelo.
  def contarHojas[A](t: Arbol[A]): ArbolC[A] = {
    ???
  }

  // Fase 2 - asignarNumeros (analogo al downsweep del scan paralelo):
  // Dado un ArbolC anotado con conteos y el indice de inicio,
  // asigna a cada hoja su numero de orden de izquierda a derecha.
  // La hoja mas a la izquierda recibe "inicio", la siguiente "inicio+1", etc.
  //
  // Para HojaC(v, _): retorna Hoja(inicio).
  // Para NodoC(l, r, _): recorre l con "inicio" y r con "inicio + cuentaDe(l)"
  //   EN PARALELO, y combina en un Nodo.
  //
  // Debe usar parallel de common._ para recorrer los hijos en paralelo.
  def asignarNumeros[A](t: ArbolC[A], inicio: Int): Arbol[Int] = {
    ???
  }

  // Numeracion completa de las hojas de izquierda a derecha (indices 0, 1, 2, ...).
  // Combina contarHojas y asignarNumeros.
  //
  // Debe usar parallel de common._ a traves de las funciones anteriores.
  def numerarHojas[A](t: Arbol[A]): Arbol[Int] = {
    ???
  }
}
