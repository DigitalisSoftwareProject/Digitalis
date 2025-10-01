// /js/api.js
import { getBackendUrl } from "./config.js";

export async function apiFetch(path, options = {}) {
    const base = getBackendUrl();
    const url = `${base}${path.startsWith("/") ? "" : "/"}${path}`;
    return fetch(url, { credentials: "include", ...options });
}
