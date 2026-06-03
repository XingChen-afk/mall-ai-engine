<script setup lang="ts">
import { ref } from 'vue'

import { chat } from '../api'

interface Bubble {
  role: 'user' | 'assistant'
  content: string
  refs?: string[]
}

const input = ref('有没有适合学生党的千元手机？')
const conversationId = ref<string | undefined>(undefined)
const messages = ref<Bubble[]>([])
const loading = ref(false)

async function onSend() {
  const text = input.value.trim()
  if (!text || loading.value) return
  messages.value.push({ role: 'user', content: text })
  input.value = ''
  loading.value = true
  try {
    const reply = await chat(text, conversationId.value)
    conversationId.value = reply.conversationId
    messages.value.push({
      role: 'assistant',
      content: reply.answer,
      refs: reply.referencedProducts
    })
  } catch {
    messages.value.push({ role: 'assistant', content: '出错了，请确认后端服务已启动。' })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="card">
    <h2>智能客服</h2>
    <p class="hint">先检索相关商品资料，再交给大模型作答（RAG）。会保留多轮上下文。</p>

    <div class="chat">
      <div v-for="(m, i) in messages" :key="i" :class="['bubble', m.role]">
        <div class="text">{{ m.content }}</div>
        <div v-if="m.refs && m.refs.length" class="refs">参考：{{ m.refs.join('、') }}</div>
      </div>
    </div>

    <div class="row">
      <input v-model="input" placeholder="问点什么…" @keyup.enter="onSend" />
      <button :disabled="loading" @click="onSend">{{ loading ? '思考中…' : '发送' }}</button>
    </div>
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

.chat {
  min-height: 220px;
  margin: 16px 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.bubble {
  max-width: 80%;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 14px;
  line-height: 1.5;
}

.bubble.user {
  align-self: flex-end;
  background: var(--primary);
  color: #fff;
}

.bubble.assistant {
  align-self: flex-start;
  background: #eef1f6;
}

.refs {
  margin-top: 6px;
  font-size: 12px;
  color: var(--muted);
}

.row {
  display: flex;
  gap: 10px;
}

.row input {
  flex: 1;
}
</style>
