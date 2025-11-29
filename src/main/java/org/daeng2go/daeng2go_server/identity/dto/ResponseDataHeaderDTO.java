package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : ResponseDataHeaderDTO 객체
 * 설 명 : NICE API 암호화 토큰 요청시 응답 받은 Header를 담기 위한 객체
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
public class ResponseDataHeaderDTO {

    @JsonProperty("CNTY_CD")
    private String CNTY_CD;         // 국가코드

    @JsonProperty("GW_RSLT_CD")
    private String GW_RSLT_CD;      // 코드번호

    @JsonProperty("GW_RSLT_MSG")
    private String GW_RSLT_MSG;     // 메세지



}
