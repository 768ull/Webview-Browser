# Assinatura do APK Webview Browser — Chromium completo

O APK principal é compilado a partir do código-fonte completo do Chromium para Android, usando o alvo `chrome_public_apk`. O workflow não usa o projeto Gradle/Kotlin antigo como produto final.

## Segredos de assinatura

A chave privada fica fora do Git: o arquivo keystore e as senhas são armazenados como GitHub Actions Secrets.

Os quatro secrets existentes são:

| Nome | Valor |
| --- | --- |
| KEYSTORE_BASE64 | Conteúdo Base64 do arquivo JKS |
| KEYSTORE_PASSWORD | Senha do keystore |
| KEY_PASSWORD | Senha da chave privada |
| KEY_ALIAS | Alias da chave |

Não publique o keystore, Base64 ou senhas. Mantenha um backup offline seguro e use a mesma chave em todas as atualizações do aplicativo.

## Compatibilidade de atualização

O Chromium é compilado com o ID Android `com.webviewbrowser`, igual ao pacote do aplicativo anterior. A assinatura também deve usar o mesmo certificado que foi usado no APK instalado. Se o pacote ou o certificado forem diferentes, o Android não aceitará o APK como atualização do aplicativo existente.

O workflow valida o keystore com `keytool` antes de assinar.

## Esquemas de assinatura

Depois de compilar o APK Chromium, o workflow aplica `zipalign` e usa `apksigner` para gerar:

- V1 (JAR signing)
- V2
- V3
- V4, em um arquivo separado `.apk.idsig`

A verificação de V1 é feita também no intervalo de API anterior ao Android 7 para confirmar que a assinatura JAR foi incluída. V2 e V3 são verificadas no APK; V4 é verificada fornecendo o arquivo `.idsig` correspondente.

## Workflow

Arquivo: `.github/workflows/android-release.yml`

O workflow chama **Webview Browser — Full Chromium Android** e exige um runner self-hosted com os rótulos:

```text
self-hosted
linux
x64
chromium-builder
```

Para preparar o runner, siga [CHROMIUM_BUILD_HOST.md](CHROMIUM_BUILD_HOST.md).

Para executar manualmente: Actions → Webview Browser — Full Chromium Android → Run workflow.

Para publicar uma versão oficial, envie uma tag:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Execuções manuais criam uma Pre-release de teste; tags `v*` publicam Releases normais.

## Segurança

O GitHub não permite recuperar o valor original de um secret depois que ele foi salvo. Mantenha uma cópia offline segura do JKS e das senhas. Se a chave for perdida, atualizações normais com a mesma identidade de assinatura podem ficar inviáveis.
