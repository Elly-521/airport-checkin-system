# 機場報到與登機系統 Beta 0.1 藍圖

這個版本可以用範例航班完成訂票、報到選位、登機與統計。小組可以先按操作說明重跑一次，再用架構圖和審查摘要決定下一輪要修改的範圍。

| 文件 | 內容 |
|---|---|
| [操作說明](操作說明.md) | JDK 17 啟動方式、Playwright 實際操作影片、五個 Swing 分頁截圖與驗收結果。 |
| [架構與開發藍圖](架構與開發藍圖.md) | 專案規劃、程式架構圖、訂票到登機流程圖、已完成項目和開發順序。 |
| [審查與修改摘要](審查與修改摘要.md) | 先前審查發現、已修改與新增的內容、已移除項目，以及留給小組討論的建議。 |

示範資料在 `beta/0.1-review-demo` 分支。若要試做下一項功能，可以從展示版再開自己的工作分支。

```bash
git clone --branch beta/0.1-review-demo https://github.com/Elly-521/airport-checkin-system.git
cd airport-checkin-system
git switch -c feature/my-change
```
