package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import school.cesar.bilhetepass.aplicacao.comunidade.publicacao.PublicacaoConsulta;

@DataJpaTest
class PublicacaoAplicacaoRepositorioTest {
	@Autowired IPublicacaoRepositorioJpa dados;
	@Autowired JdbcTemplate sql;

	@Test
	void pesquisaRespeitaEscopoEVisibilidade() {
		for (String id : java.util.List.of("E1", "E2")) {
			sql.update("insert into EVE_EVENTO (EVE_ID,EVE_NM,EVE_DESCRICAO,LOC_ID,EVE_CATEGORIA,EVE_CLASSIFICACAO_ETARIA,EVE_INICIO,EVE_TERMINO,EVE_SITUACAO) values (?,?,'Evento','L1','SHOW','LIVRE',current_timestamp,current_timestamp,'PUBLICADO')", id, id);
		}
		sql.update("insert into EQU_EQUIPE (EQU_USUARIO,EVE_ID) values ('equipe','E1')");
		
		var repo = new PublicacaoAplicacaoRepositorio(dados);
		var consulta = new PublicacaoConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
		for (int i = 1; i <= 4; i++) {
			sql.update("insert into PUB_PUBLICACAO (PUB_ID,EVE_ID,PUB_AUTOR,PUB_TIPO,PUB_TEXTO,PUB_NOTA,PUB_AUTOR_AVALIACAO,PUB_OFICIAL,PUB_PRESENCA_REVERTIDA) values (?,?,?,'AVALIACAO','Texto',?,?,false,?)", i, i == 4 ? "E2" : "E1", "u"+i, i, "u"+i, i == 3);
		}
		sql.update("update EVE_EVENTO set EVE_SITUACAO='RASCUNHO' where EVE_ID='E2'");
		decidir(0,"OCULTAR");
		decidir(1,"MANTER");
		assertEquals(1, repo.pesquisar(consulta).getTotal());
		assertEquals(2.0, repo.media("E1").orElseThrow());
		decidir(2,"RESTAURAR");
		assertEquals(2, repo.pesquisar(consulta).getTotal());
		assertEquals(1.5, repo.media("E1").orElseThrow());
		assertTrue(repo.media("E2").isEmpty());
		sql.update("insert into PUB_PUBLICACAO (PUB_ID,EVE_ID,PUB_AUTOR,PUB_TIPO,PUB_TEXTO,PUB_OFICIAL,PUB_PRESENCA_REVERTIDA) values (5,'E1','ana','PERGUNTA','Qual o horário?',false,false)");
		assertEquals(3, repo.pesquisar(consulta).getTotal());
		dados.apagarPergunta(5L);
		assertEquals(2, repo.pesquisar(consulta).getTotal());
	}

	private void decidir(int indice, String acao) {
		sql.update("insert into MOD_DECISAO_MODERACAO (PUB_ID,MOD_IX,DEN_ID,MOD_ACAO,MOD_RESPONSAVEL,MOD_MOTIVO,MOD_DECIDIDA_EM) values (1,?,1,?,'equipe','motivo',current_timestamp)", indice, acao);
	}
}
