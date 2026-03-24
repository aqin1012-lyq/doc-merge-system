let currentFiles = [];

async function checkHealth() {
    const box = document.getElementById('healthBox');
    box.className = 'health-box';
    box.innerText = '检查中...';
    const res = await fetch('/api/system/health');
    const data = await res.json();
    const health = data.data;
    const ok = health.ollamaReachable && health.embeddingModelReady && health.chatModelReady;
    box.classList.add(ok ? 'health-ok' : (health.ollamaReachable ? 'health-warn' : 'health-fail'));
    box.innerHTML = `
        <p><b>Ollama 地址：</b>${health.ollamaBaseUrl}</p>
        <p><b>Embedding 模型：</b>${health.embeddingModel} - ${health.embeddingModelReady ? '已就绪' : '未就绪'}</p>
        <p><b>对话模型：</b>${health.chatModel} - ${health.chatModelReady ? '已就绪' : '未就绪'}</p>
        <p><b>本地规则降级：</b>${health.fallbackToLocalEnabled ? '支持' : '不支持'}</p>
        <p><b>LLM 融合降级：</b>${health.llmMergeDegraded ? '已降级/可能降级' : '正常'}</p>
        <p><b>结果：</b>${health.message}</p>
    `;
}

async function uploadFiles() {
    const input = document.getElementById('files');
    if (!input.files.length) {
        alert('请选择文件');
        return;
    }
    const formData = new FormData();
    for (const file of input.files) {
        formData.append('files', file);
    }
    const res = await fetch('/api/files/upload', { method: 'POST', body: formData });
    const data = await res.json();
    document.getElementById('uploadResult').innerText = data.success ? '上传成功' : data.message;
    loadFiles();
}

async function loadFiles() {
    const res = await fetch('/api/files');
    const data = await res.json();
    currentFiles = data.data || [];
    const list = document.getElementById('fileList');
    list.innerHTML = '';
    currentFiles.forEach(file => {
        const li = document.createElement('li');
        li.innerHTML = `<label><input type="checkbox" value="${file.id}"> ${file.fileName} (${file.fileType})</label>`;
        list.appendChild(li);
    });
}

async function createTask() {
    const checked = Array.from(document.querySelectorAll('#fileList input[type="checkbox"]:checked'))
        .map(item => Number(item.value));
    const taskName = document.getElementById('taskName').value || '默认合并任务';
    if (!checked.length) {
        alert('请至少选择一个文件');
        return;
    }
    const res = await fetch('/api/tasks', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ taskName, fileIds: checked })
    });
    const data = await res.json();
    document.getElementById('taskCreateResult').innerText = data.success ? '任务创建成功' : data.message;
    loadTasks();
}

async function loadTasks() {
    const res = await fetch('/api/tasks');
    const data = await res.json();
    const taskList = document.getElementById('taskList');
    taskList.innerHTML = '';
    (data.data || []).forEach(task => {
        const div = document.createElement('div');
        div.className = 'task-box';
        div.innerHTML = `
            <h3>${task.taskName}</h3>
            <p>状态：${task.status}</p>
            <p>任务ID：${task.id}</p>
            <p>
                <a href="/api/tasks/${task.id}/export/txt" target="_blank">导出 TXT</a> |
                <a href="/api/tasks/${task.id}/export/word" target="_blank">导出 Word</a> |
                <a href="/api/tasks/${task.id}/export/pdf" target="_blank">导出 PDF</a>
            </p>
            <pre>${task.resultContent || ''}</pre>
        `;
        taskList.appendChild(div);
    });
}

window.onload = function() {
    checkHealth();
    loadFiles();
    loadTasks();
}
