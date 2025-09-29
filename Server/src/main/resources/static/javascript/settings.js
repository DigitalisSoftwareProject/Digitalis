// /js/settings.js
import { getBackendUrl, setBackendUrl, resetBackendUrl, normalizeUrl } from "./config.js";
import { apiFetch } from "./api.js";

const form = document.getElementById("backend-url-form");
const input = document.getElementById("backendUrl");
const statusEl = document.getElementById("statusMsg");
const btnReset = document.getElementById("resetUrl");
const btnTest = document.getElementById("testUrl");

// Module-Skripte sind "deferred", aber sicher ist sicher:
document.addEventListener("DOMContentLoaded", () => {
    if (input) input.value = getBackendUrl();
});

function showStatus(text, kind = "ok") {
    if (!statusEl) return;
    statusEl.textContent = text;
    statusEl.hidden = false;
    statusEl.className = `StatusMsg StatusMsg--${kind}`;
}

form?.addEventListener("submit", (e) => {
    e.preventDefault(); // kein POST an Server
    try {
        const normalized = normalizeUrl(input.value);
        setBackendUrl(normalized);
        input.value = normalized;
        showStatus("URL gespeichert (lokal im Browser).", "ok");
    } catch (err) {
        showStatus(err.message || "Ungültige URL.", "err");
    }
});

btnReset?.addEventListener("click", () => {
    resetBackendUrl();
    input.value = getBackendUrl();
    showStatus("Auf Standard-URL zurückgesetzt.", "ok");
});

btnTest?.addEventListener("click", async () => {
    try {
        // einfacher öffentlicher Test-Endpunkt (CORS okay)
        const res = await apiFetch("/get");
        if (res.ok) showStatus("Verbindung erfolgreich.", "ok");
        else showStatus(`Fehler: ${res.status}`, "err");
    } catch {
        showStatus("Test fehlgeschlagen. Prüfe die URL.", "err");
    }
});
