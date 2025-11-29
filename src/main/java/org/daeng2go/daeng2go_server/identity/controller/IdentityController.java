package org.daeng2go.daeng2go_server.identity.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.daeng2go.daeng2go_server.common.controller.BaseController;
import org.daeng2go.daeng2go_server.common.util.response.ResponseUtils;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;
import org.daeng2go.daeng2go_server.identity.dto.IdentityDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseDataDTO;
import org.daeng2go.daeng2go_server.identity.dto.ResponseSuccessIdentityDTO;
import org.daeng2go.daeng2go_server.identity.service.IdentityService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.util.Map;

/**
 * 업 무 : IdentityController
 * 설 명 : NICE API 컨트롤러
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-20   		최초작성
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/identity")
public class IdentityController extends BaseController {

    private final IdentityService identityService;

    /**
     * @param setResponse 나중에 쿠키로 값 반환할 때 사용할 매개변수
     * @param map         (key: returnUrl) NICE인증 성공후 return URL 주소
     * @throws NoSuchAlgorithmException
     * @throws JsonProcessingException
     * @throws InvalidAlgorithmParameterException
     * @throws InvalidKeyException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     * @throws NoSuchPaddingException
     * @Method    - identityEncData
     * @Date    - 24.06.26
     * @Writter    - 정정모
     * @EditHistory    -
     * @Discript    - NICE 인증 호출 API (enc_data 만드는 과정)
     * @Return    - ResponseEntity
     */
    @RequestMapping(value = "/enc", method = RequestMethod.POST)
    public ResponseEntity identityEncData(HttpServletResponse setResponse,
                                          @Validated(ResponseSuccessIdentityDTO.identityEnc.class) @RequestBody Map<String, String> map) throws Exception {


        // NICE 인증에 필요한 정보 생성 (암호화 작업 및 성공시 returnURL 설정)
        ResponseDataDTO data = identityService.identityEncData(map.get("returnUrl"));

        // NICE API 호출 에러 났을 때
        if (data.getReq_no().equals("ERROR")) {
            return sendCustom(ResponseUtils.E0003, ResponseUtils.E0003_MSG);
        }

        // NICE API 정상 호출
        if (!data.getReq_no().equals("ERROR")) {
            return sendSuccess(data);
        }

        // 알 수 없는 서버에러
        ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
        return ResponseEntity.ok(response);
    }

    /**
     * @param request            쿠키에 저장된 REQNO 고유 값번호
     * @param successIdentityDTO NICE 인증 정보 데이터
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws RuntimeException
     * @throws ParseException
     * @Method    - identityDecData
     * @Date    - 24.06.24
     * @Writter    - 정정모
     * @EditHistory    -
     * @Discript    - NICE 인증 완료 후 반환 데이터 복호화
     * @Return    - ResponseEntity
     */
    @RequestMapping(value = "/dec", method = RequestMethod.POST)
    public ResponseEntity identityDecData(HttpServletRequest request,
                                          @RequestBody ResponseSuccessIdentityDTO successIdentityDTO) throws Exception {

        // EncData 복호화
        IdentityDTO identityDTO = identityService.decodeEncData(successIdentityDTO, request);
        identityDTO.setCi(null);
        identityDTO.setRequestno(null);
        identityDTO.setResultcode(null);
        identityDTO.setAuthtype(null);
        identityDTO.setEnctime(null);
        return sendSuccess(identityDTO);


    }


}
