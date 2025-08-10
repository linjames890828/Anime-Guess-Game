<template>
  <div class="max-w-2xl mx-auto p-6 bg-white rounded-lg shadow-lg">
    <h1 class="text-3xl font-bold text-center mb-6 text-gray-800">
      🎌 猜動漫遊戲
    </h1>
    
    <!-- 遊戲狀態 -->
    <div v-if="!currentGame" class="text-center">
      <button
        @click="startGame"
        :disabled="loading"
        class="bg-blue-500 hover:bg-blue-600 disabled:bg-gray-400 text-white font-bold py-3 px-6 rounded-lg text-lg transition-colors"
      >
        {{ loading ? '載入中...' : '開始遊戲' }}
      </button>
    </div>
    
    <!-- 遊戲進行中 -->
    <div v-else class="space-y-6">
      <!-- 分數顯示 -->
      <div class="text-center">
        <div class="text-xl font-semibold text-gray-700">
          目前分數: <span class="text-green-600">{{ currentGame.score }}</span>
        </div>
      </div>
      
      <!-- 圖片顯示 -->
      <div class="text-center">
        <ImageMask
          :image-url="currentGame.imageUrl"
          :reveal-level="currentGame.revealLevel"
          alt-text="猜猜這是什麼動漫？"
        />
      </div>
      
      <!-- 控制按鈕 -->
      <div class="flex justify-center space-x-4">
        <button
          v-if="!gameCompleted && currentGame.revealLevel < 5"
          @click="revealMore"
          :disabled="loading"
          class="bg-yellow-500 hover:bg-yellow-600 disabled:bg-gray-400 text-white font-bold py-2 px-4 rounded transition-colors"
        >
          {{ loading ? '處理中...' : '顯示更多' }}
        </button>
      </div>
      
      <!-- 答案輸入 -->
      <div v-if="!gameCompleted" class="space-y-4">
        <div>
          <label for="answer" class="block text-sm font-medium text-gray-700 mb-2">
            你的答案：
          </label>
          <input
            id="answer"
            v-model="playerAnswer"
            type="text"
            placeholder="輸入動漫名稱..."
            class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            @keyup.enter="submitAnswer"
          />
        </div>
        
        <div class="text-center">
          <button
            @click="submitAnswer"
            :disabled="loading || !playerAnswer.trim()"
            class="bg-green-500 hover:bg-green-600 disabled:bg-gray-400 text-white font-bold py-2 px-6 rounded transition-colors"
          >
            {{ loading ? '提交中...' : '提交答案' }}
          </button>
        </div>
      </div>
      
      <!-- 遊戲結果 -->
      <div v-if="gameCompleted" class="text-center space-y-4">
        <div class="text-2xl font-bold">
          <span v-if="isCorrectAnswer" class="text-green-600">🎉 答對了！</span>
          <span v-else class="text-red-600">❌ 答錯了！</span>
        </div>
        
        <div class="text-lg">
          <p class="text-gray-700">正確答案是：<span class="font-bold">{{ currentGame.correctAnswer }}</span></p>
          <p class="text-gray-700">你的答案：<span class="font-bold">{{ currentGame.playerAnswer }}</span></p>
          <p class="text-green-600 font-bold">獲得分數：{{ currentGame.score }}</p>
        </div>
        
        <button
          @click="startGame"
          class="bg-blue-500 hover:bg-blue-600 text-white font-bold py-2 px-6 rounded transition-colors"
        >
          再玩一次
        </button>
      </div>
    </div>
    
    <!-- 錯誤訊息 -->
    <div v-if="errorMessage" class="mt-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
      {{ errorMessage }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { GameApiService } from '@/services/gameApi'
import ImageMask from '@/components/ImageMask.vue'
import type { Game } from '@/types/game'

const currentGame = ref<Game | null>(null)
const playerAnswer = ref('')
const loading = ref(false)
const errorMessage = ref('')

const gameCompleted = computed(() => {
  return currentGame.value?.completedAt != null
})

const isCorrectAnswer = computed(() => {
  if (!currentGame.value || !gameCompleted.value) return false
  return currentGame.value.score > 0
})

const startGame = async () => {
  try {
    loading.value = true
    errorMessage.value = ''
    playerAnswer.value = ''
    
    currentGame.value = await GameApiService.startNewGame()
  } catch (error) {
    errorMessage.value = '遊戲開始失敗，請稍後再試'
    console.error('Failed to start game:', error)
  } finally {
    loading.value = false
  }
}

const revealMore = async () => {
  if (!currentGame.value) return
  
  try {
    loading.value = true
    errorMessage.value = ''
    
    currentGame.value = await GameApiService.revealMoreImage(currentGame.value.id)
  } catch (error) {
    errorMessage.value = '無法顯示更多圖片'
    console.error('Failed to reveal more:', error)
  } finally {
    loading.value = false
  }
}

const submitAnswer = async () => {
  if (!currentGame.value || !playerAnswer.value.trim()) return
  
  try {
    loading.value = true
    errorMessage.value = ''
    
    currentGame.value = await GameApiService.submitAnswer(
      currentGame.value.id,
      playerAnswer.value.trim()
    )
  } catch (error) {
    errorMessage.value = '提交答案失敗'
    console.error('Failed to submit answer:', error)
  } finally {
    loading.value = false
  }
}
</script>