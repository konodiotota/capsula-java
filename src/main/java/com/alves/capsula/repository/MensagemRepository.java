package com.alves.capsula.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alves.capsula.entity.Mensagem;

public interface MensagemRepository extends JpaRepository<Mensagem, Long>{
    List<Mensagem> findByChat_IdOrderByCriadoEmAsc(Long chatId);
}
