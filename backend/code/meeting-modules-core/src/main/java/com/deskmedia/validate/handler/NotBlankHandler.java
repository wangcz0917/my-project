package com.deskmedia.validate.handler;

import com.deskmedia.validate.NoBlank;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Optional;

/**
 * 空字符串验证
 * @author chenjiacheng
 * @since 2020/6/19 11:04
 */
public class NotBlankHandler implements ConstraintValidator<NoBlank,String> {

	@Override
	public void initialize(NoBlank constraintAnnotation) {
	}

	@Override
	public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
		return !StringUtils.isEmpty(Optional.ofNullable(s).orElseGet(String::new).trim());
	}
}
