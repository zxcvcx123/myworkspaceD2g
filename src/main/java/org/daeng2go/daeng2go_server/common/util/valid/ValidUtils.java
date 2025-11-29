package org.daeng2go.daeng2go_server.common.util.valid;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.daeng2go.daeng2go_server.adminbreeds.dto.AdminBreedsDTO;
import org.daeng2go.daeng2go_server.adminnotice.dto.AdminNoticeDTO;
import org.daeng2go.daeng2go_server.common.exception.MessageException;
import org.daeng2go.daeng2go_server.common.util.response.ResponseUtils;
import org.daeng2go.daeng2go_server.common.util.response.dto.ResponseDTO;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.daeng2go.daeng2go_server.pets.dto.PetsDTO;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Set;

/**
 * 업 무 : ValidUtils 클래스
 * 설 명 : 유효성검사 관련 유틸 클래스 (유효성 검사기능 있음)
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-26   		최초작성
 */
@Component
public class ValidUtils {

    // TODO: 여기 제네릭 사용해서 한 메소드로 리팩토링 하기 (작성일: 24.07.31 / 정정모)

    /**
     * @Method	- addValidated
     * @Date	- 24.06.03
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 회원가입시 유저 정보 유효성 검사
     * @param membersDTO 회원정보
     * @Return	- void
     * @throws MethodArgumentNotValidException
     */
    public void addValidated(MembersDTO membersDTO) throws Exception {
        /*
            @Validated 안되는 상황에서 사용
            수동으로 직접 구현해야함
            이 메소드는 회원가입할 때 @RequestBody로 단일 객체만 받는게 아닐 뿐더러
            form-data 형태로 받고 AddMembersDTO 안에 객체가 여러개 있어 수동으로 구현함
        */

        // ValidatorFactory를 사용하여 Validator 인스턴스를 생성
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();


        // 지정된 유효성 검사 그룹(MembersDTO.Add.class)을 사용하여 membersDTO 객체를 검증
        Set<ConstraintViolation<MembersDTO>> violationsMembers = validator.validate(membersDTO, MembersDTO.Add.class);

        // Members 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsMembers.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(membersDTO, "membersDTO");

            for (ConstraintViolation<MembersDTO> violation : violationsMembers) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }

        PetsDTO petsDTO = membersDTO.getPets();

        // PetsDTO 검증
        Set<ConstraintViolation<PetsDTO>> violationsPets = validator.validate(petsDTO, PetsDTO.Add.class);

        // Pets 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsPets.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(petsDTO, "petsDTO");

