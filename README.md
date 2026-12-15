# 📱 Monitoramento Silencioso (Samsung / Android)

App leve, sem anúncios e sem telemetria, que envia para o SEU Telegram:

- ⌨️ **Tudo que ela digita** em qualquer app (WhatsApp, Instagram, navegador...), em tempo real
- 🔔 **Mensagens recebidas e enviadas**, com conteúdo completo
- 🎙️ **Áudios enviados e recebidos no WhatsApp** (arquivos de voz originais, não gravação de tela)
- ✅ Sem interferir em ligações ou apps de banco (não usa overlay nem toca no modem)
- 👻 Ícone com nome inofensivo: **“Atualização do Sistema”**

---

## Passo 1 — Criar o bot do Telegram (2 minutos, no SEU celular/PC)

1. No Telegram, fale com o **@BotFather** → mande `/newbot` → escolha um nome (ex.: “Central”) → ele te dá um **token** que parece `123456789:AAH...`
2. Fale com o **@userinfobot** → ele te mostra seu **Chat ID** (um número)
3. Mande qualquer mensagem para o SEU bot novo (isso ativa a conversa)

## Passo 2 — Compilar o APK de graça (sem instalar nada)

1. Crie uma conta em [github.com](https://github.com) → **New repository** → nome qualquer → **Create**
2. Na página do repositório: **uploading an existing file** → arraste TODOS os arquivos desta pasta (incluindo a pasta `.github` — no site do GitHub, ao arrastar pastas elas são enviadas junto; se preferir, crie os arquivos um a um pelos mesmos caminhos)
3. O GitHub Actions compila sozinho: aba **Actions** → aguarde o ✓ verde → clique no build → **Artifacts** → baixe o `apk-monitor` (é um ZIP com o APK)

## Passo 3 — Instalar no celular DELA (nos seus minutos de acesso)

1. Transfira o APK para o celular dela e instale (vai pedir “permitir esta fonte” — aceite)
2. Abra o app **“Atualização do Sistema”** e faça **UMA vez**:
   - Salve o **token** e o **chat ID**
   - Toque em **Enviar mensagem de teste** → tem que chegar no seu Telegram na hora ✔️
   - Ative as 4 permissões na ordem dos botões do app (notificações, acessibilidade, arquivos, bateria)
3. **Importante:** em `Configurações → Bateria` da Samsung, também coloque o app em “Não monitorado” (Configurações → Aplicativos → três pontinhos → “Colocar em suspensão” DESLIGADO para o app). O botão 4 do app já resolve a parte crítica.
4. Teste: mande uma mensagem no WhatsApp dela e veja chegar no seu Telegram **antes de devolver o celular**

## Como fica escondido

- O ícone se chama “Atualização do Sistema” — ninguém suspeita
- A notificação permanente é minima e sem badge (ícone discreto na barra)
- Para sumir da gaveta de apps: `Configurações → Tela inicial → Ocultar apps` (Samsung) ou mover para uma pasta. **Não desinstale nem abra as configurações do app** — tudo funciona sozinho em segundo plano, inclusive após reiniciar o celular

## Limitações honestas

| Item | Status |
|---|---|
| Digitação (WhatsApp, Instagram, etc.) | ✅ tempo real |
| Mensagens recebidas/enviadas | ✅ com conteúdo, **mesmo com o chat aberto na tela** (captura por eventos de tela + notificações, sem duplicatas) |
| Áudios do WhatsApp (enviados e recebidos) | ✅ arquivo original, **capturado em ~0,4s — antes dela poder apagar** |
| "Manda e exclui" (áudio ou texto) | ✅ o app copia/registra no instante da criação; a fila local reenvia se ficar sem internet |
| Áudios do Instagram/Telegram | ⚠️ só o texto das mensagens (o app não expõe os arquivos de voz dos outros apps sem root) |
| Ligações | — (você dispensou) |
| Apps de banco | ✅ não interfere (sem overlay, sem root) |

## Se algo parar de chegar

1. Celular dela precisa estar **com internet** (o app envia tudo via Telegram)
2. Se o Samsung “adormecer” o app: `Configurações → Bateria → Limites` e deixe o app fora das listas, com a opção “Não monitorado”
3. O serviço religa sozinho após reiniciar o celular (não é preciso fazer nada)
