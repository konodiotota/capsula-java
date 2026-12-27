package com.alves.capsula.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alves.capsula.dto.error.ErrorResponseDTO;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHendler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDTO> tratarArgumentoInvalido(IllegalArgumentException ex){
        ErrorResponseDTO erro = new ErrorResponseDTO(
            HttpStatus.BAD_REQUEST.value(),"Requisição inválida", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> tratarAcessoNegado(AccessDeniedException ex){
        ErrorResponseDTO erro = new ErrorResponseDTO(
            HttpStatus.FORBIDDEN.value(),"Acesso Negado", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> tratarErroDeValidacao(MethodArgumentNotValidException ex){

        String mensagem = ex.getBindingResult().getFieldErrors().stream().map(erro -> erro.getDefaultMessage()).collect(Collectors.joining("; "));
        ErrorResponseDTO erro = new ErrorResponseDTO(
            HttpStatus.BAD_REQUEST.value(),"Erro de validação", mensagem
        );
        return ResponseEntity.badRequest().body(erro);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponseDTO> tratarErroNaoEncontrado(RecursoNaoEncontradoException ex){
        ErrorResponseDTO erro = new ErrorResponseDTO(
            HttpStatus.NOT_FOUND.value(), "Recurso nao encontrado", ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erro);
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErrorResponseDTO> tratarRegraNegocio(
        RegraNegocioException ex) {

    ErrorResponseDTO erro = new ErrorResponseDTO(
        HttpStatus.CONFLICT.value(),
        "Conflito de negócio",
        ex.getMessage()
    );

    return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
}

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErrorResponseDTO> tratarAcessoNegado(AcessoNegadoException ex){
        ErrorResponseDTO erro = new ErrorResponseDTO(HttpStatus.FORBIDDEN.value(),"Não autorizado", ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }
}
