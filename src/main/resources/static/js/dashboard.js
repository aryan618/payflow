/* ============================================
   PayFlow Dashboard — JavaScript
   ============================================ */

const API_BASE = '/api';
let revenueChart = null;
let methodChart = null;

// ===== Initialization =====
document.addEventListener('DOMContentLoaded', () => {
    setupNavigation();
    setupMobileMenu();
    loadDashboard();
});

// ===== Navigation =====
function setupNavigation() {
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const tab = item.getAttribute('data-tab');
            switchTab(tab);
        });
    });
}

function switchTab(tabName) {
    // Update nav
    document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
    const navItem = document.querySelector(`.nav-item[data-tab="${tabName}"]`);
    if (navItem) navItem.classList.add('active');

    // Update content
    document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
    const tabContent = document.getElementById(`tab-${tabName}`);
    if (tabContent) tabContent.classList.add('active');

    // Update title
    const titles = {
        overview: 'Overview',
        payments: 'Payments',
        customers: 'Customers',
        transactions: 'Transactions',
        webhooks: 'Webhooks'
    };
    document.getElementById('pageTitle').textContent = titles[tabName] || tabName;

    // Load data
    switch (tabName) {
        case 'overview': loadDashboard(); break;
        case 'payments': loadPayments(); break;
        case 'customers': loadCustomers(); break;
        case 'transactions': loadTransactions(); break;
        case 'webhooks': loadWebhooks(); break;
    }

    // Close mobile sidebar
    document.getElementById('sidebar').classList.remove('open');
}

function setupMobileMenu() {
    document.getElementById('menuToggle').addEventListener('click', () => {
        document.getElementById('sidebar').classList.toggle('open');
    });
}

// ===== API Helpers =====
async function apiGet(endpoint) {
    try {
        const res = await fetch(`${API_BASE}${endpoint}`);
        const data = await res.json();
        if (!data.success) throw new Error(data.message);
        return data.data;
    } catch (err) {
        console.error(`GET ${endpoint} failed:`, err);
        showToast(err.message || 'Request failed', 'error');
        throw err;
    }
}

