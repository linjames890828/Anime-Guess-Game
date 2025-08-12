#!/bin/bash

# 啟動腳本：同時啟動前端和後端服務

echo "🚀 正在啟動 Anime Guess Game..."

# 檢查是否有 tmux 或 screen
if command -v tmux &> /dev/null; then
    SESSION_NAME="anime-game"
    
    # 檢查是否已存在 session
    if tmux has-session -t $SESSION_NAME 2>/dev/null; then
        echo "⚠️  Session '$SESSION_NAME' 已存在，正在關閉..."
        tmux kill-session -t $SESSION_NAME
    fi
    
    # 建立新的 tmux session
    echo "📱 使用 tmux 啟動服務..."
    tmux new-session -d -s $SESSION_NAME
    
    # 分割視窗
    tmux split-window -h -t $SESSION_NAME
    
    # 左邊視窗：後端 (Spring Boot)
    tmux send-keys -t $SESSION_NAME:0.0 'cd backend' Enter
    tmux send-keys -t $SESSION_NAME:0.0 'echo "🍃 正在啟動 Spring Boot 後端..."' Enter
    tmux send-keys -t $SESSION_NAME:0.0 'mvn spring-boot:run' Enter
    
    # 右邊視窗：前端 (Vue.js)
    tmux send-keys -t $SESSION_NAME:0.1 'cd frontend' Enter
    tmux send-keys -t $SESSION_NAME:0.1 'echo "⚡ 正在啟動 Vue.js 前端..."' Enter
    tmux send-keys -t $SESSION_NAME:0.1 'npm run dev' Enter
    
    echo "✅ 服務已啟動！"
    echo "📋 使用以下指令查看："
    echo "   tmux attach-session -t $SESSION_NAME"
    echo ""
    echo "🌐 預期服務地址："
    echo "   前端: http://localhost:5173"
    echo "   後端: http://localhost:8080"
    echo ""
    echo "⏹️  停止服務：tmux kill-session -t $SESSION_NAME"
    
else
    # 沒有 tmux 則使用背景執行
    echo "📱 使用背景進程啟動服務..."
    
    # 建立日誌目錄
    mkdir -p logs
    
    # 啟動後端
    echo "🍃 正在啟動 Spring Boot 後端..."
    cd backend
    nohup mvn spring-boot:run > ../logs/backend.log 2>&1 &
    BACKEND_PID=$!
    echo $BACKEND_PID > ../logs/backend.pid
    cd ..
    
    # 啟動前端
    echo "⚡ 正在啟動 Vue.js 前端..."
    cd frontend
    nohup npm run dev > ../logs/frontend.log 2>&1 &
    FRONTEND_PID=$!
    echo $FRONTEND_PID > ../logs/frontend.pid
    cd ..
    
    echo "✅ 服務已啟動！"
    echo "📋 進程 ID："
    echo "   後端 PID: $BACKEND_PID"
    echo "   前端 PID: $FRONTEND_PID"
    echo ""
    echo "🌐 預期服務地址："
    echo "   前端: http://localhost:5173"
    echo "   後端: http://localhost:8080"
    echo ""
    echo "📄 查看日誌："
    echo "   tail -f logs/backend.log"
    echo "   tail -f logs/frontend.log"
    echo ""
    echo "⏹️  停止服務：./stop.sh"
fi