package org.daeng2go.daeng2go_server.common.util.cookie;

import jakarta.servlet.http.Cookie;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * 업 무 : CookieUtils 클래스
 * 설 명 : 쿠키 관련 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-24   		최초작성
 */
@Component
public class CookieUtils {

    /**
     * @Method	- createSetSecondCookie
     * @Date	- 2024.07.03
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 쿠키 세팅 (시간 세팅 없는 메소드)
     * @param key 쿠키에 담을 key 값
     * @param value 쿠키에 담을 value 값
     * @param sec 쿠키 유지 시간 (단위: 초)
     * @Return	- Cookie
     */
    public Cookie createSetSecondCookie(String key, String value, Integer sec){

        // 객체 생성
        Cookie cookie = new Cookie(key, value);
        // 생명주기 시간
        cookie.setMaxAge(sec);
        // https 통신할때 true 값 로컬: false / 개발, 운영: true 로 변경
        cookie.setSecure(false);
        // 쿠키 적용범위
        cookie.setPath("/");
        // 클라이언트가 쿠키 수정 못하게 HttpOnly 설정 해줘야함 (*중요!)
        cookie.setHttpOnly(true);

        return cookie;
    }

    /**
     * @Method	- createSetMinCookie
     * @Date	- 2024.06.24
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 쿠키 세팅 (분 단위로 세팅)
     * @param key 쿠키에 담을 key 값
     * @param value 쿠키에 담을 value 값
     * @param min 쿠키 유지 시간 (단위: 분)
     * @Return	- Cookie
     */
    public Cookie createSetMinCookie(String key, String value, Integer min){

        // 객체 생성
        Cookie cookie = new Cookie(key, value);
        // 생명주기 시간
        cookie.setMaxAge(min * 60);
        // https 통신할때 true 값 로컬: false / 개발, 운영: true 로 변경
        cookie.setSecure(false);
        // 쿠키 적용범위
        cookie.setPath("/");
        // 클라이언트가 쿠키 수정 못하게 HttpOnly 설정 해줘야함 (*중요!)
        cookie.setHttpOnly(true);

        return cookie;
    }


    /**
     * @Method	- createSetHourCookie
     * @Date	- 2024.06.24
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 쿠키 세팅 (시간 단위로 세팅)
     * @param key 쿠키에 담을 key 값
     * @param value 쿠키에 담을 value 값
     * @param hour 쿠키 유지 시간 (단위: 시간)
     * @Return	- Cookie
     */
    public Cookie createSetHourCookie(String key, String value, Integer hour){

        // 객체 생성
        Cookie cookie = new Cookie(key, value);
        // 생명주기 시간
        cookie.setMaxAge(hour * 60 * 60);
        // https 통신할때 true 값 로컬: false / 개발, 운영: true 로 변경
        cookie.setSecure(false);
        // 쿠키 적용범위
        cookie.setPath("/");
        // 클라이언트가 쿠키 수정 못하게 HttpOnly 설정 해줘야함 (*중요!)
        cookie.setHttpOnly(true);

        return cookie;
    }

    /**
     * @Method	- createSetDayCookie
     * @Date	- 2024.06.24
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 쿠키 세팅 (시간 단위로 세팅)
     * @param key 쿠키에 담을 key 값
     * @param value 쿠키에 담을 value 값
     * @param day 쿠키 유지 시간 (단위: 일)
     * @Return	- Cookie
     */
    public Cookie createSetDayCookie(String key, String value, Integer day){

        // 객체 생성
        Cookie cookie = new Cookie(key, value);
        // 생명주기 시간
        cookie.setMaxAge(day * 24 * 60 * 60);
        // https 통신할때 true 값 로컬: false / 개발, 운영: true 로 변경
        cookie.setSecure(false);
        // 쿠키 적용범위
        cookie.setPath("/");
        // 클라이언트가 쿠키 수정 못하게 HttpOnly 설정 해줘야함 (*중요!)
        cookie.setHttpOnly(true);

        return cookie;
    }
}
