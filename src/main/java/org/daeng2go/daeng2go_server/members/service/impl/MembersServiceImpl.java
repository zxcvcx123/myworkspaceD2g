package org.daeng2go.daeng2go_server.members.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.daeng2go.daeng2go_server.breeds.util.BreedsConverTo;
import org.daeng2go.daeng2go_server.common.enums.CodeGroups;
import org.daeng2go.daeng2go_server.common.exception.MessageException;
import org.daeng2go.daeng2go_server.common.service.CommonService;
import org.daeng2go.daeng2go_server.common.util.CommonUtils;
import org.daeng2go.daeng2go_server.common.util.date.CommonDateUtil;
import org.daeng2go.daeng2go_server.common.util.reflection.ReflectionUtil;
import org.daeng2go.daeng2go_server.common.util.response.ResponseUtils;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;
import org.daeng2go.daeng2go_server.common.util.valid.ValidUtils;
import org.daeng2go.daeng2go_server.commoncode.dto.CommonCodeSearchDTO;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.identity.service.IdentityService;
import org.daeng2go.daeng2go_server.jwt.service.impl.UserDetailsImpl;
import org.daeng2go.daeng2go_server.mbti.util.MembersMbtiInfoConverTo;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.daeng2go.daeng2go_server.members.mapper.MembersMapper;
import org.daeng2go.daeng2go_server.members.service.MembersService;
import org.daeng2go.daeng2go_server.members.util.MembersConverTo;
import org.daeng2go.daeng2go_server.pets.dto.PetsDTO;
import org.daeng2go.daeng2go_server.pets.service.PetsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.text.ParseException;

