CaseClient (Fabric 1.20.1)
==========================
BUDOWANIE
 1. Zainstaluj JDK 17 oraz Gradle 8.5+ (albo skopiuj gradlew + folder gradle/ z szablonu fabric-example-mod).
 2. W tym folderze:  gradle build   (lub ./gradlew build)
 3. Gotowy plik: build/libs/CaseClient-1.0.0.jar -> do folderu mods
 4. Potrzebny: Fabric Loader + Fabric API dla 1.20.1.

UŻYCIE
 Prawy Shift          - menu (motywy, przełączniki HUD)
 /CaseClient nagraj <klawisz>   - ustaw klawisz start/stop nagrywania (bez argumentu: przełącz nagrywanie)
 /CaseClient zacznij <klawisz>  - ustaw klawisz odtwarzania
 /CaseClient stop <klawisz>     - ustaw klawisz zatrzymania (bez argumentu: zatrzymaj teraz)
 /CaseClient start [ilość]      - odtwórz nagranie: 10, 1/10 albo infinity
 /CaseClient powtorz <ilość>    - zapamiętaj liczbę powtórzeń dla klawisza "zacznij"

BEZ INSTALOWANIA NICZEGO: wrzuć ten folder na GitHub (nowe repo) -> zakładka Actions -> Build CaseClient -> Artifacts -> CaseClient-jar (zawiera .jar do modów).
