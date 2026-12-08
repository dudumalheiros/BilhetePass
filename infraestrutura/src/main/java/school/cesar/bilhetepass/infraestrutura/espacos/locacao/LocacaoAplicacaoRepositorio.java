package school.cesar.bilhetepass.infraestrutura.espacos.locacao;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoConsulta;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoOrdenacao;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoProjecao;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.spi.ILocacaoAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.Autorizacao;

public class LocacaoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<LocacaoProjecao, LocacaoOrdenacao, LocacaoConsulta>
		implements ILocacaoAplicacaoRepositorio {
	private final ILocacaoRepositorioJpa dados;
	private final ISegurancaServico seguranca;

	public LocacaoAplicacaoRepositorio(ILocacaoRepositorioJpa dados, ISegurancaServico seguranca) {
		this.dados = Objects.requireNonNull(dados);
		this.seguranca = Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<LocacaoProjecao> pesquisar(LocacaoConsulta consulta, Pageable pagina) {
		if (pagina.getSort().isUnsorted()) {
			pagina = PageRequest.of(pagina.getPageNumber(), pagina.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
		}
		var todos = seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return dados.pesquisar(todos, seguranca.getUsuario(), pagina);
	}

	@Override
	protected String paraPropriedadeOrdenacao(LocacaoOrdenacao ordenacao) {
		return "id";
	}
}
