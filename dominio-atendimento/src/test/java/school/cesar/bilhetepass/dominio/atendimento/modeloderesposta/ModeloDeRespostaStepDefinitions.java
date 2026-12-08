package school.cesar.bilhetepass.dominio.atendimento.modeloderesposta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.dominio.Autorizacao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.spi.IModeloDeRespostaRepositorio;

public final class ModeloDeRespostaStepDefinitions {
	private final Map<String, ModeloDeResposta> modelos = new LinkedHashMap<>();
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IModeloDeRespostaRepositorio repositorio = mock(IModeloDeRespostaRepositorio.class);
	private final ModeloDeRespostaServico servico = new ModeloDeRespostaServico(seguranca, repositorio);

	private int proximoIdentificador = 1;
	private RuntimeException excecaoCapturada;

	public ModeloDeRespostaStepDefinitions() {
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> modelos.containsKey(chamada.getArgument(0).toString()));

		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ModeloDeRespostaIdentificador identificador = chamada.getArgument(0);
			var modelo = modelos.get(identificador.toString());
			if (modelo == null) {
				throw new AgregadoInexistenteExcecao(
						ModeloDeRespostaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return modelo;
		});

		when(repositorio.existePorTitulo(anyString(), any())).thenAnswer(chamada -> {
			String titulo = chamada.getArgument(0);
			Optional<ModeloDeRespostaIdentificador> ignorado = chamada.getArgument(1);
			return modelos.values().stream().anyMatch(modelo -> modelo.getTitulo().equalsIgnoreCase(titulo)
					&& !modelo.getIdentificador().equals(ignorado));
		});

		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			ModeloDeResposta modelo = chamada.getArgument(0);
			var identificador = new ModeloDeRespostaIdentificador(String.valueOf(proximoIdentificador++));
			var incluido = new ModeloDeResposta(Optional.of(identificador), modelo.getTitulo(), modelo.getTipo(),
					modelo.getTexto(), modelo.isAtivo());
			modelos.put(identificador.toString(), incluido);
			return incluido;
		});

		doAnswer(chamada -> {
			ModeloDeResposta modelo = chamada.getArgument(0);
			modelos.put(modelo.getIdentificador().orElseThrow().toString(), modelo);
			return null;
		}).when(repositorio).alterar(any());

		doAnswer(chamada -> {
			modelos.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private Optional<ModeloDeResposta> porTitulo(String titulo) {
		return modelos.values().stream().filter(modelo -> modelo.getTitulo().equals(titulo)).findFirst();
	}

	private ModeloDeResposta existente(String titulo) {
		return porTitulo(titulo).orElseThrow();
	}

	private void cadastrar(String titulo, String tipo, String texto, boolean ativo) {
		var identificador = new ModeloDeRespostaIdentificador(String.valueOf(proximoIdentificador++));
		modelos.put(identificador.toString(),
				new ModeloDeResposta(Optional.of(identificador), titulo, TipoChamado.valueOf(tipo), texto, ativo));
	}

	private void incluir(String titulo, String tipo, String texto, boolean ativo) {
		executar(() -> servico.incluir(
				new ModeloDeResposta(Optional.empty(), titulo, TipoChamado.valueOf(tipo), texto, ativo)));
	}

	private void alterar(String titulo, String novoTitulo, String novoTexto, boolean ativo) {
		var atual = existente(titulo);
		executar(() -> servico.alterar(
				new ModeloDeResposta(atual.getIdentificador(), novoTitulo, atual.getTipo(), novoTexto, ativo)));
	}

	@Dado("que não existe nenhum modelo de resposta cadastrado")
	public void que_nao_existe_nenhum_modelo() {
		modelos.clear();
	}

	@Dado("que estou autenticado como integrante da equipe de atendimento")
	public void que_sou_da_equipe() {
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
	}

	@Dado("que estou autenticado como comprador sem acesso aos modelos de resposta")
	public void que_sou_comprador() {
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);
	}

	@Dado("que existe o modelo {string} do tipo {string} com o texto {string}")
	public void que_existe_o_modelo(String titulo, String tipo, String texto) {
		cadastrar(titulo, tipo, texto, true);
	}

	@Dado("que existe o modelo inativo {string} do tipo {string} com o texto {string}")
	public void que_existe_o_modelo_inativo(String titulo, String tipo, String texto) {
		cadastrar(titulo, tipo, texto, false);
	}

	@Quando("eu incluo o modelo {string} do tipo {string} com o texto {string}")
	public void eu_incluo_o_modelo(String titulo, String tipo, String texto) {
		incluir(titulo, tipo, texto, true);
	}

	@Quando("eu incluo o modelo inativo {string} do tipo {string} com o texto {string}")
	public void eu_incluo_o_modelo_inativo(String titulo, String tipo, String texto) {
		incluir(titulo, tipo, texto, false);
	}

	@Quando("eu incluo um modelo do tipo {string} com título de {int} caracteres")
	public void eu_incluo_com_titulo_longo(String tipo, int tamanho) {
		executar(() -> incluir("T".repeat(tamanho), tipo, "Texto qualquer.", true));
	}

	@Quando("eu incluo um modelo do tipo {string} com texto de {int} caracteres")
	public void eu_incluo_com_texto_longo(String tipo, int tamanho) {
		executar(() -> incluir("Título qualquer", tipo, "T".repeat(tamanho), true));
	}

	@Quando("eu consulto o modelo {string}")
	public void eu_consulto_o_modelo(String titulo) {
		executar(() -> servico.buscar(existente(titulo).getIdentificador().orElseThrow()));
	}

	@Quando("eu altero o título do modelo {string} para {string}")
	public void eu_altero_o_titulo(String titulo, String novoTitulo) {
		alterar(titulo, novoTitulo, existente(titulo).getTexto(), existente(titulo).isAtivo());
	}

	@Quando("eu altero o texto do modelo {string} para {string}")
	public void eu_altero_o_texto(String titulo, String novoTexto) {
		alterar(titulo, titulo, novoTexto, existente(titulo).isAtivo());
	}

	@Quando("eu desativo o modelo {string}")
	public void eu_desativo_o_modelo(String titulo) {
		alterar(titulo, titulo, existente(titulo).getTexto(), false);
	}

	@Quando("eu reativo o modelo {string}")
	public void eu_reativo_o_modelo(String titulo) {
		alterar(titulo, titulo, existente(titulo).getTexto(), true);
	}

	@Quando("eu reativo o modelo {string} com o texto {string}")
	public void eu_reativo_o_modelo_com_texto(String titulo, String novoTexto) {
		alterar(titulo, titulo, novoTexto, true);
	}

	@Quando("eu excluo o modelo {string}")
	public void eu_excluo_o_modelo(String titulo) {
		executar(() -> servico.excluir(existente(titulo).getIdentificador().orElseThrow()));
	}

	@Entao("o modelo {string} passa a existir ativo")
	public void o_modelo_passa_a_existir_ativo(String titulo) {
		assertNull(excecaoCapturada);
		assertTrue(existente(titulo).isAtivo());
	}

	@Entao("o modelo {string} fica inativo")
	public void o_modelo_fica_inativo(String titulo) {
		assertNull(excecaoCapturada);
		assertFalse(existente(titulo).isAtivo());
	}

	@Entao("o modelo {string} passa a ter o texto {string}")
	public void o_modelo_passa_a_ter_o_texto(String titulo, String texto) {
		assertNull(excecaoCapturada);
		assertEquals(texto, existente(titulo).getTexto());
	}

	@Entao("o modelo {string} deixa de existir")
	public void o_modelo_deixa_de_existir(String titulo) {
		assertNull(excecaoCapturada);
		assertTrue(porTitulo(titulo).isEmpty());
	}

	@Entao("o cadastro do modelo é recusado por falta de autorização")
	public void recusado_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o modelo é recusado com a mensagem {string}")
	public void recusado_com_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}
}
