package org.daeng2go.daeng2go_server.common.util.http;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.function.Consumer;

/**
 * 업 무 : CommonHttpClient 클래스
 * 설 명 : RestClient 를 좀더 쉽고 코드 수를 줄이기 위해 작성
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-05-21   		최초작성
 */
@RequiredArgsConstructor
@Component
public class CommonHttpClient {

    private final RestClient restClient;


    /* 제네릭 타입을 활용해 어떤 타입이 와도 대응할 수 있음 */


    /**
     * @Method	- postClient
     * @Date	- 24.05.21
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- post 외부 api 호출 (헤더 포함 x)
     * @param requestUri 호출 주소
     * @param requestBody 요청시 body 값
     * @param resultClass 응답 받을 객체 형태
     * @Return	- resultClass
     */
    public <T, R> R postClient(String requestUri, T requestBody, Class<R> resultClass) {
        return  restClient.post()
                .uri(requestUri)
                .body(requestBody)
                .retrieve()
                .body(resultClass);
    }

    /**
     * @Method	- postClientWithHeader
     * @Date	- 24.06.20
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- post 외부 api 호출 (헤더 포함 o)
     * @param requestUri 호출 주소
     * @param requestBody 요청시 body 값
     * @param requestHeader 요청시 header 값
     * @param resultClass 응답 받을 객체 형태
     * @Return	- resultClass
     */
    public <T, R> R postClientWithHeader(String requestUri, T requestBody, Consumer<HttpHeaders> requestHeader, Class<R> resultClass){
        return  restClient.post()
                .uri(requestUri)
                .headers(requestHeader)
                .body(requestBody)
                .retrieve()
                .body(resultClass);
    }

    /**
     * @Method	- getClient
     * @Date	- 24.05.21
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- get 외부 api 호출
     * @param requestUri 호출 주소
     * @param resultClass 응답 받을 객체 형태
     * @Return	- resultClass
     */

    public <T> T getClient(String requestUri, Class<T> resultClass){

        T result;

        return result = restClient.get()
                .uri(requestUri)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(resultClass);

    }

    /* 싱글톤 패턴 적용 */
    private static class RestClientHolder {
        private static final RestClient INSTANCE = RestClient.create();
    }

    /* 싱글톤 패턴 적용 */
    public CommonHttpClient() {
        this.restClient = RestClientHolder.INSTANCE;
    }
}