            for (ConstraintViolation<PetsDTO> violation : violationsPets) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }


    }

    /**
     * @Method	- passwordValidated
     * @Date	- 24.07.31
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 회원가입시 유저 정보 유효성 검사
     * @param membersDTO 패스워드 정보
     * @Return	- void
     * @throws MethodArgumentNotValidException
     */
    public void passwordValidated(MembersDTO membersDTO) throws Exception {
        /*
            @Validated 안되는 상황에서 사용
            수동으로 직접 구현해야함
            이 메소드는 회원가입할 때 @RequestBody로 단일 객체만 받는게 아닐 뿐더러
            form-data 형태로 받고 AddMembersDTO 안에 객체가 여러개 있어 수동으로 구현함
        */


        // ValidatorFactory를 사용하여 Validator 인스턴스를 생성
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();


        // 지정된 유효성 검사 그룹(MembersDTO.Add.class)을 사용하여 membersDTO 객체를 검증
        Set<ConstraintViolation<MembersDTO>> violationsPassword = validator.validate(membersDTO, MembersDTO.PasswordCheck.class);

        // Members 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsPassword.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(membersDTO, "membersDTO");

            for (ConstraintViolation<MembersDTO> violation : violationsPassword) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }

        // 패스워드 불일치 하면 오류 발생
        if(!membersDTO.getPassword().equals(membersDTO.getPasswordMatch())){
            ResponseDTO response = ResponseUtils.responseData(ResponseUtils.U0012, ResponseUtils.U0012_MSG);
            throw new MessageException(response);
        }


    }

    /**
     * @Method	- addValidated
     * @Date	- 24.06.03
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 회원가입시 유저 정보 유효성 검사
     * @param petsDTO 반려견정보
     * @Return	- void
     * @throws MethodArgumentNotValidException
     */
    public void addValidated(PetsDTO petsDTO) throws Exception {
        /*
            @Validated 안되는 상황에서 사용
            수동으로 직접 구현해야함
            이 메소드는 회원가입할 때 @RequestBody로 단일 객체만 받는게 아닐 뿐더러
            form-data 형태로 받고 AddMembersDTO 안에 객체가 여러개 있어 수동으로 구현함
        */

        // ValidatorFactory를 사용하여 Validator 인스턴스를 생성
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        // PetsDTO 검증
        Set<ConstraintViolation<PetsDTO>> violationsPets = validator.validate(petsDTO, PetsDTO.Add.class);

        // Pets 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsPets.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(petsDTO, "petsDTO");

            for (ConstraintViolation<PetsDTO> violation : violationsPets) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }

    }

    /**
     * @Method	- addAdminBreedValidated
     * @Date	- 24.07.22
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 관리자 페이지에서 견종 등록시 유효성 검사
     * @param adminBreedsDTO 등록할 견종 정보
     * @Return	- void
     * @throws MethodArgumentNotValidException
     */
    public void addAdminBreedValidated(AdminBreedsDTO adminBreedsDTO) throws Exception {
        /*
            @Validated 안되는 상황에서 사용
            수동으로 직접 구현해야함
            이 메소드는 회원가입할 때 @RequestBody로 단일 객체만 받는게 아닐 뿐더러
            form-data 형태로 받고 AddMembersDTO 안에 객체가 여러개 있어 수동으로 구현함
        */

        // ValidatorFactory를 사용하여 Validator 인스턴스를 생성
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        // 지정된 유효성 검사 그룹(AdminBreedsDTO.AddBreed.class)을 사용하여 adminBreedsDTO 객체를 검증
        Set<ConstraintViolation<AdminBreedsDTO>> violationsAdminBreeds = validator.validate(adminBreedsDTO, AdminBreedsDTO.AddBreed.class);

        // 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsAdminBreeds.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(adminBreedsDTO, "adminBreedsDTO");

            for (ConstraintViolation<AdminBreedsDTO> violation : violationsAdminBreeds) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }

    }

    /**
     * @Method	- addAdminNoticeValidated
     * @Date	- 24.08.05
     * @Writter	- 정정모
     * @EditHistory	-
     * @Discript	- 관리자 페이지에서 공지/뉴스 등록시 유효성 검사
     * @param adminNoticeDTO 등록할 공지/뉴스 정보
     * @Return	- void
     * @throws MethodArgumentNotValidException
     */
    public void addAdminNoticeValidated(AdminNoticeDTO adminNoticeDTO) throws Exception {
        /*
            @Validated 안되는 상황에서 사용
            수동으로 직접 구현해야함
            이 메소드는 회원가입할 때 @RequestBody로 단일 객체만 받는게 아닐 뿐더러
            form-data 형태로 받고 AddMembersDTO 안에 객체가 여러개 있어 수동으로 구현함
        */

        // ValidatorFactory를 사용하여 Validator 인스턴스를 생성
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();


        // 지정된 유효성 검사 그룹(AdminBreedsDTO.AddBreed.class)을 사용하여 adminBreedsDTO 객체를 검증
        Set<ConstraintViolation<AdminNoticeDTO>> violationsAdminNotice = validator.validate(adminNoticeDTO, AdminNoticeDTO.AddNotice.class);

        // 유효성 검사에서 위반된 제약 조건이 있는지 확인
        if (!violationsAdminNotice.isEmpty()) {

            // 위반된 제약 조건이 있는 경우, BindingResult에 오류 추가
            BindingResult bindingResult = new BeanPropertyBindingResult(adminNoticeDTO, "adminNoticeDTO");

            for (ConstraintViolation<AdminNoticeDTO> violation : violationsAdminNotice) {
                String field = violation.getPropertyPath().toString();
                String message = violation.getMessage();
                bindingResult.addError(new ObjectError(field, message));
            }

            // BindingResult에 오류가 있는 경우 MethodArgumentNotValidException을 발생
            throw new MethodArgumentNotValidException(null, bindingResult);
        }

    }
}
