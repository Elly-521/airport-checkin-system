# 成員2 航班模組 測試情況

測試方式：執行 `AirportSystem`（文字版選單），選 `8. Flight management`。
GUI 版在 `Flights` 分頁，先點選表格中的航班，再按下方按鈕。

| # | 測試情況 | 輸入 | 預期結果 | 實際結果 | 通過 |
|---|---|---|---|---|---|
| 1 | 修改登機門（正常） | 8 → 2 → `br123` → `c7` | 登機門改成 C7（航班編號、登機門都不分大小寫） | `Gate changed: BR123 TPE → NRT \| ... \| Gate C7 \| ... \| On time` | ✅ |
| 2 | 航班延誤（正常） | 8 → 3 → `BR123` → `40` | 起飛時間往後 40 分鐘，狀態顯示 Delayed +40 min | 起飛時間 18:34 → 19:14，`Delayed +40 min` | ✅ |
| 3 | 延誤分鐘數是負數（錯誤） | 8 → 3 → `BR123` → `-10` | 拒絕並顯示錯誤 | `Failed: Delay minutes must be a positive number` | ✅ |
| 4 | 延誤分鐘數不是數字（錯誤） | 8 → 3 → `BR123` → `abc` | 拒絕並顯示錯誤，程式不會當掉 | `Please enter a whole number` | ✅ |
| 5 | 新增航班（正常） | 8 → 1 → `JL802` / `tpe` / `kix` / 時間 / `d2` / 商務 2、豪經 2、經濟 5 | 新增成功，座位號碼自動產生 | 座位 1A–1B（商務）、2A–2B（豪經）、3A–4A（經濟） | ✅ |
| 6 | 新增重複的航班編號（錯誤） | 8 → 1 → `BR123` ... | 拒絕新增 | `Failed: Flight BR123 already exists` | ✅ |
| 7 | 新增航班時間格式錯誤（錯誤） | 8 → 1 → ... → `2026/12/31` | 拒絕並提示正確格式 | `Failed: time format must be yyyy-MM-dd HH:mm` | ✅ |
| 8 | 找不到航班（錯誤） | 8 → 2 → `ZZ999` | 顯示找不到 | `Flight not found` | ✅ |
| 9 | 取消航班（加強） | 8 → 4 → `CI456` → `y` | 狀態變成 Cancelled | `Flight cancelled: CI456 ... \| Cancelled` | ✅ |
| 10 | 已取消的航班改登機門（錯誤） | 8 → 2 → `CI456` → `A9` | 拒絕修改 | `Failed: Flight CI456 has been cancelled` | ✅ |
| 11 | 已取消的航班報到（和成員5整合） | 2 → `GHI789` → `20A` | 報到失敗 | `Check-in failed: Flight has been cancelled` | ✅ |
| 12 | CSV 存檔與讀取（加強） | 6 → 7 | 存成 flights.csv，讀回後資料相同 | 登機門 C7、延誤後的時間、取消狀態都正確讀回 | ✅ |

## 已知限制

- CSV 會存延誤後的起飛時間，但不會存「延誤了幾分鐘」，所以讀回來後狀態顯示 `On time`（時間是對的）。
