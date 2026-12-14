// Lich Van Nien — Calm Heritage Editorial Screens 01..22 (Phases 02..23)
window.LVN_SCREENS.push(
  {
    id: '01', phase: '02', slug: '01-today', title: 'Hôm nay',
    route: 'TopDestination.Today', cluster: '01. Lịch cốt lõi', topTab: 'today', tornEdge: true,
    from: ['61', '02', '11', '05', '21'], to: ['03', '04', '06', '07', '08', '09', '10', '25'],
    summary: 'Tờ lịch xé giấy dó tối giản, thoáng mắt trên lưới 12×24 với 1 tâm điểm ngày Dương lớn.',
    render: (ic) => `
      <div class="row-between" style="margin-bottom:8px">
        <button class="icon-btn" data-go="10" title="Tiện ích">${ic.menu}</button>
        <div style="text-align:center">
          <div class="xs muted tnum" style="letter-spacing:.12em;font-weight:600">THÁNG 12 · 2026</div>
          <div class="small" style="font-weight:600;color:var(--vermilion);margin-top:2px">Thứ Tư</div>
        </div>
        <button class="icon-btn" data-go="59" title="Chia sẻ">${ic.share}</button>
      </div>
      <div style="text-align:center;padding:24px 0 18px;cursor:pointer" data-go="03">
        <div class="serif tnum" style="font-size:104px;line-height:0.9;font-weight:700;color:var(--vermilion);letter-spacing:-0.02em">09</div>
        <div class="muted" style="margin-top:14px;font-size:13px">Hoàng Đạo · Tiết Đại Tuyết</div>
      </div>
      <div class="card interactive" data-go="03">
        <div class="row-between">
          <div>
            <div class="xs muted">Âm lịch</div>
            <div class="serif tnum" style="font-size:26px;font-weight:600;margin-top:2px">01 / 11 <span style="font-size:15px;color:var(--vermilion);font-weight:500">Bính Ngọ</span></div>
          </div>
          <div style="text-align:right" class="small muted">
            <div style="color:var(--ink);font-weight:600">Ngày Giáp Tý</div>
            <div style="margin-top:2px">Trực Kiến</div>
          </div>
        </div>
      </div>
      <div class="card interactive" data-go="07">
        <div class="row-between" style="margin-bottom:10px">
          <span class="small" style="font-weight:600">Giờ tốt hôm nay</span>
          <span class="xs" style="color:var(--vermilion);font-weight:600">Xem 12 giờ ›</span>
        </div>
        <div class="muted tnum" style="font-size:13px;line-height:1.7">
          Tý (23-01) · Sửu (01-03) · Mão (05-07)<br>
          <strong style="color:var(--vermilion)">Ngọ (11-13)</strong> · Thân (15-17) · Dậu (17-19)
        </div>
      </div>
      <div style="padding:14px 10px 6px;text-align:center;cursor:pointer" data-go="25">
        <div class="serif" style="font-style:italic;font-size:15px;line-height:1.65;color:var(--ink)">“Đi một ngày đàng, học một sàng khôn.”</div>
        <div class="xs muted" style="margin-top:6px">Tục ngữ Việt Nam</div>
      </div>`
  },
  {
    id: '02', phase: '03', slug: '02-month', title: 'Lịch tháng',
    route: 'TopDestination.Month', cluster: '01. Lịch cốt lõi', topTab: 'month',
    from: ['01', '04', '08', '09', '21'], to: ['03', '04', '08', '09', '12', '13', '21'],
    summary: 'Lịch tháng song lịch thoáng mắt, lược bỏ khung viền thừa, tập trung vào ngày đang chọn.',
    render: (ic) => {
      const cells = [
        { s: 30, l: '22', dim: 1 }, { s: 1, l: '23', g: 1 }, { s: 2, l: '24' }, { s: 3, l: '25', g: 1 }, { s: 4, l: '26' }, { s: 5, l: '27' }, { s: 6, l: '28', sun: 1 },
        { s: 7, l: '29', g: 1 }, { s: 8, l: '30' }, { s: 9, l: '1/11', sel: 1, g: 1, redL: 1 }, { s: 10, l: '2' }, { s: 11, l: '3', g: 1 }, { s: 12, l: '4' }, { s: 13, l: '5', sun: 1 },
        { s: 14, l: '6' }, { s: 15, l: '7', g: 1 }, { s: 16, l: '8' }, { s: 17, l: '9' }, { s: 18, l: '10', g: 1 }, { s: 19, l: '11' }, { s: 20, l: '12', sun: 1 },
        { s: 21, l: '13', g: 1 }, { s: 22, l: '14' }, { s: 23, l: '15', redL: 1, g: 1 }, { s: 24, l: '16' }, { s: 25, l: '17' }, { s: 26, l: '18' }, { s: 27, l: '19', sun: 1 }
      ];
      return `
      <div class="app-bar">
        <div style="cursor:pointer" data-go="09">
          <h2 class="app-bar-title tnum">Tháng 12, 2026</h2>
          <div class="xs muted">Tháng 10 – 11 Âm · Bính Ngọ</div>
        </div>
        <div class="row">
          <button class="icon-btn" data-go="04" title="Đổi ngày">${ic.swap}</button>
          <button class="icon-btn" data-go="21" title="Tìm kiếm">${ic.search}</button>
        </div>
      </div>
      <div class="card" style="padding:14px 10px">
        <div class="cal-grid">
          ${['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'].map((d, i) => `<div class="cal-dow" style="${i === 6 ? 'color:var(--vermilion)' : ''}">${d}</div>`).join('')}
          ${cells.map(c => `<div class="cal-cell ${c.dim ? 'dim' : ''} ${c.sel ? 'sel' : ''}" data-go="03">
            <div class="s tnum" style="${c.sun && !c.sel ? 'color:var(--vermilion)' : ''}">${c.s}</div>
            <div class="l tnum" style="${c.redL && !c.sel ? 'color:var(--vermilion);font-weight:600' : ''}">${c.l}</div>
            <div style="height:6px;display:flex;justify-content:center;align-items:center;margin-top:2px">
              ${c.g ? `<span class="dot" style="background:${c.sel ? 'var(--paper)' : 'var(--jade)'}"></span>` : ''}
            </div>
          </div>`).join('')}
        </div>
      </div>
      <div class="card">
        <div class="row-between">
          <div>
            <div style="font-size:15px;font-weight:600">Thứ Tư, 09/12</div>
            <div class="small muted">01/11 Bính Ngọ · Hoàng Đạo</div>
          </div>
          <button class="cta sm" data-go="03">Chi tiết ›</button>
        </div>
        <div class="divider"></div>
        <div class="list-row" data-go="13">
          <div><div class="body" style="font-weight:500">Thắp hương Mùng 1 Âm</div><div class="xs muted">07:00 · Lặp hằng tháng</div></div>
          ${ic.chevR}
        </div>
      </div>
      <div class="row" style="justify-content:center;gap:14px;padding-top:4px">
        <button class="cta subtle sm" data-go="08">Xem tuần</button>
        <button class="cta subtle sm" data-go="09">Xem năm</button>
        <button class="cta subtle sm" data-go="12">+ Sự kiện</button>
      </div>`;
    }
  },
  {
    id: '03', phase: '04', slug: '03-day-detail', title: 'Chi tiết ngày',
    route: 'DayDetailDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '02', '04', '06', '08', '21', '34'], to: ['04', '07', '18', '34'],
    summary: 'Chi tiết ngày phân tầng nhẹ nhàng: Hero Âm–Dương, tóm tắt Nên/Tránh và mở rộng theo nhu cầu.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <div style="text-align:center"><div class="small" style="font-weight:600">Thứ Tư, 09/12/2026</div><div class="xs muted">Chi tiết ngày</div></div>
        <button class="icon-btn" data-go="04">${ic.swap}</button>
      </div>
      <div class="card hero">
        <svg width="36" height="36" viewBox="0 0 42 42" style="margin-bottom:8px">
          <circle cx="21" cy="21" r="17" fill="none" stroke="var(--gold)" stroke-width="1.5"/>
          <path d="M21 4 A17 17 0 0 1 21 38 A11 17 0 0 0 21 4 Z" fill="var(--gold)" opacity="0.85"/>
        </svg>
        <div class="serif tnum" style="font-size:30px;font-weight:600;color:var(--vermilion)">01 / 11 Bính Ngọ</div>
        <div class="muted" style="margin-top:4px">Ngày Giáp Tý · Hoàng Đạo Thanh Long</div>
      </div>
      <div class="card">
        <div class="list-row"><span>Nạp Âm</span><strong>Hải Trung Kim (Hành Kim)</strong></div>
        <div class="list-row"><span>Trực & Tiết khí</span><strong>Trực Kiến · Đại Tuyết</strong></div>
        <div class="list-row"><span>Xuất hành</span><strong>Hỷ Đông Bắc · Tài Đông Nam</strong></div>
        <div class="list-row" data-go="07"><span>6 Giờ Hoàng Đạo</span><span style="color:var(--vermilion);font-weight:600">Tý, Sửu, Mão... ›</span></div>
      </div>
      <div class="card">
        <div class="card-title"><span>Nhị Thập Bát Tú · Sao Tốt / Xấu</span><span class="tag jade">Kiết</span></div>
        <div class="body muted">Sao Phòng Nhật Thố — Thuận lợi cho khởi công, cưới hỏi, giao dịch.</div>
        <div class="divider"></div>
        <div class="row-between small"><span style="color:var(--jade)">Cát tinh: 6 sao</span><span style="color:var(--seal)">Hung tinh: 3 sao</span></div>
      </div>
      <div class="grid-2">
        <button class="cta subtle" data-go="18">Ghi chú ngày</button>
        <button class="cta" data-go="34">Chọn ngày tốt</button>
      </div>`
  },
  {
    id: '04', phase: '05', slug: '04-convert', title: 'Đổi ngày',
    route: 'ConvertDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '02', '03', '10', 'Shortcut CONVERT'], to: ['03', '02'],
    summary: 'Đổi ngày tức thì không cần nút bấm xác nhận, bố cục sạch 2 khối Nhập → Kết quả.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Đổi ngày</h2>
        <div style="width:42px"></div>
      </div>
      <div class="seg">
        <button class="seg-btn active">Âm ↔ Dương</button>
        <button class="seg-btn">Khoảng cách</button>
        <button class="seg-btn">Can Chi</button>
      </div>
      <div class="card">
        <div class="row-between" style="margin-bottom:14px">
          <span class="small muted" style="font-weight:600">Âm lịch → Dương lịch</span>
          <button class="cta subtle sm">${ic.swap} Đảo chiều</button>
        </div>
        <div class="grid-3">
          <div><div class="xs muted" style="margin-bottom:4px">Ngày</div><div class="input-mock tnum" style="text-align:center;font-weight:600">15</div></div>
          <div><div class="xs muted" style="margin-bottom:4px">Tháng</div><div class="input-mock tnum" style="text-align:center;font-weight:600">06</div></div>
          <div><div class="xs muted" style="margin-bottom:4px">Năm</div><div class="input-mock tnum" style="text-align:center;font-weight:600">2025</div></div>
        </div>
        <div class="row-between" style="margin-top:16px">
          <div><div class="small" style="font-weight:600">Tháng nhuận</div><div class="xs muted">Năm 2025 có nhuận tháng 6</div></div>
          <div class="toggle on"></div>
        </div>
      </div>
      <div class="card hero">
        <div class="xs muted">Kết quả Dương lịch</div>
        <div class="serif tnum" style="font-size:28px;font-weight:600;color:var(--vermilion);margin:8px 0 4px">Thứ Sáu, 08/08/2025</div>
        <div class="small muted">Ngày Quý Mùi · Năm Ất Tỵ</div>
        <div class="grid-2" style="margin-top:18px">
          <button class="cta subtle sm" style="width:100%" data-go="02">Mở Lịch tháng</button>
          <button class="cta sm" style="width:100%" data-go="03">Xem chi tiết</button>
        </div>
      </div>`
  },
  {
    id: '05', phase: '06', slug: '05-settings', title: 'Cài đặt',
    route: 'TopDestination.Settings', cluster: '12. Hạ tầng & Cài đặt', topTab: 'settings',
    from: ['01', '02', '11'], to: ['32', '54', '55', '56', '23', '62', '65', '66', '61'],
    summary: 'Cài đặt phân nhóm mạch lạc: Hồ sơ, Chất liệu giấy (49 mẫu), Đồng bộ & Sao lưu.',
    render: (ic) => `
      <div class="app-bar"><h2 class="app-bar-title">Cài đặt</h2></div>
      <div class="card interactive" data-go="32">
        <div class="row-between">
          <div><div style="font-size:15px;font-weight:600">Nguyễn Minh Anh</div><div class="small muted">Giáp Tuất 1994 · Sơn Đầu Hỏa · Cung Càn</div></div>
          ${ic.chevR}
        </div>
      </div>
      <div class="sec-label"><span>Giao diện tờ lịch</span><span style="color:var(--vermilion);cursor:pointer" data-go="54">Kho 49+ mẫu ›</span></div>
      <div class="card">
        <div class="grid-3" style="margin-bottom:14px">
          <div class="card soft interactive" style="margin:0;padding:12px 6px;text-align:center" data-theme-set="giay-do"><strong class="small">Giấy Dó</strong></div>
          <div class="card soft interactive" style="margin:0;padding:12px 6px;text-align:center" data-theme-set="lich-bloc"><strong class="small">Lịch Bloc</strong></div>
          <div class="card soft interactive" style="margin:0;padding:12px 6px;text-align:center" data-theme-set="muc-dem"><strong class="small">Mực Đêm</strong></div>
        </div>
        <div class="list-row" data-go="55"><span>Tùy biến màu, phông & hoa văn</span>${ic.chevR}</div>
        <div class="list-row" data-go="56"><span>Hình nền theo ngày</span>${ic.chevR}</div>
      </div>
      <div class="sec-label">Dữ liệu & Hệ thống</div>
      <div class="card">
        <div class="list-row" data-go="23"><span>Lịch từ ứng dụng khác</span>${ic.chevR}</div>
        <div class="list-row" data-go="62"><span>Đồng bộ & Bảo mật</span>${ic.chevR}</div>
        <div class="list-row" data-go="65"><span>Sao lưu dữ liệu</span>${ic.chevR}</div>
        <div class="list-row" data-go="66"><span>Giấy phép mã nguồn mở</span>${ic.chevR}</div>
        <div class="list-row" data-go="61"><span>Hướng dẫn khởi đầu</span>${ic.chevR}</div>
      </div>`
  },
  {
    id: '06', phase: '07', slug: '06-holidays', title: 'Ngày lễ',
    route: 'HolidaysDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '10'], to: ['03', '60'],
    summary: '74 ngày lễ Dương & Âm lịch Việt Nam, 1 thẻ đếm ngược nổi bật và danh sách thoáng gọn.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title tnum">Ngày lễ 2026</h2>
        <button class="icon-btn" data-go="60" title="Tạo thẻ đếm ngược">${ic.share}</button>
      </div>
      <div class="seg"><button class="seg-btn active">Tất cả</button><button class="seg-btn">Âm lịch</button><button class="seg-btn">Đã ghim</button></div>
      <div class="card hero interactive" data-go="03">
        <div class="xs muted" style="letter-spacing:.08em">SẮP TỚI · ĐÃ GHIM</div>
        <div class="serif tnum" style="font-size:52px;font-weight:700;color:var(--vermilion);line-height:1.05;margin:6px 0">59 <span style="font-size:16px;font-weight:500">ngày</span></div>
        <div style="font-size:15px;font-weight:600">Tết Nguyên Đán Đinh Mùi</div>
        <div class="small muted tnum" style="margin-top:3px">01/01 Âm · Thứ Bảy, 06/02/2027</div>
      </div>
      <div class="card">
        <div class="list-row" data-go="03"><div><div style="font-weight:500">Tiết Đông Chí</div><div class="xs muted tnum">22/12/2026 · 14/11 Âm</div></div><span class="small muted tnum">13 ngày</span></div>
        <div class="list-row" data-go="03"><div><div style="font-weight:500">Tết Dương Lịch 2027</div><div class="xs muted tnum">01/01/2027 · 24/11 Âm</div></div><span class="small muted tnum">23 ngày</span></div>
        <div class="list-row" data-go="03"><div><div style="font-weight:500">Ông Công Ông Táo</div><div class="xs muted tnum">30/01/2027 · 23/12 Âm</div></div><span class="small tnum" style="color:var(--vermilion);font-weight:600">52 ngày</span></div>
      </div>`
  },
  {
    id: '07', phase: '08', slug: '07-hours-lookup', title: 'Giờ tốt',
    route: 'HoursDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '03', '10'], to: ['03'],
    summary: 'Dòng thời gian 12 canh giờ thanh thoát, nhấn mạnh giờ hiện tại và giờ Hoàng Đạo kế tiếp.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Giờ Hoàng Đạo</h2>
        <button class="icon-btn" data-go="03">${ic.today}</button>
      </div>
      <div class="card soft">
        <div class="row-between">
          <div><div class="xs muted">Hiện tại · 09:41</div><div style="font-weight:600;margin-top:2px">Giờ Kỷ Tỵ (Hắc Đạo)</div></div>
          <span class="tag jade tnum">Giờ tốt sau 1g 19p</span>
        </div>
      </div>
      <div class="seg"><button class="seg-btn active">6 Giờ Hoàng Đạo</button><button class="seg-btn">Cả 12 canh giờ</button></div>
      <div class="card">
        ${[
          ['Tý', '23:00 – 01:00', 'Thanh Long · Đại An'],
          ['Sửu', '01:00 – 03:00', 'Minh Đường · Lưu Liên'],
          ['Mão', '05:00 – 07:00', 'Kim Quỹ · Xích Khẩu'],
          ['Ngọ', '11:00 – 13:00', 'Bảo Quang · Tiểu Cát'],
          ['Thân', '15:00 – 17:00', 'Ngọc Đường · Đại An'],
          ['Dậu', '17:00 – 19:00', 'Tư Mệnh · Tốc Hỷ']
        ].map((h, i) => `<div class="list-row">
          <div><div style="font-weight:600;${i === 3 ? 'color:var(--vermilion)' : ''}">${h[0]} <span class="muted tnum" style="font-weight:400">· ${h[1]}</span></div><div class="xs muted">${h[2]}</div></div>
          <span class="dot" style="width:7px;height:7px;background:${i === 3 ? 'var(--vermilion)' : 'var(--jade)'}"></span>
        </div>`).join('')}
      </div>`
  },
  {
    id: '08', phase: '09', slug: '08-week', title: 'Lịch tuần',
    route: 'WeekDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '02', '10'], to: ['03', '02'],
    summary: 'Lịch tuần 7 ngày gọn gàng bắt đầu Thứ Hai, mỗi ngày một dòng thông thoáng.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <div style="text-align:center"><div style="font-weight:600" class="tnum">07 – 13 Tháng 12</div><div class="xs muted">Tuần 50 · Năm 2026</div></div>
        <button class="icon-btn" data-go="02">${ic.month}</button>
      </div>
      <div class="card">
        ${[
          ['Thứ Hai, 07/12', '29/10 Âm · Nhâm Tuất', 'Hoàng Đạo', 1],
          ['Thứ Ba, 08/12', '30/10 Âm · Quý Hợi', 'Hắc Đạo', 0],
          ['Thứ Tư, 09/12', '01/11 Âm · Giáp Tý · Hôm nay', 'Hoàng Đạo', 2],
          ['Thứ Năm, 10/12', '02/11 Âm · Ất Sửu', 'Hắc Đạo', 0],
          ['Thứ Sáu, 11/12', '03/11 Âm · Bính Dần', 'Hoàng Đạo', 1],
          ['Thứ Bảy, 12/12', '04/11 Âm · Đinh Mão', 'Hắc Đạo', 0],
          ['Chủ Nhật, 13/12', '05/11 Âm · Mậu Thìn', 'Hoàng Đạo', 1]
        ].map(d => `<div class="list-row" data-go="03">
          <div><div style="font-weight:600;${d[3] === 2 ? 'color:var(--vermilion)' : ''}">${d[0]}</div><div class="xs muted">${d[1]}</div></div>
          <span class="xs" style="color:${d[3] ? 'var(--jade)' : 'var(--inkFaint)'};font-weight:600">${d[2]}</span>
        </div>`).join('')}
      </div>`
  },
  {
    id: '09', phase: '10', slug: '09-year', title: 'Lịch năm',
    route: 'YearDestination', cluster: '01. Lịch cốt lõi',
    from: ['01', '02', '10'], to: ['02'],
    summary: 'Tổng quan 12 tháng nhẹ mắt với điểm nhấn Tết Nguyên Đán và chuyển nhanh sang Lịch Tháng.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <div style="text-align:center"><h2 class="app-bar-title tnum">2026 · Bính Ngọ</h2><div class="xs muted">Tết Nguyên Đán: 17/02/2026</div></div>
        <div style="width:42px"></div>
      </div>
      <div class="grid-2">
        ${Array.from({ length: 6 }, (_, i) => `<div class="card interactive" style="margin:0;padding:12px" data-go="02">
          <div class="row-between" style="margin-bottom:8px"><strong class="small" style="${i === 1 ? 'color:var(--vermilion)' : ''}">Tháng ${i + 1}</strong><span class="xs muted">${i === 1 ? 'Tết' : ''}</span></div>
          <div class="cal-grid tnum" style="font-size:10px;gap:2px;color:var(--inkFaint)">
            ${Array.from({ length: 21 }, (_, d) => `<div style="padding:2px 0;${(i === 1 && d === 16) ? 'background:var(--vermilion);color:var(--paper);border-radius:5px;font-weight:700' : ''}">${d + 1}</div>`).join('')}
          </div>
        </div>`).join('')}
      </div>`
  },
  {
    id: '10', phase: '11', slug: '10-tools-hub', title: 'Tiện ích',
    route: 'ToolsDestination', cluster: '12. Hạ tầng & Cài đặt',
    from: ['01', '21'], to: ['04', '06', '07', '15', '17', '19', '25', '28', '33', '34', '36', '38', '40', '44', '45', '50', '58'],
    summary: 'Trung tâm tiện ích phân nhóm thoáng rõ: Lối tắt hay dùng ở trên, danh mục sạch phía dưới.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Tiện ích</h2>
        <button class="icon-btn" data-go="21">${ic.search}</button>
      </div>
      <div class="sec-label" style="margin-top:0">Hay dùng</div>
      <div class="grid-3" style="margin-bottom:16px">
        <button class="card interactive" style="margin:0;padding:14px 8px;text-align:center" data-go="04"><div class="small" style="font-weight:600">Đổi ngày</div></button>
        <button class="card interactive" style="margin:0;padding:14px 8px;text-align:center" data-go="34"><div class="small" style="font-weight:600">Chọn ngày</div></button>
        <button class="card interactive" style="margin:0;padding:14px 8px;text-align:center" data-go="28"><div class="small" style="font-weight:600">Văn khấn</div></button>
      </div>
      <div class="sec-label">Lịch · Ghi chép · Gia đình</div>
      <div class="card">
        <div class="list-row" data-go="06"><span>74 Ngày lễ & Đếm ngược</span>${ic.chevR}</div>
        <div class="list-row" data-go="15"><span>Báo thức Âm · Dương</span>${ic.chevR}</div>
        <div class="list-row" data-go="17"><span>Sổ Ghi chú & Ký ức</span>${ic.chevR}</div>
        <div class="list-row" data-go="40"><span>Cây Gia phả 3 miền</span>${ic.chevR}</div>
      </div>
      <div class="sec-label">Phong thủy · Tử Vi · Văn hóa</div>
      <div class="card">
        <div class="list-row" data-go="33"><span>Xem tuổi & Tuổi làm nhà</span>${ic.chevR}</div>
        <div class="list-row" data-go="36"><span>Thước Lỗ Ban & La bàn Bát Trạch</span>${ic.chevR}</div>
        <div class="list-row" data-go="44"><span>Lá số Tử Vi & Cửu Diệu</span>${ic.chevR}</div>
        <div class="list-row" data-go="45"><span>Tarot, Bài Tây & Kinh Dịch</span>${ic.chevR}</div>
        <div class="list-row" data-go="58"><span>Xưởng tạo Thiệp & Danh ngôn</span>${ic.chevR}</div>
      </div>`
  },
  {
    id: '11', phase: '12', slug: '11-events-tab', title: 'Sự kiện',
    route: 'TopDestination.Events', cluster: '02. Sự kiện & Báo thức', topTab: 'events',
    from: ['01', '02', '05', '40'], to: ['12', '13', '14', '15', '21', '22', '23'],
    summary: 'Tab Sự kiện tinh gọn: 1 thẻ sự kiện gần nhất, danh sách việc cần làm và nút tạo nhanh.',
    render: (ic) => `
      <div class="app-bar">
        <h2 class="app-bar-title">Sự kiện</h2>
        <div class="row">
          <button class="icon-btn" data-go="14" title="Đã qua">${ic.clock}</button>
          <button class="icon-btn" data-go="12" title="Tạo mới">${ic.plus}</button>
        </div>
      </div>
      <div class="seg"><button class="seg-btn active">Sắp tới</button><button class="seg-btn">Việc cần làm</button><button class="seg-btn">Đếm ngược</button></div>
      <div class="card interactive" data-go="13">
        <div class="row-between">
          <div>
            <span class="tag vermilion">Âm lịch · Hằng năm</span>
            <div style="font-size:16px;font-weight:600;margin-top:8px">Giỗ Ông Nội</div>
            <div class="small muted tnum" style="margin-top:2px">15/11 Âm · Thứ Tư, 23/12/2026</div>
          </div>
          <div style="text-align:right"><div class="serif tnum" style="font-size:28px;font-weight:700;color:var(--vermilion)">14</div><div class="xs muted">ngày</div></div>
        </div>
      </div>
      <div class="sec-label"><span>Việc hôm nay</span><span class="tnum">1 / 2</span></div>
      <div class="card">
        <div class="list-row"><span>☑ Mua hoa cúc Mùng 1</span><span class="xs muted">07:00</span></div>
        <div class="list-row"><span>☐ Gọi điện hỏi thăm gia đình</span><span class="xs muted">19:30</span></div>
      </div>
      <div class="grid-2">
        <button class="cta subtle sm" style="width:100%" data-go="15">Báo thức Âm</button>
        <button class="cta subtle sm" style="width:100%" data-go="23">Nguồn lịch khác</button>
      </div>`
  },
  {
    id: '12', phase: '13', slug: '12-event-edit', title: 'Tạo sự kiện',
    route: 'EventEditDestination', cluster: '02. Sự kiện & Báo thức',
    from: ['11', '13', '02', '24', '34', 'Shortcut NEW_EVENT'], to: ['11'],
    summary: 'Form tạo sự kiện thoáng, mở rộng tùy chọn nâng cao (mẫu kế hoạch, nhắc nhở) gọn gàng.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sự kiện mới</h2>
        <button class="cta sm" data-go="11">Lưu</button>
      </div>
      <div class="card col">
        <input class="input-mock" value="Giỗ Ông Nội" readonly>
        <div class="seg" style="margin:4px 0 0"><button class="seg-btn">Dương lịch</button><button class="seg-btn active">Âm lịch</button></div>
        <div class="grid-3">
          <div class="input-mock tnum" style="text-align:center">15 Âm</div>
          <div class="input-mock tnum" style="text-align:center">Tháng 11</div>
          <div class="input-mock" style="text-align:center">Hằng năm</div>
        </div>
      </div>
      <div class="card">
        <div class="list-row"><span>Mẫu chuẩn bị</span><span class="small muted">Cúng Giỗ (5 mục) ›</span></div>
        <div class="list-row"><span>Nhắc trước</span><span class="small muted">3 ngày · 08:00 ›</span></div>
        <div class="list-row"><span>Ghim đếm ngược</span><div class="toggle on"></div></div>
      </div>`
  },
  {
    id: '13', phase: '14', slug: '13-event-view', title: 'Chi tiết sự kiện',
    route: 'EventViewDestination', cluster: '02. Sự kiện & Báo thức',
    from: ['11', '02', '14', '21'], to: ['12', '60', '28'],
    summary: 'Chi tiết sự kiện gọn gàng với thanh tiến độ checklist và lối tắt mở Văn Khấn.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <div style="flex:1"></div>
        <button class="icon-btn" data-go="60" title="Thẻ đếm ngược">${ic.share}</button>
        <button class="cta subtle sm" data-go="12">Sửa</button>
      </div>
      <div class="card hero">
        <span class="tag vermilion">Âm lịch hằng năm</span>
        <div class="serif" style="font-size:26px;font-weight:600;margin:10px 0 4px">Giỗ Ông Nội</div>
        <div class="muted tnum">15/11 Âm · Thứ Tư, 23/12/2026 (còn 14 ngày)</div>
      </div>
      <div class="sec-label"><span>Việc cần chuẩn bị</span><span class="tnum">2 / 3</span></div>
      <div class="card">
        <div class="list-row"><span>☑ Báo tin con cháu trong họ</span><span class="xs muted">-7 ngày</span></div>
        <div class="list-row" data-go="28"><span>☑ Chuẩn bị bài Văn khấn</span><span class="xs" style="color:var(--vermilion);font-weight:600">Mở bài ›</span></div>
        <div class="list-row"><span>☐ Mua hoa tươi & trái cây</span><span class="xs muted">-1 ngày</span></div>
      </div>`
  },
  {
    id: '14', phase: '15', slug: '14-past-events', title: 'Sự kiện đã qua',
    route: 'PastEventsDestination', cluster: '02. Sự kiện & Báo thức',
    from: ['11'], to: ['13'],
    summary: 'Lịch sử sự kiện đã qua thanh thoát theo từng mốc tháng.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sự kiện đã qua</h2>
        <div style="width:42px"></div>
      </div>
      <div class="sec-label" style="margin-top:0">Tháng 11 / 2026</div>
      <div class="card">
        <div class="list-row" data-go="13"><div><div style="font-weight:500">Sinh nhật Mẹ</div><div class="xs muted tnum">12/11/2026 · 27 ngày trước</div></div>${ic.chevR}</div>
        <div class="list-row" data-go="13"><div><div style="font-weight:500">Tết Trung Thu</div><div class="xs muted tnum">25/09/2026 · 75 ngày trước</div></div>${ic.chevR}</div>
        <div class="list-row" data-go="13"><div><div style="font-weight:500">Lễ Vu Lan (15/07 Âm)</div><div class="xs muted tnum">27/08/2026 · 104 ngày trước</div></div>${ic.chevR}</div>
      </div>`
  },
  {
    id: '15', phase: '16', slug: '15-alarm-clock', title: 'Báo thức',
    route: 'AlarmClockDestination', cluster: '02. Sự kiện & Báo thức',
    from: ['11', '10'], to: ['16'],
    summary: 'Danh sách báo thức tối giản với số giờ lớn dễ nhìn và nút gạt mượt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Báo thức</h2>
        <button class="icon-btn" data-go="16">${ic.plus}</button>
      </div>
      <div class="card soft"><div class="small muted">Đổ chuông sau <strong style="color:var(--ink)" class="tnum">19 giờ 49 phút</strong></div></div>
      <div class="card interactive" data-go="16">
        <div class="row-between">
          <div><div class="serif tnum" style="font-size:34px;font-weight:600">05:30</div><div class="small muted">Thắp hương · Mùng 1 & Rằm Âm</div></div>
          <div class="toggle on"></div>
        </div>
      </div>
      <div class="card interactive" data-go="16">
        <div class="row-between">
          <div><div class="serif tnum" style="font-size:34px;font-weight:600;color:var(--inkFaint)">06:15</div><div class="small muted">Thức dậy · Thứ 2 – Thứ 6</div></div>
          <div class="toggle"></div>
        </div>
      </div>`
  },
  {
    id: '16', phase: '17', slug: '16-alarm-edit', title: 'Sửa báo thức',
    route: 'AlarmEditDestination', cluster: '02. Sự kiện & Báo thức',
    from: ['15'], to: ['15'],
    summary: 'Cài đặt giờ báo thức tối giản, chọn lịch Dương hoặc Mùng 1 / Rằm Âm.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sửa báo thức</h2>
        <button class="cta sm" data-go="15">Lưu</button>
      </div>
      <div class="card hero">
        <div class="serif tnum" style="font-size:56px;font-weight:600;color:var(--vermilion)">05 : 30</div>
        <div class="small muted" style="margin-top:6px">Kế tiếp: Thứ Tư, 23/12/2026 (15/11 Âm)</div>
      </div>
      <div class="card col">
        <div class="seg" style="margin:0"><button class="seg-btn">Theo thứ</button><button class="seg-btn active">Ngày Âm lịch</button></div>
        <div class="pills" style="margin:4px 0 0"><span class="pill active">Mùng 1</span><span class="pill active">Hôm Rằm 15</span><span class="pill">Cuối tháng</span></div>
        <input class="input-mock" value="Thắp hương Mùng 1 & Rằm" readonly>
      </div>`
  },
  {
    id: '17', phase: '18', slug: '17-notes', title: 'Ghi chú ngày',
    route: 'NotesDestination', cluster: '03. Ghi chú & Tìm kiếm',
    from: ['10'], to: ['18', '19'],
    summary: 'Sổ ghi chú theo ngày nhẹ nhàng như trang sổ tay giấy dó.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sổ Ghi Chú</h2>
        <button class="icon-btn" data-go="18">${ic.plus}</button>
      </div>
      <div class="seg"><button class="seg-btn active">Ghi chú ngày</button><button class="seg-btn" data-go="19">Sổ Ký ức</button></div>
      <div class="card interactive" data-go="18">
        <div class="row-between" style="margin-bottom:6px"><strong class="tnum">09/12/2026</strong><span class="xs muted tnum">01/11 Âm</span></div>
        <div class="body muted">Đầu tháng 11 Âm trời se lạnh. Đã hoàn thành danh sách chuẩn bị giỗ Ông Nội...</div>
      </div>
      <div class="card interactive" data-go="18">
        <div class="row-between" style="margin-bottom:6px"><strong class="tnum">01/12/2026</strong><span class="xs muted tnum">23/10 Âm</span></div>
        <div class="body muted">Ghi chép kế hoạch cuối quý và lịch du xuân đầu năm Đinh Mùi.</div>
      </div>`
  },
  {
    id: '18', phase: '19', slug: '18-note-edit', title: 'Viết ghi chú',
    route: 'NoteEditDestination', cluster: '03. Ghi chú & Tìm kiếm',
    from: ['17', '03', '02', '21'], to: ['17'],
    summary: 'Trang viết không xao nhãng với thanh định dạng tinh gọn và tự động lưu.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <div style="text-align:center"><div class="small tnum" style="font-weight:600">09/12/2026</div><div class="xs muted">01/11 Bính Ngọ · Đã lưu</div></div>
        <div style="width:42px"></div>
      </div>
      <div class="card" style="min-height:420px">
        <div class="serif" style="font-size:20px;font-weight:600;margin-bottom:12px">Đầu tháng 11 Âm lịch</div>
        <div class="lead" style="margin-bottom:14px">Sáng nay Mùng 1 thời tiết dịu mát. Mọi việc trong tuần đều thong thả:</div>
        <div class="body" style="line-height:2">☑ Kiểm tra giờ tốt buổi ký kết<br>☐ Đặt hoa tươi cho ngày Rằm</div>
      </div>
      <div class="pills" style="justify-content:center">
        <span class="pill active"><strong>B</strong></span><span class="pill"><em>I</em></span><span class="pill"><u>U</u></span><span class="pill">Danh sách</span><span class="pill">↶</span>
      </div>`
  },
  {
    id: '19', phase: '20', slug: '19-memory-list', title: 'Sổ ký ức',
    route: 'MemoryListDestination', cluster: '03. Ghi chú & Tìm kiếm',
    from: ['10', '17'], to: ['20'],
    summary: 'Nhật ký ký ức & giấc mơ tối giản, tách nhãn cảm xúc nhẹ mắt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sổ Ký Ức</h2>
        <button class="icon-btn" data-go="20">${ic.plus}</button>
      </div>
      <div class="pills"><span class="pill active">Tất cả</span><span class="pill">Biết ơn</span><span class="pill">Giấc mơ</span></div>
      <div class="card interactive" data-go="20">
        <div class="row-between" style="margin-bottom:8px"><span class="tag jade">Biết ơn</span><span class="xs muted tnum">09/12</span></div>
        <div class="body">Bữa cơm tối ấm cúng cùng gia đình dịp đầu tháng Chạp, mùi trà sen thơm dịu.</div>
      </div>
      <div class="card interactive" data-go="20">
        <div class="row-between" style="margin-bottom:8px"><span class="tag gold">Giấc mơ</span><span class="xs muted tnum">06/12</span></div>
        <div class="body">Mơ thấy đi thuyền trên dòng sông trong xanh qua cầu gỗ cũ ở quê ngoại.</div>
      </div>`
  },
  {
    id: '20', phase: '21', slug: '20-memory-edit', title: 'Viết ký ức',
    route: 'MemoryEditDestination', cluster: '03. Ghi chú & Tìm kiếm',
    from: ['19', '53'], to: ['19'],
    summary: 'Viết nhanh ký ức với lời gợi ý dịu nhẹ và nút thu giọng nói.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Ký ức mới</h2>
        <button class="cta sm" data-go="19">Lưu</button>
      </div>
      <div class="pills"><span class="pill active">Biết ơn</span><span class="pill">Giấc mơ</span><span class="pill">Ký ức</span></div>
      <div class="card" style="min-height:260px"><div class="lead">Hôm nay mình cảm thấy thật bình an khi nhìn nắng sớm qua khung cửa sổ...</div></div>
      <div class="pills"><span class="pill">Điều biết ơn hôm nay...</span><span class="pill">Ngày Mùng 1...</span></div>
      <button class="cta subtle">${ic.mic} Đọc giọng nói tiếng Việt</button>`
  },
  {
    id: '21', phase: '22', slug: '21-global-search', title: 'Tìm kiếm',
    route: 'SearchDestination', cluster: '03. Ghi chú & Tìm kiếm',
    from: ['01', '02', '11'], to: ['03', '13', '18', '10'],
    summary: 'Tìm kiếm nhanh không dấu với 1 thẻ nhảy thẳng đến ngày nổi bật phía trên.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <input class="input-mock" value="15/8 am" readonly style="flex:1">
      </div>
      <div class="card hero interactive" data-go="03" style="text-align:left">
        <div class="xs" style="color:var(--vermilion);font-weight:700;letter-spacing:.06em">NHẢY ĐẾN NGÀY</div>
        <div class="row-between" style="margin-top:6px">
          <div><div style="font-size:16px;font-weight:600">15/08 Âm lịch · Trung Thu</div><div class="small muted tnum">Thứ Sáu, 25/09/2026 Dương lịch</div></div>
          ${ic.chevR}
        </div>
      </div>
      <div class="sec-label">Kết quả khác</div>
      <div class="card">
        <div class="list-row" data-go="06"><span>Tết Trung Thu (Ngày lễ)</span>${ic.chevR}</div>
        <div class="list-row" data-go="28"><span>Văn khấn Rằm Trung Thu</span>${ic.chevR}</div>
        <div class="list-row" data-go="13"><span>Sự kiện: Rước đèn gia đình</span>${ic.chevR}</div>
      </div>`
  },
  {
    id: '22', phase: '23', slug: '22-event-import', title: 'Nhập lịch .ics',
    route: 'EventImportDestination', cluster: '04. Lịch ngoài (.ics)',
    from: ['11', 'OS .ics Intent'], to: ['11', '23'],
    summary: 'Nhập file lịch sạch sẽ: chọn nguồn → duyệt danh sách sự kiện → bấm nhập.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Nhập file lịch</h2>
        <div style="width:42px"></div>
      </div>
      <div class="seg"><button class="seg-btn active">File .ics</button><button class="seg-btn">URL</button><button class="seg-btn">Dán chữ</button></div>
      <div class="card soft"><div class="row-between small"><strong>vn-holidays-2026.ics</strong><span class="muted tnum">48 KB · 12 mục</span></div></div>
      <div class="card">
        <div class="list-row"><span>☑ Giỗ Tổ Hùng Vương (10/03 Âm)</span><span class="tag jade">Mới</span></div>
        <div class="list-row"><span>☑ Quốc Khánh 02/09</span><span class="tag">Đã có</span></div>
        <div class="list-row"><span>☑ Tổng kết quý IV</span><span class="tag jade">Mới</span></div>
      </div>
      <button class="cta" data-go="11">Nhập 2 sự kiện mới</button>`
  }
);
