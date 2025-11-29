package org.daeng2go.daeng2go_server.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 업 무 : JwtPropertiesConfig 클래스
 * 설 명 : Jwt 관련 속성 값들 모음 집
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@ConfigurationProperties(prefix = "jwt.private")
@Getter
@Setter
public class JwtPropertiesConfig {

    private String refreshDefaultTokenTimer;
    private String refreshAutoTokenTimer;
    private String accessTokenTimer;

}
