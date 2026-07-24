package com.tfedorov.document_processing_service.validation.fields;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class FullNamePatternValidator implements ConstraintValidator<FullNamePattern, String> {

    private static final Pattern REG_EXP = Pattern.compile("^((Ю)|([А-Яа-яЁё-]{2,29}))(\\p{Zs}{1}[А-Яа-яЁё-]{2,29}){1,2}(\\p{Zs}{1}(([ОоУу][Гг][Лл][УуЫыИи])|([Кк][ЫыИи][Зз][ыЫИи]))){0,1}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || REG_EXP.matcher(value).matches();
    }
}
