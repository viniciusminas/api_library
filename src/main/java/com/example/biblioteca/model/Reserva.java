package com.example.biblioteca.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** EAGER para evitar LazyInitializationException na serialização */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    /** EAGER idem */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @Column(name = "numero_de_reservas", nullable = false)
    private int numeroDeReservas = 1;

    @Column(name = "data_ini", nullable = false)
    private LocalDateTime dataIni;

    /** Reserva aberta = data_fim NULL */
    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    public Reserva() {}

    @PrePersist
    public void prePersist() {
        if (this.dataIni == null) this.dataIni = LocalDateTime.now();
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Livro getLivro() { return livro; }
    public void setLivro(Livro livro) { this.livro = livro; }

    public Pessoa getPessoa() { return pessoa; }
    public void setPessoa(Pessoa pessoa) { this.pessoa = pessoa; }

    public int getNumeroDeReservas() { return numeroDeReservas; }
    public void setNumeroDeReservas(int numeroDeReservas) { this.numeroDeReservas = numeroDeReservas; }

    public LocalDateTime getDataIni() { return dataIni; }
    public void setDataIni(LocalDateTime dataIni) { this.dataIni = dataIni; }

    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }
}
