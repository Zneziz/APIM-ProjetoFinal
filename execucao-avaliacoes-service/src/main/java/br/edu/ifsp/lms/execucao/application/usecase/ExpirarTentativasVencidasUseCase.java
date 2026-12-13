package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.application.gateway.RelogioGateway;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ExpirarTentativasVencidasUseCase {

    private final TentativaSimuladoGateway tentativaGateway;
    private final RelogioGateway relogioGateway;

    public ExpirarTentativasVencidasUseCase(
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
        this.relogioGateway = Objects.requireNonNull(relogioGateway);
    }

    public List<UUID> executar() {
        Instant agora = relogioGateway.agora();
        List<TentativaSimulado> vencidas = tentativaGateway.buscarTentativasIniciadasComPrazoVencido(agora);
        List<UUID> expiradasIds = new ArrayList<>();

        for (TentativaSimulado tentativa : vencidas) {
            if (tentativa.expirarSePrazoVencido(agora)) {
                tentativaGateway.salvar(tentativa);
                expiradasIds.add(tentativa.getId());
            }
        }
        return expiradasIds;
    }
}
