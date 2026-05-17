// Utility function for API calls
async function apiCall(endpoint, method = 'GET', body = null) {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json'
    };
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const options = {
        method,
        headers
    };
    if (body) {
        options.body = JSON.stringify(body);
    }

    const res = await fetch(endpoint, options);
    
    // Some endpoints return 204 or no content
    if (res.status === 204 || res.status === 201 && res.headers.get('content-length') === '0') {
        return {};
    }

    let data;
    try {
        data = await res.json();
    } catch (e) {
        if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
        return {};
    }

    if (!res.ok) {
        throw new Error(data.message || data.error || `Error ${res.status}`);
    }

    return data;
}

function showAlert(elementId, message, isSuccess = false) {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.textContent = message;
    el.className = `alert ${isSuccess ? 'success' : 'error'}`;
    el.style.display = 'block';
    setTimeout(() => {
        el.style.display = 'none';
    }, 5000);
}

function checkAuth(requiredRole = null) {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');

    if (!token) {
        window.location.href = '/login.html';
        return;
    }

    if (requiredRole && role !== requiredRole) {
        window.location.href = role === 'ADMIN' ? '/admin.html' : '/dashboard.html';
    }
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    window.location.href = '/login.html';
}
