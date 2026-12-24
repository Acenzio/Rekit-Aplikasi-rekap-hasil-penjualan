(function () {
  'use strict';

  var KEY = 'rekit.v2';
  var OLD_KEY = 'rekit.v1'; // versi uji coba yang berisi data contoh
  var LOW = 5;
  var MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  var MONTHS_LONG = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
  var DAYS = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];

  var $ = function (s) { return document.querySelector(s); };
  var $$ = function (s) { return Array.prototype.slice.call(document.querySelectorAll(s)); };

  function esc(v) {
    return String(v).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function num(n) { return String(Math.round(n)).replace(/\B(?=(\d{3})+(?!\d))/g, '.'); }
  function rp(n) { return 'Rp ' + num(n); }
  function short(v) {
    if (v <= 0) return '0';
    if (v < 1000) return num(v);
    if (v < 1e6) return Math.round(v / 1000) + 'rb';
    return (v / 1e6).toFixed(1).replace('.', ',') + 'jt';
  }
  function startOfDay(d) { return new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime(); }
  function icon(name, cls) {
    return '<svg class="shrink-0 ' + cls + '" viewBox="0 -960 960 960" fill="currentColor" aria-hidden="true"><path d="' + window.ICONS[name] + '"/></svg>';
  }

  /* ---------- Data ---------- */
  function fresh() {
    return {
      products: [],
      categories: ['Minuman', 'Makanan', 'Snack'],
      cart: {},
      sales: [],
      nextNo: 1001,
<<<<<<< HEAD
      settings: { darkMode: false, hdMode: true, print: true, useStock: true, lowWarn: true, autoDeduct: true, methods: { Cash: true, QRIS: true, Transfer: true } },
=======
      settings: { darkMode: false, print: true, useStock: true, lowWarn: true, autoDeduct: true, methods: { Tunai: true, QRIS: true, Transfer: true } },
>>>>>>> origin/development
      store: { name: 'Kedai Kopi & Roti', address: 'Budi Santoso' },
      account: null,
      remembered: false,
      lastBackup: null
    };
  }
  function read(key) {
    try { return JSON.parse(localStorage.getItem(key)); } catch (e) { return null; }
  }

  var db = read(KEY);
  if (!db || !db.products) {
    db = fresh();
    var old = read(OLD_KEY);
    // Bawa akun dan pengaturan saja; produk dan riwayat mulai kosong.
    if (old) ['settings', 'store', 'account', 'remembered'].forEach(function (k) { if (k in old) db[k] = old[k]; });
  }
  if (!db.settings) db.settings = {};
<<<<<<< HEAD
  if (!db.settings.methods) db.settings.methods = { Cash: true, QRIS: true, Transfer: true };
  if ('Tunai' in db.settings.methods && !('Cash' in db.settings.methods)) {
    db.settings.methods.Cash = db.settings.methods.Tunai;
    delete db.settings.methods.Tunai;
  }
  if (!('useStock' in db.settings)) db.settings.useStock = true;
  if (!('hdMode' in db.settings)) {
    try {
      db.settings.hdMode = localStorage.getItem('rekit_ui_style') !== 'plain';
    } catch (e) {
      db.settings.hdMode = true;
    }
  }
=======
  if (!('useStock' in db.settings)) db.settings.useStock = true;
>>>>>>> origin/development
  if (!db.categories || !db.categories.length) db.categories = ['Minuman', 'Makanan', 'Snack'];
  function save() {
    try { localStorage.setItem(KEY, JSON.stringify(db)); } catch (e) { /* penyimpanan tidak tersedia */ }
  }

  function applyTheme() {
    var dark = !!(db.settings && db.settings.darkMode);
    if (dark) {
      document.documentElement.classList.add('dark');
      document.body.classList.add('dark');
    } else {
      document.documentElement.classList.remove('dark');
      document.body.classList.remove('dark');
    }
    if (window.RekitAndroid && window.RekitAndroid.setDarkMode) {
      window.RekitAndroid.setDarkMode(dark);
    }
<<<<<<< HEAD
    var hd = db.settings ? db.settings.hdMode !== false : (localStorage.getItem('rekit_ui_style') !== 'plain');
    document.documentElement.classList.toggle('ui-plain', !hd);
    try {
      localStorage.setItem('rekit_ui_style', hd ? 'glass' : 'plain');
    } catch (e) {}
=======
>>>>>>> origin/development
  }

  save();
  applyTheme();

  function product(id) {
    for (var i = 0; i < db.products.length; i++) if (db.products[i].id === id) return db.products[i];
    return null;
  }

<<<<<<< HEAD
  var ui = { tab: 'home', period: 'today', category: 'Semua', salesQuery: '', filter: 'Semua', manageQuery: '', method: 'Cash', editId: null, saving: false, deleteArmed: false, picking: false, lastPicking: true, pickQuery: '', reportDate: null, reportMethod: 'Semua', reportQuery: '' };
=======
  var ui = { tab: 'home', period: 'today', category: 'Semua', salesQuery: '', filter: 'Semua', manageQuery: '', method: 'Tunai', editId: null, saving: false, deleteArmed: false, picking: false, lastPicking: true, pickQuery: '', reportDate: null, reportMethod: 'Semua', reportQuery: '' };
>>>>>>> origin/development

  /* ---------- Ringkasan ---------- */
  function range(period, now) {
    var today = startOfDay(now);
    if (period === 'today') return today;
    if (period === 'week') return new Date(now.getFullYear(), now.getMonth(), now.getDate() - 6).getTime();
    return new Date(now.getFullYear(), now.getMonth(), 1).getTime();
  }

  function stats(period) {
    var now = new Date();
    var from = range(period, now);
    var to = startOfDay(now) + 86400000;
    var sales = db.sales.filter(function (s) { return s.ts >= from && s.ts < to; });
    var out = { rev: 0, tx: sales.length, items: 0, top: {}, bars: [], sales: sales };

    if (period === 'today') {
      out.bars = [9, 11, 13, 15, 17, 19].map(function (h) { return { label: (h < 10 ? '0' : '') + h + ':00', v: 0 }; });
    } else if (period === 'week') {
      for (var i = 6; i >= 0; i--) {
        var d = new Date(now.getFullYear(), now.getMonth(), now.getDate() - i);
        out.bars.push({ label: DAYS[d.getDay()], day: d.getDay(), v: 0 });
      }
      // Urutan Sen..Min seperti desain
      out.bars.sort(function (a, b) { return ((a.day + 6) % 7) - ((b.day + 6) % 7); });
    } else {
      out.bars = [1, 2, 3, 4].map(function (w) { return { label: 'Mg ' + w, v: 0 }; });
    }

    sales.forEach(function (s) {
      out.rev += s.total;
      s.items.forEach(function (it) {
        out.items += it.qty;
        out.top[it.name] = (out.top[it.name] || 0) + it.qty;
      });
      var d = new Date(s.ts), idx;
      if (period === 'today') idx = Math.max(0, Math.min(5, Math.floor((d.getHours() - 9) / 2)));
      else if (period === 'week') idx = out.bars.map(function (b) { return b.day; }).indexOf(d.getDay());
      else idx = Math.min(3, Math.ceil(d.getDate() / 7) - 1);
      out.bars[idx].v += s.total;
    });

    // Pertumbuhan dibanding periode sebelumnya
    var prev = 0, prevFrom;
    if (period === 'today') prevFrom = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 1).getTime();
    else if (period === 'week') prevFrom = new Date(now.getFullYear(), now.getMonth(), now.getDate() - 13).getTime();
    else prevFrom = new Date(now.getFullYear(), now.getMonth() - 1, 1).getTime();
    db.sales.forEach(function (s) { if (s.ts >= prevFrom && s.ts < from) prev += s.total; });
    out.growth = prev > 0 ? Math.round((out.rev - prev) / prev * 100) : null;
    return out;
  }

  /* ---------- Beranda ---------- */
  function barChart(bars, max, peak) {
    return bars.map(function (b) {
      var h = b.v > 0 ? Math.max(16, Math.round((b.v / max) * 78)) : 2;
      var on = b === peak;
      return '<div class="flex flex-col items-center justify-end h-full gap-1">' +
        '<span class="text-label-sm tabular-nums ' + (on ? 'text-primary' : 'text-on-surface-variant') + '">' + short(b.v) + '</span>' +
        '<div class="w-full rounded-t-sm ' + (on ? 'bg-primary' : 'bg-secondary-container') + '" style="height:' + h + '%"></div></div>';
    }).join('');
  }

  function lineChart(bars, max, peak) {
    var pts = bars.map(function (b, i) {
      return { x: (i + 0.5) / bars.length * 100, y: 95 - (max > 0 ? b.v / max : 0) * 72, b: b };
    });
    var path = pts.map(function (p, i) { return (i ? 'L' : 'M') + p.x.toFixed(2) + ' ' + p.y.toFixed(2); }).join(' ');
    var area = path + ' L' + pts[pts.length - 1].x.toFixed(2) + ' 100 L' + pts[0].x.toFixed(2) + ' 100 Z';
    return '<div class="relative w-full h-full">' +
      '<svg class="absolute inset-0 w-full h-full text-primary" viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">' +
      '<path class="fill-secondary-container" fill-opacity="0.55" d="' + area + '"/>' +
      '<path d="' + path + '" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linejoin="round" stroke-linecap="round" vector-effect="non-scaling-stroke"/></svg>' +
      pts.map(function (p) {
        var on = p.b === peak;
        return '<span class="absolute rounded-full border-2 border-primary -translate-x-1/2 -translate-y-1/2 ' + (on ? 'w-3 h-3 bg-primary' : 'w-2.5 h-2.5 bg-surface-container-lowest') + '" style="left:' + p.x + '%;top:' + p.y + '%"></span>' +
          '<span class="absolute -translate-x-1/2 -translate-y-full text-label-sm tabular-nums ' + (on ? 'text-primary' : 'text-on-surface-variant') + '" style="left:' + p.x + '%;top:calc(' + p.y + '% - 8px);text-shadow:0 0 2px #fff,0 0 3px #fff,0 0 4px #fff">' + short(p.b.v) + '</span>';
      }).join('') + '</div>';
  }

  function renderHome() {
    var p = ui.period, s = stats(p), now = new Date();
    $('#sum-title').textContent = { today: 'Total Penjualan Hari Ini', week: 'Total Penjualan 7 Hari', month: 'Total Penjualan Bulan Ini' }[p];
    $('#sum-growth').hidden = s.growth === null;
    if (s.growth !== null) $('#sum-growth').textContent = (s.growth >= 0 ? '+' : '') + s.growth + '%';
    $('#sum-rev').textContent = rp(s.rev);
    $('#sum-tx').textContent = num(s.tx) + ' transaksi berhasil dicatat';
    $('#sum-items').textContent = num(s.items) + ' pcs';
    $('#chart-sub').textContent = { today: 'Perolehan per jam hari ini', week: 'Tren penjualan harian minggu ini', month: 'Perolehan mingguan ' + MONTHS_LONG[now.getMonth()] }[p];

    var max = Math.max.apply(null, s.bars.map(function (b) { return b.v; }));
    var peak = null;
    s.bars.forEach(function (b) { if (max > 0 && !peak && b.v === max) peak = b; });
    $('#chart-peak').textContent = peak ? 'Puncak ' + peak.label : 'Belum ada data';
    var line = db.settings.chart === 'line';
    var cols = 'repeat(' + s.bars.length + ', minmax(0, 1fr))';
    $('#chart-bars').style.gridTemplateColumns = line ? 'minmax(0, 1fr)' : cols;
    $('#chart-bars').style.gridTemplateRows = '100%';
    $('#chart-labels').style.gridTemplateColumns = cols;
    // Pada grafik garis, label harus tepat di bawah titiknya.
    $('#chart-labels').style.columnGap = line ? '0' : '';
    $('#chart-bars').innerHTML = line ? lineChart(s.bars, max, peak) : barChart(s.bars, max, peak);
    paintChips('data-chart', line ? 'line' : 'bar');
    $('#chart-labels').innerHTML = s.bars.map(function (b) {
      return '<span class="text-label-sm tabular-nums ' + (b === peak ? 'text-primary' : 'text-on-surface-variant') + '">' + b.label + '</span>';
    }).join('');

    var top = Object.keys(s.top).map(function (n) { return { n: n, q: s.top[n] }; })
      .sort(function (a, b) { return b.q - a.q; }).slice(0, 3);
    $('#top-list').innerHTML = top.length ? top.map(function (t, i) {
      var w = Math.round(t.q / top[0].q * 80);
      return '<div class="flex flex-col gap-1"><div class="flex items-center justify-between gap-gutter-2xs">' +
        '<span class="text-body-md truncate">' + esc(t.n) + '</span>' +
        '<span class="text-label-md text-primary tabular-nums shrink-0">' + num(t.q) + ' terjual</span></div>' +
        '<div class="w-full h-2 rounded-full bg-surface-container-low overflow-hidden"><div class="h-full rounded-full bg-primary" style="width:' + w + '%"></div></div></div>';
    }).join('') : '<p class="text-body-md text-on-surface-variant">Belum ada penjualan pada periode ini.</p>';

    var recent = s.sales.slice().sort(function (a, b) { return b.ts - a.ts; }).map(function (x) {
      var d = new Date(x.ts);
      var time = ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
      if (startOfDay(d) !== startOfDay(now)) time = d.getDate() + ' ' + MONTHS[d.getMonth()] + ' ' + time;
      return { no: x.no, time: time, method: x.method, total: x.total,
        text: x.items.map(function (i) { return i.qty + 'x ' + i.short; }).join(', ') };
    });
    $('#recent-list').innerHTML = recent.length ? recent.slice(0, 5).map(function (r) {
      return '<article class="card p-gutter-sm flex items-center justify-between gap-gutter-sm">' +
        '<div class="flex flex-col gap-0.5 min-w-0"><div class="flex items-center gap-gutter-2xs">' +
        '<span class="font-mono text-mono-md text-on-surface-variant tabular-nums">#RK-' + r.no + '</span>' +
        '<span class="text-label-sm text-on-surface-variant tabular-nums">' + r.time + ' · ' + r.method + '</span></div>' +
        '<span class="text-title-md">' + esc(r.text) + '</span></div>' +
        '<span class="text-title-md text-primary tabular-nums shrink-0">' + rp(r.total) + '</span></article>';
    }).join('') : '<p class="text-body-md text-on-surface-variant">Belum ada transaksi.</p>';
  }

  /* ---------- Laporan ---------- */
  function pad(n) { return ('0' + n).slice(-2); }
  function toIso(d) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); }
  function fromIso(iso) { var a = iso.split('-').map(Number); return new Date(a[0], a[1] - 1, a[2]); }
  function dateLabel(d) { return d.getDate() + ' ' + MONTHS[d.getMonth()] + ' ' + d.getFullYear(); }
  function clock(d) { return pad(d.getHours()) + ':' + pad(d.getMinutes()); }
  // null berarti "hari ini", sehingga tetap benar setelah lewat tengah malam.
  function reportIso() { return ui.reportDate || toIso(new Date()); }

  function setReportDate(iso) {
    ui.reportDate = !iso || iso === toIso(new Date()) ? null : iso;
    renderReport();
  }
  // Dipanggil oleh pemilih tanggal Android.
  window.rekitSetDate = setReportDate;

  function renderReport() {
    var iso = reportIso(), label = dateLabel(fromIso(iso)), q = ui.reportQuery.trim().toLowerCase();
    $('#report-date-label').textContent = label;
    $('#report-date').value = iso;

    var daySales = db.sales.filter(function (s) {
      return toIso(new Date(s.ts)) === iso;
    });

    var totalTx = daySales.length;

    var list = daySales.filter(function (s) {
      return ui.reportMethod === 'Semua' || s.method === ui.reportMethod;
    });

    var grouped = {};
    list.forEach(function (s) {
      s.items.forEach(function (i) {
        if (q && i.name.toLowerCase().indexOf(q) < 0) return;
        var key = i.name;
        if (!grouped[key]) {
          grouped[key] = { name: i.name, totalQty: 0, totalRev: 0, price: i.price, methods: {} };
        }
        grouped[key].totalQty += i.qty;
        grouped[key].totalRev += (i.qty * i.price);

<<<<<<< HEAD
        var m = s.method || 'Cash';
        if (m === 'Tunai') m = 'Cash';
=======
        var m = s.method || 'Tunai';
>>>>>>> origin/development
        if (!grouped[key].methods[m]) {
          grouped[key].methods[m] = { qty: 0, rev: 0 };
        }
        grouped[key].methods[m].qty += i.qty;
        grouped[key].methods[m].rev += (i.qty * i.price);
      });
    });

    var productKeys = Object.keys(grouped).sort(function (a, b) {
      return grouped[b].totalRev - grouped[a].totalRev;
    });

    var displayTotal = productKeys.reduce(function (sum, k) { return sum + grouped[k].totalRev; }, 0);
    var displayItems = productKeys.reduce(function (sum, k) { return sum + grouped[k].totalQty; }, 0);

    $('#history-count').textContent = totalTx + ' transaksi';
    $('#history-total').textContent = rp(displayTotal);

    if (!productKeys.length) {
      var filtered = q || ui.reportMethod !== 'Semua';
      $('#history-list').innerHTML = '<div class="card p-gutter-lg text-center flex flex-col items-center gap-gutter-xs">' +
        icon('receipt_long', 'w-7 h-7 text-on-surface-variant') +
        '<p class="text-title-md">Tidak ada penjualan</p>' +
        '<p class="text-body-md text-on-surface-variant">' + (filtered
          ? 'Tidak ada produk yang cocok pada ' + label + '.'
          : 'Belum ada transaksi tercatat pada ' + label + '.') + '</p>' +
        (ui.reportDate ? '<button type="button" data-report-today class="mt-1 inline-flex items-center justify-center min-h-[36px] px-4 py-1.5 rounded-full bg-secondary-container text-on-secondary-container text-label-md">Lihat Hari Ini</button>' : '') +
        '</div>';
      return;
    }

    var html = '<h2 class="text-label-lg text-on-surface-variant px-1 tabular-nums">Laporan Per Produk · ' + label + ' (' + displayItems + ' terjual)</h2>';

    html += productKeys.map(function (k, idx) {
      var item = grouped[k];
      var methodPills = Object.keys(item.methods).map(function (m) {
        var mInfo = item.methods[m];
        return '<span class="inline-flex items-center px-2.5 py-1 rounded-full bg-secondary-container text-on-secondary-container text-label-sm tabular-nums">' +
          esc(m) + ': ' + mInfo.qty + 'x (' + rp(mInfo.rev) + ')</span>';
      }).join(' ');

      return '<button type="button" data-report-product="' + idx + '" class="card w-full text-left p-gutter-md flex flex-col gap-gutter-xs shadow-sm active:scale-[0.99] transition-all">' +
        '<header class="flex items-start justify-between gap-gutter-2xs w-full">' +
        '<div class="flex flex-col gap-0.5 min-w-0">' +
        '<h3 class="text-title-md font-headline">' + esc(item.name) + '</h3>' +
        '<span class="text-body-md text-on-surface-variant tabular-nums">Total Terjual: ' + item.totalQty + ' item</span></div>' +
        '<div class="flex flex-col items-end gap-0.5 shrink-0">' +
        '<span class="text-title-md text-primary tabular-nums">' + rp(item.totalRev) + '</span>' +
        '<span class="text-label-sm text-primary inline-flex items-center gap-0.5"><span>Detail metode</span>' + icon('expand_more', 'w-4 h-4') + '</span>' +
        '</div></header>' +
        '<div id="report-detail-' + idx + '" hidden class="pt-gutter-2xs border-t border-outline-variant/60 flex flex-col gap-1 w-full">' +
        '<span class="text-label-sm text-on-surface-variant">Rincian Pembayaran:</span>' +
        '<div class="flex flex-wrap gap-1.5">' + methodPills + '</div></div></button>';
    }).join('');

    $('#history-list').innerHTML = html;
  }

  function openDetail(no) {
    var s = db.sales.filter(function (x) { return x.no === no; })[0];
    if (!s) return;
    var d = new Date(s.ts);
    $('#detail-code').textContent = '#RK-' + s.no;
    $('#detail-datetime').textContent = dateLabel(d) + ' · ' + clock(d);
    $('#detail-method').textContent = 'Metode: ' + s.method;
    $('#detail-amount').textContent = rp(s.total);
    $('#detail-items').innerHTML = s.items.map(function (i) {
      return '<div class="py-2.5 flex items-center justify-between gap-gutter-sm"><div class="flex flex-col min-w-0">' +
        '<span class="text-title-md">' + esc(i.name) + '</span>' +
        '<span class="text-body-md text-on-surface-variant tabular-nums">' + i.qty + ' x ' + rp(i.price) + '</span></div>' +
        '<span class="text-title-md tabular-nums shrink-0">' + rp(i.qty * i.price) + '</span></div>';
    }).join('');
    openSheet('#detail-sheet');
  }

  /* ---------- Penjualan ---------- */
  function matches(p, q) {
    q = q.trim().toLowerCase();
    return !q || p.name.toLowerCase().indexOf(q) >= 0 || p.sku.toLowerCase().indexOf(q) >= 0;
  }
  var EMPTY = '<p class="text-body-md text-on-surface-variant text-center py-gutter-lg">Produk tidak ditemukan.</p>';

  function cartLines() {
    return Object.keys(db.cart).map(function (id) {
      return { p: product(Number(id)), qty: db.cart[id] };
    }).filter(function (l) { return l.p && l.qty > 0; });
  }
  function cartTotal() { return cartLines().reduce(function (s, l) { return s + l.qty * l.p.price; }, 0); }
  function clampCart() {
    Object.keys(db.cart).forEach(function (id) {
      var p = product(Number(id));
      if (!p) { delete db.cart[id]; return; }
      var q = db.settings.useStock ? Math.min(db.cart[id], p.stock) : db.cart[id];
      if (q > 0) db.cart[id] = q; else delete db.cart[id];
    });
  }

  function renderCategoryChips() {
    var container = $('#category-chips');
    if (!container) return;
    var items = ['Semua'].concat(db.categories);
    if (items.indexOf(ui.category) < 0) ui.category = 'Semua';
    container.innerHTML = items.map(function (c) {
      var on = c === ui.category;
      return '<button type="button" data-category="' + esc(c) + '" class="chip ' + (on ? 'chip-on' : '') + '" aria-pressed="' + String(on) + '">' + esc(c) + '</button>';
    }).join('');
  }

  function renderCategoryOptions(selected) {
    var sel = $('#f-category');
    if (!sel) return;
    if (!selected || db.categories.indexOf(selected) < 0) selected = db.categories[0] || 'Minuman';
    sel.innerHTML = db.categories.map(function (c) {
      return '<option value="' + esc(c) + '"' + (c === selected ? ' selected' : '') + '>' + esc(c) + '</option>';
    }).join('');
  }

  function renderSales() {
    renderCategoryChips();
    var list = db.products.filter(function (p) {
      return (ui.category === 'Semua' || p.category === ui.category) && matches(p, ui.salesQuery);
    });
    $('#sales-list').innerHTML = list.length ? list.map(saleCard).join('') : emptyProducts();
    renderCartBar();
  }

  function emptyProducts() {
    if (db.products.length) return EMPTY;
    var sub = db.settings.useStock ? 'Tambahkan produk beserta harga dan stoknya di Kelola Produk, lalu catat penjualannya.' : 'Tambahkan produk beserta harganya di Kelola Produk, lalu catat penjualannya.';
    return '<div class="card p-gutter-lg flex flex-col items-center text-center gap-gutter-sm">' +
      '<span class="text-title-md">Belum ada produk</span>' +
      '<span class="text-body-md text-on-surface-variant">' + sub + '</span>' +
      '<button type="button" data-new-product class="btn-primary">Tambah Produk</button></div>';
  }

  function saleCard(p) {
    var qty = db.cart[p.id] || 0;
    var out = db.settings.useStock && p.stock === 0;
    var low = db.settings.useStock && !out && db.settings.lowWarn && p.stock <= LOW;
    var stockText = db.settings.useStock ? (out ? 'Stok Habis' : (low ? 'Sisa ' + p.stock : 'Stok ' + p.stock)) : '';
    var color = out ? 'text-error' : (low ? 'text-warning' : 'text-on-surface-variant');
    var full = db.settings.useStock && qty >= p.stock;
    return '<article class="' + (qty ? 'border-primary' : 'border-outline-variant') + ' bg-surface-container-lowest border rounded-xl p-gutter-sm flex items-center justify-between gap-gutter-sm shadow-sm">' +
      '<div class="flex flex-col gap-0.5 min-w-0"><div class="flex items-center gap-gutter-2xs">' +
      '<span class="font-mono text-mono-md text-on-surface-variant tabular-nums">' + esc(p.sku) + '</span>' +
      (stockText ? '<span class="text-label-sm tabular-nums ' + color + '">' + stockText + '</span>' : '') + '</div>' +
      '<h3 class="text-title-md">' + esc(p.name) + '</h3>' +
      '<span class="text-label-lg text-primary tabular-nums">' + rp(p.price) + '</span></div>' +
      '<div class="flex items-center gap-gutter-2xs shrink-0">' +
      (qty ? '<button type="button" data-dec="' + p.id + '" aria-label="Kurangi ' + esc(p.name) + '" class="step bg-surface-container-low border border-outline-variant">' + icon('remove', 'w-5 h-5') + '</button>' +
        '<span class="w-6 text-center text-title-md tabular-nums">' + qty + '</span>' : '') +
      '<button type="button" data-inc="' + p.id + '"' + (full ? ' disabled' : '') + ' aria-label="Tambah ' + esc(p.name) + '" class="step ' +
      (full ? 'bg-surface-container text-on-surface-variant opacity-50' : 'bg-secondary-container text-on-secondary-container border border-outline-variant') + '">' + icon('add', 'w-5 h-5') + '</button>' +
      '</div></article>';
  }

  function renderPicker() {
    var none = !db.products.length;
    var list = db.products.filter(function (p) { return matches(p, ui.pickQuery); });
    var box = $('#pick-list'), top = box.scrollTop;
    $('#pick-search-wrap').hidden = none;
    box.innerHTML = list.length ? list.map(saleCard).join('') : emptyProducts();
    box.scrollTop = top;
    $('#pay-section').hidden = none;
    $('#confirm-pay-btn').hidden = none;
  }

  // Segarkan tampilan setelah isi keranjang berubah.
  function refreshCart() {
    if (ui.tab === 'sales') renderSales();
    if (ui.picking) renderPicker();
    renderCartBar();
    if (!ui.saving) $('#confirm-pay-btn').disabled = !cartLines().length;
  }

  function openCheckout(picking) {
    closeSheets();
    ui.picking = picking;
    ui.lastPicking = picking;
    ui.pickQuery = '';
    $('#pick-search').value = '';
    $('#checkout-title').textContent = picking ? 'Input Penjualan' : 'Konfirmasi Penjualan';
    $('#picker').hidden = !picking;
    $('#pay-section').hidden = false;
    $('#confirm-pay-btn').hidden = false;
    renderMethods();
    openSheet('#checkout-sheet', true);
    refreshCart();
    $('#pick-list').scrollTop = 0;
  }

  function renderCartBar() {
    var count = cartLines().reduce(function (s, l) { return s + l.qty; }, 0);
    $('#cart-bar').hidden = ui.tab !== 'sales' || count === 0;
    $('#cart-count').textContent = count + ' item';
    $('#cart-total').textContent = rp(cartTotal());
    $('#modal-total').textContent = rp(cartTotal());
  }

  function renderMethods() {
<<<<<<< HEAD
    var on = ['Cash', 'QRIS', 'Transfer'].filter(function (m) { return db.settings.methods[m]; });
=======
    var on = ['Tunai', 'QRIS', 'Transfer'].filter(function (m) { return db.settings.methods[m]; });
>>>>>>> origin/development
    if (on.indexOf(ui.method) < 0) ui.method = on[0];
    $('#pay-methods').innerHTML = on.map(function (m) {
      return '<button type="button" data-method="' + m + '" aria-pressed="' + (m === ui.method) + '" class="min-h-[40px] rounded-md text-label-md ' +
        (m === ui.method ? 'bg-primary text-on-primary' : 'text-on-surface') + '">' + m + '</button>';
    }).join('');
  }

