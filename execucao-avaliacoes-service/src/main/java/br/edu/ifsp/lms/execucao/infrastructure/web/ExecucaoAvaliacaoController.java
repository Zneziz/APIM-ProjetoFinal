package br.edu.ifsp.lms.execucao.infrastructure.web;

import br.edu.ifsp.lms.execucao.api.*;
import br.edu.ifsp.lms.execucao.application.usecase.*;
import br.edu.ifsp.lms.execucao.infrastructure.web.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/execucao")
@Tag(name = "3. Execução de Avaliações")
public class ExecucaoAvaliacaoController {

    private final ExecucaoAvaliacaoPort execucaoPort;
    private final IniciarTentativaUseCase iniciarTentativaUseCase;
    private final SalvarRespostasUseCase salvarRespostasUseCase;
    private final SubmeterTentativaUseCase submeterTentativaUseCase;
    private final ConsultarTentativaUseCase consultarTentativaUseCase;
    private final ExpirarTentativasVencidasUseCase expirarTentativasVencidasUseCase;

    public ExecucaoAvaliacaoController(
            ExecucaoAvaliacaoPort execucaoPort,
            IniciarTentativaUseCase iniciarTentativaUseCase,
            SalvarRespostasUseCase salvarRespostasUseCase,
            SubmeterTentativaUseCase submeterTentativaUseCase,
            ConsultarTentativaUseCase consultarTentativaUseCase,
            ExpirarTentativasVencidasUseCase expirarTentativasVencidasUseCase
    ) {
        this.execucaoPort = execucaoPort;
        this.iniciarTentativaUseCase = iniciarTentativaUseCase;
        this.salvarRespostasUseCase = salvarRespostasUseCase;
        this.submeterTentativaUseCase = submeterTentativaUseCase;
        this.consultarTentativaUseCase = consultarTentativaUseCase;
        this.expirarTentativasVencidasUseCase = expirarTentativasVencidasUseCase;
    }

    @PostMapping("/simulados")
    @ResponseStatus(HttpStatus.CREATED)
    public SimuladoDisponibilizadoDto disponibilizarSimulado(@RequestBody DisponibilizarSimuladoCommand command) {
        return execucaoPort.disponibilizarSimulado(command);
    }

    @GetMapping("/simulados/{simuladoId}/tentativas-em-andamento")
    public StatusTentativasEmAndamentoResponse possuiTentativasEmAndamento(@PathVariable UUID simuladoId) {
        return new StatusTentativasEmAndamentoResponse(
                simuladoId,
                execucaoPort.possuiTentativasEmAndamento(simuladoId)
        );
    }

    @PostMapping("/simulados/{simuladoId}/tentativas")
    @ResponseStatus(HttpStatus.CREATED)
    public TentativaResponse iniciarTentativa(
            @PathVariable UUID simuladoId,
            @Valid @RequestBody IniciarTentativaRequest req
    ) {
        return TentativaResponse.fromDomain(iniciarTentativaUseCase.executar(simuladoId, req.alunoId()));
    }

    @PutMapping("/tentativas/{tentativaId}/respostas")
    public TentativaResponse salvarRespostas(
            @PathVariable UUID tentativaId,
            @Valid @RequestBody SalvarRespostasRequest req
    ) {
        return TentativaResponse.fromDomain(salvarRespostasUseCase.executar(tentativaId, req.respostas()));
    }

    @PostMapping("/tentativas/{tentativaId}/submeter")
    public TentativaResponse submeterTentativa(
            @PathVariable UUID tentativaId,
            @RequestBody(required = false) SubmeterTentativaRequest req
    ) {
        boolean confirmar = req != null && req.confirmarComQuestoesEmBranco();
        return TentativaResponse.fromDomain(submeterTentativaUseCase.executar(tentativaId, confirmar));
    }

    @GetMapping("/tentativas/{tentativaId}")
    public TentativaResponse consultarTentativa(@PathVariable UUID tentativaId) {
        return TentativaResponse.fromDomain(consultarTentativaUseCase.executar(tentativaId));
    }

    @GetMapping("/tentativas/{tentativaId}/para-correcao")
    public TentativaParaCorrecaoDto obterTentativaParaCorrecao(@PathVariable UUID tentativaId) {
        return execucaoPort.obterTentativaParaCorrecao(tentativaId);
    }

    @PostMapping("/tentativas/expirar")
    public ExpirarTentativasResponse expirarTentativasVencidas() {
        List<UUID> ids = expirarTentativasVencidasUseCase.executar();
        return new ExpirarTentativasResponse(ids.size(), ids);
    }
}
