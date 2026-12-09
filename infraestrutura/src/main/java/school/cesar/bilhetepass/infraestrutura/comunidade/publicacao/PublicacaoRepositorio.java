package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class PublicacaoRepositorio extends AgregadoRepositorioAbstrato<PublicacaoIdentificador, Publicacao, Long, PublicacaoJpa> implements IPublicacaoRepositorio {
	private final IPublicacaoRepositorioJpa dados;
	private final IEventoRepositorioJpa eventos;
	public PublicacaoRepositorio(IPublicacaoRepositorioJpa dados, IEventoRepositorioJpa eventos) {
		super(dados,"Publicação inexistente: %s");
		this.dados = dados;
		this.eventos = eventos;
	}
	@Override
	protected Long paraIdentificadorJpa(PublicacaoIdentificador id) {
		try { return Long.valueOf(id.toString()); }
		catch (NumberFormatException e) { throw new AgregadoInexistenteExcecao("Identificador inválido: " + id); }
	}
	@Override
	public boolean existePorIdentificador(PublicacaoIdentificador id) {
		try { return super.existePorIdentificador(id); }
		catch (AgregadoInexistenteExcecao e) { return false; }
	}
	@Override
	protected PublicacaoJpa paraJpa(Publicacao a) {
		var j = new PublicacaoJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.evento = eventos.getReferenceById(a.evento().toString());
		j.autor = a.autor();
		j.texto = a.texto();
		j.tipo = a.tipo().name();
		j.nota = a.nota().orElse(null);
		j.avaliador = a.tipo() == Publicacao.Tipo.AVALIACAO ? a.autor() : null;
		j.oficial = a.oficial();
		j.revertida = a.presencaRevertida();
		j.origem = a.respostaA().map(id -> dados.getReferenceById(paraIdentificadorJpa(id))).orElse(null);
		a.historico().forEach(d -> j.historico.add(new RegistroModeracaoJpa(d)));
		return j;
	}
	@Override
	protected Publicacao paraAgregado(PublicacaoJpa entidade) {
		var j = org.hibernate.Hibernate.unproxy(entidade, PublicacaoJpa.class);
		return new Publicacao(Optional.of(new PublicacaoIdentificador(j.identificador().toString())),
				new EventoIdentificador(j.evento.getIdentificador()), j.autor, Publicacao.Tipo.valueOf(j.tipo), j.texto,
				Optional.ofNullable(j.origem).map(o -> new PublicacaoIdentificador(o.identificador().toString())),
				Optional.ofNullable(j.nota), j.oficial, j.revertida, j.historico.stream().map(RegistroModeracaoJpa::dominio).toList(), j.apagada);
	}
	@Override
	public java.util.List<Publicacao> buscarAvaliacoesOcultas(school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador evento) {
		java.util.Objects.requireNonNull(evento);
		return dados.avaliacoesOcultas(evento.toString()).stream().map(this::paraAgregado).toList();
	}

	@Override
	public void apagarPergunta(PublicacaoIdentificador id) {
		dados.apagarPergunta(paraIdentificadorJpa(id));
	}

	@Override
	public Optional<Publicacao> buscarAvaliacao(EventoIdentificador evento, String titular) {
		return dados.findByEventoIdentificadorAndAvaliador(evento.toString(), titular).map(this::paraAgregado);
	}
}
