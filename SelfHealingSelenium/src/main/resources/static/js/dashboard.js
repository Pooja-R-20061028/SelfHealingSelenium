document.addEventListener('DOMContentLoaded', () => {
    // Theme Toggle Logic
    const themeToggleBtn = document.getElementById('themeToggleBtn');
    const currentTheme = localStorage.getItem('theme') || 'dark';
    document.documentElement.setAttribute('data-theme', currentTheme);
    updateThemeIcon(currentTheme);

    if (themeToggleBtn) {
        themeToggleBtn.addEventListener('click', () => {
            const activeTheme = document.documentElement.getAttribute('data-theme');
            const newTheme = activeTheme === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', newTheme);
            localStorage.setItem('theme', newTheme);
            updateThemeIcon(newTheme);
        });
    }

    function updateThemeIcon(theme) {
        if (!themeToggleBtn) return;
        themeToggleBtn.innerHTML = theme === 'dark' ? '<i class="bi bi-sun-fill"></i> Light Mode' : '<i class="bi bi-moon-stars-fill"></i> Dark Mode';
    }

    // Chart.js Initialization
    initCharts();

    // Trigger Test Run Handler
    const runSuiteBtn = document.getElementById('runFullSuiteBtn');
    const runDemoBtn = document.getElementById('runBrokenDemoBtn');

    if (runSuiteBtn) {
        runSuiteBtn.addEventListener('click', () => executeTestRun('/api/v1/tests/run', 'Full Test Suite'));
    }

    if (runDemoBtn) {
        runDemoBtn.addEventListener('click', () => executeTestRun('/api/v1/tests/run-broken-locator-demo', 'AI Self-Healing Broken Locator Test'));
    }
});

function executeTestRun(endpoint, suiteTitle) {
    showToast('Info', `Launching ${suiteTitle}... Please observe live execution logs below.`, 'primary');
    
    fetch(endpoint, { method: 'POST' })
        .then(response => {
            if (!response.ok) throw new Error('Execution failed');
            return response.json();
        })
        .then(data => {
            showToast('Success', `${suiteTitle} Completed Successfully! Status: ${data.status}`, 'success');
            setTimeout(() => window.location.reload(), 2000);
        })
        .catch(err => {
            showToast('Error', `Execution Failed: ${err.message}`, 'danger');
        });
}

function showToast(title, message, type = 'info') {
    const toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) return;

    const toastId = 'toast_' + Date.now();
    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center text-white bg-${type} border-0 show" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">
                    <strong>${title}:</strong> ${message}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;
    toastContainer.insertAdjacentHTML('beforeend', toastHtml);
    setTimeout(() => {
        const elem = document.getElementById(toastId);
        if (elem) elem.remove();
    }, 4000);
}

function initCharts() {
    const statusChartCanvas = document.getElementById('statusDoughnutChart');
    if (statusChartCanvas) {
        const passed = parseInt(statusChartCanvas.dataset.passed || '0');
        const healed = parseInt(statusChartCanvas.dataset.healed || '0');
        const failed = parseInt(statusChartCanvas.dataset.failed || '0');

        new Chart(statusChartCanvas, {
            type: 'doughnut',
            data: {
                labels: ['Passed', 'AI Healed', 'Failed'],
                datasets: [{
                    data: [passed, healed, failed],
                    backgroundColor: ['#22c55e', '#a855f7', '#f43f5e'],
                    borderWidth: 0
                }]
            },
            options: {
                responsive: true,
                plugins: {
                    legend: { position: 'bottom', labels: { color: '#94a3b8' } }
                }
            }
        });
    }
}
