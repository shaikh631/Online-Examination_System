// Exam Timer and Question Navigation

/**
 * Initialize exam with countdown timer
 * @param {number} durationMinutes - Duration of exam in minutes
 */
function initializeExam(durationMinutes) {
    let totalSeconds = durationMinutes * 60;
    let remainingSeconds = totalSeconds;
    
    // Start timer
    const timerInterval = setInterval(() => {
        remainingSeconds--;
        updateTimerDisplay(remainingSeconds);
        
        if (remainingSeconds <= 0) {
            clearInterval(timerInterval);
            autoSubmitExam();
        }
    }, 1000);
    
    // Prevent page refresh during exam
    window.addEventListener('beforeunload', (e) => {
        if (!window.isSubmitting) {
            e.preventDefault();
            e.returnValue = '';
            return '';
        }
    });
    
    // Prevent back button
    window.history.pushState(null, null, window.location.href);
    window.addEventListener('popstate', () => {
        window.history.pushState(null, null, window.location.href);
    });
}

/**
 * Update timer display
 * @param {number} seconds - Remaining seconds
 */
function updateTimerDisplay(seconds) {
    const minutes = Math.floor(seconds / 60);
    const secs = seconds % 60;
    
    const display = `${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
    
    const timerElement = document.getElementById('timerDisplay');
    if (timerElement) {
        timerElement.textContent = display;
        
        // Change color when time is running out
        if (seconds <= 300) { // 5 minutes
            timerElement.style.color = 'orange';
        }
        if (seconds <= 60) { // 1 minute
            timerElement.style.color = 'red';
        }
    }
    
    // Show alert at 5 minutes
    if (seconds === 300) {
        alert('Warning: Only 5 minutes remaining!');
    }
}

/**
 * Auto-submit exam when time runs out — bypasses confirm dialog
 */
function autoSubmitExam() {
    alert('Time is up! Your exam will be automatically submitted.');
    const form = document.getElementById('examForm');
    if (!form) return;

    window.isSubmitting = true;
    const submitBtn = document.getElementById('submitBtn');
    if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Submitting...';
    }

    const formData = new URLSearchParams(new FormData(form));

    fetch('../api/student/exam/submit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: formData
    })
    .then(async response => {
        const data = await response.json();
        if (!response.ok) {
            throw new Error(data.error || 'Submission failed with status ' + response.status);
        }
        return data;
    })
    .then(data => {
        if (data.success && data.redirect) {
            window.location.href = data.redirect;
        } else {
            throw new Error(data.error || 'Unknown error occurred');
        }
    })
    .catch(err => {
        console.error('Auto-submit error:', err);
        alert('Auto-submit Error: ' + err.message);
    });
}

/**
 * Confirm exit from exam
 */
function confirmExit() {
    if (confirm('Are you sure you want to exit the exam? Your answers will be lost.')) {
        window.isSubmitting = true; // allow navigation without browser warning
        window.location.href = 'available-exams.html';
    }
}

/**
 * Save exam progress periodically
 */
function saveExamProgress() {
    // This function can be used to save answers periodically
    // to prevent data loss in case of network issues
    console.log('Saving exam progress...');
}

/**
 * Validate form before submission
 */
document.addEventListener('DOMContentLoaded', () => {
    const examForm = document.getElementById('examForm');
    if (examForm) {
        examForm.addEventListener('submit', (e) => {
            e.preventDefault(); // ALWAYS prevent default form navigation!
            
            if (!confirm('Are you sure you want to submit your exam?')) {
                return;
            }
            
            window.isSubmitting = true;
            const submitBtn = document.getElementById('submitBtn');
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.textContent = 'Submitting...';
            }
            
            const formData = new URLSearchParams(new FormData(examForm));
            
            fetch('../api/student/exam/submit', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded'
                },
                body: formData
            })
            .then(async response => {
                const data = await response.json();
                if (!response.ok) {
                    throw new Error(data.error || 'Submission failed with status ' + response.status);
                }
                return data;
            })
            .then(data => {
                if (data.success && data.redirect) {
                    window.location.href = data.redirect;
                } else {
                    throw new Error(data.error || 'Unknown error occurred');
                }
            })
            .catch(error => {
                console.error('Submission Error:', error);
                alert('Submission Error: ' + error.message);
                if (submitBtn) {
                    submitBtn.disabled = false;
                    submitBtn.textContent = 'Submit Assessment';
                }
                window.isSubmitting = false;
            });
        });
    }
    
    // Auto-save progress every 30 seconds
    setInterval(saveExamProgress, 30000);
});

/**
 * Highlight navigation for current question
 */
function highlightQuestion(questionId) {
    // Remove previous highlight
    const allQuestions = document.querySelectorAll('.question-block');
    allQuestions.forEach(q => q.classList.remove('active'));
    
    // Add highlight to current question
    const currentQuestion = document.querySelector(`[data-question-id="${questionId}"]`);
    if (currentQuestion) {
        currentQuestion.classList.add('active');
        currentQuestion.scrollIntoView({ behavior: 'smooth' });
    }
}

/**
 * Get answered questions count
 */
function getAnsweredQuestionsCount() {
    const form = document.getElementById('examForm');
    const inputs = form.querySelectorAll('input[type="radio"]:checked');
    return inputs.length;
}

/**
 * Display progress indicator
 */
function displayProgress() {
    const totalQuestions = document.querySelectorAll('.question-block').length;
    const answeredQuestions = getAnsweredQuestionsCount();
    
    console.log(`Progress: ${answeredQuestions}/${totalQuestions} questions answered`);
    
    // Update progress bar if exists
    const progressBar = document.querySelector('.progress-bar');
    if (progressBar) {
        const percentage = (answeredQuestions / totalQuestions) * 100;
        progressBar.style.width = percentage + '%';
        progressBar.textContent = Math.round(percentage) + '%';
    }
}

// Update progress on input change
document.addEventListener('change', (e) => {
    if (e.target.type === 'radio') {
        displayProgress();
    }
});
