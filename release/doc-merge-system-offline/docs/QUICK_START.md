# 快速开始

## 目录说明
- app/: 应用 jar
- config/: 配置文件
- data/: 本地数据目录
- logs/: 日志目录
- scripts/: 启动与检查脚本
- docs/: 说明文档

## 启动前检查
### macOS / Linux
```bash
./scripts/check-env.sh
```

### Windows
```bat
scripts\check-env.bat
```

确认以下模型存在：
- qwen3-embedding:0.6b
- qwen2.5:7b

## 启动应用
### macOS / Linux
```bash
./scripts/start.sh
```

### Windows
```bat
scripts\start.bat
```

## 访问
浏览器打开：

http://127.0.0.1:8080

## 首次使用
1. 点击“检查本地模型环境”
2. 确认 Ollama 和模型都已就绪
3. 上传文档
4. 创建合并任务
5. 导出 Word/PDF
