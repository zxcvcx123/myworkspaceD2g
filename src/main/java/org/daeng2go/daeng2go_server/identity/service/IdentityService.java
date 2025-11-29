package org.daeng2go.daeng2go_server.identity.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseDataDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.jwt.service.impl.UserDetailsImpl;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;

/**
 * 업 무 : IdentityService 인터페이스
 * 설 명 : NICE API 인터페이스
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-20   		최초작성
 */
public interface IdentityService {

  /**
   * @Method	- identityEncData
   * @Date	- 2024.06.25
   * @Writter	- 정정모
   * @EditHistory	-
   * @Discript	- NICE API Enc Data 생성 (이걸 통해 api 관련 정보가 만들어지고 호출 가능) / NICE 인증정보 필요한 곳에서 사용
   * @param	returnUrl NICE 인증 성공 후 리턴 될 URL 주소
   * @Return	- ResponseDataDTO
   * @throws NoSuchAlgorithmException
   * @throws JsonProcessingException
   * @throws InvalidAlgorithmParameterException
   * @throws InvalidKeyException
   * @throws IllegalBlockSizeException
   * @throws BadPaddingException
   * @throws NoSuchPaddingException
   */
  ResponseDataDTO identityEncData(String returnUrl) throws Exception;

  /**
   * @Method	- decodeEncData
   * @Date	- 2024.06.26
   * @Writter	- 정정모
   * @EditHistory	-
   * @Discript	- NICE 인증 성공 후 반환된 EncData 복호화 작업
   * @param	successIdentityDTO NICE 인증 성공시 쿼리스트링으로 넘어오는 데이터 및 REQNO(식별자)
   * @param   request 헤더에 셋팅된 REQNO 값 (헤더 key 값: X-Identity)
   * @Return	- IdentityDTO 고객 NICE 인증 된 값 (CI, DI, 휴대폰번호, 성별 ...) /
   *              오류난 경우 => 정상처리: 0000, 오류 발생: 1000, NICE 유효기간 만료: 1002, 알 수 없는 오류: 5000
   * @throws NoSuchAlgorithmException
   * @throws InvalidKeyException
   * @throws RuntimeException
   * @throws ParseException
   */
  IdentityDTO decodeEncData(ResponseSuccessIdentityDTO successIdentityDTO, HttpServletRequest request) throws Exception;

  void insertIdentity(IdentityDTO identityDTO) throws Exception;

  void updateIdentity(MembersDTO membersDTO);

  void updateSuccessAfterDelTrashData(MembersDTO membersDTO);

  void refreshIdentity(MembersDTO membersDTO);

  void delIdentity(Integer memberIdx);

  Integer checkNiceInfo(IdentityDTO identityDTO);


}
