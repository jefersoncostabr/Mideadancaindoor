# Guia dos arquivos JSON

O aplicativo usa dois arquivos para configurar a reprodução:

- `config.json`: configura o comportamento da playlist.
- `ordenacaomidea.json`: define a ordem de vídeos e imagens.

Coloque os dois arquivos diretamente em **Armazenamento principal > Outdoor Livre**,
junto das mídias. Os modelos estão na raiz do projeto:
[config.json](./config.json) e [ordenacaomidea.json](./ordenacaomidea.json).

Salve os arquivos em **UTF-8**. Depois de editá-los, interrompa a reprodução e toque
em **Iniciar** novamente: o aplicativo lê os arquivos no início da reprodução.

## 1. Configurações: `config.json`

```json
{
  "looping": true,
  "ajustar": true,
  "tempoImagem": 5
}
```

| Configuração | Valores | Função |
|---|---|---|
| `looping` | `true` ou `false` | Com `true`, reinicia a playlist ao terminar. Com `false`, volta à tela inicial. |
| `ajustar` | `true` ou `false` | Com `true`, preenche a tela com imagens e vídeos sem distorção, cortando as bordas quando necessário. Com `false`, exibe a mídia inteira, podendo deixar faixas pretas. O padrão é `false`. |
| `tempoImagem` | Número inteiro maior que zero | Tempo de exibição de cada imagem, em segundos. O padrão é `5`. |

Escreva `true` e `false` sem aspas. Se o arquivo não existir ou o `JSON` estiver
inválido, serão usados `looping: true`, `ajustar: false` e `tempoImagem: 5`.
Se `ajustar` for omitido, também será usado `false`. Um campo `tempoImagem`
omitido, zerado, negativo, decimal, escrito como texto ou maior que o limite suportado
também usa 5 segundos, sem interromper a reprodução.

Por exemplo, para reproduzir a playlist apenas uma vez:

```json
{
  "looping": false,
  "tempoImagem": 8
}
```

Nesse exemplo, cada imagem será exibida por 8 segundos.

## 2. Ordem das mídias: `ordenacaomidea.json`

Escreva cada nome completo entre aspas, seguido de dois-pontos e um número inteiro:

```json
{
  "abertura.mp4": 1,
  "foto.jpg": 2,
  "anuncio.mp4": 3
}
```

Nesse exemplo, a reprodução será: `abertura.mp4`, `foto.jpg` e `anuncio.mp4`.
Cada imagem permanece pelo tempo configurado em `tempoImagem` no `config.json`;
o padrão é cinco segundos.

- Use o nome exatamente como aparece na pasta, incluindo extensão, espaços, acentos
  e letras maiúsculas ou minúsculas.
- Os números determinam a ordem crescente; não precisam ser consecutivos.
- Se duas mídias tiverem o mesmo número, elas serão ordenadas alfabeticamente.
- Mídias que não estiverem no JSON serão reproduzidas **depois das ordenadas**,
  em ordem alfabética.
- Se um nome estiver errado ou o arquivo não existir, essa entrada será ignorada.
  O aplicativo registra um aviso no log e continua a reprodução.
- Se o arquivo não existir ou contiver apenas `{}`, todas as mídias serão
  reproduzidas em ordem alfabética.

Por exemplo, se a pasta tiver `a.mp4`, `b.jpg` e `c.mp4` e o JSON contiver:

```json
{
  "c.mp4": 1,
  "nome-errado.mp4": 2
}
```

A ordem será `c.mp4`, `a.mp4` e `b.jpg`. O nome errado será ignorado.

## Cuidados com o formato JSON

- Use aspas duplas nos nomes e nas configurações.
- Separe as entradas por vírgula, mas não coloque vírgula após a última.
- Use números inteiros sem aspas para a ordem e para `tempoImagem`.
- Não repita nomes no arquivo de ordem nem configurações no `config.json`.
- No `config.json`, use as configurações `looping`, `ajustar` e `tempoImagem`.

Se `config.json` estiver inválido, o aplicativo continuará com as configurações
padrão. Se `ordenacaomidea.json` estiver inválido, tiver valor de tipo incorreto ou
uma entrada repetida, o aplicativo mostrará um erro. Corrija o arquivo e toque em
**Iniciar** novamente.
