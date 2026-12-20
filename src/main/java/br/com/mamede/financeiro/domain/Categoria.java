package br.com.mamede.financeiro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "categoria")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoTransacao tipo;

    @Column(length = 20)
    private String cor;

    @Column(nullable = false)
    private boolean ativa;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Categoria() {
    }

    public Categoria(String nome, TipoTransacao tipo, String cor, boolean ativa) {
        this.nome = nome;
        this.tipo = tipo;
        this.cor = cor;
        this.ativa = ativa;
        this.criadoEm = Instant.now();
    }

    public void atualizar(String nome, TipoTransacao tipo, String cor, boolean ativa) {
        this.nome = nome;
        this.tipo = tipo;
        this.cor = cor;
        this.ativa = ativa;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public TipoTransacao getTipo() { return tipo; }
    public String getCor() { return cor; }
    public boolean isAtiva() { return ativa; }
    public Instant getCriadoEm() { return criadoEm; }
}