async function apiPost(endpoint, body) {
    try {
        const res = await fetch(`${API_BASE}${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await res.json();
        if (!data.success) throw new Error(data.message);
        return data.data;
    } catch (err) {
        console.error(`POST ${endpoint} failed:`, err);
        showToast(err.message || 'Request failed', 'error');
        throw err;
    }
}

// ===== Dashboard / Overview =====
async function loadDashboard() {
    try {
        const [stats, recentPayments] = await Promise.all([
            apiGet('/admin/stats'),
            apiGet('/admin/recent-payments')
        ]);

        // Update stat cards
        document.getElementById('totalRevenue').textContent = formatCurrency(stats.totalRevenue);
        document.getElementById('totalPayments').textContent = stats.totalPayments;
        document.getElementById('successRate').textContent = stats.successRate.toFixed(1) + '%';
        document.getElementById('totalCustomers').textContent = stats.totalCustomers;

        // Revenue chart
        renderRevenueChart(stats.revenueByDay);

        // Method chart
        renderMethodChart(stats.paymentsByMethod);

        // Recent payments table
        renderRecentPayments(recentPayments);
    } catch (err) {
        console.error('Dashboard load failed:', err);
    }
}

function renderRevenueChart(data) {
    const ctx = document.getElementById('revenueChart').getContext('2d');

    if (revenueChart) revenueChart.destroy();

    const labels = data.map(d => {
        const date = new Date(d.date);
        return date.toLocaleDateString('en-IN', { month: 'short', day: 'numeric' });
    });
    const values = data.map(d => d.total);

    revenueChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels.length ? labels : ['No data'],
            datasets: [{
                label: 'Revenue',
                data: values.length ? values : [0],
                borderColor: '#6366f1',
                backgroundColor: 'rgba(99, 102, 241, 0.08)',
                borderWidth: 2.5,
                fill: true,
                tension: 0.4,
                pointBackgroundColor: '#6366f1',
                pointBorderColor: '#6366f1',
                pointRadius: 3,
                pointHoverRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    backgroundColor: '#1e1e2a',
                    titleColor: '#f0f0f5',
                    bodyColor: '#8888a0',
                    borderColor: 'rgba(255,255,255,0.1)',
                    borderWidth: 1,
                    padding: 12,
                    displayColors: false,
                    callbacks: {
                        label: (ctx) => `Revenue: ${formatCurrency(ctx.raw)}`
                    }
                }
            },
            scales: {
                x: {
                    grid: { color: 'rgba(255,255,255,0.04)' },
                    ticks: { color: '#5c5c72', font: { size: 11 } }
                },
                y: {
                    grid: { color: 'rgba(255,255,255,0.04)' },
                    ticks: {
                        color: '#5c5c72',
                        font: { size: 11 },
                        callback: (v) => '₹' + formatNumber(v)
                    }
                }
            }
        }
    });
}

function renderMethodChart(data) {
    const ctx = document.getElementById('methodChart').getContext('2d');

    if (methodChart) methodChart.destroy();

    const labels = Object.keys(data).map(k => k.replace('_', ' '));
    const values = Object.values(data);
    const colors = ['#6366f1', '#a855f7', '#ec4899', '#f59e0b', '#22c55e'];

    if (labels.length === 0) {
        labels.push('No data');
        values.push(1);
    }

    methodChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{
                data: values,
                backgroundColor: colors.slice(0, labels.length),
                borderColor: '#16161f',
                borderWidth: 3,
                hoverOffset: 8
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '65%',
            plugins: {
                legend: {
                    position: 'bottom',
                    labels: {
                        color: '#8888a0',
                        padding: 16,
                        usePointStyle: true,
                        pointStyleWidth: 8,
                        font: { size: 11 }
                    }
                },
                tooltip: {
                    backgroundColor: '#1e1e2a',
                    titleColor: '#f0f0f5',
                    bodyColor: '#8888a0',
                    borderColor: 'rgba(255,255,255,0.1)',
                    borderWidth: 1,
                    padding: 12
                }
            }
        }
    });
}

function renderRecentPayments(payments) {
    const tbody = document.getElementById('recentPaymentsBody');
    if (!payments || payments.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No payments yet. Create your first payment!</td></tr>';
        return;
    }

    tbody.innerHTML = payments.map(p => `
        <tr>
            <td class="text-mono">${p.paymentId}</td>
            <td>${p.customerName}</td>
            <td class="text-amount"><span class="currency">₹</span>${formatNumber(p.amount)}</td>
            <td>${formatMethod(p.paymentMethod)}</td>
            <td>${statusBadge(p.status)}</td>
            <td class="text-muted">${formatDate(p.createdAt)}</td>
        </tr>
    `).join('');
}

// ===== Payments =====
async function loadPayments() {
    try {
        const statusFilter = document.getElementById('paymentStatusFilter').value;
        const endpoint = statusFilter
            ? `/payments?status=${statusFilter}`
            : '/payments';
        const payments = await apiGet(endpoint);

        const tbody = document.getElementById('paymentsTableBody');
        if (!payments || payments.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="empty-state">No payments found</td></tr>';
            return;
        }

        tbody.innerHTML = payments.map(p => `
            <tr>
                <td class="text-mono">${p.paymentId}</td>
                <td>${p.customerName}</td>
                <td class="text-amount"><span class="currency">₹</span>${formatNumber(p.amount)}</td>
                <td>${formatMethod(p.paymentMethod)}</td>
                <td>${statusBadge(p.status)}</td>
                <td class="text-muted">${formatDate(p.createdAt)}</td>
                <td>
                    <div class="action-btns">
                        ${p.status === 'PENDING' ? `<button class="btn btn-sm btn-primary" onclick="processPayment('${p.paymentId}')">Process</button>` : ''}
                        ${p.status === 'COMPLETED' || p.status === 'PARTIALLY_REFUNDED' ? `<button class="btn btn-sm btn-danger" onclick="openRefundModal('${p.paymentId}', ${p.amount}, ${p.refundedAmount})">Refund</button>` : ''}
                    </div>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        console.error('Load payments failed:', err);
    }
}

async function processPayment(paymentId) {
    try {
        await apiPost(`/payments/${paymentId}/process`, {});
        showToast('Payment processing initiated! It will complete in 1-3 seconds.', 'info');

        // Poll for status update
        setTimeout(() => loadPayments(), 2000);
        setTimeout(() => { loadPayments(); loadDashboard(); }, 4000);
    } catch (err) {
        console.error('Process payment failed:', err);
    }
}

// ===== Customers =====
async function loadCustomers() {
    try {
        const customers = await apiGet('/customers');

        // Populate payment form dropdown too
        populateCustomerDropdown(customers);

        const tbody = document.getElementById('customersTableBody');
        if (!customers || customers.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No customers yet</td></tr>';
            return;
        }

        tbody.innerHTML = customers.map(c => `
            <tr>
                <td class="text-muted">#${c.id}</td>
                <td>${c.name}</td>
                <td class="text-mono">${c.email}</td>
                <td>${c.phone || '—'}</td>
                <td class="text-amount"><span class="currency">₹</span>${formatNumber(c.balance)}</td>
                <td class="text-muted">${formatDate(c.createdAt)}</td>
            </tr>
        `).join('');
    } catch (err) {
        console.error('Load customers failed:', err);
    }
}

function populateCustomerDropdown(customers) {
    const select = document.getElementById('paymentCustomer');
    const currentVal = select.value;
    select.innerHTML = '<option value="">Select customer...</option>';
    customers.forEach(c => {
        const option = document.createElement('option');
        option.value = c.id;
        option.textContent = `${c.name} (₹${formatNumber(c.balance)})`;
        select.appendChild(option);
    });
    if (currentVal) select.value = currentVal;
}

// ===== Transactions =====
async function loadTransactions() {
    try {
        const transactions = await apiGet('/transactions');
        const tbody = document.getElementById('transactionsTableBody');

        if (!transactions || transactions.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No transactions yet</td></tr>';
            return;
        }

        tbody.innerHTML = transactions.map(t => `
            <tr>
                <td class="text-mono">${t.transactionId}</td>
                <td class="text-mono">${t.paymentId}</td>
                <td><span class="badge badge-${t.type.toLowerCase()}">${t.type}</span></td>
                <td class="text-amount"><span class="currency">₹</span>${formatNumber(t.amount)}</td>
                <td>${statusBadge(t.status)}</td>
                <td class="text-muted">${formatDate(t.createdAt)}</td>
            </tr>
        `).join('');
    } catch (err) {
        console.error('Load transactions failed:', err);
    }
}

// ===== Webhooks =====
async function loadWebhooks() {
    try {
        const webhooks = await apiGet('/webhooks');
        const tbody = document.getElementById('webhooksTableBody');

        if (!webhooks || webhooks.length === 0) {
            tbody.innerHTML = '<tr><td colspan="6" class="empty-state">No webhook events yet</td></tr>';
            return;
        }

        tbody.innerHTML = webhooks.map(w => `
            <tr>
                <td class="text-mono">${w.eventId}</td>
                <td>${formatEventType(w.eventType)}</td>
                <td class="text-mono">${w.paymentId}</td>
                <td>${w.delivered
                    ? '<span class="badge badge-delivered">Delivered</span>'
                    : '<span class="badge badge-not-delivered">Failed</span>'
                }</td>
                <td class="text-muted">${formatDate(w.createdAt)}</td>
                <td>
                    <div class="action-btns">
                        <button class="btn btn-sm btn-ghost" onclick='viewWebhookPayload(${JSON.stringify(JSON.stringify(w.payload))})'>View</button>
                        ${!w.delivered ? `<button class="btn btn-sm btn-primary" onclick="retryWebhook('${w.eventId}')">Retry</button>` : ''}
                    </div>
                </td>
            </tr>
        `).join('');
    } catch (err) {
        console.error('Load webhooks failed:', err);
    }
}

async function retryWebhook(eventId) {
    try {
        await apiPost(`/webhooks/${eventId}/retry`, {});
        showToast('Webhook retried successfully', 'success');
        loadWebhooks();
    } catch (err) {
        console.error('Retry webhook failed:', err);
    }
}

function viewWebhookPayload(payloadStr) {
    try {
        const parsed = JSON.parse(payloadStr);
        document.getElementById('webhookPayloadDisplay').textContent = JSON.stringify(parsed, null, 2);
    } catch {
        document.getElementById('webhookPayloadDisplay').textContent = payloadStr;
    }
    openModal('webhookDetailModal');
}

// ===== Form Handlers =====
async function handleCreatePayment(e) {
    e.preventDefault();

    const body = {
        customerId: parseInt(document.getElementById('paymentCustomer').value),
        amount: parseFloat(document.getElementById('paymentAmount').value),
        paymentMethod: document.getElementById('paymentMethod').value,
        description: document.getElementById('paymentDescription').value || null,
        currency: 'INR'
    };

    try {
        const payment = await apiPost('/payments', body);
        showToast(`Payment ${payment.paymentId} created!`, 'success');
        closeModal('createPaymentModal');
        document.getElementById('createPaymentForm').reset();

        // Auto-process
        setTimeout(async () => {
            try {
                await apiPost(`/payments/${payment.paymentId}/process`, {});
                showToast(`Payment ${payment.paymentId} is now processing...`, 'info');
                setTimeout(() => { loadDashboard(); loadPayments(); }, 3500);
            } catch (err) {
                console.error('Auto-process failed:', err);
            }
        }, 500);

        // Refresh current tab
        const activeTab = document.querySelector('.nav-item.active');
        if (activeTab) switchTab(activeTab.getAttribute('data-tab'));
    } catch (err) {
        console.error('Create payment failed:', err);
    }
}

async function handleCreateCustomer(e) {
    e.preventDefault();

    const body = {
        name: document.getElementById('customerName').value,
        email: document.getElementById('customerEmail').value,
        phone: document.getElementById('customerPhone').value || null
    };

    try {
        await apiPost('/customers', body);
        showToast('Customer added successfully!', 'success');
        closeModal('createCustomerModal');
        document.getElementById('createCustomerForm').reset();
        loadCustomers();
        loadDashboard();
    } catch (err) {
        console.error('Create customer failed:', err);
    }
}

function openRefundModal(paymentId, amount, refundedAmount) {
    const maxRefundable = amount - (refundedAmount || 0);
    document.getElementById('refundPaymentId').value = paymentId;
    document.getElementById('refundAmount').max = maxRefundable;
    document.getElementById('refundAmount').value = maxRefundable;
    document.getElementById('refundHint').textContent = `Max refundable: ₹${formatNumber(maxRefundable)}`;
    openModal('refundModal');
}

async function handleRefund(e) {
    e.preventDefault();

    const paymentId = document.getElementById('refundPaymentId').value;
    const body = {
        amount: parseFloat(document.getElementById('refundAmount').value),
        reason: document.getElementById('refundReason').value || null
    };

    try {
        await apiPost(`/payments/${paymentId}/refund`, body);
        showToast('Refund processed successfully!', 'success');
        closeModal('refundModal');
        document.getElementById('refundForm').reset();
        loadPayments();
        loadDashboard();
    } catch (err) {
        console.error('Refund failed:', err);
    }
}

// ===== Modals =====
function openModal(id) {
    // Load customers for payment modal
    if (id === 'createPaymentModal') {
        loadCustomersForDropdown();
    }
    document.getElementById(id).classList.add('open');
}

function closeModal(id) {
    document.getElementById(id).classList.remove('open');
}

async function loadCustomersForDropdown() {
    try {
        const customers = await apiGet('/customers');
        populateCustomerDropdown(customers);
    } catch (err) {
        console.error('Load customers for dropdown failed:', err);
    }
}

// Close modal on overlay click
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('modal-overlay') && e.target.classList.contains('open')) {
        e.target.classList.remove('open');
    }
});

