# PROMPTS.md — Uso de Inteligência Artificial

Registro de cada prompt usado, da fonte e do que o grupo fez com a resposta (o edital da C3 pede que o uso de IA seja documentado).

- **Projeto:** ControleDePonto — MongoDB (C3), Banco de Dados, FAESA 2026/2, Prof. Howard Roatti
- **Observação:** os prompts estão transcritos como foram enviados.

> **Antes de entregar, o grupo deve:**
> 1. preencher os campos marcados com `[confirmar]` e apagar as marcas;
> 2. apagar este bloco de aviso.

---

# Parte 1 — Origem do projeto (trabalho C2)

O tema, as classes e a estrutura de menus vêm do trabalho da C2 (MySQL + JDBC), cujo registro de prompts está em
[`PROMPTS.md` do repositório da C2](https://github.com/vtnnnn7/ControleDePonto/blob/main/PROMPTS.md) (conexão, controllers, testes e CRUD completo). Aquele código foi **adaptado** para o MongoDB neste projeto.

---

# Parte 2 — Conversa com o Claude (adaptação para MongoDB)

- **Ferramenta:** Claude (Anthropic), pelo aplicativo claude.ai
- **Data:** 25/11/2026

### Prompt 1 — Entender a diferença entre o trabalho antigo e o novo

- **Anexo enviado:** edital da C3 (Desenvolvimento Banco Não Relacional, valor 8 pontos, grupo)
- **Prompt:**

  > mantendo o mesmo trabalho, tema e componentes, tenho que montar um novo trabalho mas nao estou entendendo a diferença do antigo para esse

- **Resposta:** a IA comparou os dois editais e explicou as diferenças: banco MongoDB no lugar do relacional; duas ou mais coleções com relacionamento por referência; menu com exatamente cinco opções (relatórios, inserir, remover, atualizar e sair); tela inicial com a contagem de documentos por coleção; relatórios com agrupamento e junção; verificação, pelo próprio programa, dos documentos que referenciam o que será removido; script de criação das coleções; script de migração do banco relacional; relatório de contribuição de cada integrante no AVA.
- **O que o grupo fez:** [confirmar] leu a comparação e decidiu manter o tema ControleDePonto.

### Prompt 2 — Pedido para montar o trabalho completo

- **Prompt:**

  > faça tudo, deixe apenas o repositorio que o victor vai criar igual criou o ultimo

- **Resposta:** a IA montou o projeto completo:
  - código Java adaptado para MongoDB (`Conexao`, modelos, controllers, relatórios, `Main` com cinco opções e tela inicial com contagem de documentos);
  - script de criação das coleções (`CriarColecoes`), com validação de esquema e índices;
  - script de migração do banco relacional (`MigrarRelacionalParaMongo`), que pode ser repetido sem duplicar dados, e o SQL de origem;
  - scripts de compilação e execução para Linux, `README.md`, este arquivo e o diagrama relacional;
  - rascunhos fora do repositório: relatório de contribuição para o AVA e roteiro do vídeo.

  A IA testou tudo em um MongoDB 8.0 local: criação das coleções, validação, migração executada duas vezes, os três relatórios, inserção, remoção com e sem documentos referenciados, atualização e entradas inválidas. O teste usou o driver Java 3.6 (única versão disponível no ambiente da IA); a compilação e a execução com o driver 5.x atual devem ser confirmadas pelo grupo.
- **O que o grupo fez:** [confirmar] baixou os `.jar` do driver, compilou, testou na máquina virtual Linux, gravou o vídeo e fez os commits.
