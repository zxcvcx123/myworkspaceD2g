package org.daeng2go.daeng2go_server.members.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.daeng2go.daeng2go_server.identity.domain.Identity;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.springframework.data.relational.core.sql.In;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 업 무 : MemberMapper 인터페이스
 * 설 명 : 회원관련 DB 연결
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-03   		최초작성
 */
@Mapper
public interface MembersMapper {

    /**
     * @param members
     * @Method - getMember
     * @Date - 2024.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 아이디로 회원정보 가져오기 (로그인할 때만 사용)
     * @Return - Members
     */
    Members getMember(Members members);

    /**
     * @param idx
     * @Method - getMemberAllInfo
     * @Date - 2024.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - Idx 값으로 회원전체 정보 가져오기
     * @Return - Members
     */
    Members getMemberAllInfo(Integer idx);

    /**
     * @param members
     * @Method - getMemberOnlyInfo
     * @Date - 2024.07.11
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - Idx 값으로 회원 정보만 가져오기 (members 테이블만)
     * @Return - Members
     */
    Members getMemberOnlyInfo(Members members);

    /**
     * @param identityDTO
     * @Method - getDelMemberInfo
     * @Date - 2024.06.16
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - CI 값으로 7일이내 재가입자 및 중복 회원 정보 가져오기
     * @Return - Members
     */
    Members getCheckAccount1(IdentityDTO identityDTO);

    Members getCheckAccount(MembersDTO membersDTO);

    /**
     * @param members 유저 객체
     * @Method - loginCheck
     * @Date - 2024.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 로그인 여부 확인하기
     * @Return - Members
     */
    Members loginCheck(Members members);


    /**
     * @param membersDTO 유저 객체
     * @Method - addMember
     * @Date - 2024.06.03
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입
     * @Return - Integer 저장되면 1 안됐으면 0
     */
    @Options(useGeneratedKeys = true, keyProperty = "memberIdx")
    Integer addMember(MembersDTO membersDTO);

    /**
     * @param membersDTO
     * @Method - idCheckMember
     * @Date - 2024.06.07
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입 아이디 중복 체크
     * @Return - Integer 회원 있음: 1, 없음: 0
     */
    Integer idCheckMember(MembersDTO membersDTO);

    /**
     * @param membersDTO DTO
     * @Method - checkActMember
     * @Date - 2024.08.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원가입시 휴대폰 번호 체크 (NICE 인증 도입되면 제거예정)
     * @Return - Integer 있음 1, 없음 0
     */
    Integer checkActMember(MembersDTO membersDTO);

    /**
     * @param membersDTO
     * @Method - updateMyInfo
     * @Date - 2024.06.18
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 내 정보 수정하기
     * @Return - Integer 수정 성공: 1, 실패: 0
     */
    Integer updateMyInfo(MembersDTO membersDTO);

    /**
     * @param members
     * @Method - myInfoRelease
     * @Date - 2024.06.19
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 탈퇴하기
     * @Return - Integer 탈퇴 성공: 1, 실패: 0
     */
    Integer myInfoRelease(Members members);

    /**
     * @param membersDTO
     * @Method - checkMyPassword
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 정보 수정 전 비밀번호 확인
     * @Return - Members
     */
    Members checkMyPassword(MembersDTO membersDTO);

    Integer checkMyAccount(@Param(value = "identityDTO") IdentityDTO identityDTO,
                           @Param(value = "membersDTO") MembersDTO membersDTO);

    /**
     * @param identityDTO
     * @Method - findMyId
     * @Date - 24.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 아이디 찾기
     * @Return - String
     */
    String findMyId(IdentityDTO identityDTO);

    /**
     * @param membersDTO
     * @Method - resetMyPassword
     * @Date - 24.07.31
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 회원 패스워드 초기화하기 (패스워드 찾기)
     * @Return - Integer 성공 1 , 실패 0
     */
    Integer resetMyPassword(MembersDTO membersDTO);
}
