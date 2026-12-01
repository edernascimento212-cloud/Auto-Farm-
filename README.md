# Auto Farm — L2 Horyu

Projeto Android nativo (Kotlin) para o Moto G86. Este repositório é separado do Radar do Mercado e do projeto Deriv.

## Estado atual
- Estrutura Android e serviço de acessibilidade inicial.
- Controles flutuantes: iniciar, parar e parada de emergência.
- Ainda NÃO implementados: calibração dos botões do jogo, detecção confiável do HP do monstro, sequência de ataque/Vampiric, poções automáticas e troca imediata de alvo ao chegar a HP zero.
- O botão Iniciar permanece em modo seguro e não envia toques até essas funções serem concluídas e testadas.

## Compilação
O workflow do GitHub Actions gera um APK de depuração a cada push na branch `main`.

## Permissões no Android
É necessário permitir sobreposição e ativar o serviço em Acessibilidade. O Android pode limitar serviços e automações quando a tela está desligada; isso precisa ser validado no aparelho.
