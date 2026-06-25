// 考试计时器功能
class ExamTimer {
    constructor() {
        this.totalSeconds = window.examConfig.timeLimit;
        this.remainingSeconds = this.totalSeconds - window.examConfig.timeUsed;
        this.intervalId = null;
        this.isRunning = false;
        this.updateInterval = 1000; // 1秒更新一次
        this.saveTimeInterval = 30000; // 30秒保存一次时间
        this.lastSaveTime = Date.now();
    }

    start() {
        if (this.isRunning) return;

        this.isRunning = true;
        this.intervalId = setInterval(() => {
            this.tick();
        }, this.updateInterval);

        console.log('考试计时器已启动');
    }

    stop() {
        if (!this.isRunning) return;

        this.isRunning = false;
        if (this.intervalId) {
            clearInterval(this.intervalId);
            this.intervalId = null;
        }

        console.log('考试计时器已停止');
    }

    tick() {
        this.remainingSeconds--;
        this.updateDisplay();

        // 检查是否超时
        if (this.remainingSeconds <= 0) {
            this.handleTimeout();
            return;
        }

        // 定时保存时间到服务器
        const now = Date.now();
        if (now - this.lastSaveTime >= this.saveTimeInterval) {
            this.saveTimeToServer();
            this.lastSaveTime = now;
        }

        // 警告状态
        this.checkWarningState();
    }

    updateDisplay() {
        const minutes = Math.floor(this.remainingSeconds / 60);
        const seconds = this.remainingSeconds % 60;
        const displayText = `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;

        const timerElement = document.getElementById('timer');
        if (timerElement) {
            timerElement.textContent = displayText;
        }
    }

    checkWarningState() {
        const timerElement = document.getElementById('timer');
        if (!timerElement) return;

        // 移除所有状态类
        timerElement.classList.remove('warning', 'danger');

        if (this.remainingSeconds <= 300) { // 最后5分钟
            timerElement.classList.add('danger');
        } else if (this.remainingSeconds <= 600) { // 最后10分钟
            timerElement.classList.add('warning');
        }
    }

    handleTimeout() {
        this.stop();

        // 显示超时提示
        const timerElement = document.getElementById('timer');
        if (timerElement) {
            timerElement.textContent = '00:00';
            timerElement.classList.add('danger');
        }

        // 自动提交试卷
        console.log('考试时间到，自动提交试卷');
        this.autoSubmitPaper();
    }

    saveTimeToServer() {
        const timeUsed = this.totalSeconds - this.remainingSeconds;

        fetch('/api/exam/time/update', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: `paperId=${window.examConfig.paperId}&timeUsed=${timeUsed}`
        })
        .then(response => response.json())
        .then(data => {
            if (!data.success) {
                console.warn('保存考试时间失败:', data.message);
            }
        })
        .catch(error => {
            console.error('保存考试时间错误:', error);
        });
    }

    autoSubmitPaper() {
        // 先保存所有未保存的答案
        if (window.answerManager) {
            window.answerManager.forceSaveAll();
        }

        // 延迟提交，确保答案保存完成
        setTimeout(() => {
            const submitData = {
                paperId: window.examConfig.paperId,
                paperCode: window.examConfig.paperCode,
                timeUsed: this.totalSeconds
            };

            fetch('/exam/submit', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(submitData)
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    // 跳转到结果页面
                    window.location.href = `/exam/result?paperId=${window.examConfig.paperId}`;
                } else {
                    alert('自动交卷失败: ' + data.message);
                    // 重新尝试提交
                    setTimeout(() => this.autoSubmitPaper(), 5000);
                }
            })
            .catch(error => {
                console.error('自动交卷错误:', error);
                // 重新尝试提交
                setTimeout(() => this.autoSubmitPaper(), 5000);
            });
        }, 2000);
    }

    getRemainingSeconds() {
        return this.remainingSeconds;
    }

    getTimeUsed() {
        return this.totalSeconds - this.remainingSeconds;
    }
}

// 初始化计时器
document.addEventListener('DOMContentLoaded', function() {
    window.examTimer = new ExamTimer();
    window.examTimer.start();

    // 页面卸载前保存时间
    window.addEventListener('beforeunload', function() {
        window.examTimer.saveTimeToServer();
    });

    // 页面可见性变化时处理
    document.addEventListener('visibilitychange', function() {
        if (document.hidden) {
            // 页面隐藏时保存时间
            window.examTimer.saveTimeToServer();
        }
    });
});