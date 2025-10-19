package com.example.biblioteca.service;

import com.example.biblioteca.dto.ReservaDTO;
import com.example.biblioteca.model.Livro;
import com.example.biblioteca.model.Pessoa;
import com.example.biblioteca.model.Reserva;
import com.example.biblioteca.repository.LivroRepository;
import com.example.biblioteca.repository.PessoaRepository;
import com.example.biblioteca.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired private ReservaRepository reservaRepository;
    @Autowired private LivroRepository livroRepository;
    @Autowired private PessoaRepository pessoaRepository;

    @Transactional
    public Reserva criarReserva(ReservaDTO dto) {
        Livro livro = livroRepository.findById(dto.getLivroId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Livro não encontrado: " + dto.getLivroId()));

        Pessoa pessoa = pessoaRepository.findById(dto.getPessoaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pessoa não encontrada: " + dto.getPessoaId()));

        // 1) Livro já possui reserva ABERTA?
        if (reservaRepository.findByLivroIdAndDataFimIsNull(livro.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse livro já foi reservado!");
        }

        // 2) (Regra opcional) Pessoa já possui alguma reserva ABERTA?
        if (reservaRepository.existsByPessoaIdAndDataFimIsNull(pessoa.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Você já possui uma reserva em aberto.");
        }

        // 3) Cria uma NOVA reserva (não reutiliza linha antiga)
        Reserva r = new Reserva();
        r.setLivro(livro);
        r.setPessoa(pessoa);
        r.setDataIni(LocalDateTime.now());
        r.setDataFim(null); // aberta

        // apenas para refletir no payload (campo transient do Livro)
        livro.setReservado(true);

        return reservaRepository.save(r);
    }

    public List<Reserva> listarTodasReservas() {
        return reservaRepository.findAll();
    }

    public Optional<Reserva> buscarReservaPorId(Long id) {
        return reservaRepository.findById(id);
    }

    // Se sua UI espera “reserva aberta do livro”, é melhor usar a consulta com data_fim IS NULL.
    public Reserva buscarReservaPorLivroId(Long livroId) {
        return reservaRepository.findByLivroIdAndDataFimIsNull(livroId).orElse(null);
    }

    @Transactional
    public Reserva atualizarReserva(Long id, ReservaDTO dto) {
        Reserva r = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reserva não encontrada: " + id));

        if (dto.getLivroId() != null) {
            Livro livro = livroRepository.findById(dto.getLivroId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Livro não encontrado: " + dto.getLivroId()));
            r.setLivro(livro);
        }

        if (dto.getPessoaId() != null) {
            Pessoa pessoa = pessoaRepository.findById(dto.getPessoaId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Pessoa não encontrada: " + dto.getPessoaId()));
            r.setPessoa(pessoa);
        }

        return reservaRepository.save(r);
    }

    @Transactional
    public void cancelarReserva(Long id) {
        Reserva r = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reserva não encontrada: " + id));

        // cancelar = remover a linha (histórico não mantido)
        reservaRepository.delete(r);
    }

    @Transactional
    public Reserva devolver(Long id) {
        Reserva r = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reserva não encontrada: " + id));

        // devolver = fechar a reserva (mantém histórico)
        r.setDataFim(LocalDateTime.now());

        // apenas refletir no payload (campo transient)
        if (r.getLivro() != null) {
            r.getLivro().setReservado(false);
        }

        return reservaRepository.save(r);
    }
}
