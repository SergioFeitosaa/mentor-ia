# MentorIA — Requisitos

| | |
|---|---|
| **Versão** | 1.0 |
| **Data** | 30 de novembro de 2026 |
| **Autor** | Sérgio Feitosa |
| **Referência** | `docs/project-charter.md` (escopo, métricas e cronograma) |
| **Status** | Aprovado (v1) |

## 1. Visão geral

MentorIA é um tutor de estudos com IA **single-user** (v1): o desenvolvedor usa a própria
máquina e seus próprios materiais. Tudo deriva do charter — requisitos entregam o
**o quê**; o **porquê** mora lá.

Materiais aceitos na v1: **PDF, Markdown (.md) e TXT**. Adicionar materiais:
**upload via API REST** (`POST /api/materials`, `multipart/form-data`); a indexação
dispara automaticamente após o upload — sem pasta supervisionada no MVP.

## 2. Requisitos Funcionais (RF)

### 2.1 Materiais
- **RF01** — Registrar materiais de estudo (nome, tipo, data de adição, status de indexação).
- **RF02** — Upload de arquivos PDF, Markdown e TXT via API REST (`POST /api/materials`,
  `multipart/form-data`); indexação disparada após o recebimento do arquivo.
- **RF03** — Listar materiais cadastrados com status (pendente, indexando, pronto, erro).
- **RF04** — Remover um material e todos os seus trechos indexados.
- **RF05** — Reindexar um material sob demanda (ex.: após atualização do arquivo).

### 2.2 Indexação e RAG
- **RF06** — Dividir cada material em trechos (*chunks*) preservando metadados de origem
  (arquivo, página/posição aproximada).
- **RF07** — Gerar embeddings de cada trecho via provedor de IA configurado.
- **RF08** — Buscar os trechos mais relevantes para uma pergunta por similaridade semântica.
- **RF09** — Responder perguntas com base exclusivamente nos trechos recuperados,
  **sempre exibindo as fontes** (arquivo + posição) usadas na resposta.
- **RF10** — Quando nenhum trecho relevante for encontrado, informar explicitamente que
  não há material suficiente — nunca inventar resposta.

### 2.3 Flashcards e Quiz
- **RF11** — Gerar flashcards (pergunta/resposta) a partir de um material selecionado.
- **RF12** — Listar flashcards gerados, com ação de marcar como "aprendido" ou "revisar".
- **RF13** — Gerar quiz de múltipla escolha a partir de um material selecionado.
- **RF14** — Corrigir o quiz, exibindo a alternativa correta, uma explicação e a fonte.

### 2.4 Modo socrático
- **RF15** — Ativar modo socrático para um tema/material: o tutor conduz por perguntas,
  sem entregar a resposta direta.
- **RF16** — Avaliar as respostas do estudante e conduzir a reflexão por novas perguntas,
  revelando a conclusão apenas quando o raciocínio estiver maduro ou o estudante pedir.

### 2.5 Provedor de IA
- **RF17** — Centralizar o acesso a modelos de IA atrás da interface `AiProvider`.
- **RF18** — Provedor *Stub* para desenvolvimento e testes sem IA real (determinístico).
- **RF19** — Provedor *Ollama* local: chat (`llama3.2:3b`) e embeddings (`nomic-embed-text`).
- **RF20** — Trocar o provedor exclusivamente por configuração (`application.yaml`/env),
  sem alteração de código de negócio.

### 2.6 Feedback e métricas
- **RF21** — Registrar feedback do estudante sobre uma resposta (👍/👎 + comentário opcional).
- **RF22** — Expor métricas mínimas de uso via Actuator (Micrometer) em
  `/actuator/metrics`: contador de perguntas feitas e de feedbacks recebidos.

### 2.7 Saúde do sistema
- **RF23** — Expor `/actuator/health` com status do aplicativo (já implementado na Sprint 1).

## 3. Requisitos Não Funcionais (RNF)

