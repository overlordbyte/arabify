package uz.arabify.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.http.Method;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import uz.arabify.config.AppProperties;

/**
 * MinIO bilan ishlash. Bucket yopiq: fayllarga faqat vaqtinchalik imzolangan havola orqali kiriladi.
 *
 * Ikkita mijoz bor:
 *  - client       backend MinIO bilan gaplashadi (masalan docker ichida http://minio:9000)
 *  - publicClient ilova va brauzer uchun havola yasaydi (masalan https://files.arabify.uz).
 *                 Havola imzosiga manzil ham kiradi, shuning uchun aynan tashqi manzil bilan imzolanadi.
 */
@Service
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);
    private static final int DOWNLOAD_MINUTES = 15;
    private static final int UPLOAD_MINUTES = 60;

    private final MinioClient client;
    private final MinioClient publicClient;
    private final String bucket;

    public StorageService(AppProperties props) {
        AppProperties.Minio config = props.minio();
        this.bucket = config.bucket();
        this.client = MinioClient.builder()
                .endpoint(config.endpoint())
                .credentials(config.accessKey(), config.secretKey())
                .region("us-east-1")
                .build();
        // Region oldindan berilgani uchun havola yasashda MinIO'ga so'rov yuborilmaydi
        this.publicClient = MinioClient.builder()
                .endpoint(config.publicEndpoint())
                .credentials(config.accessKey(), config.secretKey())
                .region("us-east-1")
                .build();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createBucketIfMissing() {
        try {
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("MinIO bucket yaratildi: {}", bucket);
            }
        } catch (Exception e) {
            log.warn("MinIO'ga ulanib bo'lmadi: {}", e.getMessage());
        }
    }

    /** Faylni yuklab olish yoki videoni ko'rish uchun 15 daqiqalik havola. Kalit bo'sh bo'lsa null. */
    public String downloadUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return null;
        }
        try {
            return publicClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucket)
                    .object(objectKey)
                    .expiry(DOWNLOAD_MINUTES, TimeUnit.MINUTES)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Havola yaratib bo'lmadi", e);
        }
    }

    /** Admin panel faylni to'g'ridan-to'g'ri MinIO'ga yuklashi uchun havola (PUT so'rovi). */
    public String uploadUrl(String objectKey, String contentType) {
        try {
            return publicClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.PUT)
                    .bucket(bucket)
                    .object(objectKey)
                    .expiry(UPLOAD_MINUTES, TimeUnit.MINUTES)
                    .extraHeaders(Map.of("Content-Type", contentType))
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Havola yaratib bo'lmadi", e);
        }
    }

    /** Yangi fayl uchun takrorlanmas kalit: videos/2026-11/3f2a...-dars.mp4 */
    public String newObjectKey(String folder, String fileName) {
        String safeName = fileName.toLowerCase().replaceAll("[^a-z0-9._-]", "-");
        if (safeName.length() > 80) {
            safeName = safeName.substring(safeName.length() - 80);
        }
        String month = LocalDate.now().toString().substring(0, 7);
        return folder + "/" + month + "/" + UUID.randomUUID() + "-" + safeName;
    }

    /** Fayl hajmi baytda. Fayl yo'q bo'lsa -1. */
    public long sizeOf(String objectKey) {
        try {
            StatObjectResponse stat = client.statObject(StatObjectArgs.builder().bucket(bucket).object(objectKey).build());
            return stat.size();
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Faylni o'chiradi. Tranzaksiya ichida chaqirilsa, faqat bazadagi o'zgarish muvaffaqiyatli saqlangandan keyin o'chiradi,
     * aks holda xato bo'lib bazadagi yozuv qolsa-yu, fayl yo'qolib qolardi.
     */
    public void delete(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteNow(objectKey);
                }
            });
        } else {
            deleteNow(objectKey);
        }
    }

    private void deleteNow(String objectKey) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectKey).build());
        } catch (Exception e) {
            log.warn("Faylni o'chirib bo'lmadi {}: {}", objectKey, e.getMessage());
        }
    }
}
