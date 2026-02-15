const API_BASE_URL = '/api/emails';
let currentFilter = 'ALL';
let allEmails = [];
let countdownInterval;
let countdownSeconds = 60;

// Load emails on page load
document.addEventListener('DOMContentLoaded', function() {
    loadEmails();
    loadStats();
    startCountdown();
});

// Start countdown timer
function startCountdown() {
    countdownSeconds = 60;
    updateCountdownDisplay();
    
    if (countdownInterval) {
        clearInterval(countdownInterval);
    }
    
    countdownInterval = setInterval(() => {
        countdownSeconds--;
        updateCountdownDisplay();
        
        if (countdownSeconds <= 0) {
            loadEmails();
            loadStats();
            countdownSeconds = 60;
        }
    }, 1000);
}

function updateCountdownDisplay() {
    document.getElementById('countdown').textContent = countdownSeconds;
}

// Load statistics
async function loadStats() {
    try {
        const response = await fetch(`${API_BASE_URL}/stats`);
        const stats = await response.json();
        
        document.getElementById('total-count').textContent = stats.total || 0;
        document.getElementById('sent-count').textContent = stats.sent || 0;
        document.getElementById('failed-count').textContent = stats.failed || 0;
        document.getElementById('pending-count').textContent = stats.pending || 0;
        document.getElementById('technical-count').textContent = stats.technical || 0;
        document.getElementById('financial-count').textContent = stats.financial || 0;
    } catch (error) {
        console.error('Error loading stats:', error);
    }
}

// Load all emails
async function loadEmails() {
    try {
        const response = await fetch(API_BASE_URL);
        allEmails = await response.json();
        displayEmails(allEmails);
        startCountdown(); // Reset countdown
    } catch (error) {
        console.error('Error loading emails:', error);
        showError('Failed to load emails');
    }
}

// Display emails in table
function displayEmails(emails) {
    const tbody = document.getElementById('emails-table-body');
    
    if (emails.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center text-muted">No emails found</td>
            </tr>
        `;
        return;
    }
    
    tbody.innerHTML = emails.map(email => `
        <tr>
            <td>${email.id}</td>
            <td><span class="text-truncate-custom" title="${escapeHtml(email.sender)}">${escapeHtml(email.sender)}</span></td>
            <td><span class="text-truncate-custom" title="${escapeHtml(email.subject)}">${escapeHtml(email.subject)}</span></td>
            <td>
                ${email.department ? 
                    `<span class="badge dept-badge-${email.department}">${email.department}</span>` 
                    : '<span class="text-muted">-</span>'}
            </td>
            <td><span class="text-truncate-custom" title="${escapeHtml(email.forwardedTo || '-')}">${escapeHtml(email.forwardedTo || '-')}</span></td>
            <td>
                <span class="badge status-badge-${email.status}">${email.status}</span>
            </td>
            <td>${formatDate(email.receivedDate)}</td>
            <td>
                <button class="btn btn-sm btn-primary" onclick="viewEmail(${email.id})">
                    <i class="bi bi-eye"></i> View
                </button>
                ${email.status === 'FAILED' ? 
                    `<button class="btn btn-sm btn-warning" onclick="reprocessEmail(${email.id})">
                        <i class="bi bi-arrow-clockwise"></i> Retry
                    </button>` 
                    : ''}
            </td>
        </tr>
    `).join('');
}

// Filter emails
function filterEmails(filter) {
    currentFilter = filter;
    
    // Update active button
    document.querySelectorAll('.btn-group .btn').forEach(btn => {
        btn.classList.remove('active');
    });
    event.target.classList.add('active');
    
    let filteredEmails = allEmails;
    
    if (filter === 'SENT' || filter === 'FAILED' || filter === 'PENDING') {
        filteredEmails = allEmails.filter(email => email.status === filter);
    } else if (filter === 'TECHNICAL' || filter === 'FINANCIAL') {
        filteredEmails = allEmails.filter(email => email.department === filter);
    }
    
    displayEmails(filteredEmails);
}

// View email details
async function viewEmail(id) {
    try {
        const response = await fetch(`${API_BASE_URL}/${id}`);
        const email = await response.json();
        
        const modalBody = document.getElementById('modal-body');
        modalBody.innerHTML = `
            <p><strong>ID:</strong> ${email.id}</p>
            <p><strong>Sender:</strong> ${escapeHtml(email.sender)}</p>
            <p><strong>Subject:</strong> ${escapeHtml(email.subject)}</p>
            <p><strong>Department:</strong> 
                ${email.department ? 
                    `<span class="badge dept-badge-${email.department}">${email.department}</span>` 
                    : '<span class="text-muted">Not classified</span>'}
            </p>
            <p><strong>Forwarded To:</strong> ${escapeHtml(email.forwardedTo || 'Not forwarded')}</p>
            <p><strong>Status:</strong> 
                <span class="badge status-badge-${email.status}">${email.status}</span>
            </p>
            <p><strong>Received Date:</strong> ${formatDate(email.receivedDate)}</p>
            ${email.processedDate ? 
                `<p><strong>Processed Date:</strong> ${formatDate(email.processedDate)}</p>` 
                : ''}
            ${email.aiAnalysis ? 
                `<p><strong>AI Analysis:</strong> ${escapeHtml(email.aiAnalysis)}</p>` 
                : ''}
            ${email.errorMessage ? 
                `<p><strong>Error:</strong> <span class="text-danger">${escapeHtml(email.errorMessage)}</span></p>` 
                : ''}
            <p><strong>Content:</strong></p>
            <div class="email-content">${escapeHtml(email.content)}</div>
        `;
        
        const modal = new bootstrap.Modal(document.getElementById('emailModal'));
        modal.show();
    } catch (error) {
        console.error('Error loading email details:', error);
        showError('Failed to load email details');
    }
}

// Reprocess failed email
async function reprocessEmail(id) {
    if (!confirm('Are you sure you want to reprocess this email?')) {
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/${id}/reprocess`, {
            method: 'POST'
        });
        
        if (response.ok) {
            showSuccess('Email reprocessed successfully');
            loadEmails();
            loadStats();
        } else {
            const error = await response.json();
            showError(error.error || 'Failed to reprocess email');
        }
    } catch (error) {
        console.error('Error reprocessing email:', error);
        showError('Failed to reprocess email');
    }
}

// Utility functions
function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showSuccess(message) {
    alert(message);
}

function showError(message) {
    alert('Error: ' + message);
}
