/* ==========================================================================
   EXTENSION MANAGER JS - EXTENSION ASSET CENTER MANAGEMENT & ZIP PARSER
   ========================================================================== */

class ExtensionManager {
  constructor() {
    this.extensions = [];
    this.activeExtensionId = null;
  }

  async init() {
    await window.extensionStorage.init();
    await this.loadExtensionsFromStorage();
    this.bindDOM();
    this.renderLibrary();
  }

  bindDOM() {
    this.dropzone = document.getElementById('extensionDropzone');
    this.fileInput = document.getElementById('extensionFileInput');
    this.libraryContainer = document.getElementById('extensionList');
    this.urlInput = document.getElementById('extensionUrlInput');
    this.loadUrlBtn = document.getElementById('loadUrlBtn');

    if (this.dropzone && this.fileInput) {
      this.dropzone.addEventListener('click', () => this.fileInput.click());

      this.dropzone.addEventListener('dragover', (e) => {
        e.preventDefault();
        this.dropzone.classList.add('dragover');
      });

      this.dropzone.addEventListener('dragleave', () => {
        this.dropzone.classList.remove('dragover');
      });

      this.dropzone.addEventListener('drop', (e) => {
        e.preventDefault();
        this.dropzone.classList.remove('dragover');
        if (e.dataTransfer.files.length > 0) {
          this.handleFileUpload(e.dataTransfer.files);
        }
      });

      this.fileInput.addEventListener('change', (e) => {
        if (e.target.files.length > 0) {
          this.handleFileUpload(e.target.files);
        }
      });
    }

    if (this.loadUrlBtn && this.urlInput) {
      this.loadUrlBtn.addEventListener('click', () => {
        const url = this.urlInput.value.trim();
        if (url) this.loadExtensionFromUrl(url);
      });
    }
  }

  async loadExtensionsFromStorage() {
    this.extensions = await window.extensionStorage.getAllExtensions();
  }

  async handleFileUpload(files) {
    const fileList = Array.from(files);

    // Check if zip package uploaded
    const zipFile = fileList.find(f => f.name.endsWith('.zip'));

    if (zipFile) {
      await this.processZipPackage(zipFile);
    } else {
      await this.processRawFiles(fileList);
    }

    await this.loadExtensionsFromStorage();
    this.renderLibrary();
  }

  async processRawFiles(files) {
    const entryHtml = files.find(f => f.name.endsWith('.html') || f.name.endsWith('.htm'));
    if (!entryHtml) {
      alert('Peringatan: Paket file yang diunggah memerlukan setidaknya satu file HTML utama (index.html).');
    }

    const extId = 'ext_' + Date.now();
    const extName = entryHtml ? entryHtml.name.replace(/\.[^/.]+$/, "") : files[0].name;

    const fileMap = {};
    for (const f of files) {
      fileMap[f.name] = {
        name: f.name,
        type: f.type,
        size: f.size,
        blob: f
      };
    }

    const extensionData = {
      id: extId,
      name: extName,
      desc: `Extracted ${files.length} asset file(s)`,
      entryPoint: entryHtml ? entryHtml.name : files[0].name,
      files: fileMap,
      addedAt: new Date().toLocaleDateString(),
      size: (files.reduce((acc, f) => acc + f.size, 0) / 1024).toFixed(1) + ' KB',
      enabled: true
    };

    await window.extensionStorage.saveExtension(extensionData);
  }

