<template>
  <a-layout-footer class="footer">
    <div class="footer-content">
      <p class="copyright">
        <a
          href="https://github.com/cjh3729"
          target="_blank"
          rel="noopener noreferrer"
          class="author-link"
        >
        我的项目 by cjh
        </a>
      </p>
    </div>
  </a-layout-footer>
</template>

<script setup lang="ts">
// 无需额外的响应式数据
</script>

<style scoped>
.footer {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  text-align: center;
  padding: 18px 24px;
  margin-top: 32px;
  border-top: 1px solid rgba(61, 139, 255, 0.1);
}

.copyright {
  margin: 0;
  color: #7b93b3;
  font-size: 13px;
  letter-spacing: 0.3px;
}

.author-link {
  color: #5b7698;
  transition: color 0.3s;
}

.author-link:hover {
  color: #3d8bff;
}
</style>
