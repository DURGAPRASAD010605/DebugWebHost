// Language Selection JavaScript

let selectedLanguage = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check if participant is logged in
    const sessionToken = localStorage.getItem('sessionToken');
    if (!sessionToken) {
        window.location.href = '/';
        return;
    }
});

function selectLanguage(language) {
    selectedLanguage = language;
    
    const modal = document.getElementById('confirmationModal');
    const languageName = document.getElementById('selectedLanguageName');
    
    const languageNames = {
        'C': 'C Programming',
        'JAVA': 'Java',
        'PYTHON': 'Python'
    };
    
    languageName.textContent = languageNames[language];
    modal.classList.add('show');
}

function cancelSelection() {
    const modal = document.getElementById('confirmationModal');
    modal.classList.remove('show');
    selectedLanguage = null;
}

function confirmSelection() {
    if (!selectedLanguage) {
        return;
    }
    
    const sessionToken = localStorage.getItem('sessionToken');
    
    fetch('/api/participant/select-language', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Session-Token': sessionToken
        },
        body: JSON.stringify({ language: selectedLanguage })
    })
    .then(response => response.json())
    .then(data => {
        if (data.languageSelected) {
            // Language selected successfully
            localStorage.setItem('languageSelected', data.languageSelected);
            window.location.href = '/contest-workspace';
        } else {
            alert('Failed to select language. Please try again.');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        alert('An error occurred. Please try again.');
    })
    .finally(() => {
        cancelSelection();
    });
}
