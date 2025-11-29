package org.daeng2go.daeng2go_server.identity.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.daeng2go.daeng2go_server.adminmembers.domain.AdminMembers;
import org.daeng2go.daeng2go_server.identity.domain.Identity;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;

import java.util.List;
import java.util.Map;

/**
 * 업 무 : IdentityMapper 클래스
 * 설 명 : NICE 인증 관련 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-25   		최초작성
 */
@Mapper
public interface IdentityMapper {

    /**
     * @Method	- insertIdentity
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- DB에 NICE 인증 정보 저장
     * @param identityDTO
     * @Return	- Integer 실패: 0, 성공: 1
     */
    Integer insertIdentity(IdentityDTO identityDTO);

    Integer updateIdentity(MembersDTO membersDTO);

    Integer refreshIdentity(MembersDTO membersDTO);

    void updateSuccessAfterDelTrashData(MembersDTO membersDTO);

    Integer delIdentitiy(Integer memberIdx);

    /**
     * @Method	- checkNiceInfo
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- DB에 NICE 인증 정보 중복확인 (회원가입 중복 확인)
     * @param identityDTO
     * @Return	- Integer 중복 가입자: 1, 회원가입 가능: 0
     */
    Integer checkNiceInfo(IdentityDTO identityDTO);


    List<Members> getMemberByInquiryIdxListFO(List<Integer> inquiryIdxArray);
}
