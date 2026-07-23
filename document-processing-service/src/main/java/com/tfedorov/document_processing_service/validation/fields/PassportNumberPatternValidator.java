package com.tfedorov.document_processing_service.validation.fields;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PassportNumberPatternValidator implements ConstraintValidator<PassportNumberPattern, String> {

    private static final Pattern REG_EXP = Pattern.compile("^[0-9]{6}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || REG_EXP.matcher(value).matches();
    }
}
