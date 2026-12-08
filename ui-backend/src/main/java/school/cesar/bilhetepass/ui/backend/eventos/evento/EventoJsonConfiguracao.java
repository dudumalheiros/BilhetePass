package school.cesar.bilhetepass.ui.backend.eventos.evento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.annotation.JsonCreator;

import school.cesar.bilhetepass.dominio.Dinheiro;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.ClassificacaoEtaria;
import school.cesar.bilhetepass.dominio.eventos.evento.Cupom;
import school.cesar.bilhetepass.dominio.eventos.evento.CupomCodigo;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Lote;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.Periodo;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.TipoDesconto;
import school.cesar.bilhetepass.dominio.eventos.evento.TipoIngresso;

@Configuration
public class EventoJsonConfiguracao {
	@Bean
	JsonMapperBuilderCustomizer eventoJsonPersonalizacao() {
		return construtor -> construtor.addMixIn(Evento.class, EventoMixin.class)
				.addMixIn(Lote.class, LoteMixin.class)
				.addMixIn(Cupom.class, CupomMixin.class);
	}

	abstract static class EventoMixin {
		@JsonCreator
		static Evento reconstituir(EventoIdentificador identificador, String nome, String descricao,
				CategoriaEvento categoria, ClassificacaoEtaria classificacaoEtaria, LocalIdentificador local,
				LocalDateTime inicio, LocalDateTime termino, Optional<SituacaoEvento> situacao,
				Optional<List<Lote>> lotes, Optional<List<Cupom>> cupons, List<TipoIngresso> tipos, int cotaCortesias,
				int cortesiasEmitidas) {
			throw new UnsupportedOperationException();
		}
	}

	abstract static class LoteMixin {
		@JsonCreator
		LoteMixin(LoteIdentificador identificador, String nome, int quantidade, Dinheiro preco, Periodo vigencia,
				String codigoTipo, boolean encerrado) {
		}
	}

	abstract static class CupomMixin {
		@JsonCreator
		CupomMixin(CupomCodigo codigo, TipoDesconto tipoDesconto, Optional<Dinheiro> valorDesconto,
				Optional<BigDecimal> percentualDesconto, int limiteDeUsos, Optional<Integer> usos, Periodo vigencia,
				boolean ativo) {
		}
	}
}
