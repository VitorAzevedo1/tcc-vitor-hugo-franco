package br.com.pucgo.saudematuridade.informacaosaude;

import br.com.pucgo.saudematuridade.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Superclasse das cinco informações de saúde: medicamento, alergia, contato
 * médico, consulta e observação pessoal. Reúne o que é comum a todas elas:
 * o titular dos dados (campo usuario), que é sempre a pessoa idosa, e a
 * autoria do registro, que pode ser a própria pessoa idosa ou um familiar
 * autorizado com vínculo ativo.
 *
 * Por ser @MappedSuperclass, não gera tabela própria: os campos abaixo são
 * gravados na tabela de cada informação de saúde. As colunas de autoria
 * aceitam nulo para não invalidar os registros criados antes delas.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class InformacaoSaude {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Titular dos dados: a pessoa idosa a quem a informação pertence. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /** Usuário que cadastrou a informação: a pessoa idosa ou o familiar autorizado. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_id")
    private Usuario criadoPor;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    /** Usuário que fez a última alteração na informação. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atualizado_por_id")
    private Usuario atualizadoPor;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    /** Registra quem cadastrou e quando; no cadastro, a última alteração é o próprio cadastro. */
    public void registrarCriacao(Usuario autor) {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoPor = autor;
        this.criadoEm = agora;
        this.atualizadoPor = autor;
        this.atualizadoEm = agora;
    }

    /** Registra quem fez a última alteração e quando. */
    public void registrarAtualizacao(Usuario autor) {
        this.atualizadoPor = autor;
        this.atualizadoEm = LocalDateTime.now();
    }
}
