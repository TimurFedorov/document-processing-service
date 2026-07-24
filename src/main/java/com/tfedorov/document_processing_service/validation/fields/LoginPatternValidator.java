package com.tfedorov.document_processing_service.validation.fields;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LoginPatternValidator implements ConstraintValidator<LoginPattern, String> {

    private static final Pattern LOGIN_REG_EXP = Pattern.compile("^[0-9A-Za-z-_]{2,30}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || LOGIN_REG_EXP.matcher(value).matches();
    }
}
