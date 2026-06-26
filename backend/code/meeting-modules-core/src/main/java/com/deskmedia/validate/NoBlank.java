package com.deskmedia.validate;

import com.deskmedia.validate.handler.NotBlankHandler;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Constraint(validatedBy = {NotBlankHandler.class})
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface NoBlank{

	String message() default "参数错误";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
