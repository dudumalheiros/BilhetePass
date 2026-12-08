package school.cesar.bilhetepass.dominio.eventos.programacaodoevento;

import java.util.*;
import dev.sauloaraujo.d5.framework.dominio.spi.*;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IEventoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.spi.IMovimentacaoOferta;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.spi.IProgramacaoDoEventoRepositorio;

public final class ProgramacaoDoEventoServico {
    public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe programação para o evento %s";

    private final IEventoRepositorio eventos;
    private final IProgramacaoDoEventoRepositorio grades;
    private final ISegurancaServico sessao;
    private final IMovimentacaoOferta acesso;

    public ProgramacaoDoEventoServico(IEventoRepositorio eventos, IProgramacaoDoEventoRepositorio grades,
            ISegurancaServico sessao, IMovimentacaoOferta acesso) {
        this.eventos = Objects.requireNonNull(eventos);
        this.grades = Objects.requireNonNull(grades);
        this.sessao = Objects.requireNonNull(sessao);
        this.acesso = Objects.requireNonNull(acesso);
    }

    private Evento autorizar(EventoIdentificador id) {
        var cadastro = eventos.buscarPorIdentificador(id);
        if (!acesso.organiza(sessao.getUsuario(), id)) throw new NaoAutorizadoExcecao("Somente o organizador pode editar a programação");
        return cadastro;
    }

    private GradeProgramacao vazia() { return new GradeProgramacao(List.of(), List.of()); }

    public GradeProgramacao abrirRascunho(EventoIdentificador id) {
        autorizar(id);
        return grades.existePorIdentificador(id) ? grades.buscarPorIdentificador(id).rascunho() : vazia();
    }

    public void salvarRascunho(EventoIdentificador id, GradeProgramacao grade) {
        var cadastro = autorizar(id);
        if (grades.existePorIdentificador(id)) {
            grades.alterar(grades.buscarPorIdentificador(id).salvarRascunho(grade, cadastro));
        } else {
            var nova = new ProgramacaoDoEvento(id, vazia(), Optional.empty());
            grades.incluir(nova.salvarRascunho(grade, cadastro));
        }
    }

    public void publicar(EventoIdentificador id) {
        var cadastro = autorizar(id);
        grades.alterar(grades.buscarPorIdentificador(id).publicar(cadastro));
    }

    public List<Apresentacao> listarPublicadas(EventoIdentificador id) {
        eventos.buscarPorIdentificador(id);
        if (!grades.existePorIdentificador(id)) return List.of();
        return grades.buscarPorIdentificador(id).publicada().map(GradeProgramacao::apresentacoes).orElse(List.of());
    }
}
