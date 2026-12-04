# 📱 Guia de Uso do Capacitor

> Capacitor conecta uma aplicação web feita com HTML, CSS e JavaScript a uma plataforma nativa, como Android ou iOS.

---

## 🎯 Objetivo deste projeto

O conteúdo da interface fica em `www/`. O Capacitor copia esses arquivos para o projeto Android quando o comando de sincronização é executado.

```text
Hello world/
├── android/               # Projeto nativo do Android
├── node_modules/          # Dependências do projeto
├── www/                   # Aplicação web
│   ├── index.html
│   ├── styles.css
│   └── script.js
├── capacitor.config.json  # Configuração do Capacitor
├── package.json
└── package-lock.json
```

> **Importante:** edite os arquivos em `www/`. A pasta Android recebe uma cópia durante a sincronização.

---

## ⚙️ Configuração atual

O projeto foi configurado com:

```json
{
  "appId": "com.jeferson.helloworld",
  "appName": "Hello World",
  "webDir": "www"
}
```

| Campo | Função |
|---|---|
| `appId` | Identificador único do aplicativo Android. |
| `appName` | Nome exibido pelo aplicativo. |
| `webDir` | Pasta que contém a aplicação web. |

---

## 🔄 Fluxo de trabalho diário

Sempre que alterar o HTML, CSS ou JavaScript, use este fluxo:

### 1️⃣ Editar a aplicação web

Trabalhe dentro da pasta:

```text
www/
```

### 2️⃣ Copiar e sincronizar para o Android

Na raiz do projeto, execute:

```bash
npx cap sync android
```

Esse comando:

- copia `www/` para o projeto Android;
- atualiza os plugins;
- atualiza as configurações nativas.

### 3️⃣ Abrir no Android Studio

```bash
npx cap open android
```

No Android Studio:

1. Aguarde o Gradle concluir a sincronização.
2. Escolha um emulador ou aparelho conectado.
3. Clique em **Run** ▶️.

---

## 🚀 Comandos principais

| Comando | Quando usar |
|---|---|
| `npx cap sync android` | Depois de alterar a web ou instalar plugins. |
| `npx cap copy android` | Para copiar apenas os arquivos web. |
| `npx cap update android` | Para atualizar plugins nativos. |
| `npx cap open android` | Para abrir o projeto no Android Studio. |
| `npm install` | Para restaurar dependências usando `package-lock.json`. |

Este projeto também possui atalhos:

```bash
npm run cap:sync
npm run cap:open
```

---

## 🧪 Testando durante o desenvolvimento

### Reprodução de vídeos e imagens

No armazenamento principal do Android, crie a pasta `Outdoor Livre` e coloque nela os
vídeos e imagens. Ao tocar em **Iniciar** pela primeira vez, selecione essa pasta no seletor do
Android e confirme o acesso. O aplicativo lembra a autorização nas próximas vezes.
Vídeos e imagens são apresentados juntos em tela cheia; cada imagem permanece pelo
tempo configurado no `config.json`, sendo cinco segundos o padrão. Use o botão Voltar para interromper. Os arquivos devem estar diretamente
na pasta, não em subpastas. A lista e os JSON são lidos ao iniciar a reprodução.

A reprodução depende dos formatos e codecs suportados pelo aparelho. A proporção
original é preservada. Com `ajustar: true`, a tela é preenchida e as bordas podem
ser cortadas; com `false`, a mídia inteira é mostrada e podem aparecer faixas pretas.

### Configuração da playlist

Para instruções detalhadas e exemplos, consulte o [guia dos arquivos JSON](./GUIA-ARQUIVOS-JSON.md).

Copie os modelos `config.json` e `ordenacaomidea.json` da raiz do projeto para
`Armazenamento principal/Outdoor Livre`, junto das mídias. Edite-os em UTF-8:

`config.json`:

```json
{
  "looping": true,
  "ajustar": true,
  "tempoImagem": 5
}
```

`looping: true` reinicia a playlist; com `false`, o aplicativo retorna à tela inicial
após a última mídia. `ajustar: true` preenche a tela sem distorcer imagens ou vídeos.
`tempoImagem` define em segundos quanto tempo cada imagem é exibida.
Se o arquivo estiver ausente ou inválido, o aplicativo usa os padrões `looping: true`,
`ajustar: false` e `tempoImagem: 5`. Um `tempoImagem` inválido também usa `5`.

`ordenacaomidea.json`:

```json
{
  "video.mp4": 1,
  "foto.jpg": 2
}
```

Escreva o nome completo de cada arquivo, incluindo extensão e letras maiúsculas ou
minúsculas, seguido de um número inteiro. A reprodução segue os números em ordem
crescente; arquivos com o mesmo número ficam em ordem alfabética. Mídias não listadas
vêm depois, em ordem alfabética. Se o arquivo não existir ou estiver vazio como `{}`,
todas as mídias seguem a ordem alfabética.

