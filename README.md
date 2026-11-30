<h1 align="center">MentorIA</h1>

![MentorIA — IA aplicada aos seus estudos](docs/assets/banner.png)

<p align="center">
  <strong>Seu tutor de estudos com IA.</strong> Responde perguntas sobre os <strong>seus próprios materiais</strong> com RAG — sempre citando a fonte — e gera <strong>flashcards</strong>, <strong>quizzes</strong> e <strong>modo socrático</strong>.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-E76F00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21"/>&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 4.1.3"/>&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven"/>&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/License-MIT-blue?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="License MIT"/>&nbsp;&nbsp;
  <img src="https://img.shields.io/badge/Status-Sprint%201-yellow?style=flat-square&logo=rocket&logoColor=black" alt="Status: Sprint 1"/>
</p>

<p align="center">
  <a href="https://github.com/SergioFeitosaa"><img src="https://img.shields.io/badge/GitHub-%40SergioFeitosaa-181717?style=flat-square&logo=github&logoColor=white" alt="GitHub"/></a>&nbsp;&nbsp;
  <a href="https://www.linkedin.com/in/sergiofeitosa2/"><img src="https://img.shields.io/badge/LinkedIn-sergiofeitosa2-0A66C2?style=flat-square&logo=linkedin&logoColor=white" alt="LinkedIn"/></a>&nbsp;&nbsp;
  <a href="mailto:sergio.feitosa2@gmail.com"><img src="https://img.shields.io/badge/Email-sergio.feitosa2%40gmail.com-D14836?style=flat-square&logo=gmail&logoColor=white" alt="Email"/></a>
</p>

---

## Sobre o projeto

O **MentorIA** nasceu de uma necessidade real: estudar Spring Boot com a documentação
esporrada entre dezenas de abas, artigos e anotações espalhadas. A proposta é um tutor
de IA que:

- Responde perguntas sobre **os seus próprios materiais** (PDFs, anotações, docs) usando RAG;
- Sempre **cita a fonte** do trecho usado na resposta — nada de "confia em mim";
- Gera **flashcards** e **quizzes** a partir do conteúdo estudado;
- Oferece **modo socrático**, fazendo perguntas em vez de dar respostas prontas.

Spring Boot é a primeira trilha — não o limite: a arquitetura (materiais → indexação → RAG) é
agnóstica de assunto. Suporte a múltiplas trilhas (Java em geral, IA, DevOps, algoritmos...) é
evolução futura documentada no roadmap, conscientemente fora do escopo do MVP.

Além de solução de estudo, é um projeto de portfólio: Java 21, Spring Boot e IA local via
Ollama, seguindo boas práticas de engenharia — commits convencionais, rastreabilidade por
issues, documentação em `docs/` e CI/CD no roadmap.

## Funcionalidades

**Hoje (Sprint 1 — Fundação)**

- [x] Projeto Spring Boot rodando com Spring Actuator (`/actuator/health`)

**Planejado (roadmap)**

- [ ] IA plugável via abstração `AiProvider` (Stub para dev, Ollama local, OpenAI futuramente)
- [ ] RAG: perguntas e respostas com **citação da fonte**
- [ ] Upload e indexação de materiais de estudo
- [ ] Flashcards e quiz gerados a partir do material
- [ ] Modo socrático
- [ ] Feedback e métricas de uso
- [ ] Docker, CI e deploy

## Stack

| Camada        | Tecnologia |
|---------------|------------|
| Linguagem     | Java 21 (Azul Zulu) |
| Framework     | Spring Boot 4.1.3 |
| Build         | Maven (wrapper `mvnw` incluso) |
| Persistência  | H2 (dev) · PostgreSQL (prod, futuramente) |
| IA            | Ollama local (Sprint 2+) — `llama3.2:3b` (chat) · `nomic-embed-text` (embeddings) |
| Testes        | JUnit 5 + Spring Boot Test |
| Documentação  | Markdown em `docs/` |

## Arquitetura

![Diagrama da arquitetura do MentorIA](docs/assets/arquitetura.svg)

O acesso a modelos de IA acontece **sempre** por trás da abstração `AiProvider`: o provedor
pode ser o Stub de desenvolvimento, o Ollama local ou a API da OpenAI — a regra de negócio
nunca muda. Trocar de modelo de IA é trocar uma implementação, não reescrever o sistema.

