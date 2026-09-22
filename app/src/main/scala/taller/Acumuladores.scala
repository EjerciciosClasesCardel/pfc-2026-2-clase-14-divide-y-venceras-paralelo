package taller

// Mínimo y máximo de un grupo de enteros, recogidos en una sola pasada.
case class MinMax(minimo: Int, maximo: Int)

// Resumen de un bloque de texto: cuántos caracteres tiene, cuántas
// palabras se ven dentro del bloque y si toca una letra en cada extremo.
case class Conteo(caracteres: Int, palabras: Int,
                  empiezaEnLetra: Boolean, terminaEnLetra: Boolean)
