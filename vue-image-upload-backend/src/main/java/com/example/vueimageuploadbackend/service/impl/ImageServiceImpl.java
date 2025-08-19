package com.example.vueimageuploadbackend.service.impl;

import com.example.vueimageuploadbackend.model.Image;
import com.example.vueimageuploadbackend.model.User;
import com.example.vueimageuploadbackend.repository.ImageRepository;
import com.example.vueimageuploadbackend.service.ImageService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageServiceImpl implements ImageService {

    private static final Logger log = LoggerFactory.getLogger(ImageServiceImpl.class);
    private final ImageRepository imageRepository;
    private final String uploadDir;
    
    @Value("${qwenvl.api.url}")
    private String qwenVlApiUrl;
    
    @Value("${qwenvl.api.key}")
    private String qwenVlApiKey;

    @Autowired
    public ImageServiceImpl(ImageRepository imageRepository, @Value("${upload.dir:/uploads}") String uploadDir) {
        this.imageRepository = imageRepository;
        this.uploadDir = uploadDir;

        // 确保上传目录存在
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
            } catch (IOException e) {
                throw new RuntimeException("无法创建上传目录", e);
            }
        }
    }

    @Override
    public Image uploadImage(MultipartFile file, User user) {
        if (file.isEmpty()) {
            throw new RuntimeException("上传的文件为空");
        }

        try {
            // 生成唯一文件名
            String fileName = UUID.randomUUID() + "-" + file.getOriginalFilename();
            Path targetLocation = Paths.get(uploadDir).resolve(fileName);

            // 保存文件
            Files.copy(file.getInputStream(), targetLocation);

            // 创建图片实体
            Image image = new Image();
            image.setFilename(fileName);
            image.setFilepath(targetLocation.toString());
            image.setFileSize(file.getSize());
            image.setContentType(file.getContentType());
            image.setUser(user);

            return imageRepository.save(image);
        } catch (IOException ex) {
            throw new RuntimeException("文件上传失败", ex);
        }
    }

    @Override
    public Image getImageById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图片不存在: " + id));
    }

    @Override
    public List<Image> getImagesByUser(User user) {
        return imageRepository.findByUser(user);
    }

    @Override
    public void deleteImage(Long id) {
        Image image = getImageById(id);

        try {
            // 删除物理文件
            Path filePath = Paths.get(image.getFilepath());
            Files.deleteIfExists(filePath);

            // 删除数据库记录
            imageRepository.delete(image);
        } catch (IOException ex) {
            throw new RuntimeException("文件删除失败", ex);
        }
    }

    @Override
    public String analyzeImage(Image image) {
        try {
            log.info("开始分析图片，ID: {}", image.getId());
            // 读取图片文件内容
            Path imagePath = Paths.get(image.getFilepath());
            log.info("找到图片: {}, 路径: {}", image.getFilename(), image.getFilepath());
            byte[] imageData = Files.readAllBytes(imagePath);
            
            // 将图片转换为Base64编码，以便通过API发送
            String base64Image = Base64.getEncoder().encodeToString(imageData);
            log.info("图片转换为Base64成功，大小: {} KB", base64Image.length() / 1024);
            
            // 调用Qwen-VL等多模态模型API进行图片分析
            String imageDescription = callQwenVlApi(base64Image, image.getContentType());
            
            // 添加API结果日志
            log.info("Qwen-VL API调用成功，返回结果长度: {} 字符", imageDescription.length());
            log.info("结果前50字符: {}", imageDescription.substring(0, Math.min(50, imageDescription.length())));
            
            // 临时解决方案：直接返回结果，不保存到数据库
            // 避免因数据库编码问题导致404错误
            log.info("临时解决方案：直接返回结果，不保存到数据库");
            
            return imageDescription;
        } catch (IOException e) {
            log.error("读取图片文件时出错: {}", e.getMessage(), e);
            throw new RuntimeException("读取图片文件失败", e);
        } catch (Exception e) {
            log.error("分析图片时出错: {}", e.getMessage(), e);
            throw new RuntimeException("图片分析失败", e);
        }
    }
    
    /**
     * 调用Qwen-VL多模态模型API进行图片分析
     * @param base64Image Base64编码的图片数据
     * @param contentType 图片内容类型
     * @return 图片描述结果
     */
    private String callQwenVlApi(String base64Image, String contentType) {
        try {
            // 创建HTTP客户端
            HttpClient httpClient = HttpClient.newHttpClient();
            
            // 构建符合阿里云DashScope API兼容模式的请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-vl-plus"); // 使用Qwen-VL Plus模型
            
            // 创建消息列表
            List<Map<String, Object>> messages = new ArrayList<>();
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            
            // 创建消息内容
            List<Map<String, Object>> content = new ArrayList<>();
            
            // 添加文本内容
            Map<String, Object> textContent = new HashMap<>();
            textContent.put("type", "text");
            textContent.put("text", "请详细描述这张图片的内容，包括物体、场景、颜色等信息。");
            content.add(textContent);
            
            // 添加图片内容
            Map<String, Object> imageContent = new HashMap<>();
            imageContent.put("type", "image_url");
            Map<String, String> imageUrl = new HashMap<>();
            imageUrl.put("url", "data:" + contentType + ";base64," + base64Image);
            imageContent.put("image_url", imageUrl);
            content.add(imageContent);
            
            message.put("content", content);
            messages.add(message);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 1000);
            
            // 转换为JSON
            String jsonBody = new ObjectMapper().writeValueAsString(requestBody);
            System.out.println("API请求体: " + jsonBody); // 调试日志
            
            // 创建请求
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(qwenVlApiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + getApiKey())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
            
            // 发送请求并获取响应
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            // 检查响应状态
            if (response.statusCode() != 200) {
                System.err.println("API响应状态码: " + response.statusCode());
                System.err.println("API响应内容: " + response.body());
                throw new RuntimeException("Qwen-VL API调用失败: " + response.statusCode() + " - " + response.body());
            }
            
            // 输出完整响应用于调试
            System.out.println("API响应: " + response.body());
            
            // 解析响应结果 - 阿里云DashScope API兼容模式的响应格式
            JsonNode rootNode = new ObjectMapper().readTree(response.body());
            JsonNode choicesNode = rootNode.path("choices");
            if (choicesNode.isArray() && choicesNode.size() > 0) {
                String description = choicesNode.get(0).path("message").path("content").asText();
                return description;
            } else {
                throw new RuntimeException("无效的API响应格式: 缺少choices数组");
            }
        } catch (Exception e) {
            // 如果API调用失败，返回一个默认的描述并打印异常信息用于调试
            System.err.println("Qwen-VL API调用异常: " + e.getMessage());
            e.printStackTrace();
            return "这是一张" + (contentType != null ? contentType : "未知类型") + "图片";
        }
    }
    
    /**
     * 获取API密钥，实际应用中应从配置文件或环境变量中读取
     */
    /**
     * 获取API密钥
     * 从配置文件中读取API密钥
     */
    private String getApiKey() {
        return qwenVlApiKey;
    }
}