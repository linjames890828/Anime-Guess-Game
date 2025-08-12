#!/bin/bash

# 停止腳本：停止前端和後端服務

echo "🛑 正在停止 Anime Guess Game..."

# 檢查是否使用 tmux
if command -v tmux &> /dev/null && tmux has-session -t anime-game 2>/dev/null; then
    echo "📱 停止 tmux session..."
    tmux kill-session -t anime-game
    echo "✅ tmux session 已停止"
else
    # 停止背景進程
    echo "📱 停止背景進程..."
    
    if [ -f logs/backend.pid ]; then
        BACKEND_PID=$(cat logs/backend.pid)
        if ps -p $BACKEND_PID > /dev/null 2>&1; then
            echo "🍃 停止後端進程 (PID: $BACKEND_PID)"
            kill $BACKEND_PID
        fi
        rm logs/backend.pid
    fi
    
    if [ -f logs/frontend.pid ]; then
        FRONTEND_PID=$(cat logs/frontend.pid)
        if ps -p $FRONTEND_PID > /dev/null 2>&1; then
            echo "⚡ 停止前端進程 (PID: $FRONTEND_PID)"
            kill $FRONTEND_PID
        fi
        rm logs/frontend.pid
    fi
    
    # 強制停止相關進程
    echo "🔍 檢查並停止相關進程..."
    pkill -f "spring-boot:run" 2>/dev/null || true
    pkill -f "vite" 2>/dev/null || true
    
    echo "✅ 背景進程已停止"
fi

echo "🏁 所有服務已停止"