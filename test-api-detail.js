const https = require('https');

const options = {
  hostname: 'dashscope.aliyuncs.com',
  path: '/compatible-mode/v1/chat/completions',
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer sk-3d79275c1b014d099ea44777b962f40b'
  }
};

const req = https.request(options, (res) => {
  console.log(`状态码: ${res.statusCode}`);
  console.log('响应头:', res.headers);

  let responseData = '';
  res.on('data', (d) => {
    responseData += d;
  });

  res.on('end', () => {
    console.log('响应体:', responseData);
    try {
      const jsonData = JSON.parse(responseData);
      console.log('解析后的响应:', jsonData);
    } catch (e) {
      console.error('解析响应失败:', e);
    }
  });
});

req.on('error', (e) => {
  console.error(`请求遇到问题: ${e.message}`);
});

// 使用测试图片数据
const testBase64 = 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=';

// 写入请求体
req.write(JSON.stringify({
  model: 'qwen-vl-max-latest',
  messages: [{
    role: 'user',
    content: [{
      type: 'image',
      data: testBase64
    }, {
      type: 'text',
      text: '请分析图片内容'
    }]
  }]
}));
req.end();