<<<<<<< HEAD
  /* ---------- Popup Transaksi Berhasil & Konfirmasi Hapus ---------- */
  function openSuccessModal(sale, title, msg) {
    if (document.activeElement && document.activeElement.blur) document.activeElement.blur();
    var modal = $('#success-modal');
    if (!modal) { ui.saving = false; return; }
    var titleEl = $('#success-modal-title');
    var text = $('#success-modal-text');
    var againBtn = $('#success-modal-again');
    var vDivider = modal.querySelector('.success-modal-vdivider');

    if (titleEl) titleEl.textContent = title || 'Transaksi Berhasil';
    if (text) {
      if (msg) {
        text.textContent = msg;
      } else if (sale) {
        text.textContent = 'Penjualan ' + rp(sale.total) + ' (' + sale.method + ') berhasil dicatat.';
      } else {
        text.textContent = 'Penjualan berhasil dicatat.';
      }
    }
    if (againBtn) againBtn.hidden = !sale;
    if (vDivider) vDivider.hidden = !sale;

=======
  /* ---------- Popup Transaksi Berhasil ---------- */
  function openSuccessModal(sale) {
    if (document.activeElement && document.activeElement.blur) document.activeElement.blur();
    var modal = $('#success-modal');
    if (!modal) { ui.saving = false; return; }
    var text = $('#success-modal-text');
    if (text && sale) {
      text.textContent = 'Penjualan ' + rp(sale.total) + ' (' + sale.method + ') berhasil dicatat.';
    } else if (text) {
      text.textContent = 'Penjualan berhasil dicatat.';
    }
>>>>>>> origin/development
    modal.hidden = false;
    document.body.style.overflow = 'hidden';
    var okBtn = $('#success-modal-ok');
    if (okBtn) okBtn.focus();
  }

  function closeSuccessModal() {
    var modal = $('#success-modal');
    if (modal) modal.hidden = true;
    document.body.style.overflow = '';
    ui.saving = false;
  }

<<<<<<< HEAD
  var pendingDeleteAction = null;

  function openDeleteModal(title, text, onConfirm) {
    if (document.activeElement && document.activeElement.blur) document.activeElement.blur();
    var modal = $('#delete-modal');
    if (!modal) {
      if (onConfirm) onConfirm();
      return;
    }
    var titleEl = $('#delete-modal-title');
    var textEl = $('#delete-modal-text');
    if (titleEl) titleEl.textContent = title || 'Hapus?';
    if (textEl) textEl.textContent = text || 'Apakah Anda yakin ingin menghapus ini?';
    pendingDeleteAction = onConfirm;
    modal.hidden = false;
    document.body.style.overflow = 'hidden';
    var confirmBtn = $('#delete-modal-confirm');
    if (confirmBtn) confirmBtn.focus();
  }

  function closeDeleteModal() {
    var modal = $('#delete-modal');
    if (modal) modal.hidden = true;
    document.body.style.overflow = '';
    pendingDeleteAction = null;
  }

=======
>>>>>>> origin/development
  function recordAgain() {
    closeSuccessModal();
    if (ui.tab !== 'sales' || ui.lastPicking) {
      openCheckout(true);
    }
  }

  function recordSale() {
    var lines = cartLines();
    if (!lines.length || ui.saving) return;
    ui.saving = true;
    var sale = {
      no: db.nextNo++, ts: Date.now(), method: ui.method, total: cartTotal(),
      items: lines.map(function (l) { return { name: l.p.name, short: l.p.short, sku: l.p.sku, qty: l.qty, price: l.p.price }; })
    };
    db.sales.push(sale);
    if (db.settings.useStock && db.settings.autoDeduct) lines.forEach(function (l) { l.p.stock = Math.max(0, l.p.stock - l.qty); });
    db.cart = {};
    save();
    ui.picking = false;
    renderers[ui.tab]();
    closeSheets();
    openSuccessModal(sale);
  }

  /* ---------- Produk ---------- */
  function badge(stock) {
    if (!db.settings.useStock) return null;
    if (stock === 0) return ['Habis', 'bg-error-container text-on-error-container'];
    if (stock <= LOW && db.settings.lowWarn) return ['Stok Menipis', 'bg-warning-container text-on-warning-container'];
    return ['Stok Aman', 'bg-secondary-container text-on-secondary-container'];
  }
  function renderProducts() {
    $('#product-count').textContent = db.products.length + ' produk terdaftar';
    var filterWrap = $('#product-stock-filters');
    if (filterWrap) filterWrap.hidden = !db.settings.useStock;
    var list = db.products.filter(function (p) {
      var f = !db.settings.useStock || ui.filter === 'Semua' || (ui.filter === 'Menipis' && p.stock > 0 && p.stock <= LOW) || (ui.filter === 'Habis' && p.stock === 0);
      return f && matches(p, ui.manageQuery);
    });
    $('#manage-list').innerHTML = list.length ? list.map(function (p) {
      var b = badge(p.stock);
      var sub = esc(p.category) + (db.settings.useStock ? ' · Stok ' + p.stock : '');
      return '<article class="card p-gutter-md flex flex-col gap-gutter-sm">' +
        '<header class="flex items-start justify-between gap-gutter-2xs"><div class="flex flex-col gap-0.5 min-w-0">' +
        '<div class="flex items-center gap-gutter-2xs"><span class="font-mono text-mono-md text-on-surface-variant tabular-nums">' + esc(p.sku) + '</span>' +
        (b ? '<span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-label-sm ' + b[1] + '">' + b[0] + '</span>' : '') + '</div>' +
        '<h3 class="text-title-md">' + esc(p.name) + '</h3>' +
        '<p class="text-body-md text-on-surface-variant tabular-nums">' + sub + '</p></div>' +
        '<span class="text-title-md text-primary tabular-nums shrink-0">' + rp(p.price) + '</span></header>' +
        '<footer class="flex items-center justify-end pt-gutter-2xs border-t border-outline-variant/60">' +
        '<button type="button" data-edit="' + p.id + '" class="inline-flex items-center justify-center gap-1.5 min-h-[40px] px-4 py-2 rounded-full bg-secondary-container text-on-secondary-container text-label-md">' +
        icon('edit', 'w-4 h-4') + '<span>Ubah Produk</span></button></footer></article>';
    }).join('') : EMPTY;
  }

  function openProduct(p) {
    ui.editId = p ? p.id : null;
    ui.deleteArmed = false;
    renderCategoryOptions(p ? p.category : (db.categories[0] || 'Minuman'));
    $('#product-sheet-title').textContent = p ? 'Ubah Produk' : 'Tambah Produk Baru';
    $('#f-name').value = p ? p.name : '';
    $('#f-category').value = p ? p.category : (db.categories[0] || 'Minuman');
    $('#f-stock').value = p ? p.stock : '';
    $('#f-price').value = p ? p.price : '';
    $('#f-stock-field').hidden = !db.settings.useStock;
    $('#f-stock-wrap').className = db.settings.useStock ? 'grid grid-cols-2 gap-gutter-sm' : 'flex flex-col gap-gutter-sm';
    $('#product-error').textContent = db.settings.useStock ? 'Isi nama produk, stok, dan harga dengan angka bulat yang benar.' : 'Isi nama produk dan harga dengan angka bulat yang benar.';
    $('#delete-btn').hidden = !p;
    $('#delete-btn').textContent = 'Hapus';
    $('#product-error').hidden = true;
    openSheet('#product-sheet');
  }

  function nextSku(category) {
    var prefix = { Minuman: 'MIN', Makanan: 'MAK', Snack: 'SNK' }[category];
    if (!prefix) {
      var clean = category.replace(/[^a-zA-Z0-9]/g, '').toUpperCase();
      prefix = (clean + 'PRD').slice(0, 3);
    }
    var max = 0;
    db.products.forEach(function (p) {
      if (p.sku.indexOf(prefix + '-') === 0) max = Math.max(max, parseInt(p.sku.slice(4), 10) || 0);
    });
    return prefix + '-' + ('0' + (max + 1)).slice(-2);
  }

  /* ---------- Kelola Kategori ---------- */
  var uiCategoryEdit = null;
  var uiCategoryDeleteArmed = null;

  function renderCategories() {
    var list = $('#category-manage-list');
    if (!list) return;
    $('#category-error').hidden = true;
    list.innerHTML = db.categories.map(function (cat) {
      var count = db.products.filter(function (p) { return p.category === cat; }).length;
      var countText = count > 0 ? count + ' produk' : 'Belum ada produk';
<<<<<<< HEAD
=======
      var isArmed = uiCategoryDeleteArmed === cat;
      var fallback = db.categories.filter(function (x) { return x !== cat; })[0] || '';
>>>>>>> origin/development
      return '<div class="p-gutter-md flex items-center justify-between gap-gutter-sm">' +
        '<div class="flex flex-col min-w-0"><span class="text-title-md truncate">' + esc(cat) + '</span>' +
        '<span class="text-body-md text-on-surface-variant tabular-nums">' + countText + '</span></div>' +
        '<div class="flex items-center gap-gutter-xs shrink-0">' +
        '<button type="button" data-edit-cat="' + esc(cat) + '" aria-label="Ubah ' + esc(cat) + '" class="inline-flex items-center justify-center min-h-[36px] px-3 py-1 rounded-full bg-secondary-container text-on-secondary-container text-label-md">' + icon('edit', 'w-4 h-4') + '<span>Ubah</span></button>' +
<<<<<<< HEAD
        '<button type="button" data-del-cat="' + esc(cat) + '" aria-label="Hapus ' + esc(cat) + '" class="inline-flex items-center justify-center min-h-[36px] px-3 py-1 rounded-full bg-error-container text-on-error-container text-label-md">Hapus</button></div></div>';
=======
        '<button type="button" data-del-cat="' + esc(cat) + '" aria-label="Hapus ' + esc(cat) + '" class="inline-flex items-center justify-center min-h-[36px] px-3 py-1 rounded-full bg-error-container text-on-error-container text-label-md">' +
        (isArmed ? (count > 0 ? 'Yakin hapus? (ke ' + esc(fallback) + ')' : 'Yakin hapus?') : 'Hapus') +
        '</button></div></div>';
>>>>>>> origin/development
    }).join('');
  }

  function addCategory(name) {
    name = name.trim();
    $('#category-error').hidden = true;
    if (!name) {
      $('#category-error').textContent = 'Nama kategori tidak boleh kosong.';
      $('#category-error').hidden = false;
      return;
    }
    var exists = db.categories.some(function (c) { return c.toLowerCase() === name.toLowerCase(); });
    if (exists) {
      $('#category-error').textContent = 'Kategori "' + name + '" sudah ada.';
      $('#category-error').hidden = false;
      return;
    }
    db.categories.push(name);
    save();
    $('#new-category-input').value = '';
    renderCategories();
    renderCategoryChips();
  }

  function openEditCategory(cat) {
    uiCategoryEdit = cat;
    $('#edit-category-input').value = cat;
    $('#edit-category-error').hidden = true;
    openSheet('#edit-category-sheet', true);
  }

  function saveEditCategory() {
    var newName = $('#edit-category-input').value.trim();
    var oldName = uiCategoryEdit;
    if (!newName) {
      $('#edit-category-error').textContent = 'Nama kategori tidak boleh kosong.';
      $('#edit-category-error').hidden = false;
      return;
    }
    if (newName.toLowerCase() !== oldName.toLowerCase()) {
      var exists = db.categories.some(function (c) { return c.toLowerCase() === newName.toLowerCase(); });
      if (exists) {
        $('#edit-category-error').textContent = 'Kategori "' + newName + '" sudah ada.';
        $('#edit-category-error').hidden = false;
        return;
      }
    }
    var idx = db.categories.indexOf(oldName);
    if (idx >= 0) db.categories[idx] = newName;
    db.products.forEach(function (p) {
      if (p.category === oldName) p.category = newName;
    });
    if (ui.category === oldName) ui.category = newName;
    save();
    closeSheets();
    renderCategories();
    renderCategoryChips();
    renderProducts();
    if (ui.tab === 'sales') renderSales();
  }

  function deleteCategory(cat) {
    $('#category-error').hidden = true;
    if (db.categories.length <= 1) {
      $('#category-error').textContent = 'Minimal harus ada 1 kategori.';
      $('#category-error').hidden = false;
<<<<<<< HEAD
      return;
    }
    var count = db.products.filter(function (p) { return p.category === cat; }).length;
    var fallback = db.categories.filter(function (x) { return x !== cat; })[0] || '';
    var text = count > 0
      ? 'Apakah Anda yakin ingin menghapus kategori "' + cat + '"? ' + count + ' produk akan dipindahkan ke kategori "' + fallback + '".'
      : 'Apakah Anda yakin ingin menghapus kategori "' + cat + '"?';

    openDeleteModal('Hapus Kategori?', text, function () {
      db.categories = db.categories.filter(function (c) { return c !== cat; });
      db.products.forEach(function (p) {
        if (p.category === cat) p.category = fallback;
      });
      if (ui.category === cat) ui.category = 'Semua';
      save();
      renderCategories();
      renderCategoryChips();
      renderProducts();
      if (ui.tab === 'sales') renderSales();
      openSuccessModal(null, 'Berhasil Dihapus', 'Kategori "' + cat + '" berhasil dihapus.');
    });
=======
      uiCategoryDeleteArmed = null;
      return;
    }
    if (uiCategoryDeleteArmed !== cat) {
      uiCategoryDeleteArmed = cat;
      renderCategories();
      return;
    }
    uiCategoryDeleteArmed = null;
    db.categories = db.categories.filter(function (c) { return c !== cat; });
    var fallback = db.categories[0];
    db.products.forEach(function (p) {
      if (p.category === cat) p.category = fallback;
    });
    if (ui.category === cat) ui.category = 'Semua';
    save();
    renderCategories();
    renderCategoryChips();
    renderProducts();
    if (ui.tab === 'sales') renderSales();
>>>>>>> origin/development
  }

  function saveProduct() {
    var name = $('#f-name').value.trim();
    var stockRaw = $('#f-stock').value, priceRaw = $('#f-price').value;
    var price = Number(priceRaw);
    var whole = function (n) { return n >= 0 && n <= 1e9 && Math.floor(n) === n; };
    var stock = db.settings.useStock ? Number(stockRaw) : (ui.editId && product(ui.editId) ? product(ui.editId).stock : 0);
    var validStock = !db.settings.useStock || (stockRaw !== '' && whole(stock));
    if (!name || !validStock || priceRaw === '' || !whole(price)) {
      $('#product-error').hidden = false;
      return;
    }
    var data = { name: name, short: name, category: $('#f-category').value, stock: stock, price: price };
    if (ui.editId) {
      var p = product(ui.editId);
      if (p.name === name) data.short = p.short;
      Object.assign(p, data);
    } else {
      db.products.push(Object.assign({ id: Date.now(), sku: nextSku(data.category) }, data));
    }
    clampCart();
    save();
    closeSheets();
    renderProducts();
  }

  /* ---------- Pengaturan ---------- */
  function setSwitch(el, on) { el.setAttribute('aria-checked', String(!!on)); }
  function renderSettings() {
    applyTheme();
    $('#store-name').textContent = db.store.name;
    $('#store-address').textContent = db.store.address || 'Nama belum diisi';
    $$('[data-setting]').forEach(function (el) { setSwitch(el, db.settings[el.dataset.setting]); });
    $$('[data-method-switch]').forEach(function (el) { setSwitch(el, db.settings.methods[el.dataset.methodSwitch]); });
<<<<<<< HEAD
    var hdDesc = $('#ui-style-desc');
    if (hdDesc) {
      var hdOn = db.settings ? db.settings.hdMode !== false : (localStorage.getItem('rekit_ui_style') !== 'plain');
      hdDesc.textContent = hdOn ? 'HD aktif · efek blur & animasi penuh' : 'Normal aktif · tanpa blur & lebih ringan';
    }
    var subSettings = $('#stock-sub-settings');
    if (subSettings) subSettings.hidden = !db.settings.useStock;
    var names = { Cash: 'Cash', QRIS: 'QRIS', Transfer: 'Transfer Bank' };
=======
    var subSettings = $('#stock-sub-settings');
    if (subSettings) subSettings.hidden = !db.settings.useStock;
    var names = { Tunai: 'Tunai', QRIS: 'QRIS', Transfer: 'Transfer Bank' };
>>>>>>> origin/development
    $('#methods-desc').textContent = Object.keys(names).filter(function (m) { return db.settings.methods[m]; }).map(function (m) { return names[m]; }).join(', ');
    var t = 'Belum pernah dicadangkan';
    if (db.lastBackup) {
      var d = new Date(db.lastBackup);
      var day = startOfDay(d) === startOfDay(new Date()) ? 'hari ini' : d.getDate() + ' ' + MONTHS[d.getMonth()];
      t = 'Terakhir dicadangkan ' + day + ', ' + ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
    }
    $('#backup-desc').textContent = t;
  }

  // Dipanggil setelah berkas cadangan benar-benar tersimpan.
  window.rekitBackupDone = function () {
    db.lastBackup = Date.now();
    save();
    renderSettings();
  };

  function backup() {
    var json = JSON.stringify({ toko: db.store, produk: db.products, penjualan: db.sales }, null, 2);
    if (window.RekitAndroid) {
      window.RekitAndroid.saveBackup(json);
      return;
    }
    var a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob([json], { type: 'application/json' }));
    a.download = 'rekit-cadangan.json';
    a.click();
    window.rekitBackupDone();
  }

  /* ---------- Navigasi ---------- */
  var renderers = { home: renderHome, sales: renderSales, products: renderProducts, report: renderReport, settings: renderSettings };

  function paintChips(attr, value) {
    $$('[' + attr + ']').forEach(function (c) {
      var on = c.getAttribute(attr) === value;
      c.classList.toggle('chip-on', on);
      c.setAttribute('aria-pressed', String(on));
    });
  }

  function showTab(tab) {
    ui.tab = tab;
    ['home', 'sales', 'products', 'report', 'settings'].forEach(function (t) { $('#tab-' + t).hidden = t !== tab; });
    $$('[data-tab]').forEach(function (b) {
      var on = b.dataset.tab === tab;
      b.classList.toggle('nav-on', on);
      if (on) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current');
      b.querySelector('.nav-pill').innerHTML = icon(b.dataset.icon + (on ? '-fill' : ''), 'w-5 h-5');
    });
    var d = new Date();
    $$('.date-text').forEach(function (e) { e.textContent = d.getDate() + ' ' + MONTHS[d.getMonth()]; });
    renderers[tab]();
    renderCartBar();
    window.scrollTo(0, 0);
  }

  function openSheet(id, keep) { if (!keep) closeSheets(); $(id).hidden = false; document.body.style.overflow = 'hidden'; }
  function closeSheets() {
    $$('.sheet').forEach(function (s) { s.hidden = true; });
    document.body.style.overflow = '';
    ui.picking = false;
    uiCategoryDeleteArmed = null;
    $('#confirm-pay-btn').disabled = false;
    renderCartBar();
  }

  function enterApp() {
    $('#screen-login').hidden = true;
    $('#app').hidden = false;
    showTab('home');
  }
  function showLogin() {
    closeSheets();
    var sm = $('#success-modal');
    if (sm) sm.hidden = true;
    ui.saving = false;
    $('#app').hidden = true;
    $('#screen-login').hidden = false;
    setMode('login');
    window.scrollTo(0, 0);
  }

  /* ---------- Masuk / Daftar ---------- */
  var mode = 'login';
  function setMode(m) {
    mode = m;
    var login = m === 'login';
    $('#login-form').hidden = !login;
    $('#register-form').hidden = login;
    $('#google-label').textContent = login ? 'Lanjutkan dengan Google' : 'Daftar dengan Google';
    $('#switch-prompt').textContent = login ? 'Belum mendaftarkan akun?' : 'Sudah punya akun Rekit?';
    $('#switch-btn').textContent = login ? 'Daftar Sekarang' : 'Masuk di Sini';
    $('#login-error').hidden = true;
    $('#register-error').hidden = true;
    $('#forgot-notice').hidden = true;
  }
  // Pengaman ringan untuk akun lokal, bukan autentikasi server.
  function hash(s) {
    var h = 2166136261;
    for (var i = 0; i < s.length; i++) { h ^= s.charCodeAt(i); h = Math.imul(h, 16777619); }
    return (h >>> 0).toString(16);
  }
  function signIn(remember) {
    db.remembered = remember;
    save();
    enterApp();
  }
  function fail(sel, msg) { $(sel).textContent = msg; $(sel).hidden = false; }

  $('#login-form').addEventListener('submit', function (e) {
    e.preventDefault();
    var id = $('#login-identity').value.trim().toLowerCase(), pw = $('#login-password').value;
    $('#forgot-notice').hidden = true;
    if (!id || !pw) return fail('#login-error', 'Mohon isi email/nomor HP dan kata sandi terlebih dahulu.');
    var demo = id === 'kasir@kedaikopi.id' && pw === 'rekit2026';
    var own = db.account && db.account.id === id && db.account.pw === hash(pw);
    if (!demo && !own) return fail('#login-error', 'Email/nomor HP atau kata sandi salah.');
    signIn($('#remember').checked);
  });
  $('#register-form').addEventListener('submit', function (e) {
    e.preventDefault();
    var store = $('#reg-store').value.trim(), id = $('#reg-identity').value.trim().toLowerCase(), pw = $('#reg-password').value;
    if (!store || !id || !pw) return fail('#register-error', 'Mohon lengkapi nama toko, email/nomor HP, dan kata sandi.');
    if (pw.length < 6) return fail('#register-error', 'Kata sandi minimal 6 karakter.');
    db.account = { id: id, pw: hash(pw) };
    db.store = { name: store, address: '' };
    $('#login-identity').value = id;
    $('#login-password').value = '';
    $('#register-form').reset();
    signIn(true);
  });
  $('#google-btn').addEventListener('click', function () { signIn($('#remember').checked); });
  $('#switch-btn').addEventListener('click', function () { setMode(mode === 'login' ? 'register' : 'login'); });
  $('#forgot-btn').addEventListener('click', function () { $('#login-error').hidden = true; $('#forgot-notice').hidden = false; });

  /* ---------- Event ---------- */
  document.addEventListener('click', function (e) {
    var t = e.target.closest('button');
    if (!t) {
      if (e.target.classList.contains('sheet') && !ui.saving) closeSheets();
      return;
    }
    var d = t.dataset;
    if (d.togglePw) {
      var input = document.getElementById(d.togglePw), hidden = input.type === 'password';
      input.type = hidden ? 'text' : 'password';
      t.innerHTML = icon(hidden ? 'visibility_off' : 'visibility', 'w-5 h-5');
      t.setAttribute('aria-label', hidden ? 'Sembunyikan kata sandi' : 'Tampilkan kata sandi');
    } else if (d.tab) {
      showTab(d.tab);
    } else if (d.period) {
      ui.period = d.period; paintChips('data-period', d.period); renderHome();
    } else if (d.category) {
      ui.category = d.category; paintChips('data-category', d.category); renderSales();
    } else if (d.filter) {
      ui.filter = d.filter; paintChips('data-filter', d.filter); renderProducts();
    } else if (d.inc) {
      var p = product(Number(d.inc));
      if (p && (!db.settings.useStock || (db.cart[p.id] || 0) < p.stock)) { db.cart[p.id] = (db.cart[p.id] || 0) + 1; save(); refreshCart(); }
    } else if (d.dec) {
      var id = Number(d.dec);
      db.cart[id] -= 1;
      if (db.cart[id] <= 0) delete db.cart[id];
      save(); refreshCart();
    } else if (d.chart) {
      db.settings.chart = d.chart; save(); renderHome();
    } else if (d.dateShift) {
      var day = fromIso(reportIso());
      day.setDate(day.getDate() + Number(d.dateShift));
      setReportDate(toIso(day));
    } else if (t.hasAttribute('data-report-today')) {
      setReportDate(null);
    } else if (d.reportMethod) {
      ui.reportMethod = d.reportMethod; paintChips('data-report-method', d.reportMethod); renderReport();
    } else if (d.reportProduct != null) {
      var detail = $('#report-detail-' + d.reportProduct);
      if (detail) detail.hidden = !detail.hidden;
    } else if (d.sale) {
      openDetail(Number(d.sale));
    } else if (t.hasAttribute('data-input-sale')) {
      openCheckout(true);
    } else if (t.hasAttribute('data-new-product')) {
      closeSheets(); showTab('products'); openProduct(null);
    } else if (d.edit) {
      openProduct(product(Number(d.edit)));
    } else if (d.method) {
      ui.method = d.method; renderMethods();
    } else if (d.editCat) {
      openEditCategory(d.editCat);
    } else if (d.delCat) {
      deleteCategory(d.delCat);
    } else if (d.setting) {
      db.settings[d.setting] = !db.settings[d.setting];
      clampCart();
      save();
      applyTheme();
      renderSettings();
      if (ui.tab === 'sales') renderSales();
      if (ui.tab === 'products') renderProducts();
      if (ui.tab === 'home') renderHome();
    } else if (d.methodSwitch) {
      var m = db.settings.methods, k = d.methodSwitch;
      var active = Object.keys(m).filter(function (x) { return m[x]; }).length;
      if (!(m[k] && active === 1)) { m[k] = !m[k]; save(); renderSettings(); }
    } else if (t.hasAttribute('data-close')) {
      if (!ui.saving) closeSheets();
    }
  });

  $('#categories-btn').addEventListener('click', function () { renderCategories(); openSheet('#categories-sheet'); });
  $('#add-category-form').addEventListener('submit', function (e) { e.preventDefault(); addCategory($('#new-category-input').value); });
  $('#edit-category-form').addEventListener('submit', function (e) { e.preventDefault(); saveEditCategory(); });
  $('#sales-search').addEventListener('input', function (e) { ui.salesQuery = e.target.value; renderSales(); });
  $('#manage-search').addEventListener('input', function (e) { ui.manageQuery = e.target.value; renderProducts(); });
  $('#history-search').addEventListener('input', function (e) { ui.reportQuery = e.target.value; renderReport(); });
  $('#date-btn').addEventListener('click', function () {
    if (window.RekitAndroid) { window.RekitAndroid.pickDate(reportIso()); return; }
    var input = $('#report-date');
    if (input.showPicker) input.showPicker();
  });
  $('#report-date').addEventListener('change', function (e) { if (e.target.value) setReportDate(e.target.value); });
  $('#save-sale-btn').addEventListener('click', function () { openCheckout(false); });
  $('#pick-search').addEventListener('input', function (e) { ui.pickQuery = e.target.value; renderPicker(); });
  $('#confirm-pay-btn').addEventListener('click', recordSale);
  var successAgainBtn = $('#success-modal-again');
  if (successAgainBtn) successAgainBtn.addEventListener('click', recordAgain);
  var successOkBtn = $('#success-modal-ok');
  if (successOkBtn) successOkBtn.addEventListener('click', closeSuccessModal);
