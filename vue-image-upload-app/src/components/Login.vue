<template>
  <div class="login-container">
    <div class="login-form">
      <h2>用户登录</h2>
      <div class="form-group">
        <label for="username">用户名:</label>
        <input
          type="text"
          id="username"
          v-model="username"
          placeholder="输入用户名"
        />
      </div>
      <div class="form-group">
        <label for="password">密码:</label>
        <input
          type="password"
          id="password"
          v-model="password"
          placeholder="输入密码"
        />
      </div>
      <button @click="login" :disabled="!username || !password">登录</button>
      <p v-if="error" class="error-message">{{ error }}</p>
      <p class="register-link">
        还没有账号? <a href="#" @click.prevent="showRegister = true">立即注册</a>
      </p>
    </div>

    <div class="register-form" v-if="showRegister">
      <h2>用户注册</h2>
      <div class="form-group">
        <label for="regUsername">用户名:</label>
        <input
          type="text"
          id="regUsername"
          v-model="regUsername"
          placeholder="输入用户名"
        />
      </div>
      <div class="form-group">
        <label for="regEmail">邮箱:</label>
        <input
          type="email"
          id="regEmail"
          v-model="regEmail"
          placeholder="输入邮箱"
        />
      </div>
      <div class="form-group">
        <label for="regPassword">密码:</label>
        <input
          type="password"
          id="regPassword"
          v-model="regPassword"
          placeholder="输入密码"
        />
      </div>
      <button @click="register" :disabled="!regUsername || !regEmail || !regPassword">注册</button>
      <p v-if="regError" class="error-message">{{ regError }}</p>
      <p v-if="regSuccess" class="success-message">{{ regSuccess }}</p>
      <p class="login-link">
        已有账号? <a href="#" @click.prevent="showRegister = false">返回登录</a>
      </p>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref } from 'vue';

export default defineComponent({
  name: 'Login',
  data() {
    return {
      username: '' as string,
      password: '' as string,
      error: '' as string | null,
      showRegister: false as boolean,
      regUsername: '' as string,
      regEmail: '' as string,
      regPassword: '' as string,
      regError: '' as string | null,
      regSuccess: '' as string | null
    }
  },
  methods: {
    async login() {
      try {
        this.error = null;
        const response = await fetch('http://localhost:8080/api/auth/login', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            username: this.username,
            password: this.password
          })
        });

        if (!response.ok) {
          const errorData = await response.json();
          throw new Error(errorData.message || '登录失败');
        }

        const data = await response.json();
        // 存储用户信息到localStorage
        localStorage.setItem('user', JSON.stringify(data));
        // 触发父组件的登录成功事件
        this.$emit('login-success', data);
      } catch (error) {
        console.error('登录错误:', error);
        this.error = error.message;
      }
    },
    async register() {
      try {
        this.regError = null;
        this.regSuccess = null;
        const response = await fetch('http://localhost:8080/api/auth/register', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            username: this.regUsername,
            email: this.regEmail,
            password: this.regPassword
          })
        });

        if (!response.ok) {
          const errorData = await response.json();
          throw new Error(errorData.message || '注册失败');
        }

        this.regSuccess = '注册成功，请登录';
        this.showRegister = false;
      } catch (error) {
        console.error('注册错误:', error);
        this.regError = error.message;
      }
    }
  }
});
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.login-form,
.register-form {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

h2 {
  color: #2c3e50;
  margin-bottom: 20px;
  text-align: center;
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  margin-bottom: 5px;
  color: #34495e;
}

input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

button:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.error-message {
  color: #e74c3c;
  margin-top: 10px;
  text-align: center;
}

success-message {
  color: #2ecc71;
  margin-top: 10px;
  text-align: center;
}

.register-link,
.login-link {
  margin-top: 15px;
  text-align: center;
}

a {
  color: #3498db;
  text-decoration: none;
}

a:hover {
  text-decoration: underline;
}
</style>