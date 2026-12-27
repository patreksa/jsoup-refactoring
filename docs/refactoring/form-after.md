# Обработка формы после рефакторинга

[FormElement](../../src/main/java/org/jsoup/nodes/FormElement.java) передает результат elements() в [FormDataCollector](../../src/main/java/org/jsoup/nodes/FormDataCollector.java).

![Диаграмма классов](form-after.png)

[Редактируемый файл draw.io](jsoup-uml.drawio)

Коллектор создается на время одного вызова. Он хранит упорядоченный список пар и сохраняет повторяющиеся имена. Метод addControl отбрасывает неподходящие поля и выбирает способ чтения значения. Метод addOptions обрабатывает список, включая случай без выбранных вариантов.

| Ответственность | [До](form-before.md) | После |
| --- | --- | --- |
| Поиск связанных полей | FormElement.elements | FormElement.elements |
| Отбор и чтение полей | FormElement.formData | FormDataCollector.addControl |
| Выбор вариантов | Вложенный цикл formData | FormDataCollector.addOptions |
| Создание пары | В нескольких ветках formData | FormDataCollector.add |
| Подготовка запроса | FormElement.submit | FormElement.submit |

KeyVal обозначает Connection.KeyVal, HttpConnection.KeyVal обозначает HttpConnection.KeyVal. Публичный тип результата, порядок полей и правила выбора сохранены.
