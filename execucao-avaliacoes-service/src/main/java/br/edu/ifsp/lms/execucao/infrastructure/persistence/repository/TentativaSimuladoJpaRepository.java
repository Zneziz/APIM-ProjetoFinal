package br.edu.ifsp.lms.execucao.infrastructure.persistence.repository;

import br.edu.ifsp.lms.execucao.domain.model.StatusTentativa;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.TentativaSimuladoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TentativaSimuladoJpaRepository extends JpaRepository<TentativaSimuladoEntity, UUID> {

    boolean existsBySimuladoIdAndAlunoIdAndStatus(UUID simuladoId, UUID alunoId, StatusTentativa status);

    boolean existsBySimuladoIdAndStatus(UUID simuladoId, StatusTentativa status);

    List<TentativaSimuladoEntity> findByStatusAndPrazoLimiteBefore(StatusTentativa status, Instant agora);
}
