> [!IMPORTANT]
> Apoie um ecossistema Android aberto: [keepandroidopen.org](https://keepandroidopen.org/) ·
> [Change.org — Stop Google from limiting APK file usage](https://www.change.org/p/stop-google-from-limiting-apk-file-usage)

# BikeTrackd

[English](README.md) | **Português (Brasil)**

[![Made in Brazil](https://selo.feitonobrasil.dev.br/en/custom/1x.svg?feito=%23232324&b=%23009440&r=%23ffcb00&a=%23302681&s=%23ffcb00&i=%23009440&l=%23302681)](https://feitonobrasil.dev.br)

Um ciclocomputador com velocímetro e rastreador GPS para Android. Feito com Jetpack Compose + Material 3, mapas MapLibre GL e Room — com mapas offline, gravação de sessões e modo headunit/quiosque.

[<img alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="240">](https://github.com/higorslva/biketrackd/releases/latest/download/app-fdroid-release.apk) [<img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" width="240">](https://f-droid.org/pt_BR/packages/com.biketrackd.app/)

<img src="docs/images/painel-paisagem.png" alt="Painel do BikeTrackd" width="760">

## Destaques

- **Velocímetro e painel** — velocidade em tempo real, dois layouts (Padrão e Instrumentos), bateria, inclinação, altitude, tempo, distância e proteção burn-in
- **Mapa GPS e navegação** — MapLibre GL com trilha, modo seguir, rotação, mapas offline e rota A→B via GraphHopper
- **Sessões e estatísticas** — gravação com elevação e tempo em movimento, detalhe da sessão em tela cheia com mapa, importação/exportação GPX, recordes e gráficos mensais
- **Bikes e manutenção** — bikes, peças, desgaste e alertas de manutenção
- **Lançador de apps** — abre apps do aparelho com grade de ícones configurável
- **Controles do aparelho e modo headunit** — brilho, volume, localização, não perturbe, bateria, quiosque reforçado, app de início e modo quiosque
- **E mais** — clima, unidades, orientação, temas, tamanho da fonte, português/inglês, barra lateral opcional e backup em JSON

## Documentação

A documentação completa está na [Wiki](https://github.com/higorslva/biketrackd/wiki) (em inglês):

- [Recursos e telas](https://github.com/higorslva/biketrackd/wiki/Features-and-Screens) · [Prints](https://github.com/higorslva/biketrackd/wiki/Screenshots)
- [Headunit e quiosque](https://github.com/higorslva/biketrackd/wiki/Headunit-and-kiosk) · [Referência das configurações](https://github.com/higorslva/biketrackd/wiki/Settings-Reference)
- [Build e releases](https://github.com/higorslva/biketrackd/wiki/Building-and-releases) · [Arquitetura](https://github.com/higorslva/biketrackd/wiki/Architecture)
- [Permissões e privacidade](https://github.com/higorslva/biketrackd/wiki/Permissions-and-Privacy) · [FAQ e solução de problemas](https://github.com/higorslva/biketrackd/wiki/FAQ-and-Troubleshooting)

## Build

```bash
./gradlew assembleDebug
```

Requer Android SDK 34, Kotlin 1.9.22 e Compose BOM 2024.06.00. Para builds reproduzíveis do F-Droid e o fluxo de release, veja [Build e releases](https://github.com/higorslva/biketrackd/wiki/Building-and-releases).

## Atribuição

Este app usa dados do OpenStreetMap, licenciados sob a [Open Database License (ODbL)](https://www.openstreetmap.org/copyright).

- **Dados do mapa** — © OpenStreetMap contributors
- **Tiles e estilo do mapa** — [OpenFreeMap](https://openfreemap.org/)
- **Roteamento** — [GraphHopper](https://graphhopper.com/)
- **Busca de cidades** — [Nominatim](https://nominatim.org/), um serviço da OpenStreetMap Foundation

O crédito do OpenStreetMap é exibido em todos os mapas e pode ser tocado para abrir as informações de licença.

## Licença

O código-fonte do BikeTrackd é licenciado sob a licença MIT.
