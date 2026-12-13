# Projeto LMS — Cursos de Ciências Exatas (APIs e Microsserviços)

Implementação da **Fase 5 (Extração de Microsserviço)** do **Sistema de Gestão de Aprendizagem (LMS) para Ciências Exatas** em **Java 17 + Spring Boot 3.4.3 + Maven + PostgreSQL**, evoluído a partir do **Monólito Modular** (tag `monolito-modular`) para uma arquitetura distribuída com o microsserviço **`execucao-avaliacoes-service`** integrado via **Spring `RestClient` + Camada Anticorrupção (ACL)**.

---

## Estrutura do Repositório

```text
projeto-lms-curso-exatas/
├── monolito/                            # Monólito Modular (:8080) — integra via RestClient + ACL
│   ├── src/main/java/br/edu/ifsp/lms/
│   │   ├── config/                      # OpenAPI e GlobalExceptionHandler
│   │   ├── gestaoacademica/             # Gestão Acadêmica e Identidade (Dummy + Port)
│   │   ├── curadoria/                   # Autoria e Curadoria (Publicação/Gabarito real + Dummy)
│   │   ├── execucao/
│   │   │   ├── api/                     # Contrato público ExecucaoAvaliacaoPort + DTOs internos
│   │   │   └── infrastructure/client/   # ExecucaoAvaliacaoHttpClient (RestClient) + ExecucaoAclMapper (ACL)
│   │   ├── correcao/                    # Correção e Recomendação (Correção real + Dummy)
│   │   └── analytics/                   # Analytics e Telemetria (Dummy)
│   ├── Dockerfile
│   └── pom.xml
├── execucao-avaliacoes-service/         # Microsserviço Extraído (:8081) — Clean Architecture
│   ├── src/main/java/br/edu/ifsp/lms/
│   │   ├── config/                      # OpenAPI e GlobalExceptionHandler
│   │   └── execucao/                    # api, domain, application e infrastructure (JPA/Web)
│   ├── Dockerfile
│   └── pom.xml
├── docs/
│   ├── GUIA_EQUIPE.md                   # Divisão de trabalho e mapa da extração
│   └── BASE_TDD.md                      # Base técnica, diagramas Mermaid e contratos
└── docker-compose.yml                   # 4 containers: postgres-monolito, postgres-execucao, execucao-service e monolito
```

> **Histórico Git:** a tag **`monolito-modular`** preserva o estado da Fase 4 (antes da extração) e a branch **`projeto-final`** contém a arquitetura distribuída da Fase 5.

---

## Como Subir os Dois Projetos

### Opção 1 — Subir tudo via Docker Compose (Recomendado)

```bash
docker compose up --build -d
```

Serviços expostos:
- **Monólito Modular:** `http://localhost:8080` | Swagger UI: `http://localhost:8080/swagger-ui.html`
- **Microsserviço Execução de Avaliações:** `http://localhost:8081` | Swagger UI: `http://localhost:8081/swagger-ui.html`
- **PostgreSQL do Monólito (`lms_monolito`):** `localhost:5432`
- **PostgreSQL da Execução (`lms_execucao`):** `localhost:5433`

### Opção 2 — Rodar os projetos localmente via Maven (com os bancos do Compose)

```bash
# 1. Subir apenas os dois bancos PostgreSQL isolados
docker compose up -d postgres-monolito postgres-execucao

# 2. Subir o microsserviço de execução (porta 8081)
mvn -f execucao-avaliacoes-service/pom.xml spring-boot:run

# 3. Em outro terminal, subir o monólito apontando para o microsserviço (porta 8080)
EXECUCAO_SERVICE_URL=http://localhost:8081 mvn -f monolito/pom.xml spring-boot:run
```

---

## Rodar Testes Automatizados e Verificação JaCoCo (sem banco externo)

```bash
mvn -f execucao-avaliacoes-service/pom.xml clean verify
mvn -f monolito/pom.xml clean verify
```

Resultados verificados na Fase 5:
- **`execucao-avaliacoes-service`:** **9 testes passando** (`0` falhas), cobertura JaCoCo de **89,53%** (`248/277` linhas) em `execucao.domain` + `execucao.application` + validação da Regra de Dependência (`CleanArchitectureRuleTest`).
- **`monolito`:** **14 testes passando** (`0` falhas), cobertura JaCoCo de **86,62%** (`259/299` linhas) em `curadoria.service`, `correcao.service` e `execucao.infrastructure.client` (incluindo testes HTTP/ACL com `MockRestServiceServer` e verificação de fronteiras em `ModuleBoundaryArchitectureTest`).

