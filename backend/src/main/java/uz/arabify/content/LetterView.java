package uz.arabify.content;

import java.util.List;
import uz.arabify.common.Lines;

/** Ilovaga qaytariladigan harf ma'lumoti. audioUrl 15 daqiqa amal qiladi. */
public record LetterView(
        Long id, int position, String glyph, String name, String arabicName, String sound, String ipa,
        boolean joinsLeft, String pose, String hint, List<String> steps, String tip, String audioUrl) {

    public static LetterView of(Letter l, String audioUrl) {
        return new LetterView(l.getId(), l.getPosition(), l.getGlyph(), l.getName(), l.getArabicName(), l.getSound(),
                l.getIpa(), l.isJoinsLeft(), l.getPose(), l.getHint(), Lines.split(l.getSteps()), l.getTip(), audioUrl);
    }
}