// Close modal on Escape key
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal-overlay.open').forEach(m => m.classList.remove('open'));
    }
});

// ===== Toast Notifications =====
function showToast(message, type = 'info') {
    const container = document.getElementById('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;

    const icons = {
        success: '<svg class="toast-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>',
        error: '<svg class="toast-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>',
        info: '<svg class="toast-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>'
    };

    toast.innerHTML = `${icons[type] || icons.info}<span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('removing');
        setTimeout(() => toast.remove(), 300);
    }, 4000);
}

// ===== Formatting Helpers =====
function formatCurrency(amount) {
    if (amount == null) return '₹0.00';
    return '₹' + Number(amount).toLocaleString('en-IN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function formatNumber(num) {
    if (num == null) return '0.00';
    return Number(num).toLocaleString('en-IN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    });
}

function formatDate(dateStr) {
    if (!dateStr) return '—';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-IN', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function formatMethod(method) {
    if (!method) return '—';
    const methods = {
        'CREDIT_CARD': '💳 Credit Card',
        'DEBIT_CARD': '💳 Debit Card',
        'UPI': '📱 UPI',
        'NET_BANKING': '🏦 Net Banking',
        'WALLET': '👛 Wallet'
    };
    return methods[method] || method;
}

function formatEventType(type) {
    if (!type) return '—';
    return type.replace(/_/g, ' ').toLowerCase()
        .replace(/\b\w/g, c => c.toUpperCase());
}

function statusBadge(status) {
    if (!status) return '';
    const s = status.toLowerCase();
    return `<span class="badge badge-${s}">${status.replace('_', ' ')}</span>`;
}
