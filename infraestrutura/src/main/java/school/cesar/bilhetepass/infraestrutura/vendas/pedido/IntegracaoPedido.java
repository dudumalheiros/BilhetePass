package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Component;
import school.cesar.bilhetepass.dominio.vendas.pedido.Pedido;
import school.cesar.bilhetepass.dominio.vendas.pedido.spi.IContatoUsuarioConsulta;
import school.cesar.bilhetepass.infraestrutura.comunidade.publicacao.IPublicacaoRepositorioJpa;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.EventoJpa;
import school.cesar.bilhetepass.infraestrutura.eventos.evento.MovimentacaoOferta;

@Component
public record IntegracaoPedido(EntityManager banco, MovimentacaoOferta oferta, IPublicacaoRepositorioJpa publicacoes,
		IContatoUsuarioConsulta contatos, Clock relogio) {
	void validarReserva(Pedido pedido) {
		var evento = banco.find(EventoJpa.class, pedido.getEvento().toString(), LockModeType.PESSIMISTIC_WRITE);
		if (evento == null) throw new IllegalStateException("Evento inexistente");
		var id = new school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador(evento.getIdentificador());
		if (oferta.vagasDisponiveis(id) < pedido.getIngressos().size()) throw new IllegalStateException("Evento sem vagas");
		var quantidades = new HashMap<String, Integer>();
		pedido.getIngressos().forEach(i -> quantidades.merge(i.getLote().toString(), 1, Integer::sum));
		for (var selecao : quantidades.entrySet()) {
			var lote = evento.getLotes().stream().filter(l -> l.getIdentificador().equals(selecao.getKey()))
					.findFirst().orElseThrow();
			var loteId = new school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador(selecao.getKey());
			if (lote.isEncerrado() || lote.getQuantidade() - oferta.contarComprometidas(loteId) < selecao.getValue())
				throw new IllegalStateException("Lote indisponível");
		}
	}

	void registrarAlteracao(Pedido anterior, Pedido atualizado) {
		var evento = anterior.getEvento().toString();
		if (!anterior.getCupom().equals(atualizado.getCupom()) && atualizado.getCupom().isPresent()) {
			banco.find(EventoJpa.class, evento, LockModeType.PESSIMISTIC_WRITE);
			var alterados = banco.createNativeQuery("""
					update CUP_CUPOM set CUP_USOS=CUP_USOS+1 where EVE_ID=:evento and CUP_CD=:codigo
					and CUP_ATIVO=true and CUP_USOS<CUP_LIMITE_USOS and CUP_VIGENCIA_INICIO<=:agora and CUP_VIGENCIA_FIM>:agora
					""").setParameter("evento", evento).setParameter("codigo", atualizado.getCupom().orElseThrow().toString())
					.setParameter("agora", LocalDateTime.now(relogio)).executeUpdate();
			if (alterados != 1) throw new IllegalStateException("Campanha indisponível");
		}
		for (int i = 0; i < atualizado.getIngressos().size(); i++) {
			var ingresso = atualizado.getIngressos().get(i);
			var antes = anterior.getIngressos().get(i).getCheckins();
			for (var registro : ingresso.getCheckins()) {
				if (registro.getRevertidoEm().isPresent() && antes.stream().anyMatch(c ->
						c.getRegistradoEm().equals(registro.getRegistradoEm()) && c.getRevertidoEm().isEmpty())) {
					var email = ingresso.getTitular().orElseThrow().getContato().toString();
					for (var autor : publicacoes.avaliadoresAtivos(evento)) {
						if (contatos.buscarEmail(autor).filter(e -> email.equalsIgnoreCase(e.toString())).isPresent())
							publicacoes.retirarPorReversao(evento, autor);
					}
				}
			}
		}
	}
}
