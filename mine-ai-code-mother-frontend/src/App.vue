<script setup lang="ts">
import { reactive } from 'vue'
import BasicLayout from '@/layouts/BasicLayout.vue'

// 全局主题：简约淡蓝色系
const themeConfig = reactive({
  token: {
    colorPrimary: '#3D8BFF',
    colorInfo: '#3D8BFF',
    colorLink: '#3D8BFF',
    colorLinkHover: '#6FB1FF',
    colorSuccess: '#34C77B',
    colorWarning: '#F5A524',
    colorError: '#F56565',
    colorBgLayout: '#F3F8FE',
    colorBgContainer: '#FFFFFF',
    colorBorder: '#DCE9F7',
    colorBorderSecondary: '#E8F1FA',
    colorText: '#223A5E',
    colorTextSecondary: '#5B7698',
    borderRadius: 10,
    borderRadiusLG: 14,
    fontSize: 14,
  },
  components: {
    Button: {
      borderRadius: 10,
      fontWeight: 500,
    },
    Input: {
      borderRadius: 10,
      activeShadow: '0 0 0 3px rgba(61, 139, 255, 0.12)',
    },
    Card: {
      borderRadiusLG: 14,
    },
    Table: {
      headerBg: '#F4F9FF',
      headerColor: '#3D5A80',
      rowHoverBg: '#F7FBFF',
      borderColor: '#E8F1FA',
    },
    Modal: {
      borderRadiusLG: 16,
    },
  },
})
</script>

<template>
  <a-config-provider :theme="themeConfig">
    <BasicLayout />
  </a-config-provider>
</template>

<style>
/* 全局样式：清爽淡蓝简约风 */
* {
  box-sizing: border-box;
}

html,
body {
  margin: 0;
  padding: 0;
  min-height: 100%;
}

body {
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', 'Roboto', 'Oxygen', 'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans',
    'Helvetica Neue', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  overflow-x: hidden;
  background:
    radial-gradient(1200px 500px at 15% -10%, rgba(141, 208, 255, 0.18) 0%, transparent 60%),
    radial-gradient(1000px 420px at 90% 10%, rgba(61, 139, 255, 0.1) 0%, transparent 55%),
    linear-gradient(180deg, #f4f9ff 0%, #f0f6fd 50%, #f6faff 100%);
  background-attachment: fixed;
  color: #223a5e;
}

/* 全局滚动条：淡蓝细条 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-thumb {
  background: #c8ddf5;
  border-radius: 8px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a9cbf0;
}

::-webkit-scrollbar-track {
  background: transparent;
}

a {
  color: #3d8bff;
  text-decoration: none;
}

a:hover {
  color: #6fb1ff;
}
</style>
