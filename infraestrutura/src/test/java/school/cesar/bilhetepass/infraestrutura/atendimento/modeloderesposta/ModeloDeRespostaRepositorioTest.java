package school.cesar.bilhetepass.infraestrutura.atendimento.modeloderesposta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.modeloderesposta.ModeloDeRespostaOrdenacao;
import school.cesar.bilhetepass.dominio.atendimento.chamado.TipoChamado;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;

@DataJpaTest
class ModeloDeRespostaRepositorioTest {
	@Autowired
	private IModeloDeRespostaRepositorioJpa repositorioJpa;

	private ModeloDeRespostaRepositorio repositorio;
	private ModeloDeRespostaAplicacaoRepositorio repositorioAplicacao;

	@BeforeEach
	void configurar() {
		repositorio = new ModeloDeRespostaRepositorio(repositorioJpa);
		repositorioAplicacao = new ModeloDeRespostaAplicacaoRepositorio(repositorioJpa);
	}

	private static ModeloDeResposta criar(String titulo, TipoChamado tipo, boolean ativo) {
		return new ModeloDeResposta(Optional.empty(), titulo, tipo, "Texto de " + titulo, ativo);
	}

	private static ModeloDeRespostaConsulta consultar(Optional<String> titulo, Optional<TipoChamado> tipo,
			Optional<Boolean> ativo) {
		return new ModeloDeRespostaConsulta(Optional.of(ModeloDeRespostaOrdenacao.TITULO), Optional.empty(),
				Optional.empty(), Optional.empty(), titulo, tipo, ativo);
	}

	@Test
	void incluiGerandoIdentificadorEBusca() {
		var identificador = repositorio.incluir(criar("Prazo de reembolso", TipoChamado.REEMBOLSO, true))
				.getIdentificador().orElseThrow();

		var buscado = repositorio.buscarPorIdentificador(identificador);
		assertEquals("Prazo de reembolso", buscado.getTitulo());
		assertEquals(TipoChamado.REEMBOLSO, buscado.getTipo());
		assertEquals("Texto de Prazo de reembolso", buscado.getTexto());
		assertTrue(buscado.isAtivo());
	}

	@Test
	void identificadorInexistenteOuInvalido() {
		for (var valor : new String[] { "999", "abc" }) {
			var identificador = new ModeloDeRespostaIdentificador(valor);
			assertFalse(repositorio.existePorIdentificador(identificador));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(identificador));
		}
	}

	@Test
	void alteraEExclui() {
		var identificador = repositorio.incluir(criar("Horário", TipoChamado.DUVIDA, true)).getIdentificador();
		repositorio.alterar(new ModeloDeResposta(identificador, "Horário", TipoChamado.DUVIDA, "Novo texto", false));

		var alterado = repositorio.buscarPorIdentificador(identificador.orElseThrow());
		assertEquals("Novo texto", alterado.getTexto());
		assertFalse(alterado.isAtivo());

		repositorio.excluir(identificador.orElseThrow());
		assertFalse(repositorio.existePorIdentificador(identificador.orElseThrow()));
	}

	@Test
	void existePorTituloSemDistinguirMaiusculas() {
		repositorio.incluir(criar("Horário dos portões", TipoChamado.DUVIDA, true));

		assertTrue(repositorio.existePorTitulo("HORÁRIO DOS PORTÕES", Optional.empty()));
		assertFalse(repositorio.existePorTitulo("Prazo de reembolso", Optional.empty()));
	}

	@Test
	void existePorTituloIgnorandoOProprioModelo() {
		var identificador = repositorio.incluir(criar("Horário dos portões", TipoChamado.DUVIDA, true))
				.getIdentificador();

		assertFalse(repositorio.existePorTitulo("Horário dos portões", identificador));
	}

	@Test
	void pesquisaFiltrandoPorTrechoTipoESituacao() {
		repositorio.incluir(criar("Horário dos portões", TipoChamado.DUVIDA, true));
		repositorio.incluir(criar("Prazo de reembolso", TipoChamado.REEMBOLSO, true));
		repositorio.incluir(criar("Reembolso negado", TipoChamado.REEMBOLSO, false));

		assertEquals(3, repositorioAplicacao.pesquisar(consultar(Optional.empty(), Optional.empty(), Optional.empty()))
				.getTotal());

		var porTipo = repositorioAplicacao
				.pesquisar(consultar(Optional.empty(), Optional.of(TipoChamado.REEMBOLSO), Optional.of(true)));
		assertEquals(1, porTipo.getTotal());
		assertEquals("Prazo de reembolso", porTipo.getProjecoes().get(0).getTitulo());

		var porTrecho = repositorioAplicacao
				.pesquisar(consultar(Optional.of("portões"), Optional.empty(), Optional.empty()));
		assertEquals(1, porTrecho.getTotal());
		assertEquals("Horário dos portões", porTrecho.getProjecoes().get(0).getTitulo());
	}
}
