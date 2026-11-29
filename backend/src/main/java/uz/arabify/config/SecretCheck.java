package uz.arabify.config;

import java.util.List;

/** .env.example dagi namunaviy matn haqiqiy maxfiy qiymat sifatida qoldirilmaganini tekshiradi. */
public final class SecretCheck {

    private static final List<String> PLACEHOLDERS = List.of("bu-yerga", "bu_yerga", "kamida", "change-me", "changeme");

    private SecretCheck() {
    }

    public static boolean isPlaceholder(String value) {
        String lower = value.toLowerCase();
        return PLACEHOLDERS.stream().anyMatch(lower::contains);
    }
}
