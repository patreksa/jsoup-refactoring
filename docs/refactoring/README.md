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
mvn "-Dtest=FormDataRefactoringTest,ParserLockRefactoringTest,RefactoringIntegrationTest" test
```

[Форма](../../src/test/java/org/jsoup/nodes/FormDataRefactoringTest.java) — 10 проверок. Включены пустые значения, исключенные поля, выбор одного и нескольких вариантов и порядок повторяющихся имен. CountingInput проверяет одно чтение активного поля и отсутствие вызовов для отключенного.

[Парсер](../../src/test/java/org/jsoup/parser/ParserLockRefactoringTest.java) — 9 проверок. CountingBuilder считает обращения для документов, фрагментов и атрибутов. После исключения другой поток должен успешно завершить следующий разбор.

## Проверка числа вызовов

Обе проверки используют тестовые объекты со счётчиками. Проверяется взаимодействие между объектами, в том числе отсутствие лишних вызовов. Библиотека для создания моков не требуется.

| Проверка | Как устроен тестовый объект | Что проверяет тест |
| --- | --- | --- |
| [Форма](../../src/test/java/org/jsoup/nodes/FormDataRefactoringTest.java#L58-L82) | CountingInput заменяет val(), увеличивает calls и возвращает sample | У активного поля ровно 1 вызов, у отключённого 0. В результат попадает sample |
| [Парсер](../../src/test/java/org/jsoup/parser/ParserLockRefactoringTest.java#L35-L39) | CountingBuilder перехватывает вызовы построителя дерева и считает их отдельно | parseAttributes вызывается 1 раз, parse для целого документа 0 раз. Получен атрибут id=x |
| [Восстановление после ошибки](../../src/test/java/org/jsoup/parser/ParserLockRefactoringTest.java#L62-L94) | CountingBuilder при первом вызове выбрасывает исключение | Другой поток получает текст ok за 5 секунд. Всего 2 обращения к построителю |

## Интеграционные тесты

[RefactoringIntegrationTest](../../src/test/java/org/jsoup/integration/RefactoringIntegrationTest.java) проверяет совместную работу нескольких частей библиотеки без внешнего сервера.

1. HTML → форма → POST. Проверяются итоговый URL, метод, заголовок сессии, данные и отсутствие изменения исходной сессии.
2. Изменение дерева → повторная подготовка запроса. Проверяется порядок нескольких значений, сохранение внешнего поля и независимость первого запроса.
3. Разбор фрагмента → вставка в таблицу → CSS-поиск. Проверяются выбранная ячейка, её сосед и позиция в исходном HTML.
4. Разбор атрибутов → сериализация HTML → повторный разбор → запрос. Проверяется сохранение значения с амперсандом и единственной пары данных.

Все 23 проверки прошли на исходном коммите d90d575 и после рефакторинга. Для проверки исходной версии добавлены только эти три тестовых файла. При запуске всего набора jsoup на Windows возникает ошибка локального сетевого соединения, которая воспроизводится и в исходной версии.

## Материалы для защиты

- [Сравнение обработки формы](form-after.md) и [диаграмма до изменений](form-before.md).
- [Схема зависимостей пакетов](packages.md) и [редактируемая версия диаграмм классов](jsoup-uml.drawio).
- [Неприличная демонстрация](https://github.com/patreksa/jsoup-refactoring/issues/11). Для примера с Attributes важны оба шага: перенос записи и фактическое закрытие массивов.
- [Группы данных](https://github.com/patreksa/jsoup-refactoring/issues/12). В четвёртом исправлении три флага заменены именованным режимом обхода.
- [Одержимость элементарными типами](https://github.com/patreksa/jsoup-refactoring/issues/13). Режимы обработки ссылок и тайм-аут представлены отдельными типами.
- [Завистливые функции](https://github.com/patreksa/jsoup-refactoring/issues/16), [Цепочки сообщений](https://github.com/patreksa/jsoup-refactoring/issues/17), [Классы данных](https://github.com/patreksa/jsoup-refactoring/issues/18), [Стрельба дробью](https://github.com/patreksa/jsoup-refactoring/issues/19), [Магические константы](https://github.com/patreksa/jsoup-refactoring/issues/20).
