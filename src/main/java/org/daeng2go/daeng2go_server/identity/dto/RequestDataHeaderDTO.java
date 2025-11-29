package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : RequestDataHeaderDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 필요한 헤더 객체 / 사용 URL: /digital/niceid/api/v1.0/common/crypto/token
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
public class RequestDataHeaderDTO {

   @JsonProperty("CNTY_CD")
   private String CNTY_CD;    // 이용언어 / ko 고정

}
