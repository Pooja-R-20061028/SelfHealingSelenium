document.addEventListener('DOMContentLoaded', () => {
    const logConsole = document.getElementById('liveLogConsole');
    if (!logConsole) return;

    function fetchLogs() {
        fetch('/api/v1/logs/recent')
            .then(res => res.json())
            .then(logs => {
                logConsole.innerHTML = '';
                if (!logs || logs.length === 0) {
                    logConsole.innerHTML = '<div class="text-muted">[System Ready] No execution logs recorded yet. Click "Run Test Suite" to start.</div>';
                    return;
                }
                logs.reverse().forEach(log => {
                    const time = log.timestamp ? log.timestamp.split('T')[1].substring(0, 8) : '';
                    const levelClass = log.logLevel || 'INFO';
                    const line = document.createElement('div');
                    line.className = `log-entry ${levelClass}`;
                    line.innerHTML = `<span class="text-secondary">[${time}]</span> <strong class="badge bg-secondary">${log.logLevel}</strong> ${log.message}`;
                    logConsole.appendChild(line);
                });
                logConsole.scrollTop = logConsole.scrollHeight;
            })
            .catch(err => console.error('Error fetching logs:', err));
    }

    // Initial fetch and poll every 3 seconds
    fetchLogs();
    setInterval(fetchLogs, 3000);
});
