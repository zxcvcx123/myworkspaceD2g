package org.daeng2go.daeng2go_server.members.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.jwt.service.impl.UserDetailsImpl;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;

/**
 * 업 무 : MembersService 인터페이스
 * 설 명 : 회원 관련 서비스
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-04   		최초작성
 */
public interface MembersService {

    /**
     * @param mode 모드
     * @param user 유저
     * @param request 요청정보
     * @param successIdentityDTO end_data (NICE)
     * @throws JsonProcessingException
     * @Method - returnCheckDecInfo
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 복호화해서 검증
     * @Return - IdentityDTO
     */
    IdentityDTO returnCheckDecInfo(ResponseSuccessIdentityDTO successIdentityDTO,
                                   HttpServletRequest request,
                                   UserDetailsImpl user,
                                   String mode) throws Exception;

    /**
     * @param membersDTO
     * @throws IOException
     * @Method - addMember
     * @Date - 24.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입
     * @Return - Integer 가입 실패 0, 가입 성공 1, 이미 계정이 있는경우 2, 반려견 등록번호가 있는 경우 3, 비밀번호 확인 값이 불일치 하는 경우: 4
     */
    Members addMembers(MembersDTO membersDTO) throws Exception;

    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - idCheckMember
     * @Date - 24.06.07
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 중복확인
     * @Return - Integer 중복: 1이상, 사용가능: 0
     */
    void idCheckMember(MembersDTO membersDTO) throws Exception;

    /**
     * @param membersDTO DTO
     * @Method - identityCheck
     * @Date - 2024.06.07
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입시 휴대폰 번호 체크 (NICE 인증 도입되면 제거예정)
     * @Return - void
     */
    void identityCheck(MembersDTO membersDTO);

    /**
     * @param userIdx
     * @throws ParseException
     * @Method - getMyInfo
     * @Date - 24.06.14
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원정보 불러오기
     * @Return - MembersDTO 유저 정보
     */
    Members getMyInfo(Integer userIdx) throws Exception;

    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - updateMyInfo
     * @Date - 2024.06.18
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 내 정보 수정하기
     * @Return - Integer 토큰 위조: 0, 성공: 1, 패스워드 불일치: 2, 알 수 없는 에러: 999
     */
    Members updateMyInfo(MembersDTO membersDTO) throws Exception;

    /**
     * @param memberIdx
     * @param delAgree   동의 여부
     * @param request   위변조 확인 위해 토큰추출 (idx 값)
     * @Method - myInfoRelease
     * @Date - 2024.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 탈퇴하기
     * @Return - void
     */
    void myInfoRelease(String memberIdx, String delAgree, HttpServletRequest request);


    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - checkMyPassword
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 수정 전 비밀번호 확인
     * @Return - Boolean 비밀번호 일치: true / 불일치: false
     */
    void checkMyPassword(MembersDTO membersDTO) throws Exception;

    /**
     * @param request NICE 복호화 된 객체
     * @throws ParseException
     * @Method - findMyId
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 아이디 찾기
     * @Return - String
     */
    String findMyId(ResponseSuccessIdentityDTO successIdentityDTO, HttpServletRequest request) throws Exception;


    /**
     * @param membersDTO
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws RuntimeException
     * @throws ParseException
     * @Method - resetMyPassword
     * @Date - 24.07.31
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 비밀번호 재설정
     * @Return - Members
     */
    Members resetMyPassword(MembersDTO membersDTO, HttpServletRequest request) throws Exception;


}