/**
 * 업 무 : MemberServiceImpl 클래스
 * 설 명 : MemberService 구현체
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class MembersServiceImpl implements MembersService {

    private final PetsService petsService;

    private final MembersMapper membersMapper;

    private final MembersConverTo membersConverTo;
    private final BreedsConverTo breedsConverTo;
    private final MembersMbtiInfoConverTo membersMbtiInfoConverTo;

    private final IdentityService identityService;

    private final CommonService commonService;

    private final ValidUtils validUtils;

    private final PasswordEncoder passwordEncoder;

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
    @Override
    public IdentityDTO returnCheckDecInfo(ResponseSuccessIdentityDTO successIdentityDTO,
                                          HttpServletRequest request,
                                          UserDetailsImpl user,
                                          String mode) throws Exception {

        // 복호화 진행
        IdentityDTO identityDTO = identityService.decodeEncData(successIdentityDTO, request);

        if (mode.equals("add")) {

            // 7일 이내 재가입자, 중복 가입자 검증
            checkAccount(identityDTO);

            // 가입 가능자이면 DB에 NICE 받아온 값 저장 시키기 일단 저장 시키고 추후 memberidx 업데이트하기
            identityService.insertIdentity(identityDTO);

        }

        // 로그인 후 본인인증 할 때 검증
        if (mode.equals("change")) {
            MembersDTO membersDTO = new MembersDTO();

            if(user == null){
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0002, "로그인 정보가 확인 되지 않습니다.");
                throw new MessageException(response);
            }
            membersDTO.setMemberIdx(Integer.valueOf(user.getUserIdx()));
            membersDTO.setId(user.getUserId());

            // 본인 검증
            checkMyAccount(identityDTO, membersDTO);
        }

        // 로그인 전 패스워드 찾기
        if(mode.equals("find")){
            Integer result = identityService.checkNiceInfo(identityDTO);
            if(result != 1){
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0013, ResponseUtils.U0013_MSG, false);
                throw new MessageException(response);
            }
        }

        // 필요한 정보만 세팅
        identityDTO.setEnctime(null);
        identityDTO.setRequestno(null);
        identityDTO.setResponseno(null);
        identityDTO.setCi(null);
        identityDTO.setDi(null);

        return identityDTO;

    }

    /**
     * @param membersDTO 회원, 반려견 정보
     * @throws IOException
     * @Method - addMembers
     * @Date - 2024.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입
     * @Return - Integer 가입 실패 0, 가입 성공 1, 이미 계정이 있는경우 2, 반려견 등록번호가 있는 경우 3, 비밀번호 확인 값이 불일치 하는 경우: 4
     */
    @Override
    public Members addMembers(MembersDTO membersDTO) throws Exception {

        // AddMembersDTO 에서 MembersDTO, PetsDTO, PetsImages 추출
        PetsDTO petsDTO = membersDTO.getPets();
        if(StringUtils.isEmpty(membersDTO.getBirthday())) membersDTO.setBirthday(null);

        // 활성화 유저인지 확인
        Integer actMember = membersMapper.checkActMember(membersDTO);

        if(actMember > 0){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, "입력한 휴대폰 번호로 가입된 이력이 있습니다.");
            throw new MessageException(response);
        }

        // TODO: 나이스 복구하기 (심사 완료 후 제거 대상)
        // 탈퇴 유저 정보 가져오기
        Members releaseMember = membersMapper.getCheckAccount(membersDTO);

        // 중복 가입자인 경우 member에 정보가 담길거임
        if (releaseMember != null) {
            if(releaseMember.getDelYn().equals("Y")) {
                // 탈퇴일 가져오기
                Timestamp memberDelDate = releaseMember.getDelDt();

                Long result = CommonDateUtil.todaysCompare(memberDelDate);

                // 탈퇴일이 7일 이내 재가입 불가
                if (result < 8) {
                    ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0011, ResponseUtils.U0011_MSG);
                    log.error(" ========== 7일 이내 재가입이 불가능합니다. ========== ");
                    throw new MessageException(response);
                }
            }
        }

        // 혹시 모르니깐 가입 전 이미 가입된 회원인지 확인
        Integer checkMemberId = membersMapper.idCheckMember(membersDTO);

        if (checkMemberId != 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, ResponseUtils.U0004_MSG, null);
            log.info(" ========= 해당 ID로 가입이력이 있습니다. ==========");
            throw new MessageException(response);
        }

        // 비밀번호 확인 값 검사를 위해 데이터 추출
        String passoword = membersDTO.getPassword();
        String passwordMatch = membersDTO.getPasswordMatch();

        // 비밀번호 확인 값 불일치
        if (!passoword.equals(passwordMatch)) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0012, ResponseUtils.U0012_MSG, null);
            log.info(" ========= 비밀번호 확인 값이 불일치 합니다. ==========");
            throw new MessageException(response);
        }

        // 패스워드 암호화
        membersDTO.setPassword(passwordEncoder.encode(membersDTO.getPassword()));

        // 회원 DB에 저장
        Integer mNum = membersMapper.addMember(membersDTO);

        // 회원 DB에 저장 실패
        if (mNum == 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG, null);
            log.info(" ========= " + membersDTO.getId() + " | 회원 DB에 저장 실패 !!! ==========");
            throw new MessageException(response);
        }

        // 회원 DB에 저장 성공시 Identity 테이블에 memberIdx 업데이트 (CI 기준으로)
        //identityService.updateIdentity(membersDTO);

        // Pets 테이블에 members idx 값 전달 (FK)
        petsDTO.setMemberIdx(membersDTO.getMemberIdx());
        petsDTO.setRepresent('Y');

        // 반려견 DB에 저장
        Integer pNum = petsService.addPets(petsDTO);
        
        // 이름중복값 검사 중복일시 2
        if(pNum == 2){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0003, "중복된 반려견 이름입니다.", null);
            log.info(" ========= 회원가입시 반려견 이름 중복 DB에 저장 실패 !!! ==========");
            throw new MessageException(response);
        }

        // 등록번호 검사 중복일시 3
        if(pNum == 3){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0003, "등록된 반려견 등록번호 입니다.", null);
            log.info(" ========= 회원가입시 반려견 등록번호 중복 DB에 저장 실패 !!! ==========");
            throw new MessageException(response);
        }
        
        // 반려견 DB 저장 실패
        if (pNum != 1) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG, null);
            log.info(" ========= 회원가입시 반려견 정보 DB에 저장 실패 !!! ==========");
            throw new MessageException(response);
        }

        log.info(" ========= 회원가입: 회원정보 저장 성공 | " + membersDTO.toString() + " ========= ");

        // TODO: 나이스 복구하기
        //identityService.updateSuccessAfterDelTrashData(membersDTO);

        return getMyInfo(membersDTO.getMemberIdx());
    }

    /**
     * @param membersDTO DTO
     * @throws ParseException
     * @Method - idCheckMember
     * @Date - 2024.06.07
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입 아이디 중복 체크
     * @Return - Integer 회원 있음: 1, 없음: 0
     */
    @Override
    public void idCheckMember(MembersDTO membersDTO) throws Exception {

        Integer result = membersMapper.idCheckMember(membersDTO);

        // 만약 가입하려는데 회원이 이미 있는 경우 2
        if (result > 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, ResponseUtils.U0004_MSG, null);
            log.info(" ========= 이미 가입된 계정이 있습니다. ==========");
            throw new MessageException(response);
        }

    }

    /**
     * @param membersDTO DTO
     * @Method - identityCheck
     * @Date - 2024.06.07
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입시 휴대폰 번호 체크 (NICE 인증 도입되면 제거예정)
     * @Return - void
     */
    @Override
    public void identityCheck(MembersDTO membersDTO) {

        Integer result = membersMapper.checkActMember(membersDTO);

        if(result > 0){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, "입력한 휴대폰 번호로 가입된 이력이 있습니다.", null);
            throw new MessageException(response);
        }

        // 탈퇴 유저 정보 가져오기
        Members releaseMember = membersMapper.getCheckAccount(membersDTO);

        // 중복 가입자인 경우 member에 정보가 담길거임
        if (releaseMember != null) {

            if(releaseMember.getDelYn().equals("Y")) {

                // 탈퇴일 가져오기
                Timestamp memberDelDate = releaseMember.getDelDt();

                Long result1 = CommonDateUtil.todaysCompare(memberDelDate);

                // 탈퇴일이 7일 이내 재가입 불가
                if (result1 < 8) {
                    ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0011, ResponseUtils.U0011_MSG);
                    log.error(" ========== 7일 이내 재가입이 불가능합니다. ========== ");
                    throw new MessageException(response);
                }
            }
        }

    }

    /**
     * @param memberIdx
     * @throws ParseException
     * @Method - getMyInfo
     * @Date - 24.06.14
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원정보 전체 불러오기
     * @Return - MembersMyInfoDTO 유저 정보
     */
    @Override
    public Members getMyInfo(Integer memberIdx) throws Exception {

        // 전체 정보 가져오기
        Members myInfo = membersMapper.getMemberAllInfo(memberIdx);

        if(myInfo == null){
            log.error(" ========== getMyInfo Null | IDX: " + memberIdx + " ========== ");
            return null;
        }

        // 코드 가져오기
        setJoinData(myInfo);

        // 반려견 정보 가져오기
        PetsDTO petsDTO = new PetsDTO();
        petsDTO.setMemberIdx(memberIdx);

        myInfo.setPets(petsService.getPetsListIncludeImage(petsDTO));
        myInfo.setPassword(null);

        return myInfo;
    }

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
    @Override
    public Members updateMyInfo(MembersDTO membersDTO) throws Exception {

        // 비밀번호 변경시 기존 비밀번호가 맞는지 확인
        checkOriginPassword(membersDTO);

        // 나이스 인증 회원정보변경 할 때 이미 휴대폰, 이름으로 가입된 계정이 잇으면 오류 발생
        updateCheckAccount(membersDTO);

        // 회원 정보 수정 시작
        Integer result = membersMapper.updateMyInfo(membersDTO);

        // NICE 정보 갱신
//        if(membersDTO.getName() != null && membersDTO.getPhoneNumber() != null && membersDTO.getBirthday() != null){
//            identityService.refreshIdentity(membersDTO);
//        }

        // 수정 실패
        if (result != 1) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            throw new MessageException(response);
        }

        // 수정 성공 후 값 가져오기
        return getMyInfo(membersDTO.getMemberIdx());
    }


    /**
     * @param memberIdx
     * @param delAgree   동의 여부
     * @param request   위변조 확인 위해 토큰추출 (idx 값)
     * @Method - myInfoRelease
     * @Date - 2024.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 탈퇴하기
     * @Return - Integer 탈퇴 성공: 1, 실패: 0
     */
    @Override
    public void myInfoRelease(String memberIdx, String delAgree, HttpServletRequest request) {

        // 헤더에서  토큰 추출
        String accessToken = request.getHeader("Authorization");
        String refreshToken = request.getHeader("X-RefreshToken");

        // 토큰이 없는 경우
        if(accessToken == null || refreshToken == null || accessToken.isBlank() || refreshToken.isBlank()){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0008, ResponseUtils.U0008_MSG, false);
            log.error(" ========== 회원탈퇴에 필요한 토큰 값이 확인되지 않습니다. ========== ");
            throw new MessageException(response);
        }

        // Bearer 에서 토큰 정보만 추출
        String token = accessToken.split(" ")[1];

        // null 값이거나 비어있거나 동의안한 경우
        if (delAgree == null || delAgree.isBlank() || delAgree.equals("N")) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0005, ResponseUtils.U0005_MSG, false);
            throw new MessageException(response);
        }

        // 동의 한 경우
        if (delAgree.equals("Y")) {

            Members members = new Members();
            members.setMemberIdx(Integer.valueOf(memberIdx));

            // 탈퇴 여부 정보 가져오기
            Members member = membersMapper.getMemberOnlyInfo(members);

            if(member == null){
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0004, ResponseUtils.E0004_MSG, false);
                log.error(" ========== 계정 정보가 미확인!!! ========== ");
                throw new MessageException(response);
            }

            String memberDelYn = member.getDelYn();

            // 이미 탈퇴된 계정
            if (memberDelYn.equals("Y")) {
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0009, ResponseUtils.U0009_MSG, false);
                log.error(" ========== 이미 탈퇴된 계정으로 확인 됩니다. ========== ");
                throw new MessageException(response);
            }

            // 탈퇴안된 계정이면 탈퇴 진행
            if (memberDelYn.equals("N")) {

                Members releaseMembers = new Members();
                releaseMembers.setMemberIdx(Integer.valueOf(memberIdx));

                // 탈퇴 진행 del_yn: Y로 변경
                Integer result = membersMapper.myInfoRelease(releaseMembers);

                if (result == 1 && refreshToken != null) {
                    // Identity 테이블에 있는 값도 삭제하기
                    // TODO: 나이스 복구하기
                    //identityService.delIdentity(Integer.valueOf(memberIdx));

                }
            }

        }

    }

    /**
     * @param identityDTO
     * @throws ParseException
     * @Method - checkReleaseDay
     * @Date - 2024.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 탈퇴 계정 조회 / 탈퇴 후 7일 이내 재가입 불가
     * @Return - Integer 회원가입 가능: 0 (유저정보 없음), 1 (7일 경과)  / 회원가입 불가능: 2
     */
    private void checkAccount(IdentityDTO identityDTO) throws Exception {

        // 탈퇴 유저 정보 가져오기
        // TODO: 나이스 복구하기
        Members releaseMember = membersMapper.getCheckAccount1(identityDTO);

        // 활성화된 유저인지 확인
        Integer checkActiveMember = identityService.checkNiceInfo(identityDTO);

        if(checkActiveMember > 0){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, ResponseUtils.U0004_MSG);
            log.error(" ========== 이미 가입된 회원으로 확인 됩니다. | 가입시도 정보 " + identityDTO.toString() +  " ========== ");
            throw new MessageException(response);
        }

        // 중복 가입자인 경우 member에 정보가 담길거임
        if (releaseMember != null) {
            if(releaseMember.getDelYn().equals("Y")) {
                // 탈퇴일 가져오기
                Timestamp memberDelDate = releaseMember.getDelDt();

                Long result = CommonDateUtil.todaysCompare(memberDelDate);

                // 탈퇴일이 7일 이내 재가입 불가
                if (result < 8) {
                    ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0011, ResponseUtils.U0011_MSG);
                    log.error(" ========== 7일 이내 재가입이 불가능합니다. | 가입시도 정보 " + identityDTO.toString() +  " ========== ");
                    throw new MessageException(response);
                }
            }
        }


    }

    private void checkMyAccount(IdentityDTO identityDTO, MembersDTO membersDTO) {
        Integer result = membersMapper.checkMyAccount(identityDTO, membersDTO);

        // 본인 계정에 등록된 NICE 인증이 아닌 다른 사람껄로 했을 때 차단
        if (result != 1) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0002, "계정정보와 인증정보가 일치하지 않습니다.", false);
            log.error(" ========== 본인 계정정보와 다른 휴대폰 번호로 인증요청 됐습니다 | 인증 요청된 계정: " + membersDTO.getId() + " | 인증한 연락처: " + identityDTO.getMobileco() + " | ========== ");
            throw new MessageException(response);
        }

    }

    /**
     * @param membersDTO
     * @throws ParseException
     * @Method - checkMyPassword
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 수정 전 비밀번호 확인
     * @Return - void
     */
    @Override
    public void checkMyPassword(MembersDTO membersDTO) throws Exception {

        // 사용자가 입력한 암호
        String inputPassword = membersDTO.getPassword();

        // DB에서 가져온 암호
        String memberPassword = membersMapper.checkMyPassword(membersDTO).getPassword();

        // 비밀번호 일치 여부 확인
        Boolean result = passwordEncoder.matches(inputPassword, memberPassword);

        // 불일치시 오류
        if(!result){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0012, ResponseUtils.U0012_MSG, false);
            throw new MessageException(response);
        }
    }

    /**
     * @param request NICE 복호화된 객체
     * @throws ParseException
     * @Method - findMyId
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 아이디 찾기
     * @Return - String
     */
    @Override
    public String findMyId(ResponseSuccessIdentityDTO successIdentityDTO, HttpServletRequest request) throws Exception {

        IdentityDTO identityDTO = identityService.decodeEncData(successIdentityDTO, request);

        // 아이디 찾기
        String findMemberId = membersMapper.findMyId(identityDTO);

        // 만약 아이디가 없는 경우 "" 값으로 return
        if (findMemberId == null || findMemberId.isBlank()) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0013, ResponseUtils.U0013_MSG);
            throw new MessageException(response);
        }

        return findMemberId;
    }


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
     * @Return - void
     */
    @Override
    public Members resetMyPassword(MembersDTO membersDTO, HttpServletRequest request) throws Exception {

        // NICE 인증 값 복호화 진행 및 검사
        IdentityDTO identityDTO = identityService.decodeEncData(membersDTO.getIdentity(), request);

        String findId = membersMapper.findMyId(identityDTO);

        // 아이디 찾기
        String findMemberId = membersMapper.findMyId(identityDTO);

        // 만약 아이디가 없는 경우 "" 값으로 return
        if (findMemberId == null || findMemberId.isBlank()) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0013, ResponseUtils.U0013_MSG);
            throw new MessageException(response);
        }

        membersDTO.setId(findId);

        // 비밀번호 암호화
        String encPassowrd = passwordEncoder.encode(membersDTO.getPassword());

        // 암호화된 비밀번호 넣어주기
        membersDTO.setPassword(encPassowrd);

        // 비밀번호 수정
        Integer result = membersMapper.resetMyPassword(membersDTO);

        // 실패시 throw
        if (result != 1) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            log.info(" ========== 비밀번호 초기화 실패 | resetMyPassword ========== ");
            throw new MessageException(response);
        }


        // 비밀번호 수정 후 회원 객체 내려주기
        Members member = new Members();
        member.setId(membersDTO.getId());
        member = membersMapper.getMember(member);
        member.setPassword(null);

        return member;
    }

    /**
     * @param result
     * @throws ParseException
     * @Method - setJoinData
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 조인해서 가져와야하는 데이터 세팅
     * @Return - void
     */
    private void setJoinData(Object result) {

        // 좋아하는 견종
        ReflectionUtil.setFieldsObject(result,
                "favoriteDogBreedIdx",
                "breedIdx",
                "breed",
                commonService.getList("getBreedByBreedIdx",
                        CommonUtils.makeParam("params", ReflectionUtil.getFieldsObject(result, "breedIdx"))),
                false);

        // mbti
        ReflectionUtil.setFieldsObject(result,
                "membersMbtiInfoIdx",
                "membersMbtiInfoIdx",
                "memberMbti",
                commonService.getList("getMemberMbtiByBreedIdx",
                        CommonUtils.makeParam("params", ReflectionUtil.getFieldsObject(result, "membersMbtiInfoIdx"))),
                false);


        //1.job code
        CommonCodeSearchDTO commonCodeSearchDTO1 = new CommonCodeSearchDTO();

        commonCodeSearchDTO1.setKeyList(ReflectionUtil.getFieldsObject(result, "job"));
        commonCodeSearchDTO1.setGroup(CodeGroups.JOB.getGroup());

        ReflectionUtil.setFieldsObject(result,
                "job",
                "key",
                "jobCode",
                commonService.getList("getCommonCodeByStrArray", commonCodeSearchDTO1),
                false);

        //2.calendar code
        CommonCodeSearchDTO commonCodeSearchDTO2 = new CommonCodeSearchDTO();

        commonCodeSearchDTO2.setKeyList(ReflectionUtil.getFieldsObject(result, "calendar"));
        commonCodeSearchDTO2.setGroup(CodeGroups.CALENDAR.getGroup());

        ReflectionUtil.setFieldsObject(result,
                "calendar",
                "key",
                "calendarCode",
                commonService.getList("getCommonCodeByStrArray", commonCodeSearchDTO2),
                false);

        //3.birthtime code
        CommonCodeSearchDTO commonCodeSearchDTO3 = new CommonCodeSearchDTO();

        commonCodeSearchDTO3.setKeyList(ReflectionUtil.getFieldsObject(result, "birthtime"));
        commonCodeSearchDTO3.setGroup(CodeGroups.BIRTHTIME.getGroup());

        ReflectionUtil.setFieldsObject(result,
                "birthtime",
                "key",
                "birthtimeCode",
                commonService.getList("getCommonCodeByStrArray", commonCodeSearchDTO3),
                false);

        //4.grade code
        CommonCodeSearchDTO commonCodeSearchDTO4 = new CommonCodeSearchDTO();

        commonCodeSearchDTO4.setKeyList(ReflectionUtil.getFieldsObject(result, "grade"));
        commonCodeSearchDTO4.setGroup(CodeGroups.GRADE.getGroup());

        ReflectionUtil.setFieldsObject(result,
                "grade",
                "key",
                "gradeCode",
                commonService.getList("getCommonCodeByStrArray", commonCodeSearchDTO4),
                false);

    }

    /**
     * @param membersDTO
     * @throws org.springframework.web.bind.MethodArgumentNotValidException
     * @Method - checkOriginPassword
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 비밀번호 변경시 기존 비밀번호랑 일치시 변경 불가 / 불일치시 변경 가능
     * @Return - void
     */
    private void checkOriginPassword(MembersDTO membersDTO) throws Exception {

        if (membersDTO.getPassword() != null && !membersDTO.getPassword().isBlank()) {

            // 필수 값이 없는 경우
            if(membersDTO.getPasswordOrigin() == null || membersDTO.getPasswordOrigin().isBlank()){
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0000, "입력한 기존 비밀번호가 다릅니다.");
                throw new MessageException(response);
            }

            // 기존 비밀번호 가져오기
            Members originMember = membersMapper.getMemberAllInfo(membersDTO.getMemberIdx());

            // 기존 암호, 입력된 기존 암호
            String originPassword = originMember.getPassword();

            // 기존 암호 불일치시 오류
            boolean isPassword = passwordEncoder.matches(membersDTO.getPasswordOrigin(), originPassword);

            if (!isPassword) {
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0000, "입력한 기존 비밀번호가 다릅니다.");
                throw new MessageException(response);
            }

            // 일치하면 암호 정규식 및 비밀번호 확인 값이 일치하는지 확인
            validUtils.passwordValidated(membersDTO);
            membersDTO.setPassword(passwordEncoder.encode(membersDTO.getPassword()));

        }
    }

    /**
     * @param membersDTO
     * @Method - updateCheckAccount
     * @Date - 24.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 나이스 생기면 없어질거임
     * @Return - void
     */
    private void updateCheckAccount(MembersDTO membersDTO){

        boolean checkBool = false;

          // 이렇게도 표현 가능
//        checkBool = membersDTO.getName() != null && !membersDTO.getName().isBlank()
//                && membersDTO.getPhoneNumber() != null && !membersDTO.getPhoneNumber().isBlank()
//                && membersDTO.getBirthday() != null && !membersDTO.getBirthday().isBlank();

        if(membersDTO.getName() != null && !membersDTO.getName().isBlank()){
            if(membersDTO.getPhoneNumber() != null && !membersDTO.getPhoneNumber().isBlank()){
                if(membersDTO.getBirthday() != null && !membersDTO.getBirthday().isBlank()){
                    checkBool = true;
                }
            }
        }

        if(checkBool){

            // 이미 있는 휴대폰, 이름으로 정보 수정 불가
            Integer check = membersMapper.checkActMember(membersDTO);
            if(check > 0){

                // 하지만 자기 자신 정보 그대로 들어가는 경우는 통과
                Members member = membersMapper.getMemberAllInfo(membersDTO.getMemberIdx());

                if(!membersDTO.getName().equals(member.getName()) && !membersDTO.getPhoneNumber().equals(member.getPhoneNumber())){
                    ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0002, "해당 정보로 가입된 계정이 있어 변경이 불가능 합니다.");
                    throw new MessageException(response);
                }
            }
        }
    }

}

