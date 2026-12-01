package com.example.api.config;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> notFound(NoSuchElementException e) { return Map.of("mensagem", "Usuário não encontrado"); }
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> conflict() { return Map.of("mensagem", "Registro já existente ou dados incompatíveis"); }
 @ExceptionHandler({org.springframework.dao.DataAccessException.class,org.springframework.transaction.CannotCreateTransactionException.class})
 @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
 public Map<String,String> indisponivel(){return Map.of("mensagem","Banco de dados temporariamente indisponível.");}
}
