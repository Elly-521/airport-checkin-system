# ✈️ Airport Check-in & Boarding System Beta 0.1

OOP 課程期末分組專題：機場報到與登機系統

[Beta 0.1 操作說明與開發藍圖](docs/blueprint/README.md)包含實際 Swing 操作錄影、五個分頁截圖、程式碼審查摘要及後續修改建議。

## 專案簡介

本版使用內建的航班資料，支援訂票、報到劃位、櫃台行李託運、登機與統計。這是課程展示版，請填寫測試用姓名與護照號碼。訂位存在記憶體中，重新啟動後會重設為範例資料。

旅客狀態流程：

```
BOOKED（已訂位） → CHECKED_IN（已報到） → BOARDED（已登機）
```

## 功能狀態

### Swing 已完成

| 分頁 | 可操作的功能 |
|---|---|
| Flights | 查詢範例航班、選取航班並查看三種艙等的座位與占用狀態。 |
| Booking | 選擇航班與艙等、填寫旅客資料並取得訂位代號。額滿、取消、已到櫃台報到截止時間的航班，以及同旅客的重複訂位都會被拒絕。 |
| Check-in | 使用訂位代號報到並劃位，檢查截止時間、旅客狀態、座位占用與艙等，成功後顯示登機證。櫃台於起飛前 45 分鐘截止，線上於起飛前 60 分鐘截止。 |
| Check-in（行李） | 櫃台報到時可輸入一件行李的重量。單件超過 32 公斤會被拒收，超重依艙等費率計算。線上報到不收託運行李。 |
| Boarding | 輸入訂位代號即可查找報到時保存的登機證並辦理登機，代號不分大小寫。登機於起飛前 15 分鐘截止。 |
| Report | 按航班統計未報到、已報到、已登機人數及總數。取消訂位不計入任何欄位。 |

| 艙等 | 免費行李額度 | 超重費率 | 登機優先序 |
|---|---:|---:|---:|
| 商務艙 | 32 公斤 | NT$100／公斤 | 1 |
| 豪華經濟艙 | 28 公斤 | NT$200／公斤 | 2 |
| 經濟艙 | 23 公斤 | NT$250／公斤 | 3 |

### 模型或服務已實作，尚未接上 Swing

- `Flight` 可建立航班、修改登機門、延誤及取消。`Booking` 可在旅客報到前取消。
- `BoardingService` 可依艙等排序登機證，並取得已報到但尚未登機的訂位清單。
- `BoardingPass` 和 `Baggage` 可透過 `Printable.print()` 將資料輸出到終端機。

### 尚未實作

- 航班 CSV 匯入、匯出與跨次執行的資料保存。
- Swing 的航班管理、訂位修改與取消、登機排序與未登機名單畫面，以及登機證和行李標籤的列印操作。
- 實際票價、付款與開票。

## 原課程分工

| 成員 | 姓名 | 負責模組 | 負責檔案 | 報告工作 |
|---|---|---|---|---|
| 成員1 | | 組長／系統整合 | `AirportSystem.java` | Git、進度管理、整合測試與截圖報告 |
| 成員2 | | 航班 | `Flight.java` | UML 類別圖 |
| 成員3 | | 旅客與訂位 | `Passenger.java`、`PassengerStatus.java`、`Booking.java` | 需求說明 |
| 成員4 | | 座位 | `Seat.java`、`EconomySeat.java`、`BusinessSeat.java`、`SeatClass.java` | 多型展示、OOP 概念說明 |
| 成員5 | | 報到與行李 | `CheckInService.java`、`CounterCheckInService.java`、`OnlineCheckInService.java`、`Baggage.java`、`CheckInException.java` | 報到相關測試案例 |
| 成員6 | | 登機證與登機 | `BoardingPass.java`、`Printable.java`、`BoardingService.java` | 簡報模板與合併 |

> 每人為自己的模組寫 2～3 個測試情況（含錯誤情況），交給成員1 統一執行並整理。
> 簡報每人做自己模組的部分（負責的類別、用到的 OOP 概念、執行畫面），依成員6 的模板製作。

## 資料夾結構

```
airport-checkin-system/
├── README.md
├── .gitignore
├── src/
│   ├── AirportSystem.java          # 命令列入口
│   ├── gui/AirportGUI.java          # Swing 入口與五個分頁
│   ├── app/
│   │   ├── AirportOperations.java   # 建立與查找訂位、登機證存取及報表
│   │   └── SampleData.java          # Swing 範例航班、座位與訂位
│   ├── model/                      # 航班、訂位、旅客、三種艙等、行李與登機證
│   └── service/                    # 報到、行李計費及登機規則
├── tests/                          # 可執行的 Java 回歸測試
└── docs/
    ├── uml/                        # UML 類別圖與 Mermaid 原始檔
    ├── demo/                       # 靜態介面展示稿，可切換分頁
    ├── test/                       # 測試文件與執行截圖
    ├── slides/                     # 簡報
    └── report/                     # 書面報告
```

### 類別之間的相依關係

- Swing 與命令列呼叫 `AirportOperations` 建立和查找訂位、存取登機證與取得報表，也使用報到和登機服務處理操作。
- `SampleData` 建立 Swing 所用的範例資料。`SeatClass` 定義各艙等的超重費率與登機優先序，座位與服務共用這些規則。
- [UML 類別圖（SVG）](docs/uml/class-diagram.svg) · [Mermaid 原始檔](docs/uml/class-diagram.mmd) · [靜態介面展示稿](docs/demo/index.html)

