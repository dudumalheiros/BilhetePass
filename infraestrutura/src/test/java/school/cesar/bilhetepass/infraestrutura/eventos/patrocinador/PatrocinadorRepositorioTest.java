package school.cesar.bilhetepass.infraestrutura.eventos.patrocinador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.patrocinador.PatrocinadorOrdenacao;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Cnpj;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.CotaPatrocinio;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;

@DataJpaTest
class PatrocinadorRepositorioTest {
	private static final Cnpj CERVEJARIA = new Cnpj("11222333000181");
	private static final Cnpj BANCO = new Cnpj("45678912000155");

	@Autowired
	private IPatrocinadorRepositorioJpa repositorioJpa;

	private PatrocinadorRepositorio repositorio;
	private PatrocinadorAplicacaoRepositorio repositorioAplicacao;

	@BeforeEach
	void configurar() {
		repositorio = new PatrocinadorRepositorio(repositorioJpa);
		repositorioAplicacao = new PatrocinadorAplicacaoRepositorio(repositorioJpa);
	}

	private static Patrocinador criar(String nome, Cnpj cnpj, CotaPatrocinio cota, Optional<String> site,
			boolean ativo) {
		return new Patrocinador(Optional.empty(), nome + " Ltda", nome, cnpj, cota, site, ativo);
	}

	private static PatrocinadorConsulta consultar(Optional<String> nome, Optional<CotaPatrocinio> cota,
			Optional<Boolean> ativo) {
		return new PatrocinadorConsulta(Optional.of(PatrocinadorOrdenacao.NOME_FANTASIA), Optional.empty(),
				Optional.empty(), Optional.empty(), nome, cota, ativo);
	}

	@Test
	void incluiGerandoIdentificadorEBusca() {
		var identificador = repositorio.incluir(criar("Cervejaria Recife", CERVEJARIA, CotaPatrocinio.OURO,
				Optional.of("https://cervejariarecife.com.br"), true)).getIdentificador().orElseThrow();

		var buscado = repositorio.buscarPorIdentificador(identificador);
		assertEquals("Cervejaria Recife Ltda", buscado.getRazaoSocial());
		assertEquals(CERVEJARIA, buscado.getCnpj());
		assertEquals(CotaPatrocinio.OURO, buscado.getCota());
		assertEquals("https://cervejariarecife.com.br", buscado.getSite().orElseThrow());
		assertTrue(buscado.isAtivo());
	}

	@Test
	void incluiSemSite() {
		var identificador = repositorio
				.incluir(criar("Banco do Mangue", BANCO, CotaPatrocinio.PRATA, Optional.empty(), true))
				.getIdentificador().orElseThrow();

		assertTrue(repositorio.buscarPorIdentificador(identificador).getSite().isEmpty());
		assertNull(repositorioJpa.findById(Long.valueOf(identificador.toString())).orElseThrow().getSite());
	}

	@Test
	void identificadorInexistenteOuInvalido() {
		for (var valor : new String[] { "999", "abc" }) {
			var identificador = new PatrocinadorIdentificador(valor);
			assertFalse(repositorio.existePorIdentificador(identificador));
			assertThrows(AgregadoInexistenteExcecao.class, () -> repositorio.buscarPorIdentificador(identificador));
		}
	}

	@Test
	void alteraEExclui() {
		var identificador = repositorio
				.incluir(criar("Banco do Mangue", BANCO, CotaPatrocinio.PRATA, Optional.empty(), true))
				.getIdentificador();
		repositorio.alterar(new Patrocinador(identificador, "Banco do Mangue Ltda", "Banco do Mangue", BANCO,
				CotaPatrocinio.OURO, Optional.empty(), false));

		var alterado = repositorio.buscarPorIdentificador(identificador.orElseThrow());
		assertEquals(CotaPatrocinio.OURO, alterado.getCota());
		assertFalse(alterado.isAtivo());

		repositorio.excluir(identificador.orElseThrow());
		assertFalse(repositorio.existePorIdentificador(identificador.orElseThrow()));
	}

	@Test
	void existePorCnpjIgnorandoOProprioPatrocinador() {
		var identificador = repositorio
				.incluir(criar("Cervejaria Recife", CERVEJARIA, CotaPatrocinio.OURO, Optional.empty(), true))
				.getIdentificador();

		assertTrue(repositorio.existePorCnpj(CERVEJARIA, Optional.empty()));
		assertFalse(repositorio.existePorCnpj(CERVEJARIA, identificador));
		assertFalse(repositorio.existePorCnpj(BANCO, Optional.empty()));
	}

	@Test
	void pesquisaFiltrandoPorNomeCotaESituacao() {
		repositorio.incluir(criar("Cervejaria Recife", CERVEJARIA, CotaPatrocinio.OURO, Optional.empty(), true));
		repositorio.incluir(criar("Banco do Mangue", BANCO, CotaPatrocinio.PRATA, Optional.empty(), false));

		var todos = repositorioAplicacao.pesquisar(consultar(Optional.empty(), Optional.empty(), Optional.empty()));
		assertEquals(2, todos.getTotal());
		assertEquals("Banco do Mangue", todos.getProjecoes().get(0).getNomeFantasia());

		var porCota = repositorioAplicacao
				.pesquisar(consultar(Optional.empty(), Optional.of(CotaPatrocinio.OURO), Optional.empty()));
		assertEquals(1, porCota.getTotal());
		assertEquals("11222333000181", porCota.getProjecoes().get(0).getCnpj());

		var ativos = repositorioAplicacao.pesquisar(consultar(Optional.of("ltda"), Optional.empty(), Optional.of(true)));
		assertEquals(1, ativos.getTotal());
		assertEquals("Cervejaria Recife", ativos.getProjecoes().get(0).getNomeFantasia());
	}
}
