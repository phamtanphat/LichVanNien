// Lich Van Nien — Shared Interactive Mockup Shell & Vector Icon Set (Zero Emojis)
window.LVN_ICONS = {
  back: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M15 18l-6-6 6-6"/></svg>`,
  menu: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M4 7h16M4 12h16M4 17h12"/></svg>`,
  share: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 16V4m0 0l-4 4m4-4l4 4M5 14v5a2 2 0 002 2h10a2 2 0 002-2v-5"/></svg>`,
  today: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="4" y="5" width="16" height="15" rx="3"/><path d="M8 3v4M16 3v4M4 10h16"/><circle cx="12" cy="15" r="1.5" fill="currentColor"/></svg>`,
  month: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M9 10v11M15 10v11"/></svg>`,
  events: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M9 11l3 3 8-8"/><path d="M20 12v6a2 2 0 01-2 2H6a2 2 0 01-2-2V6a2 2 0 012-2h9"/></svg>`,
  settings: `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 01-2.83 2.83l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09a1.65 1.65 0 00-1-1.51 1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09a1.65 1.65 0 001.51-1 1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9c.26.6.85 1 1.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1z"/></svg>`,
  swap: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M7 16V4m0 0L3 8m4-4l4 4M17 8v12m0 0l4-4m-4 4l-4-4"/></svg>`,
  search: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>`,
  plus: `<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>`,
  clock: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>`,
  lock: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="5" y="11" width="14" height="10" rx="2"/><path d="M8 11V7a4 4 0 018 0v4"/></svg>`,
  mic: `<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5 10a7 7 0 0014 0M12 17v4"/></svg>`,
  chevR: `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M9 6l6 6-6 6"/></svg>`,
  spark: `<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 3l2.2 6.8L21 12l-6.8 2.2L12 21l-2.2-6.8L3 12l6.8-2.2z"/></svg>`
};

window.LVN_SCREENS = [];

