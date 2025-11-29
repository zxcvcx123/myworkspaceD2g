package org.daeng2go.daeng2go_server.common.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 업 무 : JacksonConfig 클래스
 * 설 명 : ObjectMapper Bean 등록 (ObjectMapper 를 계속 new 생성하면 성능저하의 원인이 될 수 있음)
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-20   		최초작성
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        // Null 값 제외 여부 (제외:NON_NULL / 포함: ALWAYS)
        objectMapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        // Map 객체의 Null 값 제외 여부 (제외: false / 포함: true)
        objectMapper.configure(SerializationFeature.WRITE_NULL_MAP_VALUES, true);
        // 필드값 없으면 무시
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper;
    }
}
