package com.tfedorov.document_processing_service.validation.fields;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = FullNamePatternValidator.class)
@Target({ElementType.FIELD}) 
@Retention(RetentionPolicy.RUNTIME)
public @interface FullNamePattern {

    String message() default "ФИО не соответствует формату {regexp}.";
   
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