- **RNF01** — 100% das respostas RAG devem exibir a fonte utilizada (métrica 2 do charter).
- **RNF02** — Resposta média local < 10 s com `llama3.2:3b` (métrica 3; ajustar após medição).
- **RNF03** — Honestidade de IA: o tutor nunca apresenta conteúdo inexistente como se fosse
  dos materiais; quando não souber, diz que não sabe.
- **RNF04** — Custo zero de operação: tudo open source/local; sem serviços externos pagos.
- **RNF05** — Portabilidade: rodar em Windows (alvo principal) e Linux; Docker futuro (Sprint 7).
- **RNF06** — Segurança básica a partir da Sprint 6 (Robustez): exposição mínima de portas e
  endpoints do Actuator; sem dados sensíveis no repositório.
- **RNF07** — Qualidade: testes automatizados nos serviços de maiores regras
  (chunking, busca/citação, `AiProvider` stub); CI na Sprint 7.
- **RNF08** — Manutenibilidade: arquitetura em camadas (controller → service → repository);
  decisões relevantes registradas em `docs/adr/`.
- **RNF09** — Usabilidade/onboarding: clone → `./mvnw spring-boot:run` → saúde em 5 minutos,
  guiado pelo README.
- **RNF10** — Dados locais: materiais e índices ficam na máquina do usuário; a pasta de
  materiais não é versionada (entrada no `.gitignore`).
- **RNF11** — Determinismo de IA: temperatura baixa (≤ 0.3) nas chamadas de avaliação/quiz;
  estruturar prompts de resposta com instrução explícita de citação.

## 4. Regras de negócio (RN)

- **RN01** — Toda resposta no modo RAG carrega a citação dos trechos usados.
- **RN02** — Sem material relevante recuperado, a resposta é "não há material suficiente" — nunca invenção.
- **RN03** — Apenas um provedor de IA ativo por vez, definido por configuração.
- **RN04** — Flashcards e quizzes derivam **exclusivamente** dos materiais indexados do usuário.
- **RN05** — O feedback (RF21) é sempre opcional para o estudante.
- **RN06** — Isolamento de dados: materiais e índices são do usuário e da máquina; na
  evolução pós-MVP (multiusuário), dados serão isolados por usuário.
- **RN07** — Toda alteração de escopo a estes RFs exige atualização deste documento + charter
  afetado, no mesmo PR.

## 5. Fora de escopo

Ver `docs/project-charter.md` §5. Resumindo: sem SaaS/multiusuário, login/OAuth, deploy
público, trilhas curadas, microserviços, K8s/Kafka, SPA completo, Spring Security e
Spring AI (reavaliação por ADR), Flyway (entra com PostgreSQL/Sprint 7).

## 6. Rastreabilidade — RF × Sprint

| Sprint | Requisitos entregues |
|--------|----------------------|
| 1 — Fundação | RF23 |
| 2 — IA plugável | RF17, RF18, RF19, RF20 |
| 3 — RAG | RF01–RF10, RF21 |
| 4 — Estudo ativo | RF11–RF14 |
| 5 — Modo socrático | RF15, RF16 |
| 6 — Robustez | RNF06 + tratamento de erros/validações |
| 7 — Qualidade e entrega | RF22, RNF07, RNF05 (parcial) |
| 8 — Portfólio | Vitrine (métrica 5 do charter) |

## 7. Glossário

- **RAG** — *Retrieval-Augmented Generation*: a resposta é gerada a partir de trechos
  recuperados da base do usuário, não do conhecimento geral do modelo.
- **Chunk** — trecho de texto derivado de um material, unidade de indexação e recuperação.
- **Embedding** — representação vetorial do significado de um trecho, usada na busca por similaridade.
- **AiProvider** — abstração interna que isola o restante do sistema dos provedores de IA.
- **Citação** — referência obrigatória ao arquivo e à posição do trecho usado na resposta.
