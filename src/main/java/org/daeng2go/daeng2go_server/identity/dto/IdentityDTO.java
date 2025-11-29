package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : IdentityDTO 객체
 * 설 명 : NICE API 정상 호출 후 복호화 된 데이터 객체
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-25   		최초작성
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdentityDTO {

    @JsonProperty(value = "enctime")
    private String enctime;         // 암호화 일시

    @JsonProperty(value = "requestno")
    private String requestno;       // NICE 인증 요청시 고유번호

    @JsonProperty(value = "responseno")
    private String responseno;      // NICE 인증 응답시 고유번호

    @JsonProperty(value = "utf8_name")
    private String utf8_name;       // 이름

    @JsonProperty(value = "birthdate")
    private String birthdate ;      // 생년월일

    @JsonProperty(value = "gender")
    private String gender;          // 성별 여성: 0, 남성: 1

    @JsonProperty(value = "nationalinfo")
    private String nationalinfo;    // 내외국인 내국인: 0, 외국인: 1

    @JsonProperty(value = "ci")
    private String ci;              // 개인 식별 코드(CI)

    @JsonProperty(value = "di")
    private String di;              // 개인 식별 코드(DI)

    @JsonProperty(value = "mobileco")
    private String mobileco;        // 이동통신사 1: SKT, 2: KT, 3: LG, 5: SKT알뜰, 6: KT알뜰, 7: LG알뜰

    @JsonProperty(value = "mobileno")
    private String mobileno;        // 휴대폰번호

    @JsonProperty(value = "authtype")
    private String authtype;        // 인증수단 M: 휴대폰인증, C: 카드본인확인, X: 공동인증서, F: 금융인증서, S: PASS인증서

    @JsonProperty(value = "sMessage")
    private String sMessage;        // 상태메세지

    @JsonProperty(value = "resultcode")
    private String resultcode;      // 응답 코드


}
