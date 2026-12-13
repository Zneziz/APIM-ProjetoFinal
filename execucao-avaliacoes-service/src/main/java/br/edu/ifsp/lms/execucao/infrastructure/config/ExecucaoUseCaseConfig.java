package br.edu.ifsp.lms.execucao.infrastructure.config;

import br.edu.ifsp.lms.execucao.application.gateway.RelogioGateway;
import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.application.usecase.ConsultarSimuladoUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.ConsultarTentativaUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.DisponibilizarSimuladoUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.ExpirarTentativasVencidasUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.IniciarTentativaUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.ObterTentativaParaCorrecaoUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.SalvarRespostasUseCase;
import br.edu.ifsp.lms.execucao.application.usecase.SubmeterTentativaUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ExecucaoUseCaseConfig {

    @Bean
    public RelogioGateway relogioGateway() {
        Clock clock = Clock.systemUTC();
        return clock::instant;
    }

    @Bean
    public DisponibilizarSimuladoUseCase disponibilizarSimuladoUseCase(
            SimuladoConfiguradoGateway simuladoGateway
    ) {
        return new DisponibilizarSimuladoUseCase(simuladoGateway);
    }

    @Bean
    public IniciarTentativaUseCase iniciarTentativaUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        return new IniciarTentativaUseCase(simuladoGateway, tentativaGateway, relogioGateway);
    }

    @Bean
    public SalvarRespostasUseCase salvarRespostasUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        return new SalvarRespostasUseCase(simuladoGateway, tentativaGateway, relogioGateway);
    }

    @Bean
    public SubmeterTentativaUseCase submeterTentativaUseCase(
            SimuladoConfiguradoGateway simuladoGateway,
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        return new SubmeterTentativaUseCase(simuladoGateway, tentativaGateway, relogioGateway);
    }

    @Bean
    public ConsultarTentativaUseCase consultarTentativaUseCase(
            TentativaSimuladoGateway tentativaGateway
    ) {
        return new ConsultarTentativaUseCase(tentativaGateway);
    }

    @Bean
    public ExpirarTentativasVencidasUseCase expirarTentativasVencidasUseCase(
            TentativaSimuladoGateway tentativaGateway,
            RelogioGateway relogioGateway
    ) {
        return new ExpirarTentativasVencidasUseCase(tentativaGateway, relogioGateway);
    }

    @Bean
    public ObterTentativaParaCorrecaoUseCase obterTentativaParaCorrecaoUseCase(
            TentativaSimuladoGateway tentativaGateway
    ) {
        return new ObterTentativaParaCorrecaoUseCase(tentativaGateway);
    }
}
