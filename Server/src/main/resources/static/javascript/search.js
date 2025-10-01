// filter.js
document.addEventListener('DOMContentLoaded', () => {
    const inputs = document.querySelectorAll('[data-filter-target]');
    if (!inputs.length) return;

    inputs.forEach(initFilter);
});

function initFilter(input) {
    const targetSel = input.getAttribute('data-filter-target');
    const itemSel = input.getAttribute('data-filter-item');
    const emptySel = input.getAttribute('data-filter-empty');

    const container = document.querySelector(targetSel);
    if (!container) return;

    const items = Array.from(container.querySelectorAll(itemSel));
    const emptyEl = emptySel ? document.querySelector(emptySel) : null;

    const norm = s => (s || '').toLowerCase()
        .normalize('NFD')       // trennt Umlaute, Akzente
        .replace(/[\u0300-\u036f]/g, ''); // entfernt diakritische Zeichen

    function apply() {
        const q = norm(input.value.trim());
        let visible = 0;

        items.forEach(el => {
            const text = norm(el.textContent);
            const show = !q || text.includes(q);
            // Unterschied: für TR brauchen wir "table-row", für LI reicht ""
            const isRow = el.tagName === 'TR';
            el.style.display = show ? (isRow ? 'table-row' : '') : 'none';
            if (show) visible++;
        });

        if (emptyEl) emptyEl.style.display = visible ? 'none' : 'block';
    }

    input.addEventListener('input', apply);
    input.addEventListener('keydown', e => {
        if (e.key === 'Escape') { input.value = ''; apply(); }
    });

    apply();
}
