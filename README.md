# 智能文档合并系统（本地离线 Ollama 版）

## 特性
- 文档仅在本机处理，不上传外部服务
- 本地 Ollama embedding 判重
- 本地 Ollama 大模型融合重复段落
- 支持 TXT / Word / PDF 导出
- 默认仅监听 127.0.0.1，适合高安全场景

## 依赖
- Java 17+
- Ollama
- qwen3-embedding:0.6b
- qwen2.5:7b

## 检查 Ollama
```bash
ollama --version
ollama list
```

## 启动前确认模型存在
```bash
ollama list
```
应至少包含：
- qwen3-embedding:0.6b
- qwen2.5:7b

## 启动方式
### macOS / Linux
```bash
./scripts/start.sh
```

### Windows
```bat
scripts\start.bat
```

## 访问
http://127.0.0.1:8080

## 配置文件
- `src/main/resources/application.yml`：开发默认配置
- `config/application-offline.yml`：离线部署配置
