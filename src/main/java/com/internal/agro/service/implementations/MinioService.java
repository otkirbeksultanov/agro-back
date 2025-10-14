package com.internal.agro.service.implementations;

import com.internal.agro.util.MinioProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    public String uploadFile(MultipartFile file, String folder) {
        try {
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String objectName = folder + "/" + filename;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            return String.format("%s/%s/%s", minioProperties.getUrl(),
                    minioProperties.getBucketName(),
                    objectName);

        } catch (Exception e) {
            log.error("Ошибка при загрузке файла в Minio", e);
            throw new RuntimeException("Ошибка при загрузке файла в Minio: " + e.getMessage(), e);
        }
    }

    public void deleteFile(String objectName) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(minioProperties.getBucketName())
                        .object(objectName)
                        .build()
        );
    }
}

