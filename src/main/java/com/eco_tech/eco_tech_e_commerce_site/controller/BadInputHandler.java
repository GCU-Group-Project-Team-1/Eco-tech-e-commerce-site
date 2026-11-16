package com.eco_tech.eco_tech_e_commerce_site.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// A form or link sent a value of the wrong type (e.g. ?maxPrice=abc or battery=abc),
// or left out a required one. Without this, Spring shows its plain "Whitelabel Error Page".
@ControllerAdvice
public class BadInputHandler {

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badInput() {
        return "bad-request";
    }
}
