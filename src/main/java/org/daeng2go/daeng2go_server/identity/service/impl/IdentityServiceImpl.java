package org.daeng2go.daeng2go_server.identity.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.daeng2go.daeng2go_server.common.exception.MessageException;
import org.daeng2go.daeng2go_server.common.util.CommonUtils;
import org.daeng2go.daeng2go_server.common.util.date.CommonDateUtil;
import org.daeng2go.daeng2go_server.common.util.http.CommonHttpClient;
import org.daeng2go.daeng2go_server.common.util.redis.RedisUtil;
import org.daeng2go.daeng2go_server.common.util.response.ResponseUtils;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;
import org.daeng2go.daeng2go_server.identity.domain.Identity;
import org.daeng2go.daeng2go_server.identity.dto.*;
import org.daeng2go.daeng2go_server.identity.mapper.IdentityMapper;
import org.daeng2go.daeng2go_server.identity.service.IdentityService;
import org.daeng2go.daeng2go_server.identity.util.IdentityConverTo;
import org.daeng2go.daeng2go_server.jwt.service.impl.UserDetailsImpl;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.daeng2go.daeng2go_server.members.service.MembersService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 업 무 : IdentityServiceImpl 구현체
 * 설 명 : NICE API 관련 암복호화 등등 ...
 * <p>
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-25   		최초작성
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IdentityServiceImpl implements IdentityService {

    private final IdentityMapper identityMapper;

    private final IdentityConverTo identityConverTo;

    private final CommonHttpClient client;

    private final RedisUtil redisUtil;

    private final ObjectMapper objectMapper;


    @Value(value = "${nice.api.product.id}")
    private String NICE_PRODUCT_ID;

    @Value(value = "${nice.api.client.id}")
    private String NICE_CLIENT_ID;

    @Value(value = "${nice.api.access.token}")
    private String NICE_ACCESS_TOKEN;

    @Value(value = "https://svc.niceapi.co.kr:22001/digital/niceid/api/v1.0/common/crypto/token")
    private String NICE_CRYPTO_TOKEN_URI;

    @Value(value = "REQ")
    private String REQ;


    /**
     * @param returnUrl NICE 인증 성공 후 리턴 될 URL 주소
     * @throws NoSuchAlgorithmException
     * @throws JsonProcessingException
     * @throws InvalidAlgorithmParameterException
     * @throws InvalidKeyException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     * @throws NoSuchPaddingException
     * @Method - identityEncData
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - NICE API Enc Data 생성 (이걸 통해 api 관련 정보가 만들어지고 호출 가능)
     * @Return - ResponseDataDTO
     */
    @Override
    public ResponseDataDTO identityEncData(String returnUrl) throws Exception {

        // REQ 값 랜덤 하게 생성
        UUID uuid = UUID.randomUUID();
        // UUID를 문자열로 변환하고 하이픈 제거
        String uuidString = uuid.toString().replace("-", "");
        // 처음 27자리만 사용
        String truncatedUUID = uuidString.substring(0, 27);
        // REQ 부여하기
        String REQNO = REQ + truncatedUUID;

        // URI: https://svc.niceapi.co.kr:22001/digital/niceid/api/v1.0/common/crypto/token

        // header Authorization (bearer) 세팅
        String currentTimestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String bearerValue = NICE_ACCESS_TOKEN + ":" + currentTimestamp + ":" + NICE_CLIENT_ID;
        String base64EncodedValue = Base64.getEncoder().encodeToString(bearerValue.getBytes());


        // header 값 넣어주기
        Consumer<HttpHeaders> headersConsumer = headers -> {
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "bearer " + base64EncodedValue);
            headers.set("client_id", NICE_CLIENT_ID);
            headers.set("productID", NICE_PRODUCT_ID);
        };

        // body 세팅
        RequestDataBodyDTO dataBodyDTO = new RequestDataBodyDTO();
        RequestDataHeaderDTO headerDTO = new RequestDataHeaderDTO();
        RequestIdentityCryptoDTO identityCryptoDTO = new RequestIdentityCryptoDTO();

        String dtim = CommonDateUtil.getDateNow().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // dataHeader 값 세팅
        headerDTO.setCNTY_CD("ko");

        // dataBody 값 세팅
        dataBodyDTO.setReq_dtim(dtim);
        dataBodyDTO.setReq_no(REQNO);
        dataBodyDTO.setEnc_mode("1");

        // 한 곳에 합쳐서 Body 전송
        identityCryptoDTO.setDataHeader(headerDTO);
        identityCryptoDTO.setDataBody(dataBodyDTO);

        // NICE API 호출
        ResponseIdentityCryptoDTO result = client.postClientWithHeader(
                NICE_CRYPTO_TOKEN_URI,
                identityCryptoDTO,
                headersConsumer,
                ResponseIdentityCryptoDTO.class);

        // 응답 받은 데이터 분해
        ResponseDataHeaderDTO responseDataHeader = result.getDataHeader();
        ResponseDataBodyDTO responseDataBody = result.getDataBody();

        // 데이터를 못받은 경우
        if(responseDataHeader == null || responseDataBody == null){
            ResponseDataDTO responseDataDTO = new ResponseDataDTO();
            responseDataDTO.setReq_no("ERROR");
            return responseDataDTO;
        }

        // rsp_cd == P000 이 아닐 경우 오류 발생
        if (!responseDataBody.getRsp_cd().equals("P000")) {
            ResponseDataDTO responseDataDTO = new ResponseDataDTO();
            responseDataDTO.setReq_no("ERROR");
            return responseDataDTO;
        }

        // result_cd == 0000 아닐경우 오류 발생
        if (!responseDataBody.getResult_cd().equals("0000")) {
            ResponseDataDTO responseDataDTO = new ResponseDataDTO();
            responseDataDTO.setReq_no("ERROR");
            return responseDataDTO;
        }

        // token_val 추출
        String token_val = responseDataBody.getToken_val();

        // 대칭키 만들기
        String resultKey = createSymmetryKey(dtim, REQNO, token_val);

        // 대칭키를 활용해 key, iv, hmac_key 만들기
        String key = resultKey.substring(0, 16);
        String iv = resultKey.substring(resultKey.length() - 16);
        String hmac_key = resultKey.substring(0, 32);

        // 요청 데이터 암호화 위해 데이터 넣기
        RequestDataDTO requestDataDTO = new RequestDataDTO();
        requestDataDTO.setRequestno(REQNO);
        requestDataDTO.setReturnurl(returnUrl);
        requestDataDTO.setSitecode(responseDataBody.getSite_code());
        requestDataDTO.setAuthtype("M");        // M: 휴대폰 (고정 값 건드리지 마셈)
        requestDataDTO.setMethodtype("get");    // 리턴Url 메소드 타입 (get 고정 값 건드리지 마셈)
        requestDataDTO.setPopupyn("Y");         // 팝업 띄울꺼니깐 얘도 고정 값 건드리지 마셈

        // 요청데이터 set 한거 => Json 형태로 변환
        String reqData = objectMapper.writeValueAsString(requestDataDTO);

        String enc_data = encryptAES(reqData, key, iv);

        byte[] hmacSha256 = hmac256(hmac_key.getBytes(), enc_data.getBytes());
        String integrity_value = Base64.getEncoder().encodeToString(hmacSha256);

        // 인증 완료 후 success페이지에서 사용을 위한 key값은 DB,세션등 업체 정책에 맞춰 관리 후 사용하면 됩니다.
        // 예시에서 사용하는 방법은 세션이며, 세션을 사용할 경우 반드시 인증 완료 후 세션이 유실되지 않고 유지되도록 확인 바랍니다.
        // key, iv, hmac_key 값들은 token_version_id에 따라 동일하게 생성되는 고유값입니다.
        // success페이지에서 token_version_id가 일치하는지 확인 바랍니다.

        // Redis에 들어갈 값들
        ResponseDataDTO responseRedisData = new ResponseDataDTO();
        responseRedisData.setReq_no(REQNO);
        responseRedisData.setKey(key);
        responseRedisData.setIv(iv);
        responseRedisData.setHmac_key(hmac_key);
        responseRedisData.setIntegrity_value(integrity_value);

        // Redis에 인증 값 넣어주기 (추후 REQNO로 검증하기위해 Redis에  저장)
        // 회원가입시간 만료 시간 정하기 (현재: 30분)
        redisUtil.setNiceIdentityExpire(responseRedisData, 30);

        // 팝업 호출할 데이터 보내주기
        ResponseDataDTO responseData = new ResponseDataDTO();

        // REQ 암호화해서 view 단으로 넘겨주기
        responseData.setReq_no(encryptREQNO(REQNO));

        // 나머지 데이터 set
        responseData.setToken_version_id(responseDataBody.getToken_version_id());
        responseData.setEnc_data(enc_data);
        responseData.setIntegrity_value(integrity_value);

        return responseData;
    }

    /**
     * @param successIdentityDTO NICE 인증 성공시 쿼리스트링으로 넘어오는 데이터 및 REQNO(식별자)
     * @param request            헤더에 셋팅된 REQNO 값 (헤더 key 값: X-Identity)
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws RuntimeException
     * @throws ParseException
     * @Method - decodeEncData
     * @Date - 2024.06.26
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - NICE 인증 성공 후 반환된 EncData 복호화 작업
     * @Return - IdentityDTO 고객 NICE 인증 된 값 (CI, DI, 휴대폰번호, 성별 ...)
     */
    @Override
    public IdentityDTO decodeEncData(ResponseSuccessIdentityDTO successIdentityDTO, HttpServletRequest
            request) throws Exception {

        // data 추출하기
        String token_version_id = successIdentityDTO.getToken_version_id();
        String enc_data = successIdentityDTO.getEnc_data();
        String integrity_value = successIdentityDTO.getIntegrity_value();
        String reqNo = request.getHeader("X-Identity");

        if (reqNo == null || reqNo.isBlank()) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0003, ResponseUtils.E0003_MSG);
            log.error(" ========== Identitiy 헤더 값을 확인해주세요 ========== ");
            throw new MessageException(response);
        }

        // 인증 받은 데이터 세팅 준비
        IdentityDTO identityDTO = new IdentityDTO();

        // reqNo 복호화
        String REQNO = decryptREQNO(reqNo);

        // redis에 저장된 REQNO값이 만료되는 경우 인증 다시 진행
        if (redisUtil.getNiceIdentityData(REQNO) == null) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0010, ResponseUtils.U0010_MSG);
            log.error(" ========== NICE 인증 유효기간이 만료 됐습니다. (30분) ========== ");
            throw new MessageException(response);
        }

        // 복호화된 REQNO 값으로 redis에서 인증값 (key,iv ...) 가져오기
        ResponseDataDTO responseRedisData = redisUtil.getNiceIdentityData(REQNO);

        // redis 추출한 값 변수에 세팅
        String key = responseRedisData.getKey();
        String iv = responseRedisData.getIv();
        String hmac_key = responseRedisData.getHmac_key();

        // 암호키 대조
        byte[] hmacSha256 = hmac256(hmac_key.getBytes(), enc_data.getBytes());

        // 인코딩 데이터 디코딩
        String integrity = Base64.getEncoder().encodeToString(hmacSha256);

        // 무결성 값 검증 실패시
        if (!integrity.equals(integrity_value)) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0003, ResponseUtils.E0003_MSG);
            log.error(" ========== 무결성 값이 다릅니다. 데이터가 변경된 것이 아닌지 확인 바랍니다. ========== ");
            throw new MessageException(response);
        }

        // 무결성 값 검증 성공시
        if (integrity.equals(integrity_value)) {

            // redis 에 저장한 key, iv 값으로 enc 복호화
            String dec_data = getAesDecDataPKCS5(key.getBytes(), iv.getBytes(), enc_data);

            identityDTO = objectMapper.readValue(dec_data, IdentityDTO.class);

            // UTF8 로 변환된 이름 디코딩 해서 다시 넣어주기
            String name = identityDTO.getUtf8_name();
            identityDTO.setUtf8_name(URLDecoder.decode(name, StandardCharsets.UTF_8));

            // REQNO 값 redis에 저장된거랑 불일치시
            if (!responseRedisData.getReq_no().equals(REQNO)) {
                ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0003, ResponseUtils.E0003_MSG);
                log.error(" ========== 세션값이 다릅니다. 올바른 경로로 접근하시기 바랍니다. ========== ");
                throw new MessageException(response);
            }
                return identityDTO;
        }

        // 오류 발생
        if (identityDTO == null){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0003, ResponseUtils.E0003_MSG);
            log.error(" ========== 나이스 복호화 과정에서 오류 발생. ========== ");
            throw new MessageException(response);
        }

        return identityDTO;

    }

    /**
     * @param identityDTO
     * @Method - insertIdentity
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - DB에 NICE 인증 정보 저장
     * @Return - Integer 실패: 0, 성공: 1, 에러: 2
     */
    public void insertIdentity(IdentityDTO identityDTO) throws Exception {

        // 중복 회원인 경우 중복 가입 및 인증 방지
        Integer checkNiceInfo = checkNiceInfo(identityDTO);

        // 중복 회원인 경우
        if (checkNiceInfo > 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0004, ResponseUtils.U0004_MSG);
            log.error(" ========== 중복가입자 입니다. ========== ");
            throw new MessageException(response);
        }

        // DB에 저장
        Integer result = identityMapper.insertIdentity(identityDTO);

        // 실패: 0
        if (result == 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            log.error(" ========== NICE 정보 DB 저장 실패 ========== ");
            throw new MessageException(response);
        }

    }

    @Override
    public void updateIdentity(MembersDTO membersDTO) {
        Integer result = identityMapper.updateIdentity(membersDTO);
        // 실패: 0
        if (result == 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            log.error(" ========== NICE 정보 DB 회원 IDX 업데이트 실패!!! ========== ");
            throw new MessageException(response);
        }
    }

    @Override
    public void updateSuccessAfterDelTrashData(MembersDTO membersDTO) {
        // 가입완료 후 인증으로 쌓여있는 더미 데이터 삭제 (가입한 본인 데이터만)
        identityMapper.updateSuccessAfterDelTrashData(membersDTO);
    }

    @Override
    public void refreshIdentity(MembersDTO membersDTO) {

        Integer result = identityMapper.refreshIdentity(membersDTO);

        // 실패: 0
        if (result == 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            log.error(" ========== NICE 정보 DB 회원 갱신 실패!!! ========== ");
            throw new MessageException(response);
        }
    }

    @Override
    public void delIdentity(Integer memberIdx) {
        Integer result = identityMapper.delIdentitiy(memberIdx);
        // 실패: 0
        if (result == 0) {
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.E0001, ResponseUtils.E0001_MSG);
            log.error(" ========== 회원탈퇴 후 NICE 정보 DB 회원 IDX 삭제 실패!!! ========== ");
            throw new MessageException(response);
        }
    }


    /**
     * @param req_dtim
     * @param req_no
     * @param token_val
     * @throws NoSuchAlgorithmException
     * @Method - createSymmetryKey
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 대칭키 생성
     * @Return - String
     */
    private String createSymmetryKey(String req_dtim, String req_no, String token_val) throws Exception {

        // 키 만들기 위해서 하나로 합치기
        String key = req_dtim.trim() + req_no.trim() + token_val.trim();

        // SHA-256
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        md.update(key.getBytes());

        byte[] arrHashKey = md.digest();

        String resultKey = Base64.getEncoder().encodeToString(arrHashKey);

        return resultKey;
    }

    /**
     * @param reqData
     * @param key
     * @param iv
     * @throws NoSuchAlgorithmException
     * @throws NoSuchPaddingException
     * @throws InvalidKeyException
     * @throws InvalidAlgorithmParameterException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     * @Method - encryptAES
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 암호화를 위한 함수
     * @Return - String
     */
    public static String encryptAES(String reqData, String key, String iv) throws Exception {

        SecretKey secureKey = new SecretKeySpec(key.getBytes(), "AES");
        Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, secureKey, new IvParameterSpec(iv.getBytes()));
        byte[] encrypted = c.doFinal(reqData.trim().getBytes());
        String reqDataEnc = Base64.getEncoder().encodeToString(encrypted);

        return reqDataEnc;
    }

    /**
     * @param secretKey
     * @param message
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @Method - hmac256
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 무결성값 생성을 위한 함수
     * @Return - byte[]
     */
    public static byte[] hmac256(byte[] secretKey, byte[] message) throws Exception {

        byte[] hmac256 = null;
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec sks = new SecretKeySpec(secretKey, "HmacSHA256");
        mac.init(sks);
        hmac256 = mac.doFinal(message);

        return hmac256;
    }

    /**
     * @param key
     * @param iv
     * @param base64Enc
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidAlgorithmParameterException
     * @throws InvalidKeyException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     * @Method - getAesDecDataPKCS5
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - 복호화를 위한 함수
     * @Return - byte[]
     */
    public static String getAesDecDataPKCS5(byte[] key, byte[] iv, String base64Enc) throws Exception {
        SecretKey secureKey = new SecretKeySpec(key, "AES");
        Cipher c = Cipher.getInstance("AES/CBC/PKCS5Padding");
        c.init(Cipher.DECRYPT_MODE, secureKey, new IvParameterSpec(iv));
        byte[] cipherEnc = Base64.getDecoder().decode(base64Enc);

        String Dec = new String(c.doFinal(cipherEnc), "utf-8");

        return Dec;
    }

    /**
     * @param reqNo
     * @Method - encryptREQNO
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - REQNO 암호화 함수 (세션 사용안해서 쿼리스트링으로 넘겨받기 위해 암호화 진행)
     * @Return - String
     */
    private String encryptREQNO(String reqNo) {

        StringBuilder sb = new StringBuilder(reqNo);

        // 6,11,18 위치
        String req6 = reqNo.substring(5, 6);
        String req11 = reqNo.substring(10, 11);
        String req18 = reqNo.substring(17, 18);

        // REQ 위치를 6, 11, 18번 째랑 순서 변경
        sb.setCharAt(0, req6.charAt(0));
        sb.setCharAt(1, req11.charAt(0));
        sb.setCharAt(2, req18.charAt(0));

        // 6, 11, 18번째 글자를 REQ로 변경
        sb.setCharAt(5, 'R');
        sb.setCharAt(10, 'E');
        sb.setCharAt(17, 'Q');

        // 문자열 뒤집어서 마무리
        String reverseREQNO = String.valueOf(sb.reverse());

        return reverseREQNO;

    }

    /**
     * @param reqNo
     * @Method - decryptREQNO
     * @Date - 2024.06.25
     * @Writter - 정정모
     * @EditHistory -
     * @Discript - REQNO 복호화 함수 (세션 사용안해서 쿼리스트링으로 넘겨받은거 REQNO 검증 위해 복호화 진행)
     * @Return - String
     */
    private String decryptREQNO(String reqNo) {

        StringBuilder sb = new StringBuilder(reqNo);

        // 문자열 뒤집힌거 다시 뒤집어 주고
        sb.reverse();

        // 6,11,18 문자 위치
        String req6 = sb.substring(0, 1);
        String req11 = sb.substring(1, 2);
        String req18 = sb.substring(2, 3);

        // REQ 위치 원복 첫 1,2,3, 자리에
        sb.setCharAt(0, 'R');
        sb.setCharAt(1, 'E');
        sb.setCharAt(2, 'Q');

        // 6, 11, 18 문자 원래 자리에 원복
        sb.setCharAt(5, req6.charAt(0));
        sb.setCharAt(10, req11.charAt(0));
        sb.setCharAt(17, req18.charAt(0));

        String REQNO = String.valueOf(sb);

        return REQNO;

    }

    @Override
    public Integer checkNiceInfo(IdentityDTO identityDTO) {
        return identityMapper.checkNiceInfo(identityDTO);
    }
}
