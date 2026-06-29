<script setup lang="ts"></script>

<template>
  <div class="layout">
    <header class="topbar">
      <h1>🛍️ Mall AI 控制台</h1>
      <nav>
        <RouterLink to="/search">语义搜索</RouterLink>
        <RouterLink to="/recommend">智能推荐</RouterLink>
        <RouterLink to="/chat">智能客服</RouterLink>
      </nav>
    </header>
    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 28px;
  background: var(--card);
  border-bottom: 1px solid var(--border);
}

.topbar h1 {
  font-size: 18px;
  margin: 0;
}

nav {
  display: flex;
  gap: 18px;
}

nav a {
  text-decoration: none;
  color: var(--muted);
  font-size: 14px;
}

nav a.router-link-active {
  color: var(--primary);
  font-weight: 600;
}

.content {
  max-width: 880px;
  margin: 28px auto;
  padding: 0 20px;
}
</style>
