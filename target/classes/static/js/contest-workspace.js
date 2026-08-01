// Contest Workspace JavaScript

let currentQuestionId = null;
let questions = [];
let savedCode = {};
let stompClient = null;
let timerInterval = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check if participant is logged in
    const sessionToken = localStorage.getItem('sessionToken');
    const participantId = localStorage.getItem('participantId');
    const languageSelected = localStorage.getItem('languageSelected');
    
    if (!sessionToken || !participantId || !languageSelected) {
        window.location.href = '/';
        return;
    }
    
    // Update UI with participant info
    document.getElementById('participantId').textContent = participantId;
    document.getElementById('languageBadge').textContent = languageSelected;
    
    // Load contest data
    loadContestData();
    
    // Initialize WebSocket connection
    connectWebSocket();
    
    // Setup auto-save
    setupAutoSave();
    
    // Setup code editor
    setupCodeEditor();
});

function loadContestData() {
    const sessionToken = localStorage.getItem('sessionToken');
    
    // Load questions
    fetch('/api/questions/contest/1/dto', {
        headers: {
            'X-Session-Token': sessionToken
        }
    })
    .then(response => response.json())
    .then(data => {
        questions = data;
        renderQuestionList();
        
        // Load first question
        if (questions.length > 0) {
            loadQuestion(questions[0].id);
        }
    })
    .catch(error => {
        console.error('Error loading questions:', error);
    });
    
    // Load participant profile
    fetch('/api/participant/profile', {
        headers: {
            'X-Session-Token': sessionToken
        }
    })
    .then(response => response.json())
    .then(data => {
        document.getElementById('currentScore').textContent = data.currentScore;
    })
    .catch(error => {
        console.error('Error loading profile:', error);
    });
}

function renderQuestionList() {
    const questionList = document.getElementById('questionList');
    questionList.innerHTML = '';
    
    questions.forEach((question, index) => {
        const item = document.createElement('div');
        item.className = 'question-item';
        if (question.solved) {
            item.classList.add('solved');
        }
        if (question.id === currentQuestionId) {
            item.classList.add('current', 'active');
        }
        
        item.innerHTML = `
            <div class="question-number">Question ${index + 1}</div>
            <div class="question-title">${question.title}</div>
            <div class="question-difficulty ${question.difficulty}">${question.difficulty}</div>
        `;
        
        item.onclick = () => loadQuestion(question.id);
        questionList.appendChild(item);
    });
}

function loadQuestion(questionId) {
    currentQuestionId = questionId;
    
    const sessionToken = localStorage.getItem('sessionToken');
    
    fetch(`/api/questions/${questionId}/dto`, {
        headers: {
            'X-Session-Token': sessionToken
        }
    })
    .then(response => response.json())
    .then(data => {
        // Update question details
        document.getElementById('questionTitle').textContent = data.title;
        document.getElementById('questionDifficulty').textContent = data.difficulty;
        document.getElementById('questionDifficulty').className = `difficulty ${data.difficulty}`;
        document.getElementById('questionPoints').textContent = `+${data.positiveMarks} / -${data.negativeMarks}`;
        document.getElementById('problemStatement').textContent = data.description;
        document.getElementById('inputFormat').textContent = data.inputFormat || 'N/A';
        document.getElementById('outputFormat').textContent = data.outputFormat || 'N/A';
        document.getElementById('constraints').textContent = data.constraints || 'N/A';
        document.getElementById('sampleInput').textContent = '';
        document.getElementById('sampleOutput').textContent = '';
        document.getElementById('explanation').textContent = data.explanation || 'N/A';
        
        // Load sample test cases
        loadSampleTestCases(questionId);
        
        // Load saved code for this question
        loadSavedCode(questionId);
        
        // Update question list
        renderQuestionList();
    })
    .catch(error => {
        console.error('Error loading question:', error);
    });
}

function loadSampleTestCases(questionId) {
    const sessionToken = localStorage.getItem('sessionToken');
    
    fetch(`/api/questions/${questionId}/testcases/sample`, {
        headers: {
            'X-Session-Token': sessionToken
        }
    })
    .then(response => response.json())
    .then(data => {
        const testCasesList = document.getElementById('sampleTestCases');
        testCasesList.innerHTML = '';
        
        data.forEach((testCase, index) => {
            const item = document.createElement('div');
            item.className = 'test-case-item';
            item.innerHTML = `
                <div class="test-case-header">Test Case ${index + 1}</div>
                <div class="test-case-input">
                    <strong>Input:</strong>
                    <pre>${testCase.inputData}</pre>
                </div>
                <div class="test-case-output">
                    <strong>Expected Output:</strong>
                    <pre>${testCase.expectedOutput}</pre>
                </div>
            `;
            testCasesList.appendChild(item);
        });
    })
    .catch(error => {
        console.error('Error loading test cases:', error);
    });
}

