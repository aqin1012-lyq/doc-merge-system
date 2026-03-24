# 公司电脑本地离线部署清单

## 一、部署目标
- 文档不出公司电脑
- Java 服务本地运行
- Ollama 本地运行
- 语义去重和段落融合全部在本地完成

## 二、必须准备
### 1. 运行环境
- Java 17+
- Ollama

### 2. 模型
- qwen3-embedding:0.6b
- qwen2.5:7b

### 3. 应用文件
- target/doc-merge-system-1.0.0.jar
- config/application-offline.yml
- scripts/start.sh 或 scripts/start.bat

## 三、部署前检查
### Java
```bash
java -version
```

### Ollama
```bash
ollama --version
ollama list
```

确认模型存在：
- qwen3-embedding:0.6b
- qwen2.5:7b

## 四、启动步骤
### macOS / Linux
```bash
./scripts/start.sh
```

### Windows
```bat
scripts\start.bat
```

## 五、访问地址
```text
http://127.0.0.1:8080
```

## 六、页面自检项
进入首页后点击“检查本地模型环境”，确认：
- Ollama 可访问
- Embedding 模型已就绪
- 对话模型已就绪

## 七、安全建议
- 保持服务仅绑定 127.0.0.1
- 不启用任何外部 API
- 不将日志上传外部系统
- 不在日志中打印完整文档正文
- 上传、导出、数据库目录定期本地备份

## 八、故障排查
### 1. 无法连接 Ollama
检查：
```bash
ollama list
```

### 2. 模型不存在
拉取模型：
```bash
ollama pull qwen3-embedding:0.6b
ollama pull qwen2.5:7b
```

### 3. 页面打不开
检查 8080 端口是否被占用，或修改 application-offline.yml 中端口配置。
