package com.selfhealing.selenium.exception;

public class TestExecutionException extends RuntimeException {
    public TestExecutionException(String message) {
        super(message);
    }

    public TestExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
