[English](README.md) | **Русский**

> [!WARNING]
> Это порт, на 100% сгенерированный искусственным интеллектом (так называемый «слоп порт»). Это неофициальная и находящаяся в разработке попытка портировать мод Fossils & Archeology: Revival на Minecraft 1.21.1, созданная с активным использованием инструментов ИИ для написания кода, а не написанная вручную оригинальной командой разработчиков. Данная версия является экспериментальной, не связана с оригинальной командой Fossils & Archeology и не одобрена ею, а также не является стабильным релизом. Хоть основная часть геймплея и была протестирована, ожидайте наличия ошибок, критических изменений (ломающих совместимость) и странностей, сгенерированных ИИ.
>
> Этот порт в основном базируется на [другом форке NeoForge 1.21.1](https://github.com/BM-Velvet/FossilsArcheologyRevival-1.21.1), и большая часть его кода взята именно оттуда. Сам процесс портирования заключается в интеграции изменений из исходной кодовой базы [оригинальной версии 10.0.0.5](https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival/tree/1.20.1).
>
> Этот мод был собран на скорую руку исключительно для игры с друзьями в ожидании обновления официального мода до современных версий Minecraft. Если вы хотите получить качественный и поддерживаемый игровой опыт, пожалуйста, дождитесь официального релиза Fossils & Archeology: Revival и используйте его вместо этого порта.

# Сборка (NeoForge 1.21.1)

Чистая копия только файлов, необходимых для сборки мода (только NeoForge; `fabric/`, `forge/`, кэши Gradle/Loom и результаты прошлых сборок не включены).

## Требования

- **JDK 21** (Minecraft 1.21.1 требует Java 21).
- Интернет для первой сборки: Gradle 8.14 и зависимости скачиваются автоматически (кэш в `~/.gradle`).

## Сборка

Из корня проекта (Windows, cmd/PowerShell):

```bat
gradlew.bat :neoforge:build
```

Готовый мод появится в:

```text
neoforge/build/libs/fossil-neoforge-1.21.1-10.0.0.5.jar
```

Если нужен только jar без полного `build` (быстрее):

```bat
gradlew.bat :neoforge:remapJar
```

Первая сборка долгая (Loom скачивает и подготавливает Minecraft/NeoForge и маппинги), последующие — быстрые.

Если сборка падает на резолве зависимостей (`Failed to list versions for net.fabricmc:fabric-loader`, `maven.glitchfiend.com` / таймаут `modmaven.dev`), повторите команду с флагом `--offline` (при уже прогретом кэше `~/.gradle`):

```bat
gradlew.bat :neoforge:build --offline
```

## Запуск для отладки

```bat
gradlew.bat :neoforge:runClient     :: клиент
gradlew.bat :neoforge:runServer     :: сервер
```

## Структура

```text
build.gradle, settings.gradle, gradle.properties   — корневая конфигурация (Architectury + Loom)
gradlew, gradlew.bat, gradle/wrapper/              — Gradle wrapper 8.14
common/                                            — общий код мода (src/main + src/generated/resources)
neoforge/                                          — NeoForge-модуль (src/main, build.gradle, gradle.properties)
res/                                               — локальные jar-зависимости, подключаемые из build.gradle:
  architectury-13.0.12-neoforge.jar
  geckolib-neoforge-1.21.1-4.9.6.jar
  morehitboxes-neoforge-1.21.1-1.9.4-alpha.jar
  TerraBlender-neoforge-1.21.1-4.1.0.8.jar
```

Папку `res/` и файлы `common/src/generated/resources` удалять нельзя — они напрямую используются в `build.gradle` (`rootProject.file("res/...")`, `resources.srcDir`).

## Примечания

- Собираются только подпроекты `common` и `neoforge` (см. `settings.gradle`).
- В `build.gradle` временно исключены из компиляции непортированные интеграции (`compat/emi`, `jei`, `rei`, `carryon`, `farmers` в `common`; `compat/**`, `tests/**` в `neoforge`) — на сборку это не влияет.
- Пересборка ресурсов датагена (не обязательна для обычной сборки): `gradlew.bat :neoforge:runData`.
- Лицензия проекта — см. `LICENSE`.

---

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/60d56d428638faadb75263e2ca41553838758783.jpeg" alt="Banner"/>
</p>
<p align="center">
  <a href="https://discord.gg/fossils-archaeology-revival-252498968695537664">
    <img src="https://dcbadge.limes.pink/api/server/fossils-archaeology-revival-252498968695537664" alt="Discord"/>
  </a>
  <a href="https://twitter.com/FossilsRevival">
    <img src="https://img.shields.io/twitter/follow/fossilsrevival?style=for-the-badge&logo=x&label=TWITTER" alt="Twitter"/>
  </a>
  <a href="https://www.youtube.com/@FossilsAndArcheology">
    <img src="https://img.shields.io/youtube/channel/subscribers/UCeO0YnK5lTmPTGSLOhK-hgA?style=for-the-badge&logo=youtube&label=Youtube" alt="Youtube"/>
  </a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/fossils">
    <img src="http://cf.way2muchnoise.eu/full_223908_downloads.svg" alt="Curseforge Downloads"/>
  </a>
  <a href="https://modrinth.com/mod/fossils-and-archeology-revival">
    <img src="https://img.shields.io/modrinth/dt/IJY7IqPP?style=for-the-badge&label=MODRINTH&color=1BD96A" alt="Modrinth Downloads"/>
  </a>
</p>

[Imgur album of current and past banners](http://imgur.com/a/hBe0h)

## Wikis

[User Wiki](https://fossilsarcheology.wiki.gg/wiki/Fossils_and_Archeology_Wiki)

[Developer Wiki](https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival/wiki)

## Current Fossils and Archeology Revival Contributors

###### Programmers

[DarkPred](https://github.com/DarkPred)

###### Texture/Model Artists

[DDinoDan](https://www.instagram.com/ddinodan_/profilecard/), Dipple_Effect, Javaraptor, SealManVI, Totemaster

###### Animators

Dafall, Indominator, MrDinosaurFan, TotallyNotAHobo

###### Audio Artists

Dipple_Effect

###### Builders

Robberto08

###### Other

Thylaconical

###### Language Contributors

Natalia_Bloom (Bulgarian), TillusoryZenos (Chinese Simplified), Roda (Chinese Traditional), Oliverous (Czech), Wietse Dekker, bananapowers01, Tim Versteeg (Dutch), BryanDev45 (French), legoaggelos (Greek), DarkPred (German), Matyi, Phymarton (Hungarian), Aang (Icelandic), BlackstarKitty (Indonesian), MegaRaptorch (Italian), Yamazaki (Japanese), SaitoYang (Korean), Timotheus (Latin), bananapowers01 (Pirate English), Kubar0207, AdrianBrzek, Kosiara67 (Polish), MiguelPinto (Portuguese), Capivara, Presinha, Chrysocyon, MiguelPinto, Kodii (Portuguese Brazilian), Eviort, B0berchek (Russian), Stefan Makrin (Serbo-Croatian), EnderPro, Deter, Aguu21 (Spanish), Brunito (Spanish, Argentina), Thelgend92 (Swedish), Og-flyer (Turkish), jafarov.said90 (Ukrainian)

## Past Fossils and Archeology Revival Contributors

###### Programmers

[Shadowbeast007](https://github.com/Shadowbeast), [Microjunk](https://github.com/Microjunk), [4f6f3b](https://github.com/4f6f3b), [Totara](https://github.com/TotaraStudios), [Cannibal Vox](https://github.com/CannibalVox), [Roomon1](https://github.com/Roomon1), [JTGhawk137](https://github.com/JTGhawk137), [Alexthe666](https://github.com/Alex-the-666), [iLexiconn](https://github.com/iLexiconn), [gegy1000](https://github.com/gegy1000), [tmvkrpxl0](https://github.com/tmvkrpxl0)

###### Texture/Model Artists

[tyranno66](https://github.com/tyranno66), [Chellre](https://github.com/Chellre), ExDragonith, Raptorfarian, [Bluestreak52](https://github.com/Bluestreak52), Coldrake, Lindstheginj/ASDFGirl, Totemaster

###### Audio Artists

whitejoshman, Nanotyrano

###### Builders

Robberto08, Toastlord

###### Language Contributors

Octo-Docto (Spanish), [Gusanito](https://github.com/Gusanito) (Spanish), Roody, DragonH (Dutch), Retro_King (German), Cronosus (Czech), [crafteverywhere](https://github.com/crafteverywhere), [sb023612](https://github.com/sb023612), oldjunyi (Simplified Chinese), Adaptivity, fewizz (Russian), LeGribouilleur (French), utoc123, dy126800, lalaladinosaur (Korean), Al-Myr, SteveOriginal (Portuguese), Mirach (Polish)

###### Special Thanks

Flammarilva (original mod creator) and the rest of Team July.

The early Fossils Revival team (Shadowbeast007, Microjunk, Tyranno66, 4f6f3b).
