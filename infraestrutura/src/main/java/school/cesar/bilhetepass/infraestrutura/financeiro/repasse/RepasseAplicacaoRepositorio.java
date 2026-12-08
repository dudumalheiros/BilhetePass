package school.cesar.bilhetepass.infraestrutura.financeiro.repasse;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseConsulta;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseOrdenacao;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseProjecao;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.spi.IRepasseAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.Autorizacao;

public class RepasseAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<RepasseProjecao, RepasseOrdenacao, RepasseConsulta>
		implements IRepasseAplicacaoRepositorio {
	private final IRepasseRepositorioJpa dados;
	private final ISegurancaServico seguranca;

	public RepasseAplicacaoRepositorio(IRepasseRepositorioJpa dados, ISegurancaServico seguranca) {
		this.dados = Objects.requireNonNull(dados);
		this.seguranca = Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<RepasseProjecao> pesquisar(RepasseConsulta consulta, Pageable pagina) {
		if (pagina.getSort().isUnsorted()) {
			pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
		}
		var todos = seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return dados.pesquisar(todos, seguranca.getUsuario(), pagina);
	}

	@Override
	protected String paraPropriedadeOrdenacao(RepasseOrdenacao ordenacao) {
		return "id";
	}
}
