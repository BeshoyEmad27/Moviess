(() => {
  const form = document.getElementById('signup-form');
  const btn = document.getElementById('signup-btn');
  const errorEl = document.getElementById('auth-error');

  function showError(message) {
    errorEl.textContent = message || '';
  }

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    showError('');
    btn.disabled = true;
    btn.textContent = 'Creating account...';

    try {
      const password = document.getElementById('password').value;
      const strongPassword = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=!*()_\-]).{8,128}$/;
      if (!strongPassword.test(password)) {
        showError('Password must be 8+ chars with uppercase, lowercase, number, and special char.');
        return;
      }
      const payload = {
        username: document.getElementById('username').value.trim(),
        email: document.getElementById('email').value.trim(),
        password
      };
      const res = await API.auth.register(payload);
      if (!res || !res.token) {
        showError('Signup failed.');
        return;
      }
      API.setToken(res.token);
      window.location.href = '/index.html';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Sign up';
    }
  });
})();
