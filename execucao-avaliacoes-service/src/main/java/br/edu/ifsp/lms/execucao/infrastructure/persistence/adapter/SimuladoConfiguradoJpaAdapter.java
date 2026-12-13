package br.edu.ifsp.lms.execucao.infrastructure.persistence.adapter;

import br.edu.ifsp.lms.execucao.application.gateway.SimuladoConfiguradoGateway;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.SimuladoConfiguradoEntity;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.mapper.SimuladoConfiguradoPersistenceMapper;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.repository.SimuladoConfiguradoJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
public class SimuladoConfiguradoJpaAdapter implements SimuladoConfiguradoGateway {

    private final SimuladoConfiguradoJpaRepository repository;
    private final SimuladoConfiguradoPersistenceMapper mapper;

    public SimuladoConfiguradoJpaAdapter(
            SimuladoConfiguradoJpaRepository repository,
            SimuladoConfiguradoPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public SimuladoConfigurado salvar(SimuladoConfigurado simulado) {
        SimuladoConfiguradoEntity entity = repository.findById(simulado.getSimuladoId())
                .orElseGet(SimuladoConfiguradoEntity::new);
        mapper.copyToEntity(simulado, entity);
        SimuladoConfiguradoEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SimuladoConfigurado> buscarPorId(UUID simuladoId) {
        return repository.findById(simuladoId).map(mapper::toDomain);
    }
}
