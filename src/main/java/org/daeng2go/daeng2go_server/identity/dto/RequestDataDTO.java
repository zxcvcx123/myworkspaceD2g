package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 업 무 : RequestDataDTO 객체
 * 설 명 : NICE API 요청 데이터 암호화 하기 위한 전용 객체 (encryptAES 함수 매개변수로 활용 중)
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
public class RequestDataDTO {

    @JsonProperty("requestno")
    private String requestno;   // 서비스 요청 고유번호, 필수 값

    @JsonProperty("returnurl")
    private String returnurl;   // 인증결과 받을 url, 필수 값

    @JsonProperty("sitecode")
    private String sitecode;    // 사이트 코드, 필수 값

    @JsonProperty("authtype")
    private String authtype;    // 인증수단 (M: 휴대폰 인증, C: 카드본인확인인증, X: 인증서 인증, U: 공동인증서, F: 금융인증서, S: PASS인증서)

    @JsonProperty("mobilceco")
    private String mobilceco;   // 이동통신사 우선 선택 (S : SKT, K : KT, L : LGU+)

    @JsonProperty("businessno")
    private String businessno;  // 사업자번호 (법인인증에 한함)

    @JsonProperty("methodtype")
    private String methodtype;  // 결과 url 전달시 http method 타입 (get만 설정 가능)

    @JsonProperty("popupyn")
    private String popupyn;     // popup Y, N

    @JsonProperty("receivedata")
    private String receivedata; // 인증 후 전달 받을 데이터 세팅 (요청 값 그대로 리턴됨)

}
