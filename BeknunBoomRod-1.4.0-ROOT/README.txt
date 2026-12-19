BeknunBoomRod 1.4.0

WYMAGANIA
- Serwer Paper kompatybilny z API 1.21.11
- Java 21

INSTALACJA
1. Zbuduj projekt poleceniem: mvn clean package
2. Skopiuj target/BeknunBoomRod-1.4.0.jar do folderu plugins serwera.
3. Uruchom ponownie serwer.

UŻYCIE
- /boomrod daje jednorazową specjalną wędkę (domyślnie dla OP).
- Trzymając ją w głównej ręce, kliknij PPM, celując w blok w zasięgu 45 bloków.
- W punkcie trafienia pojawia się efekt eksplozji bez niszczenia terenu.
- Gracze w promieniu 4 bloków mają ustawione zdrowie na 2 serca i zostają podpaleni.
- W miejscu trafienia pojawia się ogień 3x3 tam, gdzie podłoże i przestrzeń na to pozwalają.
- Wędka zużywa się po udanym trafieniu. Przy chybieniu pozostaje w ekwipunku.

GITHUB ACTIONS
Workflow .github/workflows/build.yml buduje JAR po pushu na main lub ręcznie.
Gotowy artefakt: BeknunBoomRod-JAR.
