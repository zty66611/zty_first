<template>
  <div class="app-container">
    <div class="header" style="text-align: center; margin-bottom: 2rem;">
      <h1 style="margin: 0; padding: 1rem 0; font-size: 2rem;">图片分析助手</h1>
      <p>上传本地图片或输入在线图片URL，使用AI模型进行分析</p>
    </div>
    <div class="upload-container">
      <h2>图片输入</h2>
    <div class="input-group">
      <div class="input-wrapper">
        <label for="urlInput">在线图片URL:</label>
        <div class="url-input-container">
          <input
            type="text"
            id="urlInput"
            v-model="imageUrl"
            placeholder="输入图片URL地址"
            @keyup.enter="loadImageFromUrl"
          />
          <button @click="loadImageFromUrl" :disabled="!imageUrl">加载</button>
        </div>
      </div>
      <div class="input-wrapper">
        <label>本地图片上传:</label>
        <label class="file-label">
          选择文件
          <input
            type="file"
            accept="image/*"
            @change="handleFileUpload"
            ref="fileInput"
          />
        </label>
        <p>或拖放图片到此处</p>
      </div>
    </div>
    <button 
      @click="analyzeImage" 
      :disabled="!imageData"
    >
      分析图片
    </button>
    
    <div class="image-preview-container">
      <img 
        v-if="imageData" 
        :src="imageData" 
        class="image-preview"
      />
    </div>
    
    <div class="results" v-if="results">
      <h3>分析结果</h3>
      <p>{{ results }}</p>
    </div>
  </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref } from 'vue';

export default defineComponent({
  name: 'ImageUpload',
  props: {
    username: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      imageData: null as string | null,
      imageUrl: '' as string,
      results: null as string | null,
      loading: false as boolean
    }
  },
  methods: {
    loadImageFromUrl() {
      if (!this.imageUrl) return;

      this.loading = true;
      // 创建一个临时图片来验证URL是否有效
      const img = new Image();
      img.onload = () => {
        this.imageData = this.imageUrl;
        this.loading = false;
      };
      img.onerror = () => {
        this.results = '图片URL无效，请检查地址后重试';
        this.loading = false;
      };
      img.src = this.imageUrl;
    },
    handleFileUpload(event: Event) {
      const input = event.target as HTMLInputElement;
      const file = input.files?.[0];
      if (file) {
        this.readFile(file);
      }
    },
    readFile(file: File) {
      const reader = new FileReader();
      reader.onload = (event) => {
        this.imageData = event.target?.result as string;
      };
      reader.readAsDataURL(file);
    },
    async analyzeImage() {
      if (!this.imageData) return;
      
      try {
        this.loading = true;
        
        // 1. 上传图片到后端
        const formData = new FormData();
        // 从base64创建Blob
        const base64Data = this.imageData.split(',')[1];
        const byteCharacters = atob(base64Data);
        const byteNumbers = new Array(byteCharacters.length);
        for (let i = 0; i < byteCharacters.length; i++) {
          byteNumbers[i] = byteCharacters.charCodeAt(i);
        }
        const byteArray = new Uint8Array(byteNumbers);
        const blob = new Blob([byteArray], { type: 'image/jpeg' });
        formData.append('file', blob, 'image.jpg');
        formData.append('username', 'testuser'); // 实际应用中应从登录状态获取用户名

        // 获取localStorage中的token
        const user = localStorage.getItem('user');
        const token = user ? JSON.parse(user).token : '';

        const uploadResponse = await fetch('http://localhost:8080/api/images/upload', {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`
          },
          body: formData
        });

        if (!uploadResponse.ok) {
          throw new Error(`图片上传失败: ${uploadResponse.status}`);
        }

        const imageData = await uploadResponse.json();
        const imageId = imageData.id;

        // 2. 调用分析接口
        const analyzeResponse = await fetch(`http://localhost:8080/api/images/${imageId}/analyze`, {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });

        if (!analyzeResponse.ok) {
          throw new Error(`分析请求失败: ${analyzeResponse.status}`);
        }

        const analysisResult = await analyzeResponse.text();
        this.results = analysisResult || '未获取到有效结果';
      } catch (error) {
        console.error('API调用错误:', error);
        this.results = `分析失败: ${error.message}`;
      } finally {
        this.loading = false;
      }
    }
  },
  mounted() {
    // 添加拖放功能
    const dropArea = this.$el as HTMLElement;
    
    dropArea.addEventListener('dragover', (e: DragEvent) => {
      e.preventDefault();
      dropArea.style.borderColor = '#4CAF50';
    });
    
    dropArea.addEventListener('dragleave', () => {
      dropArea.style.borderColor = '#ccc';
    });
    
    dropArea.addEventListener('drop', (e: DragEvent) => {
      e.preventDefault();
      dropArea.style.borderColor = '#ccc';
      
      const file = e.dataTransfer?.files[0];
      if (file && file.type.match('image.*')) {
        this.readFile(file);
      }
    });
  }
});
</script>

<style scoped>
.app-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h1 {
  color: #2c3e50;
  font-size: 28px;
  margin-bottom: 10px;
}

.header p {
  color: #7f8c8d;
  font-size: 16px;
}

.upload-container {
  border: 2px dashed #42b983;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  margin: 20px auto;
  max-width: 600px;
  transition: all 0.3s ease;
  background-color: #f8f9fa;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 20px;
}

.input-wrapper {
  text-align: left;
}

.input-wrapper label {
  display: block;
  margin-bottom: 8px;
  color: #2c3e50;
  font-weight: 500;
}

.url-input-container {
  display: flex;
  gap: 10px;
}

.url-input-container input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.file-label {
  display: inline-block;
  background-color: #42b983;
  color: white;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.file-label:hover {
  background-color: #3aa876;
}

.upload-container:hover {
  border-color: #42b983;
  box-shadow: 0 0 10px rgba(66, 185, 131, 0.2);
}

h2 {
  color: #2c3e50;
  margin-bottom: 20px;
}

input[type="file"] {
  display: none;
}

p {
  color: #7f8c8d;
  margin: 15px 0;
}

.image-preview-container {
  margin: 20px 0;
  padding: 10px;
  border-radius: 8px;
  background-color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.image-preview {
  max-width: 100%;
  max-height: 400px;
  border-radius: 4px;
  object-fit: contain;
}

button {
  background-color: #42b983;
  color: white;
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 5px rgba(66, 185, 131, 0.3);
}

button:hover {
  background-color: #3aa876;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(66, 185, 131, 0.3);
}

button:disabled {
  background-color: #bdc3c7;
  transform: none;
  box-shadow: none;
  cursor: not-allowed;
}

.results {
  margin-top: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #42b983;
}

.results h3 {
  color: #2c3e50;
  margin-bottom: 10px;
}

.results p {
  color: #34495e;
  margin: 0;
}
</style>