(() => {
  const form = document.getElementById('login-form');
  const btn = document.getElementById('login-btn');
  const errorEl = document.getElementById('auth-error');

  function showError(message) {
    errorEl.textContent = message || 'Login failed';
  }

  async function submitLogin(event) {
    event.preventDefault();
    showError('');

    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;

    if (!username || !password) {
      showError('Username and password are required.');
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Signing in...';

    try {
      const res = await API.auth.login({ username, password });
      if (!res || !res.token) {
        showError('Invalid username or password.');
        return;
      }

      API.setToken(res.token);
      window.location.href = '/index.html';
    } finally {
      btn.disabled = false;
      btn.textContent = 'Login';
    }
  }

  form.addEventListener('submit', submitLogin);
})();
