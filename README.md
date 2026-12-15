# Практическая работа № 5 · Контейнеризация тайм-трекера

Тарасов Никита Алексеевич, ЭПБО-01-25 · Тема 25

[Журнал GitHub Actions](https://github.com/nikitahala/Architecture_5/actions/workflows/docker.yml) · [Сценарий проверки](demo.sh)

## Быстрая проверка на Linux

Нужны Docker Engine и доступ к Docker Hub и Maven Central. Из корня проекта выполните `sh demo.sh`. Сценарий запускает тесты в отдельном контейнере, проверяет пользователя и состав образа, измеряет время задачи Review и проверяет ненулевой результат в двух форматах.

## Команды по шагам

```sh
docker build --target build -t tracker:tests .
docker run --rm tracker:tests
docker build -t tracker:local .
docker run --rm -it -e TZ=Europe/Moscow tracker:local
```

Введите `start Код`, через несколько секунд — `stop`, затем `report`, `csv` и `exit`. Для диапазона дат используйте `report 2026-12-01 2026-12-31`. Прототип читает команды из стандартного ввода. В пакетном режиме используйте -i без -t. Аргументы после имени образа передаются в main через ENTRYPOINT, но программа не требует параметров запуска. Сеансы хранятся в памяти до выхода.

## Состав образа

Стадия build содержит Maven 3.9.9 и Temurin JDK 17. Команда clean package запускает JUnit Jupiter 5.11.4 и упаковывает Apache Commons CSV 1.10.0 в JAR с помощью Maven Shade. Финальная стадия использует Temurin JRE 17 и копирует из сборки только tracker.jar. UID 10001 не имеет прав root. Исходники, тесты, Maven и кеш зависимостей остаются на стадии build.

Без Docker можно выполнить `mvn clean package` и `java -jar target/time-tracker-1.1.0.jar` с JDK 17 и Maven 3.9.

## Что проверить в журнале

В GitHub Actions откройте Docker verification → verify → Build, test and run the timer. Если автоматического запуска нет, выберите Run workflow на ветке main. При успешной проверке журнал содержит 68 тестов без ошибок, файл tracker.jar, строку Review с количеством секунд и CSV с той же задачей.
