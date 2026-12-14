// Lich Van Nien — Calm Heritage Editorial Screens 45..66 (Phases 46..67)
window.LVN_SCREENS.push(
  {
    id: '45', phase: '46', slug: '45-tarot', title: 'Tarot',
    route: 'TarotDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10'], to: ['46', '47'],
    summary: 'Bàn trải bài Tarot tinh tế với 3 lá bài tối giản, chạm từng lá để đọc giải nghĩa sâu.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Tarot 78 Lá</h2>
        <button class="cta subtle sm" data-go="47">Lịch sử</button>
      </div>
      <div class="seg"><button class="seg-btn">1 lá hôm nay</button><button class="seg-btn active">Trải 3 lá</button></div>
      <div class="grid-3" style="margin-bottom:18px">
        ${[['Quá khứ', 'III', 'Empress', 'Xuôi'], ['Hiện tại', 'XVII', 'The Star', 'Xuôi'], ['Tương lai', 'X', 'Wheel', 'Ngược']].map(c =>
          `<div class="card interactive" style="margin:0;padding:16px 8px;text-align:center" data-go="46">
            <div class="xs muted">${c[0]}</div>
            <div class="serif" style="font-size:22px;font-weight:700;color:var(--vermilion);margin:18px 0">${c[1]}</div>
            <div class="xs" style="font-weight:600">${c[2]}</div>
            <div class="xs muted" style="margin-top:4px">${c[3]}</div>
          </div>`
        ).join('')}
      </div>
      <button class="cta" data-go="46">Đọc giải nghĩa chi tiết →</button>`
  },
  {
    id: '46', phase: '47', slug: '46-tarot-card', title: 'Ý nghĩa lá Tarot',
    route: 'TarotCardDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['45', '47'], to: [],
    summary: 'Trang đọc ý nghĩa lá bài êm mắt với 3 từ khóa chính và đoạn luận giải ngắn gọn.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">The Star</h2>
        <span class="tag jade">Xuôi</span>
      </div>
      <div class="card hero" style="padding:26px 20px">
        <div class="serif" style="font-size:28px;font-weight:700;color:var(--gold)">XVII · NGÔI SAO</div>
        <div class="small muted" style="margin-top:8px">Hy vọng · Chữa lành · Sáng suốt</div>
      </div>
      <div class="card">
        <div class="lead">Giai đoạn tĩnh tâm sau biến động. Hãy tin vào lộ trình dài hạn và giữ sự điềm tĩnh trong từng bước nhỏ hôm nay.</div>
      </div>`
  },
  {
    id: '47', phase: '48', slug: '47-tarot-history', title: 'Lịch sử Tarot',
    route: 'TarotHistoryDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['45'], to: ['46'],
    summary: 'Lịch sử trải bài Tarot sạch sẽ theo từng ngày.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Lịch sử Tarot</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card">
        <div class="list-row" data-go="46"><div><div style="font-weight:600" class="tnum">09/12/2026</div><div class="xs muted">Empress · The Star · Wheel (3 lá)</div></div>${ic.chevR}</div>
        <div class="list-row" data-go="46"><div><div style="font-weight:600" class="tnum">08/12/2026</div><div class="xs muted">The Hermit (1 lá hôm nay)</div></div>${ic.chevR}</div>
      </div>`
  },
  {
    id: '48', phase: '49', slug: '48-playing-cards', title: 'Bói Bài Tây',
    route: 'BaiTayDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10'], to: ['49'],
    summary: 'Trải Bài Tây tối giản với 3 lá vector thanh lịch và tóm tắt đồng chất.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Bói Bài Tây</h2>
        <button class="cta subtle sm" data-go="49">Lịch sử</button>
      </div>
      <div class="seg"><button class="seg-btn active">Bộ 32 lá</button><button class="seg-btn">Bộ 52 lá</button></div>
      <div class="grid-3" style="margin-bottom:14px">
        ${[['A ♥', 'Tin vui', 'var(--vermilion)'], ['10 ♦', 'Tài lộc', 'var(--vermilion)'], ['Q ♣', 'Quý nhân', 'var(--ink)']].map(c =>
          `<div class="card" style="margin:0;padding:20px 8px;text-align:center"><div class="serif" style="font-size:28px;font-weight:700;color:${c[2]}">${c[0]}</div><div class="xs muted" style="margin-top:8px">${c[1]}</div></div>`
        ).join('')}
      </div>
      <div class="card"><div class="body muted">Đồng chất Đỏ chiếm ưu thế (2/3) — báo hiệu tin lành trong giao tiếp và công việc tuần này.</div></div>`
  },
  {
    id: '49', phase: '50', slug: '49-playing-cards-history', title: 'Lịch sử Bài Tây',
    route: 'BaiTayHistoryDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['48'], to: [],
    summary: 'Lịch sử bói Bài Tây tách biệt hoàn toàn với Tarot.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Lịch sử Bài Tây</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card">
        <div class="list-row"><div><div style="font-weight:600" class="tnum">09/12/2026</div><div class="xs muted">A♥ · 10♦ · Q♣ (3 lá)</div></div><span class="tag">3 lá</span></div>
      </div>`
  },
  {
    id: '50', phase: '51', slug: '50-i-ching', title: 'Gieo quẻ Dịch',
    route: 'GieoQueDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10'], to: [],
    summary: 'Quẻ Bản → Quẻ Biến Kinh Dịch thanh tịnh, 6 hào sắc nét không rối mắt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Kinh Dịch</h2>
        <span class="tag gold">64 Quẻ</span>
      </div>
      <div class="seg"><button class="seg-btn active">Gieo 3 đồng xu</button><button class="seg-btn">Tra 64 Quẻ</button></div>
      <div class="grid-2" style="margin-bottom:14px">
        <div class="card hero" style="margin:0;padding:16px 10px">
          <div class="xs muted">Quẻ Bản (#11)</div>
          <div class="serif" style="font-size:16px;font-weight:600;color:var(--vermilion);margin:4px 0 10px">Địa Thiên Thái</div>
          <svg viewBox="0 0 100 74" width="94" height="70">
            ${[0, 0, 0, 1, 1, 1].map((s, i) => {
              const y = 4 + i * 12, col = i === 3 ? 'var(--vermilion)' : 'var(--ink)';
              return s ? `<rect x="8" y="${y}" width="84" height="6" rx="3" fill="${col}"/>`
                : `<rect x="8" y="${y}" width="36" height="6" rx="3" fill="${col}"/><rect x="56" y="${y}" width="36" height="6" rx="3" fill="${col}"/>`;
            }).join('')}
          </svg>
        </div>
        <div class="card hero" style="margin:0;padding:16px 10px">
          <div class="xs muted">Quẻ Biến (#19)</div>
          <div class="serif" style="font-size:16px;font-weight:600;color:var(--jade);margin:4px 0 10px">Địa Trạch Lâm</div>
          <svg viewBox="0 0 100 74" width="94" height="70">
            ${[0, 0, 0, 0, 1, 1].map((s, i) => {
              const y = 4 + i * 12;
              return s ? `<rect x="8" y="${y}" width="84" height="6" rx="3" fill="var(--jade)"/>`
                : `<rect x="8" y="${y}" width="36" height="6" rx="3" fill="var(--jade)"/><rect x="56" y="${y}" width="36" height="6" rx="3" fill="var(--jade)"/>`;
            }).join('')}
          </svg>
        </div>
      </div>
      <div class="card"><div class="body muted">Thái: Tiểu vãng đại lai, cát hanh — Khí trời đất giao hòa, mọi việc hanh thông nếu giữ chính đạo.</div></div>`
  },
  {
    id: '51', phase: '52', slug: '51-numerology', title: 'Thần số học',
    route: 'ThanSoHocDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10', '32'], to: [],
    summary: 'Con số Chủ đạo nổi bật ở giữa, lưới Ngày sinh 3×3 tinh gọn không viền rườm rà.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Thần Số Học</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card hero">
        <div class="xs muted">CON SỐ CHỦ ĐẠO</div>
        <div class="serif tnum" style="font-size:56px;font-weight:700;color:var(--vermilion);line-height:1.05;margin:6px 0">11/2</div>
        <div class="small muted">Trực giác nhạy bén · Gắn kết cộng đồng</div>
      </div>
      <div class="card">
        <div class="card-title"><span>Biểu đồ Ngày sinh 3×3</span><span class="tag jade">1 – 5 – 9</span></div>
        <div class="grid-3 tnum" style="text-align:center;font-weight:600">
          ${['·', '·', '99', '·', '5', '8', '11', '4', '·'].map(c => `<div class="card soft" style="margin:0;padding:12px">${c}</div>`).join('')}
        </div>
      </div>`
  },
  {
    id: '52', phase: '53', slug: '52-palmistry', title: 'Tướng tay',
    route: 'TuongTayDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10'], to: [],
    summary: 'Bàn tay nét mảnh thanh lịch, chọn từng đường chỉ để đọc mô tả ngắn gọn.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Tướng Tay</h2>
        <span class="tag">Tay Trái</span>
      </div>
      <div class="card hero" style="padding:18px">
        <svg viewBox="0 0 200 200" width="176" height="176">
          <path d="M55,180 L55,95 C55,75 68,75 68,95 L68,115 L72,50 C72,36 86,36 86,50 L86,105 L92,38 C92,24 106,24 106,38 L106,105 L114,48 C114,35 128,35 128,48 L128,112 L138,72 C142,60 154,64 150,78 L138,150 C134,175 115,185 95,185 Z" fill="var(--paperShade)" stroke="var(--divider)" stroke-width="1.5"/>
          <path d="M72,118 Q105,112 132,124" fill="none" stroke="var(--jade)" stroke-width="2.2" opacity="0.6"/>
          <path d="M70,126 Q102,135 126,154" fill="none" stroke="var(--gold)" stroke-width="2.2" opacity="0.6"/>
          <path d="M72,126 Q92,150 86,178" fill="none" stroke="var(--vermilion)" stroke-width="3"/>
        </svg>
        <div class="pills" style="justify-content:center;margin:10px 0 0"><span class="pill active">Sinh Đạo</span><span class="pill">Trí Đạo</span><span class="pill">Tâm Đạo</span></div>
      </div>
      <div class="card"><div class="body muted">Đường Sinh Đạo uốn cong đều, rõ nét thể hiện nền tảng sinh lực bền bỉ và tinh thần chủ động.</div></div>`
  },
  {
    id: '53', phase: '54', slug: '53-dream-dictionary', title: 'Giải mộng',
    route: 'GiaiMongDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10'], to: ['20'],
    summary: 'Tra cứu biểu tượng giấc mơ gọn nhẹ, nối thẳng sang Sổ Ký Ức.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Giải Mộng</h2>
        <div style="width:42px"></div>
      </div>
      <input class="input-mock" value="Mơ thấy sông nước trong" readonly style="margin-bottom:14px">
      <div class="card">
        <div class="card-title"><span>Sông nước trong xanh</span><span class="tag jade">Thiên nhiên</span></div>
        <div class="lead muted" style="margin-bottom:14px">Biểu tượng cho trạng thái tâm trí thanh thông, dòng chảy cảm xúc ổn định và bước khởi đầu thuận lợi.</div>
        <button class="cta subtle sm" data-go="20">Lưu giấc mơ vào Sổ Ký Ức ›</button>
      </div>`
  },
  {
    id: '54', phase: '55', slug: '54-theme-gallery', title: 'Kho giao diện',
    route: 'ThemeGalleryDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['05', '01', 'OS .lunayatheme'], to: ['55', '56'],
    summary: 'Kho 49+ chất liệu giấy hiển thị lớn, thoáng, bấm là áp dụng tức thì.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Kho Giao Diện</h2>
        <button class="cta subtle sm">Nhập gói</button>
      </div>
      <div class="grid-2" style="margin-bottom:14px">
        ${[['Giấy Dó', '#F7F2E7', '#B5453A', 'giay-do'], ['Lịch Bloc', '#FCF9F3', '#C0302A', 'lich-bloc'], ['Mực Đêm', '#171412', '#DF7766', 'muc-dem'], ['Trúc Lâm', '#EEF3EA', '#2F6B45', 'giay-do']].map(t =>
          `<div class="card interactive" style="margin:0;padding:12px" data-theme-set="${t[3]}">
            <div style="height:74px;border-radius:12px;background:${t[1]};display:grid;place-items:center">
              <span class="serif tnum" style="font-size:32px;font-weight:700;color:${t[2]}">09</span>
            </div>
            <div class="small" style="font-weight:600;margin-top:8px;text-align:center">${t[0]}</div>
          </div>`
        ).join('')}
      </div>
      <div class="grid-2">
        <button class="cta subtle" data-go="55">Tùy biến</button>
        <button class="cta" data-go="56">Hình nền</button>
      </div>`
  },
  {
    id: '55', phase: '56', slug: '55-theme-customize', title: 'Tùy biến giao diện',
    route: 'ThemeCustomizeDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['54', '05'], to: ['57'],
    summary: 'Tùy biến màu, 11 phông chữ & hoa văn với thanh đo tương phản OkLab.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Tùy Biến</h2>
        <button class="cta sm" data-go="57">Studio</button>
      </div>
      <div class="card soft"><div class="row-between small"><span>Độ dễ đọc màu chữ</span><span class="tag jade tnum">Rất rõ mắt</span></div></div>
      <div class="card">
        <div class="list-row"><span>Phông số lớn</span><strong>Playfair Display</strong></div>
        <div class="list-row"><span>Hoa văn giấy</span><strong>Hồi Văn (4%)</strong></div>
        <div class="list-row"><span>Đường xé răng cưa</span><div class="toggle on"></div></div>
      </div>
      <button class="cta" data-go="57">Tự sắp xếp bố cục tờ lịch →</button>`
  },
  {
    id: '56', phase: '57', slug: '56-daily-backgrounds', title: 'Hình nền',
    route: 'DailyBackgroundGalleryDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['54', '05'], to: ['01'],
    summary: 'Chọn cảnh họa di sản nhẹ mắt hoặc ảnh cá nhân có lớp phủ giấy bảo vệ chữ.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Hình Nền</h2>
        <div style="width:42px"></div>
      </div>
      <div class="seg"><button class="seg-btn active">Di sản</button><button class="seg-btn">Ảnh máy</button><button class="seg-btn">Giấy thuần</button></div>
      <div class="grid-2" style="margin-bottom:14px">
        ${['Trống Đồng', 'Hoa Sen', 'Trúc Lâm', 'Đèn Lồng'].map(b => `<div class="card soft interactive" style="margin:0;padding:24px 10px;text-align:center"><strong>${b}</strong></div>`).join('')}
      </div>
      <button class="cta" data-go="01">Áp dụng cho Hôm nay</button>`
  },
  {
    id: '57', phase: '58', slug: '57-theme-editor', title: 'Chỉnh bố cục lịch',
    route: 'ThemeEditorDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['55', '54'], to: ['01'],
    summary: 'Bố cục kéo-thả 12×24 rõ ràng, đánh dấu nhẹ 2 góc cấm ☰ và ↑.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Bố cục lịch</h2>
        <button class="cta sm" data-go="01">Lưu</button>
      </div>
      <div class="card" style="padding:12px">
        <div style="display:grid;grid-template-columns:repeat(6,1fr);gap:6px;font-size:11px;text-align:center">
          <div style="padding:12px 2px;border:1px dashed var(--seal);color:var(--seal);border-radius:10px">☰</div>
          <div style="grid-column:2/6;padding:12px 4px;border-radius:10px;background:var(--paperShade)">Tháng · Thứ</div>
          <div style="padding:12px 2px;border:1px dashed var(--seal);color:var(--seal);border-radius:10px">↑</div>
          <div style="grid-column:1/7;padding:30px 4px;border:1.5px solid var(--vermilion);border-radius:14px;color:var(--vermilion);font-weight:600">Số ngày Dương</div>
          <div style="grid-column:1/7;padding:14px 4px;border-radius:10px;background:var(--paperShade)">Âm lịch & Can Chi</div>
          <div style="grid-column:1/7;padding:14px 4px;border-radius:10px;background:var(--paperShade)">Giờ Hoàng Đạo</div>
        </div>
        <div class="row-between xs muted" style="margin-top:12px"><span>7 / 12 thành phần</span><span>Xoay 0° · Căn giữa</span></div>
      </div>`
  },
  {
    id: '58', phase: '59', slug: '58-card-hub', title: 'Xưởng thiệp',
    route: 'CardHubDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['10'], to: ['59', '60'],
    summary: 'Trung tâm tạo thiệp tối giản: chọn Thiệp chúc mừng hoặc Thẻ đếm ngược.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Xưởng Thiệp</h2>
        <div style="width:42px"></div>
      </div>
      <div class="grid-2" style="margin-bottom:16px">
        <button class="cta" style="min-height:72px" data-go="59">Thiệp Chúc Mừng</button>
        <button class="cta outline" style="min-height:72px" data-go="60">Thẻ Đếm Ngược</button>
      </div>
      <div class="sec-label">8 Phong cách nghệ thuật</div>
      <div class="pills"><span class="pill active">Đông Hồ</span><span class="pill">Sơn mài</span><span class="pill">Cắt giấy</span><span class="pill">Thêu tay</span><span class="pill">Art Deco</span><span class="pill">Hiện đại</span></div>`
  },
  {
    id: '59', phase: '60', slug: '59-card-maker', title: 'Tạo thiệp chúc',
    route: 'CardMakerDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['58', '25', '26', '01'], to: [],
    summary: 'Sân khấu thiết kế thiệp 4:5 tinh tế, tập trung vào bố cục câu chúc & xuất ảnh PNG.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Thiết Kế Thiệp</h2>
        <button class="cta sm">${ic.share} Lưu ảnh</button>
      </div>
      <div class="card hero" style="padding:34px 22px;border:1.5px solid color-mix(in srgb,var(--gold) 55%,transparent)">
        <div class="xs muted" style="letter-spacing:.12em">ĐÔNG HỒ · XUÂN BÍNH NGỌ</div>
        <div class="serif" style="font-size:26px;font-weight:600;color:var(--vermilion);margin:14px 0">Chúc Mừng Năm Mới</div>
        <div class="serif" style="font-style:italic;font-size:16px;line-height:1.65">“An Khang Thịnh Vượng · Bình An Trọn Năm”</div>
        <div class="xs muted" style="margin-top:20px">— Gia đình Minh Anh —</div>
      </div>
      <div class="pills" style="justify-content:center"><span class="pill active">Đông Hồ</span><span class="pill">Sơn mài</span><span class="pill">Lời chúc</span><span class="pill">+ Ảnh</span></div>`
  },
  {
    id: '60', phase: '61', slug: '60-countdown-card', title: 'Thẻ đếm ngược',
    route: 'CountdownCardDestination', cluster: '09. Theme Studio & Thiệp',
    from: ['58', '06', '13'], to: [],
    summary: 'Thẻ ảnh đếm ngược tối giản, số ngày cỡ lớn đầy cảm xúc.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Thẻ Đếm Ngược</h2>
        <button class="cta sm">${ic.share} Chia sẻ</button>
      </div>
      <div class="seg"><button class="seg-btn active">1 : 1</button><button class="seg-btn">4 : 5</button><button class="seg-btn">9 : 16</button></div>
      <div class="card hero" style="padding:36px 20px">
        <div class="xs muted" style="letter-spacing:.12em">CÒN LẠI</div>
        <div class="serif tnum" style="font-size:78px;font-weight:700;color:var(--vermilion);line-height:0.95;margin:8px 0">59</div>
        <div style="font-size:15px;font-weight:600">NGÀY ĐẾN TẾT ĐINH MÙI</div>
        <div class="small muted tnum" style="margin-top:6px">01/01 Âm · 06/02/2027</div>
      </div>`
  },
  {
    id: '61', phase: '62', slug: '61-onboarding', title: 'Giới thiệu',
    route: 'OnboardingDestination', cluster: '10. Tài khoản, E2EE & Backup',
    from: ['StartGate (First Run)', '05'], to: ['01'],
    summary: 'Màn chào mở đầu tinh tế, chọn nhanh chất liệu giấy và bắt đầu ngay không rào cản.',
    render: (ic) => `
      <div class="row-between" style="margin-bottom:24px"><span class="xs muted">Bước 1 / 3</span><button class="cta subtle sm" data-go="01">Bỏ qua</button></div>
      <div style="text-align:center;padding:20px 10px 28px">
        <div class="serif" style="font-size:32px;font-weight:700;color:var(--vermilion)">Lịch Vạn Niên</div>
        <div class="lead muted" style="margin-top:10px">Nét giấy dó truyền thống, chuẩn xác thiên văn UTC+7, nhẹ nhàng ngoại tuyến.</div>
      </div>
      <div class="grid-3" style="margin-bottom:24px">
        <button class="card interactive" style="margin:0;padding:18px 8px;text-align:center" data-theme-set="giay-do"><strong class="small">Giấy Dó</strong></button>
        <button class="card interactive" style="margin:0;padding:18px 8px;text-align:center" data-theme-set="lich-bloc"><strong class="small">Lịch Bloc</strong></button>
        <button class="card interactive" style="margin:0;padding:18px 8px;text-align:center" data-theme-set="muc-dem"><strong class="small">Mực Đêm</strong></button>
      </div>
      <button class="cta" data-go="01">Bắt đầu xem lịch →</button>`
  },
  {
    id: '62', phase: '63', slug: '62-account-and-sync', title: 'Đồng bộ & Bảo mật',
    route: 'SettingsSectionDestination("account")', cluster: '10. Tài khoản, E2EE & Backup',
    from: ['05'], to: ['63', '64', '65'],
    summary: 'Trạng thái bảo mật & ngoại tuyến rõ ràng, nối sang E2EE và Sao lưu cục bộ.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Đồng bộ & Bảo mật</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card hero" style="text-align:left">
        <span class="tag jade">Ngoại tuyến hoàn toàn</span>
        <div style="font-size:16px;font-weight:600;margin:10px 0 4px">Dữ liệu lưu riêng tư trên máy</div>
        <div class="small muted">Mọi sự kiện, ghi chú, gia phả và bài khấn đều lưu riêng trên điện thoại của bạn.</div>
      </div>
      <div class="card">
        <div class="list-row" data-go="63"><span>Tạo mã khôi phục riêng tư</span>${ic.chevR}</div>
        <div class="list-row" data-go="64"><span>Mở khóa trên thiết bị mới</span>${ic.chevR}</div>
        <div class="list-row" data-go="65"><span>Sao lưu dữ liệu</span>${ic.chevR}</div>
      </div>`
  },
  {
    id: '63', phase: '64', slug: '63-recovery-code', title: 'Mã khôi phục',
    route: 'RecoveryCodeDestination', cluster: '10. Tài khoản, E2EE & Backup',
    from: ['62'], to: ['62'],
    summary: 'Hiển thị Mã khôi phục E2EE rõ ràng, chống chụp màn hình (FLAG_SECURE).',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Mã khôi phục</h2>
        <span class="tag seal">Bảo mật</span>
      </div>
      <div class="card hero" style="padding:24px 16px">
        <div class="xs muted">LƯU KỸ MÃ NÀY · KHÔNG THỂ CẤP LẠI</div>
        <div class="mono tnum" style="font-size:17px;font-weight:700;letter-spacing:.08em;line-height:1.8;margin:16px 0;color:var(--vermilion)">7K9P-M4XQ-2VRT-8HWN<br>5C3J-B6YF-9D2A-4ZQL</div>
        <button class="cta subtle sm">Sao chép tạm (tự xóa sau 60s)</button>
      </div>
      <button class="cta" data-go="62">Tôi đã lưu an toàn</button>`
  },
  {
    id: '64', phase: '65', slug: '64-code-entry', title: 'Nhập mã khôi phục',
    route: 'CodeEntryDestination', cluster: '10. Tài khoản, E2EE & Backup',
    from: ['62'], to: ['62'],
    summary: 'Nhập Mã khôi phục gọn gàng, kiểm tra checksum tức thì.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Nhập mã khôi phục</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card col">
        <div class="small muted">Nhập 32 ký tự Mã khôi phục của bạn</div>
        <input class="input-mock mono tnum" value="7K9P-M4XQ-2VRT-8HWN-..." readonly>
        <span class="tag jade" style="align-self:flex-start">Mã hợp lệ</span>
      </div>
      <button class="cta" data-go="62">${ic.lock} Giải mã dữ liệu</button>`
  },
  {
    id: '65', phase: '66', slug: '65-backup', title: 'Sao lưu dữ liệu',
    route: 'BackupDestination', cluster: '10. Tài khoản, E2EE & Backup',
    from: ['05', '62', 'OS .lunayabackup'], to: [],
    summary: 'Sao lưu & khôi phục file .lunayabackup mã hóa mật khẩu (600k PBKDF2) trong 2 thao tác.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sao Lưu Cục Bộ</h2>
        <div style="width:42px"></div>
      </div>
      <div class="seg"><button class="seg-btn active">Tạo bản sao lưu</button><button class="seg-btn">Khôi phục</button></div>
      <div class="card soft"><div class="small muted tnum">Bao gồm: 42 Sự kiện · 18 Ghi chú · 35 TV Gia phả · 4 Bài khấn</div></div>
      <div class="card col">
        <div class="small muted">Đặt mật khẩu bảo vệ bản sao lưu</div>
        <input class="input-mock" type="password" value="••••••••••••" readonly>
        <button class="cta">Tạo bản sao lưu</button>
      </div>`
  },
  {
    id: '66', phase: '67', slug: '66-oss-licenses', title: 'Giấy phép nguồn mở',
    route: 'LicensesDestination', cluster: '12. Hạ tầng & Cài đặt',
    from: ['05'], to: [],
    summary: 'Tra cứu 366+ giấy phép mã nguồn mở & bản quyền phông chữ gọn gàng.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Giấy phép nguồn mở</h2>
        <span class="tag tnum">366</span>
      </div>
      <input class="input-mock" placeholder="Tìm thư viện hoặc phông chữ..." readonly style="margin-bottom:14px">
      <div class="card">
        <div class="list-row"><div><div style="font-weight:500">Compose Multiplatform</div><div class="xs muted">JetBrains · v1.7.3</div></div><span class="tag">Apache-2.0</span></div>
        <div class="list-row"><div><div style="font-weight:500">SQLDelight</div><div class="xs muted">Cash App · v2.0.2</div></div><span class="tag">Apache-2.0</span></div>
        <div class="list-row"><div><div style="font-weight:500">Playfair Display & Be Vietnam Pro</div><div class="xs muted">Google Fonts</div></div><span class="tag gold">SIL OFL 1.1</span></div>
        <div class="list-row"><div><div style="font-weight:500">ICAL.js</div><div class="xs muted">Mozilla Comm</div></div><span class="tag">MPL-2.0</span></div>
      </div>`
  }
);
