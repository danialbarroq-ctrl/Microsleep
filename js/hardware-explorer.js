/* ==========================================================================
   HARDWARE EXPLORER JS - INTERACTIVE EXPLODED VIEW & COMPONENT EXPLORER
   ========================================================================== */

const HARDWARE_COMPONENTS = [
  {
    id: 1,
    title: 'Outer Shell',
    desc: 'Cangkang luar berbasis helm KYT dengan warna Matte Black. Dirancang untuk aerodinamisme tinggi dan kekuatan mekanis prima.',
    fungsi: 'Melindungi kepala pengendara dari benturan fisik luar dan menjadi cangkang terintegrasi bagi seluruh komponen elektronik.',
    specs: {
      'Base Helmet': 'KYT Open/Full-Face',
      'Finish': 'Matte Black',
      'Dimensions': '360 mm x 270 mm x 270 mm',
      'Material': 'High-Impact Polycarbonate'
    }
  },
  {
    id: 2,
    title: 'Impact Absorption',
    desc: 'Lapisan peredam benturan berlapis Expanded Polystyrene (EPS) berkerapatan tinggi yang menyerap energi dampak secara optimal.',
    fungsi: 'Menyerap dan mendistribusikan energi benturan kinetik untuk mengurangi risiko cedera kepala saat terjadi insiden.',
    specs: {
      'Material': 'High-Density EPS Foam',
      'Structure': 'Multi-Density Core',
      'Safety Standard': 'SNI Base Certified'
    }
  },
  {
    id: 3,
    title: 'Adjustable Interior',
    desc: 'Bantalan interior ergonomis yang dapat disesuaikan untuk kenyamanan kepala serta menjaga sirkulasi udara normal.',
    fungsi: 'Memberikan kenyamanan posisi pakai helm serta mengamankan penempatan modul aktuator haptic pada cheek pad.',
    specs: {
      'Padding': 'Hypoallergenic Washable Fabric',
      'Airflow Impact': 'Normal Retention (Skor 4/5)',
      'Fitment': 'Adjustable Cheek Pads'
    }
  },
  {
    id: 4,
    title: 'Dual Battery',
    desc: 'Sistem baterai ganda terintegrasi dengan port pengisian USB-C universal.',
    fungsi: 'Menyediakan catu daya teregulasi 5V ke seluruh unit pemrosesan (Orange Pi, ESP32, kamera, dan aktuator).',
    specs: {
      'Type': 'Dual Li-ion Cell System',
      'Charging Port': 'USB-C Fast Charging',
      'Power Output': '5V Regulated Rail'
    }
  },
  {
    id: 5,
    title: 'Orange Pi Zero 3',
    desc: 'Unit pemrosesan citra utama yang menjalankan algoritma Eye Aspect Ratio (EAR) secara real-time.',
    fungsi: 'Memproses feed video dari kamera, mendeteksi titik landmark mata, dan menghitung skor bukaan kelopak mata untuk mengidentifikasi microsleep.',
    specs: {
      'CPU': 'Quad-core Allwinner H618',
      'Architecture': 'ARM Cortex-A53',
      'Primary Task': 'Computer Vision & EAR Processing'
    }
  },
  {
    id: 6,
    title: 'ESP32-S3',
    desc: 'Mikrokontroler berdaya rendah untuk manajemen sensor buckle, pemrosesan sinyal fisik, dan kontrol respon haptic.',
    fungsi: 'Mengelola pembacaan sinyal I/O sensor Hall Effect dan mengendalikan sinyal pemicu aktuator getar saat kondisi berbahaya terdeteksi.',
    specs: {
      'Processor': 'Dual-core Xtensa 32-bit LX7',
      'Connectivity': 'Bluetooth 5.0 / Wi-Fi',
      'Primary Task': 'Sensor I/O & Actuator Control'
    }
  },
  {
    id: 7,
    title: 'Webcam JETE HD 1080p',
    desc: 'Kamera definisi tinggi terintegrasi yang menangkap pergerakan kelopak mata pengendara secara presisi dalam berbagai kondisi cahaya.',
    fungsi: 'Menangkap sampel gambar pergerakan area mata pengendara secara kontinu pada rate 30 frame per detik.',
    specs: {
      'Resolution': '1080p Full HD (30 FPS)',
      'Field of View': 'Wide-Angle Optimized',
      'Mounting': 'Internal Micro-housing'
    }
  },
  {
    id: 8,
    title: 'Hall Effect Sensor',
    desc: 'Sensor magnetik pembaca kondisi penguncian buckle helm secara otomatis.',
    fungsi: 'Membaca kondisi medan magnetik pengait helm untuk mendeteksi apakah sabuk pengunci telah terpasang dan terkunci secara aman.',
    specs: {
      'Buckle Detection': 'Hall Effect Magnetic Sensor',
      'Mechanism': 'Magnetic Interlock Circuit',
      'Status Read': 'Locked / Unlocked Warning'
    }
  },
  {
    id: 9,
    title: 'Haptic Actuator',
    desc: 'Aktuator getar berfrekuensi tinggi untuk memberikan peringatan fisik seketika kepada pengendara.',
    fungsi: 'Menghasilkan getaran haptic langsung pada interior helm untuk memberikan peringatan fisik seketika saat bahaya microsleep terdeteksi.',
    specs: {
      'Type': 'High-Frequency Vibration Motor',
      'Alert Timing': '< 0.45 Detik Respon Physical Warning',
      'Control Source': 'ESP32-S3 Output Gate'
    }
  }
];

