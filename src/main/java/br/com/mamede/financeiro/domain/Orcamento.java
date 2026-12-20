package br.com.mamede.financeiro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orcamento")
public class Orcamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private int ano;

    @Column(nullable = false)
    private int mes;

    @Column(name = "limite_valor", nullable = false, precision = 19, scale = 2)
    private BigDecimal limite;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Orcamento() {
    }

    public Orcamento(Categoria categoria, int ano, int mes, BigDecimal limite) {
        this.categoria = categoria;
        this.ano = ano;
        this.mes = mes;
        this.limite = limite;
        this.criadoEm = Instant.now();
    }

    public void atualizar(Categoria categoria, int ano, int mes, BigDecimal limite) {
        this.categoria = categoria;
        this.ano = ano;
        this.mes = mes;
        this.limite = limite;
    }

    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public int getAno() { return ano; }
    public int getMes() { return mes; }
    public BigDecimal getLimite() { return limite; }
    public Instant getCriadoEm() { return criadoEm; }
}
