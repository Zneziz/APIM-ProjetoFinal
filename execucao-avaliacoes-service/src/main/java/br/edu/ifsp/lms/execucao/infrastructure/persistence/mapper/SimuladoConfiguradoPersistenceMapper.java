package br.edu.ifsp.lms.execucao.infrastructure.persistence.mapper;

import br.edu.ifsp.lms.execucao.domain.model.AlternativaSimulado;
import br.edu.ifsp.lms.execucao.domain.model.QuestaoSimulado;
import br.edu.ifsp.lms.execucao.domain.model.SimuladoConfigurado;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.AlternativaSimuladoEntity;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.QuestaoSimuladoEntity;
import br.edu.ifsp.lms.execucao.infrastructure.persistence.entity.SimuladoConfiguradoEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class SimuladoConfiguradoPersistenceMapper {

    public void copyToEntity(SimuladoConfigurado domain, SimuladoConfiguradoEntity entity) {
        entity.setSimuladoId(domain.getSimuladoId());
        entity.setDisciplinaId(domain.getDisciplinaId());
        entity.setTitulo(domain.getTitulo());
        entity.setJanelaInicio(domain.getJanelaInicio());
        entity.setJanelaFim(domain.getJanelaFim());

        entity.getQuestoes().clear();
        List<QuestaoSimulado> questoes = domain.getQuestoes();
        for (int i = 0; i < questoes.size(); i++) {
            QuestaoSimulado q = questoes.get(i);
            QuestaoSimuladoEntity qEntity = new QuestaoSimuladoEntity();
            qEntity.setId(UUID.randomUUID());
            qEntity.setQuestaoId(q.getQuestaoId());
            qEntity.setEnunciado(q.getEnunciado());
            qEntity.setOrdem(i);
            qEntity.setSimulado(entity);

            List<AlternativaSimulado> alternativas = q.getAlternativas();
            for (int j = 0; j < alternativas.size(); j++) {
                AlternativaSimulado alt = alternativas.get(j);
                AlternativaSimuladoEntity altEntity = new AlternativaSimuladoEntity();
                altEntity.setId(UUID.randomUUID());
                altEntity.setAlternativaId(alt.getAlternativaId());
                altEntity.setTexto(alt.getTexto());
                altEntity.setOrdem(j);
                altEntity.setQuestao(qEntity);
                qEntity.getAlternativas().add(altEntity);
            }
            entity.getQuestoes().add(qEntity);
        }
    }

    public SimuladoConfigurado toDomain(SimuladoConfiguradoEntity entity) {
        List<QuestaoSimulado> questoes = entity.getQuestoes().stream()
                .map(q -> new QuestaoSimulado(
                        q.getQuestaoId(),
                        q.getEnunciado(),
                        q.getAlternativas().stream()
                                .map(a -> new AlternativaSimulado(a.getAlternativaId(), a.getTexto()))
                                .toList()
                ))
                .toList();

        return new SimuladoConfigurado(
                entity.getSimuladoId(),
                entity.getDisciplinaId(),
                entity.getTitulo(),
                entity.getJanelaInicio(),
                entity.getJanelaFim(),
                questoes
        );
    }
}
