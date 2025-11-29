package org.daeng2go.daeng2go_server.members.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.daeng2go.daeng2go_server.common.controller.BaseController;
import org.daeng2go.daeng2go_server.common.util.response.ResponseUtils;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;
import org.daeng2go.daeng2go_server.common.util.valid.ValidUtils;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.jwt.service.impl.UserDetailsImpl;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.daeng2go.daeng2go_server.members.service.MembersService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;

/**
 * 업 무 : MemberControllerImpl 구현체
 * 설 명 : 유저 관련 / 회원가입 , 수정, 삭제, 로그아웃 등등... *로그인은 LoginFilter와 시큐리티가 처리함
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping(value = "/member")
public class MembersController extends BaseController {

    private final MembersService membersService;

    private final ValidUtils validUtils;

    private final ObjectMapper objectMapper;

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
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/dec/{mode}", method = RequestMethod.POST)
    public ResponseEntity returnCheckDecInfo(@PathVariable(value = "mode") String mode,
                                             @AuthenticationPrincipal UserDetailsImpl user,
                                             HttpServletRequest request,
                                             @Validated(ResponseSuccessIdentityDTO.identityEnc.class) @RequestBody ResponseSuccessIdentityDTO successIdentityDTO) throws Exception {

        IdentityDTO identityDTO = membersService.returnCheckDecInfo(successIdentityDTO,
                                                                    request,
                                                                    user,
                                                                    mode);

        return sendSuccess(identityDTO);
    }

    /**
     * @param membersDTO 회원가입 정보
     * @throws JsonProcessingException
     * @Method - addMember
     * @Date - 24.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ResponseEntity addMember(@Parameter @Validated(MembersDTO.Add.class) @RequestBody MembersDTO membersDTO, HttpServletRequest request) throws Exception {

        // 유효성 검증 시작
        validUtils.addValidated(membersDTO);

        log.info(" ========== " + membersDTO.getId() + " 계정 회원 가입 시작 ========== ");
        log.info(membersDTO.toString());

        // 회원가입 시작
        Members addMembers = membersService.addMembers(membersDTO);

        log.info(" ========= " + addMembers.getId() + " 계정 회원가입 성공 ==========");

        return sendSuccess(addMembers);

    }

    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - idCheck
     * @Date - 24.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 아이디 중복 체크
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/idcheck", method = RequestMethod.POST)
    public ResponseEntity idCheck(@Validated(MembersDTO.IdCheck.class) @RequestBody MembersDTO membersDTO) throws Exception {
        // 아이디 중복 체크 시작
        membersService.idCheckMember(membersDTO);
        return sendSuccess("사용가능한 이메일 주소 입니다.");
    }


    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - identityCheck
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 해당 휴대폰번호 가입이력 확인 (NICE 인증 도입되면 제거 예정)
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/identity/check", method = RequestMethod.POST)
    public ResponseEntity identityCheck(@Validated(MembersDTO.IdentityCheck.class) @RequestBody MembersDTO membersDTO){
        membersService.identityCheck(membersDTO);
        return sendSuccess();
    }

    /**
     * @param user 토큰 로그인시 스프링 시큐리티에 저장된 context
     * @throws ParseException
     * @Method - getMyInfo
     * @Date - 24.06.17
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 내 정보 보기 (전체)
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/myinfo", method = RequestMethod.GET)
    public ResponseEntity getMyInfo(@AuthenticationPrincipal UserDetailsImpl user) throws Exception {
        return sendSuccess(membersService.getMyInfo(Integer.valueOf(user.getUserIdx())));
    }

    /**
     * @param user Spring Security context 에 저장된 유저정보
     * @throws ParseException
     * @Method - updateMyInfo
     * @Date - 24.06.18
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 수정
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/myinfo/update", method = RequestMethod.PUT)
    public ResponseEntity updateMyInfo(@AuthenticationPrincipal UserDetailsImpl user,
                                       @Validated(MembersDTO.Update.class) @RequestBody MembersDTO membersDTO) throws Exception {

        membersDTO.setMemberIdx(Integer.valueOf(user.getUserIdx()));
        log.info(" ========== " + user.getUserId() + "님 회원정보 수정 시작 ========== ");
        log.info(membersDTO.toString());
        return sendSuccess(membersService.updateMyInfo(membersDTO));
    }

    /**
     * @param user    Spring Security context 에 저장된 유저정보
     * @param delAgree 삭제 동의 여부 값
     * @param request 위변조 확인 위해 토큰추출 (idx 값)
     * @Method - myInfoRelease
     * @Date - 24.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 탈퇴
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/myinfo/release", method = RequestMethod.DELETE)
    public ResponseEntity myInfoRelease(@AuthenticationPrincipal UserDetailsImpl user,
                                        @RequestParam String delAgree,
                                        HttpServletRequest request) {

        log.info(" ========== " + user.getUserId() + "님 회원 탈퇴 시작 ==========");

        membersService.myInfoRelease(user.getUserIdx(), delAgree, request);

        // 쿠키 사용안하고 headers 사용 해서 없애주기
        // 탈퇴 진행을 위해 헤더, 쿠키 안에 담긴 토큰 값 초기화
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "");
        headers.set("X-RefreshToken", "");

        ResponseDTO response = ResponseUtils.responseData(ResponseUtils.S0001, ResponseUtils.S0001_MSG, true);
        log.info(" ========== " + user.getUserId() + "님 회원 탈퇴 성공 ==========");
        return ResponseEntity.ok().headers(headers).body(response);
    }

    /**
     * @param user 유저 정보
     * @param membersDTO  비밀번호 (key 값: password)
     * @throws ParseException
     * @Method - checkMyPassword
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 수정 전 비밀번호 확인
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/check/password", method = RequestMethod.POST)
    public ResponseEntity checkMyPassword(@AuthenticationPrincipal UserDetailsImpl user,
                                          @RequestBody MembersDTO membersDTO) throws Exception {

        membersDTO.setMemberIdx(Integer.valueOf(user.getUserIdx()));
        membersDTO.setId(user.getUserId());

        // 비밀번호 검증 시작
        membersService.checkMyPassword(membersDTO);

        return sendSuccess(true);
    }

    /**
     * @param request            헤더에 저장된 REQNO 고유 값번호
     * @param successIdentityDTO NICE 인증 정보 데이터
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws RuntimeException
     * @throws ParseException
     * @Method - findMyId
     * @Date - 24.06.24
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 아이디 찾기
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/find/id", method = RequestMethod.POST)
    public ResponseEntity findMyId(HttpServletRequest request,
                                   @RequestBody ResponseSuccessIdentityDTO successIdentityDTO) throws Exception {

        String findMemberId = membersService.findMyId(successIdentityDTO, request);

        return sendSuccess(findMemberId);
    }

    /**
     * @param request    헤더에 저장된 REQNO 고유 값번호
     * @param membersDTO NICE 인증 정보 데이터, 패스워드
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws RuntimeException
     * @throws ParseException
     * @Method - resetMyPassword
     * @Date - 24.07.31
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 비밀번호 재설정
     * @Return - ResponseEntity
     */
    @RequestMapping(value = "/find/password", method = RequestMethod.POST)
    public ResponseEntity resetMyPassword(HttpServletRequest request,
                                          @RequestBody MembersDTO membersDTO) throws Exception {

        // 패스워드 유효성 검증
        validUtils.passwordValidated(membersDTO);
        return sendSuccess( membersService.resetMyPassword(membersDTO, request));
    }



}
