document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById('searchbar');
    const list = document.getElementById('list');
    const emptyEl = document.querySelector('.empty');

    if (!input || !list) return;

    const items = Array.from(list.querySelectorAll('li'));

    // Normalisieren: Kleinschreibung + Umlaute/Diakritika raus
    const norm = s => (s || '')
        .toLowerCase()
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '');

    function applyFilter() {
        const q = norm(input.value.trim());
        let visible = 0;

        items.forEach(li => {
            const text = norm(li.textContent);
            const show = !q || text.includes(q);
            li.style.display = show ? '' : 'none';
            if (show) visible++;
        });

        if (emptyEl) emptyEl.hidden = visible > 0;
    }

    input.addEventListener('input', applyFilter);

    // ESC leert das Feld
    input.addEventListener('keydown', e => {
        if (e.key === 'Escape') {
            input.value = '';
            applyFilter();
        }
    });

    // Direkt initial prüfen
    applyFilter();
});
