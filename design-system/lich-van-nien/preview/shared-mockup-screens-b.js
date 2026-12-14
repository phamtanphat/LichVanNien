// Lich Van Nien — Calm Heritage Editorial Screens 23..44 (Phases 24..45)
window.LVN_SCREENS.push(
  {
    id: '23', phase: '24', slug: '23-calendar-sources', title: 'Nguồn lịch ngoài',
    route: 'CalendarSourcesDestination', cluster: '04. Lịch ngoài (.ics)',
    from: ['11', '05'], to: ['22', '24'],
    summary: 'Quản lý lịch thiết bị và 7 nguồn ngày lễ .ics gọn gàng bằng nút gạt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Nguồn lịch ngoài</h2>
        <button class="icon-btn" data-go="22">${ic.plus}</button>
      </div>
      <div class="sec-label" style="margin-top:0">Lịch trên thiết bị</div>
      <div class="card">
        <div class="list-row"><span>Lịch cá nhân Google</span><div class="toggle on"></div></div>
        <div class="list-row"><span>Lịch công việc</span><div class="toggle"></div></div>
      </div>
      <div class="sec-label"><span>Nguồn ngày lễ gợi ý</span><span style="color:var(--vermilion);cursor:pointer" data-go="24">Đã nhập ›</span></div>
      <div class="card">
        <div class="list-row"><div><div style="font-weight:500">Ngày lễ Việt Nam</div><div class="xs muted">Cập nhật 10 phút trước</div></div><div class="toggle on"></div></div>
        <div class="list-row"><div><div style="font-weight:500">Ngày lễ Nhật Bản</div><div class="xs muted">Tự động cập nhật</div></div><div class="toggle on"></div></div>
        <div class="list-row"><span>Hàn Quốc · Mỹ · Singapore</span><div class="toggle"></div></div>
      </div>`
  },
  {
    id: '24', phase: '25', slug: '24-imported-events', title: 'Lịch đã nhập',
    route: 'ImportedEventsDestination', cluster: '04. Lịch ngoài (.ics)',
    from: ['23', '11'], to: ['12'],
    summary: 'Xem nhanh sự kiện đã nhập từ lịch ngoài và sao chép 1-chạm sang lịch cá nhân.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sự kiện lịch ngoài</h2>
        <div style="width:42px"></div>
      </div>
      <div class="pills"><span class="pill active">Tất cả</span><span class="pill">Việt Nam</span><span class="pill">Nhật Bản</span></div>
      <div class="card">
        <div class="list-row">
          <div><div style="font-weight:500">Ngày Thành Lập Quốc Gia (JP)</div><div class="xs muted tnum">11/02/2027 · Nhật Bản</div></div>
          <button class="cta subtle sm" data-go="12">Lưu riêng</button>
        </div>
        <div class="list-row">
          <div><div style="font-weight:500">Xuân Phân (Vernal Equinox)</div><div class="xs muted tnum">21/03/2027 · Nhật Bản</div></div>
          <button class="cta subtle sm" data-go="12">Lưu riêng</button>
        </div>
      </div>`
  },
  {
    id: '25', phase: '26', slug: '25-quotes', title: 'Danh ngôn',
    route: 'QuotesDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['01', '10'], to: ['59'],
    summary: 'Không gian đọc danh ngôn tĩnh tại như trang sách giấy dó, kèm lối tạo thiệp thư pháp.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Danh ngôn</h2>
        <button class="icon-btn" data-go="59">${ic.share}</button>
      </div>
      <div class="card hero" style="padding:30px 22px">
        <div class="xs muted" style="letter-spacing:.1em">CÂU NÓI HÔM NAY</div>
        <div class="serif" style="font-style:italic;font-size:22px;line-height:1.55;margin:16px 0 12px">“Uống nước nhớ nguồn,<br>ăn quả nhớ kẻ trồng cây.”</div>
        <div class="small muted">Tục ngữ Việt Nam</div>
        <div style="margin-top:20px"><button class="cta subtle sm" data-go="59">Tạo ảnh Thư Pháp</button></div>
      </div>
      <div class="pills"><span class="pill active">Tất cả</span><span class="pill">Ca dao</span><span class="pill">Gia đình</span><span class="pill">Yêu thích</span></div>
      <div class="card">
        <div class="list-row"><span class="body">“Gần mực thì đen, gần đèn thì rạng.”</span></div>
        <div class="list-row"><span class="body">“Một cây làm chẳng nên non, ba cây chụm lại nên hòn núi cao.”</span></div>
      </div>`
  },
  {
    id: '26', phase: '27', slug: '26-greetings', title: 'Lời chúc',
    route: 'LoiChucDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['10'], to: ['59'],
    summary: 'Kho lời chúc trình bày thoáng rõ theo từng dịp, dễ đọc, sao chép hoặc ghép vào thiệp.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Lời chúc</h2>
        <div style="width:42px"></div>
      </div>
      <div class="pills"><span class="pill active">Tết</span><span class="pill">Mừng thọ</span><span class="pill">Khai trương</span><span class="pill">Tân gia</span></div>
      <div class="card">
        <div class="row-between" style="margin-bottom:10px"><span class="tag gold">Trang trọng · Ông bà</span><button class="cta subtle sm" data-go="59">Làm thiệp</button></div>
        <div class="lead">Kính chúc Ông Bà năm mới Bính Ngọ dồi dào sức khỏe, bách niên giai lão, con cháu sum vầy bình an.</div>
      </div>
      <div class="card" style="text-align:center;padding:22px 16px">
        <div class="serif" style="font-size:18px;line-height:1.7;color:var(--vermilion)">Xuân An Khang · Đức Tài Như Ý<br>Niên Thịnh Vượng · Phúc Thọ Vô Biên</div>
      </div>`
  },
  {
    id: '27', phase: '28', slug: '27-knowledge', title: 'Kiến thức lịch',
    route: 'KienThucDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['10'], to: [],
    summary: 'Trải nghiệm đọc bài kiến thức lịch pháp êm mắt như tạp chí văn hóa.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Kiến thức Lịch</h2>
        <div style="width:42px"></div>
      </div>
      <div class="pills"><span class="pill active">Lịch pháp</span><span class="pill">24 Tiết khí</span><span class="pill">Phong tục</span></div>
      <div class="card" style="padding:22px 20px">
        <div class="xs muted">3 PHÚT ĐỌC</div>
        <div class="serif" style="font-size:21px;font-weight:600;line-height:1.35;margin:8px 0 12px">Vì sao năm 2025 có tháng 6 Nhuận?</div>
        <div class="lead muted">Âm–Dương lịch Việt Nam căn cứ điểm Sóc (trăng mới) và Trung Khí theo múi giờ UTC+7. Tháng âm lịch nào không chứa Trung Khí sẽ trở thành tháng Nhuận để giữ mùa vụ hài hòa...</div>
      </div>
      <div class="card">
        <div class="list-row"><span>Tiết Đại Tuyết & Đông Chí</span>${ic.chevR}</div>
        <div class="list-row"><span>Vòng 60 năm Hoa Giáp</span>${ic.chevR}</div>
      </div>`
  },
  {
    id: '28', phase: '29', slug: '28-van-khan', title: 'Văn khấn',
    route: 'VanKhanDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['10', '43', '13'], to: ['29'],
    summary: 'Chế độ đọc Văn Khấn chữ to, thoáng, giữ sáng màn hình và tự điền ngày Can Chi hôm nay.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Văn Khấn</h2>
        <button class="icon-btn" data-go="29">${ic.plus}</button>
      </div>
      <div class="pills"><span class="pill active">Mùng 1 & Rằm</span><span class="pill">Gia tiên</span><span class="pill">Thần Tài</span><span class="pill">Của tôi</span></div>
      <div class="card soft">
        <div class="row-between"><span class="small">Giữ sáng màn hình khi đọc</span><div class="toggle on"></div></div>
      </div>
      <div class="card" style="padding:22px 20px">
        <div class="serif" style="font-size:20px;font-weight:600;color:var(--vermilion);margin-bottom:12px">Văn khấn Mùng 1 Tháng 11</div>
        <div class="lead" style="line-height:1.85">Nam mô A Di Đà Phật! (3 lần)<br><br>Hôm nay là ngày <strong>01 tháng 11 năm Bính Ngọ</strong> (ngày Giáp Tý). Tín chủ con thành tâm sửa biện hương hoa lễ vật kính dâng...</div>
        <div style="margin-top:16px"><button class="cta subtle sm" data-go="29">Nhân bản & sửa bài này</button></div>
      </div>`
  },
  {
    id: '29', phase: '30', slug: '29-van-khan-edit', title: 'Soạn văn khấn',
    route: 'VanKhanEditDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['28'], to: ['28'],
    summary: 'Soạn bài văn khấn gia đình gọn nhẹ, chèn nhanh ngày Âm lịch tự động.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Bài khấn riêng</h2>
        <button class="cta sm" data-go="28">Lưu</button>
      </div>
      <div class="card col">
        <input class="input-mock" value="Văn khấn Gia tiên họ Nguyễn" readonly>
        <div class="pills" style="margin:4px 0 0"><span class="pill">+ Ngày Âm</span><span class="pill">+ Can Chi</span><span class="pill">+ Tín chủ</span></div>
        <div class="input-mock" style="min-height:240px;line-height:1.75">Nam mô A Di Đà Phật!<br>Hôm nay ngày {{NgayAmHomNay}}, tín chủ con là {{TinChu}} cùng toàn gia...</div>
      </div>`
  },
  {
    id: '30', phase: '31', slug: '30-van-te', title: 'Văn tế',
    route: 'VanTeDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['10'], to: [],
    summary: 'Đọc Văn Tế trang nghiêm, nổi bật từng khổ đang phát giọng đọc tiếng Việt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Văn Tế</h2>
        <span class="tag">0.85x</span>
      </div>
      <div class="seg"><button class="seg-btn active">Gia Tiên</button><button class="seg-btn">Thần Nông</button><button class="seg-btn">Kỳ Yên</button></div>
      <div class="card" style="padding:22px 20px">
        <div class="serif" style="font-size:17px;line-height:1.85;border-left:2.5px solid var(--gold);padding-left:14px">
          “Duy Cộng hòa Xã hội Chủ nghĩa Việt Nam, tuế thứ Bính Ngọ niên, thập nhất nguyệt, sơ nhất nhật...”
        </div>
        <div class="small muted" style="margin-top:14px">Chú giải: <em>Tuế thứ</em> là năm theo Can Chi; <em>Sơ nhất nhật</em> là ngày Mùng 1.</div>
      </div>
      <button class="cta">▶ Đọc Văn Tế (Đọc thành tiếng)</button>`
  },
  {
    id: '31', phase: '32', slug: '31-loi-phat-day', title: 'Lời Phật dạy',
    route: 'LoiPhatDayDestination', cluster: '05. Văn hóa & Văn khấn',
    from: ['10'], to: [],
    summary: 'Không gian chiêm niệm Kinh Pháp Cú thanh tịnh, nhiều khoảng thở.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Lời Phật Dạy</h2>
        <span class="tag gold">Ngày Trai</span>
      </div>
      <div class="card hero" style="padding:32px 22px">
        <div class="xs muted" style="letter-spacing:.1em">KINH PHÁP CÚ · KỆ 01</div>
        <div class="serif" style="font-size:20px;line-height:1.75;margin:18px 0">“Ý dẫn đầu các pháp,<br>Ý làm chủ, ý tạo;<br>Nếu với ý thanh tịnh,<br>An lạc bước theo sau.”</div>
        <div class="row" style="justify-content:center;margin-top:14px">
          <button class="cta subtle sm">▶ Nghe kệ</button>
          <button class="cta outline sm">Chia sẻ</button>
        </div>
      </div>
      <div class="pills" style="justify-content:center"><span class="pill active">Phẩm Song Yếu</span><span class="pill">Phẩm Tâm</span><span class="pill">Phẩm An Lạc</span></div>`
  },
  {
    id: '32', phase: '33', slug: '32-personal-profile', title: 'Hồ sơ cá nhân',
    route: 'SettingsSectionDestination("profile")', cluster: '06. Phong thủy & La Kinh',
    from: ['05'], to: ['05', '33', '35', '38', '44'],
    summary: 'Hồ sơ ngày giờ sinh gọn gàng, tính sẵn Bản Mệnh & Cung Phi để tự điền cho các công cụ.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Hồ sơ Bản mệnh</h2>
        <button class="cta sm" data-go="05">Lưu</button>
      </div>
      <div class="card hero">
        <div class="serif" style="font-size:24px;font-weight:600;color:var(--vermilion)">Giáp Tuất · 1994</div>
        <div class="muted" style="margin-top:4px">Sơn Đầu Hỏa · Cung Càn (Tây Tứ Mệnh)</div>
      </div>
      <div class="card col">
        <input class="input-mock" value="Nguyễn Minh Anh" readonly>
        <div class="grid-2">
          <div class="input-mock tnum">15/08/1994</div>
          <div class="input-mock">Giờ Thìn · Nam</div>
        </div>
        <div class="xs muted">Lưu riêng trên máy để tự điền nhanh khi xem tuổi, la bàn & tử vi.</div>
      </div>`
  },
  {
    id: '33', phase: '34', slug: '33-age-compatibility', title: 'Xem tuổi hợp',
    route: 'XemTuoiDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10', '32'], to: [],
    summary: 'Điểm hòa hợp tổng quan lớn ở giữa, 3 dòng phân tích ngắn gọn không rối chữ.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Xem Tuổi Hợp</h2>
        <span class="tag">Mốc Tết</span>
      </div>
      <div class="seg"><button class="seg-btn active">Đôi lứa</button><button class="seg-btn">Làm ăn</button><button class="seg-btn">Nhóm</button></div>
      <div class="card hero">
        <div class="small muted">Giáp Tuất 1994 · Bính Tý 1996</div>
        <div class="serif tnum" style="font-size:52px;font-weight:700;color:var(--jade);margin:6px 0">78<span style="font-size:18px;font-weight:500">/100</span></div>
        <div class="small" style="font-weight:600;color:var(--jade)">Hài hòa · Thiên Y Đại Cát</div>
      </div>
      <div class="card">
        <div class="list-row"><span>Cung Phi Bát Trạch</span><strong style="color:var(--jade)" class="tnum">25 / 25</strong></div>
        <div class="list-row"><span>Địa Chi & Thiên Can</span><strong class="tnum">27 / 35</strong></div>
        <div class="list-row"><span>Ngũ Hành Nạp Âm</span><strong style="color:var(--gold)" class="tnum">18 / 30</strong></div>
      </div>`
  },
  {
    id: '34', phase: '35', slug: '34-auspicious-date-picker', title: 'Chọn ngày tốt',
    route: 'ChonNgayDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10', '03', '35'], to: ['03', '12'],
    summary: 'Chọn việc → hiện ngay top ngày đẹp nhất trong 60 ngày tới kèm lý do ngắn gọn.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Chọn Ngày Tốt</h2>
        <span class="tag jade">60 ngày</span>
      </div>
      <div class="pills"><span class="pill active">Khai trương</span><span class="pill">Cưới hỏi</span><span class="pill">Động thổ</span><span class="pill">Nhập trạch</span></div>
      <div class="card soft"><div class="row-between small"><span>Hợp tuổi <strong>1994</strong> · Tránh Tam Nương</span><div class="toggle on"></div></div></div>
      <div class="card">
        <div class="row-between">
          <div><div style="font-size:16px;font-weight:600" class="tnum">Thứ Tư, 09/12/2026</div><div class="small muted">01/11 Bính Ngọ · Hoàng Đạo Thanh Long</div></div>
          <span class="tag jade tnum">92đ</span>
        </div>
        <div class="divider"></div>
        <div class="grid-2">
          <button class="cta subtle sm" style="width:100%" data-go="03">Chi tiết ngày</button>
          <button class="cta sm" style="width:100%" data-go="12">+ Tạo sự kiện</button>
        </div>
      </div>`
  },
  {
    id: '35', phase: '36', slug: '35-house-building-age', title: 'Tuổi làm nhà',
    route: 'LamNhaDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10', '32'], to: ['34'],
    summary: '3 kết luận rõ ràng (Tam Tai · Kim Lâu · Hoang Ốc) + gợi ý năm đẹp gần nhất.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Tuổi Làm Nhà</h2>
        <span class="tag tnum">2026</span>
      </div>
      <div class="card hero">
        <div class="small muted">Gia chủ Giáp Tuất 1994 · 33 tuổi mụ</div>
        <div class="serif" style="font-size:22px;font-weight:600;color:var(--seal);margin:8px 0">Nên mượn tuổi năm 2026</div>
        <div class="small muted">Năm đẹp tiếp theo của gia chủ: <strong style="color:var(--jade)">2027 (Đinh Mùi)</strong></div>
      </div>
      <div class="card">
        <div class="list-row"><span>Tam Tai</span><span class="tag jade">Không phạm</span></div>
        <div class="list-row"><span>Kim Lâu</span><span class="tag seal">Phạm Kim Lâu Tử</span></div>
        <div class="list-row"><span>Hoang Ốc</span><span class="tag seal">Lục Hoang Ốc</span></div>
      </div>
      <button class="cta" data-go="34">Chọn ngày Động thổ →</button>`
  },
  {
    id: '36', phase: '37', slug: '36-lo-ban-ruler', title: 'Thước Lỗ Ban',
    route: 'LoBanDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10'], to: [],
    summary: 'Thước Lỗ Ban 3 hệ tinh sạch với số đo trung tâm lớn và thanh kéo mượt mắt.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Thước Lỗ Ban</h2>
        <div style="width:42px"></div>
      </div>
      <div class="card hero" style="padding:18px">
        <div class="xs muted">KÍCH THƯỚC ĐANG ĐO</div>
        <div class="serif tnum" style="font-size:44px;font-weight:700;color:var(--vermilion);margin:4px 0">810 <span style="font-size:18px;font-weight:500">mm</span></div>
        <div class="tag jade">Đỏ cả 3 hệ thước (Đại Cát)</div>
      </div>
      <div class="card" style="padding:14px">
        <svg viewBox="0 0 340 132" width="100%" style="border-radius:12px;overflow:hidden">
          <rect x="0" y="0" width="95" height="36" rx="6" fill="var(--paperShade)"/><rect x="100" y="0" width="140" height="36" rx="6" fill="var(--vermilion)"/><rect x="245" y="0" width="95" height="36" rx="6" fill="var(--paperShade)"/>
          <text x="170" y="22" text-anchor="middle" font-size="11" fill="var(--paper)" font-weight="600">52.2cm · Tể Tướng</text>
          <rect x="0" y="46" width="85" height="36" rx="6" fill="var(--paperShade)"/><rect x="90" y="46" width="160" height="36" rx="6" fill="var(--vermilion)"/><rect x="255" y="46" width="85" height="36" rx="6" fill="var(--paperShade)"/>
          <text x="170" y="68" text-anchor="middle" font-size="11" fill="var(--paper)" font-weight="600">42.9cm · Tài Vượng</text>
          <rect x="0" y="92" width="95" height="36" rx="6" fill="var(--paperShade)"/><rect x="100" y="92" width="140" height="36" rx="6" fill="var(--vermilion)"/><rect x="245" y="92" width="95" height="36" rx="6" fill="var(--paperShade)"/>
          <text x="170" y="114" text-anchor="middle" font-size="11" fill="var(--paper)" font-weight="600">38.8cm · Đăng Khoa</text>
          <line x1="170" y1="0" x2="170" y2="132" stroke="var(--ink)" stroke-width="1.8" stroke-dasharray="3 3"/>
        </svg>
        <div class="pills" style="margin:12px 0 0;justify-content:center">
          <span class="pill active tnum">810 mm</span><span class="pill tnum">1070 mm</span><span class="pill tnum">1260 mm</span>
        </div>
      </div>`
  },
  {
    id: '37', phase: '38', slug: '37-feng-shui-plants', title: 'Cây phong thủy',
    route: 'CayDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10', '32'], to: [],
    summary: 'Gợi ý cây phong thủy tinh tế theo mệnh Hỏa/Mộc, mỗi cây chỉ hiện thông tin thiết yếu.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Cây Phong Thủy</h2>
        <span class="tag vermilion">Mệnh Hỏa</span>
      </div>
      <div class="pills"><span class="pill active">Hợp mệnh</span><span class="pill">Mộc</span><span class="pill">Hỏa</span><span class="pill">Kim</span></div>
      <div class="card">
        <div class="list-row"><div><div style="font-weight:600">Trầu Bà Đế Vương Đỏ</div><div class="xs muted">Bàn làm việc · Dễ chăm</div></div><span class="tag jade">Bản mệnh</span></div>
        <div class="list-row"><div><div style="font-weight:600">Cây Kim Ngân</div><div class="xs muted">Phòng khách · Mộc sinh Hỏa</div></div><span class="tag jade">Tương sinh</span></div>
        <div class="list-row"><div><div style="font-weight:600">Cây Hồng Môn</div><div class="xs muted">Để xa tầm thú cưng</div></div><span class="tag gold">Lưu ý</span></div>
      </div>`
  },
  {
    id: '38', phase: '39', slug: '38-compass', title: 'La bàn',
    route: 'CompassDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['10', '32'], to: ['39'],
    summary: 'La bàn phong thủy tối giản, mặt số thoáng nhẹ với 2 vùng tốt Bát Trạch.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">La Bàn</h2>
        <button class="cta subtle sm" data-go="39">La Kinh 8 vòng</button>
      </div>
      <div class="card hero" style="padding:22px 16px">
        <div class="serif tnum" style="font-size:38px;font-weight:700;color:var(--vermilion)">168.5° Nam</div>
        <div class="small muted" style="margin-top:2px">Sơn Bính · Cung Càn (Tây Tứ Mệnh)</div>
        <svg viewBox="0 0 220 220" width="210" height="210" style="margin:16px auto;display:block">
          <circle cx="110" cy="110" r="100" fill="var(--paper)" stroke="var(--divider)" stroke-width="1.5"/>
          <circle cx="110" cy="110" r="78" fill="none" stroke="var(--gold)" stroke-width="1" opacity="0.5"/>
          <path d="M110,110 L110,14 A96,96 0 0,1 178,42 Z" fill="var(--jade)" opacity="0.16"/>
          <path d="M110,110 L42,178 A96,96 0 0,1 14,110 Z" fill="var(--jade)" opacity="0.16"/>
          <text x="110" y="28" text-anchor="middle" font-size="11" font-weight="700" fill="var(--vermilion)">BẮC</text>
          <text x="110" y="202" text-anchor="middle" font-size="11" font-weight="600" fill="var(--inkFaint)">NAM</text>
          <text x="195" y="114" text-anchor="middle" font-size="11" font-weight="600" fill="var(--inkFaint)">Đ</text>
          <text x="25" y="114" text-anchor="middle" font-size="11" font-weight="600" fill="var(--inkFaint)">T</text>
          <polygon points="110,42 105,110 115,110" fill="var(--vermilion)"/>
          <polygon points="110,178 105,110 115,110" fill="var(--divider)"/>
          <circle cx="110" cy="110" r="5" fill="var(--gold)"/>
        </svg>
        <div class="grid-2">
          <button class="cta subtle sm" style="width:100%">Khóa góc</button>
          <button class="cta sm" style="width:100%" data-go="39">Mở La Kinh →</button>
        </div>
      </div>`
  },
  {
    id: '39', phase: '40', slug: '39-geomancy', title: 'La Kinh 8 vòng',
    route: 'GeomancyDestination', cluster: '06. Phong thủy & La Kinh',
    from: ['38', '10'], to: [],
    summary: 'La Kinh 8 vòng thanh mảnh kèm bảng đọc gọn Hướng · Tọa · Tuyến.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">La Kinh 8 Vòng</h2>
        <span class="tag vermilion tnum">168.5°</span>
      </div>
      <div class="card hero" style="padding:20px">
        <svg viewBox="0 0 220 220" width="196" height="196" style="display:block;margin:0 auto">
          ${[96, 84, 72, 60, 48, 36, 24, 12].map((r, i) => `<circle cx="110" cy="110" r="${r}" fill="none" stroke="${i === 0 ? 'var(--gold)' : 'var(--divider)'}" stroke-width="${i === 0 ? 1.8 : 1}"/>`).join('')}
          <line x1="110" y1="10" x2="110" y2="210" stroke="var(--vermilion)" stroke-width="1.2" opacity="0.8"/>
          <line x1="10" y1="110" x2="210" y2="110" stroke="var(--vermilion)" stroke-width="1.2" opacity="0.8"/>
          <circle cx="110" cy="110" r="8" fill="var(--vermilion)"/>
        </svg>
      </div>
      <div class="card">
        <div class="list-row"><span>Hướng / Tọa</span><strong>Bính (168.5°) · Tọa Nhâm</strong></div>
        <div class="list-row"><span>Thấu Địa Long</span><strong>Đinh Tỵ</strong></div>
        <div class="list-row"><span>Độ cân bằng hướng</span><span class="tag jade">An toàn</span></div>
      </div>`
  },
  {
    id: '40', phase: '41', slug: '40-family-tree', title: 'Gia phả',
    route: 'FamilyDestination', cluster: '07. Gia phả & Xưng hô',
    from: ['10'], to: ['41', '11'],
    summary: 'Cây Gia Phả thanh thoát với đường cong mềm, thẻ thành viên tối giản và đồng bộ ngày Giỗ.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Gia Phả</h2>
        <button class="cta subtle sm" data-go="41">Xưng hô</button>
      </div>
      <div class="seg"><button class="seg-btn active">Miền Bắc</button><button class="seg-btn">Miền Trung</button><button class="seg-btn">Miền Nam</button></div>
      <div class="card" style="padding:18px 10px">
        <svg viewBox="0 0 330 220" width="100%">
          <path d="M165,48 C165,72 88,68 88,96" fill="none" stroke="var(--divider)" stroke-width="1.6"/>
          <path d="M165,48 C165,72 242,68 242,96" fill="none" stroke="var(--divider)" stroke-width="1.6"/>
          <line x1="88" y1="142" x2="88" y2="168" stroke="var(--divider)" stroke-width="1.6"/>
          <rect x="92" y="6" width="146" height="42" rx="12" fill="var(--paperShade)"/>
          <text x="165" y="24" text-anchor="middle" font-size="11.5" font-weight="600" fill="var(--ink)">Ông Nguyễn Văn An</text>
          <text x="165" y="38" text-anchor="middle" font-size="9.5" fill="var(--vermilion)">Giỗ 15/11 Âm · Đời 1</text>
          <rect x="20" y="96" width="136" height="44" rx="12" fill="var(--surface)" stroke="var(--divider)"/>
          <text x="88" y="115" text-anchor="middle" font-size="11" font-weight="600" fill="var(--ink)">Cha · Nguyễn Minh</text>
          <text x="88" y="130" text-anchor="middle" font-size="9.5" fill="var(--inkFaint)">1965 · Đời 2</text>
          <rect x="174" y="96" width="136" height="44" rx="12" fill="var(--surface)" stroke="var(--divider)"/>
          <text x="242" y="115" text-anchor="middle" font-size="11" font-weight="600" fill="var(--ink)">Chú · Nguyễn Hùng</text>
          <text x="242" y="130" text-anchor="middle" font-size="9.5" fill="var(--inkFaint)">1969 · Đời 2</text>
          <rect x="20" y="168" width="136" height="42" rx="12" fill="var(--vermilion)"/>
          <text x="88" y="187" text-anchor="middle" font-size="11" font-weight="600" fill="var(--paper)">Tôi · Minh Anh</text>
          <text x="88" y="201" text-anchor="middle" font-size="9.5" fill="var(--paper)" opacity="0.85">1994 · Đời 3</text>
        </svg>
      </div>
      <div class="grid-2">
        <button class="cta subtle" data-go="11">Đồng bộ Giỗ</button>
        <button class="cta" data-go="41">Tra xưng hô →</button>
      </div>`
  },
  {
    id: '41', phase: '42', slug: '41-family-relations', title: 'Xưng hô họ hàng',
    route: 'FamilyRelationsDestination', cluster: '07. Gia phả & Xưng hô',
    from: ['40'], to: [],
    summary: 'Hiển thị trực diện cách gọi 2 chiều giữa 2 thành viên theo 3 miền Bắc – Trung – Nam.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Xưng hô 3 miền</h2>
        <div style="width:42px"></div>
      </div>
      <div class="grid-2" style="margin-bottom:14px">
        <div class="card" style="margin:0"><div class="xs muted">Người A</div><strong>Minh Anh (Tôi)</strong></div>
        <div class="card" style="margin:0"><div class="xs muted">Người B</div><strong>Nguyễn Thị Lan</strong></div>
      </div>
      <div class="card hero">
        <div class="xs muted">Tôi → Cha → Ông nội → Em gái Cha</div>
        <div class="serif" style="font-size:32px;font-weight:700;color:var(--vermilion);margin:10px 0 4px">Gọi là Cô · Xưng Cháu</div>
        <div class="small muted">Miền Bắc: Cô · Miền Trung: O · Miền Nam: Cô</div>
      </div>`
  },
  {
    id: '42', phase: '43', slug: '42-zodiac-signs', title: '12 Cung Hoàng Đạo',
    route: 'ZodiacDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10', '32'], to: [],
    summary: 'Lưới cung hoàng đạo nhẹ nhàng kèm 1 thẻ tóm tắt tính cách dễ đọc.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">12 Cung Hoàng Đạo</h2>
        <div style="width:42px"></div>
      </div>
      <div class="pills"><span class="pill">Bạch Dương</span><span class="pill">Kim Ngưu</span><span class="pill active">Sư Tử</span><span class="pill">Thiên Bình</span><span class="pill">Nhân Mã</span></div>
      <div class="card hero">
        <div class="xs muted">23/07 – 22/08 · NGUYÊN TỐ LỬA</div>
        <div class="serif" style="font-size:28px;font-weight:600;color:var(--vermilion);margin:8px 0">Sư Tử (Leo)</div>
        <div class="body muted">Nhiệt huyết, hào sảng và giàu năng lượng dẫn dắt. Hòa hợp nhất với Bạch Dương và Nhân Mã.</div>
      </div>`
  },
  {
    id: '43', phase: '44', slug: '43-horoscope-cuu-dieu', title: 'Sao hạn Cửu Diệu',
    route: 'HoroscopeDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10', '32'], to: ['28'],
    summary: 'Kết quả Sao Chiếu Mệnh & Hạn Năm thoáng mắt, kèm bảng rút gọn cho cả gia đình.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Sao Hạn Cửu Diệu</h2>
        <span class="tag tnum">2026</span>
      </div>
      <div class="card hero">
        <div class="small muted">Nam · Giáp Tuất 1994 (33 tuổi mụ)</div>
        <div class="serif" style="font-size:28px;font-weight:600;color:var(--jade);margin:8px 0 4px">Sao Thái Dương</div>
        <div class="small muted">Cát tinh chủ công danh · Hạn Toán Tận</div>
        <div style="margin-top:16px"><button class="cta subtle sm" data-go="28">Xem Văn khấn dâng sao ›</button></div>
      </div>
      <div class="sec-label">Gia đình năm 2026</div>
      <div class="card">
        <div class="list-row"><span>Cha (1965 · 62t)</span><span class="small muted">Thái Bạch · Thiên Tinh</span></div>
        <div class="list-row"><span>Mẹ (1968 · 59t)</span><span class="small" style="color:var(--jade);font-weight:600">Mộc Đức · Tam Kheo</span></div>
      </div>`
  },
  {
    id: '44', phase: '45', slug: '44-tu-vi-chart', title: 'Lá số Tử Vi',
    route: 'LaSoDestination', cluster: '08. Tử Vi & Huyền học',
    from: ['10', '32'], to: [],
    summary: 'Lá số Tử Vi 12 cung sáng rõ, nhấn nổi Cung Mệnh và tách chi tiết sao xuống thẻ dưới.',
    render: (ic) => `
      <div class="app-bar">
        <button class="icon-btn" data-back>${ic.back}</button>
        <h2 class="app-bar-title">Lá Số Tử Vi</h2>
        <span class="tag gold">12 Cung</span>
      </div>
      <div class="tuvi-grid">
        <div class="tuvi-cell"><strong>Tỵ · Tật</strong><br><span style="color:var(--vermilion)">Thái Dương</span></div>
        <div class="tuvi-cell"><strong>Ngọ · Tài</strong><br><span style="color:var(--jade)">Vũ Khúc</span></div>
        <div class="tuvi-cell"><strong>Mùi · Tử</strong><br>Thiên Đồng</div>
        <div class="tuvi-cell"><strong>Thân · Phu</strong><br><span style="color:var(--vermilion)">Tham Lang</span></div>
        <div class="tuvi-cell"><strong>Thìn · Di</strong><br>Thiên Cơ</div>
        <div class="tuvi-center">
          <div class="serif" style="font-size:13px;font-weight:700;color:var(--vermilion)">THIÊN BÀN</div>
          <div class="small" style="font-weight:600;margin-top:2px">Minh Anh</div>
          <div class="xs muted tnum">1994 · Hỏa Lục Cục</div>
        </div>
        <div class="tuvi-cell"><strong>Dậu · Huynh</strong><br>Cự Môn</div>
        <div class="tuvi-cell"><strong>Mão · Nô</strong><br>Phá Quân</div>
        <div class="tuvi-cell" style="border-color:var(--vermilion);background:color-mix(in srgb,var(--vermilion) 8%,var(--surface))"><strong style="color:var(--vermilion)">Tuất · MỆNH</strong><br><strong>Tử Vi [M]</strong></div>
        <div class="tuvi-cell"><strong>Dần · Quan</strong><br>Liêm Trinh</div>
        <div class="tuvi-cell"><strong>Sửu · Điền</strong><br>Thất Sát</div>
        <div class="tuvi-cell"><strong>Tý · Phúc</strong><br>Thiên Lương</div>
        <div class="tuvi-cell"><strong>Hợi · Phụ</strong><br>Thiên Đồng</div>
      </div>
      <div class="card" style="margin-top:12px">
        <div class="card-title"><span>Cung Mệnh (Tuất)</span><span class="tag vermilion">Đại Vận 26–35</span></div>
        <div class="small muted">Chính tinh: Tử Vi (Miếu), Thiên Tướng (Đắc). Phụ tinh: Văn Xương, Hóa Khoa.</div>
      </div>`
  }
);
