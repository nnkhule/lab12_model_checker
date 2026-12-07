# Лаборатори №12: Загварт суурилсан тест ба мини model checker

F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

**Оюутан:** Б. Энхбаяр  
**Оюутны код:** B232270018

### Орчны хувилбарын гаралт

`java -version`:

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (mixed mode, sharing)
```

`mvn -version`:

```text
Apache Maven 3.9.15 (98b2cdbfdb5f1ac8781f537ea9acccaed7922349)
Maven home: C:\Program Files\apache-maven-3.9.15
Java version: 21.0.5, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-21.0.5.11-hotspot
Default locale: en_US, platform encoding: UTF-8
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

Энэ орчинд `java -version` ба Maven-ийн ашиглаж буй Java хувилбар өөр байгааг дээрх гаралт харуулж байна.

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

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| 1 | Эхлэл | `new GumballMachine(3)` | `n > 0` | IDLE | `constructorWithGumballsStartsIdle` |
| 2 | Эхлэл | `new GumballMachine(0)` | `n == 0` | SOLD_OUT | `constructorWithoutGumballsStartsSoldOut` |
| 3 | IDLE | `insertCoin` | — | READY | `idleInsertCoinMovesToReady` |
| 4 | IDLE | `ejectCoin` | — | IDLE | `idleEjectCoinIsIgnored` |
| 5 | IDLE | `turnCrank` | — | IDLE | `idleTurnCrankIsIgnored` |
| 6 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillAddsGumballs` |
| 7 | READY | `insertCoin` | — | READY | `readyInsertCoinReturnsExtraCoin` |
| 8 | READY | `ejectCoin` | — | IDLE | `readyEjectCoinReturnsToIdle` |
| 9 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyTurnCrankWithMoreThanOneGumballReturnsToIdle` |
| 10 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyTurnCrankWithLastGumballMovesToSoldOut` |
| 11 | READY | `refill(n)` | `n > 0` | READY | `readyRefillAddsGumballsAndKeepsReadyState` |
| 12 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutInsertCoinReturnsCoin` |
| 13 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutEjectCoinIsIgnored` |
| 14 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutTurnCrankIsIgnored` |
| 15 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillReturnsToIdle` |

`refill(n <= 0)`-ийн өөрчлөлтгүй, `false` үр дүнг `refillRejectsNonPositiveAmountWithoutChangingMachine` тусад нь шалгана. `results/mvn-test-B.txt`-ийн үр дүн: **16 тест, 0 алдаа, BUILD SUCCESS**. Эдгээр тест сонгосон бэлтгэлтэй шилжилтүүдийн үр дүн, буцах утга болон бохины тоолуурыг баталж байна. Харин дурын урт дарааллын бүх инвариантыг батлахгүй; сүүлийн бохь зарах тест `hasCoin`-ийн инвариантыг шалгаагүй тул бүх шилжилтийн тест ногоон хэвээр үлдэж болно.

## C. Bounded model checker

`ExplorerTest` нь `[insertCoin, ejectCoin, turnCrank, refill(2)]` дөрвөн event-ийн 0–5 урттай бүх дарааллыг эхний бохины `[0, 1, 3]` тоо тус бүрээр шинжилсэн. `results/checker-bug.txt`-д **4095 гүйцэтгэл**, **196 инвариант зөрчсөн дараалал** гэж бүрэн хайлтын дүн гарсан. Хамгийн богино сөрөг жишээ: эхний бохь `1`, дараалал `[insertCoin, turnCrank]`, зөрчил `I3 (hasCoin iff state == READY)`.

B хэсгийн тестүүд энэ жишээг алдсан. Тэд READY-с сүүлийн бохийг гаргахад `SOLD_OUT`, бохины үлдэгдэл 0, гаргасан бохины тоо 1 болсныг шалгасан ч `hasCoin` худал болсон эсэхийг шалгаагүй. Тэгэхээр шилжилтийн сонгосон үр дүн зөв байсан ч төлөв ба өгөгдлийн талбарын холбоо зөрчигдөхийг ерөнхий инвариантын хайлт илрүүлэв.

## D. Алдааг засах

### D1. Регресс тест, засварын өмнө

`regressionLastGumballMustClearCoinFlag` нь сөрөг жишээг JUnit тестээр давтаж, сүүлийн бохийг гаргасны дараа `hasCoin == false` байх ёстойг шалгана. Засвар хийхээс өмнөх `results/mvn-test-regression-red.txt` гаралт: **17 тест, 1 failure**; assertion нь `expected: <false> but was: <true>` гэж унасан.
