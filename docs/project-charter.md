# MentorIA — Project Charter

| | |
|---|---|
| **Versão** | 1.0 |
| **Data** | 28 de novembro de 2026 |
| **Autor** | Sérgio Feitosa |
| **Status** | Aprovado para execução — MVP em andamento (Sprint 1 concluída) |

## 1. Problema

Estudar Spring Boot e IA aplicada exige navegar por dezenas de abas, artigos e anotações
esparsas. Não existe um tutor que responda sobre os **próprios materiais** do estudante
citando a fonte usada — respostas genéricas de chatbots não são rastreáveis e incentivam
confiança cega.

## 2. Objetivo

Construir o **MentorIA**: um tutor de estudos com IA que responde perguntas a partir dos
materiais do próprio usuário (RAG), sempre **citando a fonte**, e gera flashcards, quizzes
e modo socrático — desenvolvido como projeto de portfólio profissional, em público,
com processo de time de verdade (issues, PRs, commits convencionais, revisão).

## 3. Público-alvo

- **v1 (MVP):** o próprio autor (desenvolvimento cão-de-guarda / dogfooding), estudando
  Spring Boot e IA aplicada com seus próprios materiais, na própria máquina.
- **Visão pós-MVP:** qualquer pessoa — **self-hosted open source**: clona o repositório,
  roda na própria máquina com Ollama e estuda com os próprios materiais. Fase pós-portfólio,
  sem mudança de arquitetura.

## 4. Escopo — o que está DENTRO

- Ingestão e indexação de materiais de estudo (PDF/MD/txt)
- Perguntas e respostas com **RAG e citação obrigatória da fonte**
- Geração de flashcards e quizzes a partir do material
- Modo socrático (tutor pergunta, não responde de mão beijada)
- Abstração `AiProvider` (Stub para dev · Ollama local · OpenAI futuramente)
- Persistência: H2 (dev) · PostgreSQL (prod, futuramente)
- Testes automatizados, métricas de uso, Docker, CI/CD
- Documentação completa em `docs/`, 15 issues rastreadas, README final, vídeo demo e post de apresentação

## 5. Escopo — o que está FORA (de propósito)

- SaaS multiusuário, cadastro, login/OAuth, deploy público para terceiros, cobrança
- Trilhas de conteúdo curadas (pós-MVP, com curadoria de fontes abertas)
- Microserviços, Kafka, Kubernetes
- Frontend completo (SPA) — foco é a API e a IA; interface mínima a decidir
- Spring Security — avaliação na **Sprint 6 (Robustez)**, com caso de uso de proteção real (rede/API exposta); segurança não é dependência, é modelo de ameaça
- Spring AI — reavaliação via **ADR** após a Sprint 3 (RAG funcionando): manter `AiProvider` manual vs. adotar Spring AI
- Frontend completo (SPA) — foco é a API e a IA; interface mínima a decidir
- Flyway — entra **junto com PostgreSQL/produção** (primeira migration estável, na Sprint 7)

## 6. Métricas de sucesso

| # | Métrica | Meta | Como mesurar |
|---|---------|------|--------------|
| 1 | Acurácia de citação | ≥ 80% (16/20) | Amostra manual de 20 perguntas sobre Spring Boot |
| 2 | Rastreabilidade | 100% | Toda resposta RAG exibe a fonte usada |
| 3 | Tempo de resposta local | < 10 s (média) | Cronômetros no console com `llama3.2:3b` (ajustar após medição real) |
| 4 | Processo | 8 sprints entregues | 100% das entregas via issue → branch → PR → `Closes #N` |
| 5 | Vitrine | Publicada | Vídeo demo curto + README final + post de apresentação |

## 7. Premissas e restrições

- Java 21 (Azul Zulu) · Spring Boot 4.1.3 · Maven · Windows 11 · 12 GB de RAM
- IA local: `llama3.2:3b` (chat) e `nomic-embed-text` (embeddings) via Ollama
- Orçamento financeiro: **R$ 0** — ferramentas open source e local
- Ritmo livre de aprendizado (sem data-alvo rígida); entusiasmo não substitui entrega
- Desenvolvedor júnior em formação: qualidade de aprendizado > velocidade

## 8. Riscos e mitigação

| Risco | Impacto | Mitigação |
|-------|---------|-----------|
| Qualidade do modelo 3B insuficiente | Respostas fracas frustram o estudo | Prompt engineering; amostra de 20 perguntas como gate objetivo; troca de modelo sem reescrever código (`AiProvider`) |
| Escopo inflar ("só mais uma coisa") | Projeto empaca na metade | Este charter + `fora do escopo` explícito + PRs pequenos |
| Repositório dentro do OneDrive | Corrupção/locks de arquivos git | Já identificado; realocar para `C:\dev\mentor-ia` quando decidido |
| Ritmo livre virar procrastinação | Sprint 3 nunca acontece | Métricas públicas no README (checklist de sprints) + commits frequentes |
| Dependência de Ollama/setup local | Barreira para recrutador testar | Guia de setup de 5 minutos no README + vídeo demo |

## 9. Cronograma (rolling forecast — estimativas, não contrato)

5 horas/semana de dedicação; alvo de v1.0.0 em meados de março/2027. Estimativas revisadas
a cada sprint: no fechamento de cada uma, se houver atraso real, os marcos seguintes são
re-baseados **sem culpa** — re-baseline é maturidade de gestão, não fracasso.

| Marco | Alvo estimado | Status |
|-------|---------------|--------|
| Sprint 1 — Fundação | concluída (nov/2026) | ✅ |
| Sprint 2 — IA plugável (`AiProvider` + Ollama) | 12/12/2026 | 📅 |
| Sprint 3 — RAG com citação | 02/01/2027 | 📅 |
| Sprint 4 — Flashcards e quiz | 17/01/2027 | 📅 |
| Sprint 5 — Modo socrático | 01/02/2027 | 📅 |
| Sprint 6 — Robustez | 16/02/2027 | 📅 |
| Sprint 7 — Docker + CI | 02/03/2027 | 📅 |
| Sprint 8 — Portfólio (demo, README final, post) → **v1.0.0** | **16/03/2027** | 📅 |

**Checkpoint oficial:** fim da Sprint 4 (~meados de janeiro/2027) — revisão de velocidade real
vs. planejado; ajuste dos marcos se necessário. Risco maior: Sprint 3 (RAG). Se ela estourar,
as outras sprints enxugam, não o escopo de RAG.

## 10. Processo e governança

- **Commits:** Conventional Commits (`feat`, `fix`, `docs`, `test`, `refactor`, `build`, `ci`, `chore`)
- **Versionamento:** SemVer (`v0.x.y` até maturidade do MVP; `v1.0.0` ao fechar as 8 sprints)
- **Fluxo:** `main` + branch `feature/issue-XX-nome-curto` → Pull Request → merge
- **Rastreabilidade:** toda PR referencia issue (`Closes #N`); issues nascem das user stories em `docs/user-stories.md`
- **Ver este charter a cada fim de sprint** — métricas, cronograma e escopo são revistos, nunca arquivados na gaveta
- **Meta inicial: ~15 issues** derivadas das user stories (heurística de planejamento — o número final nasce das stories; faixa saudável 12–18)
- **ADRs:** decisões de arquitetura registradas em `docs/adr/` quando relevantes

## 11. Definição de sucesso do MVP

Todas as métricas da seção 6 verificadas e publicadas no README; RFs principais
entregues via PRs rastreáveis; documentação da pasta `docs/` atualizada;
demo em vídeo disponível no repositório ou no LinkedIn.
