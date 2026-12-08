package school.cesar.bilhetepass.dominio.eventos.programacaodoevento;

import java.time.LocalDateTime;
import java.util.*;
import org.apache.commons.lang3.Validate;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public record GradeProgramacao(List<String> palcos, List<Apresentacao> apresentacoes) implements IObjetoValor {
    public GradeProgramacao {
        palcos = palcos.stream().map(p -> Validate.notBlank(p).strip()).toList();
        var locais = new HashSet<>(palcos);
        Validate.isTrue(locais.size() == palcos.size(), "Palco repetido");
        apresentacoes = apresentacoes.stream().sorted(Comparator.comparing(Apresentacao::inicio)
                .thenComparing(Apresentacao::codigo)).toList();
        var codigos = new HashSet<String>();
        var terminoPorPalco = new HashMap<String,LocalDateTime>();
        for (var a : apresentacoes) {
            Validate.isTrue(locais.contains(a.palco()), "Palco inexistente: %s", a.palco());
            Validate.isTrue(codigos.add(a.codigo()), "Código de atração repetido: %s", a.codigo());
            if (!a.cancelada()) {
                var terminoAnterior = terminoPorPalco.put(a.palco(), a.fim());
                Validate.isTrue(terminoAnterior == null || !a.inicio().isBefore(terminoAnterior),
                        "Conflito de horários no palco %s", a.palco());
            }
        }
    }

    public void validarHorario(LocalDateTime inicio, LocalDateTime termino) {
        for (var a : apresentacoes) {
            Validate.isTrue(!a.inicio().isBefore(inicio) && !a.fim().isAfter(termino),
                    "Atração fora do intervalo do evento: %s", a.nome());
        }
    }
}
