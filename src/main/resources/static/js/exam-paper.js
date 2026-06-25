// 考试页面主要功能
document.addEventListener('DOMContentLoaded', function() {
    initExamPage();
});

function initExamPage() {
    // 初始化滚动监听
    initScrollSpy();

    // 初始化键盘快捷键
    initKeyboardShortcuts();

    // 初始化页面卸载警告
    initBeforeUnloadWarning();

    // 初始更新考试统计
    updateExamStats();
}

// 初始化滚动监听
function initScrollSpy() {
    const questionItems = document.querySelectorAll('.question-item');
    const navButtons = document.querySelectorAll('.nav-btn');

    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const questionId = entry.target.id.replace('q', '');
                setCurrentQuestion(questionId);
            }
        });
    }, {
        threshold: 0.5,
        rootMargin: '-50px 0px -50px 0px'
    });

    questionItems.forEach(item => {
        observer.observe(item);
    });
}

// 设置当前题目
function setCurrentQuestion(questionId) {
    // 移除所有当前题目标记
    document.querySelectorAll('.nav-btn.current').forEach(btn => {
        btn.classList.remove('current');
    });

    // 添加当前题目标记
    const currentButton = document.querySelector(`.nav-btn[data-question-id="${questionId}"]`);
    if (currentButton) {
        currentButton.classList.add('current');
    }
}

// 滚动到指定题目
function scrollToQuestion(questionId) {
    const element = document.getElementById(questionId);
    if (element) {
        element.scrollIntoView({
            behavior: 'smooth',
            block: 'center'
        });
    }
}

// 初始化键盘快捷键
function initKeyboardShortcuts() {
    document.addEventListener('keydown', function(e) {
        // Ctrl + S: 保存答案
        if (e.ctrlKey && e.key === 's') {
            e.preventDefault();
            autoSave();
        }

        // Ctrl + Enter: 交卷
        if (e.ctrlKey && e.key === 'Enter') {
            e.preventDefault();
            submitPaper();
        }

        // ESC: 关闭模态框
        if (e.key === 'Escape') {
            closeSubmitModal();
        }
    });
}

// 初始化页面卸载警告
function initBeforeUnloadWarning() {
    window.addEventListener('beforeunload', function(e) {
        if (window.answerManager && window.answerManager.pendingSaves.size > 0) {
            e.preventDefault();
            e.returnValue = '您有未保存的答案，确定要离开吗？';
            return e.returnValue;
        }
    });
}

// 更新考试统计信息
function updateExamStats() {
    if (!window.answerManager) return;

    const stats = window.answerManager.getExamStats();

    // 更新模态框中的统计信息
    const modalAnswered = document.getElementById('modalAnsweredCount');
    const modalUnanswered = document.getElementById('modalUnansweredCount');

    if (modalAnswered) modalAnswered.textContent = stats.answered;
    if (modalUnanswered) modalUnanswered.textContent = stats.unanswered;
}

// 显示交卷确认模态框
function submitPaper() {
    // 更新统计信息
    updateExamStats();

    // 显示模态框
    const modal = document.getElementById('submitModal');
    if (modal) {
        modal.style.display = 'block';
    }
}

// 关闭交卷确认模态框
function closeSubmitModal() {
    const modal = document.getElementById('submitModal');
    if (modal) {
        modal.style.display = 'none';
    }
}

// 确认交卷
function confirmSubmit() {
    closeSubmitModal();

    // 显示提交中状态
    showToast('正在提交试卷...', 'info');

    // 先保存所有未保存的答案
    if (window.answerManager) {
        window.answerManager.forceSaveAll().then(() => {
            // 提交试卷
            performSubmit();
        });
    } else {
        performSubmit();
    }
}

// 执行提交操作
function performSubmit() {
    const submitData = {
        paperCode: window.examConfig.paperCode,
        paperCode: window.examConfig.paperCode,
        timeUsed: window.examTimer ? window.examTimer.getTimeUsed() : 0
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
            showToast('试卷提交成功', 'success');
            // 跳转到结果页面
            setTimeout(() => {
                window.location.href = `/exam/result?paperCode=${window.examConfig.paperCode}`;
            }, 1000);
        } else {
            showToast('提交失败: ' + data.message, 'error');
        }
    })
    .catch(error => {
        console.error('提交试卷错误:', error);
        showToast('网络错误，请稍后重试', 'error');
    });
}

// 显示Toast提示
function showToast(message, type = 'info') {
    // 移除现有的toast
    const existingToast = document.querySelector('.toast');
    if (existingToast) {
        existingToast.remove();
    }

    // 创建toast元素
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <div class="toast-content">
            <span class="toast-message">${message}</span>
            <button class="toast-close" onclick="this.parentElement.parentElement.remove()">&times;</button>
        </div>
    `;

    // 添加样式
    toast.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: white;
        border-radius: 6px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        z-index: 10000;
        min-width: 300px;
        max-width: 500px;
        animation: slideIn 0.3s ease;
    `;

    // 根据类型设置边框颜色
    const borderColors = {
        success: '#52c41a',
        error: '#ff4d4f',
        warning: '#fa8c16',
        info: '#1890ff'
    };

    toast.style.borderLeft = `4px solid ${borderColors[type] || borderColors.info}`;

    document.body.appendChild(toast);

    // 3秒后自动消失
    setTimeout(() => {
        if (toast.parentElement) {
            toast.remove();
        }
    }, 3000);
}

// 添加Toast样式
const toastStyles = `
@keyframes slideIn {
    from {
        transform: translateX(100%);
        opacity: 0;
    }
    to {
        transform: translateX(0);
        opacity: 1;
    }
}

.toast-content {
    padding: 12px 16px;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.toast-message {
    flex: 1;
    color: #333;
}

.toast-close {
    background: none;
    border: none;
    font-size: 18px;
    cursor: pointer;
    color: #999;
    margin-left: 10px;
}

.toast-close:hover {
    color: #666;
}
`;

// 注入Toast样式
const styleSheet = document.createElement('style');
styleSheet.textContent = toastStyles;
document.head.appendChild(styleSheet);