package com.library.fines_service.exception;

public class DownstreamServiceException extends RuntimeException {
    public DownstreamServiceException(String message, Throwable cause) { super(message, cause); }
}
