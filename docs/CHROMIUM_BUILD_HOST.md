# Preparar a máquina que compila o Chromium completo

O workflow de Chromium precisa de um runner Linux próprio. Ele não usa os runners hospedados comuns do GitHub, porque o checkout e o build do navegador completo exigem muito espaço e memória.

## Requisitos mínimos

- Linux x86-64 de 64 bits
- 8 GB de RAM como mínimo; 16 GB ou mais é recomendado
- 100 GB livres no disco usado por `$HOME/chromium`; 150–200 GB é mais confortável para checkout, caches e saída
- Conexão de internet estável para Git, depot_tools e gclient
- GitHub Actions runner atualizado com suporte ao runtime Node 24
- Usuário do runner com permissões de escrita em seu diretório pessoal e `sudo -n` autorizado para instalar as dependências na primeira compilação

Um notebook Windows/macOS não serve diretamente para esse job: a compilação precisa ocorrer em Linux x86-64.

## Registrar o runner

1. Abra [Configurações → Actions → Runners](https://github.com/768ull/Webview-Browser/settings/actions/runners).
2. Escolha **New self-hosted runner**.
3. Selecione Linux e x64.
4. Baixe e configure o runner com os comandos que o próprio GitHub mostra para esse repositório.
5. Na etapa de rótulos, adicione exatamente `chromium-builder`.
6. Deixe o runner online e configure-o como serviço para iniciar automaticamente.

O workflow procura os rótulos:

```text
self-hosted
linux
x64
chromium-builder
```

Não compartilhe nem publique o token temporário que o GitHub mostra durante o registro do runner.

## Preparar o sudo

Na primeira execução, o script chama:

```bash
sudo -n ./build/install-build-deps.sh --android
```

Configure o usuário do runner com autorização sudo sem senha para executar a instalação de dependências do Chromium, ou pré-instale as dependências e crie o marcador:

```bash
touch "$HOME/chromium/.android-build-deps-installed"
```

O marcador só deve ser criado depois que `build/install-build-deps.sh --android` terminar com sucesso.

## Armazenamento persistente

Por padrão, o checkout completo e as ferramentas ficam em:

```text
$HOME/chromium/
  depot_tools/
  src/
  .android-build-deps-installed
```

Não coloque esse diretório em uma pasta temporária apagada ao fim do job. Os builds seguintes reutilizam o checkout e os caches.

É possível escolher outro caminho criando a variável de repositório `CHROMIUM_ROOT` em Settings → Secrets and variables → Actions → Variables. O caminho precisa ser gravável pelo usuário do runner e ter o espaço livre exigido.

## Rodar o build

1. Abra a aba [Actions](https://github.com/768ull/Webview-Browser/actions).
2. Selecione **Webview Browser — Full Chromium Android**.
3. Use **Run workflow** na branch `main`.

A primeira execução baixa o código Chromium completo, aplica a marca Webview Browser, instala as dependências (se ainda não estiverem instaladas) e compila `chrome_public_apk`. A compilação inicial é demorada; execuções posteriores reutilizam o checkout.

Quando uma tag `v*` for enviada ao repositório, o mesmo workflow publica uma Release normal. Uma execução manual cria uma Pre-release de teste.

## Segredos de assinatura

O workflow continua usando os mesmos quatro GitHub Actions Secrets:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_PASSWORD`
- `KEY_ALIAS`

A chave precisa ser a mesma usada para assinar a instalação atual de `com.webviewbrowser`. Sem o mesmo certificado, o Android não permitirá instalar o APK como atualização do aplicativo já instalado.

## Limites da distribuição

O alvo aberto `chrome_public_apk` constrói o navegador Chromium inteiro e é documentado pelo projeto para desenvolvimento/testes locais. Ele não é o binário Google Chrome da Play Store e não inclui componentes proprietários do Google. O APK gerado é uma distribuição personalizada do código aberto Chromium para instalação direta e teste. Consulte os avisos de licença e os créditos de código aberto antes de redistribuir publicamente.
