package school.cesar.bilhetepass.infraestrutura.financeiro.repasse;

import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;
import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseIdentificador;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IRepasseRepositorio;

@Transactional
public class RepasseRepositorio extends AgregadoRepositorioAbstrato<RepasseIdentificador, Repasse, Long, RepasseJpa>
		implements IRepasseRepositorio {
	private final IRepasseRepositorioJpa dados;

	public RepasseRepositorio(IRepasseRepositorioJpa dados) {
		super(dados, "Repasse inexistente: %s");
		this.dados = dados;
	}

	@Override
	protected Long paraIdentificadorJpa(RepasseIdentificador id) {
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException e) {
			throw new AgregadoInexistenteExcecao("Identificador inválido: " + id);
		}
	}

	@Override
	public boolean existePorIdentificador(RepasseIdentificador id) {
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao e) {
			return false;
		}
	}

	@Override
	public boolean existeAtivo(String evento) {
		return dados.existsByEventoAndSituacaoNot(evento, Repasse.Situacao.RECUSADO.name());
	}

	@Override
	protected RepasseJpa paraJpa(Repasse a) {
		var j = new RepasseJpa();
		j.id = a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		j.evento = a.evento();
		j.organizador = a.organizador();
		j.chavePix = a.chavePix();
		j.bruto = a.bruto().getValor();
		j.taxa = a.taxa().getValor();
		j.liquido = a.liquido().getValor();
		j.situacao = a.situacao().name();
		j.solicitadoEm = a.solicitadoEm();
		j.decididoEm = a.decididoEm().orElse(null);
		j.responsavel = a.responsavel().orElse(null);
		j.protocolo = a.protocolo().orElse(null);
		j.motivoRecusa = a.motivoRecusa().orElse(null);
		return j;
	}

	@Override
	protected Repasse paraAgregado(RepasseJpa j) {
		return new Repasse(Optional.of(new RepasseIdentificador(Objects.requireNonNull(j.id).toString())), j.evento,
				j.organizador, j.chavePix, new Dinheiro(j.bruto), new Dinheiro(j.taxa), new Dinheiro(j.liquido),
				Repasse.Situacao.valueOf(j.situacao), j.solicitadoEm, Optional.ofNullable(j.decididoEm),
				Optional.ofNullable(j.responsavel), Optional.ofNullable(j.protocolo),
				Optional.ofNullable(j.motivoRecusa));
	}
}
