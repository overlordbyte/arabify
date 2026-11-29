package uz.arabify.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Ilovadagi barcha ranglar. Nomlari ularning vazifasini bildiradi.
 * Yorug' va qorong'i rejim uchun bittadan to'plam bor (pastda).
 * Ranglar prototipdagi bilan bir xil.
 */
data class AppColors(
    // Fonlar
    val background: Color,      // sahifa foni (qog'oz rangi)
    val card: Color,            // kartochka va tugmalar foni
    val muted: Color,           // o'chiq tugma, progress chizig'i foni
    val soft: Color,            // harf kvadratchasi foni
    val border: Color,          // ingichka chegara
    val borderStrong: Color,    // kiritish maydoni chegarasi

    // Matn
    val text: Color,            // asosiy matn
    val textSecondary: Color,   // izoh matni
    val textTertiary: Color,    // eng och matn
    val arabicWatermark: Color, // fondagi katta arabcha harflar

    // Asosiy (yashil) rang
    val primary: Color,         // asosiy tugma foni
    val primaryDark: Color,     // asosiy tugmaning pastki "soyasi"
    val primaryText: Color,     // yashil matn (qorong'ida ochroq)
    val primarySoft: Color,     // tanlangan element foni
    val primaryRing: Color,     // joriy dars atrofidagi halqa
    val primaryOnSoft: Color,   // primarySoft ustidagi to'q yashil matn
    val primaryBright: Color,   // qora kartochkadagi progress

    // Qizil (xato)
    val error: Color,
    val errorDark: Color,
    val errorSoft: Color,
    val errorText: Color,

    // Tugatilgan juftlik (Juftini toping o'yini)
    val doneSoft: Color,
    val doneBorder: Color,
    val doneText: Color,

    // Qora kartochka (bosh sahifadagi bo'lim kartochkasi)
    val inkCard: Color,
    val onInkCard: Color,
    val onInkCardMuted: Color,
    val inkCardTrack: Color,
    val inkCardBorder: Color,

    // Dars yo'li tugunlari
    val nodeCurrent: Color,
    val nodeCurrentShadow: Color,
    val nodeCurrentText: Color,
    val nodeLockedShadow: Color,

    // Boshqa
    val avatar: Color,          // profil doirachasi (sariq)
    val scrim: Color,           // pastdan chiqadigan oyna ortidagi qoraytirish
    val white: Color,
)

val LightColors = AppColors(
    background = Color(0xFFFBF8F3),
    card = Color(0xFFFFFFFF),
    muted = Color(0xFFEFEAE1),
    soft = Color(0xFFF4EFE6),
    border = Color(0xFFE7E1D6),
    borderStrong = Color(0xFFD9D1C3),

    text = Color(0xFF1C1B19),
    textSecondary = Color(0xFF5C574F),
    textTertiary = Color(0xFF6E685E),
    arabicWatermark = Color(0xFFEFE7DA),

    primary = Color(0xFF0E6E62),
    primaryDark = Color(0xFF08493F),
    primaryText = Color(0xFF0E6E62),
    primarySoft = Color(0xFFDDEFEB),
    primaryRing = Color(0xFFBFE0D9),
    primaryOnSoft = Color(0xFF0B4A42),
    primaryBright = Color(0xFF5FC4B2),

    error = Color(0xFFB23A26),
    errorDark = Color(0xFF7D2618),
    errorSoft = Color(0xFFFBE6E2),
    errorText = Color(0xFF8E2B1B),

    doneSoft = Color(0xFFEEF6F4),
    doneBorder = Color(0xFFCDE6E0),
    doneText = Color(0xFF7FA9A1),

    inkCard = Color(0xFF1C1B19),
    onInkCard = Color(0xFFFBF8F3),
    onInkCardMuted = Color(0xFFCFC7B8),
    inkCardTrack = Color(0xFF3A3833),
    inkCardBorder = Color(0xFF4A4740),

    nodeCurrent = Color(0xFF1C1B19),
    nodeCurrentShadow = Color(0xFF000000),
    nodeCurrentText = Color(0xFFFBF8F3),
    nodeLockedShadow = Color(0xFFDDD5C7),

    avatar = Color(0xFFE9AE5F),
    scrim = Color(0x731C1B19),
    white = Color(0xFFFFFFFF),
)

val DarkColors = AppColors(
    background = Color(0xFF161513),
    card = Color(0xFF211F1C),
    muted = Color(0xFF2A2824),
    soft = Color(0xFF1D1C19),
    border = Color(0xFF34312C),
    borderStrong = Color(0xFF45413A),

    text = Color(0xFFECE6DC),
    textSecondary = Color(0xFFABA498),
    textTertiary = Color(0xFF9A9387),
    arabicWatermark = Color(0xFF24211D),

    primary = Color(0xFF13806F),
    primaryDark = Color(0xFF0A4C42),
    primaryText = Color(0xFF5FC4B2),
    primarySoft = Color(0xFF173A33),
    primaryRing = Color(0xFF1F4A42),
    primaryOnSoft = Color(0xFF8FDCCB),
    primaryBright = Color(0xFF5FC4B2),

    error = Color(0xFFD0563F),
    errorDark = Color(0xFFE58A73),
    errorSoft = Color(0xFF3A1F1A),
    errorText = Color(0xFFF29C86),

    doneSoft = Color(0xFF1A2B27),
    doneBorder = Color(0xFF24453E),
    doneText = Color(0xFF6B9C93),

    inkCard = Color(0xFF2A2824),
    onInkCard = Color(0xFFF3EEE6),
    onInkCardMuted = Color(0xFFABA498),
    inkCardTrack = Color(0xFF3A3833),
    inkCardBorder = Color(0xFF4A4740),

    nodeCurrent = Color(0xFFECE6DC),
    nodeCurrentShadow = Color(0xFF9E978B),
    nodeCurrentText = Color(0xFF161513),
    nodeLockedShadow = Color(0xFF3D3A34),

    avatar = Color(0xFFE9AE5F),
    scrim = Color(0x99000000),
    white = Color(0xFFFFFFFF),
)
