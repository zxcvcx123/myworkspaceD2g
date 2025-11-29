package org.daeng2go.daeng2go_server.identity.util;

import lombok.RequiredArgsConstructor;
import org.daeng2go.daeng2go_server.common.util.date.CommonDateUtil;
import org.daeng2go.daeng2go_server.common.util.nullcheck.NullCheckUtil;
import org.daeng2go.daeng2go_server.identity.domain.Identity;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.members.domain.Members;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 * 업 무 : IdentityConverTo 클래스
 * 설 명 : DTO, Domain 변환 관련 클래스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-25   		최초작성
 */
@Component
public class IdentityConverTo {

    /**
     * @Method	- IdentityDTOconverToIdentity
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- IdentityDTO -> Identity 변환
     * @param identityDTO DTO
     * @Return	- Identity
     * @throws ParseException
     */
    public Identity IdentityDTOconverToIdentity(IdentityDTO identityDTO) throws Exception {

        Identity.IdentityBuilder identity = Identity.builder();

        String birthdate = identityDTO.getBirthdate();

        // 문자열을 "yyyy-MM-dd" 형식으로 변환
        Date sqlDate = CommonDateUtil.converToBirthdate(identityDTO.getBirthdate());

        return identity.enctime(NullCheckUtil.nullCheck(identityDTO.getEnctime()))
                .requestno(NullCheckUtil.nullCheck(identityDTO.getRequestno()))
                .responseno(NullCheckUtil.nullCheck(identityDTO.getResponseno()))
                .utf8_name(NullCheckUtil.nullCheck(identityDTO.getUtf8_name()))
                .birthdate(NullCheckUtil.nullCheck(sqlDate))
                .gender(NullCheckUtil.nullCheck(identityDTO.getGender(), Integer.class, identityDTO.getGender()))
                .nationalinfo(NullCheckUtil.nullCheck(identityDTO.getNationalinfo(), Integer.class, identityDTO.getNationalinfo()))
                .ci(NullCheckUtil.nullCheck(identityDTO.getCi()))
                .di(NullCheckUtil.nullCheck(identityDTO.getDi()))
                .mobileco(NullCheckUtil.nullCheck(identityDTO.getMobileco(), Integer.class, identityDTO.getMobileco()))
                .mobileno(NullCheckUtil.nullCheck(identityDTO.getMobileno()))
                .authtype(NullCheckUtil.nullCheck(identityDTO.getAuthtype()))
                .delYn("N")
                .regDt(CommonDateUtil.getDateNowTimestamp())
                .modDt(CommonDateUtil.getDateNowTimestamp())
                .build();
    }

    /**
     * @Method	- IdentityConverToIdentityDTO
     * @Date	- 2024.06.25
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- Identity -> IdentityDTO 변환
     * @param identity
     * @Return	- IdentityDTO
     */
    public IdentityDTO IdentityConverToIdentityDTO(Identity identity){

        IdentityDTO.IdentityDTOBuilder identityDTO = IdentityDTO.builder();

        return identityDTO.enctime(NullCheckUtil.nullCheck(identity.getEnctime()))
                .requestno(NullCheckUtil.nullCheck(identity.getRequestno()))
                .responseno(NullCheckUtil.nullCheck(identity.getResponseno()))
                .utf8_name(NullCheckUtil.nullCheck(identity.getUtf8_name()))
                .birthdate(NullCheckUtil.nullCheck(identity.getBirthdate(), String.class, String.valueOf(identity.getBirthdate())))
                .gender(NullCheckUtil.nullCheck(identity.getGender(), String.class, String.valueOf(identity.getGender())))
                .nationalinfo(NullCheckUtil.nullCheck(identity.getNationalinfo(), String.class, String.valueOf(identity.getNationalinfo())))
                .ci(NullCheckUtil.nullCheck(identity.getCi()))
                .di(NullCheckUtil.nullCheck(identity.getDi()))
                .mobileco(NullCheckUtil.nullCheck(identity.getMobileco(), String.class, String.valueOf(identity.getMobileco())))
                .mobileno(NullCheckUtil.nullCheck(identity.getMobileno()))
                .authtype(NullCheckUtil.nullCheck(identity.getAuthtype()))
                .build();
    }

}
