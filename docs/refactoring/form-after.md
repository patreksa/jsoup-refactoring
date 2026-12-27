# Обработка формы после рефакторинга

[FormElement](../../src/main/java/org/jsoup/nodes/FormElement.java) передает результат elements() в [FormDataCollector](../../src/main/java/org/jsoup/nodes/FormDataCollector.java).

```mermaid
classDiagram
    direction LR
    class Element {
        +attr(key) String
        +val() String
        +select(query) Elements
    }
    class FormElement {
        -linkedEls
        +elements() Elements
        +formData() List
        +submit() Connection
    }
    class Elements
    class KeyVal {
        <<interface>>
        +key() String
        +value() String
    }
    class HttpKeyVal {
        +create(key, value) HttpKeyVal
    }
    Element <|-- FormElement
    FormElement --> "0..*" Element : linkedEls
    FormElement ..> Elements : elements
    class FormDataCollector {
        -data
        +collect(controls) List
        -addControl(control)
        -addOptions(name, select)
        -add(name, value)
    }
    FormElement ..> FormDataCollector : передает поля
    FormDataCollector ..> Elements : обходит
    FormDataCollector ..> Element : читает значения
    FormDataCollector ..> HttpKeyVal : создает пары
    FormDataCollector --> "0..*" KeyVal : data
    FormElement ..> KeyVal : возвращает список
    KeyVal <|.. HttpKeyVal
```

Коллектор создается на время одного вызова. Он хранит упорядоченный список пар и сохраняет повторяющиеся имена. Метод addControl отбрасывает неподходящие поля и выбирает способ чтения значения. Метод addOptions обрабатывает список, включая случай без выбранных вариантов.

| Ответственность | [До](form-before.md) | После |
| --- | --- | --- |
| Поиск связанных полей | FormElement.elements | FormElement.elements |
| Отбор и чтение полей | FormElement.formData | FormDataCollector.addControl |
| Выбор вариантов | Вложенный цикл formData | FormDataCollector.addOptions |
| Создание пары | В нескольких ветках formData | FormDataCollector.add |
| Подготовка запроса | FormElement.submit | FormElement.submit |

KeyVal обозначает Connection.KeyVal, HttpKeyVal обозначает HttpConnection.KeyVal. Публичный тип результата, порядок полей и правила выбора сохранены.