---

## Fluxo Distribuído Ponta a Ponta (`curl`)

> Note que as etapas de **Curadoria** e **Correção** rodam no **Monólito (`:8080`)**, que chama automaticamente o **Microsserviço de Execução (`:8081`)** via HTTP (`RestClient` + ACL), enquanto a realização da prova pelo aluno ocorre diretamente no **Microsserviço (`:8081`)**.

```bash
# 1. [MONÓLITO :8080 -> HTTP POST :8081] Publicar simulado via Curadoria
#    (Persiste gabarito no postgres-monolito e propaga simulado sem gabarito ao execucao-avaliacoes-service)
curl -X POST http://localhost:8080/api/curadoria/simulados \
  -H "Content-Type: application/json" \
  -d '{
    "disciplinaId": "44444444-4444-4444-4444-444444444401",
    "titulo": "Simulado Derivadas e Integrais",
    "notaMaxima": 10.00,
    "notaCorte": 6.00,
    "questoes": [
      {
        "enunciado": "Qual a derivada de x^2?",
        "peso": 5.00,
        "tags": ["Derivadas"],
        "alternativas": [
          { "texto": "2x", "correta": true },
          { "texto": "x", "correta": false }
        ]
      },
      {
        "enunciado": "Qual a integral de 2x dx?",
        "peso": 5.00,
        "tags": ["Integrais"],
        "alternativas": [
          { "texto": "x^2 + C", "correta": true },
          { "texto": "2", "correta": false }
        ]
      }
    ]
  }'

# 2. [MICROSSERVIÇO :8081] Iniciar tentativa do aluno (substitua SIMULADO_ID)
curl -X POST http://localhost:8081/api/execucao/simulados/SIMULADO_ID/tentativas \
  -H "Content-Type: application/json" \
  -d '{ "alunoId": "55555555-5555-5555-5555-555555555501" }'

# 3. [MICROSSERVIÇO :8081] Salvar resposta de uma questão (substitua TENTATIVA_ID, QUESTAO_1_ID e ALT_CORRETA_1_ID)
curl -X PUT http://localhost:8081/api/execucao/tentativas/TENTATIVA_ID/respostas \
  -H "Content-Type: application/json" \
  -d '{ "respostas": { "QUESTAO_1_ID": "ALT_CORRETA_1_ID" } }'

# 4. [MICROSSERVIÇO :8081] Submeter sem confirmar questões em branco (retorna HTTP 422 com contagem)
curl -X POST http://localhost:8081/api/execucao/tentativas/TENTATIVA_ID/submeter \
  -H "Content-Type: application/json" \
  -d '{ "confirmarComQuestoesEmBranco": false }'

# 5. [MICROSSERVIÇO :8081] Submeter confirmando questões em branco (retorna HTTP 200 SUBMETIDA)
curl -X POST http://localhost:8081/api/execucao/tentativas/TENTATIVA_ID/submeter \
  -H "Content-Type: application/json" \
  -d '{ "confirmarComQuestoesEmBranco": true }'

# 6. [MONÓLITO :8080 -> HTTP GET :8081] Corrigir tentativa via Correção
#    (Busca tentativa submetida no execucao-avaliacoes-service via RestClient/ACL, cruza com gabarito local e retorna nota/feedback)
curl -X POST http://localhost:8080/api/correcao/tentativas/TENTATIVA_ID/corrigir
```

---

## Simulação de Falha — Acoplamento Síncrono (Fase 6)

Para reproduzir o cenário de indisponibilidade do microsserviço:

```bash
# Derrubar apenas o microsserviço de execução
docker compose stop execucao-avaliacoes-service

# Disparar correção no monólito (retorna HTTP 503 SERVICO_EXECUCAO_INDISPONIVEL)
curl -i -w "\nTempo total: %{time_total}s\n" \
  -X POST http://localhost:8080/api/correcao/tentativas/TENTATIVA_ID/corrigir

# Religar o microsserviço após o teste
docker compose start execucao-avaliacoes-service
```

---

## Status da Construção

- [x] **Fase 4 (tag `monolito-modular`):** Monólito Modular com 5 Bounded Contexts, Clean Architecture em `execucao`, fronteiras testadas e JaCoCo > 70%
- [x] **Fase 5 (branch `projeto-final`):** Microsserviço `execucao-avaliacoes-service` extraído (:8081) com banco PostgreSQL dedicado (:5433), refatoração do monólito (:8080) com `RestClient` + ACL e fluxo distribuído validado ponta a ponta
