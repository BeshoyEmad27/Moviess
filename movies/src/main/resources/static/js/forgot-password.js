(() => {
  const form = document.getElementById('forgot-form');
  const btn = document.getElementById('forgot-btn');
  const sendOtpBtn = document.getElementById('send-otp-btn');
  const errorEl = document.getElementById('auth-error');

  function showMessage(message) {
    errorEl.textContent = message || '';
  }

  sendOtpBtn.addEventListener('click', async () => {
    const email = document.getElementById('email').value.trim();
    if (!email) {
      showMessage('Enter your email first.');
      return;
    }
    sendOtpBtn.disabled = true;
    sendOtpBtn.textContent = 'Sending...';
    try {
      const res = await API.auth.requestPasswordOtp({ email });
      showMessage(res?.message || 'OTP sent.');
    } finally {
      sendOtpBtn.disabled = false;
      sendOtpBtn.textContent = 'Send OTP';
    }
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    showMessage('');
    btn.disabled = true;
    btn.textContent = 'Updating...';

    try {
      const otp = document.getElementById('otp').value.trim();
      const newPassword = document.getElementById('new-password').value;
      if (!/^\d{6}$/.test(otp)) {
        showMessage('OTP must be exactly 6 digits.');
        return;
      }
      const strongPassword = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=!*()_\-]).{8,128}$/;
      if (!strongPassword.test(newPassword)) {
        showMessage('Password must be 8+ chars with uppercase, lowercase, number, and special char.');
        return;
      }
      const res = await API.auth.resetPasswordWithOtp({
        email: document.getElementById('email').value.trim(),
        otp,
        newPassword
      });
      if (!res) {
        showMessage('Could not reset password.');
        return;
      }
      showMessage('Password updated. You can now login.');
    } finally {
      btn.disabled = false;
      btn.textContent = 'Reset password';
    }
  });
})();
