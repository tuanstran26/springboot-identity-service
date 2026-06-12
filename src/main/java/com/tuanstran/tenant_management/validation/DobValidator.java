package com.tuanstran.tenant_management.validation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DobValidator implements ConstraintValidator<DobConstraint, LocalDate> {

    private int min;

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (Objects.isNull(value))
            return true;
        long age = ChronoUnit.YEARS.between(value, LocalDate.now());
        if (age >= min) {
            return true;
        }
        return false;
    }

    @Override
    public void initialize(DobConstraint constraintAnnotaion) {
        ConstraintValidator.super.initialize(constraintAnnotaion);
        min = constraintAnnotaion.min();
    }
}
