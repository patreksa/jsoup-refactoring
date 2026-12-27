# Зависимости пакетов при обработке формы

Показаны только зависимости, участвующие в чтении полей и подготовке запроса. Стрелка идет от использующего пакета к используемому.

```mermaid
flowchart LR
    nodes["org.jsoup.nodes"] -->|FormElement использует Tag| parser["org.jsoup.parser"]
    nodes -->|поиск полей через Elements и Selector| select["org.jsoup.select"]
    nodes -->|создание пар через HttpConnection| helper["org.jsoup.helper"]
    nodes -->|Connection и Jsoup| core["org.jsoup"]
    nodes -->|SharedConstants и StringUtil| internal["org.jsoup.internal"]
    helper -->|реализация Connection| core
    select -->|поиск по Element| nodes
    parser -->|создание дерева| nodes
```

Сборщик находится в nodes. Зависимость от HttpConnection для создания пар перенесена из FormElement в FormDataCollector. Связи пакетов при этом сохранены.
