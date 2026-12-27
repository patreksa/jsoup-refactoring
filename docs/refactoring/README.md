# Лабораторная работа по рефакторингу jsoup

Исходный проект [jhy/jsoup](https://github.com/jhy/jsoup/tree/d90d57521d931db7bf7ee464a4c0a1a9293db088). Лицензия [MIT](../../LICENSE).

- [Диаграммы классов в draw.io](jsoup-uml.drawio)
- [Диаграмма пакетов](packages.md)
- [Диаграмма классов до](form-before.md)
- [Диаграмма классов после и сравнение](form-after.md)
- [Анализ и исправления](https://github.com/patreksa/jsoup-refactoring/issues?q=is%3Aissue)

## Проверки

Для запуска нужны JDK 21 и Maven. Выполнить из корня проекта.

```sh
mvn "-Dtest=FormDataRefactoringTest,ParserLockRefactoringTest" test
```

[Форма](../../src/test/java/org/jsoup/nodes/FormDataRefactoringTest.java) — 10 проверок. Включены пустые значения, исключенные поля, выбор одного и нескольких вариантов и порядок повторяющихся имен. CountingInput проверяет одно чтение активного поля и отсутствие вызовов для отключенного.

[Парсер](../../src/test/java/org/jsoup/parser/ParserLockRefactoringTest.java) — 9 проверок. CountingBuilder считает обращения для документов, фрагментов и атрибутов. После исключения другой поток должен успешно завершить следующий разбор.

Обе серии запускались на исходной версии и после рефакторинга. Все 19 проверок прошли. При полном запуске в локальной среде возникала ошибка соединения с локальным тестовым сервером.
