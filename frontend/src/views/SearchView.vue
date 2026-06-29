<script setup lang="ts">
import { ref } from 'vue'

import { search } from '../api'
import type { SearchHit } from '../api/types'

const query = ref('适合跑步戴的耳机')
const hits = ref<SearchHit[]>([])
const loading = ref(false)
const error = ref('')

async function onSearch() {
  if (!query.value.trim()) return
  loading.value = true
  error.value = ''
  try {
    hits.value = await search(query.value, 10)
  } catch {
    error.value = '搜索失败，请确认后端服务已启动'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="card">
    <h2>语义搜索</h2>
    <p class="hint">用自然语言描述需求，按语义相似度召回商品。</p>
    <div class="row">
      <input v-model="query" placeholder="例如：性价比高的千元手机" @keyup.enter="onSearch" />
      <button :disabled="loading" @click="onSearch">{{ loading ? '搜索中…' : '搜索' }}</button>
    </div>

    <p v-if="error" class="error">{{ error }}</p>

    <ul v-if="hits.length" class="list">
      <li v-for="hit in hits" :key="hit.productId">
        <div class="title">{{ hit.title }}</div>
        <div class="meta">
          <span>{{ hit.category }}</span>
          <span>¥{{ hit.price }}</span>
          <span class="score">相似度 {{ hit.score.toFixed(3) }}</span>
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

.row input {
  flex: 1;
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
