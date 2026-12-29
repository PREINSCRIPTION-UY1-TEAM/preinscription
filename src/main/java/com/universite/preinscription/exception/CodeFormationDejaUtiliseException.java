package com.universite.preinscription.exception;

public class CodeFormationDejaUtiliseException extends RuntimeException {

    public CodeFormationDejaUtiliseException(String message) {
        super(message);
    }

    public CodeFormationDejaUtiliseException(String message, Throwable cause) {
        super(message, cause);
    }
}