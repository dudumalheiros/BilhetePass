package school.cesar.bilhetepass.infraestrutura.espacos.locacao;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.espacos.locacao.Locacao;
import school.cesar.bilhetepass.dominio.espacos.locacao.LocacaoIdentificador;
import school.cesar.bilhetepass.dominio.espacos.locacao.spi.ILocacaoRepositorio;

@Transactional
public class LocacaoRepositorio extends AgregadoRepositorioAbstrato<LocacaoIdentificador, Locacao, Long, LocacaoJpa>
		implements ILocacaoRepositorio {
	private final ILocacaoRepositorioJpa dados;

	public LocacaoRepositorio(ILocacaoRepositorioJpa dados) {
		super(dados, "Locação inexistente: %s");
		this.dados = dados;
	}

	@Override
	protected Long paraIdentificadorJpa(LocacaoIdentificador id) {
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException e) {
			throw new AgregadoInexistenteExcecao("Identificador inválido: " + id);
		}
	}

	@Override
	public boolean existePorIdentificador(LocacaoIdentificador id) {
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao e) {
			return false;
		}
	}

	@Override
	public boolean existeConflito(String espaco, LocalDateTime inicio, LocalDateTime fim, Instant validasDesde) {
		return dados.existeConflito(espaco, inicio, fim, validasDesde);
	}

	@Override
	protected LocacaoJpa paraJpa(Locacao a) {
		var j = new LocacaoJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.espaco = a.espaco();
		j.locatario = a.locatario();
		j.finalidade = a.finalidade();
		j.publico = a.publico();
		j.inicio = a.inicio();
		j.fim = a.fim();
		j.valor = a.valor().getValor();
		j.situacao = a.situacao().name();
		j.solicitadaEm = a.solicitadaEm();
		j.forma = a.forma().map(Enum::name).orElse(null);
		j.protocolo = a.protocolo().orElse(null);
		j.reembolso = a.reembolso().getValor();
		return j;
	}

	@Override
	protected Locacao paraAgregado(LocacaoJpa j) {
		return new Locacao(Optional.of(new LocacaoIdentificador(Objects.requireNonNull(j.id).toString())), j.espaco,
				j.locatario, j.finalidade, j.publico, j.inicio, j.fim, new Dinheiro(j.valor),
				Locacao.Situacao.valueOf(j.situacao), j.solicitadaEm,
				Optional.ofNullable(j.forma).map(Locacao.FormaPagamento::valueOf), Optional.ofNullable(j.protocolo),
				new Dinheiro(j.reembolso));
	}
}
