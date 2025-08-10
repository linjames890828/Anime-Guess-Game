<template>
  <div class="relative inline-block">
    <img
      :src="imageUrl"
      :alt="altText"
      class="w-full h-auto max-w-md mx-auto rounded-lg"
      @load="onImageLoad"
    />
    
    <!-- 遮罩層 -->
    <div
      v-if="revealLevel < 5"
      class="absolute inset-0 bg-gray-900 rounded-lg"
      :style="maskStyle"
    ></div>
    
    <!-- 顯示揭示程度指示器 -->
    <div class="absolute top-2 right-2 bg-black bg-opacity-70 text-white px-2 py-1 rounded text-sm">
      {{ revealLevel }}/5
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'

interface Props {
  imageUrl: string
  revealLevel: number
  altText?: string
}

const props = withDefaults(defineProps<Props>(), {
  altText: 'Anime image'
})

const imageLoaded = ref(false)

const onImageLoad = () => {
  imageLoaded.value = true
}

const maskStyle = computed(() => {
  if (!imageLoaded.value) return {}
  
  // 根據揭示等級創建不同的遮罩效果
  const level = Math.max(1, Math.min(5, props.revealLevel))
  
  // 創建圓形或矩形的透明區域
  const revealPercentage = level * 20 // 每級揭示 20%
  
  // 使用 clip-path 來創建逐漸擴大的透明區域
  const clipPath = getClipPath(level)
  
  return {
    clipPath,
    transition: 'clip-path 0.5s ease-in-out'
  }
})

const getClipPath = (level: number): string => {
  switch (level) {
    case 1:
      // 小圓形，中心位置
      return 'circle(15% at 50% 50%)'
    case 2:
      // 稍大圓形
      return 'circle(25% at 50% 50%)'
    case 3:
      // 更大圓形
      return 'circle(35% at 50% 50%)'
    case 4:
      // 橢圓形
      return 'ellipse(40% 45% at 50% 50%)'
    case 5:
    default:
      // 完全顯示
      return 'none'
  }
}
</script>

<style scoped>
.clip-path-transition {
  transition: clip-path 0.5s ease-in-out;
}
</style>