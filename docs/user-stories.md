# MentorIA — User Stories

| | |
|---|---|
| **Versão** | 1.0 |
| **Data** | 30 de novembro de 2026 |
| **Autor** | Sérgio Feitosa |
| **Referências** | `docs/project-charter.md` · `docs/requisitos.md` · `docs/casos-de-uso.md` |
| **Status** | Aprovado (v1) |

## Convenções

- Formato: **Como** *ator*, **quero** *função*, **para** *benefício*.
- Cada história tem: Sprint · RFs · UC relacionado · épicos entre colchetes.
- Critérios de aceite em **Dado/Quando/Então** — são o Definition of Done da issue e do PR.
- Cada história ≈ 1 issue ≈ 1 PR. Meta: ~15 histórias (faixa saudável 12–18).
- Épicas: `AI` (IA plugável) · `RAG` · `STUDY` (estudo ativo) · `SOCRATIC` · `ROBUST` · `OPS` (qualidade/entrega) · `PORTFOLIO`.

---

## Épico AI — IA plugável (Sprint 2)

### US01 — AiProvider com Stub de desenvolvimento
**Como** desenvolvedor, **quero** uma interface `AiProvider` com implementação Stub determinística, **para** desenvolver e testar sem depender de modelos ou hardware de IA.

**Sprint 2** · RFs RF17, RF18 · Épico AI

**Critérios de aceite**
- Dado o provedor Stub configurado, Quando a aplicação inicia, Então responde de forma determinística e previsível, sem chamadas externas.
- Dado o Stub, Quando rodo os testes, Então não há rede, GPU ou Ollama envolvidos.
- Dado o tipo da interface, Quando mudo o provedor na configuração, Então o código de negócio não muda.

### US02 — Provedor Ollama (chat e embeddings)
**Como** desenvolvedor, **quero** um `AiProvider` Ollama com `llama3.2:3b` (chat) e `nomic-embed-text` (embeddings), **para** usar IA localmente, de graça, com zero dependência de nuvem.

**Sprint 2** · RFs RF19, RF20 · Épico AI

**Critérios de aceite**
- Dado o Ollama instalado localmente, Quando configuro o provider `ollama` na aplicação, Então as perguntas e embeddings usam o modelo local.
- Dado o provedor Ollama configurado, Quando gero embeddings de um texto, Então recebo um vetor de dimensão compatível com o armazenamento.
- Dado o Ollama desligado, Quando chamo o provedor, Então erro amigável é registrado — nunca resposta inventada.
- Dado a troca de provedor somente por configuração, Quando alterno Stub ↔ Ollama, Então nenhuma classe de negócio é recompilada para isso.

---

## Épico RAG — Perguntas com citação (Sprint 3)

### US03 — Upload e ingestão de material
**Como** estudante, **quero** enviar meus materiais (PDF, MD, TXT) por upload e vê-los indexados, **para** que o tutor responda com base neles.

**Sprint 3** · RFs RF01, RF02, RF06 · UC01 · Épico RAG

**Critérios de aceite**
- Dado um PDF de 10 páginas, Quando faço `POST /api/materials`, Então o material fica com status `pronto` e confirmado.
- Dado um arquivo com formato inválido (ex.: `.docx`), Quando envio, Então recebo erro explícito — nada é indexado.
- Dado uma falha no provedor de embeddings, Quando a indexação ocorre, Então o material fica com status `erro` e pode ser reindexado (US06).
- Dado um material pronto, Quando rodo os testes, Então os "chunks" têm metadados completos (arquivo + posição/página aproximada).

### US04 — Consulta com citação
**Como** estudante, **quero** perguntar algo sobre meus materiais e receber resposta citando a fonte, **para** confiar e verificar o que o tutor afirma.

**Sprint 3** · RFs RF07–RF10 · UC02 · Épico RAG

**Critérios de aceite**
- Dado ao menos um material `pronto`, Quando pergunto "o que é um bean no Spring?", Então recebo resposta com ≥1 fonte (arquivo + posição).
- Dado nenhum material relevante para a pergunta, Quando pergunto, Então recebo "não há material suficiente" — nada de alucinação.
- Dado o provedor de IA indisponível, Quando pergunto, Então erro amigável + log — nunca resposta inventada.
- Dado uma resposta exibida, Quando vou aos logs/métricas, Então a interação fica registrada (base para US14).

### US05 — Gestão do acervo de materiais
**Como** estudante, **quero** listar, reindexar e remover meus materiais, **para** manter minha base de estudo saudável e atualizada.

**Sprint 3** · RFs RF03, RF04, RF05 · UC01 (gestão de acervo) · Épico RAG

