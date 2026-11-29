package uz.arabify.content;

/** Lug'atdagi so'z. */
public record WordView(
        Long id, String arabic, String transliteration, String meaning, String category,
        String exampleArabic, String exampleMeaning, String audioUrl) {

    public static WordView of(Word w, String audioUrl) {
        return new WordView(w.getId(), w.getArabic(), w.getTransliteration(), w.getMeaning(), w.getCategory(),
                w.getExampleArabic(), w.getExampleMeaning(), audioUrl);
    }
}
