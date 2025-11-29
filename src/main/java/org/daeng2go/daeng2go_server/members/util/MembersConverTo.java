package org.daeng2go.daeng2go_server.members.util;

import lombok.RequiredArgsConstructor;
import org.daeng2go.daeng2go_server.common.util.date.CommonDateUtil;
import org.daeng2go.daeng2go_server.common.util.nullcheck.NullCheckUtil;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.springframework.stereotype.Component;

import java.text.ParseException;

/**
 * 업 무 : MembersConverTo 클래스
 * 설 명 : DTO, Domain 변환 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-17   		최초작성
 */
@Component
@RequiredArgsConstructor
public class MembersConverTo {


    /**
     * @Method	- MembersConverToMembersDTO
     * @Date	- 2024.06.07
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- Members -> MembresDTO 변환
     * @param members
     * @Return	- Members
     * @throws ParseException
     */
    public MembersDTO MembersConverToMembersDTO(Members members) throws Exception {

        MembersDTO.MembersDTOBuilder membersDTO = MembersDTO.builder();

        return membersDTO.memberIdx(NullCheckUtil.nullCheck(members.getMemberIdx()))
                .id(NullCheckUtil.nullCheck(members.getId()))
                .password(NullCheckUtil.nullCheck(members.getPassword()))
                .simplePwd(NullCheckUtil.nullCheck(members.getSimplePwd(), String.class, members.getSimplePwd()))
                .name(NullCheckUtil.nullCheck(members.getName()))
                .birthday(members.getBirthday() != null ?  CommonDateUtil.converToBirthdate(members.getBirthday()) : null)
                .phoneNumber(NullCheckUtil.nullCheck(members.getPhoneNumber()))
                .job(NullCheckUtil.nullCheck(members.getJob()))
                .hobby(NullCheckUtil.nullCheck(members.getHobby()))
                .favoriteDogBreedIdx(NullCheckUtil.nullCheck(members.getFavoriteDogBreedIdx().toString()))
                .addr1(NullCheckUtil.nullCheck(members.getAddr1()))
                .addr2(NullCheckUtil.nullCheck(members.getAddr2()))
                .postCode(NullCheckUtil.nullCheck(members.getPostCode()))
                .calendar(NullCheckUtil.nullCheck(members.getCalendar()))
                .birthtime(NullCheckUtil.nullCheck(members.getBirthtime()))
                .membersMbtiInfoIdx(NullCheckUtil.nullCheck(members.getMembersMbtiInfoIdx().toString()))
                .gender(NullCheckUtil.nullCheck(members.getGender()))
                .role(NullCheckUtil.nullCheck(members.getRole()))
                .regDt(NullCheckUtil.nullCheck(members.getRegDt()))
                .modDt(NullCheckUtil.nullCheck(members.getModDt()))
                .loginDt(NullCheckUtil.nullCheck(members.getLoginDt()))
                .passwordDt(NullCheckUtil.nullCheck(members.getPasswordDt()))
                .passwordNextchangeYn(NullCheckUtil.nullCheck(members.getPasswordNextchangeYn()))
                .dormancyDt(NullCheckUtil.nullCheck(members.getDormancyDt()))
                .delDt(NullCheckUtil.nullCheck(members.getDelDt()))
                .delYn(NullCheckUtil.nullCheck(members.getDelYn()))
                .delReason(NullCheckUtil.nullCheck(members.getDelReason()))
                .termsAgreeYn(NullCheckUtil.nullCheck(members.getTermsAgreeYn()))
                .locationYn(NullCheckUtil.nullCheck(members.getLocationYn()))
                .marketingYn(NullCheckUtil.nullCheck(members.getMarketingYn()))
                .marketingAgreeDt(NullCheckUtil.nullCheck(members.getMarketingAgreeDt()))
                .emailAgreeYn(NullCheckUtil.nullCheck(members.getEmailAgreeYn()))
                .emailAgreeDt(NullCheckUtil.nullCheck(members.getEmailAgreeDt()))
                .autoLoginYn(NullCheckUtil.nullCheck(members.getAutoLoginYn()))
                .autoLoginRegDt(NullCheckUtil.nullCheck(members.getAutoLoginRegDt()))
                .recomm(NullCheckUtil.nullCheck(members.getRecomm()))
                .recommCode(NullCheckUtil.nullCheck(members.getRecommCode()))
                .build();
    }



}