window.LVN_BOOT = function bootMockupApp(opts) {
  const params = new URLSearchParams(location.search || '');
  const isEmbed = params.get('embed') === '1';
  const initTheme = params.get('theme') || 'giay-do';
  const initFont = params.get('font') || 'inter-modern';
  if (isEmbed && document.body) document.body.classList.add('embed-mode');

  const standaloneId = opts && opts.standaloneId ? String(opts.standaloneId).padStart(2, '0') : null;
  const screens = window.LVN_SCREENS;
  const byId = Object.fromEntries(screens.map(s => [s.id, s]));
  const state = {
    current: standaloneId || (location.hash.replace('#', '') || '01'),
    theme: initTheme,
    font: initFont,
    device: 'phone',
    history: [],
    query: ''
  };
  if (!byId[state.current]) state.current = '01';

  const root = document.getElementById('app');

  function go(id, pushHistory = true) {
    if (!byId[id]) return;
    if (isEmbed && window.parent && window.parent !== window) {
      window.parent.postMessage({ type: 'LVN_NAV', id: id }, '*');
      return;
    }
    if (pushHistory && state.current !== id) state.history.push(state.current);
    state.current = id;
    if (!standaloneId) location.hash = id;
    render();
  }
  function back() {
    if (isEmbed && window.parent && window.parent !== window) {
      window.parent.postMessage({ type: 'LVN_BACK' }, '*');
      return;
    }
    if (state.history.length > 0) {
      state.current = state.history.pop();
      if (!standaloneId) location.hash = state.current;
      render();
    } else if (state.current !== '01') {
      go('01', false);
    }
  }

  function renderSidebar() {
    if (standaloneId) return '';
    const q = state.query.trim().toLowerCase();
    const groups = {};
    screens.forEach(s => {
      if (q && !(s.title.toLowerCase().includes(q) || s.route.toLowerCase().includes(q) || s.cluster.toLowerCase().includes(q) || (`phase ${s.phase}`).includes(q) || s.id.includes(q))) return;
      (groups[s.cluster] ||= []).push(s);
    });
    let html = `<aside class="sidebar">
      <div class="panel-head">
        <h1>${window.LVN_ICONS.today} Lịch Vạn Niên</h1>
        <div class="sub">66 Screens · Phases 02–67 · Interactive UI</div>
        <input id="scrSearch" class="search-box" placeholder="Tìm màn hình, Phase, Route..." value="${state.query.replace(/"/g, '&quot;')}">
      </div>
      <div class="sidebar-list">`;
    Object.entries(groups).forEach(([cluster, list]) => {
      html += `<div class="cluster-lbl">${cluster} (${list.length})</div>`;
      list.forEach(s => {
        html += `<button class="nav-item ${s.id === state.current ? 'active' : ''}" data-go="${s.id}">
          <span class="nav-num tnum">${s.id}</span>
          <span style="flex:1;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${s.title}</span>
          <span class="small muted tnum">P${s.phase}</span>
        </button>`;
      });
    });
    html += `</div></aside>`;
    return html;
  }

  function renderFlowPanel(s) {
    const fromBtns = (s.from || []).map(fid => {
      const t = byId[fid];
      return t ? `<button class="flow-link" data-go="${t.id}"><span>← ${t.id}. ${t.title}</span><span class="small muted">P${t.phase}</span></button>` : `<div class="muted small" style="padding:3px 0">• ${fid}</div>`;
    }).join('');
    const toBtns = (s.to || []).map(tid => {
      const t = byId[tid];
      return t ? `<button class="flow-link" data-go="${t.id}"><span>→ ${t.id}. ${t.title}</span><span class="small muted">P${t.phase}</span></button>` : `<div class="muted small" style="padding:3px 0">• ${tid}</div>`;
    }).join('');

    return `<aside class="flow-panel">
      <div class="panel-head">
        <h1 style="font-size:14px">${window.LVN_ICONS.swap} Flow & Spec Inspector</h1>
        <div class="sub">Screen ${s.id} · Phase ${s.phase} · ${s.cluster}</div>
      </div>
      <div class="flow-body">
        <div class="flow-sec">
          <h3>Route & File</h3>
          <div class="card" style="padding:9px">
            <div class="mono small" style="color:var(--vermilion);word-break:break-all">${s.route}</div>
            <div class="muted small" style="margin-top:4px">${s.summary}</div>
          </div>
        </div>
        <div class="flow-sec">
          <h3>Đi từ đâu vào (Entry Points)</h3>
          ${fromBtns || '<div class="muted small">Điểm khởi chạy gốc</div>'}
        </div>
        <div class="flow-sec">
          <h3>Chuyển tới đâu (Exit Flows)</h3>
          ${toBtns || '<div class="muted small">Màn hình lá (Quay lại màn hình trước)</div>'}
        </div>
        <div class="flow-sec">
          <h3>Quy tắc UI (MASTER.md)</h3>
          <div class="muted small" style="line-height:1.55">
            • 11 Semantic Tokens (0 raw hex)<br>
            • Vector SVG 1.75px (0 emoji)<br>
            • Touch target ≥ 48dp · Floor 10sp<br>
            • Numerals: tabular-nums (tnum)
          </div>
        </div>
      </div>
    </aside>`;
  }

  function renderBottomNav(activeTab) {
    if (!activeTab) return '';
    const tabs = [
      { id: '01', key: 'today', label: 'Hôm nay', icon: window.LVN_ICONS.today },
      { id: '02', key: 'month', label: 'Tháng', icon: window.LVN_ICONS.month },
      { id: '11', key: 'events', label: 'Sự kiện', icon: window.LVN_ICONS.events },
      { id: '05', key: 'settings', label: 'Cài đặt', icon: window.LVN_ICONS.settings }
    ];
    return `<nav class="bottom-nav">${tabs.map(t =>
      `<button class="bnav-btn ${activeTab === t.key ? 'active' : ''}" data-go="${t.id}">${t.icon}<span>${t.label}</span></button>`
    ).join('')}</nav>`;
  }

  function render() {
    document.documentElement.setAttribute('data-theme', state.theme);
    document.documentElement.setAttribute('data-font', state.font);
    const s = byId[state.current];
    const hasTab = !!s.topTab;
    const standaloneBack = standaloneId
      ? `<button class="ctrl-btn" id="btnPrevScr">‹ Screen trước</button><button class="ctrl-btn" id="btnNextScr">Screen sau ›</button>`
      : `<button class="ctrl-btn" id="btnPrevScr">‹ Trước</button><button class="ctrl-btn" id="btnNextScr">Sau ›</button>`;

    root.innerHTML = `<div class="studio-layout ${standaloneId ? 'standalone' : ''}">
      ${renderSidebar()}
      <main class="stage-wrap">
        <header class="stage-bar">
          <div class="stage-title">
            <span class="badge vermilion tnum">Screen ${s.id}/66</span>
            <span class="badge tnum">Phase ${s.phase}</span>
            <span>${s.title}</span>
          </div>
          <div class="ctrl-group">
            ${standaloneBack}
            <button class="ctrl-btn ${state.theme === 'giay-do' ? 'active' : ''}" data-theme-set="giay-do">Giấy Dó</button>
            <button class="ctrl-btn ${state.theme === 'lich-bloc' ? 'active' : ''}" data-theme-set="lich-bloc">Lịch Bloc</button>
            <button class="ctrl-btn ${state.theme === 'muc-dem' ? 'active' : ''}" data-theme-set="muc-dem">Mực Đêm</button>
            <button class="ctrl-btn ${state.device === 'phone' ? 'active' : ''}" data-dev="phone">Phone</button>
            <button class="ctrl-btn ${state.device === 'tablet' ? 'active' : ''}" data-dev="tablet">Tablet</button>
          </div>
        </header>
        <div class="stage-scroll">
          <section class="device-frame ${state.device === 'tablet' ? 'tablet' : ''}" aria-label="${s.title}">
            <div class="status-bar tnum"><span>09:41 · UTC+7</span><span>5G · 100%</span></div>
            ${s.tornEdge ? '<div class="torn-strip"></div>' : ''}
            <div class="screen-body ${hasTab ? '' : 'no-bottom-nav'}">
              ${s.render(window.LVN_ICONS)}
            </div>
            ${renderBottomNav(s.topTab)}
          </section>
        </div>
      </main>
      ${renderFlowPanel(s)}
    </div>`;

    root.querySelectorAll('[data-go]').forEach(el => el.addEventListener('click', () => go(el.getAttribute('data-go'))));
    root.querySelectorAll('[data-back]').forEach(el => el.addEventListener('click', back));
    root.querySelectorAll('[data-theme-set]').forEach(el => el.addEventListener('click', () => {
      state.theme = el.getAttribute('data-theme-set');
      if (isEmbed && window.parent && window.parent !== window) {
        window.parent.postMessage({ type: 'LVN_THEME_CHANGED', theme: state.theme }, '*');
      }
      render();
    }));
    root.querySelectorAll('.seg-btn').forEach(btn => btn.addEventListener('click', () => {
      const parent = btn.parentElement;
      if (parent) parent.querySelectorAll('.seg-btn').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
    }));
    root.querySelectorAll('.pill').forEach(pill => pill.addEventListener('click', () => {
      if (pill.hasAttribute('data-go')) return;
      const parent = pill.parentElement;
      if (parent) parent.querySelectorAll('.pill').forEach(p => p.classList.remove('active'));
      pill.classList.add('active');
    }));
    root.querySelectorAll('.toggle').forEach(t => t.addEventListener('click', (e) => {
      e.stopPropagation();
      t.classList.toggle('on');
    }));
    root.querySelectorAll('[data-dev]').forEach(el => el.addEventListener('click', () => { state.device = el.getAttribute('data-dev'); render(); }));

    const search = document.getElementById('scrSearch');
    if (search) {
      search.focus();
      search.setSelectionRange(search.value.length, search.value.length);
      search.addEventListener('input', e => { state.query = e.target.value; render(); });
    }
    const prevBtn = document.getElementById('btnPrevScr');
    const nextBtn = document.getElementById('btnNextScr');
    if (prevBtn && nextBtn) {
      const idx = screens.findIndex(x => x.id === state.current);
      prevBtn.addEventListener('click', () => go(screens[(idx - 1 + screens.length) % screens.length].id));
      nextBtn.addEventListener('click', () => go(screens[(idx + 1) % screens.length].id));
    }
  }

  window.addEventListener('message', (ev) => {
    if (ev && ev.data && ev.data.type === 'LVN_SET_THEME' && ev.data.theme) {
      state.theme = ev.data.theme;
      render();
    }
    if (ev && ev.data && ev.data.type === 'LVN_SET_FONT' && ev.data.font) {
      state.font = ev.data.font;
      render();
    }
  });
  window.addEventListener('hashchange', () => {
    if (!standaloneId) {
      const h = location.hash.replace('#', '');
      if (byId[h] && h !== state.current) { state.current = h; render(); }
    }
  });
  render();
};
