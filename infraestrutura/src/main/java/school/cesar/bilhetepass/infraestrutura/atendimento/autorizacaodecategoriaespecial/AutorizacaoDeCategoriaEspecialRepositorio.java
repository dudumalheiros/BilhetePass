package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import java.time.Instant;
import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class AutorizacaoDeCategoriaEspecialRepositorio extends AgregadoRepositorioAbstrato<AutorizacaoIdentificador, AutorizacaoDeCategoriaEspecial, Long, AutorizacaoDeCategoriaEspecialJpa> implements IAutorizacaoDeCategoriaEspecialRepositorio {
	private final IAutorizacaoDeCategoriaEspecialRepositorioJpa dados;
	private final IEventoRepositorioJpa eventos;
	public AutorizacaoDeCategoriaEspecialRepositorio(IAutorizacaoDeCategoriaEspecialRepositorioJpa dados,
			IEventoRepositorioJpa eventos) {
		super(dados, "Solicitação inexistente: %s");
		this.dados = dados;
		this.eventos = eventos;
	}
	@Override
	protected Long paraIdentificadorJpa(AutorizacaoIdentificador id) {
		try { return Long.valueOf(id.toString()); }
		catch (NumberFormatException e) { throw new AgregadoInexistenteExcecao("Identificador inválido: " + id); }
	}
	@Override
	public boolean existePorIdentificador(AutorizacaoIdentificador id) {
		try { return super.existePorIdentificador(id); }
		catch (AgregadoInexistenteExcecao e) { return false; }
	}
	@Override
	protected AutorizacaoDeCategoriaEspecialJpa paraJpa(AutorizacaoDeCategoriaEspecial a) {
		var j = new AutorizacaoDeCategoriaEspecialJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.evento = eventos.getReferenceById(a.evento().toString());
		j.comprador = a.comprador();
		j.categoria = a.categoria();
		j.referencia = a.referenciaComprovante();
		j.situacao = "EM_ANALISE";
		a.decisao().ifPresent(d -> {
			j.decididaEm = d.instante();
			j.responsavel = d.responsavel();
			j.motivo = d.motivoRecusa().orElse(null);
			j.situacao = d.vigencia().isPresent() ? "APROVADA" : "RECUSADA";
			d.vigencia().ifPresent(v -> { j.inicio = v.inicio(); j.vencimento = v.vencimento(); });
		});
		return j;
	}
	@Override
	protected AutorizacaoDeCategoriaEspecial paraAgregado(AutorizacaoDeCategoriaEspecialJpa j) {
		var vigencia = Optional.ofNullable(j.inicio).map(inicio -> new AutorizacaoDeCategoriaEspecial.Vigencia(
				inicio, Objects.requireNonNull(j.vencimento)));
		var decisao = Optional.ofNullable(j.decididaEm).map(instante -> new AutorizacaoDeCategoriaEspecial.Decisao(
				Objects.requireNonNull(j.responsavel), instante, vigencia, Optional.ofNullable(j.motivo)));
		return new AutorizacaoDeCategoriaEspecial(Optional.of(new AutorizacaoIdentificador(Objects.requireNonNull(j.id).toString())),
				new EventoIdentificador(j.evento.getIdentificador()), j.comprador, j.categoria, j.referencia, decisao);
	}
	@Override
	public Instant terminoDoEventoPublicado(EventoIdentificador evento) {
		var cadastrado = eventos.findById(evento.toString())
				.filter(e -> e.getSituacao() == school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento.PUBLICADO)
				.orElseThrow(() -> new AgregadoInexistenteExcecao("Evento indisponível: " + evento));
		return cadastrado.getTermino().atZone(java.time.ZoneId.systemDefault()).toInstant();
	}

	@Override
	public boolean possuiAutorizacaoVigente(String comprador, EventoIdentificador evento, String categoria, Instant instante) {
		return dados.vigente(comprador, evento.toString(), categoria, instante);
	}

	@Override
	public void alterar(AutorizacaoDeCategoriaEspecial a) {
		var atual = dados.bloquear(paraIdentificadorJpa(a.identificador().orElseThrow())).orElseThrow();
		if (atual.decididaEm != null) throw new IllegalStateException("Solicitação já decidida");
		super.alterar(a);
	}
}