  async processZipPackage(zipFile) {
    if (typeof JSZip === 'undefined') {
      alert('Library JSZip sedang dimuat, silakan coba beberapa detik lagi.');
      return;
    }

    try {
      const zip = await JSZip.loadAsync(zipFile);
      const fileMap = {};
      let entryPoint = 'index.html';

      for (const relativePath of Object.keys(zip.files)) {
        const zipEntry = zip.files[relativePath];
        if (!zipEntry.dir) {
          const blob = await zipEntry.async('blob');
          const fileName = relativePath.split('/').pop();
          fileMap[relativePath] = {
            name: relativePath,
            type: blob.type,
            size: blob.size,
            blob: blob
          };
          if (fileName.toLowerCase() === 'index.html') {
            entryPoint = relativePath;
          }
        }
      }

      const extId = 'ext_' + Date.now();
      const extName = zipFile.name.replace('.zip', '');

      const extensionData = {
        id: extId,
        name: extName,
        desc: `ZIP package containing ${Object.keys(fileMap).length} files`,
        entryPoint: entryPoint,
        files: fileMap,
        addedAt: new Date().toLocaleDateString(),
        size: (zipFile.size / 1024).toFixed(1) + ' KB',
        enabled: true
      };

      await window.extensionStorage.saveExtension(extensionData);
    } catch (err) {
      console.error('ZIP extraction failed:', err);
      alert('Gagal mengekstrak file ZIP. Pastikan format ZIP valid.');
    }
  }

  async loadExtensionFromUrl(url) {
    const extId = 'ext_url_' + Date.now();
    const extName = new URL(url).hostname || 'Remote Extension';

    const extensionData = {
      id: extId,
      name: extName,
      desc: `Remote extension URL: ${url}`,
      url: url,
      isExternalUrl: true,
      addedAt: new Date().toLocaleDateString(),
      size: 'Remote',
      enabled: true
    };

    await window.extensionStorage.saveExtension(extensionData);
    await this.loadExtensionsFromStorage();
    this.renderLibrary();
    this.urlInput.value = '';
  }

  async removeExtension(id) {
    if (confirm('Apakah Anda yakin ingin menghapus extension ini?')) {
      await window.extensionStorage.deleteExtension(id);
      if (this.activeExtensionId === id) {
        window.extensionRuntime.stopExtension();
      }
      await this.loadExtensionsFromStorage();
      this.renderLibrary();
    }
  }

  renderLibrary() {
    if (!this.libraryContainer) return;

    if (this.extensions.length === 0) {
      this.libraryContainer.innerHTML = `
        <div style="text-align:center; padding:2rem 1rem; color:var(--text-muted);">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="margin-bottom:0.5rem;"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path></svg>
          <p style="font-weight:600; color:var(--text-primary); font-size:0.95rem;">No Extensions Added Yet</p>
          <p style="font-size:0.8rem; margin-top:0.25rem;">Upload extension files or ZIP to populate the Asset Center.</p>
        </div>
      `;
      return;
    }

    this.libraryContainer.innerHTML = this.extensions.map(ext => `
      <div class="extension-item-card ${this.activeExtensionId === ext.id ? 'active' : ''}">
        <div class="extension-item-header">
          <span class="extension-name">${ext.name}</span>
          <span style="font-family:var(--font-mono); font-size:0.75rem; color:var(--text-muted);">${ext.size}</span>
        </div>
        <p style="font-size:0.8rem; color:var(--text-secondary); line-height:1.3;">${ext.desc}</p>
        <div class="extension-actions" style="margin-top:0.4rem;">
          <button class="btn btn-primary btn-sm" onclick="window.extensionManager.runExtension('${ext.id}')">Run</button>
          <button class="btn btn-outline btn-sm" onclick="window.extensionManager.shareExtension('${ext.id}')">Share / QR</button>
          <button class="btn btn-danger btn-sm" onclick="window.extensionManager.removeExtension('${ext.id}')">Delete</button>
        </div>
      </div>
    `).join('');
  }

  async runExtension(id) {
    this.activeExtensionId = id;
    this.renderLibrary();
    const ext = await window.extensionStorage.getExtensionById(id);
    if (ext) {
      window.extensionRuntime.launchExtension(ext);
    }
  }

  async shareExtension(id) {
    const ext = await window.extensionStorage.getExtensionById(id);
    if (!ext) return;

    if (ext.isExternalUrl) {
      alert(`Extension URL:\n${ext.url}`);
    } else {
      alert(`Extension local ID: ${ext.id}\nStored locally in IndexedDB.`);
    }
  }
}

document.addEventListener('DOMContentLoaded', () => {
  window.extensionManager = new ExtensionManager();
  window.extensionManager.init();
});
