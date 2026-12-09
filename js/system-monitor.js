/* ==========================================================================
   SYSTEM MONITOR JS - LIVE PROTOTYPE TELEMETRY & SIMULATION ENGINE
   ========================================================================== */

class SystemMonitor {
  constructor() {
    this.isSimulating = false;
    this.isConnected = false;
    this.simulationInterval = null;
    this.earChartCanvas = null;
    this.earData = Array(30).fill(0.32);

    // Status State
    this.state = {
      eyeStatus: 'Waiting',
      earValue: 0.32,
      buckleStatus: 'Unknown',
      alertStatus: 'Inactive',
      systemStatus: 'Not Connected',
      deviceInfo: 'Orange Pi Zero 3 / ESP32-S3',
      endpoint: 'ws://192.168.1.100:8080/ws'
    };
  }

  init() {
    this.bindDOM();
    this.renderUI();
  }

  bindDOM() {
    this.simToggleBtn = document.getElementById('toggleSimBtn');
    this.simBanner = document.getElementById('simulationBanner');
    this.statusPill = document.getElementById('deviceStatusPill');
    this.statusDot = document.getElementById('statusDot');
    this.statusText = document.getElementById('deviceStatusText');

    this.eyeStatusEl = document.getElementById('telemetryEyeStatus');
    this.earValueEl = document.getElementById('telemetryEarVal');
    this.buckleStatusEl = document.getElementById('telemetryBuckleStatus');
    this.alertStatusEl = document.getElementById('telemetryAlertStatus');
    this.configEndpointBtn = document.getElementById('configEndpointBtn');

    if (this.simToggleBtn) {
      this.simToggleBtn.addEventListener('click', () => this.toggleSimulation());
    }

    if (this.configEndpointBtn) {
      this.configEndpointBtn.addEventListener('click', () => this.promptEndpointConfig());
    }
  }

  toggleSimulation() {
    this.isSimulating = !this.isSimulating;
    if (this.isSimulating) {
      this.simToggleBtn.textContent = 'Matikan Simulasi';
      this.simBanner.style.display = 'flex';
      this.statusText.textContent = 'PROTOTYPE SIMULATED';
      this.statusDot.classList.add('active');
      this.startSimulationEngine();
    } else {
      this.simToggleBtn.textContent = 'Aktifkan Mode Simulasi';
      this.simBanner.style.display = 'none';
      this.statusText.textContent = 'PROTOTYPE NOT CONNECTED';
      this.statusDot.classList.remove('active');
      this.stopSimulationEngine();
      this.resetState();
    }
  }

  startSimulationEngine() {
    let tick = 0;
    this.simulationInterval = setInterval(() => {
      tick++;
      // Generate synthetic EAR data
      let isBlinking = (tick % 15 === 0);
      let isMicrosleep = (tick > 40 && tick < 55);

      if (isMicrosleep) {
        this.state.earValue = 0.14 + (Math.random() * 0.04);
        this.state.eyeStatus = 'MICROSLEEP DETECTED!';
        this.state.alertStatus = 'HAPTIC ALARM ACTIVE';
        this.state.buckleStatus = 'LOCKED';
      } else if (isBlinking) {
        this.state.earValue = 0.18;
        this.state.eyeStatus = 'Blink';
        this.state.alertStatus = 'Inactive';
        this.state.buckleStatus = 'LOCKED';
      } else {
        this.state.earValue = 0.31 + (Math.random() * 0.04);
        this.state.eyeStatus = 'Eyes Open (Normal)';
        this.state.alertStatus = 'Inactive';
        this.state.buckleStatus = (tick % 25 === 0) ? 'UNLOCKED WARNING' : 'LOCKED';
      }

      this.renderUI();
    }, 400);
  }

  stopSimulationEngine() {
    if (this.simulationInterval) {
      clearInterval(this.simulationInterval);
      this.simulationInterval = null;
    }
  }

  resetState() {
    this.state.eyeStatus = 'Waiting';
    this.state.earValue = 0.00;
    this.state.buckleStatus = 'Unknown';
    this.state.alertStatus = 'Inactive';
    this.renderUI();
  }

  promptEndpointConfig() {
    const current = this.state.endpoint;
    const input = prompt('Masukkan WebSocket/API Endpoint Orange Pi Prototype:', current);
    if (input !== null && input.trim() !== '') {
      this.state.endpoint = input.trim();
      alert(`Endpoint dikonfigurasi ke: ${this.state.endpoint}\nStatus: Menunggu koneksi perangkat asli...`);
    }
  }

  renderUI() {
    if (this.eyeStatusEl) this.eyeStatusEl.textContent = this.state.eyeStatus;
    if (this.earValueEl) this.earValueEl.textContent = Number(this.state.earValue).toFixed(2);
    if (this.buckleStatusEl) this.buckleStatusEl.textContent = this.state.buckleStatus;
    if (this.alertStatusEl) {
      this.alertStatusEl.textContent = this.state.alertStatus;
      if (this.state.alertStatus.includes('ACTIVE')) {
        this.alertStatusEl.style.color = '#EF4444';
      } else {
        this.alertStatusEl.style.color = '#10B981';
      }
    }
  }
}

document.addEventListener('DOMContentLoaded', () => {
  window.systemMonitor = new SystemMonitor();
  window.systemMonitor.init();
});
