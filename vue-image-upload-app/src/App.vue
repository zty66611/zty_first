<script setup lang="ts">
import ImageUpload from './components/ImageUpload.vue'
import Login from './components/Login.vue'
import { ref, onMounted } from 'vue'

// 定义用户状态
const user = ref<any>(null);

// 页面加载时检查是否有登录状态
onMounted(() => {
  const savedUser = localStorage.getItem('user');
  if (savedUser) {
    user.value = JSON.parse(savedUser);
  }
});

// 处理登录成功事件
const handleLoginSuccess = (userData: any) => {
  user.value = userData;
  localStorage.setItem('user', JSON.stringify(userData));
};

// 处理登出
const logout = () => {
  user.value = null;
  localStorage.removeItem('user');
};
</script>

<template>
  <div class="app">
    <header>
      <h1>图片分析助手</h1>
    </header>
    <main>
      <div v-if="user">
        <div class="user-info">
          <span>欢迎, {{ user.username }}!</span>
          <button @click="logout">退出登录</button>
        </div>
        <ImageUpload :username="user.username" />
      </div>
      <div v-else>
        <Login @login-success="handleLoginSuccess" />
      </div>
    </main>
  </div>
</template>

<style scoped>
header {
  line-height: 1.5;
  text-align: center; /* 上方居中 */
  margin-bottom: 2rem;
}

header h1 {
  margin: 0;
  padding: 1rem 0;
  font-size: 2rem;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

@media (min-width: 1024px) {
  header {
    display: block; /* 修改为块级元素保持居中 */
    text-align: center;
  }

  .logo {
    margin: 0 auto 2rem;
  }

  header .wrapper {
    display: flex;
    place-items: flex-start;
    flex-wrap: wrap;
  }
}
</style>
