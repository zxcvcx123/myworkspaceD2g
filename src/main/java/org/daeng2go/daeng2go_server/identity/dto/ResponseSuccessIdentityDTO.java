package org.daeng2go.daeng2go_server.identity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;

/**
 * 업 무 : ResponseSuccessIdentityDTO 객체
 * 설 명 : NICE 인증 받은 사용자가 NICE로 부터 받은 쿼리 스트링 값을 담을 객체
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
public class ResponseSuccessIdentityDTO {

    // interface로 그룹 지정해 특정 그룹에서만 Vaild 사용가능하게 지정 가능
    public interface identityEnc {}      // 복호화 작업할 때

    @NotNull(
            groups = {ResponseSuccessIdentityDTO.identityEnc.class},
            message = "필수 값이 누락 됐습니다."
    )
    @JsonProperty(value = "token_version_id")
    private String token_version_id;    // 서버 토큰 버전

    @NotNull(
            groups = {ResponseSuccessIdentityDTO.identityEnc.class},
            message = "필수 값이 누락 됐습니다."
    )
    @JsonProperty(value = "enc_data")
    private String enc_data;            // 응답 받은 암호화된 인증결과

    @NotNull(
            groups = {ResponseSuccessIdentityDTO.identityEnc.class},
            message = "필수 값이 누락 됐습니다."
    )
    @JsonProperty(value = "integrity_value")
    private String integrity_value;     // enc_data의 무결성 값

    @JsonProperty(value = "identity_value")
    private String identity_value;      // REQNO 고유 식별 값 (쿠키에 담겨있는 값 Key: identity_value)


}
