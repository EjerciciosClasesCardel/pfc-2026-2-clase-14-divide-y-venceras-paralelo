package taller

// Arbol binario: hojas con valor, nodos internos sin valor.
sealed trait Arbol[+A]
case class Hoja[+A](valor: A) extends Arbol[A]
case class Nodo[+A](izq: Arbol[A], der: Arbol[A]) extends Arbol[A]

// Arbol anotado con el total de hojas en cada subarbol (usado en Ejercicio2).
sealed trait ArbolC[+A]
case class HojaC[+A](valor: A, cuenta: Int) extends ArbolC[A]
case class NodoC[+A](izq: ArbolC[A], der: ArbolC[A], cuenta: Int) extends ArbolC[A]
