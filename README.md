# Лаборатори №12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

> Тайланг лабораторийн ажлын явцын commit-үүдтэй хамт шинэчилнэ.

## A. FSM диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin [hasCoin == false] / зоос авна, true
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно, false
    IDLE --> IDLE : turnCrank / үл тоомсорлоно, false
    IDLE --> IDLE : refill(n) [n > 0] / n бохь нэмнэ, true

    READY --> READY : insertCoin / нэмэлт зоос буцаана, false
    READY --> IDLE : ejectCoin / зоос буцаана, true
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргаж, зоосны төлөв цэвэрлэнэ, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь гаргана, true
    READY --> READY : refill(n) [n > 0] / n бохь нэмнэ, true

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана, false
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно, false
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно, false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / n бохь нэмнэ, true
```

`refill(n <= 0)` аль ч төлөвт `false` буцааж, машиныг өөрчлөхгүй. Диаграм дахь үндсэн шилжилтүүд 13, эхлэлийн шилжилтүүд 2 байна. READY төлөвөөс `turnCrank`-ийн хоёр guard нь хоёр тусдаа шилжилт.
