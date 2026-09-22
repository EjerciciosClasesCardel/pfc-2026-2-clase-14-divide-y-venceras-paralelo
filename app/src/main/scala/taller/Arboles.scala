package taller

// Árbol binario: las hojas llevan valor, los nodos internos no.
sealed trait Arbol[+A]
case class Hoja[+A](valor: A) extends Arbol[A]
case class Nodo[+A](izq: Arbol[A], der: Arbol[A]) extends Arbol[A]

// Árbol anotado con el total de hojas de cada subárbol.
sealed trait ArbolC[+A]
case class HojaC[+A](valor: A, cuenta: Int) extends ArbolC[A]
case class NodoC[+A](izq: ArbolC[A], der: ArbolC[A], cuenta: Int) extends ArbolC[A]
