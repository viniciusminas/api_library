package com.example.biblioteca.dto;

public class ReservaCriadaDTO {
    private Long id;
    private Long livroId;
    private Long pessoaId;
    private String dataIni;

    public ReservaCriadaDTO(Long id, Long livroId, Long pessoaId, String dataIni) {
        this.id = id;
        this.livroId = livroId;
        this.pessoaId = pessoaId;
        this.dataIni = dataIni;
    }

    public Long getId() { return id; }
    public Long getLivroId() { return livroId; }
    public Long getPessoaId() { return pessoaId; }
    public String getDataIni() { return dataIni; }
}
