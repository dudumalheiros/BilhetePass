package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import org.springframework.data.domain.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.*;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.spi.IPublicacaoAplicacaoRepositorio;

public class PublicacaoAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<
		PublicacaoProjecao, PublicacaoOrdenacao, PublicacaoConsulta> implements IPublicacaoAplicacaoRepositorio {
	private final IPublicacaoRepositorioJpa dados;
	

	public PublicacaoAplicacaoRepositorio(IPublicacaoRepositorioJpa dados) {
		this.dados = java.util.Objects.requireNonNull(dados);
		
	}

	@Override
	protected Page<PublicacaoProjecao> pesquisar(PublicacaoConsulta consulta, Pageable pagina) {
		consulta.getEvento().ifPresent(this::exigirEventoDisponivel);
		if (pagina.getSort().isUnsorted()) pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by("id"));
		return dados.pesquisar(consulta.getEvento().orElse(null), pagina);
	}

	@Override
	public java.util.List<EventoDisponivel> eventosDisponiveis() {
		return dados.eventosDisponiveis();
	}

	@Override
	public void exigirEventoDisponivel(String evento) {
		if (!dados.eventoDisponivel(evento)) {
			throw new dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao("Evento indisponível: " + evento);
		}
	}

	@Override
	protected String paraPropriedadeOrdenacao(PublicacaoOrdenacao ordenacao) {
		return "id";
	}

	@Override
	public java.util.Optional<Double> media(String evento) {
		return dados.media(evento);
	}
}