function loadSavedCode(questionId) {
    const codeEditor = document.getElementById('codeEditor');
    
    // Load from localStorage
    const savedCodeKey = `code_${questionId}`;
    const code = localStorage.getItem(savedCodeKey) || '';
    codeEditor.value = code;
}

function setupCodeEditor() {
    const codeEditor = document.getElementById('codeEditor');
    
    // Handle Tab key
    codeEditor.addEventListener('keydown', function(e) {
        if (e.key === 'Tab') {
            e.preventDefault();
            const start = this.selectionStart;
            const end = this.selectionEnd;
            
            this.value = this.value.substring(0, start) + '    ' + this.value.substring(end);
            this.selectionStart = this.selectionEnd = start + 4;
        }
    });
}

function setupAutoSave() {
    const codeEditor = document.getElementById('codeEditor');
    
    codeEditor.addEventListener('input', function() {
        if (currentQuestionId) {
            const savedCodeKey = `code_${currentQuestionId}`;
            localStorage.setItem(savedCodeKey, this.value);
        }
    });
    
    // Auto-save every 30 seconds
    setInterval(() => {
        if (currentQuestionId) {
            const savedCodeKey = `code_${currentQuestionId}`;
            localStorage.setItem(savedCodeKey, codeEditor.value);
        }
    }, 30000);
}

function runCode() {
    const codeEditor = document.getElementById('codeEditor');
    const sourceCode = codeEditor.value;
    const language = localStorage.getItem('languageSelected');
    const sessionToken = localStorage.getItem('sessionToken');
    
    if (!sourceCode.trim()) {
        showConsoleError('Please write some code before running.');
        return;
    }
    
    showConsoleInfo('Running code...');
    
    fetch('/api/submission/run', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Session-Token': sessionToken
        },
        body: JSON.stringify({
            questionId: currentQuestionId,
            sourceCode: sourceCode,
            language: language
        })
    })
    .then(response => response.json())
    .then(data => {
        if (data.testCaseResults) {
            displayRunResults(data);
        } else {
            showConsoleError(data.error || 'An error occurred while running code.');
        }
    })
    .catch(error => {
        console.error('Error running code:', error);
        showConsoleError('An error occurred while running code.');
    });
}

function submitCode() {
    const codeEditor = document.getElementById('codeEditor');
    const sourceCode = codeEditor.value;
    const language = localStorage.getItem('languageSelected');
    const sessionToken = localStorage.getItem('sessionToken');
    
    if (!sourceCode.trim()) {
        alert('Please write some code before submitting.');
        return;
    }
    
    if (!confirm('Are you sure you want to submit? This will use one of your attempts.')) {
        return;
    }
    
    showConsoleInfo('Submitting code...');
    
    fetch('/api/submission/submit', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Session-Token': sessionToken
        },
        body: JSON.stringify({
            questionId: currentQuestionId,
            sourceCode: sourceCode,
            language: language
        })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            showConsoleSuccess(`Accepted! Score: +${data.scoreAwarded}`);
            document.getElementById('currentScore').textContent = data.newTotalScore;
            
            // Mark question as solved
            const question = questions.find(q => q.id === currentQuestionId);
            if (question) {
                question.solved = true;
                renderQuestionList();
            }
        } else {
            showConsoleError(`${data.verdict}. Score: ${data.scoreAwarded}`);
        }
        
        showConsoleInfo(`Test Cases Passed: ${data.testCasesPassed}/${data.totalTestCases}`);
        if (data.executionTime) {
            showConsoleInfo(`Execution Time: ${data.executionTime}s`);
        }
    })
    .catch(error => {
        console.error('Error submitting code:', error);
        showConsoleError('An error occurred while submitting code.');
    });
}

function displayRunResults(data) {
    const consoleOutput = document.getElementById('consoleOutput');
    consoleOutput.innerHTML = '';
    
    data.testCaseResults.forEach((result, index) => {
        const resultDiv = document.createElement('div');
        resultDiv.className = result.passed ? 'success' : 'error';
        
        if (result.passed) {
            resultDiv.textContent = `Test Case ${index + 1}: Passed`;
        } else {
            resultDiv.innerHTML = `
                Test Case ${index + 1}: Failed<br>
                Expected: ${result.expectedOutput}<br>
                Actual: ${result.actualOutput}<br>
                ${result.error ? 'Error: ' + result.error : ''}
            `;
        }
        
        consoleOutput.appendChild(resultDiv);
    });
}

