# 專案架構與 UML 設計 (OverviewUML.md)

本文件專注於 Space Invader 專案的**整體靜態架構與類別關係**，涵蓋至最終階段（Phase 3）的完整系統骨架。如果您想要了解專案是如何從零開始一步一步演化而來的，請參考 [progression.md](progression.md)。

---

## 1. 架構導向：類別責任分工

在物件導向設計中，清晰的責任分界是打造穩定系統的基礎。本專案將所有的實體與邏輯拆分成明確的類別。以下是最終架構中的類別概覽：

### 🖥️ `Main`（程式啟動與視窗容器）
* **職責**：專案的程式進入點。
* **核心行為**：建立 `JFrame` 視窗，設定基本視窗環境參數，實例化 `GamePanel` 並掛載以啟動遊戲。

### 🕹️ `GamePanel`（遊戲引擎與顯示畫布）
* **繼承**：`extends JPanel`
* **職責**：遊戲的核心中樞，負責畫面渲染、鍵盤輸入監聽、遊戲心跳迴圈（Timer）、狀態機切換與所有實體的共用邏輯（如統一更新與碰撞判定）。
* **主要屬性**：
	* **控制核心**：`gameState` (`GameState`)、`timer` (`Timer`)。
	* **玩家實體**：`player` (`Player`)。
	* **系統清單**：`bullets` (`List<Bullet>`)、`enemies` (`List<Enemy>`)、`bunkers` (`List<Bunker>`)、`powerUps` (`List<PowerUp>`)、`particles` (`List<Particle>`)。
* **核心調度方法**：`update()`、`paintComponent(Graphics g)`、`handleCollisions()` 等。

### 🧬 `Entity`（核心物件基底）
* **型態**：抽象類別 (`abstract class`)
* **職責**：定義所有遊戲實體共有的二維空間資訊與物理基礎。
* **主要屬性**：`x`, `y`（座標），`width`, `height`（尺寸）。
* **核心方法**：`bounds()`（回傳實體的矩形碰撞邊界，供 AABB 碰撞偵測使用）。

### 實體子類別群（遊戲物件）
繼承自 `Entity`，每個類別獨立掌管該種物件的行為與渲染邏輯：
* 🚀 **`Player`（玩家戰機）**
	* 管理生命值 (`lives`)、移速，以及來自道具的強化狀態（如護盾 `shieldActive`、多重射擊 `multiShot`）。
* 👾 **`Enemy`（外星敵人）**
	* 具備群體陣型移動需要的分數價值 (`points`) 與活躍狀態 (`alive`) 等特性。
* 🔫 **`Bullet`（子彈投射物）**
	* 代表飛行道具，透過 `isEnemy` 屬性區別我方或敵方陣營以決定向上或向下飛行。
* 🛡️ **`Bunker`（防護掩體）**
	* 靜態防禦陣地，帶有生命值 (`health`)，遭受攻擊會扣減生命並改變外觀。
* 🎁 **`PowerUp`（強化道具）**
	* 被擊毀的敵人機率性掉落的增益物品，分為不同型態 (`type`) 來強化玩家。
* ✨ **`Particle`（粒子特效）**
	* 點綴視覺的展演實體，帶有生命週期方向性動量 (`vx`, `vy`)，負責呈現爆炸碎屑效果。

### 🧭 `GameState`（遊戲狀態機）
* **型態**：`enum`
* **職責**：利用列舉定義遊戲目前的生命週期階段，讓畫面渲染和輸入事件可以分流。
* **列舉實例**：`MENU`、`PLAYING`、`WON`、`LOST`。

---

## 2. UML 類別關係 (is-a / has-a)

要理解程式結構，必須先看清楚那些類別是「繼承自誰」，以及「擁有哪些資料」。

### 🔼 is-a 關係（這是一種... / 繼承）
表示子類別擁有父類別的共通屬性與方法，構成多型的基礎。
* **`GamePanel` is-a `JPanel`**
	* 具備 Swing 面板元件特性，可被放進視窗，並能呼叫底層繪圖 API (`Graphics2D`)。
