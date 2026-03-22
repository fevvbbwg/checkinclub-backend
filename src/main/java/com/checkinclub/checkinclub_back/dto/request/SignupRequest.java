package com.checkinclub.checkinclub_back.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {

    @NotBlank(message = "유저아이디는 필수입니다.")
    private String username;


    @NotBlank(message= "비밀번호는 필수입니다.")
    @Size(min=8 , message="비밀번호는 최소 8자 이상이어야 합니다.")
    private String password;

    @NotBlank(message = "이름은 필수입니다.")
    private String name;
}
