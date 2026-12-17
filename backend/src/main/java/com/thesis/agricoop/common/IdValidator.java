package com.thesis.agricoop.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class IdValidator {

    public static void validate(Integer id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                     "ID必须大于0"
            );
        }
    }
}
