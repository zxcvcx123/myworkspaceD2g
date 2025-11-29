package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : RequestIdentityCryptoDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 Body 안에 들어갈 객체 / 사용 URL: /digital/niceid/api/v1.0/common/crypto/token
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
public class RequestIdentityCryptoDTO {

    @JsonProperty("dataHeader")
    private RequestDataHeaderDTO dataHeader;

    @JsonProperty("dataBody")
    private RequestDataBodyDTO dataBody;

}




