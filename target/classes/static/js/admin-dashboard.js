// Admin Dashboard JavaScript

let currentSection = 'dashboard';
let stompClient = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check if admin is logged in
    const adminToken = localStorage.getItem('adminToken');
    if (!adminToken) {
        window.location.href = '/admin-login';
        return;
    }
    
    // Setup navigation
    setupNavigation();
    
    // Load dashboard data
    loadDashboardData();
    
    // Initialize WebSocket connection
    connectWebSocket();
    
    // Setup form handlers
    setupFormHandlers();
});

function setupNavigation() {
    const navItems = document.querySelectorAll('.nav-item[data-section]');
    
    navItems.forEach(item => {
        item.addEventListener('click', function(e) {
            e.preventDefault();
            const section = this.dataset.section;
            
            if (section === 'logout') {
                logout();
                return;
            }
            
            switchSection(section);
        });
    });
}

function switchSection(section) {
    // Update nav items
    document.querySelectorAll('.nav-item').forEach(item => {
        item.classList.remove('active');
        if (item.dataset.section === section) {
            item.classList.add('active');
        }
    });
    
    // Update content sections
    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.remove('active');
    });
    
    const targetSection = document.getElementById(`section-${section}`);
    if (targetSection) {
        targetSection.classList.add('active');
    }
    
    currentSection = section;
    
    // Load section-specific data
    switch(section) {
        case 'dashboard':
            loadDashboardData();
            break;
        case 'contest':
            loadContestSettings();
            break;
        case 'participants':
            loadParticipants();
            break;
        case 'questions':
            loadQuestions();
            break;
        case 'submissions':
            loadSubmissions();
            break;
        case 'leaderboard':
            loadLeaderboard();
            break;
        case 'announcements':
            loadAnnouncements();
            break;
        case 'logs':
            loadContestLogs();
            break;
    }
}

function loadDashboardData() {
    const adminToken = localStorage.getItem('adminToken');
    
    // Load statistics
    Promise.all([
        fetch('/api/participant/stats/total', {
            headers: { 'Authorization': `Bearer ${adminToken}` }
        }),
        fetch('/api/participant/stats/online', {
            headers: { 'Authorization': `Bearer ${adminToken}` }
        }),
        fetch('/api/contest/active', {
            headers: { 'Authorization': `Bearer ${adminToken}` }
        }),
        fetch('/api/submission/stats', {
            headers: { 'Authorization': `Bearer ${adminToken}` }
        })
    ])
    .then(responses => Promise.all(responses.map(r => r.json())))
    .then(([totalParticipants, onlineParticipants, contest, submissionStats]) => {
        document.getElementById('totalParticipants').textContent = totalParticipants;
        document.getElementById('onlineParticipants').textContent = onlineParticipants;
        
        if (contest) {
            updateContestTimerDisplay(contest);
        }
        
        document.getElementById('acceptedSubmissions').textContent = submissionStats.accepted || 0;
        document.getElementById('wrongAnswers').textContent = submissionStats.wrongAnswer || 0;
    })
    .catch(error => {
        console.error('Error loading dashboard data:', error);
    });
}

function updateContestTimerDisplay(contest) {
    const timerElement = document.getElementById('contestTimer');
    
    if (contest.status !== 'RUNNING') {
        timerElement.textContent = contest.status;
        return;
    }
    
    const remainingTime = calculateRemainingTime(contest.endTime);
    const hours = Math.floor(remainingTime / 3600);
    const minutes = Math.floor((remainingTime % 3600) / 60);
    const seconds = remainingTime % 60;
    
    timerElement.textContent = 
        String(hours).padStart(2, '0') + ':' + 
        String(minutes).padStart(2, '0') + ':' + 
        String(seconds).padStart(2, '0');
}

function calculateRemainingTime(endTime) {
    const end = new Date(endTime);
    const now = new Date();
    const diff = Math.floor((end - now) / 1000);
    return Math.max(0, diff);
}

function loadContestSettings() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/contest/active', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        document.getElementById('contestName').value = data.name || '';
        document.getElementById('contestDescription').value = data.description || '';
        document.getElementById('startTime').value = data.startTime ? data.startTime.slice(0, 16) : '';
        document.getElementById('duration').value = data.durationMinutes || '';
        document.getElementById('announcementBanner').value = data.announcementBanner || '';
    })
    .catch(error => {
        console.error('Error loading contest settings:', error);
    });
}