document.addEventListener('DOMContentLoaded', () => {
  const selectorContainer = document.getElementById('hardwareSelectorList');
  const detailPanel = document.getElementById('hardwareDetailPanel');
  const pins = document.querySelectorAll('.hotspot-pin');

  if (!selectorContainer || !detailPanel) return;

  // Render selector buttons
  function renderSelectors() {
    selectorContainer.innerHTML = HARDWARE_COMPONENTS.map(comp => `
      <button class="hardware-selector-btn ${comp.id === 1 ? 'active' : ''}" data-id="${comp.id}">
        <div class="hardware-btn-left">
          <span class="hardware-num">0${comp.id}</span>
          <span class="hardware-title-text">${comp.title}</span>
        </div>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"></polyline></svg>
      </button>
    `).join('');
  }

  // Display component detail
  function selectComponent(id) {
    const comp = HARDWARE_COMPONENTS.find(c => c.id === Number(id));
    if (!comp) return;

    // Update active class on buttons
    document.querySelectorAll('.hardware-selector-btn').forEach(btn => {
      btn.classList.toggle('active', Number(btn.dataset.id) === comp.id);
    });

    // Update active class on pins
    pins.forEach(pin => {
      pin.classList.toggle('active', Number(pin.dataset.id) === comp.id);
    });

    // Update Panel
    detailPanel.innerHTML = `
      <div class="hardware-detail-num">COMPONENT 0${comp.id} / 09</div>
      <h3 class="hardware-detail-title">${comp.title}</h3>
      <p class="hardware-detail-desc">${comp.desc}</p>

      <div style="background:var(--accent-red-subtle); border-left:3px solid var(--accent-red); padding:0.85rem 1rem; border-radius:var(--radius-sm); margin-bottom:1.25rem;">
        <div style="font-family:var(--font-mono); font-size:0.75rem; font-weight:700; color:var(--accent-red); text-transform:uppercase; margin-bottom:0.25rem;">FUNGSI UTAMA</div>
        <p style="font-size:0.9rem; color:var(--text-primary); font-weight:600; margin:0; line-height:1.4;">${comp.fungsi}</p>
      </div>

      <div class="hardware-detail-specs">
        <h4 style="font-size:0.8rem; font-family:var(--font-mono); color:var(--text-muted); text-transform:uppercase; margin-bottom:0.75rem;">SPESIFIKASI TEKNIS</h4>
        ${Object.entries(comp.specs).map(([k, v]) => `
          <div class="spec-item">
            <span style="color:var(--text-secondary);">${k}:</span>
            <strong style="font-family:var(--font-mono); color:var(--text-primary);">${v}</strong>
          </div>
        `).join('')}
      </div>
    `;
  }

  // Event Listeners
  renderSelectors();
  selectComponent(1);

  selectorContainer.addEventListener('click', (e) => {
    const btn = e.target.closest('.hardware-selector-btn');
    if (btn) {
      selectComponent(btn.dataset.id);
    }
  });

  pins.forEach(pin => {
    pin.addEventListener('click', () => {
      selectComponent(pin.dataset.id);
    });
  });
});
