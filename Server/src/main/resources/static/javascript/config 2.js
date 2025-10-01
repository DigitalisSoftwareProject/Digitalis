// /js/config.js
const STORAGE_KEY = "backendUrl";

function readDefaultFromDom() {
    const meta = document.querySelector('meta[name="backend-url-default"]');
    return meta?.content?.trim() ?? "";
}

export function normalizeUrl(url) {
    const u = new URL(url);
    if (!["http:", "https:"].includes(u.protocol)) throw new Error("Nur http(s) erlaubt");
    u.pathname = u.pathname.replace(/\/+$/, "");
    return u.toString().replace(/\/+$/, "");
}

export function getBackendUrl() {
    const saved = localStorage.getItem(STORAGE_KEY)?.trim();
    return saved || readDefaultFromDom();
}

export function setBackendUrl(url) {
    const normalized = normalizeUrl(url);
    localStorage.setItem(STORAGE_KEY, normalized);
    return normalized;
}

export function resetBackendUrl() {
    localStorage.removeItem(STORAGE_KEY);
}
