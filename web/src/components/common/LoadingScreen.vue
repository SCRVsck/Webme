<script setup lang="ts">
</script>

<template>
  <div class="loading-screen">
    <div class="spinner">
      <div class="hexagon" />
    </div>
    <p class="loading-text">Loading...</p>
  </div>
</template>

<style scoped>
.loading-screen { position:fixed;inset:0;display:flex;flex-direction:column;align-items:center;justify-content:center;background:var(--bg-primary,#0a0a0a);z-index:9999; }
.spinner { width:60px;height:60px;position:relative;animation:spin 2s linear infinite; }
.hexagon { width:100%;height:100%;position:relative; }
.hexagon::before,.hexagon::after { content:'';position:absolute;width:100%;height:100%;border:2px solid transparent;border-top-color:var(--accent-cyan,#00f0ff);border-radius:50%; }
.hexagon::before { animation:spin 1.5s linear infinite; }
.hexagon::after { width:70%;height:70%;top:15%;left:15%;border-top-color:transparent;border-right-color:var(--accent-cyan,#00f0ff);animation:spin 1s linear infinite reverse; }
@keyframes spin { to { transform:rotate(360deg); } }
.loading-text { margin-top:20px;font-size:14px;color:var(--accent-cyan,#00f0ff);font-family:var(--font-family);letter-spacing:2px;text-transform:uppercase; }
</style>
