package uz.arabify.common;

/** Telefon raqamini bir xil ko'rinishga keltirish: faqat raqamlar, masalan "998901234567". */
public final class Phones {

    private Phones() {
    }

    /** Noto'g'ri raqam bo'lsa null qaytaradi. */
    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() < 9 || digits.length() > 15) {
            return null;
        }
        // O'zbekiston raqami davlat kodisiz yozilgan bo'lsa: 901234567 -> 998901234567
        if (digits.length() == 9) {
            digits = "998" + digits;
        }
        return digits;
    }

    /** Ko'rsatish uchun yashirilgan raqam: 998901234567 -> +998 90 *** ** 67 */
    public static String mask(String phone) {
        if (phone == null || phone.length() < 6) {
            return "";
        }
        return "+" + phone.substring(0, phone.length() - 7) + " *** ** " + phone.substring(phone.length() - 2);
    }
}
