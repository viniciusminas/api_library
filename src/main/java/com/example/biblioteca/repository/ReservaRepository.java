package com.example.biblioteca.repository;

import com.example.biblioteca.model.Livro;
import com.example.biblioteca.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Qualquer reserva (aberta ou fechada) para o livro
    Optional<Reserva> findByLivroId(Long livroId);

    // Reserva em ABERTO para o livro (data_fim = NULL)
    Optional<Reserva> findByLivroIdAndDataFimIsNull(Long livroId);

    boolean existsByPessoaIdAndDataFimIsNull(Long pessoaId);
    // ReservaRepository.java
    boolean existsByLivro_IdAndPessoa_IdAndDataFimIsNull(Long livroId, Long pessoaId);
    boolean existsByLivro_IdAndDataFimIsNull(Long livroId);

    boolean existsByLivro(Livro livro);
}
