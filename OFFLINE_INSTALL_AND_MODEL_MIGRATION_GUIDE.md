# 公司电脑离线安装与模型迁移指南

## 适用场景
- 公司电脑安全要求高
- 文档不能上传外部服务
- 需要本地离线运行文档合并系统与本地模型

## 一、目标
在公司电脑本地运行：
- Java 文档合并系统
- Ollama
- embedding 模型
- LLM 模型
- 本地数据库与本地文件目录

## 二、需要提前准备
1. `doc-merge-system-offline.zip`
2. Java 17 安装包
3. Ollama 安装包
4. 模型：
   - qwen3-embedding:0.6b
   - qwen2.5:7b

## 三、准备机操作
```bash
ollama pull qwen3-embedding:0.6b
ollama pull qwen2.5:7b
ollama list
```
确认模型已存在。

## 四、离线迁移建议
### 方案 A：公司电脑可短暂联网
直接在公司电脑执行：
```bash
ollama pull qwen3-embedding:0.6b
ollama pull qwen2.5:7b
```

### 方案 B：完全离线
在准备机上打包 Ollama 数据目录，再拷贝到公司电脑恢复。
常见目录可先从用户目录下的 `.ollama` 检查。

## 五、公司电脑部署步骤
1. 安装 Java，执行：
```bash
java -version
```
2. 安装 Ollama，执行：
```bash
ollama --version
```
3. 恢复模型目录后执行：
```bash
ollama list
```
确认以下模型存在：
- qwen3-embedding:0.6b
- qwen2.5:7b
4. 解压发布包
5. 执行环境检查脚本
6. 启动系统
7. 页面点击“检查本地模型环境”

## 六、启动命令
### macOS / Linux
```bash
./scripts/check-env.sh
./scripts/start.sh
```

### Windows
```bat
scripts\check-env.bat
scripts\start.bat
```

## 七、访问
```text
http://127.0.0.1:8080
```

## 八、安全建议
- 仅绑定 127.0.0.1
- 不调用任何外部 API
- 日志中不要记录完整文档正文
- 使用可信介质传递发布包与模型文件
