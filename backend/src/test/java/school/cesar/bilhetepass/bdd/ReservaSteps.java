package school.cesar.bilhetepass.bdd;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import school.cesar.bilhetepass.aplicacao.LiberarReservasExpiradas;
import school.cesar.bilhetepass.aplicacao.ReservarIngressos;
import school.cesar.bilhetepass.dominio.bilheteria.Lote;
import school.cesar.bilhetepass.dominio.bilheteria.LoteId;
import school.cesar.bilhetepass.dominio.comum.Dinheiro;
import school.cesar.bilhetepass.dominio.comum.Periodo;

import java.time.*;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

public class ReservaSteps {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RepositorioEmMemoria lotes = new RepositorioEmMemoria();
    private RelogioDeTeste relogio;
    private ReservarIngressos reservarIngressos;
    private LiberarReservasExpiradas liberarExpiradas;
    private ReservarIngressos.Resultado ultimoResultado;

    @Dado("que hoje é {string}")
    public void hojeE(String data) {
        LocalDate dia = LocalDate.parse(data, DATA);
        relogio = new RelogioDeTeste(dia.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant());
        reservarIngressos = new ReservarIngressos(lotes, relogio);
        liberarExpiradas = new LiberarReservasExpiradas(lotes, relogio);
    }

    @Dado("que o lote {string} custa {string} e tem {int} unidades, vigente de {string} a {string}")
    public void queOLoteCusta(String nome, String preco, int capacidade, String inicio, String fim) {
        lotes.salvar(new Lote(
                LoteId.novo(), nome,
                Dinheiro.de(preco.replace(".", "").replace(',', '.')),
                new Periodo(LocalDate.parse(inicio, DATA), LocalDate.parse(fim, DATA)),
                capacidade));
    }

    @Dado("que {string} reserva {int} unidades do lote {string}")
    @Quando("{string} reserva {int} unidades do lote {string}")
    public void reserva(String comprador, int quantidade, String lote) {
        ultimoResultado = reservarIngressos.executar(lote, comprador, quantidade);
    }

    @Quando("se passam {int} minutos")
    public void sePassamMinutos(int minutos) {
        relogio.avancar(Duration.ofMinutes(minutos));
    }

    @Quando("o sistema libera as reservas expiradas")
    public void liberaExpiradas() {
        liberarExpiradas.executar();
    }

    @Entao("a reserva é aceita")
    public void reservaAceita() {
        assertThat(ultimoResultado.aceita())
                .as("esperava reserva aceita, veio: %s", ultimoResultado.motivo())
                .isTrue();
    }

    @Entao("a reserva é recusada")
    public void reservaRecusada() {
        assertThat(ultimoResultado.recusada()).isTrue();
    }

    @Entao("o lote {string} fica com {int} unidades disponíveis")
    public void loteFicaCom(String nome, int esperado) {
        Lote lote = lotes.porNome(nome).orElseThrow();
        assertThat(lote.disponivel(relogio.instant())).isEqualTo(esperado);
    }
}
