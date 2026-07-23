package com.tfedorov.document_processing_service.validation.fields;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = PassportNumberPatternValidator.class)
@Target({ElementType.FIELD}) 
@Retention(RetentionPolicy.RUNTIME)
public @interface PassportNumberPattern {

    String message() default "Номер паспорта не соответствует формату {regexp}";
   
    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
