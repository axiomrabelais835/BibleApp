package com.example.myapplication.model

enum class Testament {
    OLD, NEW
}

/**
 * Modèle représentant un livre de la Bible.
 */
data class BibleBook(
    val bookId: Int,
    val name: String,
    val chaptersCount: Int,
    val testament: Testament
)

/**
 * Liste complète des 66 livres de la Bible Louis Segond 1910 avec leur nombre de chapitres.
 * Sert également de fallback rapide lorsque l'appareil est hors-ligne.
 */
val defaultBibleBooks: List<BibleBook> = listOf(
    // Ancien Testament (1-39)
    BibleBook(1, "Genèse", 50, Testament.OLD),
    BibleBook(2, "Exode", 40, Testament.OLD),
    BibleBook(3, "Lévitique", 27, Testament.OLD),
    BibleBook(4, "Nombres", 36, Testament.OLD),
    BibleBook(5, "Deutéronome", 34, Testament.OLD),
    BibleBook(6, "Josué", 24, Testament.OLD),
    BibleBook(7, "Juges", 21, Testament.OLD),
    BibleBook(8, "Ruth", 4, Testament.OLD),
    BibleBook(9, "1 Samuel", 31, Testament.OLD),
    BibleBook(10, "2 Samuel", 24, Testament.OLD),
    BibleBook(11, "1 Rois", 22, Testament.OLD),
    BibleBook(12, "2 Rois", 25, Testament.OLD),
    BibleBook(13, "1 Chroniques", 29, Testament.OLD),
    BibleBook(14, "2 Chroniques", 36, Testament.OLD),
    BibleBook(15, "Esdras", 10, Testament.OLD),
    BibleBook(16, "Néhémie", 13, Testament.OLD),
    BibleBook(17, "Esther", 10, Testament.OLD),
    BibleBook(18, "Job", 42, Testament.OLD),
    BibleBook(19, "Psaumes", 150, Testament.OLD),
    BibleBook(20, "Proverbes", 31, Testament.OLD),
    BibleBook(21, "Ecclésiaste", 12, Testament.OLD),
    BibleBook(22, "Cantique des Cantiques", 8, Testament.OLD),
    BibleBook(23, "Ésaïe", 66, Testament.OLD),
    BibleBook(24, "Jérémie", 52, Testament.OLD),
    BibleBook(25, "Lamentations", 5, Testament.OLD),
    BibleBook(26, "Ézéchiel", 48, Testament.OLD),
    BibleBook(27, "Daniel", 12, Testament.OLD),
    BibleBook(28, "Osée", 14, Testament.OLD),
    BibleBook(29, "Joël", 3, Testament.OLD),
    BibleBook(30, "Amos", 9, Testament.OLD),
    BibleBook(31, "Abdias", 1, Testament.OLD),
    BibleBook(32, "Jonas", 4, Testament.OLD),
    BibleBook(33, "Michée", 7, Testament.OLD),
    BibleBook(34, "Nahum", 3, Testament.OLD),
    BibleBook(35, "Habacuc", 3, Testament.OLD),
    BibleBook(36, "Sophonie", 3, Testament.OLD),
    BibleBook(37, "Aggée", 2, Testament.OLD),
    BibleBook(38, "Zacharie", 14, Testament.OLD),
    BibleBook(39, "Malachie", 4, Testament.OLD),

    // Nouveau Testament (40-66)
    BibleBook(40, "Matthieu", 28, Testament.NEW),
    BibleBook(41, "Marc", 16, Testament.NEW),
    BibleBook(42, "Luc", 24, Testament.NEW),
    BibleBook(43, "Jean", 21, Testament.NEW),
    BibleBook(44, "Actes", 28, Testament.NEW),
    BibleBook(45, "Romains", 16, Testament.NEW),
    BibleBook(46, "1 Corinthiens", 16, Testament.NEW),
    BibleBook(47, "2 Corinthiens", 13, Testament.NEW),
    BibleBook(48, "Galates", 6, Testament.NEW),
    BibleBook(49, "Éphésiens", 6, Testament.NEW),
    BibleBook(50, "Philippiens", 4, Testament.NEW),
    BibleBook(51, "Colossiens", 4, Testament.NEW),
    BibleBook(52, "1 Thessaloniciens", 5, Testament.NEW),
    BibleBook(53, "2 Thessaloniciens", 3, Testament.NEW),
    BibleBook(54, "1 Timothée", 6, Testament.NEW),
    BibleBook(55, "2 Timothée", 4, Testament.NEW),
    BibleBook(56, "Tite", 3, Testament.NEW),
    BibleBook(57, "Philémon", 1, Testament.NEW),
    BibleBook(58, "Hébreux", 13, Testament.NEW),
    BibleBook(59, "Jacques", 5, Testament.NEW),
    BibleBook(60, "1 Pierre", 5, Testament.NEW),
    BibleBook(61, "2 Pierre", 3, Testament.NEW),
    BibleBook(62, "1 Jean", 5, Testament.NEW),
    BibleBook(63, "2 Jean", 1, Testament.NEW),
    BibleBook(64, "3 Jean", 1, Testament.NEW),
    BibleBook(65, "Jude", 1, Testament.NEW),
    BibleBook(66, "Apocalypse", 22, Testament.NEW)
)

/**
 * Retrouve le nom d'un livre d'après son identifiant numérique.
 */
fun getBookNameById(bookId: Int): String {
    return defaultBibleBooks.find { it.bookId == bookId }?.name ?: "Livre $bookId"
}
