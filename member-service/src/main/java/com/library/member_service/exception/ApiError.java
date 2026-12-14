package com.library.member_service.exception;

import java.time.Instant;
import java.util.Map;


public record ApiError(Instant timestamp, int status, String message, Map<String, String> errors, String path) {
}
