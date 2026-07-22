// Admin Login JavaScript

document.addEventListener('DOMContentLoaded', function() {
    const adminLoginForm = document.getElementById('adminLoginForm');
    const adminIdInput = document.getElementById('adminId');
    const errorMessage = document.getElementById('errorMessage');
    
    // Focus on admin ID input
    adminIdInput.focus();
    
    // Handle form submission
    adminLoginForm.addEventListener('submit', function(e) {
        e.preventDefault();
        login();
    });
});

function login() {
    const adminId = document.getElementById('adminId').value.trim();
    const password = document.getElementById('password').value;
    const errorMessage = document.getElementById('errorMessage');
    
    if (!adminId || !password) {
        showError('Please enter both Admin ID and Password');
        return;
    }
    
    fetch('/api/admin/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ adminId: adminId, password: password })
    })
    .then(response => response.json())
    .then(data => {
        if (data.token) {
            // Store JWT token
            localStorage.setItem('adminToken', data.token);
            localStorage.setItem('adminId', data.adminId);
            localStorage.setItem('adminName', data.name);
            
            // Redirect to admin dashboard
            window.location.href = '/admin-dashboard';
        } else {
            showError('Invalid Admin ID or Password');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showError('An error occurred. Please try again.');
    });
}

function showError(message) {
    const errorMessage = document.getElementById('errorMessage');
    errorMessage.textContent = message;
    errorMessage.classList.add('show');
    
    // Hide error after 3 seconds
    setTimeout(() => {
        errorMessage.classList.remove('show');
    }, 3000);
}
