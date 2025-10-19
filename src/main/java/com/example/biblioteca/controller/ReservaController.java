package com.example.biblioteca.controller;

import com.example.biblioteca.dto.ReservaCriadaDTO;
import com.example.biblioteca.dto.ReservaDTO;
import com.example.biblioteca.model.Reserva;
import com.example.biblioteca.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @PostMapping
    public ResponseEntity<ReservaCriadaDTO> criarReserva(@RequestBody ReservaDTO reservaDTO) {
        Reserva r = reservaService.criarReserva(reservaDTO);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(r.getId())
                .toUri();

        ReservaCriadaDTO dto = new ReservaCriadaDTO(
                r.getId(),
                r.getLivro().getId(),
                r.getPessoa().getId(),
                r.getDataIni() != null ? r.getDataIni().toString() : null
        );
        return ResponseEntity.created(location).body(dto);
    }

    @GetMapping
    public ResponseEntity<List<Reserva>> listarTodasReservas() {
        return ResponseEntity.ok(reservaService.listarTodasReservas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reserva> buscarReservaPorId(@PathVariable Long id) {
        return reservaService.buscarReservaPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/livro/{livroId}")
    public ResponseEntity<Reserva> buscarReservaPorLivroId(@PathVariable Long livroId) {
        Reserva r = reservaService.buscarReservaPorLivroId(livroId);
        return (r == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(r);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reserva> atualizarReserva(@PathVariable Long id, @RequestBody ReservaDTO dto) {
        return ResponseEntity.ok(reservaService.atualizarReserva(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarReserva(@PathVariable Long id) {
        reservaService.cancelarReserva(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/devolver")
    public ResponseEntity<Reserva> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.devolver(id));
    }
}
