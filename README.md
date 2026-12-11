# ✈️ Airport Check-in & Boarding System

OOP 課程期末分組專題：機場報到與登機系統（Java）

## 專案簡介

本系統管理旅客從**訂位 → 報到 → 劃位 → 託運行李 → 產生登機證 → 登機**的完整流程，並即時更新旅客狀態。

旅客狀態流程：

```
BOOKED（已訂位） → CHECKED_IN（已報到） → BOARDED（已登機）
```

## 系統功能

| 功能 | 說明 | 負責 |
|---|---|---|
| 航班管理 | 新增航班（自動產生座位）、修改登機門、延誤、取消航班、CSV 存檔與讀取；GUI 和文字選單都能操作 | 成員2 |
| 旅客與訂位 | 狀態轉換（不能跳步驟）、取消訂位（已報到不能取消） | 成員3 |
| 座位 | 經濟艙、豪華經濟艙、商務艙；佔位與釋放；各艙等的行李額度、登機順序、超重費 | 成員4 |
| 報到與行李 | 櫃台報到（45 分截止，可託運）、線上報到（60 分截止，不能託運）；超重費、32kg 上限 | 成員5 |
| 登機證與登機 | 列印登機證、登機檢查、登機截止、登機順序、未登機名單 | 成員6 |
| 介面與整合 | GUI（4 個分頁）、文字版選單、統計報表、報到頁的空位查詢 | 成員1 |

## 組員分工

| 成員 | 姓名 | 負責模組 | 負責檔案 |
|---|---|---|---|
| 成員1 | Elly | 組長／系統整合／GUI | `AirportSystem.java`、`gui/AirportGUI.java`、`service/AirportData.java` |
| 成員2 | Jiaxun | 航班 | `Flight.java`、`FlightCsvManager.java`、UML |
| 成員3 | Jacob | 旅客與訂位 | `Passenger.java`、`PassengerStatus.java`、`Booking.java` |
| 成員4 | Cxinhhhhh | 座位 | `Seat.java`、`EconomySeat.java`、`PremiumEconomySeat.java`、`BusinessSeat.java`、`SeatClass.java` |
| 成員5 | Liang | 報到與行李 | `CheckInService.java`、`AbstractCheckInService.java`、`CounterCheckInService.java`、`OnlineCheckInService.java`、`Baggage.java`、`CheckInException.java` |
| 成員6 | Yifan | 登機證與登機 | `BoardingPass.java`、`Printable.java`、`BoardingService.java`、`BoardingException.java` |

## 資料夾結構

```
airport-checkin-system/
├── README.md
├── .gitignore
├── src/
│   ├── AirportSystem.java              # 文字版選單（備案）
│   ├── gui/
│   │   └── AirportGUI.java             # 圖形介面：Flights / Check-in / Boarding / Report
│   ├── model/                          # 資料類別
│   │   ├── Flight.java                 # 航班
│   │   ├── Seat.java                   # 抽象類別：座位
│   │   ├── EconomySeat.java            # 經濟艙座位
│   │   ├── PremiumEconomySeat.java     # 豪華經濟艙座位
│   │   ├── BusinessSeat.java           # 商務艙座位
│   │   ├── SeatClass.java              # enum：艙等
│   │   ├── Passenger.java              # 旅客
│   │   ├── PassengerStatus.java        # enum：旅客狀態
│   │   ├── Booking.java                # 訂位
│   │   ├── Baggage.java                # 行李（實作 Printable）
│   │   ├── BoardingPass.java           # 登機證（實作 Printable）
│   │   └── Printable.java              # 介面：可列印
│   └── service/                        # 功能類別
│       ├── CheckInService.java         # 介面：報到
│       ├── AbstractCheckInService.java # 抽象類別：共同的報到流程
│       ├── CounterCheckInService.java  # 櫃台報到
│       ├── OnlineCheckInService.java   # 線上報到
│       ├── CheckInException.java       # 報到失敗的例外
│       ├── BoardingService.java        # 登機、登機順序、未登機名單
│       ├── BoardingException.java      # 登機失敗的例外
│       ├── FlightCsvManager.java       # 航班 CSV 存檔與讀取
│       └── AirportData.java            # 系統資料（GUI 和文字版共用）
└── docs/
    ├── uml/                            # UML 類別圖（class-diagram.png / .svg / .mmd）
    ├── test/                           # 測試紀錄與截圖
    ├── slides/                         # 簡報
    └── report/                         # 書面報告
```

### 一次報到會經過哪些類別

```
AirportGUI
 └→ CheckInService.checkIn()            （AbstractCheckInService 定義流程）
     ├→ Flight.findSeat()                找座位
     ├→ Seat.isAvailable() / occupy()    檢查並佔位
     ├→ Passenger.checkIn()              改狀態
     └→ new BoardingPass()               產生登機證
```

## OOP 概念對照

