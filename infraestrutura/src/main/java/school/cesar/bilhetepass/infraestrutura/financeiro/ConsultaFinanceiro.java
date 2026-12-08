package school.cesar.bilhetepass.infraestrutura.financeiro;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IEventoFinanceiroConsulta;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IGatewayRepasse;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.EquipeJpaId;
import school.cesar.bilhetepass.infraestrutura.atendimento.chamado.IEquipeRepositorioJpa;

// Consultas somente leitura às tabelas de eventos e vendas e o gateway de transferência simulado.
@Component
public record ConsultaFinanceiro(IEquipeRepositorioJpa equipe, JdbcTemplate jdbc)
		implements IEventoFinanceiroConsulta, IGatewayRepasse {
	@Override
	public boolean integraEquipe(String usuario, String evento) {
		return equipe.existsById(new EquipeJpaId(usuario, evento));
	}

	@Override
	public boolean integraAlgumaEquipe(String usuario) {
		return equipe.existsByUsuario(usuario);
	}

	@Override
	public Optional<LocalDateTime> termino(String evento) {
		return jdbc.query("select EVE_TERMINO from EVE_EVENTO where EVE_ID = ?",
				(rs, i) -> rs.getObject(1, Timestamp.class).toLocalDateTime(), evento).stream().findFirst();
	}

	@Override
	public Dinheiro arrecadacao(String evento) {
		var ingressos = jdbc.queryForObject("""
				select coalesce(sum(i.ING_PRECO), 0) from ING_INGRESSO i
				join PED_PEDIDO p on p.PED_ID = i.PED_ID
				where p.EVE_ID = ? and p.PED_SITUACAO = 'APROVADO'
				""", BigDecimal.class, evento);
		var descontos = jdbc.queryForObject(
				"select coalesce(sum(PED_DESCONTO), 0) from PED_PEDIDO where EVE_ID = ? and PED_SITUACAO = 'APROVADO'",
				BigDecimal.class, evento);
		return new Dinheiro(ingressos == null ? BigDecimal.ZERO : ingressos)
				.subtrairLimitadoAZero(new Dinheiro(descontos == null ? BigDecimal.ZERO : descontos));
	}

	@Override
	public List<EventoFinanceiro> eventosDaEquipe(String usuario) {
		List<String> ids = jdbc.query("select EVE_ID from EQU_EQUIPE where EQU_USUARIO = ? order by EVE_ID",
				(rs, i) -> rs.getString(1), usuario);
		return ids.stream().map(id -> jdbc.query("select EVE_NM, EVE_TERMINO from EVE_EVENTO where EVE_ID = ?",
				(rs, i) -> new EventoFinanceiro(id, rs.getString(1), rs.getObject(2, Timestamp.class).toLocalDateTime(),
						arrecadacao(id)),
				id)).flatMap(List::stream).toList();
	}

	@Override
	public String transferir(String chavePix, Dinheiro valor) {
		// Simulação: não há integração real com banco ou PIX.
		return "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
	}
}
