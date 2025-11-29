package org.daeng2go.daeng2go_server.common.util.response.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 업 무 : ResponseDTO 클래스
 * 설 명 : ResponseEntity 응답 DTO
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-05-21   		최초작성
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseDTO<T> {

    private String code; // 코드

    private String msg; // 메세지

    @JsonInclude(JsonInclude.Include.ALWAYS) // 이 필드는 null 허용
    private T data; // 데이터
    
}

