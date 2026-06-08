package com.asdf.minilog.exception;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice()
public class GlobalExceptionHandler {

    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "400", description = "Bad Request"),
                @ApiResponse(responseCode = "404", description = "User Not Found"),
                @ApiResponse(responseCode = "500", description = "Internal Server Error")
            })
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUSerNotFoundEx(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "400", description = "Bad Request"),
                @ApiResponse(responseCode = "404", description = "Aritcle Not Found"),
                @ApiResponse(responseCode = "500", description = "Internal Server Error")
            })
    @ExceptionHandler(ArticleNotFoundException.class)
    public ResponseEntity<String> handlerArticleNotFoundEx(ArticleNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "400", description = "Bad Request"),
                @ApiResponse(responseCode = "500", description = "Internal Server Error")
            })
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handlerIligalArgEx(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ApiResponses(
            value = {@ApiResponse(responseCode = "500", description = "Internal Server Error")})
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handlerEx(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
