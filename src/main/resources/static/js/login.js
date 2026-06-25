// 登录页面JavaScript
document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.querySelector('form');
    const loginButton = document.querySelector('.btn-login');

    if (loginForm) {
        loginForm.addEventListener('submit', function(e) {
            // 防止重复提交
            if (loginButton.disabled) {
                e.preventDefault();
                return;
            }

            // 简单的前端验证
            const name = document.getElementById('name').value.trim();
            const examineeNumber = document.getElementById('examineeNumber').value.trim();

            if (!name || !examineeNumber) {
                e.preventDefault();
                alert('请填写完整的登录信息');
                return;
            }

            // 禁用按钮，防止重复提交
            loginButton.disabled = true;
            loginButton.textContent = '登录中...';

            // 如果验证通过，表单会正常提交
        });
    }

    // 输入框实时验证
    const inputs = document.querySelectorAll('.form-control');
    inputs.forEach(input => {
        input.addEventListener('input', function() {
            const value = this.value.trim();
            if (value) {
                this.classList.remove('error');
            }
        });
    });
});