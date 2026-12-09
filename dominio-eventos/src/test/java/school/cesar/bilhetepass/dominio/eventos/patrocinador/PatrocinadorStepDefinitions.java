package school.cesar.bilhetepass.dominio.eventos.patrocinador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
import school.cesar.bilhetepass.dominio.eventos.patrocinador.spi.IPatrocinadorRepositorio;

public final class PatrocinadorStepDefinitions {
	private final Map<String, Patrocinador> patrocinadores = new LinkedHashMap<>();
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IPatrocinadorRepositorio repositorio = mock(IPatrocinadorRepositorio.class);
	private final PatrocinadorServico servico = new PatrocinadorServico(seguranca, repositorio);

	private int proximoIdentificador = 1;
	private RuntimeException excecaoCapturada;

	public PatrocinadorStepDefinitions() {
		when(repositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> patrocinadores.containsKey(chamada.getArgument(0).toString()));

		when(repositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			PatrocinadorIdentificador identificador = chamada.getArgument(0);
			var patrocinador = patrocinadores.get(identificador.toString());
			if (patrocinador == null) {
				throw new AgregadoInexistenteExcecao(
						PatrocinadorServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
			}
			return patrocinador;
		});

		when(repositorio.existePorCnpj(any(), any())).thenAnswer(chamada -> {
			Cnpj cnpj = chamada.getArgument(0);
			Optional<PatrocinadorIdentificador> ignorado = chamada.getArgument(1);
			return patrocinadores.values().stream().anyMatch(
					patrocinador -> patrocinador.getCnpj().equals(cnpj) && !patrocinador.getIdentificador().equals(ignorado));
		});

		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Patrocinador patrocinador = chamada.getArgument(0);
			var identificador = new PatrocinadorIdentificador(String.valueOf(proximoIdentificador++));
			var incluido = copiar(patrocinador, Optional.of(identificador), patrocinador.getCnpj(),
					patrocinador.getCota(), patrocinador.isAtivo());
			patrocinadores.put(identificador.toString(), incluido);
			return incluido;
		});

		doAnswer(chamada -> {
			Patrocinador patrocinador = chamada.getArgument(0);
			patrocinadores.put(patrocinador.getIdentificador().orElseThrow().toString(), patrocinador);
			return null;
		}).when(repositorio).alterar(any());

		doAnswer(chamada -> {
			patrocinadores.remove(chamada.getArgument(0).toString());
			return null;
		}).when(repositorio).excluir(any());
	}

	private static Patrocinador copiar(Patrocinador origem, Optional<PatrocinadorIdentificador> identificador,
			Cnpj cnpj, CotaPatrocinio cota, boolean ativo) {
		return new Patrocinador(identificador, origem.getRazaoSocial(), origem.getNomeFantasia(), cnpj, cota,
				origem.getSite(), ativo);
	}

	private void executar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}

	private Optional<Patrocinador> porNome(String nome) {
		return patrocinadores.values().stream().filter(patrocinador -> patrocinador.getNomeFantasia().equals(nome))
				.findFirst();
	}

	private Patrocinador existente(String nome) {
		return porNome(nome).orElseThrow();
	}

	private void cadastrar(String nome, String cnpj, String cota, boolean ativo) {
		var identificador = new PatrocinadorIdentificador(String.valueOf(proximoIdentificador++));
		patrocinadores.put(identificador.toString(), new Patrocinador(Optional.of(identificador), nome + " Ltda",
				nome, new Cnpj(cnpj), CotaPatrocinio.valueOf(cota), Optional.empty(), ativo));
	}

	private void incluir(String nome, String cnpj, String cota, String site, boolean ativo) {
		executar(() -> servico.incluir(new Patrocinador(Optional.empty(), nome + " Ltda", nome, new Cnpj(cnpj),
				CotaPatrocinio.valueOf(cota), Optional.of(site), ativo)));
	}

	private void alterar(String nome, Cnpj cnpj, CotaPatrocinio cota, boolean ativo) {
		var atual = existente(nome);
		executar(() -> servico.alterar(copiar(atual, atual.getIdentificador(), cnpj, cota, ativo)));
	}

	@Dado("que não existe nenhum patrocinador cadastrado")
	public void que_nao_existe_nenhum_patrocinador() {
		patrocinadores.clear();
	}

	@Dado("que estou autenticado como integrante da organização")
	public void que_sou_da_organizacao() {
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
	}

	@Dado("que estou autenticado como comprador sem acesso aos patrocinadores")
	public void que_sou_comprador() {
		when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(false);
	}

	@Dado("que existe o patrocinador {string} de CNPJ {string} na cota {string}")
	public void que_existe_o_patrocinador(String nome, String cnpj, String cota) {
		cadastrar(nome, cnpj, cota, true);
	}

	@Dado("que existe o patrocinador inativo {string} de CNPJ {string} na cota {string}")
	public void que_existe_o_patrocinador_inativo(String nome, String cnpj, String cota) {
		cadastrar(nome, cnpj, cota, false);
	}

	@Quando("eu incluo o patrocinador {string} de CNPJ {string} na cota {string} com o site {string}")
	public void eu_incluo_o_patrocinador(String nome, String cnpj, String cota, String site) {
		incluir(nome, cnpj, cota, site, true);
	}

	@Quando("eu incluo o patrocinador inativo {string} de CNPJ {string} na cota {string}")
	public void eu_incluo_o_patrocinador_inativo(String nome, String cnpj, String cota) {
		incluir(nome, cnpj, cota, "", false);
	}

	@Quando("eu consulto o patrocinador de CNPJ {string}")
	public void eu_consulto_o_patrocinador(String cnpj) {
		var identificador = patrocinadores.values().stream()
				.filter(patrocinador -> patrocinador.getCnpj().equals(new Cnpj(cnpj))).findFirst().orElseThrow()
				.getIdentificador().orElseThrow();
		executar(() -> servico.buscar(identificador));
	}

	@Quando("eu altero o CNPJ do patrocinador {string} para {string}")
	public void eu_altero_o_cnpj(String nome, String cnpj) {
		var atual = existente(nome);
		alterar(nome, new Cnpj(cnpj), atual.getCota(), atual.isAtivo());
	}

	@Quando("eu altero a cota do patrocinador {string} para {string}")
	public void eu_altero_a_cota(String nome, String cota) {
		var atual = existente(nome);
		alterar(nome, atual.getCnpj(), CotaPatrocinio.valueOf(cota), atual.isAtivo());
	}

	@Quando("eu desativo o patrocinador {string}")
	public void eu_desativo_o_patrocinador(String nome) {
		var atual = existente(nome);
		alterar(nome, atual.getCnpj(), atual.getCota(), false);
	}

	@Quando("eu reativo o patrocinador {string}")
	public void eu_reativo_o_patrocinador(String nome) {
		var atual = existente(nome);
		alterar(nome, atual.getCnpj(), atual.getCota(), true);
	}

	@Quando("eu excluo o patrocinador {string}")
	public void eu_excluo_o_patrocinador(String nome) {
		executar(() -> servico.excluir(existente(nome).getIdentificador().orElseThrow()));
	}

	@Entao("o patrocinador de CNPJ {string} passa a existir ativo")
	public void o_patrocinador_passa_a_existir_ativo(String cnpj) {
		assertNull(excecaoCapturada);
		assertTrue(patrocinadores.values().stream()
				.anyMatch(patrocinador -> patrocinador.getCnpj().equals(new Cnpj(cnpj)) && patrocinador.isAtivo()));
	}

	@Entao("o patrocinador {string} passa a ter a cota {string}")
	public void o_patrocinador_passa_a_ter_a_cota(String nome, String cota) {
		assertNull(excecaoCapturada);
		assertEquals(CotaPatrocinio.valueOf(cota), existente(nome).getCota());
	}

	@Entao("o patrocinador {string} fica inativo")
	public void o_patrocinador_fica_inativo(String nome) {
		assertNull(excecaoCapturada);
		assertFalse(existente(nome).isAtivo());
	}

	@Entao("o patrocinador {string} deixa de existir")
	public void o_patrocinador_deixa_de_existir(String nome) {
		assertNull(excecaoCapturada);
		assertTrue(porNome(nome).isEmpty());
	}

	@Entao("o cadastro do patrocinador é recusado por falta de autorização")
	public void recusado_por_autorizacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
	}

	@Entao("o patrocinador é recusado com a mensagem {string}")
	public void recusado_com_mensagem(String mensagem) {
		assertNotNull(excecaoCapturada);
		assertEquals(mensagem, excecaoCapturada.getMessage());
	}
}
