package com.checkinclub.checkinclub_back.domain.test;

import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInFileService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.SetBucketPolicyArgs;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final CheckInFileService localFiles;

    @Value("${minio.bucket}")
    private String bucketName;

    @Value("${minio.public-endpoint:${minio.endpoint}}")
    private String publicEndpoint;

    @Value("${file.storage:minio}")
    private String storage;

    @PostConstruct
    public void init() {
        if ("local".equalsIgnoreCase(storage)) return;
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("MinIO 버킷 생성: {}", bucketName);
            }
            String policy = "{\"Version\":\"2012-10-17\",\"Statement\":[{"
                    + "\"Effect\":\"Allow\",\"Principal\":\"*\","
                    + "\"Action\":[\"s3:GetObject\"],"
                    + "\"Resource\":[\"arn:aws:s3:::" + bucketName + "/*\"]}]}";
            minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());
            log.info("MinIO 버킷 공개(read) 정책 적용 완료: {}", bucketName);
        } catch (Exception e) {
            log.warn("MinIO 버킷 초기화 실패(무시하고 계속): {}", e.getMessage());
        }
    }

    public String uploadFile(MultipartFile file) {
        if ("local".equalsIgnoreCase(storage)) {
            return localFiles.uploadCheckInImage(file).getImageUrl();
        }
        try {
            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null && original.contains(".")) {
                ext = original.substring(original.lastIndexOf('.'));
            }
            String fileName = UUID.randomUUID() + ext;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            String base = publicEndpoint.endsWith("/")
                    ? publicEndpoint.substring(0, publicEndpoint.length() - 1)
                    : publicEndpoint;
            return base + "/" + bucketName + "/" + fileName;
        } catch (Exception e) {
            log.error("MinIO 업로드 실패 [{}]: {}", e.getClass().getSimpleName(), e.getMessage(), e);
            throw new RuntimeException("파일 업로드 실패: " + e.getMessage(), e);
        }
    }
}
