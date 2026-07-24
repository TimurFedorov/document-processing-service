package com.tfedorov.document_processing_service.validation.fields;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Target({FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = LocalDateInRangeValidator.class)
public @interface LocalDateInRange {

	String message() default "Дата находится вне допустимого диапазона";
	
	int minAge();
	
	int maxAge();

	Class<?>[] groups() default { };

	Class<? extends Payload>[] payload() default { };
	
	@Target({FIELD})
	@Retention(RUNTIME)
	@Documented
	@interface List {
		LocalDateInRange[] value();
	}
}