<<<<<<< HEAD
  var deleteCancelBtn = $('#delete-modal-cancel');
  if (deleteCancelBtn) deleteCancelBtn.addEventListener('click', closeDeleteModal);
  var deleteConfirmBtn = $('#delete-modal-confirm');
  if (deleteConfirmBtn) {
    deleteConfirmBtn.addEventListener('click', function () {
      var action = pendingDeleteAction;
      closeDeleteModal();
      if (action) action();
    });
  }
  $('#add-btn').addEventListener('click', function () { openProduct(null); });
  $('#product-form').addEventListener('submit', function (e) { e.preventDefault(); saveProduct(); });
  $('#delete-btn').addEventListener('click', function () {
    var p = product(ui.editId);
    var pName = p ? p.name : 'produk ini';
    openDeleteModal('Hapus Produk?', 'Apakah Anda yakin ingin menghapus "' + pName + '"?', function () {
      db.products = db.products.filter(function (x) { return x.id !== ui.editId; });
      clampCart(); save(); closeSheets(); renderProducts();
      openSuccessModal(null, 'Berhasil Dihapus', 'Produk "' + pName + '" berhasil dihapus.');
    });
=======
  $('#add-btn').addEventListener('click', function () { openProduct(null); });
  $('#product-form').addEventListener('submit', function (e) { e.preventDefault(); saveProduct(); });
  $('#delete-btn').addEventListener('click', function () {
    if (!ui.deleteArmed) { ui.deleteArmed = true; this.textContent = 'Yakin hapus?'; return; }
    db.products = db.products.filter(function (p) { return p.id !== ui.editId; });
    clampCart(); save(); closeSheets(); renderProducts();
>>>>>>> origin/development
  });
  $('#methods-row').addEventListener('click', function () { openSheet('#methods-sheet'); });
  $('#edit-profile-btn').addEventListener('click', function () {
    $('#p-name').value = db.store.name;
    $('#p-address').value = db.store.address;
    openSheet('#profile-sheet');
  });
  $('#profile-form').addEventListener('submit', function (e) {
    e.preventDefault();
    var name = $('#p-name').value.trim();
    if (name) db.store.name = name;
    db.store.address = $('#p-address').value.trim();
    save(); closeSheets(); renderSettings();
  });
  $('#backup-row').addEventListener('click', backup);
  $('#logout-btn').addEventListener('click', function () { db.remembered = false; save(); showLogin(); });

  // Tombol kembali Android. Mengembalikan true bila sudah ditangani di sini.
  window.rekitBack = function () {
<<<<<<< HEAD
    var dm = $('#delete-modal');
    if (dm && !dm.hidden) { closeDeleteModal(); return true; }
=======
>>>>>>> origin/development
    var sm = $('#success-modal');
    if (sm && !sm.hidden) { closeSuccessModal(); return true; }
    if ($$('.sheet').some(function (s) { return !s.hidden; })) { if (!ui.saving) closeSheets(); return true; }
    if (!$('#app').hidden && ui.tab !== 'home') { showTab('home'); return true; }
    if ($('#app').hidden && mode === 'register') { setMode('login'); return true; }
    return false;
  };

  // Sembunyikan navigasi saat papan ketik muncul.
  var fullHeight = window.innerHeight, fullWidth = window.innerWidth;
  window.addEventListener('resize', function () {
    if (window.innerWidth !== fullWidth) { fullWidth = window.innerWidth; fullHeight = window.innerHeight; }
    fullHeight = Math.max(fullHeight, window.innerHeight);
    var typing = document.activeElement && /^(text|search|number|password)$/.test(document.activeElement.type);
    document.body.classList.toggle('kb-open', !!typing && window.innerHeight < fullHeight * 0.75);
  });

  /* ---------- Mulai ---------- */
  $$('i[data-i]').forEach(function (el) {
    el.outerHTML = icon(el.dataset.i, el.className);
  });
  paintChips('data-period', ui.period);
  paintChips('data-category', ui.category);
  paintChips('data-filter', ui.filter);
  paintChips('data-report-method', ui.reportMethod);
  clampCart();
  if (db.remembered) enterApp(); else showLogin();
})();