| 概念 | 用在哪裡 |
|---|---|
| 封裝 | 所有屬性都是 private；Passenger 的狀態只能透過 `checkIn()`、`board()` 修改，不能跳步驟 |
| 繼承 | 三種座位繼承 Seat；兩種報到繼承 AbstractCheckInService；兩種例外繼承 Exception |
| 抽象 | Seat、AbstractCheckInService 是抽象類別，不能直接 new |
| 多型 | 三種座位對 `getFreeBaggageKg()`、`getBoardingPriority()`、`getOverweightFeePerKg()` 回傳不同結果；GUI 用同一個 `checkIn()` 呼叫兩種報到方式 |
| 介面 | CheckInService（兩種報到）、Printable（登機證和行李條） |
| 例外處理 | 報到失敗丟 CheckInException、登機失敗丟 BoardingException，GUI 用 try-catch 顯示原因 |

### 設計理由（Q&A 用）

- **為什麼 CheckInService 是介面？** 櫃台和線上報到的規則不同，但對 GUI 來說操作一樣。用介面之後，GUI 不用寫 if-else 判斷，未來要加「自助報到機」只要多寫一個類別。
- **為什麼還有 AbstractCheckInService？** 兩種報到的檢查步驟完全相同，只差截止時間和能不能託運。共同流程放在抽象父類別（Template Method），子類別只寫不同的部分，避免重複程式碼。
- **為什麼 Seat 是抽象類別？** 每個座位一定屬於某個艙等，不會有「沒有艙等的座位」。行李額度、登機順序、超重費都由子類別決定。
- **為什麼 Printable 是介面？** 登機證和行李條沒有共同的父類別，但都需要「列印」這個能力。
- **為什麼報到和登機都用例外？** 失敗時能帶著原因回傳給畫面，兩邊的錯誤處理方式一致。
- **為什麼有 AirportData？** GUI 和文字版選單共用同一份資料和測試資料，不用寫兩次。
- **GUI 有商業邏輯嗎？** 沒有。GUI 只負責接收輸入、呼叫 service、顯示結果，畫面和邏輯分離。

### 目前的限制（未來可以改進）

- 測試資料在程式啟動時建立；CSV 目前只存航班與座位，訂位資料尚未存檔
- CSV 會存延誤後的起飛時間，但不會存「延誤了幾分鐘」，讀回後狀態顯示 On time
- 報到只用訂位代號，沒有驗證護照或姓名（現實中櫃台會檢查證件）
- 線上報到的旅客無法再到櫃台託運行李（現實中可以使用 Bag Drop）
- 只檢查登機**截止**時間，沒有限制登機**開始**時間（為了 demo 時能直接示範登機）
- 可以新增航班，但還不能新增旅客或訂位

## 介面操作

**GUI 的 4 個分頁**

| 分頁 | 可以做的事 |
|---|---|
| Flights | 查看航班與座位；**Add flight、Change gate、Delay、Cancel flight**（先點選表格中的航班） |
| Check-in | 輸入訂位代號 → **Show available seats** 查空位 → 選座位、行李重量、櫃台／線上 → Check in |
| Boarding | 輸入訂位代號，掃描登機證並登機 |
| Report | 每班航班的總人數、未報到、已報到、已登機 |

**文字版選單**

| 選項 | 功能 |
|---|---|
| 1 | 查看航班與座位 |
| 2 / 3 | 櫃台報到／線上報到（印出登機證與行李條） |
| 4 | 登機 |
| 5 | 統計報表、未登機名單、登機順序 |
| 6 / 7 | CSV 存檔／讀取預覽 |
| 8 | 航班管理：新增航班、修改登機門、延誤、取消 |

## 如何執行

需要 JDK 17 以上。在專案根目錄打開終端機：

```bash
# 編譯
javac -encoding UTF-8 -d out src/*.java src/model/*.java src/service/*.java src/gui/*.java

# 執行圖形介面（GUI）⭐ demo 用這個
java -cp out gui.AirportGUI

# 執行文字版選單（備案）
java -cp out AirportSystem
```

用 VS Code 的話，打開 `src/gui/AirportGUI.java`，按 `main` 上方的 **Run**。

**測試用訂位代號**

| 代號 | 旅客 | 航班 | 艙等 | 可選座位 |
|---|---|---|---|---|
| ABC123 | Alice Wang | BR123 | Economy | 10A、10B、10C |
| DEF456 | Bob Chen | BR123 | Business | 1A、1B |
| MNO345 | Emma Wu | BR123 | Premium Economy | 5A、5B |
| GHI789 | Cathy Lin | CI456 | Economy | 20A、20B |
| JKL012 | David Lee | CI456 | Business | 2A |

BR123 在程式啟動後 2 小時起飛；CI456 在 50 分鐘後起飛，所以櫃台報到可以、線上報到（60 分截止）會被拒絕。

## Git 協作規則

1. **寫之前先 pull**
2. **只改自己負責的檔案**，要改別人的檔案先在群組講
3. **寫完立刻 push**，commit 訊息寫清楚做了什麼
4. push 失敗時，先 pull 再 push

## 時程

| 日期 | 工作 |
|---|---|
| 12/4–12/11 | 程式完成與修正 |
| 12/10 | 簡報各自完成 |
| 12/12、12/14 | 彩排 |
| **12/15** | **上台報告**（EC 9032） |
| 12/19 | 書面報告各章節交給組長 |
| **12/23** | **繳交書面報告** |