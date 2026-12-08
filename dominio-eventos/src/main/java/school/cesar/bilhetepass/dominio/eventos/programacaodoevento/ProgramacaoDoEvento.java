package school.cesar.bilhetepass.dominio.eventos.programacaodoevento;

import java.util.*;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import org.apache.commons.lang3.Validate;

public record ProgramacaoDoEvento(EventoIdentificador evento, GradeProgramacao rascunho,
        Optional<GradeProgramacao> publicada) implements IAgregado<EventoIdentificador> {
    public ProgramacaoDoEvento {
        Objects.requireNonNull(evento);
        Objects.requireNonNull(rascunho);
        Objects.requireNonNull(publicada);
    }

    @Override public Optional<EventoIdentificador> getIdentificador() { return Optional.of(evento); }

    public ProgramacaoDoEvento salvarRascunho(GradeProgramacao nova, Evento cadastro) {
        validar(nova, cadastro);
        var codigos = nova.apresentacoes().stream().map(Apresentacao::codigo).collect(java.util.stream.Collectors.toSet());
        publicada.ifPresent(grade -> grade.apresentacoes().forEach(a ->
                Validate.isTrue(codigos.contains(a.codigo()), "Para retirar uma atração publicada, marque-a como cancelada")));
        return new ProgramacaoDoEvento(evento, nova, publicada);
    }

    public ProgramacaoDoEvento publicar(Evento cadastro) {
        validar(rascunho, cadastro);
        return new ProgramacaoDoEvento(evento, rascunho, Optional.of(rascunho));
    }

    private void validar(GradeProgramacao grade, Evento cadastro) {
        Validate.isTrue(cadastro.getIdentificador().equals(Optional.of(evento)), "Evento divergente");
        grade.validarHorario(cadastro.getInicio(), cadastro.getTermino());
    }
}
