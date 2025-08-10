# 🎌 猜動漫遊戲

一個有趣的猜動漫網頁遊戲，玩家需要根據部分顯示的動漫圖片猜測動漫名稱。

## 🚀 功能特色

- 📸 漸進式圖片揭示：從小範圍開始，逐步顯示更多圖片內容
- 🎯 智能答案匹配：支持完全匹配和部分匹配
- 📊 分數系統：根據揭示程度計算分數
- 🎨 響應式設計：適配各種設備

## 🛠️ 技術架構

### 前端
- **Vue 3** + **TypeScript** - 現代前端框架
- **Vite** - 快速建置工具
- **Tailwind CSS** - 實用優先的CSS框架
- **Pinia** - 狀態管理

### 後端
- **Spring Boot 3** - Java企業級框架
- **Spring Data JPA** - 資料庫操作
- **H2 Database** - 記憶體資料庫
- **Maven** - 依賴管理

### 第三方 API
- **Waifu.im** - 動漫圖片來源
- **Jikan API** - MyAnimeList 資料
- **AnimeChan** - 動漫名言

## 📦 快速開始

### 前置需求
- Node.js 18+
- Java 17+
- Maven 3.8+

### 後端啟動
\`\`\`bash
cd backend
mvn spring-boot:run
\`\`\`

### 前端啟動
\`\`\`bash
cd frontend
npm install
npm run dev
\`\`\`

## 🎮 遊戲規則

1. 點擊「開始遊戲」獲取一張動漫圖片
2. 圖片初始只顯示很小的部分
3. 可以點擊「顯示更多」按鈕逐步揭示圖片
4. 輸入你認為的動漫名稱並提交
5. 根據揭示程度和答案正確性獲得分數

## 🏆 分數計算

- 基礎分數：100分
- 每次揭示扣15分
- 最低分數：10分
- 答錯得0分

## 📁 專案結構

\`\`\`
anime-guess/
├── frontend/          # Vue.js 前端
│   ├── src/
│   │   ├── components/    # Vue 組件
│   │   ├── services/      # API 服務
│   │   ├── types/         # TypeScript 類型
│   │   └── views/         # 頁面視圖
├── backend/           # Spring Boot 後端
│   └── src/main/java/com/animeguess/
│       ├── controller/    # REST 控制器
│       ├── service/       # 業務邏輯
│       ├── model/         # 資料模型
│       └── repository/    # 資料存取
└── README.md
\`\`\`