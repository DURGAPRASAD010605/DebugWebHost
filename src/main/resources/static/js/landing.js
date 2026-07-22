// Landing Page JavaScript

document.addEventListener('DOMContentLoaded', function() {
    const participantIdInput = document.getElementById('participantId');
    const errorMessage = document.getElementById('errorMessage');
    
    // Focus on participant ID input
    participantIdInput.focus();
    
    // Handle Enter key
    participantIdInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            enterContest();
        }
    });
});

function enterContest() {
    const participantId = document.getElementById('participantId').value.trim();
    const errorMessage = document.getElementById('errorMessage');
    
    if (!participantId) {
        showError('Please enter your Participant ID');
        return;
    }
    
    // Validate participant ID
    fetch('/api/participant/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ participantId: participantId })
    })
    .then(response => response.json())
    .then(data => {
        if (data.sessionToken) {
            // Store session token
            localStorage.setItem('sessionToken', data.sessionToken);
            localStorage.setItem('participantId', data.participantId);
            localStorage.setItem('studentName', data.studentName);
            
            // Check if language is selected
            if (data.languageSelected) {
                // Go directly to contest workspace
                window.location.href = '/contest-workspace';
            } else {
                // Go to language selection
                window.location.href = '/language-selection';
            }
        } else {
            showError('Invalid Participant ID');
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
