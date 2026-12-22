package com.cavedesvins.common.exception;

import org.springframework.http.HttpStatus;

public class DuplicateOperationException extends BusinessException {

    public DuplicateOperationException(String operationUuid) {
        super("DUPLICATE_OPERATION", "Operation already processed: " + operationUuid, HttpStatus.CONFLICT);
    }
}
