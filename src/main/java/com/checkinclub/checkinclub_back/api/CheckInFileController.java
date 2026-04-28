package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.personal.checkin.dto.FileUploadResponse;
import com.checkinclub.checkinclub_back.domain.personal.checkin.service.CheckInFileService;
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

    @PostMapping("/checkin-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCheckInImage(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = checkInFileService.uploadCheckInImage(file);

        return ResponseEntity.ok(
                ApiResponse.success(response, "체크인 이미지 업로드 완료")
        );
    }

    @PostMapping("/crew-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadCrewImage(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = checkInFileService.uploadCheckInImage(file);
        return ResponseEntity.ok(ApiResponse.success(response, "크루 커버 이미지 업로드 완료"));
    }

    @PostMapping("/profile-image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadProfileImage(
            @RequestPart("file") MultipartFile file
    ) {
        FileUploadResponse response = checkInFileService.uploadCheckInImage(file);
        return ResponseEntity.ok(ApiResponse.success(response, "프로필 이미지 업로드 완료"));
    }
}