(function () {
  'use strict';
  const $ = (id) => document.getElementById(id);
  const money = (n) => '$' + Number(n).toFixed(2);
  const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
  const MAX_DAYS = 14;
  let bikes = [];
  let current = null;
  let latestLoad = 0;

  async function getJson(url) {
    const r = await fetch(url);
    if (!r.ok) throw new Error('HTTP ' + r.status);
    return r.json();
  }

  function renderBikes(list) {
    const grid = $('bike-grid');
    if (!list.length) { grid.innerHTML = '<p class="note">No bikes in this category.</p>'; return; }
    grid.innerHTML = list.map((b) =>
      '<article class="card">' +
        '<img src="' + esc(b.image) + '" alt="' + esc(b.name) + '" loading="lazy" width="600" height="400">' +
        '<div class="body"><span class="tag ' + esc(b.category) + '">' + esc(b.category) + '</span>' +
        '<h3>' + esc(b.name) + '</h3><p>' + esc(b.description) + '</p>' +
        '<div class="chips"><span class="chip">' + esc(b.frame) + ' frame</span><span class="chip">' + b.gears + ' speed</span></div>' +
        '<div class="price"><div><b>' + money(b.pricePerDay) + '</b> <small>/ day</small></div>' +
        '<button class="btn" data-id="' + b.id + '">Rent now</button></div></div></article>'
    ).join('');
  }

  function renderGear(list) {
    $('gear-grid').innerHTML = list.map((g) =>
      '<article class="card"><img src="' + esc(g.image) + '" alt="' + esc(g.name) + '" loading="lazy" width="600" height="400">' +
      '<div class="body"><h3>' + esc(g.name) + '</h3><p>' + esc(g.description) + '</p>' +
      '<div class="price"><div><b>' + money(g.pricePerDay) + '</b> <small>/ day</small></div></div></div></article>'
    ).join('');
  }

  async function loadBikes(cat) {
    const load = ++latestLoad;
    try {
      const list = await getJson('api/bikes?category=' + encodeURIComponent(cat));
      if (load !== latestLoad) return; // A newer choice is already on its way.
      bikes = list;
      renderBikes(bikes);
    } catch (e) {
      if (load !== latestLoad) return;
      $('bike-grid').innerHTML = '<p class="note">Sorry, we could not load the bikes. Please try again soon.</p>';
    }
  }

  document.querySelectorAll('.pill').forEach((p) => p.addEventListener('click', () => {
    document.querySelectorAll('.pill').forEach((x) => {
      x.classList.toggle('active', x === p);
      x.setAttribute('aria-pressed', x === p);
    });
    loadBikes(p.dataset.cat);
  }));

  // ----- booking dialog -----
  const dlg = $('booking');
  // en-CA prints yyyy-mm-dd in local time. toISOString is UTC, which is already tomorrow on a US evening.
  const today = () => new Date().toLocaleDateString('en-CA');

  function days() {
    const s = $('b-start').value, e = $('b-end').value;
    if (!s || !e) return 0;
    return Math.round((new Date(e) - new Date(s)) / 86400000) + 1;
  }

  function updateTotal() {
    const d = days();
    const t = $('b-total');
    if (!current || d <= 0) { t.textContent = ''; return; }
    t.textContent = d > MAX_DAYS ? 'Maximum rental is ' + MAX_DAYS + ' days.' :
      d + (d === 1 ? ' day' : ' days') + ' x ' + money(current.pricePerDay) + ' = ' + money(current.pricePerDay * d);
  }

  $('bike-grid').addEventListener('click', (ev) => {
    const btn = ev.target.closest('button[data-id]');
    if (!btn) return;
    current = bikes.find((b) => b.id === Number(btn.dataset.id));
    if (!current) return;
    $('b-title').textContent = 'Book ' + current.name;
    $('b-img').src = current.image; $('b-img').alt = current.name;
    $('b-id').value = current.id;
    $('b-start').min = today(); $('b-end').min = today();
    $('b-start').value = ''; $('b-end').value = '';
    $('b-msg').textContent = ''; $('b-msg').className = 'msg';
    $('b-submit').disabled = false;
    updateTotal();
    dlg.showModal();
  });

  $('b-start').addEventListener('change', () => {
    $('b-end').min = $('b-start').value || today();
    if ($('b-end').value && $('b-end').value < $('b-start').value) $('b-end').value = $('b-start').value;
    updateTotal();
  });
  $('b-end').addEventListener('change', updateTotal);
  $('b-cancel').addEventListener('click', () => dlg.close());

  $('booking-form').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const msg = $('b-msg');
    const form = ev.target;
    $('b-submit').disabled = true;
    msg.className = 'msg'; msg.textContent = 'Booking...';
    try {
      const r = await fetch('api/bookings', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: new URLSearchParams(new FormData(form))
      });
      const data = await r.json();
      if (!r.ok) throw new Error(data.error || 'Booking failed');
      msg.className = 'msg ok';
      msg.textContent = 'Confirmed! Booking #' + data.confirmation + ': ' + data.bikeName + ', ' +
        data.startDate + ' to ' + data.endDate + ', total ' + money(data.totalPrice) + '.';
    } catch (e) {
      msg.className = 'msg err'; msg.textContent = e.message;
      $('b-submit').disabled = false;
    }
  });

  loadBikes('ALL');
  getJson('api/gear').then(renderGear).catch(() => {
    $('gear-grid').innerHTML = '<p class="note">Gear list unavailable right now.</p>';
  });
})();