## OOP 概念對照

| 概念 | 用在哪裡 |
|---|---|
| 封裝 | Passenger 的狀態只能透過 `checkIn()`、`board()` 修改 |
| 繼承 | EconomySeat、PremiumEconomySeat、BusinessSeat 繼承 Seat |
| 抽象 | Seat 是抽象類別，不能直接 new |
| 多型 | 座位子類別提供不同的免費行李額度，Swing 透過 `CheckInService` 介面呼叫櫃台或線上報到。 |
| 介面 | CheckInService 有櫃台、線上兩種實作；BoardingPass 和 Baggage 都實作 Printable |
| 例外處理 | 報到失敗丟出 CheckInException |

### 設計理由（Q&A 用）

- **為什麼 CheckInService 是介面？** 櫃台和線上報到有各自的截止時間與行李規則。Swing 依使用者選擇取得服務，再透過同一個介面呼叫報到。
- **為什麼 Seat 是抽象類別？** 每個座位一定屬於某個艙等，不會有「沒有艙等的座位」，所以不能直接 new Seat。不同艙等的免費行李額度由子類別決定。
- **為什麼 Printable 是介面？** 登機證和行李條是完全不同的東西，沒有共同的父類別，但都需要「列印」這個能力，所以用介面而不是繼承。

## 如何執行

請安裝 JDK 17，例如 [Eclipse Temurin 17](https://adoptium.net/temurin/releases/?version=17)，並讓 `java` 和 `javac` 都指向同一套 JDK。使用 macOS 終端機、Linux 終端機或 Windows Git Bash，在專案根目錄確認兩個版本皆為 `17.x`。

```bash
java -version
javac -version
```

### 編譯與啟動 Swing 介面

```bash
javac --release 17 -encoding UTF-8 -d out src/*.java src/app/*.java src/model/*.java src/service/*.java src/gui/*.java
java -cp out gui.AirportGUI
```

啟動後會看到 **Airport Check-in & Boarding System Beta 0.1** 視窗。Swing 需要有桌面圖形介面的環境。

使用 IntelliJ IDEA 或 VS Code 時，將專案 JDK 設為 17、`src` 設為原始碼目錄，再執行 `src/gui/AirportGUI.java` 的 `main`。

### 命令列入口

編譯完成後可用 `java -cp out AirportSystem` 啟動。命令列和 Swing 共用訂票、報到、登機及報表規則，各自載入範例資料。

可先選 `1` 查詢座位，再選 `2` 使用訂位 `ABC123` 和座位 `10A` 辦理櫃台報到。行李可輸入 `24` 公斤試算超重費，或直接按 Enter 跳過。選 `4` 並輸入 `abc123` 即可登機，選 `5` 查看統計。若要試線上報到，重新啟動後改選 `3`。

### 從新訂位走到登機

1. 在 **Booking** 分頁或命令列選項 `6` 選擇 `BR123` 航班與 `ECONOMY`，輸入測試姓名（如 `Beta Tester`）及測試護照號碼（如 `TEST123`）。記下成功後的訂位代號（如 `BK1`）。
2. 進入 **Check-in** 或命令列選項 `2`／`3`，輸入新訂位代號並選一個可用的經濟艙座位（新啟動時可用 `10A`）。報到成功後會產生登機證。
3. 進入 **Boarding** 或命令列選項 `4`，用同一個代號辦理登機，再到 **Report** 更新統計，或使用命令列選項 `5` 查看登機人數。

### 回歸測試

完成上述編譯後，在專案根目錄執行以下指令。`BoardingReferenceGuiTest` 需要桌面圖形環境。

```bash
javac --release 17 -encoding UTF-8 -cp out -d out tests/*.java
java -cp out CounterCheckInServiceTest
java -cp out CabinPolicyTest
java -cp out AirportOperationsTest
java -cp out AirportSystemCliTest
java -cp out BoardingReferenceGuiTest
```

## Git 協作規則

同學可以從 `beta/0.1` 下載展示版，再從該版本各自建立工作分支。

```bash
git clone --branch beta/0.1 https://github.com/Elly-521/airport-checkin-system.git
cd airport-checkin-system
git switch -c feature/my-change
```

1. **寫之前先 pull**：`git pull`
2. **只改自己負責的檔案**（見上方分工表），要改別人的檔案先在群組講
3. **寫完立刻 push**，不要累積好幾天
4. **commit 訊息寫清楚做了什麼**，例如：
   - ✅ `新增 Seat 類別與 isAvailable 檢查`
   - ❌ `update`、`改了一些東西`
5. push 失敗時，先 `git pull` 再 push

每天的流程：

```bash
git pull
git add .
git commit -m "說明這次改了什麼"
git push
```

## 原課程時程

| 日期 | 工作 |
|---|---|
| 11/17 – 11/23 | 開會確認類別與方法規格、每人在自己電腦編譯執行骨架 |
| 11/24 – 11/30 | 基本功能（成員2～4 先完成，成員5、6 接著做） |
| 12/1 – 12/6 | 加強功能、測試情況、主選單整合、各自做簡報 |
| 12/8 或 12/15 | 上台報告（EC 9032，報告 15 分 + Q&A 3 分） |
| 12/16 – 12/22 | 整合測試報告、完成書面報告 |
| **12/23** | **繳交程式與報告給助教** |
