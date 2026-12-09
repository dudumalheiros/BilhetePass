package school.cesar.bilhetepass.ui.backend.eventos.evento;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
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

/** Emissão de cortesia no evento E1 dos dados de demonstração, organizado por "a". */
@SpringBootTest
@Transactional
class CortesiaControladorTest {
	private static final String OFERTA = "/backend/eventos/evento/E1/oferta";

	@Autowired
	private WebApplicationContext contexto;

	private MockMvc mvc;

	@BeforeEach
	void configurar() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
	}

	private ResultActions enviar(String rota, String corpo) throws Exception {
		return mvc.perform(post(OFERTA + rota).with(httpBasic("a", "a")).with(csrf())
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	@Test
	void organizadorRecebeOsLoginsCadastradosMenosOProprio() throws Exception {
		mvc.perform(get(OFERTA + "/cortesias/titulares").with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$", hasItem("u"))).andExpect(jsonPath("$", not(hasItem("a"))))
				.andExpect(jsonPath("$", not(hasItem("fantasma"))));
	}

	@Test
	void participanteNaoListaOsLogins() throws Exception {
		mvc.perform(get(OFERTA + "/cortesias/titulares").with(httpBasic("u", "u"))).andExpect(status().isForbidden());
	}

	@Test
	void organizadorNaoEmiteCortesiaParaSiMesmo() throws Exception {
		enviar("/cortesias/cota", "{\"quantidade\":1}").andExpect(status().is2xxSuccessful());

		enviar("/cortesias/emitir", "{\"titular\":\"a\"}").andExpect(status().is(422))
				.andExpect(jsonPath("$.mensagem", containsString("si mesmo")));
		mvc.perform(get(OFERTA).with(httpBasic("a", "a"))).andExpect(jsonPath("$.cortesiasEmitidas").value(0));
	}

	@Test
	void loginInexistenteNaoConsomeCortesia() throws Exception {
		enviar("/cortesias/cota", "{\"quantidade\":1}").andExpect(status().is2xxSuccessful());

		enviar("/cortesias/emitir", "{\"titular\":\"fantasma\"}").andExpect(status().is(422))
				.andExpect(jsonPath("$.mensagem", containsString("Usuário titular inexistente: fantasma")));
		mvc.perform(get(OFERTA).with(httpBasic("a", "a"))).andExpect(jsonPath("$.cortesiasEmitidas").value(0));

		enviar("/cortesias/emitir", "{\"titular\":\"u\"}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(OFERTA).with(httpBasic("a", "a"))).andExpect(jsonPath("$.cortesiasEmitidas").value(1));
	}
}
