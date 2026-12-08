package school.cesar.bilhetepass.infraestrutura.comunicacao.comunicado;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoConsulta;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoOrdenacao;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoProjecao;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.spi.IComunicadoAplicacaoRepositorio;

public class ComunicadoAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<ComunicadoProjecao, ComunicadoOrdenacao, ComunicadoConsulta>
		implements IComunicadoAplicacaoRepositorio {
	private final IComunicadoRepositorioJpa dados;
	private final ISegurancaServico seguranca;

	public ComunicadoAplicacaoRepositorio(IComunicadoRepositorioJpa dados, ISegurancaServico seguranca) {
		this.dados = Objects.requireNonNull(dados);
		this.seguranca = Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<ComunicadoProjecao> pesquisar(ComunicadoConsulta consulta, Pageable pagina) {
		if (pagina.getSort().isUnsorted()) {
			pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
		}
		return dados.pesquisar(seguranca.getUsuario(), pagina);
	}

	@Override
	protected String paraPropriedadeOrdenacao(ComunicadoOrdenacao ordenacao) {
		return "id";
	}
}
