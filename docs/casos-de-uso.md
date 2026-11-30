# MentorIA — Casos de Uso

| | |
|---|---|
| **Versão** | 1.0 |
| **Data** | 30 de novembro de 2026 |
| **Autor** | Sérgio Feitosa |
| **Referências** | `docs/project-charter.md` · `docs/requisitos.md` |
| **Status** | Aprovado (v1) |

## Atores

- **Estudante (ator primário)** — usuário-piloto da v1; estuda com os próprios materiais, na própria máquina.
- **Sistema MentorIA** — indexa, recupera, gera e **cita a fonte**.
- **Provedor de IA (ator secundário / sistema externo)** — Ollama local (`llama3.2:3b` para chat, `nomic-embed-text` para embeddings); executa as chamadas de inferência.

Suposições: app rodando; banco H2 (dev) acessível; ao menos um material `pronto` para UC02–UC05.

## Sumário dos casos de uso

| UC | Caso de uso | RFs |
|----|-------------|-----|
| [UC01](#uc01--adicionar-material-de-estudo) | Adicionar material de estudo | RF01–RF06 |
| [UC02](#uc02--consultar-com-citação) | Consultar com citação | RF07–RF10 |
| [UC03](#uc03--estudar-com-flashcards) | Estudar com flashcards | RF11–RF12 |
| [UC04](#uc04--quiz-com-correção-explicada) | Quiz com correção explicada | RF13–RF14 |
| [UC05](#uc05--sessão-de-estudo-socrático) | Sessão de estudo socrático | RF15–RF16 |
| [UC06](#uc06--avaliar-resposta-feedback) | Avaliar resposta | RF21–RF22 |

---

## UC01 — Adicionar material de estudo

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Estudante deseja enriquecer a base com um novo material |
| **Pré-condições** | Aplicação rodando; arquivo PDF, MD ou TXT disponível; upload via API habilitado |
| **Pós-condições** | Material indexado e **citável** (status `pronto`); ou `erro` com motivo registrado |

**Fluxo principal**

1. Estudante envia o arquivo via `POST /api/materials` (`multipart/form-data`).
2. Sistema valida formato e tamanho.
3. Sistema persiste a referência do material e dispara a indexação.
4. Sistema divide o conteúdo em *chunks*, preservando metadados (arquivo, posição/página aproximada).
5. Sistema gera embeddings de cada *chunk* via Ollama (`nomic-embed-text`).
6. Sistema conclui a indexação (status `pronto`) e confirma ao estudante.

**Fluxos alternativos**

- **2a.** Formato não suportado ou arquivo corrompido → sistema rejeita com mensagem explícita (status `erro`); nada é indexado.
- **5a.** Provedor de embeddings indisponível → status `erro`; estudante pode reindexar (`RF05`).
- **1x.** Operações de gestão do acervo — **listar** (RF03), **remover** (RF04) e **reindexar** (RF05) — usam o mesmo ator e a mesma API REST; ausência de UC próprio é decisão de enxutez, não esquecimento.

---

## UC02 — Consultar com citação

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Estudante tem uma dúvida sobre o conteúdo estudado |
| **Pré-condições** | Ao menos um material com status `pronto` |
| **Pós-condições** | Resposta entregue **com as fontes**; interação registrada para métricas |

**Fluxo principal**

1. Estudante envia a pergunta.
2. Sistema gera o embedding da pergunta.
3. Sistema recupera os *top-k* trechos por similaridade semântica.
4. Sistema monta o contexto (trechos + instrução obrigatória de citação) e chama o provedor de chat (`llama3.2:3b`).
5. Sistema exibe a resposta **com a lista de fontes** (arquivo + posição aproximada).
6. Estudante pode avaliar a resposta (UC06).

**Fluxos alternativos**

- **3a.** Nenhum trecho acima do limiar de relevância → sistema responde que **não há material suficiente** e não inventa (regra RN02/RF10).
- **4a.** Provedor de IA indisponível → erro amigável + log; **nenhuma resposta alucinada** é exibida.

---

## UC03 — Estudar com flashcards

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Estudante quer revisar ativamente um material |
| **Pré-condições** | Material com status `pronto` |
| **Pós-condições** | Flashcards persistidos com status de revisão (`aprendido` / `revisar`) |

**Fluxo principal**

1. Estudante seleciona o material e solicita flashcards.
2. Sistema gera os cartões (pergunta/resposta) a partir exclusivamente dos chunks do material.
3. Estudante revisa os cartões e marca cada um como `aprendido` ou `revisar`.
4. Sistema persiste os status para sessões futuras.

**Fluxos alternativos**

- **2a.** Material sem texto utilizável (ex.: PDF escaneado sem OCR) → sistema informa e não gera cartões.
- **2b.** Provedor falha → erro claro; material e flashcards anteriores permanecem intactos.

---

## UC04 — Quiz com correção explicada

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Estudante quer testar retenção antes de uma avaliação real |
| **Pré-condições** | Material com status `pronto` |
| **Pós-condições** | Resultado corrigido; cada questão com explicação e fonte |

**Fluxo principal**

1. Estudante seleciona material e quantidade de questões.
2. Sistema gera múltipla escolha a partir do material; estudante responde.
3. Estudante envia as respostas.
4. Sistema corrige, exibe a alternativa correta de cada questão, uma **explicação** e a **fonte**.
5. Estudante pode pedir nova geração de questões.

**Fluxos alternativos**

- **2a.** Questão sem seleção → marcada como *não respondida* e pontuada como incorreta, sem travar o envio das demais.
- **4a.** Provedor falha na correção → respostas ficam salvas; correção pode ser reexecutada.

---

## UC05 — Sessão de estudo socrático

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Estudante quer dominar um tema por raciocínio próprio |
| **Pré-condições** | Tema/material selecionado |
| **Pós-condições** | Conversa registrada; estudante conduzido (nunca "despejo" de resposta) |

**Fluxo principal**

1. Estudante ativa o modo socrático sobre um material/tema.
2. Sistema conduz por **perguntas**, sem entregar a resposta direta.
3. Estudante responde; sistema avalia e aprofunda com novas perguntas, mirando a lacuna de raciocínio.
4. Sistema revela a síntese final **somente quando**: o raciocínio demonstrar domínio, **ou** o estudante pedir explicitamente ("quero a resposta").

**Fluxos alternativos**

- **4a.** Estudante pede a resposta direta a qualquer momento → sistema sintetiza do material, cita a fonte e registra o evento (útil para métricas de maturidade do modo).
- **3a.** Estudante trava/para → sistema simplifica a próxima pergunta em vez de dar a resposta.

---

## UC06 — Avaliar resposta (feedback)

| | |
|---|---|
| **Ator primário** | Estudante |
| **Gatilho** | Uma resposta de UC02/UC04/UC05 foi entregue |
| **Pré-condições** | Resposta visível no histórico da sessão |
| **Pós-condições** | Feedback registrado (`👍`/`👎` + comentário opcional) e agregado às métricas |

**Fluxo principal**

1. Estudante envia `👍` ou `👎` e (opcionalmente) um comentário.
2. Sistema registra o feedback vinculado à resposta.
3. Contadores agregados atualizados e expostos em `/actuator/metrics`.

**Fluxos alternativos**

- **1a.** Feedback sem comentário → aceito normalmente.
- **2a.** Estudante ignora a etapa → nenhuma ação; o fluxo de estudo segue sem atrito (RN05).

---

## Rastreabilidade — UC × RF × Sprint

| Caso de uso | Requisitos | Sprint |
|-------------|-----------|--------|
| UC01 Adicionar material | RF01–RF06, RF05 | 3 |
| UC02 Consultar com citação | RF07–RF10, RF17–RF20 | 2–3 |
| UC03 Flashcards | RF11–RF12 | 4 |
| UC04 Quiz | RF13–RF14 | 4 |
| UC05 Modo socrático | RF15–RF16 | 5 |
| UC06 Avaliar resposta | RF21–RF22 | 3 (uso) / 7 (métricas) |
