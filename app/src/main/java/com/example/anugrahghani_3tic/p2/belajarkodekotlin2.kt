package com.example.anugrahghani_3tic.p2
fun main() {
    val kataMutable: MutableList<String> = mutableListOf("Hai", "Halo", "Aloha")
    println("List yang menggunakan Mutable" + kataMutable)

    kataMutable.add("Hi")
    kataMutable.removeAt(0)

    println("List mutable setelah di tambahkan " + kataMutable)
    println("List mutable setelah di hapus " + kataMutable)

    kataMutable.shuffle()
    println("List mutable setelah shuffle " + kataMutable)

    val kataImmutable: List<String> = kataMutable
    println(kataImmutable)

    println("Kata Pertama dari mutable : " + kataImmutable.first())

    val cobaSet = setOf("Belajar", "Pemrograman", "Mobile")
    println("Set : " + cobaSet)

    val cobaMap = mapOf(1 to "Shumaya", 2 to "Resty", 3 to "Ramadhani")
    println("Map : " + cobaMap.values)
}