package org.daeng2go.daeng2go_server.common.util.nullcheck;

import org.springframework.security.core.parameters.P;

/**
 * 업 무 : NullCheckUtil 클래스
 * 설 명 : Null 체크 관련 유틸 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-07-19   		최초작성
 */
public class NullCheckUtil {

    /**
     * @Method	- nullCheck
     * @Date	- 2024.07.19
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- null 인 경우 null 반환 / null 아닌 경우 매개변수 값 그대로 반환
     * @param object 어떤 값이든 가능 
     * @Return	- T
     */
    public static <T> T nullCheck(T object){

        return object != null ? object : null;
    }

    /**
     * @Method	- nullCheck
     * @Date	- 2024.07.19
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- (형변환 전용) null 인 경우 null 반환 / null 아닌 경우 매개변수 값 그대로 반환
     * @param object1 맨처음 검사할 값
     * @param castType 형변환 할 타입의 .class (예: Integer.class)
     * @param object2 형변환 할 값
     * @Return	- T
     */
    public static <T, C, R> C nullCheck(T object1, Class<C> castType ,R object2){

        if(object1 != null){

            if(object2 != null){
                // String ->  Integer 으로 변환할 때는 Integer.valueOf()
                if(object2 instanceof Integer && castType == Integer.class){
                    return (C) Integer.valueOf(String.valueOf(object2));
                }

                // Integer -> String 으로 변환할 때는 toString()
                if(object2 instanceof String && castType == String.class){
                    return (C) object2.toString();
                }

            }
        }

        return null;

    }

}
