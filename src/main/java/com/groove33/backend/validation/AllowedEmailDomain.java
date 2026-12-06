package com.groove33.backend.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AllowedEmailDomainValidator.class)
public @interface AllowedEmailDomain {
    String message() default "Dominio no permitido";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
