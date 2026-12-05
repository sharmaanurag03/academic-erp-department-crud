package com.erp.department.exception;

/** Thrown when a request is valid in form but breaks a rule (duplicate name, capacity too low, etc.). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) { super(message); }
}
