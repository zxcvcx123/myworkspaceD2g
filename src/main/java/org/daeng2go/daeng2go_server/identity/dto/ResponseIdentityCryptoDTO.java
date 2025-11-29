package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : ResponseIdentityCryptoDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 응답 받은 Header와 Body를 담기 위한 객체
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
public class ResponseIdentityCryptoDTO {

    @JsonProperty("dataHeader")
    private ResponseDataHeaderDTO dataHeader;

    @JsonProperty("dataBody")
    private ResponseDataBodyDTO dataBody;
}