**Critérios de aceite**
- Dado materiais cadastrados, Quando chamo o endpoint de listagem, Então vejo nome, tipo, data e status de cada um.
- Dado um material reindexado com conteúdo atualizado, Quando pergunto, Então as respostas usam a nova versão.
- Dado um material removido, Quando consulto depois, Então nenhum trecho dele aparece (índice consistente).

### US06 — Feedback sobre respostas
**Como** estudante, **quero** marcar respostas com 👍/👎 e comentário opcional, **para** sinalizar ao sistema o que funcionou.

**Sprint 3** · RF RF21 · UC06 · Épico RAG

**Critérios de aceite**
- Dado uma resposta exibida, Quando envio 👍 sem comentário, Então o feedback é registrado sem atrito.
- Dado uma resposta exibida, Quando envio 👎 com comentário "raso", Então o feedback e o comentário ficam vinculados à resposta.
- Dado nenhuma ação do estudante, Quando a sessão termina, Então o estudo segue sem bloqueios.

---

## Épico STUDY — Estudo ativo (Sprint 4)

### US07 — Flashcards a partir de material
**Como** estudante, **quero** gerar flashcards (pergunta/resposta) a partir de um material escolhido, **para** revisar ativamente o conteúdo.

**Sprint 4** · RFs RF11, RF12 · UC03 · Épico STUDY

**Critérios de aceite**
- Dado um material `pronto`, Quando peço N flashcards, Então recebo N cartões derivados exclusivamente dele.
- Dado flashcards gerados, Quando marco um como `revisar`, Então o status persiste para a próxima sessão.
- Dado flashcards gerados, Quando marco como `aprendido`, Então ele some da fila de revisão por padrão.
- Dado um material sem texto utilizável, Quando peço flashcards, Então recebo mensagem explicativa — zero cartões inventados.

### US08 — Quiz com correção explicada
**Como** estudante, **quero** um quiz de múltipla escolha corrigido com explicação e fonte, **para** medir minha retenção de forma confiável.

**Sprint 4** · RFs RF13, RF14 · UC04 · Épico STUDY

**Critérios de aceite**
- Dado um material `pronto`, Quando gero um quiz de 5 questões, Então cada questão tem alternativas plausíveis e apenas uma correta.
- Dado o quiz enviado, Quando abro a correção, Então vejo para cada questão: o gabarito, uma explicação e a **fonte** (conforme UC04 / RF14).
- Dado uma questão sem resposta, Quando corrijo, Então ela conta como incorreta — sem travar o envio das demais.

---

## Épico SOCRATIC — Modo socrático (Sprint 5)

### US09 — Sessão socrática
**Como** estudante, **quero** ativar o modo socrático sobre um tema, **para** dominar raciocinando, sem receber resposta pronta de graça.

**Sprint 5** · RFs RF15, RF16 · UC05 · Épico SOCRATIC

**Critérios de aceite**
- Dado o modo socrático ativado sobre um material, Quando inicio a sessão, Então a primeira mensagem do tutor é uma **pergunta**, não uma resposta.
- Dado uma resposta minha superficial, Quando a sessão avança, Então o tutor aprofunda com nova pergunta — não entrega a síntese.
- Dado domínio demonstrado por mim, Quando o tutor avalia que raciocinei certo, Então a síntese final é revelada e citada.
- Dado que eu peça "quero a resposta", Quando aguardo, Então o tutor sintetiza do material, cita a fonte e registra o evento.
- Dado que eu travar, Quando a sessão nota, Então a próxima pergunta é simplificada — nunca a resposta entregue como muleta.

---

## Épico ROBUST — Robustez (Sprint 6)

### US10 — Tratamento de erros de ponta a ponta
**Como** estudante, **quero** mensagens de erro claras e previsíveis quando algo falha, **para** nunca ficar no escuro ("erro 500" mudo) ou quebrar o estudo.

**Sprint 6** · RNF06, RNF08 · Épico ROBUST

**Critérios de aceite**
- Dado um arquivo acima do tamanho máximo, Quando envio, Então erro com mensagem acionável ("máx. 10 MB — envie um arquivo menor").
- Dado o Ollama indisponível, Quando qualquer IA é chamada, Então erro com diagnóstico ("verifique se o Ollama está rodando em localhost:11434") + log estruturado.
- Dado um material corrompido, Quando indexo, Então o material fica `erro` com motivo legível e o sistema segue estável.
- Dado qualquer exceção não tratada, Quando ocorre, Então o global exception handler responde JSON padronizado — nunca stacktrace no cliente.
- Dado os fluxos críticos (chunking, busca/citação, provider), Quando rodo os testes, Então passam de forma determinística.

---

## Épico OPS — Qualidade e entrega (Sprint 7)

