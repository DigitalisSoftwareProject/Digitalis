//XML-Erkennung + Fehlermeldung
const XML_MIMES = new Set(['application/xml', 'text/xml']);
const statusEl = document.getElementById('statusMsg'); // falls vorhanden (optional)

function looksLikeXml(file) {
    const nameOk = /\.xml$/i.test(file.name || '');
    const typeOk = XML_MIMES.has(file.type) || file.type === ''; // manche Browser liefern ''
    return nameOk && typeOk;
}

function showError(msg) {
    if (statusEl) { statusEl.textContent = msg; statusEl.hidden = false; }
    else { alert(msg); }
}

const fileInput = document.getElementById('fileInput');
const fileList = document.getElementById('fileList');
const removeBtn = document.getElementById('removeFileBtn');

// Auswahl über Dialog
fileInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (!file) {
        fileList.textContent = '';
        removeBtn.style.display = 'none';
        return;
    }
    if (!looksLikeXml(file)) {
        fileInput.value = '';
        fileList.textContent = '';
        removeBtn.style.display = 'none';
        showError('Bitte nur .xml-Dateien auswählen.');
        return;
    }
    fileList.textContent = file.name;
    removeBtn.style.display = 'inline-block';
});

// Entfernen-Button
removeBtn.addEventListener('click', () => {
    fileInput.value = '';
    fileList.textContent = '';
    removeBtn.style.display = 'none';
    if (statusEl) statusEl.hidden = true;
});

// Drag & Drop
const dropzone = document.getElementById('dropzone');

dropzone.addEventListener('dragover', (e) => {
    e.preventDefault();
    dropzone.classList.add('Dropzone--over');
});

dropzone.addEventListener('dragleave', () => {
    dropzone.classList.remove('Dropzone--over');
});

dropzone.addEventListener('drop', (e) => {
    e.preventDefault();
    dropzone.classList.remove('Dropzone--over');
    const file = e.dataTransfer.files?.[0];
    if (!file) return;

    if (!looksLikeXml(file)) {
        showError('Bitte nur .xml-Dateien ablegen.');
        return;
    }

    // Datei setzen + UI aktualisieren
    const dt = new DataTransfer();
    dt.items.add(file);
    fileInput.files = dt.files;

    fileList.textContent = file.name;
    removeBtn.style.display = 'inline-block';
});
