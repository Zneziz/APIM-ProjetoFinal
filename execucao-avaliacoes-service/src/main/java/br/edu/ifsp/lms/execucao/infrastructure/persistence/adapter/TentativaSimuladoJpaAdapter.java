package br.edu.ifsp.lms.execucao.infrastructure.persistence.adapter;

import br.edu.ifsp.lms.execucao.application.gateway.TentativaSimuladoGateway;
import br.edu.ifsp.lms.execucao.domain.model.StatusTentativa;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.TentativaSimuladoEntity;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.mapper.TentativaSimuladoPersistenceMapper;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.repository.TentativaSimuladoJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TentativaSimuladoJpaAdapter implements TentativaSimuladoGateway {

    private final TentativaSimuladoJpaRepository repository;
    private final TentativaSimuladoPersistenceMapper mapper;

    public TentativaSimuladoJpaAdapter(
            TentativaSimuladoJpaRepository repository,
            TentativaSimuladoPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public TentativaSimulado salvar(TentativaSimulado tentativa) {
        TentativaSimuladoEntity entity = repository.findById(tentativa.getId())
                .orElseGet(TentativaSimuladoEntity::new);
        mapper.copyToEntity(tentativa, entity);
        TentativaSimuladoEntity saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TentativaSimulado> buscarPorId(UUID tentativaId) {
        return repository.findById(tentativaId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeTentativaEmAndamento(UUID simuladoId, UUID alunoId) {
        return repository.existsBySimuladoIdAndAlunoIdAndStatus(
                simuladoId, alunoId, StatusTentativa.INICIADA);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeQualquerTentativaEmAndamento(UUID simuladoId) {
        return repository.existsBySimuladoIdAndStatus(simuladoId, StatusTentativa.INICIADA);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TentativaSimulado> buscarTentativasIniciadasComPrazoVencido(Instant agora) {
        return repository.findByStatusAndPrazoLimiteBefore(StatusTentativa.INICIADA, agora)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
