package com.checkinclub.checkinclub_back.api;

import com.checkinclub.checkinclub_back.domain.user.dto.request.LoginRequest;
import com.checkinclub.checkinclub_back.domain.user.dto.request.SignupRequest;
import com.checkinclub.checkinclub_back.domain.user.dto.response.UserResponse;
import com.checkinclub.checkinclub_back.domain.user.service.UserService;
import com.checkinclub.checkinclub_back.global.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;



    @PostMapping("/signup")
    public ApiResponse<UserResponse> signup(@Valid @RequestBody SignupRequest signupRequest) {
        UserResponse response = userService.createUser(signupRequest);
        return ApiResponse.raceSuccess(response, "회원가입 완료 - 새로운 레이서 등록 완료! 레이스에 참가하세요!");
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        UserResponse response = userService.login(loginRequest);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("인증된 사용자만 접근 가능합니다.");
    }


//    @PutMapping("/{id}")
//    public ApiResponse<UserResponse> updateUser(@PathVariable Long id , @Valid @RequestBody UserUpdateRequest request) {
//        UserResponse response = userService.updateUser(id, request);
//        return ApiResponse.success(response, "레이서(회원) 정보가 업데이트되었습니다.");
//    }
}
