/* ==========================================================================
   CAMERA JS - STRICT USER-INITIATED CAMERA FEED & PERMISSION CONTROLLER
   ========================================================================== */

class CameraController {
  constructor() {
    this.stream = null;
    this.videoElement = null;
    this.placeholderElement = null;
    this.startBtn = null;
    this.stopBtn = null;
    this.statusText = null;
  }

  init() {
    this.videoElement = document.getElementById('cameraVideo');
    this.placeholderElement = document.getElementById('cameraPlaceholder');
    this.startBtn = document.getElementById('startCameraBtn');
    this.stopBtn = document.getElementById('stopCameraBtn');
    this.statusText = document.getElementById('cameraStatusText');

    if (this.startBtn) {
      this.startBtn.addEventListener('click', () => this.startCamera());
    }

    if (this.stopBtn) {
      this.stopBtn.addEventListener('click', () => this.stopCamera());
    }
  }

  async startCamera() {
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      this.updateStatus('Browser Anda tidak mendukung akses media stream kamera.', 'error');
      return;
    }

    try {
      this.updateStatus('Meminta izin akses kamera...', 'info');
      this.stream = await navigator.mediaDevices.getUserMedia({
        video: { width: { ideal: 1280 }, height: { ideal: 720 }, facingMode: 'user' }
      });

      if (this.videoElement) {
        this.videoElement.srcObject = this.stream;
        this.videoElement.style.display = 'block';
        if (this.placeholderElement) this.placeholderElement.style.display = 'none';
      }

      if (this.startBtn) this.startBtn.style.display = 'none';
      if (this.stopBtn) this.stopBtn.style.display = 'inline-flex';

      this.updateStatus('Kamera Aktif — Pemantauan lokal berjalan', 'success');
    } catch (err) {
      console.error('Camera Access Error:', err);
      let errorMsg = 'Gagal mengakses kamera.';
      if (err.name === 'NotAllowedError' || err.name === 'PermissionDeniedError') {
        errorMsg = 'Akses kamera ditolak oleh pengguna. Silakan izinkan pada browser.';
      } else if (err.name === 'NotFoundError' || err.name === 'DevicesNotFoundError') {
        errorMsg = 'Perangkat kamera tidak ditemukan.';
      } else if (err.name === 'NotReadableError' || err.name === 'TrackStartError') {
        errorMsg = 'Kamera sedang digunakan oleh aplikasi lain.';
      } else if (err.name === 'SecurityError') {
        errorMsg = 'Akses kamera memerlukan HTTPS atau localhost.';
      }
      this.updateStatus(errorMsg, 'error');
    }
  }

  stopCamera() {
    if (this.stream) {
      this.stream.getTracks().forEach(track => track.stop());
      this.stream = null;
    }

    if (this.videoElement) {
      this.videoElement.srcObject = null;
      this.videoElement.style.display = 'none';
    }

    if (this.placeholderElement) {
      this.placeholderElement.style.display = 'flex';
    }

    if (this.startBtn) this.startBtn.style.display = 'inline-flex';
    if (this.stopBtn) this.stopBtn.style.display = 'none';

    this.updateStatus('Kamera Dihentikan (Privasi Terjaga)', 'info');
  }

  updateStatus(msg, type = 'info') {
    if (this.statusText) {
      this.statusText.textContent = msg;
      if (type === 'error') {
        this.statusText.style.color = '#EF4444';
      } else if (type === 'success') {
        this.statusText.style.color = '#10B981';
      } else {
        this.statusText.style.color = '#94A3B8';
      }
    }
  }
}

document.addEventListener('DOMContentLoaded', () => {
  window.cameraController = new CameraController();
  window.cameraController.init();
});
