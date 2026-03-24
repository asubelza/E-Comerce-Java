package com.ecommerce.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DNIValidator implements ConstraintValidator<ValidDNI, Integer> {

    @Override
    public void initialize(ValidDNI constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer dni, ConstraintValidatorContext context) {
        if (dni == null) {
            return true;
        }
        return dni >= 10000000 && dni <= 99999999;
    }
}
