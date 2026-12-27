# Обработка формы до рефакторинга

Версия [d90d575](https://github.com/patreksa/jsoup-refactoring/blob/d90d57521d931db7bf7ee464a4c0a1a9293db088/src/main/java/org/jsoup/nodes/FormElement.java#L118-L155).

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
    FormElement ..> HttpKeyVal : создает пары
    FormElement ..> KeyVal : возвращает список
    KeyVal <|.. HttpKeyVal
```

FormElement наследует Element. Метод elements() объединяет поля из дерева и связанные с формой элементы. Метод formData() сам отбирает поля, проверяет типы, выбирает варианты и создает пары. KeyVal обозначает интерфейс Connection.KeyVal, а HttpKeyVal обозначает его реализацию HttpConnection.KeyVal.
