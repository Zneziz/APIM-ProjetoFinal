package br.edu.ifsp.lms.execucao.infrastructure.persistence.mapper;

import br.edu.ifsp.lms.execucao.domain.model.RespostaAluno;
import br.edu.ifsp.lms.execucao.domain.model.TentativaSimulado;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.RespostaTentativaEntity;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.TentativaSimuladoEntity;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class TentativaSimuladoPersistenceMapper {

    public void copyToEntity(TentativaSimulado domain, TentativaSimuladoEntity entity) {
        entity.setId(domain.getId());
        entity.setSimuladoId(domain.getSimuladoId());
        entity.setAlunoId(domain.getAlunoId());
        entity.setStatus(domain.getStatus());
        entity.setIniciadaEm(domain.getIniciadaEm());
        entity.setPrazoLimite(domain.getPrazoLimite());
        entity.setSubmetidaEm(domain.getSubmetidaEm());
        entity.setConfirmadaComQuestoesEmBranco(domain.isConfirmadaComQuestoesEmBranco());

        entity.getRespostas().clear();
        for (RespostaAluno resposta : domain.getRespostas().values()) {
            RespostaTentativaEntity rEntity = new RespostaTentativaEntity();
            rEntity.setId(UUID.randomUUID());
            rEntity.setQuestaoId(resposta.getQuestaoId());
            rEntity.setAlternativaId(resposta.getAlternativaId());
            rEntity.setRespondidaEm(resposta.getRespondidaEm());
            rEntity.setTentativa(entity);
            entity.getRespostas().add(rEntity);
        }
    }

    public TentativaSimulado toDomain(TentativaSimuladoEntity entity) {
        Map<UUID, RespostaAluno> respostas = new LinkedHashMap<>();
        for (RespostaTentativaEntity rEntity : entity.getRespostas()) {
            respostas.put(
                    rEntity.getQuestaoId(),
                    new RespostaAluno(
                            rEntity.getQuestaoId(),
                            rEntity.getAlternativaId(),
                            rEntity.getRespondidaEm()
                    )
            );
        }

        return TentativaSimulado.reconstruir(
                entity.getId(),
                entity.getSimuladoId(),
                entity.getAlunoId(),
                entity.getStatus(),
                entity.getIniciadaEm(),
                entity.getPrazoLimite(),
                entity.getSubmetidaEm(),
                entity.isConfirmadaComQuestoesEmBranco(),
                respostas
        );
    }
}
