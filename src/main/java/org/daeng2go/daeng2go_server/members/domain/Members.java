package org.daeng2go.daeng2go_server.members.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.daeng2go.daeng2go_server.breeds.domain.Breeds;
import org.daeng2go.daeng2go_server.commoncode.domain.CommonCode;
import org.daeng2go.daeng2go_server.mbti.domain.MembersMbtiInfo;
import org.daeng2go.daeng2go_server.pets.domain.Pets;
import org.daeng2go.daeng2go_server.pets.dto.PetsDTO;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "members")
public class Members {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_idx", nullable = false)
    @Schema(description = "고유 값", nullable = false, example = "1")
    private Integer memberIdx;

    @Size(max = 200)
    @NotNull
    @Column(name = "id", nullable = false, length = 200)
    @Schema(description = "아이디", nullable = false, example = "test123@test.com")
    private String id;

    @Size(max = 255)
    @NotNull
    @Column(name = "password", nullable = false)
    @Schema(description = "패스워드", nullable = false, example = "")
    private String password;

    @Column(name = "simple_pwd")
    @Schema(description = "간편비밀번호 (현재 미사용)", nullable = true, example = "미사용중")
    private Integer simplePwd;

    @Size(max = 100)
    @Column(name = "name", length = 100)
    @Schema(description = "이름", nullable = false, example = "홍길동")
    private String name;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "Asia/Seoul")
    @Column(name = "birthday")
    @Schema(description = "생년월일", nullable = false, example = "yyyy-MM-dd")
    private Date birthday;

    @Size(max = 20)
    @Column(name = "phone_number", length = 20)
    @Schema(description = "연락처", nullable = false, example = "010-1234-5678")
    private String phoneNumber;

    @Size(max = 100)
    @Column(name = "job", length = 100)
    @Schema(description = "직업", nullable = true, example = "무직")
    private String job;

    @Size(max = 100)
    @Column(name = "hobby", length = 100)
    private String hobby;

    @Column(name = "favoriteDogBreedIdx", nullable = false)
    private Integer favoriteDogBreedIdx;

    @Size(max = 255)
    @Column(name = "addr1")
    private String addr1;

    @Size(max = 255)
    @Column(name = "addr2")
    private String addr2;

    @Column(name = "post_code")
    private Integer postCode;

    @Size(max = 10)
    @Column(name = "calendar", length = 10)
    private String calendar;

    @Size(max = 4)
    @Column(name = "birthtime", length = 4)
    private String birthtime;

    @Column(name = "members_mbti_info_idx")
    private Integer membersMbtiInfoIdx;

    @Column(name = "gender")
    private Integer gender;

    @Size(max = 50)
    @Column(name = "grade", length = 50)
    private String grade;

    @Size(max = 20)
    @Column(name = "role", length = 20)
    private String role;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "reg_dt")
    private Timestamp regDt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "mod_dt")
    private Timestamp modDt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "login_dt")
    private Timestamp loginDt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "password_dt")
    private Timestamp passwordDt;

    @Size(max = 2)
    @Column(name = "password_nextchange_yn", length = 2)
    private String passwordNextchangeYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "dormancy_dt")
    private Timestamp dormancyDt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "del_dt")
    private Timestamp delDt;

    @Size(max = 50)
    @Column(name = "del_yn", length = 50)
    private String delYn;

    @Size(max = 255)
    @Column(name = "del_reason")
    private String delReason;

    @Size(max = 2)
    @Column(name = "terms_agree_yn", length = 2)
    private String termsAgreeYn;

    @Size(max = 2)
    @Column(name = "location_yn", length = 2)
    private String locationYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "location_yn_dt")
    private String locationYnDt;

    @Size(max = 2)
    @Column(name = "marketing_yn", length = 2)
    private String marketingYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "marketing_agree_dt")
    private Timestamp marketingAgreeDt;

    @Size(max = 2)
    @Column(name = "email_agree_yn", length = 2)
    private String emailAgreeYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "email_agree_dt")
    private Timestamp emailAgreeDt;

    @Size(max = 2)
    @Column(name = "auto_login_yn", length = 2)
    private String autoLoginYn;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
    @Column(name = "auto_login_reg_dt")
    private Timestamp autoLoginRegDt;

    @Size(max = 100)
    @Column(name = "recomm", length = 100)
    private String recomm;

    @Size(max = 100)
    @Column(name = "recomm_code", length = 100)
    private String recommCode;

    @Size(max = 100)
    @Column(name = "memo", length = 100)
    private String memo;

    @JsonProperty(value = "breed")
    @Transient
    private Breeds breed;

    @JsonProperty(value = "memberMbti")
    @Transient
    private MembersMbtiInfo memberMbti;

    @JsonProperty(value = "jobCode")
    @Transient
    private CommonCode jobCode;


    @JsonProperty(value = "calendarCode")
    @Transient
    private CommonCode calendarCode;

    @JsonProperty(value = "birthtimeCode")
    @Transient
    private CommonCode birthtimeCode;

    @JsonProperty(value = "gradeCode")
    @Transient
    private CommonCode gradeCode;


    @JsonProperty(value = "pets")
    @Transient
    private List<PetsDTO> pets;

}