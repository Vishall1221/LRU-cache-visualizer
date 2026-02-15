let stompClient = null;
let previousCache = [];

// Background particles
const bgAnimation = document.getElementById('bgAnimation');
for (let i = 0; i < 25; i++) {
    const particle = document.createElement('div');
    particle.className = 'particle';
    const size = Math.random() * 80 + 20;
    particle.style.width = size + 'px';
    particle.style.height = size + 'px';
    particle.style.left = Math.random() * 100 + '%';
    particle.style.top = Math.random() * 100 + '%';
    particle.style.animationDelay = Math.random() * 5 + 's';
    particle.style.animationDuration = (Math.random() * 10 + 20) + 's';
    bgAnimation.appendChild(particle);
}

function connect() {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.debug = null;

    stompClient.connect({}, function () {
        console.log('Connected');
        updateStatus(true);
        document.querySelector('.loading').classList.remove('active');

        stompClient.subscribe('/topic/cache', msg => renderCache(JSON.parse(msg.body)));
        stompClient.subscribe('/topic/metrics', msg => renderMetrics(JSON.parse(msg.body)));
        stompClient.subscribe('/topic/logs', msg => renderLog(JSON.parse(msg.body)));

        // Subscribe to Online Count
        stompClient.subscribe('/topic/online', function (msg) {
            document.getElementById("onlineCount").textContent = "Online Users: " + msg.body;
        });

    }, function(err) {
        console.error(err);
        updateStatus(false);
        setTimeout(connect, 5000);
    });
}

function updateStatus(isConnected) {
    const el = document.getElementById('status');
    if (isConnected) {
        el.textContent = '● System Online';
        el.className = 'connection-status status connected';
    } else {
        el.textContent = '○ Disconnected';
        el.className = 'connection-status status disconnected';
    }
}

function put() {
    const val = document.getElementById("keyInput").value;
    if(val) {
        fetch(`/cache/put?key=${val}&value=${val}`);
        document.getElementById("keyInput").value = '';
    }
}

function getValue() {
    const val = document.getElementById("keyInput").value;
    if(val) {
        fetch(`/cache/get?key=${val}`);
        document.getElementById("keyInput").value = '';
    }
}

// Modal Logic
function openResetModal() {
    document.getElementById('confirmationModal').classList.add('active');
}
function closeModal() {
    document.getElementById('confirmationModal').classList.remove('active');
}
function confirmReset() {
    fetch(`/cache/reset`);
    closeModal();
}

function renderCache(state) {
    const container = document.getElementById("cacheContainer");
    const evicted = previousCache.filter(k => !state.includes(k));

    // Mark evictions
    Array.from(container.children).forEach(block => {
        if(evicted.includes(parseInt(block.textContent))) block.classList.add('evicted');
    });

    setTimeout(() => {
        container.innerHTML = "";
        if(state.length === 0) {
            container.innerHTML = '<div style="margin: auto; opacity: 0.5;">Cache Empty</div>';
            return;
        }
        state.forEach((k, idx) => {
            const div = document.createElement("div");
            // Cycle through position classes if > 5 items
            div.className = `block position-${Math.min(idx, 4)}`;
            div.textContent = k;
            container.appendChild(div);
        });
        previousCache = state;
    }, evicted.length ? 400 : 0);
}

function renderMetrics(m) {
    document.getElementById('hitsValue').textContent = m.hits;
    document.getElementById('missesValue').textContent = m.misses;
    document.getElementById('evictionsValue').textContent = m.evictions;

    const total = m.hits + m.misses;
    const rate = total === 0 ? 0 : Math.round((m.hits / total) * 100);
    document.getElementById('hitFill').style.width = rate + '%';
    document.getElementById('hitRateText').textContent = rate + '% Hit Rate';
}

function renderLog(log) {
    const p = document.getElementById("logEntries");
    const div = document.createElement("div");
    div.className = "log-entry";
    const time = new Date(log.timestamp).toLocaleTimeString();
    div.innerHTML = `
        <span style="color:#555">[${time}]</span>
        <span class="${log.operation === 'PUT' ? 'cmd-put' : 'cmd-get'}">${log.operation}</span>
        <span class="term-key">key=${log.key}</span>
        <span class="term-ip">IP: ${log.ip}</span>
    `;
    p.prepend(div);
    if(p.children.length > 50) p.removeChild(p.lastChild);
}

function toggleLogs() {
    document.getElementById("logPanel").classList.toggle("open");
}

// Fetch history on load
fetch("/cache/logs")
    .then(res => res.json())
    .then(data => {
        data.forEach(renderLog);
    })
    .catch(err => console.error("Could not fetch log history:", err));

// Keypress event
document.getElementById('keyInput').addEventListener('keypress', e => {
    if(e.key==='Enter') put();
});

// Start connection
connect();