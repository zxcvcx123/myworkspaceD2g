package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : ResponseDataBodyDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 응답 받은 Body  / 사용 URL: /digital/niceid/api/v1.0/common/crypto/token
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
public class ResponseDataBodyDTO {

    @JsonProperty("rsp_cd")
    private String rsp_cd;              // 응답코드

    @JsonProperty("result_cd")
    private String result_cd;           // 응답상세코드

    @JsonProperty("site_code")
    private String site_code;           // 사이트코드

    @JsonProperty("token_version_id")
    private String token_version_id;    // 서버 토큰 버전

    @JsonProperty("token_val")
    private String token_val;           // 암복호화를 위한 서버 토큰 값

    @JsonProperty("period")
    private String period;              // 토큰 만료 시간
}
