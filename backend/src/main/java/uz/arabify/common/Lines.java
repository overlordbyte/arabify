package uz.arabify.common;

import java.util.Arrays;
import java.util.List;

/** Bazada har bir band alohida qatorda saqlanadigan matnlar uchun yordamchi. */
public final class Lines {

    private Lines() {
    }

    public static List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split("\n")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public static String join(List<String> lines) {
        if (lines == null) {
            return "";
        }
        return String.join("\n", lines.stream().map(String::trim).filter(s -> !s.isEmpty()).toList());
    }
}
