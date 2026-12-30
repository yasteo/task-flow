package com.example.task_flow.common.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ByteSizeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ByteSize {

    String message() default "Максимальная длина - {max} байт";

    int max();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