function showConsoleInfo(message) {
    const consoleOutput = document.getElementById('consoleOutput');
    const div = document.createElement('div');
    div.className = 'info';
    div.textContent = message;
    consoleOutput.appendChild(div);
    consoleOutput.scrollTop = consoleOutput.scrollHeight;
}

function showConsoleSuccess(message) {
    const consoleOutput = document.getElementById('consoleOutput');
    const div = document.createElement('div');
    div.className = 'success';
    div.textContent = message;
    consoleOutput.appendChild(div);
    consoleOutput.scrollTop = consoleOutput.scrollHeight;
}

function showConsoleError(message) {
    const consoleOutput = document.getElementById('consoleOutput');
    const div = document.createElement('div');
    div.className = 'error';
    div.textContent = message;
    consoleOutput.appendChild(div);
    consoleOutput.scrollTop = consoleOutput.scrollHeight;
}

function clearConsole() {
    document.getElementById('consoleOutput').innerHTML = '<div class="console-placeholder">Output will appear here...</div>';
}

function showLeaderboard() {
    const modal = document.getElementById('leaderboardModal');
    modal.classList.add('show');
    
    loadLeaderboard();
}

function closeLeaderboard() {
    const modal = document.getElementById('leaderboardModal');
    modal.classList.remove('show');
}

function loadLeaderboard() {
    fetch('/api/leaderboard')
    .then(response => response.json())
    .then(data => {
        const leaderboardBody = document.getElementById('leaderboardBody');
        leaderboardBody.innerHTML = '';
        
        data.forEach(entry => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${entry.ranking}</td>
                <td>${entry.participant.participantId}</td>
                <td>${entry.solvedQuestions}</td>
                <td>${entry.totalScore}</td>
                <td>${entry.penalty}</td>
                <td>${entry.language || '-'}</td>
            `;
            leaderboardBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading leaderboard:', error);
    });
}

function logout() {
    const sessionToken = localStorage.getItem('sessionToken');
    
    fetch('/api/participant/logout', {
        method: 'POST',
        headers: {
            'X-Session-Token': sessionToken
        }
    })
    .finally(() => {
        localStorage.clear();
        window.location.href = '/';
    });
}

function closeAnnouncement() {
    const popup = document.getElementById('announcementPopup');
    popup.style.display = 'none';
}

// WebSocket connection
function connectWebSocket() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame);
        
        // Subscribe to timer updates
        stompClient.subscribe('/topic/timer', function(message) {
            const timerData = JSON.parse(message.body);
            updateTimer(timerData.remainingTime);
        });
        
        // Subscribe to leaderboard updates
        stompClient.subscribe('/topic/leaderboard', function(message) {
            const leaderboard = JSON.parse(message.body);
            // Update leaderboard if modal is open
            if (document.getElementById('leaderboardModal').classList.contains('show')) {
                loadLeaderboard();
            }
        });
        
        // Subscribe to announcements
        stompClient.subscribe('/topic/announcements', function(message) {
            const announcement = JSON.parse(message.body);
            showAnnouncement(announcement);
        });
    }, function(error) {
        console.log('Error: ' + error);
    });
}

function updateTimer(remainingSeconds) {
    const timerElement = document.getElementById('timer');
    
    if (remainingSeconds <= 0) {
        timerElement.textContent = '00:00:00';
        return;
    }
    
    const hours = Math.floor(remainingSeconds / 3600);
    const minutes = Math.floor((remainingSeconds % 3600) / 60);
    const seconds = remainingSeconds % 60;
    
    timerElement.textContent = 
        String(hours).padStart(2, '0') + ':' + 
        String(minutes).padStart(2, '0') + ':' + 
        String(seconds).padStart(2, '0');
}

function showAnnouncement(announcement) {
    const popup = document.getElementById('announcementPopup');
    const title = document.getElementById('announcementTitle');
    const message = document.getElementById('announcementMessage');
    
    title.textContent = announcement.title;
    message.textContent = announcement.message;
    
    popup.style.display = 'block';
    
    // Auto-hide after 10 seconds
    setTimeout(() => {
        closeAnnouncement();
    }, 10000);
}
