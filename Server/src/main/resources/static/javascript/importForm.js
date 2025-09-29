const fileInput = document.getElementById('fileInput');
const fileList = document.getElementById('fileList');
const removeBtn = document.getElementById('removeFileBtn');

// Zeigt den Dateinamen an, sobald eine Datei ausgewählt wird
fileInput.addEventListener('change', (e) => {
    const file = e.target.files[0];
    if (file) {
        fileList.textContent = file.name;
        removeBtn.style.display = 'inline-block';
    } else {
        fileList.textContent = '';
        removeBtn.style.display = 'none';
    }
});

// Entfernen-Button setzt Auswahl zurück
removeBtn.addEventListener('click', () => {
    fileInput.value = '';              // Auswahl leeren
    fileList.textContent = '';         // Anzeige leeren
    removeBtn.style.display = 'none';  // Button wieder verstecken
});

// Drag&Drop-Handling 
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
    if (e.dataTransfer.files.length > 0) {
        fileInput.files = e.dataTransfer.files;
        fileList.textContent = fileInput.files[0].name;
        removeBtn.style.display = 'inline-block';
    }
});
