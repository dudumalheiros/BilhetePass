package school.cesar.bilhetepass.ui.backend.eventos.programacaodoevento;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Testa a API da programação com o evento E1 dos dados de demonstração
 * (15/03/2027, das 20h às 2h, organizado por "a"). Cada teste é desfeito ao
 * final para não afetar os demais.
 */
@SpringBootTest
@Transactional
class ProgramacaoDoEventoControladorTest {
	private static final String PROGRAMACAO = "/backend/eventos/programacao-do-evento/";
	private static final String E1 = PROGRAMACAO + "E1";
	private static final String PUBLICADA = E1 + "/publicada";

	private static final String SOL = atracao("SOL", "Sol", "Azul", "20:00", "21:00", false);
	private static final String LUA = atracao("LUA", "Lua", "Verde", "22:00", "23:00", false);
	private static final String SOL_MAIOR = atracao("SOL", "Sol Maior", "Verde", "23:00", "23:59", false);

	@Autowired
	private WebApplicationContext contexto;

	private MockMvc mvc;

	@BeforeEach
	void configurar() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
	}

	private static String atracao(String codigo, String nome, String palco, String inicio, String fim,
			boolean cancelada) {
		return """
				{"codigo":"%s","nome":"%s","palco":"%s","inicio":"2027-03-15T%s:00","fim":"2027-03-15T%s:00","cancelada":%s}"""
				.formatted(codigo, nome, palco, inicio, fim, cancelada);
	}

	private static String grade(String... atracoes) {
		return "{\"palcos\":[\"Azul\",\"Verde\"],\"apresentacoes\":[" + String.join(",", atracoes) + "]}";
	}

	private ResultActions enviar(String usuario, String rota, String corpo) throws Exception {
		return mvc.perform(post(rota).with(httpBasic(usuario, usuario)).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private void salvar(String corpo) throws Exception {
		enviar("a", E1 + "/salvar", corpo).andExpect(status().is2xxSuccessful());
	}

	private void publicar() throws Exception {
		enviar("a", E1 + "/publicar", "{}").andExpect(status().is2xxSuccessful());
	}

	@Test
	void participanteNaoVeORascunhoAntesDaPrimeiraPublicacao() throws Exception {
		mvc.perform(get(PUBLICADA)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));

		salvar(grade(SOL, LUA));

		mvc.perform(get(PUBLICADA)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
		mvc.perform(get(PUBLICADA).with(httpBasic("u", "u"))).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void participanteRecebeSomenteAVersaoPublicadaEmOrdemCronologica() throws Exception {
		salvar(grade(LUA, SOL));
		publicar();

		mvc.perform(get(PUBLICADA).with(httpBasic("u", "u"))).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].nome").value("Sol"))
				.andExpect(jsonPath("$[0].palco").value("Azul"))
				.andExpect(jsonPath("$[0].inicio", startsWith("2027-03-15T20:00")))
				.andExpect(jsonPath("$[1].nome").value("Lua"));

		salvar(grade(LUA, SOL_MAIOR));

		mvc.perform(get(PUBLICADA)).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].nome").value("Sol")).andExpect(jsonPath("$[0].palco").value("Azul"));
		mvc.perform(get(E1 + "/rascunho").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.apresentacoes[1].nome").value("Sol Maior"));

		publicar();

		mvc.perform(get(PUBLICADA)).andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].nome").value("Lua")).andExpect(jsonPath("$[1].nome").value("Sol Maior"))
				.andExpect(jsonPath("$[1].codigo").value("SOL"));
	}

	@Test
	void cancelamentoMantemAAtracaoVisivelELiberaOHorario() throws Exception {
		salvar(grade(SOL, LUA));
		publicar();
		var cancelada = atracao("SOL", "Sol", "Azul", "20:00", "21:00", true);
		var estrela = atracao("ESTRELA", "Estrela", "Azul", "20:00", "21:00", false);

		salvar(grade(cancelada, estrela, LUA));
		publicar();

		mvc.perform(get(PUBLICADA)).andExpect(jsonPath("$", hasSize(3)))
				.andExpect(jsonPath("$[0].nome").value("Estrela")).andExpect(jsonPath("$[0].cancelada").value(false))
				.andExpect(jsonPath("$[1].nome").value("Sol")).andExpect(jsonPath("$[1].cancelada").value(true));
	}

	@Test
	void participanteNaoAbreNemAlteraORascunho() throws Exception {
		mvc.perform(get(E1 + "/rascunho").with(httpBasic("u", "u"))).andExpect(status().isForbidden());
		enviar("u", E1 + "/salvar", grade(SOL)).andExpect(status().isForbidden());
		enviar("u", E1 + "/publicar", "{}").andExpect(status().isForbidden());
	}

	@Test
	void outroOrganizadorNaoAbreNemAlteraORascunho() throws Exception {
		salvar(grade(SOL));

		mvc.perform(get(E1 + "/rascunho").with(user("o"))).andExpect(status().isForbidden());
		mvc.perform(post(E1 + "/salvar").with(user("o")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(grade(LUA))).andExpect(status().isForbidden());
		mvc.perform(post(E1 + "/publicar").with(user("o")).with(csrf())).andExpect(status().isForbidden());
		mvc.perform(get(PUBLICADA)).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void visitanteNaoAutenticadoNaoAbreORascunho() throws Exception {
		mvc.perform(get(E1 + "/rascunho")).andExpect(status().isUnauthorized());
	}

	@Test
	void eventoInexistente() throws Exception {
		mvc.perform(get(PROGRAMACAO + "INEXISTENTE/publicada")).andExpect(status().isNotFound());
		enviar("a", PROGRAMACAO + "INEXISTENTE/salvar", grade(SOL)).andExpect(status().isNotFound());
	}

	@Test
	void conflitoDeHorarioNoMesmoPalcoERecusado() throws Exception {
		var sobreposta = atracao("NOVA", "Nova", "Azul", "20:30", "21:30", false);

		enviar("a", E1 + "/salvar", grade(SOL, sobreposta)).andExpect(status().is(422))
				.andExpect(jsonPath("$.mensagem", containsString("Conflito de horários no palco Azul")));
	}

	@Test
	void atracaoForaDoIntervaloDoEventoERecusada() throws Exception {
		var cedo = atracao("CEDO", "Cedo", "Azul", "18:00", "19:00", false);

		enviar("a", E1 + "/salvar", grade(cedo)).andExpect(status().is(422))
				.andExpect(jsonPath("$.mensagem", containsString("fora do intervalo")));
	}

	@Test
	void publicacaoUsaOHorarioAtualDoEventoReagendado() throws Exception {
		salvar(grade(SOL, LUA));
		enviar("a", "/backend/eventos/evento/E1/reagendar",
				"{\"novoInicio\":\"2027-03-15T21:00:00\",\"novoTermino\":\"2027-03-16T02:00:00\"}")
				.andExpect(status().is2xxSuccessful());

		enviar("a", E1 + "/publicar", "{}").andExpect(status().is(422))
				.andExpect(jsonPath("$.mensagem", containsString("Sol")));
		mvc.perform(get(PUBLICADA)).andExpect(jsonPath("$", hasSize(0)));
	}
}
