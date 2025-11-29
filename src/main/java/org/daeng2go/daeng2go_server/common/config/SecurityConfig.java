package org.daeng2go.daeng2go_server.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.daeng2go.daeng2go_server.common.util.ratelimit.RateLimiterUtil;
import org.daeng2go.daeng2go_server.common.util.redis.RedisUtil;
import org.daeng2go.daeng2go_server.jwt.JwtTokenFactory;
import org.daeng2go.daeng2go_server.jwt.filter.AdminLoginFilter;
import org.daeng2go.daeng2go_server.jwt.filter.CustomLogoutFilter;
import org.daeng2go.daeng2go_server.jwt.filter.JwtFilter;
import org.daeng2go.daeng2go_server.jwt.filter.LoginFilter;
import org.daeng2go.daeng2go_server.jwt.service.JwtTokenService;
import org.daeng2go.daeng2go_server.jwt.service.impl.CustomAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * 업 무 : SecurityConfig 클래스
 * 설 명 : SpringSecurity 관련 설정 / JWT 인증, 로그인 필터 등등...
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
public class SecurityConfig {

    private final JwtTokenFactory jwtTokenFactory;

    private final AuthenticationConfiguration authenticationConfiguration;

    private final CustomAuthenticationProvider customAuthenticationProvider;

    private final JwtTokenService jwtTokenService;

    private final JwtPropertiesConfig jwtPropertiesConfig;

    private final RedisUtil redisUtil;

    private final RateLimiterUtil rateLimiterUtil;

    private final ObjectMapper objectMapper;

    /* AuthenticationManager */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /* 비밀번호 암호화 관련 Bean 등록 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt Encoder 사용
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /* 스프링 시큐리티 필터 설정 */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {

        /* REST API 방식이여서 basic auth 및 crsf 보안 사용 안함 */
        // basic
        httpSecurity.httpBasic(basic -> basic.disable());

        // crsf
        httpSecurity.csrf(auth -> auth.disable());

        // formLogin 사용안함
        httpSecurity.formLogin(form -> form.disable());

        // 세션 방식 기능 사용안함 (JWT 사용)
        httpSecurity.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 로그아웃 별도로 처리하기 때문에 disabled
        httpSecurity.logout(logout -> logout.disable());

        // cors 설정
        httpSecurity.cors((cors) -> cors
                .configurationSource(new CorsConfigurationSource() {
                    @Override
                    public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {

                        CorsConfiguration configuration = new CorsConfiguration();

                        // CORS 허용 주소 설정
                        configuration.setAllowedOrigins(Arrays.asList(
                                "https://www.daeng2go.com",
                                "https://devwww.daeng2go.com",
                                "https://devapi.daeng2go.com",
                                "https://devbo.daeng2go.com",
                                "https://api.daeng2go.com",
                                "https://d2gbo.daeng2go.com",
                                "https://bo.daeng2go.com",
                                "https://d2gwww.daeng2go.com",
                                "http://localhost:3000"
                        ));

                        // GET, POST 호출방식 허용 여부 / "*" => 모두허용
                        configuration.setAllowedMethods(Collections.singletonList("*"));
                        // 프론트 서버쪽에서 Credentials 관련 설정을 하면 무조건 true로 해줘야함
                        configuration.setAllowCredentials(true);
                        // 허용할 헤더
                        configuration.setAllowedHeaders(Collections.singletonList("*"));
                        // 허용 시간 (단위: 초) (현재: 21600 => 360분=> 6시간)
                        configuration.setMaxAge(21600L);

                        // 클라이언트 쪽으로 헤더를 보내줄 때 Authorization (jwt토큰)을 보내줘야하기때문에 허용해줘야함
                        configuration.setExposedHeaders(Collections.singletonList("Authorization"));

                        return configuration;
                    }
                }));

        // path 경로별 인가 작업
        httpSecurity.authorizeHttpRequests((auth) -> auth
                // permitAll: 해당 path에 대해서 모든 요청을 허가
                .requestMatchers("/**").permitAll()
                // hasRole: 권한에 따른 요청 허가
                .requestMatchers("/admin").hasRole("ADMIN")
                // 그 외 모든 요청에 대해서 인증을 필요로함
                .anyRequest().authenticated());

        // JWT 인증
        httpSecurity.addFilterBefore(new JwtFilter(jwtTokenFactory), LoginFilter.class);

        // 로그인 인증
        httpSecurity.addFilterAt(new LoginFilter(authenticationManager(authenticationConfiguration),
                        customAuthenticationProvider,
                        jwtTokenFactory,
                        jwtTokenService,
                        jwtPropertiesConfig,
                        redisUtil,
                        rateLimiterUtil,
                        objectMapper
                ),
                UsernamePasswordAuthenticationFilter.class);

        // 로그인 인증
        httpSecurity.addFilterAt(new AdminLoginFilter(authenticationManager(authenticationConfiguration),
                        jwtTokenFactory,
                        jwtTokenService,
                        jwtPropertiesConfig,
                        redisUtil,
                        rateLimiterUtil
                ),
                UsernamePasswordAuthenticationFilter.class);


        // 로그아웃 설정
        httpSecurity.addFilterBefore(new CustomLogoutFilter(jwtTokenFactory, redisUtil), LogoutFilter.class);

        return httpSecurity.build();


    }


}
