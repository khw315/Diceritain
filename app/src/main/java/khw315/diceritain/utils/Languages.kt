package khw315.diceritain.utils

object Languages {
    val options = listOf(
        "English" to "en",
        "Bahasa Indonesia" to "id",
        "한국어" to "ko",
        "日本語" to "ja",
        "中文(简体)" to "zh",
    )

    fun names(): Array<String> = options.map { it.first }.toTypedArray()
}
