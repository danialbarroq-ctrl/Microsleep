/* ==========================================================================
   EXTENSION RUNTIME JS - ISOLATED BLOB URL IFRAME EXECUTION ENVIRONMENT
   ========================================================================== */

class ExtensionRuntime {
  constructor() {
    this.iframe = null;
    this.container = null;
    this.activeObjectUrls = [];
    this.currentExt = null;
  }

  init() {
    this.iframe = document.getElementById('extensionPreviewIframe');
    this.container = document.getElementById('extensionPreviewContainer');
    this.titleEl = document.getElementById('previewTitle');
    this.statusEl = document.getElementById('previewStatus');

    this.stopBtn = document.getElementById('stopPreviewBtn');
    this.reloadBtn = document.getElementById('reloadPreviewBtn');
    this.fullscreenBtn = document.getElementById('fullscreenPreviewBtn');

    if (this.stopBtn) this.stopBtn.addEventListener('click', () => this.stopExtension());
    if (this.reloadBtn) this.reloadBtn.addEventListener('click', () => this.reloadExtension());
    if (this.fullscreenBtn) this.fullscreenBtn.addEventListener('click', () => this.toggleFullscreen());
  }

  async launchExtension(ext) {
    this.cleanupBlobUrls();
    this.currentExt = ext;

    if (this.titleEl) this.titleEl.textContent = `Preview: ${ext.name}`;
    if (this.statusEl) {
      this.statusEl.textContent = 'Running (Sandboxed)';
      this.statusEl.style.color = '#10B981';
    }

    if (ext.isExternalUrl) {
      this.iframe.src = ext.url;
      return;
    }

    // Map extension files to Blob URLs
    const blobMap = {};
    for (const [path, fileObj] of Object.entries(ext.files)) {
      const url = URL.createObjectURL(fileObj.blob);
      this.activeObjectUrls.push(url);
      blobMap[path] = url;
    }

    let entryPath = ext.entryPoint || 'index.html';
    const entryFile = ext.files[entryPath] || Object.values(ext.files)[0];

    if (!entryFile) {
      alert('Error: Extension entry point could not be resolved.');
      return;
    }

    let htmlText = await entryFile.blob.text();

    // Replace relative paths in HTML with Blob URLs
    for (const [path, blobUrl] of Object.entries(blobMap)) {
      const regex = new RegExp(`(["'])${path.replace(/[-\/\\^$*+?.()|[\]{}]/g, '\\$&')}(["'])`, 'g');
      htmlText = htmlText.replace(regex, `$1${blobUrl}$2`);
    }

    const htmlBlob = new Blob([htmlText], { type: 'text/html' });
    const htmlBlobUrl = URL.createObjectURL(htmlBlob);
    this.activeObjectUrls.push(htmlBlobUrl);

    this.iframe.src = htmlBlobUrl;
  }

  stopExtension() {
    this.cleanupBlobUrls();
    if (this.iframe) this.iframe.src = 'about:blank';
    if (this.titleEl) this.titleEl.textContent = 'Preview Runtime Idle';
    if (this.statusEl) {
      this.statusEl.textContent = 'Stopped';
      this.statusEl.style.color = '#94A3B8';
    }
  }

  reloadExtension() {
    if (this.currentExt) {
      this.launchExtension(this.currentExt);
    }
  }

  toggleFullscreen() {
    if (this.iframe) {
      if (this.iframe.requestFullscreen) {
        this.iframe.requestFullscreen();
      } else if (this.iframe.webkitRequestFullscreen) {
        this.iframe.webkitRequestFullscreen();
      }
    }
  }

  cleanupBlobUrls() {
    this.activeObjectUrls.forEach(url => URL.revokeObjectURL(url));
    this.activeObjectUrls = [];
  }
}

document.addEventListener('DOMContentLoaded', () => {
  window.extensionRuntime = new ExtensionRuntime();
  window.extensionRuntime.init();
});
