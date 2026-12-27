package com.alves.capsula.exception;

public class AcessoNegadoException extends RuntimeException{

    public AcessoNegadoException(String mensagem){
        super(mensagem);
    }
}
