package br.edu.ifsp.lms.execucao.infrastructure.persistence.repository;

import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.SimuladoConfiguradoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SimuladoConfiguradoJpaRepository extends JpaRepository<SimuladoConfiguradoEntity, UUID> {
}
