package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.FileUploadResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInFileService;
import com.checkinclub.checkinclub_back.domain.test.MinioService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CheckInFileController {

    private final CheckInFileService checkInFileService;
    private final MinioService minioService;

    private FileUploadResponse uploadToMinio(MultipartFile file) {
        String url = minioService.uploadFile(file);
        return FileUploadResponse.builder()
                .imageUrl(url)
                .originalFilename(file.getOriginalFilename())
                .size(file.getSize())
                .build();
    }

    @PostMapping("/checkin-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCheckInImage(
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(uploadToMinio(file), "체크인 이미지 업로드 완료")
        );
    }

    @PostMapping("/crew-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCrewImage(
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(ApiResponse.success(uploadToMinio(file), "크루 커버 이미지 업로드 완료"));
    }

    @PostMapping("/profile-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadProfileImage(
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(ApiResponse.success(uploadToMinio(file), "프로필 이미지 업로드 완료"));
    }
}
