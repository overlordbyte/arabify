package uz.arabify.content;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Alifbodagi bitta harf va uni talaffuz qilish haqida ma'lumot. */
@Entity
@Table(name = "letters")
public class Letter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int position;
    private String glyph;
    private String name;
    private String arabicName;
    private String sound;
    private String ipa;
    private boolean joinsLeft;
    private String pose;
    private String hint;
    private String steps;
    private String tip;
    private String audioKey;
    private Instant updatedAt = Instant.now();

    public Long getId() { return id; }
    public int getPosition() { return position; }
    public String getGlyph() { return glyph; }
    public void setGlyph(String glyph) { this.glyph = glyph; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getArabicName() { return arabicName; }
    public void setArabicName(String arabicName) { this.arabicName = arabicName; }
    public String getSound() { return sound; }
    public void setSound(String sound) { this.sound = sound; }
    public String getIpa() { return ipa; }
    public void setIpa(String ipa) { this.ipa = ipa; }
    public boolean isJoinsLeft() { return joinsLeft; }
    public void setJoinsLeft(boolean joinsLeft) { this.joinsLeft = joinsLeft; }
    public String getPose() { return pose; }
    public void setPose(String pose) { this.pose = pose; }
    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }
    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }
    public String getTip() { return tip; }
    public void setTip(String tip) { this.tip = tip; }
    public String getAudioKey() { return audioKey; }
    public void setAudioKey(String audioKey) { this.audioKey = audioKey; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