* **`Player`, `Enemy`, `Bullet`, `Bunker`, `PowerUp`, `Particle` is-a `Entity`**
	* 這些類別「都是」遊戲實體。它們無條件獲得 `x`, `y`, `width`, `height` 屬性，同時也保證都能被 `GamePanel` 調用 `bounds()` 方法來處理碰撞運算，這極大地簡化了引擎邏輯。

### 🔄 has-a 關係（擁有... / 組合與聚合）
說明一個類別內持有哪些實體，作為系統資料管理的骨幹。
* **主體從屬**：
	* `Main` **has-a** `GamePanel` (持有一份遊戲實體)。
* **實體管理清單** (都在 `GamePanel` 內)：
	* `GamePanel` **has-a** `GameState` (掌控進程模式)。
	* `GamePanel` **has-a** `Player` (維護單一玩家)。
	* `GamePanel` **has-a** `List<Enemy>`, `List<Bullet>`, `List<Bunker>`, `List<PowerUp>`, `List<Particle>` (維護該物件種類的整體集合)。

---

## 3. 主要類別互動流程（Sequence Overview）

本節梳理系統的橫向互動，也就是**類別彼此間如何合作**推進遊戲體驗，不重複 `progression.md` 中的逐步開發敘事。

### 🎬 流程一：系統啟動與關卡初始化
1. **`Main`** 啟動後建立 **`GamePanel`** 框架。
2. **`GamePanel`** 建構子建立單一 **`Player`**，並執行兩道迴圈建立敵方的 **`Enemy`** 列隊與友方的 **`Bunker`** 陣列。
3. 把 **`GameState`** 設定為 `MENU`。
4. 啟動驅動心跳的 **`Timer`**，此後進入等待畫面與指令輸入循環。

### ⚔️ 流程二：操作與物理更新
當玩家按下開始，狀態轉為 `PLAYING`：
1. **玩家決策**：玩家按下鍵盤，**`GamePanel`** 捕捉事件並呼叫 **`Player`** 更新 `x` 座標；按下空白鍵時建立新的 **`Bullet`** 存入清單，如果玩家持有 `multiShot` 則建立多發子彈。
2. **集體位移**：**`GamePanel.update()`** 觸發。引擎開始依序跑過 `enemies`、`bullets`、`powerUps` 與 `particles` 等清單，統一呼叫內部每獨立物件自己的 `update()` 更新畫面座標位置與衰減狀態。

### 💥 流程三：碰撞清算與物件衍伸 (handleCollisions)
這個方法是類別間彼此交織的最密集之處：
1. **子彈與掩體**：**`Bullet`** 碰撞 **`Bunker`** $\rightarrow$ 扣減掩體耐久度、銷毀子彈，並在碰撞點追加產生一群 **`Particle`** 以呈現撞擊特效。
2. **玩家攻擊與掉落**：我方 **`Bullet`** 碰撞 **`Enemy`** $\rightarrow$ 分數增加、雙方消滅 (`alive = false`)，除了產生 **`Particle`** 爆炸外，透過亂數判斷是否額外生成一個 **`PowerUp`** 給玩家接取。
3. **能力拾取**：**`Player`** 碰撞 **`PowerUp`** $\rightarrow$ 將強化狀態寫入玩家身上 (例如 `player.activateShield()` 或 `lives++`)。
4. **狀態結算**：檢查 `Enemy` 存活數量或 `Player` 生命狀況，若觸發勝敗條件則再次改寫 **`GameState`**，切換至結算畫面。

---

## 4. 與 `progression.md` 的分工

為了讓你更好的消化整個系統，我們將教學切為圖紙與開發史兩大塊：

* **[OverviewUML.md](OverviewUML.md)**（本文件）：專注於**「系統結構的全貌」**。它是空間導向的，讓你看清完成階段下的 is-a/has-a 和類別職責，像在讀建築藍圖。
* **[progression.md](progression.md)**：專注於**「開發上的演進歷史」**。它是時間導向的，讓你可以跟著教學第一階、第二階、第三階逐步編寫出來，不在此文件贅述細節。

## 5. 小結

透過這份架構導向設計，你可以清楚看到：
從基礎的 `Entity` 分支實體，接著由 `GamePanel` 以龐大的 `List` 集合進行統合與排程 (has-a)；當各種物理與事件發生碰撞時，產生的邏輯結果會影響畫布繪製，這就是這個遊戲的核心物件導向藝術。