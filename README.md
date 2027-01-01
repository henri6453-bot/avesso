# O Avesso (versão 0.2.0, em desenvolvimento)

mod de minecraft vibe coding

Mod de aventura para Minecraft 1.21.1, NeoForge 21.1.x e GeckoLib 4.9.6.

**Atenção:** este código ainda NÃO foi compilado nem testado no jogo. A primeira compilação pode mostrar erros.

## Compilar pelo GitHub
1. Envie todo o conteúdo desta pasta para o repositório (com o GitHub Desktop), incluindo a pasta oculta `.github`.
2. Abra a aba **Actions** do repositório e espere "Compilar o mod" terminar.
3. Deu certo: baixe o arquivo **oavesso-jar** no fim da página da execução e extraia o .jar.
4. Deu errado: abra o passo "Compilar" e copie as linhas com `error:` para eu corrigir.

## Instalar
Na pasta `mods`: o .jar do Avesso e o GeckoLib. Remova o protótipo antigo (0.1.0).
Use um mundo novo para testar.

## Testar rápido
- Aba criativa "O Avesso": blocos, itens e ovos.
- Jogo normal: consiga ferro, durma, siga o fio, fabrique a agulha, use-a em um bloco de lã com 4 linhas.
- `/execute in oavesso:avesso run tp @s 0 120 0` leva direto à dimensão (a vila só é criada ao entrar pela Costura).
- `/advancement grant @s only oavesso:historia/um_fio_solto` pula o gatilho.

## O que está programado
- Dimensão com o bioma Campos de Retalho, música, vento e a Vila dos Remendados.
- Gatilho com a linha até a fenda, Costura de ida e volta e Botão de Retorno.
- 63 blocos, 56 itens, 16 criaturas e o Boneco de Memória, com os modelos do pacote.
- Armas, ferramentas e armaduras com efeitos básicos.
- 28 conquistas em uma árvore própria e 17 receitas.

## Versão simplificada ou ainda por fazer
- Chefes: atributos, barra e um ou dois ataques cada. Faltam arenas e as fases completas do rascunho.
- Palhaço, Urso-Mãe e Costureira só aparecem por ovo.
- Outros quatro biomas e as demais estruturas.
- Montar o Cavalo de Pau, trocas com os Remendados, moradores se escondendo à noite, medidor de amizade.
- Asas usam a aparência do élitro. Botão do Silêncio ainda sem efeito.
- Algumas receitas são provisórias.

A pasta `arte/` guarda os arquivos do Blockbench e os geradores dos modelos; ela não entra no .jar.
