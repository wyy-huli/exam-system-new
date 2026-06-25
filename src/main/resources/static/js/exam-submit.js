// 交卷确认页面
document.addEventListener('DOMContentLoaded', function() {
    const confirmButton = document.getElementById('confirmSubmit');

    if (confirmButton) {
        confirmButton.addEventListener('click', function() {
            // 禁用按钮防止重复点击
            confirmButton.disabled = true;
            confirmButton.textContent = '提交中...';

            // 获取当前时间（用于记录用时）
            const timeUsed = Math.floor(Date.now() / 1000) - window.startTime;

            // 提交试卷
            fetch('/exam/submit', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    paperId: paperId,
                    paperCode: window.paperCode,
                    timeUsed: timeUsed
                })
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    // 提交成功，跳转到结果页面
                    window.location.href = '/exam/result?paperId=' + paperId;
                } else {
                    alert('提交失败: ' + data.message);
                    confirmButton.disabled = false;
                    confirmButton.textContent = '确认交卷';
                }
            })
            .catch(error => {
                console.error('提交试卷错误:', error);
                alert('网络错误，请稍后重试');
                confirmButton.disabled = false;
                confirmButton.textContent = '确认交卷';
            });
        });
    }
});