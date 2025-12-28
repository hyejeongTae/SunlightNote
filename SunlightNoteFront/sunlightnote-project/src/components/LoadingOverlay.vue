<template>
  <div class="loading-backdrop" role="status" aria-live="polite">
    <div class="loading-card">
      <div class="spinner" />
      <p class="text">불러오는 중…</p>
    </div>
  </div>
</template>

<style scoped>
.loading-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loading-card {
  background: white;
  border-radius: 16px;
  padding: 18px 18px 14px;
  min-width: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.spinner {
  width: 34px;
  height: 34px;
  border-radius: 999px;
  border: 4px solid rgba(0, 0, 0, 0.12);
  border-top-color: rgba(0, 0, 0, 0.55);
  animation: spin 0.9s linear infinite;
}

.text {
  margin: 0;
  font-size: 14px;
  color: rgba(0,0,0,0.72);
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
