package org.daeng2go.daeng2go_server.members.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.daeng2go.daeng2go_server.members.dto.MembersDTO;
import org.daeng2go.daeng2go_server.pets.dto.PetsDTO;
import org.daeng2go.daeng2go_server.pets.dto.PetsImagesDTO;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Set;

/**
 * 업 무 : MembersUtils 클래스
 * 설 명 : 회원관련 유틸 클래스 (유효성 검사기능 있음)
 *
 * Revision History
 * Author            	Date              	Description
 * ---------------   	--------------    	------------------
 * 정정모     			2024-06-26   		최초작성
 */
@Component
public class MembersUtils {



}
