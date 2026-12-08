package school.cesar.bilhetepass.dominio.eventos.patrocinador;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.spi.IPatrocinadorRepositorio;

public final class PatrocinadorServico
		extends AgregadoServicoAbstrato<PatrocinadorIdentificador, Patrocinador, AgregadoAutorizacoes<Patrocinador>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe patrocinador com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um patrocinador com o identificador %s";
	public static final String CNPJ_EXISTENTE_MODELO = "Já existe um patrocinador com o CNPJ %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do patrocinador é gerado na inclusão e não deve ser informado";
	public static final String INCLUSAO_INATIVA = "Um patrocinador é sempre incluído ativo";
	public static final String INATIVO_INALTERAVEL = "Um patrocinador inativo só pode ser reativado";

	private final IPatrocinadorRepositorio repositorio;

	public PatrocinadorServico(ISegurancaServico segurancaServico, IPatrocinadorRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public AgregadoAutorizacoes<Patrocinador> criarAutorizacoes(Optional<PatrocinadorIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var organizacao = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new AgregadoAutorizacoes<>(organizacao, organizacao, organizacao, organizacao);
	}

	@Override
	protected void validarInclusao(Patrocinador agregado) {
		Objects.requireNonNull(agregado);

		Validate.isTrue(agregado.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(agregado.isAtivo(), INCLUSAO_INATIVA);
	}

	@Override
	protected void validarInclusaoAlteracao(Patrocinador agregado) {
		Objects.requireNonNull(agregado);

		validarInexistencia(cnpj -> repositorio.existePorCnpj(cnpj, agregado.getIdentificador()), agregado.getCnpj(),
				CNPJ_EXISTENTE_MODELO);
	}

	@Override
	protected void validarAlteracao(Patrocinador agregado) {
		Objects.requireNonNull(agregado);

		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		if (!atual.isAtivo()) {
			Validate.validState(agregado.isAtivo() && agregado.mesmosDados(atual), INATIVO_INALTERAVEL);
		}
	}
}