## Como rodar localmente

**Pré-requisitos**

- JDK 21 (ex.: Azul Zulu 21)
- Git
- Maven **não** precisa ser instalado — o projeto inclui o wrapper (`mvnw`)

**Passo a passo**

```bash
git clone https://github.com/SergioFeitosaa/mentor-ia.git
cd mentor-ia

# Linux / macOS
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

**Verificar se subiu**

Abra no navegador: `http://localhost:8080/actuator/health`

Resposta esperada:

```json
{"status":"UP"}
```

**Rodar os testes**

```bash
./mvnw test        # Linux / macOS
.\mvnw.cmd test    # Windows (PowerShell)
```

## Estrutura do projeto

```text
mentor-ia/
├── docs/
│   ├── assets/                # imagens do README (banner, diagramas)
│   └── *.md                   # documentação do projeto (em construção)
├── src/
│   ├── main/
│   │   ├── java/com/sergiofeitosa/mentor_ia/
│   │   │   └── MentorIaApplication.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/java/com/sergiofeitosa/mentor_ia/
├── .gitignore
├── LICENSE
├── pom.xml
└── README.md
```

## Roadmap de sprints

| Sprint | Entrega |
|--------|---------|
| 1 — Fundação | Repositório, projeto Spring Boot rodando, build e health check |
| 2 — IA plugável | `AiProvider` com Stub e Ollama local |
| 3 — RAG | Perguntas e respostas com citação da fonte |
| 4 — Estudo ativo | Flashcards e quiz gerados do material |
| 5 — Modo socrático | Tutor que guia por perguntas + feedback |
| 6 — Robustez | Segurança básica, resiliência e tratamento de erros |
| 7 — Qualidade e entrega | Testes, métricas, Docker, CI |
| 8 — Portfólio | README final, vídeo demo, post de apresentação |
| Futuro (pós-MVP) | Múltiplas trilhas de estudo (Java, IA, DevOps, algoritmos...) |

## Convenções do projeto

- **Commits:** [Conventional Commits](https://www.conventionalcommits.org/) — `feat:`, `fix:`, `docs:`, `test:`, `chore:`...
- **Versionamento:** SemVer (`v0.1.0`, `v0.2.0`...)
- **Fluxo:** Git Flow simplificado — branches `feature/issue-XX-nome-curto` → Pull Request → `main`
- **Rastreabilidade:** toda branch/PR referencia uma issue (`Closes #N`); as issues nascem das user stories em `docs/`

## Documentação

A fundação documental do projeto está em [`docs/`](docs/), nesta ordem de leitura:

| Documento | O que contém |
|---|---|
| [Project Charter](docs/project-charter.md) | Problema, objetivo, escopo dentro/fora, métricas de sucesso, cronograma (rolling forecast) |
| [Requisitos](docs/requisitos.md) | RF01–RF23, RNFs e regras de negócio, com rastreabilidade por sprint |
| [Casos de uso](docs/casos-de-uso.md) | UC01–UC06 com fluxos alternativos — base das user stories |
| [User stories](docs/user-stories.md) | 15 histórias com aceite Dado/Quando/Então — base das issues |

> A documentação da **API REST** chega com a Sprint 3 (nova seção aqui, possivelmente com Swagger/OpenAPI).

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).

## Autor

<a href="https://github.com/SergioFeitosaa"><img src="https://img.shields.io/badge/GitHub-SergioFeitosaa-181717?style=flat-square&logo=github&logoColor=white" alt="GitHub"/></a>&nbsp;&nbsp;<a href="https://www.linkedin.com/in/sergiofeitosa2/"><img src="https://img.shields.io/badge/LinkedIn-sergiofeitosa2-0A66C2?style=flat-square&logo=linkedin&logoColor=white" alt="LinkedIn"/></a>&nbsp;&nbsp;<a href="mailto:sergio.feitosa2@gmail.com"><img src="https://img.shields.io/badge/Email-sergio.feitosa2@gmail.com-D14836?style=flat-square&logo=gmail&logoColor=white" alt="Email"/></a>

**Sérgio Feitosa** — Desenvolvedor back-end focado em Java, Spring Boot e IA aplicada.

Aberto a oportunidades de estágio e posições júnior em back-end.
