package br.edu.ifsp.lms.execucao.application.usecase;

import br.edu.ifsp.lms.execucao.api.RespostaRegistradaDto;
import br.edu.ifsp.lms.execucao.api.TentativaParaCorrecaoDto;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaNaoEncontradaException;
import br.edu.ifsp.lms.execucao.domain.exception.TentativaNaoFinalizadaException;
import br.edu.ifsp.lms.execucao.domain.model.StatusTentativa;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ObterTentativaParaCorrecaoUseCase {

    private final TentativaSimuladoGateway tentativaGateway;

    public ObterTentativaParaCorrecaoUseCase(TentativaSimuladoGateway tentativaGateway) {
        this.tentativaGateway = Objects.requireNonNull(tentativaGateway);
    }

    public TentativaParaCorrecaoDto executar(UUID tentativaId) {
        TentativaSimulado tentativa = tentativaGateway.buscarPorId(tentativaId)
                .orElseThrow(() -> new TentativaNaoEncontradaException(tentativaId));

        if (tentativa.getStatus() == StatusTentativa.INICIADA) {
            throw new TentativaNaoFinalizadaException();
        }

        List<RespostaRegistradaDto> respostas = tentativa.getRespostas().values().stream()
                .map(r -> new RespostaRegistradaDto(r.getQuestaoId(), r.getAlternativaId()))
                .toList();

        return new TentativaParaCorrecaoDto(
                tentativa.getId(),
                tentativa.getSimuladoId(),
                tentativa.getAlunoId(),
                tentativa.getStatus().name(),
                tentativa.getIniciadaEm(),
                tentativa.getSubmetidaEm(),
                tentativa.isConfirmadaComQuestoesEmBranco(),
                respostas
        );
    }
}
