package org.daeng2go.daeng2go_server.members.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.pets.dto.PetsDTO;
import org.hibernate.validator.constraints.Length;
import org.springframework.data.relational.core.sql.In;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 업 무 : MembersDTO 객체
 * 설 명 : 회원관련 전송 객체
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembersDTO {

    // interface로 그룹 지정해 특정 그룹에서만 Vaild 사용가능하게 지정 가능
    public interface Add {}                 // 회원가입
    
    public interface Update{}               // 회원정보 수정
    public interface IdCheck {}             // 아이디 중복체크
    
    public interface IdentityCheck {}       // 이름, 휴대폰 검사

    public interface PasswordCheck{}        // 비밀번호 변경 또는 비밀번호로 인증할 때

    @JsonProperty(value = "memberIdx")
    private Integer memberIdx;              // idx


    @Size(
            groups = {Add.class, IdCheck.class},
            max = 200, message = "아이디는 최대 200자 까지만 작성 가능합니다."
    )
    @NotNull(groups = {Add.class, IdCheck.class},message = "아이디는 필수 값 입니다.")
    @NotEmpty(groups = {Add.class, IdCheck.class},message = "아이디는 필수 값 입니다.")
    @Pattern(
            groups = {Add.class, IdCheck.class},
            regexp = "^[가-힣a-zA-Z0-9,./\\-_ ]{6,12}@[a-z0-9.-]+\\.[a-z]{2,6}$",
            message = "올바른 이메일 형식이 아닙니다."
    )
    @JsonProperty(value = "id")
    private String id;                      // 회원아이디

    @NotNull(groups = {Add.class, PasswordCheck.class}, message = "비밀번호는 필수 값입니다.")
    @Pattern(
            groups = {Add.class, PasswordCheck.class},
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_])[A-Za-z\\d\\W_]{8,20}$",
            message = "비밀번호는 8~20자의 영문 대/소문자, 숫자, 특수문자 중 3가지 이상을 혼용하여 입력해 주세요."
    )
    @JsonProperty(value = "password")
    private String password;                // 비밀번호

    @JsonProperty(value = "passwordMatch")
    private String passwordMatch;           // 비밀번호 확인

    @JsonProperty(value = "passwordOrigin")
    private String passwordOrigin;          // 비밀번호 입력시 기존 비밀번호

    @JsonProperty(value = "simplePwd")
    private String simplePwd;               // 간편비밀번호

    @NotNull(groups = {Add.class})
    @Pattern(
            groups = {Add.class},
            regexp = "^[a-zA-Z가-힣]+$",
            message = "이름은 영문 대/소문자와 한글만 입력 가능합니다. 띄어쓰기 불가"
    )
    @JsonProperty(value = "name")
    private String name;                    // 이름

//    @NotNull(groups = {Add.class})
//    @Pattern(
//            groups = {Add.class},
//            regexp = "^\\d{8}$",
//            message = "생년월일은 YYYYMMDD 형태로만 입력 가능합니다."
//    )
    @JsonProperty(value = "birthday")
    private String birthday;                // 생년월일

    @NotNull(groups = {Add.class})
    @Pattern(
            groups = {Add.class, IdentityCheck.class},
            regexp = "^.{10,11}$",
            message = "잘못된 휴대폰번호 입니다."
    )
    @JsonProperty(value = "phoneNumber")
    private String phoneNumber;             // 휴대폰번호

    @JsonProperty(value = "job")
    private String job;                     // 직업

    @Pattern(
            groups = {Add.class, Update.class},
            regexp = "^[가-힣a-zA-Z0-9,./\\-_ ]{0,100}$",
            message = "띄어쓰기, ./-_, 제외한 특수문자를 입력할 수 없습니다."
    )
    @JsonProperty(value = "hobby")
    private String hobby;                   // 취미

    @JsonProperty(value = "favoriteDogBreedIdx")
    private String favoriteDogBreedIdx;    // 좋아하는 견종

    @JsonProperty(value = "addr1")
    private String addr1;                   // 주소 1

    @JsonProperty(value = "addr2")
    private String addr2;                   // 주소 2

    @JsonProperty(value = "postCode")
    private Integer postCode;               // 우편번호

    @JsonProperty(value = "calendar")
    private String calendar;                // 양/음력

    @JsonProperty(value = "birthtime")
    private String birthtime;               // 태어난 시간

    @JsonProperty(value = "membersMbtiInfoIdx")
    private String membersMbtiInfoIdx;     // 회원mbti idx 값

    @JsonProperty(value = "gender")
    private Integer gender;                 // 성별

    @JsonProperty(value = "grade")
    private String grade;                   // 회원등급

    @JsonProperty(value = "role")
    private String role;                    // 회원권한

    @JsonProperty(value = "regDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp regDt;                // 회원 가입일

    @JsonProperty(value = "modDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp modDt;                // 회원 수정일

    @JsonProperty(value = "loginDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp loginDt;              // 회원 접속일

    @JsonProperty(value = "passwordDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp passwordDt;           // 비밀번호 등록, 수정일

    @Pattern(regexp = "^[YN]$", message = "비밀번호 다음에 변경하기 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "passwordNextchangeYn")
    private String passwordNextchangeYn;    // 비밀번호 다음에 변경하기 여부

    @JsonProperty(value = "dormancyDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp dormancyDt;           // 휴면 처리일

    @JsonProperty(value = "delDt")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    private Timestamp delDt;                // 탈퇴일

    @Pattern(regexp = "^[YN]$", message = "탈퇴여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "delYn")
    private String delYn;                   // 탈퇴구분 Y: 탈퇴 / N: 회원

    @JsonProperty(value = "delReason")
    private String delReason;               // 탈퇴사유

    @Pattern(regexp = "^[YN]$", message = "필수 약간 동의 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "termsAgreeYn")
    private String termsAgreeYn;            // 필수 약관 동의 여부

    @Pattern(regexp = "^[YN]$", message = "위치기반 서비스 이용 동의 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "locationYn")
    private String locationYn;              // 위치기반 서비스 이용 동의 여부

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @JsonProperty(value = "locationYnDt")
    private String locationYnDt;              // 위치기반 서비스 이용 동의 여부 시간

    @Pattern(regexp = "^[YN]$", message = "마케팅 활용 동의 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "marketingYn")
    private String marketingYn;             // 마케팅 활용 동의 여부 (push 알람)

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @JsonProperty(value = "marketingAgreeDt")
    private Timestamp marketingAgreeDt;     // 알람 동의 시간

    @Pattern(regexp = "^[YN]$", message = "이메일 수신 동의 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "emailAgreeYn")
    private String emailAgreeYn;            // 이메일 수신 동의 여부

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @JsonProperty(value = "emailAgreeDt")
    private Timestamp emailAgreeDt;         // 이메일 수신 동의일

    @Pattern(regexp = "^[YN]$", message = "자동 로그인 여부는 Y, N 만 가능합니다.")
    @JsonProperty(value = "autoLoginYn")
    private String autoLoginYn;             // 자동 로그인 여부


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @JsonProperty(value = "autoLoginRegDt")
    private Timestamp autoLoginRegDt;       // 자동 로그인 등록일

    @JsonProperty(value = "recomm")
    private String recomm;                  // 추천인

    @JsonProperty(value = "recommCode")
    private String recommCode;              // 회원추천코드

    @JsonProperty(value = "pets")
    private PetsDTO pets;                   // 반려견 정보

    @JsonView
    @JsonProperty(value = "identity")
    private ResponseSuccessIdentityDTO identity; // enc date;

}
