(function () {
  const logEl = document.getElementById('log');
  const views = document.querySelectorAll('.view');
  const state = { currentTerminalId: null, currentOrderId: null };

  function log(message) {
    const ts = new Date().toISOString();
    if (logEl) {
      logEl.textContent = `[${ts}] ${message}\n` + logEl.textContent;
    }
    console.log(message);
  }

  function switchView(id) {
    views.forEach(v => {
      v.classList.toggle('active', v.id === id);
    });
  }

  async function jsonFetch(url, options) {
    const opts = options || {};
    opts.headers = Object.assign({ 'Content-Type': 'application/json' }, opts.headers || {});
    const res = await fetch(url, opts);
    if (!res.ok) {
      const text = await res.text();
      throw new Error(`Request failed ${res.status}: ${text}`);
    }
    const ct = res.headers.get('content-type') || '';
    if (ct.includes('application/json')) {
      return res.json();
    }
    return res.text();
  }

	  function ensureRazorpayLoaded() {
	    if (typeof Razorpay === 'undefined') {
	      const msg = 'Razorpay Checkout SDK is not loaded. Check that https://checkout.razorpay.com/v1/checkout.js is reachable.';
	      log(msg);
	      alert(msg);
	      return false;
	    }
	    return true;
	  }

	  function openRazorpayCheckout(initResponse, context) {
	    if (!ensureRazorpayLoaded()) {
	      return;
	    }

	    const options = {
	      key: initResponse.razorpayKeyId,
	      amount: initResponse.amount,
	      currency: initResponse.currency,
	      name: 'Tek Pay Demo',
	      description: `Order #${initResponse.orderId}`,
	      order_id: initResponse.razorpayOrderId,
	      handler: async function (response) {
	        log('Razorpay payment success callback received. Confirming payment in backend...');
	        try {
	          const confirmPayload = {
	            paymentId: initResponse.paymentId,
	            razorpayOrderId: response.razorpay_order_id,
	            razorpayPaymentId: response.razorpay_payment_id,
	            razorpaySignature: response.razorpay_signature
	          };
	          const payment = await jsonFetch('/api/payments/razorpay/confirm', {
	            method: 'POST',
	            body: JSON.stringify(confirmPayload)
	          });
	          if (context === 'terminal') {
	            document.getElementById('terminalPaymentSummary').textContent =
	              `Payment #${payment.id} | status ${payment.status} | amount ${payment.amount} ${payment.currency} | providerRef ${payment.providerReference}`;
	          } else if (context === 'service') {
	            document.getElementById('servicePaymentSummary').textContent =
	              `Payment #${payment.id} | status ${payment.status} | amount ${payment.amount} ${payment.currency} | providerRef ${payment.providerReference}`;
	            await loadServiceOrders();
	          }
	          log(`Payment completed with status ${payment.status}.`);
	        } catch (e) {
	          log('Failed to confirm Razorpay payment in backend: ' + e.message);
	          alert('Payment captured on Razorpay but failed to confirm in backend. Please check server logs.');
	        }
	      },
	      modal: {
	        ondismiss: function () {
	          log('Razorpay Checkout closed by user.');
	        }
	      },
	      theme: {
	        color: '#3399cc'
	      }
	    };

	    const rzp = new Razorpay(options);
	    rzp.open();
	  }

  async function loadTerminals() {
    try {
      log('Loading terminals...');
      const terminals = await jsonFetch('/api/terminals', { method: 'GET' });
      const sel = document.getElementById('terminalSelect');
      sel.innerHTML = '';
      terminals.forEach(t => {
        const opt = document.createElement('option');
        opt.value = t.id;
        opt.textContent = `${t.id} - ${t.name || 'Terminal'}`;
        sel.appendChild(opt);
      });
      if (terminals.length > 0) {
        state.currentTerminalId = terminals[0].id;
      }
      log(`Loaded ${terminals.length} terminals.`);
    } catch (e) {
      log('Failed to load terminals: ' + e.message);
    }
  }

  async function loadProducts() {
    try {
      log('Loading products...');
      const products = await jsonFetch('/api/terminals/products', { method: 'GET' });
      const tbody = document.querySelector('#productTable tbody');
      tbody.innerHTML = '';
      products.forEach(p => {
        const tr = document.createElement('tr');
        tr.dataset.productId = p.id;
        const nameTd = document.createElement('td');
        nameTd.textContent = `${p.name} (${p.sku || 'SKU'})`;
        const priceTd = document.createElement('td');
        priceTd.textContent = `${p.price} ${p.currency || 'USD'}`;
        const qtyTd = document.createElement('td');
        const input = document.createElement('input');
        input.type = 'number';
        input.min = '0';
        input.value = '0';
        qtyTd.appendChild(input);
        tr.appendChild(nameTd);
        tr.appendChild(priceTd);
        tr.appendChild(qtyTd);
        tbody.appendChild(tr);
      });
      log(`Loaded ${products.length} products.`);
    } catch (e) {
      log('Failed to load products: ' + e.message);
    }
  }

  function collectOrderItems() {
    const rows = document.querySelectorAll('#productTable tbody tr');
    const items = [];
    rows.forEach(r => {
      const input = r.querySelector('input[type="number"]');
      const qty = parseInt(input.value, 10) || 0;
      if (qty > 0) {
        items.push({ productId: Number(r.dataset.productId), quantity: qty });
      }
    });
    return items;
  }

  async function createTerminalOrder() {
    const terminalSel = document.getElementById('terminalSelect');
    const terminalId = terminalSel.value;
    if (!terminalId) {
      alert('Select a terminal first');
      return;
    }
    const items = collectOrderItems();
    if (items.length === 0) {
      alert('Set quantity > 0 for at least one product');
      return;
    }
    try {
      log('Creating terminal order...');
      const order = await jsonFetch(`/api/terminals/${terminalId}/orders`, {
        method: 'POST',
        body: JSON.stringify({ items })
      });
      state.currentTerminalId = Number(terminalId);
      state.currentOrderId = order.id;
      document.getElementById('terminalOrderSummary').textContent =
        `Order #${order.id} | total ${order.totalAmount} ${order.currency} | status ${order.status}`;
      document.getElementById('proceedToPaymentBtn').disabled = false;
      document.getElementById('terminalPaymentSummary').textContent = '';
      log(`Created order #${order.id}.`);
    } catch (e) {
      log('Failed to create order: ' + e.message);
    }
  }

  async function proceedToPaymentAndPay() {
    const terminalId = state.currentTerminalId;
    const orderId = state.currentOrderId;
    if (!terminalId || !orderId) {
      alert('Create an order first.');
      return;
    }
    try {
      log(`Proceeding order #${orderId} to payment for terminal ${terminalId}...`);
      await jsonFetch(`/api/terminals/${terminalId}/orders/${orderId}/proceed-to-payment`, {
        method: 'POST'
      });
	      log('Creating Razorpay order and opening checkout...');
	      const initResponse = await jsonFetch('/api/payments/card/stripe/initiate', {
	        method: 'POST',
	        body: JSON.stringify({ orderId })
	      });
	      openRazorpayCheckout(initResponse, 'terminal');
    } catch (e) {
      log('Failed to proceed to payment: ' + e.message);
    }
  }

  async function loadServiceOrders() {
    try {
      log('Loading service orders...');
      const orders = await jsonFetch('/api/service/orders?status=PENDING_PAYMENT', { method: 'GET' });
      const tbody = document.querySelector('#serviceOrdersTable tbody');
      tbody.innerHTML = '';
      orders.forEach(o => {
        const tr = document.createElement('tr');
        const idTd = document.createElement('td');
        idTd.textContent = o.id;
        const descTd = document.createElement('td');
        descTd.textContent = o.description || '';
        const totalTd = document.createElement('td');
        totalTd.textContent = `${o.totalAmount} ${o.currency}`;
        const statusTd = document.createElement('td');
        statusTd.textContent = o.status;
        const actionTd = document.createElement('td');
        const btn = document.createElement('button');
	        btn.textContent = 'Pay with Razorpay';
        btn.addEventListener('click', () => payForServiceOrder(o.id));
        actionTd.appendChild(btn);
        tr.appendChild(idTd);
        tr.appendChild(descTd);
        tr.appendChild(totalTd);
        tr.appendChild(statusTd);
        tr.appendChild(actionTd);
        tbody.appendChild(tr);
      });
      log(`Loaded ${orders.length} service orders.`);
    } catch (e) {
      log('Failed to load service orders: ' + e.message);
    }
  }

  async function payForServiceOrder(orderId) {
    try {
	      log(`Creating Razorpay order for service order #${orderId} and opening checkout...`);
	      const initResponse = await jsonFetch('/api/payments/card/stripe/initiate', {
	        method: 'POST',
	        body: JSON.stringify({ orderId })
	      });
	      openRazorpayCheckout(initResponse, 'service');
    } catch (e) {
      log('Failed to pay for service order: ' + e.message);
    }
  }

  async function loadNotifications() {
    try {
      log('Loading notifications...');
      const list = await jsonFetch('/api/notifications', { method: 'GET' });
      const tbody = document.querySelector('#notificationsTable tbody');
      tbody.innerHTML = '';
      list.forEach(n => {
        const tr = document.createElement('tr');
        const idTd = document.createElement('td');
        idTd.textContent = n.id;
        const typeTd = document.createElement('td');
        typeTd.textContent = n.type;
        const chTd = document.createElement('td');
        chTd.textContent = n.channel;
        const titleTd = document.createElement('td');
        titleTd.textContent = n.title;
        const msgTd = document.createElement('td');
        msgTd.textContent = n.message;
        const tsTd = document.createElement('td');
        tsTd.textContent = n.createdAt || '';
        tr.appendChild(idTd);
        tr.appendChild(typeTd);
        tr.appendChild(chTd);
        tr.appendChild(titleTd);
        tr.appendChild(msgTd);
        tr.appendChild(tsTd);
        tbody.appendChild(tr);
      });
      log(`Loaded ${list.length} notifications.`);
    } catch (e) {
      log('Failed to load notifications: ' + e.message);
    }
  }

  async function sendSmsDemo() {
    const phone = document.getElementById('smsPhone').value.trim();
    const msg = document.getElementById('smsMessage').value.trim() || 'Hello from Tek Pay';
    if (!phone) {
      alert('Enter a phone number.');
      return;
    }
    try {
      log('Sending SMS demo notification...');
      const n = await jsonFetch('/api/notifications/send-sms-demo', {
        method: 'POST',
        body: JSON.stringify({ phoneNumber: phone, message: msg })
      });
      document.getElementById('smsResult').textContent =
        `Notification #${n.id} created with status ${n.status}.`;
      log('SMS demo notification created.');
      await loadNotifications();
    } catch (e) {
      log('Failed to send SMS demo: ' + e.message);
    }
  }

  function initNav() {
    document.querySelectorAll('nav button').forEach(btn => {
      btn.addEventListener('click', () => switchView(btn.dataset.view));
    });
  }

  function initButtons() {
    document.getElementById('refreshTerminalsBtn').addEventListener('click', loadTerminals);
    document.getElementById('refreshProductsBtn').addEventListener('click', loadProducts);
    document.getElementById('createOrderBtn').addEventListener('click', createTerminalOrder);
    document.getElementById('proceedToPaymentBtn').addEventListener('click', proceedToPaymentAndPay);
    document.getElementById('refreshServiceOrdersBtn').addEventListener('click', loadServiceOrders);
    document.getElementById('refreshNotificationsBtn').addEventListener('click', loadNotifications);
    document.getElementById('sendSmsBtn').addEventListener('click', sendSmsDemo);
    const terminalSel = document.getElementById('terminalSelect');
    terminalSel.addEventListener('change', () => {
      state.currentTerminalId = Number(terminalSel.value || 0) || null;
    });
  }

  document.addEventListener('DOMContentLoaded', () => {
    initNav();
    initButtons();
    loadTerminals();
    loadProducts();
    loadServiceOrders();
    loadNotifications();
    log('Frontend initialized. Make sure backend is running on http://localhost:8080');
  });
})();

