// Ganti dengan Web App URL dari Google Apps Script
const API_URL = "https://script.google.com/macros/s/AKfycbypAwxqN6N5fdTP6kIkdgOe2n5r6iifWkaoP7cWuUThFSK3vAwMQlkrkF29bxh9F373/exec";

document.getElementById('loginForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    const btn = document.getElementById('btnLogin');
    btn.innerHTML = 'Memeriksa...';
    btn.disabled = true;

    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch(API_URL, {
            method: 'POST',
            body: JSON.stringify({
                action: 'login',
                username: username,
                password: password
            })
        });

        const data = await response.json();

        if (data.status === 'success') {
            sessionStorage.setItem('user', JSON.stringify(data.user));
            showDashboard(data.user);
        } else {
            alert(data.message);
        }
    } catch (error) {
        alert("Terjadi kesalahan koneksi ke server.");
    } finally {
        btn.innerHTML = 'Masuk Aplikasi';
        btn.disabled = false;
    }
});

function showDashboard(user) {
    document.getElementById('login-section').classList.add('d-none');
    document.getElementById('dashboard-section').classList.remove('d-none');
    
    document.getElementById('userWelcome').innerText = `Halo, ${user.nama} (${user.role})`;
    document.getElementById('dashboardTitle').innerText = `Dashboard ${user.role}`;

    renderMenu(user.role);
}

function renderMenu(role) {
    const content = document.getElementById('dashboardContent');
    let cards = '';

    if (role === 'ADMIN') {
        cards = `
            <div class="col-md-3 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Data Guru</div></div>
            <div class="col-md-3 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Data Murid</div></div>
            <div class="col-md-3 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Pengaturan Kelas</div></div>
            <div class="col-md-3 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Monitoring Rapor</div></div>
        `;
    } else if (role === 'GURU') {
        cards = `
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Input Rapor P5 & Observasi</div></div>
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Upload Foto Anak</div></div>
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Cetak PDF Rapor</div></div>
        `;
    } else if (role === 'ORTU') {
        cards = `
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Profil Anak</div></div>
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Lihat & Download Rapor</div></div>
            <div class="col-md-4 mb-3"><div class="card p-3 shadow-sm text-center fw-bold">Isi Refleksi Orang Tua</div></div>
        `;
    }
    content.innerHTML = cards;
}

function logout() {
    sessionStorage.removeItem('user');
    window.location.reload();
}

// Cek auto-login saat refresh
window.onload = () => {
    const user = sessionStorage.getItem('user');
    if (user) {
        showDashboard(JSON.parse(user));
    }
}