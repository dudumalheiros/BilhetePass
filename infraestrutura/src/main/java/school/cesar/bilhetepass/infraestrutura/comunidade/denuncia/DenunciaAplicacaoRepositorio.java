package school.cesar.bilhetepass.infraestrutura.comunidade.denuncia;

import org.springframework.data.domain.*;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.aplicacao.comunidade.denuncia.*;
import school.cesar.bilhetepass.aplicacao.comunidade.denuncia.spi.IDenunciaAplicacaoRepositorio;

public class DenunciaAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<
		DenunciaProjecao, DenunciaOrdenacao, DenunciaConsulta> implements IDenunciaAplicacaoRepositorio {
	private final IDenunciaRepositorioJpa dados;
	private final ISegurancaServico seguranca;

	public DenunciaAplicacaoRepositorio(IDenunciaRepositorioJpa dados, ISegurancaServico seguranca) {
		this.dados = java.util.Objects.requireNonNull(dados);
		this.seguranca = java.util.Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<DenunciaProjecao> pesquisar(DenunciaConsulta consulta, Pageable pagina) {
		if (pagina.getSort().isUnsorted()) pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by("id"));
		return dados.pesquisar(consulta.getEvento().orElse(null), seguranca.getUsuario(), pagina);
	}

	@Override
	protected String paraPropriedadeOrdenacao(DenunciaOrdenacao ordenacao) {
		return "id";
	}
}
