package com.groove33.backend;

import com.groove33.backend.validation.RunValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RunValidatorTest {

    private final RunValidator validator = new RunValidator();

    @Test
    void acceptsValidRun() {
        assertThat(validator.isValid("190110222", null)).isTrue();
    }

    @Test
    void rejectsInvalidRun() {
        assertThat(validator.isValid("123", null)).isFalse();
        assertThat(validator.isValid("190110221", null)).isFalse();
    }
}
