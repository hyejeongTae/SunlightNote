<script setup>
defineProps({
  show: Boolean,
  title: {
    type: String,
    default: '알림'
  },
  message: {
    type: String,
    default: ''
  }
})

defineEmits(['close'])
</script>

<template>
  <div v-if="show" class="modal-overlay" @click="$emit('close')">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3>{{ title }}</h3>
        <button @click="$emit('close')" class="close-btn">✕</button>
      </div>

      <div class="modal-body">
        <p>{{ message }}</p>
      </div>

      <div class="btn-group">
        <button @click="$emit('close')" class="confirm-btn">확인</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal-content {
  background-color: white;
  width: 90%;
  max-width: 300px;
  border-radius: 1rem;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0;
}

.close-btn {
  font-size: 1.5rem;
  color: var(--muted-foreground);
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
}

.modal-body {
  text-align: center;
  color: var(--foreground);
  font-size: 1rem;
  white-space: pre-wrap;
}

.btn-group {
  display: flex;
  width: 100%;
}

.confirm-btn {
  width: 100%;
  padding: 0.75rem;
  border-radius: 0.5rem;
  background-color: var(--primary);
  color: white;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
}

.confirm-btn:hover {
  opacity: 0.9;
}
</style>