function loadParticipants() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/participant/all', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const tableBody = document.getElementById('participantsTable');
        tableBody.innerHTML = '';
        
        data.forEach(participant => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${participant.participantId}</td>
                <td>${participant.studentName}</td>
                <td>${participant.department || '-'}</td>
                <td>${participant.year || '-'}</td>
                <td>${participant.languageSelected || '-'}</td>
                <td>${participant.currentScore}</td>
                <td>${participant.currentStatus}</td>
                <td>${participant.onlineStatus ? 'Yes' : 'No'}</td>
                <td>
                    <button class="btn-secondary" onclick="editParticipant(${participant.id})">Edit</button>
                    <button class="btn-danger" onclick="deleteParticipant(${participant.id})">Delete</button>
                </td>
            `;
            tableBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading participants:', error);
    });
}

function loadQuestions() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/questions/contest/1', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const tableBody = document.getElementById('questionsTable');
        tableBody.innerHTML = '';
        
        data.forEach(question => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${question.questionOrder}</td>
                <td>${question.title}</td>
                <td>${question.difficulty}</td>
                <td>+${question.positiveMarks} / -${question.negativeMarks}</td>
                <td>${question.timeLimitSeconds}s</td>
                <td>${question.memoryLimitMb}MB</td>
                <td>
                    <button class="btn-secondary" onclick="editQuestion(${question.id})">Edit</button>
                    <button class="btn-danger" onclick="deleteQuestion(${question.id})">Delete</button>
                </td>
            `;
            tableBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading questions:', error);
    });
}

function loadSubmissions() {
    const adminToken = localStorage.getItem('adminToken');
    
    // Load recent submissions (this would need a proper endpoint)
    fetch('/api/submission/question/1', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const tableBody = document.getElementById('submissionsTable');
        tableBody.innerHTML = '';
        
        data.forEach(submission => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${submission.id}</td>
                <td>${submission.participant.participantId}</td>
                <td>${submission.question.title}</td>
                <td>${submission.language}</td>
                <td>${new Date(submission.submissionTime).toLocaleString()}</td>
                <td>${submission.verdict}</td>
                <td>${submission.scoreAwarded}</td>
                <td>
                    <button class="btn-secondary" onclick="viewSubmission(${submission.id})">View</button>
                </td>
            `;
            tableBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading submissions:', error);
    });
}

function loadLeaderboard() {
    fetch('/api/leaderboard')
    .then(response => response.json())
    .then(data => {
        const tableBody = document.getElementById('leaderboardTable');
        tableBody.innerHTML = '';
        
        data.forEach(entry => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${entry.ranking}</td>
                <td>${entry.participant.participantId}</td>
                <td>${entry.participant.studentName}</td>
                <td>${entry.solvedQuestions}</td>
                <td>${entry.totalScore}</td>
                <td>${entry.penalty}</td>
                <td>${entry.language || '-'}</td>
            `;
            tableBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading leaderboard:', error);
    });
}

function loadAnnouncements() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/announcements/contest/1', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const list = document.getElementById('announcementsList');
        list.innerHTML = '';
        
        data.forEach(announcement => {
            const item = document.createElement('div');
            item.className = 'announcement-item';
            item.innerHTML = `
                <div class="announcement-item-header">
                    <span class="announcement-item-title">${announcement.title}</span>
                    <span class="announcement-item-time">${new Date(announcement.createdAt).toLocaleString()}</span>
                </div>
                <div class="announcement-item-message">${announcement.message}</div>
            `;
            list.appendChild(item);
        });
    })
    .catch(error => {
        console.error('Error loading announcements:', error);
    });
}

