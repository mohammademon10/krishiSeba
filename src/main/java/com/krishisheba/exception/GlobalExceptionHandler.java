package com.krishisheba.exception;

import com.krishisheba.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/");
    }

    // 404 Not Found
    @ExceptionHandler(NoHandlerFoundException.class)
    public Object handleNotFoundError(NoHandlerFoundException ex, HttpServletRequest request) {
        logger.warn("404 Not Found: {}", ex.getMessage());
        if (isApiRequest(request)) {
            return new ResponseEntity<>(new ApiResponse(false, "Resource not found"), HttpStatus.NOT_FOUND);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("error", "Page Not Found");
        mav.addObject("status", 404);
        return mav;
    }

    // 401 Unauthorized
    @ExceptionHandler(AuthenticationException.class)
    public Object handleAuthenticationError(AuthenticationException ex, HttpServletRequest request) {
        logger.warn("401 Unauthorized: {}", ex.getMessage());
        if (isApiRequest(request)) {
            return new ResponseEntity<>(new ApiResponse(false, "Unauthorized access"), HttpStatus.UNAUTHORIZED);
        }
        return new ModelAndView("redirect:/login?error=true");
    }

    // 403 Forbidden
    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDeniedError(AccessDeniedException ex, HttpServletRequest request) {
        logger.warn("403 Forbidden: {}", ex.getMessage());
        if (isApiRequest(request)) {
            return new ResponseEntity<>(new ApiResponse(false, "Access denied"), HttpStatus.FORBIDDEN);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("error", "Access Denied");
        mav.addObject("status", 403);
        return mav;
    }

    // Validation Errors (400)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();       
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        logger.warn("Validation Error: {}", errors);

        if (isApiRequest(request)) {
             return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        ModelAndView mav = new ModelAndView("error");
        mav.addObject("error", "Validation Error");
        mav.addObject("details", errors);
        mav.addObject("status", 400);
        return mav;
    }

    // Generic Internal Server Error (500)
    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, HttpServletRequest request) {
        logger.error("Internal Server Error: ", ex);
        if (isApiRequest(request)) {
            return new ResponseEntity<>(new ApiResponse(false, "An internal error occurred: " + ex.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("error", "Internal Server Error");
        mav.addObject("status", 500);
        return mav;
    }
}
