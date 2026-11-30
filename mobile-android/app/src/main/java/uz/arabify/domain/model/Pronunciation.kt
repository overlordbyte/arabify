package uz.arabify.domain.model

/**
 * Bitta harfni qanday talaffuz qilish haqida ma'lumot.
 * 3D bosh modeli shu ma'lumot asosida harakatlanadi.
 *
 * @param letterIndex Qaysi harf haqida (Letter.index).
 * @param pose        3D modeldagi og'iz holati nomi, masalan "bilabial".
 * @param hint        Qisqa tushuntirish.
 * @param steps       Uchta qadam: tayyorlanish, talaffuz nuqtasi, qo'yib yuborish.
 */
data class Pronunciation(
    val letterIndex: Int,
    val pose: String,
    val hint: String,
    val steps: List<String>,
)
