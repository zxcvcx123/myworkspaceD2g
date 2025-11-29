package org.daeng2go.daeng2go_server.common.util.response;

import lombok.RequiredArgsConstructor;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;


/**
 * 업 무 : ResponseUtils 클래스
 * 설 명 : ResponseEntity 응답 처리 로직
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-05-21   		최초작성
 */
@RequiredArgsConstructor
public class ResponseUtils<T> {

    /* 성공 S (200 종류) */
    public static final String S0001 = "S0001"; public static final String S0001_MSG = "성공";
    public static final String S0002 = "S0002"; public static final String S0002_MSG = "토큰 발급 성공";
    public static final String S0003 = "S0003"; public static final String S0003_MSG = "비밀번호 변경일 대상자 로그인";


    /* 클라이언트 측 오류 U (400 종류) */
    public static final String U0000 = "U0000"; // 클라이언트 안내 팝업에 보여질 내용들 예) 유효성 관련된 값들, 또는 반복 동작 오류 발생시
    public static final String U0001 = "U0001"; public static final String U0001_MSG = "입력값을 확인해주세요.";
    public static final String U0002 = "U0002"; public static final String U0002_MSG = "권한이 없습니다.";
    public static final String U0003 = "U0003"; public static final String U0003_MSG = "중복 값입니다.";
    public static final String U0004 = "U0004"; public static final String U0004_MSG = "가입된 계정이 있습니다.";
    public static final String U0005 = "U0005"; public static final String U0005_MSG = "탈퇴동의 여부를 확인해주세요.";
    public static final String U0006 = "U0006"; public static final String U0006_MSG = "만료된 토큰 입니다.";
    public static final String U0007 = "U0007"; public static final String U0007_MSG = "토큰 타입을 확인해주세요.";
    public static final String U0008 = "U0008"; public static final String U0008_MSG = "토큰 정보가 없습니다.";
    public static final String U0009 = "U0009"; public static final String U0009_MSG = "탈퇴처리된 계정입니다.";
    public static final String U0010 = "U0010"; public static final String U0010_MSG = "NICE인증 정보 시간이 만료 됐습니다.";
    public static final String U0011 = "U0011"; public static final String U0011_MSG = "탈퇴 후 7일 이내 가입이 불가합니다.";
    public static final String U0012 = "U0012"; public static final String U0012_MSG = "입력한 비밀번호가 다릅니다.";
    public static final String U0013 = "U0013"; public static final String U0013_MSG = "아이디가 존재하지 않습니다.";
    public static final String U0014 = "U0014"; public static final String U0014_MSG = "로그인 정보가 일치하지 않습니다.";
    public static final String U0015 = "U0015"; public static final String U0015_MSG = "로그인 유지시간이 만료 되었습니다.";
    public static final String U0016 = "U0016"; public static final String U0016_MSG = "반려견 정보가 없습니다.";
    public static final String U0017 = "U0017"; public static final String U0017_MSG = "정보를 찾을 수 없습니다.";
    public static final String U0018 = "U0018"; public static final String U0018_MSG = "답변이 누락되었습니다.";
    public static final String U0019 = "U0019"; public static final String U0019_MSG = "검색 결과가 없습니다.";
    public static final String U0020 = "U0020"; public static final String U0020_MSG = "요청 처리 실패";




    /* 서버 측 오류 E (500 종류) */
    public static final String E0001 = "E0001"; public static final String E0001_MSG = "서버처리 실패, 관리자에게 문의하세요.";
    public static final String E0002 = "E0002"; public static final String E0002_MSG = "회원가입 실패";
    public static final String E0003 = "E0003"; public static final String E0003_MSG = "NICE인증 요청 실패";

    public static final String E0004 = "E0004"; public static final String E0004_MSG = "데이타 처리에 실패하였습니다.";



    /**
     * @Method	- responseData
     * @Date	- 24.05.21
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 컨트롤러에서 ResponseEntity 응답할 때 data도 같이 넘겨주고 싶을 때
     * @param code 응답 코드
     * @param msg 응답 메세지
     * @param data 응답 데이터
     * @Return	- 응답 데이터 타입에 맞게 자동설정
     */
    public static <T> ResponseDTO<T> responseData(String code, String msg, T data){

        ResponseDTO.ResponseDTOBuilder builder = ResponseDTO.builder();

        return builder.code(code).msg(msg).data(data).build();
    }

    /**
     * @Method	- responseData
     * @Date	- 24.05.21
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 컨트롤러에서 ResponseEntity 응답할 때 data 없이 코드와 메세지만 넘겨주고 싶을 때
     * @param code 응답 코드
     * @param msg 응답 메세지
     * @Return	- ResponseDTO
     */
    public static <T> ResponseDTO<T> responseData(String code, String msg){

        ResponseDTO.ResponseDTOBuilder builder = ResponseDTO.builder();

        return builder.code(code).msg(msg).data(null).build();
    }




}
