package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : RequestDataBodyDTO 객체
 * 설 명 : NICE API 암호화 토큰 호출 때 필요한 객체 / 사용 URL: /digital/niceid/api/v1.0/common/crypto/token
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
public class RequestDataBodyDTO {

    @JsonProperty("req_dtim")
    private String req_dtim;    // 요청일시 (YYYYMMMDDDHH24MISS)

    @JsonProperty("req_no")
    private String req_no;      // 요청고유번호 (고유 식별값)

    @JsonProperty("enc_mode")
    private String enc_mode;    // 사용할 암복호화 구분 / 1 고정

}
