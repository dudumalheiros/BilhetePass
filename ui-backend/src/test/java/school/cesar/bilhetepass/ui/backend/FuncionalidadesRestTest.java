package school.cesar.bilhetepass.ui.backend;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
class FuncionalidadesRestTest {
	private static final String OFERTA = "/backend/eventos/evento/E1/oferta";
	private static final String AUTORIZACAO = "/backend/atendimento/autorizacao-de-categoria-especial";
	private static final String PUBLICACAO = "/backend/comunidade/publicacao";
	private static final String DENUNCIA = "/backend/comunidade/denuncia";
	@Autowired WebApplicationContext contexto;
	@Autowired ObjectMapper json;
	MockMvc mvc;

	@BeforeEach
	void configurar() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
	}

	ResultActions enviar(String usuario, String rota, String corpo) throws Exception {
		var token = mvc.perform(get("/backend/autenticacao").with(httpBasic(usuario, usuario)))
				.andExpect(status().isOk()).andReturn().getResponse().getCookie("XSRF-TOKEN");
		assertNotNull(token);
		return mvc.perform(post(rota).with(httpBasic(usuario, usuario)).cookie(token)
				.header("X-XSRF-TOKEN", token.getValue()).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	String id(ResultActions resultado) throws Exception {
		var resposta = resultado.andExpect(status().is2xxSuccessful()).andReturn().getResponse();
		return json.readValue(resposta.getContentAsByteArray(), String.class);
	}

	@Test
	void ofertaUsaOrganizadorDoEvento() throws Exception {
		mvc.perform(get(OFERTA).with(httpBasic("u", "u"))).andExpect(status().isForbidden());
		enviar("a", OFERTA + "/tipos/cadastrar", "{\"codigo\":\"VIP\",\"nome\":\"Camarote\"}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(OFERTA).with(httpBasic("a", "a"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.tipos[?(@.codigo == 'VIP')]").isNotEmpty());
		enviar("a", OFERTA + "/cortesias/cota", "{\"quantidade\":1}").andExpect(status().is2xxSuccessful());
		enviar("a", OFERTA + "/cortesias/emitir", "{\"titular\":\"u\"}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(OFERTA).with(httpBasic("a", "a"))).andExpect(jsonPath("$.cortesiasEmitidas").value(1));
	}

	@Test
	void lotesECampanhasAceitamOsRecursosDoOrganizador() throws Exception {
		var vigencia = "{\"inicio\":\"2026-11-01T00:00:00\",\"fim\":\"2027-01-01T00:00:00\"}";
		var oferta = "/backend/eventos/evento/E2/oferta";
		var lote = "{\"codigoTipo\":\"GERAL\",\"identificador\":\"L2B\",\"nome\":\"Pista\",\"quantidade\":0,"
				+ "\"preco\":{\"valor\":15},\"vigencia\":" + vigencia + "}";
		enviar("a", oferta + "/lotes/cadastrar", lote).andExpect(status().is2xxSuccessful());
		enviar("a", oferta + "/lotes/redistribuir", "{\"origem\":\"L2A\",\"destino\":\"L2B\",\"quantidade\":1}").andExpect(status().is2xxSuccessful());
		enviar("a", oferta + "/lotes/L2B/encerrar", "{}").andExpect(status().is2xxSuccessful());
		var campanha = "{\"codigo\":\"SHOW10\",\"tipoDesconto\":\"PERCENTUAL\",\"percentualDesconto\":10,"
				+ "\"limiteDeUsos\":3,\"vigencia\":" + vigencia + "}";
		enviar("a", oferta + "/campanhas/cadastrar", campanha).andExpect(status().is2xxSuccessful());
		enviar("a", oferta + "/campanhas/SHOW10/desativar", "{}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(oferta).with(httpBasic("a","a"))).andExpect(jsonPath("$.cupons[0].ativo").value(false));
	}

	@Test
	@org.springframework.transaction.annotation.Transactional
	void compradorSolicitaEEquipeDecide(@Autowired org.springframework.jdbc.core.JdbcTemplate sql) throws Exception {
		var termino = java.time.LocalDate.now().plusDays(30).atTime(20, 0);
		sql.update("update EVE_EVENTO set EVE_TERMINO=? where EVE_ID='E1'", termino);

		mvc.perform(get(AUTORIZACAO + "/pesquisa")).andExpect(status().isUnauthorized());
		var id = id(enviar("u", AUTORIZACAO + "/solicitar", "{\"evento\":\"E1\",\"categoria\":\"Meia-entrada\",\"comprovante\":\"doc-1\"}"));
		enviar("u", AUTORIZACAO + "/" + id + "/recusar", "{\"motivo\":\"teste\"}").andExpect(status().isForbidden());
		enviar("u", AUTORIZACAO + "/solicitar", "{\"evento\":\"inexistente\",\"categoria\":\"Meia-entrada\",\"comprovante\":\"doc\"}")
				.andExpect(status().isNotFound());
		enviar("a", AUTORIZACAO + "/" + id + "/aprovar", "{}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(AUTORIZACAO + "/" + id + "/alteracao").with(httpBasic("u","u")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.agregado.decisao.responsavel").value("a"))
				.andExpect(jsonPath("$.agregado.decisao.vigencia.vencimento").value(termino.atZone(java.time.ZoneId.systemDefault()).toInstant().toString()));
	}

	@Test
	void titularComCheckinPodeAvaliarERevisarANota(@Autowired org.springframework.jdbc.core.JdbcTemplate sql) throws Exception {
		sql.update("update ING_INGRESSO set ING_TITULAR_EMAIL='u@exemplo.com', ING_SITUACAO='UTILIZADO' where ING_ID=1");
		sql.update("insert into CHK_CHECKIN (ING_ID,CHK_IX,CHK_REGISTRADO_EM,CHK_OPERADOR) values (1,0,current_timestamp,'a')");
		var evento = PUBLICACAO + "/evento/E1";
		var avaliacao = id(enviar("u", evento + "/avaliar", "{\"nota\":4,\"comentario\":\"Bom\"}"));
		enviar("u", evento + "/avaliar", "{\"nota\":2,\"comentario\":\"Segunda\"}").andExpect(status().isConflict());
		mvc.perform(get(evento + "/media")).andExpect(jsonPath("$.media").value(4.0));
		enviar("u", PUBLICACAO + "/" + avaliacao + "/revisar-avaliacao", "{\"nota\":5,\"comentario\":\"Ótimo\"}").andExpect(status().is2xxSuccessful());
		mvc.perform(get(evento + "/media")).andExpect(jsonPath("$.media").value(5.0));
		enviar("a", "/backend/vendas/pedido/checkin/reverter", "{\"codigo\":\"VAL-0001\",\"confirmado\":true}")
				.andExpect(status().is2xxSuccessful());
		mvc.perform(get(evento + "/media")).andExpect(jsonPath("$.media").doesNotExist());
		mvc.perform(get(evento + "/minha-avaliacao").with(httpBasic("u","u"))).andExpect(status().isOk())
				.andExpect(jsonPath("$.nota").value(5)).andExpect(jsonPath("$.visivel").value(false));
		mvc.perform(get(evento + "/minha-avaliacao")).andExpect(status().isUnauthorized());
	}

	@Test
	void comunidadeAceitaSomenteEventosDisponiveis() throws Exception {
		mvc.perform(get(PUBLICACAO + "/eventos")).andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.identificador == 'E1')].nome").isNotEmpty());
		mvc.perform(get(PUBLICACAO + "/pesquisa?evento=inexistente")).andExpect(status().isNotFound());
		enviar("u", PUBLICACAO + "/evento/inexistente/comentar", "{\"texto\":\"Teste\"}")
				.andExpect(status().isNotFound());
	}

	@Test
	void paginaPublicaRespeitaModeracao() throws Exception {
		var pesquisa = PUBLICACAO + "/pesquisa?evento=E1";
		mvc.perform(get(pesquisa)).andExpect(status().isOk());
		mvc.perform(get(PUBLICACAO + "/evento/E1/media")).andExpect(status().isOk());
		var post = id(enviar("u", PUBLICACAO + "/evento/E1/comentar", "{\"texto\":\"Música ao vivo\"}"));
		enviar("u", PUBLICACAO + "/evento/E1/avaliar", "{\"nota\":5,\"comentario\":\"show\"}").andExpect(status().isConflict());
		var denuncia = id(enviar("u", DENUNCIA + "/denunciar", "{\"publicacao\":\"" + post + "\",\"motivo\":\"Revisar\"}"));
		var decidir = DENUNCIA + "/" + denuncia + "/decidir";
		enviar("a", decidir, "{\"acao\":\"OCULTAR\",\"motivo\":\"Revisado\"}").andExpect(status().is2xxSuccessful());
		assertFalse(mvc.perform(get(pesquisa)).andReturn().getResponse().getContentAsString().contains("ao vivo"));
		mvc.perform(get(DENUNCIA + "/" + denuncia + "/historico").with(httpBasic("a","a")))
				.andExpect(status().isOk()).andExpect(jsonPath("$.historico[0].acao").value("OCULTAR"));
		enviar("a", decidir, "{\"acao\":\"RESTAURAR\",\"motivo\":\"Reanálise\"}").andExpect(status().is2xxSuccessful());
		assertTrue(mvc.perform(get(pesquisa)).andReturn().getResponse().getContentAsString().contains("ao vivo"));
	}
}
