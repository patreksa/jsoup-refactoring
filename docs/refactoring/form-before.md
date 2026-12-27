# Обработка формы до рефакторинга

Версия [d90d575](https://github.com/patreksa/jsoup-refactoring/blob/d90d57521d931db7bf7ee464a4c0a1a9293db088/src/main/java/org/jsoup/nodes/FormElement.java#L118-L155).

![Диаграмма классов](form-before.png)

[Редактируемый файл draw.io](jsoup-uml.drawio)

FormElement наследует Element. Метод elements() объединяет поля из дерева и связанные с формой элементы. Метод formData() сам отбирает поля, проверяет типы, выбирает варианты и создает пары. KeyVal обозначает интерфейс Connection.KeyVal, а HttpConnection.KeyVal обозначает его реализацию HttpConnection.KeyVal.