Nomes que não correspondem a arquivos na pasta são ignorados e registrados no log
do aplicativo. Um JSON inválido ou configuração desconhecida gera uma mensagem de
erro e impede o início da reprodução. Corrija o arquivo e toque em **Iniciar** novamente.

Para alterar a tela, edite os arquivos em `www/` e execute:

```bash
npx cap sync android
```

Depois, abra ou volte ao Android Studio e execute novamente o aplicativo:

```bash
npx cap open android
```

Se o Android Studio já estiver aberto, não é necessário fechá-lo. Sincronize com o Capacitor e execute o app novamente.

---

## 🔌 Adicionando recursos nativos

Alguns recursos, como câmera, notificações, localização e sistema de arquivos, precisam de plugins do Capacitor.

Exemplo de instalação do plugin de câmera:

```bash
npm install @capacitor/camera
npx cap sync android
```

Exemplo de uso:

```javascript
import { Camera, CameraResultType } from "@capacitor/camera";

const photo = await Camera.getPhoto({
  quality: 90,
  resultType: CameraResultType.Uri,
});

console.log(photo.webPath);
```

> Para plugins e APIs nativas, confira sempre a documentação correspondente à versão do Capacitor instalada.

---

## ➕ Criando novamente um projeto Capacitor

Se algum dia o projeto for reiniciado, os principais comandos usados foram:

### 1. Criar o projeto Node

```bash
npm init -y
```

### 2. Instalar Capacitor

```bash
npm install @capacitor/core @capacitor/android
npm install -D @capacitor/cli
```

### 3. Inicializar o Capacitor

```bash
npx cap init "Hello World" "com.jeferson.helloworld" --web-dir=www
```

### 4. Adicionar Android

```bash
npx cap add android
```

### 5. Sincronizar e abrir

```bash
npx cap sync android
npx cap open android
```

---

## 📦 Estrutura recomendada para mudanças

| Tipo de mudança | Onde fazer |
|---|---|
| Texto, botões e estrutura | `www/index.html` |
| Cores, fontes e layout | `www/styles.css` |
| Interações e lógica web | `www/script.js` |
| Nome ou identificador do app | `capacitor.config.json` |
| Permissões ou configurações Android específicas | Projeto em `android/` |
| Dependências do projeto | `package.json` |

---

## ⚠️ Atenção ao editar o Android nativo

A pasta `android/` pode receber customizações manuais. Porém, alguns arquivos são atualizados pelo Capacitor durante a sincronização.

Evite editar diretamente os arquivos copiados em:

```text
android/app/src/main/assets/public/
```

Essa pasta contém uma cópia de `www/` e pode ser substituída pelo próximo:

```bash
npx cap sync android
```

---

## 🛠️ Solução rápida de problemas

### O aplicativo não mostra as alterações

Execute novamente:

```bash
npx cap sync android
```

Depois, rode o app novamente no Android Studio.

### O projeto não encontra os pacotes

Na raiz do projeto, execute:

```bash
npm install
```

### O Android Studio não sincroniza

1. Confirme que o JDK exigido pelo Android Studio está instalado.
2. Aguarde a sincronização do Gradle terminar.
3. Verifique a conexão com a internet.
4. Se necessário, use **File > Sync Project with Gradle Files**.

### O Gradle reclama de caracteres não ASCII no caminho

Mensagem de erro:

```text
Your project path contains non-ASCII characters.
```

A pasta `D:\Programação` contém o caractere `ã`. Existem duas soluções:

1. **Recomendada:** mover o projeto para um caminho ASCII, como `D:\Projetos\HelloWorld`.
2. **Alternativa aplicada neste projeto:** manter o caminho atual e adicionar em `android/gradle.properties`:

```properties
android.overridePathCheck=true
```

Depois da alteração, sincronize o projeto no Android Studio usando **File > Sync Project with Gradle Files**.

### O plugin não funciona

Depois de instalar qualquer plugin, sempre sincronize:

```bash
npm install nome-do-plugin
npx cap sync android
```

---

## ✅ Resumo rápido

```bash
# 1. Editar os arquivos em www

# 2. Sincronizar com Android
npx cap sync android

# 3. Abrir no Android Studio
npx cap open android

# 4. Executar no emulador ou aparelho
```

Esse é o ciclo principal de desenvolvimento com Capacitor: **editar → sincronizar → executar → testar**.


*O código abaixo é para sincronizar arquivo do VS Code com o do celular

& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" push ".\ordenacaomidea.json" "/sdcard/Outdoor Livre/ordenacaomidea.json"

& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" push ".\config.json" "/sdcard/Outdoor Livre/config.json"