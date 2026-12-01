package school.cesar.bilhetepass.infra.persistencia;

import school.cesar.bilhetepass.dominio.bilheteria.*;
import school.cesar.bilhetepass.dominio.comum.Dinheiro;
import school.cesar.bilhetepass.dominio.comum.Periodo;

import java.util.ArrayList;
import java.util.List;

final class LoteMapper {
    private LoteMapper() {}

    static Lote paraDominio(LoteJpa fonte) {
        List<Reserva> reservas = new ArrayList<>();
        for (ReservaJpa r : fonte.reservas) {
            reservas.add(Reserva.reconstituir(
                    r.id, new LoteId(fonte.id), r.comprador, r.quantidade,
                    new Dinheiro(r.precoUnitario), r.expiraEm, r.liberada));
        }
        return Lote.reconstituir(
                new LoteId(fonte.id), fonte.nome, new Dinheiro(fonte.preco),
                new Periodo(fonte.vigenciaInicio, fonte.vigenciaFim),
                fonte.capacidade, fonte.confirmados, reservas);
    }

    static LoteJpa paraJpa(Lote lote, LoteJpa existente) {
        LoteJpa alvo = existente != null ? existente : new LoteJpa();
        alvo.id = lote.id().valor();
        alvo.nome = lote.nome();
        alvo.preco = lote.preco().valor();
        alvo.vigenciaInicio = lote.vigencia().inicio();
        alvo.vigenciaFim = lote.vigencia().fim();
        alvo.capacidade = lote.capacidade();
        alvo.confirmados = lote.confirmados();

        alvo.reservas.clear();
        for (Reserva r : lote.reservas()) {
            ReservaJpa rj = new ReservaJpa();
            rj.id = r.id();
            rj.lote = alvo;
            rj.comprador = r.comprador();
            rj.quantidade = r.quantidade();
            rj.precoUnitario = r.total().valor()
                    .divide(java.math.BigDecimal.valueOf(r.quantidade()), 2, java.math.RoundingMode.HALF_UP);
            rj.expiraEm = r.expiraEm();
            rj.liberada = r.liberada();
            alvo.reservas.add(rj);
        }
        return alvo;
    }
}
