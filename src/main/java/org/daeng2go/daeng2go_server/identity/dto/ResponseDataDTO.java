package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : ResponseDataDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 응답 받은 데이터를 view form data에 넣어주기 위한 객체 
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
public class ResponseDataDTO {

    @JsonProperty(value = "req_no")
    private String req_no;              // 요청 고유번호 (고유식별 값)

    @JsonProperty(value = "key")
    private String key;                 // ket

    @JsonProperty(value = "iv")
    private String iv;                  // iv

    @JsonProperty(value = "hmac_key")
    private String hmac_key;            // hmacKey

    @JsonProperty(value = "token_version_id")
    private String token_version_id;    // 암호화에 사용된 토큰 버전

    @JsonProperty(value = "enc_data")
    private String enc_data;            // form data에 넣어줄 암호화된 EncData

    @JsonProperty(value = "integrity_value")
    private String integrity_value;     // EncData의 무결성 값

}
