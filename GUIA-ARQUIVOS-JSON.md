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
  "ajustar": false
}
```

| Configuração | Valores | Função |
|---|---|---|
| `looping` | `true` ou `false` | Com `true`, reinicia a playlist ao terminar. Com `false`, volta à tela inicial. |
| `ajustar` | `true` ou `false` | Reservada para uso futuro; atualmente não altera a reprodução. Deixe `false`. |

Escreva `true` e `false` sem aspas. Se o arquivo não existir, ou se um campo for
omitido, os valores padrão são `looping: true` e `ajustar: false`.

Por exemplo, para reproduzir a playlist apenas uma vez:

```json
{
  "looping": false,
  "ajustar": false
}
```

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
Cada imagem permanece por cinco segundos.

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
- Use números inteiros sem aspas para a ordem.
- Não repita nomes no arquivo de ordem nem configurações no `config.json`.
- No `config.json`, use apenas as configurações `looping` e `ajustar`.

Se um JSON estiver inválido, tiver valor de tipo incorreto ou uma configuração
desconhecida, o aplicativo mostrará um erro e não iniciará a playlist. Corrija o
arquivo e toque em **Iniciar** novamente.
