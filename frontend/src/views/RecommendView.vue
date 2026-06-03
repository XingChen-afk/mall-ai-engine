<script setup lang="ts">
import { ref } from 'vue'

import { recommend } from '../api'
import type { Recommendation } from '../api/types'

const userId = ref('u1')
const items = ref<Recommendation[]>([])
const loading = ref(false)
const error = ref('')

async function onLoad() {
  if (!userId.value.trim()) return
  loading.value = true
  error.value = ''
  try {
    items.value = await recommend(userId.value, 10)
  } catch {
    error.value = '获取推荐失败，请确认后端服务已启动'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="card">
    <h2>智能推荐</h2>
    <p class="hint">基于用户最近行为做语义召回，再用向量相似度重排；无历史时回退热门兜底。</p>
    <div class="row">
      <input v-model="userId" placeholder="用户 id，例如 u1" @keyup.enter="onLoad" />
      <button :disabled="loading" @click="onLoad">{{ loading ? '加载中…' : '获取推荐' }}</button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <ul v-if="items.length" class="list">
      <li v-for="item in items" :key="item.productId">
        <div class="title">{{ item.title }}</div>
        <div class="meta">
          <span>{{ item.category }}</span>
          <span>¥{{ item.price }}</span>
          <span class="score">评分 {{ item.score.toFixed(3) }}</span>
        </div>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 10px;
  padding: 22px;
}

.hint {
  color: var(--muted);
  font-size: 13px;
}

.row {
  display: flex;
  gap: 10px;
}

.list {
  list-style: none;
  padding: 0;
  margin: 18px 0 0;
}

.list li {
  padding: 12px 0;
  border-bottom: 1px solid var(--border);
}

.title {
  font-weight: 600;
}

.meta {
  display: flex;
  gap: 16px;
  color: var(--muted);
  font-size: 13px;
  margin-top: 4px;
}

.score {
  color: var(--primary);
}

.error {
  color: #d23b3b;
}
</style>