### US11 — Métricas de uso via Actuator
**Como** desenvolvedor, **quero** métricas mínimas de uso em `/actuator/metrics`, **para** medir adoção real e alimentar o README final.

**Sprint 7** · RF22 · Épico OPS

**Critérios de aceite**
- Dado N perguntas feitas, Quando acesso `/actuator/metrics/mentor.ia.questions`, Então leio o contador correto.
- Dado feedbacks recebidos, Quando acesso `/actuator/metrics/mentor.ia.feedback`, Então leio a contagem agregada.
- Dado o Actuator em produção, Quando configuro exposição, Então `health` e `metrics` ficam visíveis — e nenhum endpoint sensível é exposto.

### US12 — Infraestrutura de entrega (Docker + PostgreSQL + Flyway)
**Como** pessoa que clona o repositório, **quero** subir o sistema completo com um comando (Docker Compose), **para** avaliar o projeto sem instalar nada além do Docker.

**Sprint 7** · RNF04, RNF05 · Épico OPS

**Critérios de aceite**
- Dado o Docker instalado, Quando rodo `docker compose up`, Então app + PostgreSQL sobem juntos e `/actuator/health` responde `UP`.
- Dado o schema do banco, Quando o app sobe pela primeira vez, Então as migrations do Flyway criam as tabelas (primeira migration estável).
- Dado um clone limpo, Quando rodo o compose, Então o setup documentado no README funciona em até 5 minutos.

### US13 — CI no GitHub Actions
**Como** desenvolvedor, **quero** CI rodando build e testes a cada push/PR, **para** que "verde" seja condição de merge — não opinião.

**Sprint 7** · RNF07 · Épico OPS

**Critérios de aceite**
- Dado um push em qualquer branch, Quando o pipeline roda, Então compila, testa e publica o resultado.
- Dado um PR aberto, Quando há falha de build/teste, Então o check fica vermelho e o merge é bloqueado (branch protection).
- Dado o pipeline verde, Quando faço merge, Então a `main` nunca fica vermelha — histórico confiável.

---

## Épico PORTFOLIO — Vitrine (Sprint 8)

### US14 — Vídeo demo + README final
**Como** recrutador, **quero** um vídeo de até 3 minutos e um README final com instruções testadas, **para** avaliar o projeto em minutos e reproduzir tudo.

**Sprint 8** · Métrica 5 do charter · Épico PORTFOLIO

**Critérios de aceite**
- Dado o repositório público, Quando abro o README, Então vejo: proposta de valor, demo embutida/link, setup testado em máquina limpa, roadmap e posicionamento profissional.
- Dado o vídeo, Quando assisto, Então entendo em < 3 min: problema, solução, prova de citação RAG e arquitetura `AiProvider`.
- Dado a tag `v1.0.0`, Quando consulto Releases, Então encontro notas de release geradas a partir dos Conventional Commits.

### US15 — Post de apresentação no LinkedIn
**Como** autor, **quero** publicar um post de apresentação do projeto no LinkedIn, **para** amplificar alcance com recrutadores e comunidade.

**Sprint 8** · Métrica 5 do charter · Épico PORTFOLIO

**Critérios de aceite**
- Dado a v1.0.0 publicada, Quando publico, Então o post explica o problema, o "porquê", a arquitetura e aprendizados — com link para o repo.
- Dado o post no ar, Quando analiso engajamento, Então registro o resultado na aba de métricas do README (meta: alcance orgânico registrado).

---

## Rastreabilidade — Story × UC × Sprint

| Story | UC / RF | Sprint | Épico |
|-------|---------|--------|-------|
| US01 Stub | RF17–RF18 | 2 | AI |
| US02 Ollama | RF19–RF20 | 2 | AI |
| US03 Upload | UC01 · RF01–RF06 | 3 | RAG |
| US04 Consulta com citação | UC02 · RF07–RF10 | 3 | RAG |
| US05 Gestão de acervo | UC01 · RF03–RF05 | 3 | RAG |
| US06 Feedback | UC06 · RF21 | 3 | RAG |
| US07 Flashcards | UC03 · RF11–RF12 | 4 | STUDY |
| US08 Quiz | UC04 · RF13–RF14 | 4 | STUDY |
| US09 Modo socrático | UC05 · RF15–RF16 | 5 | SOCRATIC |
| US10 Robustez | RNF06, RNF08 | 6 | ROBUST |
| US11 Métricas | RF22 | 7 | OPS |
| US12 Docker + PostgreSQL | RNF04–RNF05 | 7 | OPS |
| US13 CI | RNF07 | 7 | OPS |
| US14 Vitrine README+demo | Métrica 5 | 8 | PORTFOLIO |
| US15 Post LinkedIn | Métrica 5 | 8 | PORTFOLIO |
