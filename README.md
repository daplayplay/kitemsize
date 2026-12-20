# K Item Size (Fabric 1.21.11)

Нажмите **K** в игре — откроется меню. Выберите любой предмет Minecraft и задайте размер от x1 до x5.
Размер применяется только к предметам, которые лежат на земле (выброшены). Настройки хранятся в `config/kitemsize.json`.

Мод клиентский: работает в одиночной игре и на серверах, видите увеличение только вы.

## Как собрать .jar

Нужен JDK 21 или новее и интернет.

    ./gradlew build          (Windows: gradlew.bat build)

Готовый файл: `build/libs/kitemsize-1.0.0.jar` (файл `-sources.jar` не нужен).
Положите его в `.minecraft/mods` вместе с Fabric Loader 0.20.1+ и Fabric API для 1.21.11.

Без установки Java: загрузите папку в репозиторий на GitHub, вкладка Actions → build → Artifacts.