function loadContestLogs() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/contest/1/logs', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const tableBody = document.getElementById('logsTable');
        tableBody.innerHTML = '';
        
        data.forEach(log => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${new Date(log.timestamp).toLocaleString()}</td>
                <td>${log.action}</td>
                <td>${log.performedBy}</td>
                <td>${log.details || '-'}</td>
            `;
            tableBody.appendChild(row);
        });
    })
    .catch(error => {
        console.error('Error loading contest logs:', error);
    });
}

function setupFormHandlers() {
    // Add participant form
    document.getElementById('addParticipantForm').addEventListener('submit', function(e) {
        e.preventDefault();
        addParticipant();
    });
    
    // Search participants
    document.getElementById('searchParticipants').addEventListener('input', function(e) {
        searchParticipants(e.target.value);
    });
}

// Contest Actions
function startContest() {
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/start', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ adminId: adminId })
    })
    .then(response => response.json())
    .then(data => {
        alert('Contest started successfully!');
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error starting contest:', error);
        alert('Failed to start contest.');
    });
}

function pauseContest() {
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/pause', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ adminId: adminId })
    })
    .then(response => response.json())
    .then(data => {
        alert('Contest paused successfully!');
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error pausing contest:', error);
        alert('Failed to pause contest.');
    });
}

function resumeContest() {
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/resume', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ adminId: adminId })
    })
    .then(response => response.json())
    .then(data => {
        alert('Contest resumed successfully!');
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error resuming contest:', error);
        alert('Failed to resume contest.');
    });
}

function endContest() {
    if (!confirm('Are you sure you want to end the contest?')) {
        return;
    }
    
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/end', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ adminId: adminId })
    })
    .then(response => response.json())
    .then(data => {
        alert('Contest ended successfully!');
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error ending contest:', error);
        alert('Failed to end contest.');
    });
}

function extendTime() {
    const additionalMinutes = prompt('Enter additional minutes to extend:');
    if (!additionalMinutes || isNaN(additionalMinutes)) {
        return;
    }
    
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/extend', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ 
            adminId: adminId,
            additionalMinutes: parseInt(additionalMinutes)
        })
    })
    .then(response => response.json())
    .then(data => {
        alert(`Contest extended by ${additionalMinutes} minutes!`);
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error extending time:', error);
        alert('Failed to extend time.');
    });
}

function toggleLeaderboard() {
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    fetch('/api/contest/1/toggle-leaderboard', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify({ adminId: adminId })
    })
    .then(response => response.json())
    .then(data => {
        alert(`Leaderboard ${data.leaderboardFrozen ? 'frozen' : 'unfrozen'}!`);
        loadContestSettings();
    })
    .catch(error => {
        console.error('Error toggling leaderboard:', error);
        alert('Failed to toggle leaderboard.');
    });
}

function saveContestSettings() {
    const adminToken = localStorage.getItem('adminToken');
    
    const contestData = {
        name: document.getElementById('contestName').value,
        description: document.getElementById('contestDescription').value,
        startTime: document.getElementById('startTime').value,
        durationMinutes: parseInt(document.getElementById('duration').value),
        announcementBanner: document.getElementById('announcementBanner').value
    };
    
    fetch('/api/contest/update/1', {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify(contestData)
    })
    .then(response => response.json())
    .then(data => {
        alert('Contest settings saved successfully!');
    })
    .catch(error => {
        console.error('Error saving contest settings:', error);
        alert('Failed to save contest settings.');
    });
}

// Participant Actions
function showAddParticipantModal() {
    document.getElementById('addParticipantModal').classList.add('show');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('show');
}

function addParticipant() {
    const adminToken = localStorage.getItem('adminToken');
    
    const participantData = {
        participantId: document.getElementById('newParticipantId').value,
        studentName: document.getElementById('newStudentName').value,
        department: document.getElementById('newDepartment').value,
        year: parseInt(document.getElementById('newYear').value) || null,
        email: document.getElementById('newEmail').value
    };
    
    fetch('/api/participant/create', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify(participantData)
    })
    .then(response => response.json())
    .then(data => {
        alert('Participant added successfully!');
        closeModal('addParticipantModal');
        document.getElementById('addParticipantForm').reset();
        loadParticipants();
    })
    .catch(error => {
        console.error('Error adding participant:', error);
        alert('Failed to add participant.');
    });
}

function editParticipant(id) {
    // This would open an edit modal with pre-filled data
    alert('Edit participant functionality - ID: ' + id);
}

function deleteParticipant(id) {
    if (!confirm('Are you sure you want to delete this participant?')) {
        return;
    }
    
    const adminToken = localStorage.getItem('adminToken');
    
    fetch(`/api/participant/delete/${id}`, {
        method: 'DELETE',
        headers: {
            'Authorization': `Bearer ${adminToken}`
        }
    })
    .then(response => {
        if (response.ok) {
            alert('Participant deleted successfully!');
            loadParticipants();
        } else {
            alert('Failed to delete participant.');
        }
    })
    .catch(error => {
        console.error('Error deleting participant:', error);
        alert('Failed to delete participant.');
    });
}

function searchParticipants(query) {
    // Filter participants table based on search query
    const tableBody = document.getElementById('participantsTable');
    const rows = tableBody.querySelectorAll('tr');
    
    rows.forEach(row => {
        const text = row.textContent.toLowerCase();
        row.style.display = text.includes(query.toLowerCase()) ? '' : 'none';
    });
}

function importCSV() {
    alert('CSV import functionality - implement file upload and parsing');
}

function exportCSV() {
    const adminToken = localStorage.getItem('adminToken');
    
    fetch('/api/participant/all', {
        headers: { 'Authorization': `Bearer ${adminToken}` }
    })
    .then(response => response.json())
    .then(data => {
        const csv = [
            ['Participant ID', 'Name', 'Department', 'Year', 'Email', 'Language', 'Score', 'Status'],
            ...data.map(p => [
                p.participantId,
                p.studentName,
                p.department || '',
                p.year || '',
                p.email || '',
                p.languageSelected || '',
                p.currentScore,
                p.currentStatus
            ])
        ].map(row => row.join(',')).join('\n');
        
        const blob = new Blob([csv], { type: 'text/csv' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'participants.csv';
        a.click();
        window.URL.revokeObjectURL(url);
    })
    .catch(error => {
        console.error('Error exporting CSV:', error);
        alert('Failed to export CSV.');
    });
}

// Question Actions
function showAddQuestionModal() {
    alert('Add question modal - implement form for creating questions');
}

function editQuestion(id) {
    alert('Edit question functionality - ID: ' + id);
}

function deleteQuestion(id) {
    if (!confirm('Are you sure you want to delete this question?')) {
        return;
    }
    
    const adminToken = localStorage.getItem('adminToken');
    
    fetch(`/api/questions/delete/${id}`, {
        method: 'DELETE',
        headers: {
            'Authorization': `Bearer ${adminToken}`
        }
    })
    .then(response => {
        if (response.ok) {
            alert('Question deleted successfully!');
            loadQuestions();
        } else {
            alert('Failed to delete question.');
        }
    })
    .catch(error => {
        console.error('Error deleting question:', error);
        alert('Failed to delete question.');
    });
}

// Submission Actions
function viewSubmission(id) {
    alert('View submission functionality - ID: ' + id);
}

// Leaderboard Actions
function updateLeaderboard() {
    fetch('/api/leaderboard/update', {
        method: 'POST'
    })
    .then(() => {
        alert('Leaderboard updated successfully!');
        loadLeaderboard();
    })
    .catch(error => {
        console.error('Error updating leaderboard:', error);
        alert('Failed to update leaderboard.');
    });
}

function exportLeaderboardPDF() {
    alert('PDF export functionality - implement PDF generation');
}

function exportLeaderboardCSV() {
    fetch('/api/leaderboard')
    .then(response => response.json())
    .then(data => {
        const csv = [
            ['Ranking', 'Participant ID', 'Name', 'Solved', 'Score', 'Penalty', 'Language'],
            ...data.map(entry => [
                entry.ranking,
                entry.participant.participantId,
                entry.participant.studentName,
                entry.solvedQuestions,
                entry.totalScore,
                entry.penalty,
                entry.language || ''
            ])
        ].map(row => row.join(',')).join('\n');
        
        const blob = new Blob([csv], { type: 'text/csv' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'leaderboard.csv';
        a.click();
        window.URL.revokeObjectURL(url);
    })
    .catch(error => {
        console.error('Error exporting leaderboard CSV:', error);
        alert('Failed to export leaderboard CSV.');
    });
}

// Announcement Actions
function sendAnnouncement() {
    const adminToken = localStorage.getItem('adminToken');
    const adminId = localStorage.getItem('adminId');
    
    const announcementData = {
        contestId: 1,
        title: document.getElementById('announcementTitle').value,
        message: document.getElementById('announcementMessage').value,
        priority: document.getElementById('announcementPriority').value,
        createdBy: adminId
    };
    
    fetch('/api/announcements/create', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${adminToken}`
        },
        body: JSON.stringify(announcementData)
    })
    .then(response => response.json())
    .then(data => {
        alert('Announcement sent successfully!');
        document.getElementById('announcementTitle').value = '';
        document.getElementById('announcementMessage').value = '';
        loadAnnouncements();
    })
    .catch(error => {
        console.error('Error sending announcement:', error);
        alert('Failed to send announcement.');
    });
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
            if (currentSection === 'dashboard') {
                updateContestTimerDisplay(timerData);
            }
        });
        
        // Subscribe to leaderboard updates
        stompClient.subscribe('/topic/leaderboard', function(message) {
            if (currentSection === 'leaderboard') {
                loadLeaderboard();
            }
        });
    }, function(error) {
        console.log('Error: ' + error);
    });
}

function updateContestTimerDisplay(timerData) {
    const timerElement = document.getElementById('contestTimer');
    const remainingTime = timerData.remainingTime;
    
    if (remainingTime <= 0) {
        timerElement.textContent = '00:00:00';
        return;
    }
    
    const hours = Math.floor(remainingTime / 3600);
    const minutes = Math.floor((remainingTime % 3600) / 60);
    const seconds = remainingTime % 60;
    
    timerElement.textContent = 
        String(hours).padStart(2, '0') + ':' + 
        String(minutes).padStart(2, '0') + ':' + 
        String(seconds).padStart(2, '0');
}

function logout() {
    localStorage.clear();
    window.location.href = '/admin-login';
}
