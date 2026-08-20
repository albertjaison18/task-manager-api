package com.example.taskmanager.common;
import org.springframework.http.*; import org.springframework.security.authentication.BadCredentialsException; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
import java.time.Instant; import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    record ErrorResponse(Instant timestamp,int status,String error,Object details){}
    @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ErrorResponse> conflict(IllegalArgumentException e){return body(HttpStatus.CONFLICT,e.getMessage());}
    @ExceptionHandler(BadCredentialsException.class) ResponseEntity<ErrorResponse> unauthorized(BadCredentialsException e){return body(HttpStatus.UNAUTHORIZED,e.getMessage());}
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e){Map<String,String> fields=new LinkedHashMap<>();e.getBindingResult().getFieldErrors().forEach(x->fields.putIfAbsent(x.getField(),x.getDefaultMessage()));return new ResponseEntity<>(new ErrorResponse(Instant.now(),400,"Validation failed",fields),HttpStatus.BAD_REQUEST);}
    private ResponseEntity<ErrorResponse> body(HttpStatus s,String m){return new ResponseEntity<>(new ErrorResponse(Instant.now(),s.value(),m,null),s);}
}
