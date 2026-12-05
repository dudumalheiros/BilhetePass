package school.cesar.bilhetepass.infraestrutura.atendimento.autorizacaodecategoriaespecial;

import org.springframework.data.domain.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.spi.IAutorizacaoDeCategoriaEspecialAplicacaoRepositorio;

public class AutorizacaoDeCategoriaEspecialAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<
		AutorizacaoDeCategoriaEspecialProjecao, AutorizacaoDeCategoriaEspecialOrdenacao, AutorizacaoDeCategoriaEspecialConsulta> implements IAutorizacaoDeCategoriaEspecialAplicacaoRepositorio {
	private final IAutorizacaoDeCategoriaEspecialRepositorioJpa dados;
	private final ISegurancaServico seguranca;

	public AutorizacaoDeCategoriaEspecialAplicacaoRepositorio(IAutorizacaoDeCategoriaEspecialRepositorioJpa dados, ISegurancaServico seguranca) {
		this.dados = java.util.Objects.requireNonNull(dados);
		this.seguranca = java.util.Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<AutorizacaoDeCategoriaEspecialProjecao> pesquisar(AutorizacaoDeCategoriaEspecialConsulta consulta, Pageable pagina) {
		if (pagina.getSort().isUnsorted()) pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by("id"));
		return dados.pesquisar(consulta.getEvento().orElse(null), seguranca.getUsuario(), pagina);
	}

	@Override
	protected String paraPropriedadeOrdenacao(AutorizacaoDeCategoriaEspecialOrdenacao ordenacao) {
		return "id";
	}
}
