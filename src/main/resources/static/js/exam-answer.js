// 答案管理功能
class AnswerManager {
    constructor() {
        this.pendingSaves = new Map();
        this.saveQueue = [];
        this.isSaving = false;
        this.autoSaveInterval = 5000; // 5秒自动保存
        this.lastSaveTime = null;
        this.savedCount = 0;

        this.initAutoSave();
    }

    // 保存单选题答案
    saveSingleAnswer(questionId, paperId, answer) {
        const answerData = {
            questionId: questionId,
            paperId: paperId,
            answer: answer,
            timeUsed: window.examTimer ? window.examTimer.getTimeUsed() : 0
        };

        this.queueSave(answerData);
        this.updateQuestionStatus(questionId, true);
    }

    // 保存多选题答案
    saveMultiAnswer(questionId, paperId) {
        const selectedOptions = this.getSelectedMultiOptions(questionId);
        const answer = selectedOptions.join(',');

        const answerData = {
            questionId: questionId,
            paperId: paperId,
            answer: answer,
            timeUsed: window.examTimer ? window.examTimer.getTimeUsed() : 0
        };

        this.queueSave(answerData);
        this.updateQuestionStatus(questionId, selectedOptions.length > 0);
    }

    // 保存填空题答案
    saveFillAnswer(questionId, paperId, answer) {
        const answerData = {
            questionId: questionId,
            paperId: paperId,
            answer: answer.trim(),
            timeUsed: window.examTimer ? window.examTimer.getTimeUsed() : 0
        };

        this.queueSave(answerData);
        this.updateQuestionStatus(questionId, answer.trim().length > 0);
    }

    // 获取多选题选中的选项
    getSelectedMultiOptions(questionId) {
        const checkboxes = document.querySelectorAll(`input[name="question_${questionId}"]:checked`);
        return Array.from(checkboxes).map(cb => cb.value);
    }

    // 将保存任务加入队列
    queueSave(answerData) {
        const key = `${answerData.questionId}_${answerData.paperId}`;
        this.pendingSaves.set(key, answerData);

        // 更新界面显示
        this.updateSaveStatus();
    }

    // 执行保存操作
    async executeSave() {
        if (this.isSaving || this.pendingSaves.size === 0) {
            return;
        }

        this.isSaving = true;

        try {
            const savesToProcess = Array.from(this.pendingSaves.values());
            this.pendingSaves.clear();

            const results = await Promise.allSettled(
                savesToProcess.map(data => this.sendSaveRequest(data))
            );

            const successfulSaves = results.filter(r => r.status === 'fulfilled' && r.value).length;

            if (successfulSaves > 0) {
                this.savedCount += successfulSaves;
                this.lastSaveTime = new Date();
                this.updateSaveStatus();

                console.log(`成功保存 ${successfulSaves} 个答案`);
            }

            // 处理失败的任务（重新加入队列）
            results.forEach((result, index) => {
                if (result.status === 'rejected' || !result.value) {
                    const failedData = savesToProcess[index];
                    this.pendingSaves.set(`${failedData.questionId}_${failedData.paperId}`, failedData);
                }
            });

        } catch (error) {
            console.error('保存答案时发生错误:', error);
        } finally {
            this.isSaving = false;
        }
    }

    // 发送保存请求
    async sendSaveRequest(answerData) {
        try {
            const response = await fetch('/api/exam/answer/save', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(answerData)
            });

            const data = await response.json();
            return data.success;

        } catch (error) {
            console.error('保存请求失败:', error);
            return false;
        }
    }

    // 初始化自动保存
    initAutoSave() {
        setInterval(() => {
            if (this.pendingSaves.size > 0) {
                this.executeSave();
            }
        }, this.autoSaveInterval);
    }

    // 强制保存所有答案
    forceSaveAll() {
        if (this.pendingSaves.size > 0) {
            return this.executeSave();
        }
        return Promise.resolve(true);
    }

    // 更新保存状态显示
    updateSaveStatus() {
        const savedCountElement = document.getElementById('savedCount');
        const lastSaveTimeElement = document.getElementById('lastSaveTime');

        if (savedCountElement) {
            savedCountElement.textContent = this.savedCount;
        }

        if (lastSaveTimeElement && this.lastSaveTime) {
            lastSaveTimeElement.textContent = this.lastSaveTime.toLocaleTimeString();
        }
    }

    // 更新题目状态（已答/未答）
    updateQuestionStatus(questionId, isAnswered) {
        const navButton = document.querySelector(`.nav-btn[data-question-id="${questionId}"]`);
        if (navButton) {
            if (isAnswered) {
                navButton.classList.add('answered');
            } else {
                navButton.classList.remove('answered');
            }
        }

        // 更新已答题数量
        this.updateAnsweredCount();
    }

    // 更新已答题数量
    updateAnsweredCount() {
        const answeredButtons = document.querySelectorAll('.nav-btn.answered');
        const answeredCountElement = document.getElementById('answeredCount');

        if (answeredCountElement) {
            answeredCountElement.textContent = answeredButtons.length;
        }

        return answeredButtons.length;
    }

    // 获取考试统计信息
    getExamStats() {
        const totalQuestions = window.examConfig.totalQuestions;
        const answeredCount = this.updateAnsweredCount();
        const unansweredCount = totalQuestions - answeredCount;

        return {
            total: totalQuestions,
            answered: answeredCount,
            unanswered: unansweredCount
        };
    }
}

// 全局函数（供Thymeleaf调用）
function saveAnswer(questionId, paperId, answer) {
    if (!window.answerManager) return;
    window.answerManager.saveSingleAnswer(questionId, paperId, answer);
}

function saveMultiAnswer(questionId, paperId) {
    if (!window.answerManager) return;
    window.answerManager.saveMultiAnswer(questionId, paperId);
}

function saveFillAnswer(questionId, paperId, answer) {
    if (!window.answerManager) return;
    window.answerManager.saveFillAnswer(questionId, paperId, answer);
}

function autoSave() {
    if (window.answerManager) {
        window.answerManager.forceSaveAll().then(success => {
            if (success) {
                showToast('答案保存成功', 'success');
            } else {
                showToast('部分答案保存失败', 'warning');
            }
        });
    }
}

// 初始化答案管理器
document.addEventListener('DOMContentLoaded', function() {
    window.answerManager = new AnswerManager();

    // 初始更新统计信息
    window.answerManager.updateAnsweredCount();
    window.answerManager.updateSaveStatus();
});