package school.cesar.bilhetepass.dominio.atendimento.modeloderesposta;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.spi.IModeloDeRespostaRepositorio;

public final class ModeloDeRespostaServico extends
		AgregadoServicoAbstrato<ModeloDeRespostaIdentificador, ModeloDeResposta, AgregadoAutorizacoes<ModeloDeResposta>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe modelo de resposta com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um modelo de resposta com o identificador %s";
	public static final String TITULO_EXISTENTE_MODELO = "Já existe um modelo de resposta com o título %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do modelo de resposta é gerado na inclusão e não deve ser informado";
	public static final String INCLUSAO_INATIVA = "Um modelo de resposta é sempre incluído ativo";
	public static final String INATIVO_INALTERAVEL = "Um modelo de resposta inativo só pode ser reativado";

	private final IModeloDeRespostaRepositorio repositorio;

	public ModeloDeRespostaServico(ISegurancaServico segurancaServico, IModeloDeRespostaRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public AgregadoAutorizacoes<ModeloDeResposta> criarAutorizacoes(
			Optional<ModeloDeRespostaIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var equipe = getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name());
		return new AgregadoAutorizacoes<>(equipe, equipe, equipe, equipe);
	}

	@Override
	protected void validarInclusao(ModeloDeResposta agregado) {
		Objects.requireNonNull(agregado);

		Validate.isTrue(agregado.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(agregado.isAtivo(), INCLUSAO_INATIVA);
	}

	@Override
	protected void validarInclusaoAlteracao(ModeloDeResposta agregado) {
		Objects.requireNonNull(agregado);

		validarInexistencia(titulo -> repositorio.existePorTitulo(titulo, agregado.getIdentificador()),
				agregado.getTitulo(), TITULO_EXISTENTE_MODELO);
	}

	@Override
	protected void validarAlteracao(ModeloDeResposta agregado) {
		Objects.requireNonNull(agregado);

		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		if (!atual.isAtivo()) {
			Validate.validState(agregado.isAtivo() && agregado.mesmoConteudo(atual), INATIVO_INALTERAVEL);
		}
	}
}
