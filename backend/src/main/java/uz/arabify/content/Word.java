package uz.arabify.content;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Lug'atdagi bitta so'z. */
@Entity
@Table(name = "words")
public class Word {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String arabic;
    private String transliteration;
    private String meaning;
    private String category;
    private String exampleArabic;
    private String exampleMeaning;
    private String audioKey;
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getArabic() { return arabic; }
    public void setArabic(String arabic) { this.arabic = arabic; }
    public String getTransliteration() { return transliteration; }
    public void setTransliteration(String transliteration) { this.transliteration = transliteration; }
    public String getMeaning() { return meaning; }
    public void setMeaning(String meaning) { this.meaning = meaning; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getExampleArabic() { return exampleArabic; }
    public void setExampleArabic(String exampleArabic) { this.exampleArabic = exampleArabic; }
    public String getExampleMeaning() { return exampleMeaning; }
    public void setExampleMeaning(String exampleMeaning) { this.exampleMeaning = exampleMeaning; }
    public String getAudioKey() { return audioKey; }
    public void setAudioKey(String audioKey) { this.audioKey = audioKey; }
    public Instant getCreatedAt() { return createdAt; }
}
