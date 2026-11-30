package uz.arabify.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.arabify.common.ApiException;
import uz.arabify.storage.StorageService;

/**
 * Fayl yuklash. Brauzer katta videoni backend orqali emas, to'g'ridan-to'g'ri MinIO'ga yuklaydi:
 * 1) bu yerdan imzolangan havola olinadi, 2) fayl shu havolaga PUT qilinadi, 3) kalit kurs/darsga saqlanadi.
 */
@RestController
@RequestMapping("/api/admin/files")
public class AdminFileController {

    /** Papka -> ruxsat etilgan fayl turi boshlanishi. */
    private static final Map<String, String[]> ALLOWED = Map.of(
            "videos", new String[]{"video/"},
            "materials", new String[]{"application/pdf", "audio/", "application/zip", "application/x-zip-compressed", "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"},
            "covers", new String[]{"image/png", "image/jpeg", "image/webp"},
            "audio", new String[]{"audio/"});

    private final StorageService storage;

    public AdminFileController(StorageService storage) {
        this.storage = storage;
    }

    public record UploadRequest(@NotBlank String folder, @NotBlank @Size(max = 200) String fileName, @NotBlank @Size(max = 100) String contentType) {
    }

    public record UploadResponse(String objectKey, String uploadUrl) {
    }

    public record LinkResponse(String url) {
    }

    @PostMapping("/upload-url")
    public UploadResponse uploadUrl(@Valid @RequestBody UploadRequest body) {
        String[] types = ALLOWED.get(body.folder());
        if (types == null) {
            throw ApiException.badRequest("Noma'lum papka");
        }
        boolean typeOk = false;
        for (String type : types) {
            if (body.contentType().startsWith(type)) {
                typeOk = true;
            }
        }
        if (!typeOk) {
            throw ApiException.badRequest("Bu papkaga bunday turdagi fayl yuklab bo'lmaydi: " + body.contentType());
        }
        String key = storage.newObjectKey(body.folder(), body.fileName());
        return new UploadResponse(key, storage.uploadUrl(key, body.contentType()));
    }

    /** Admin panelda faylni ko'rish (masalan videoni oldindan tomosha qilish) uchun havola. */
    @GetMapping("/url")
    public LinkResponse url(@RequestParam String key) {
        if (key.contains("..")) {
            throw ApiException.badRequest("Fayl kaliti noto'g'ri");
        }
        return new LinkResponse(storage.downloadUrl(key));
    }
}
