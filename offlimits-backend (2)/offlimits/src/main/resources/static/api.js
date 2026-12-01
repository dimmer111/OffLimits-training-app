// Közös API-kliens. Ha a frontendet a Spring Boot szolgálja ki (http://localhost:8080), ugyanarra a szerverre hív.
// Ha máshonnan nyitod meg (pl. IntelliJ beépített szerver, localhost:63342), a 8080-as backendet hívja.
(() => {
  const BASE = location.port === "8080" ? "" : "http://localhost:8080";
  const T = "ol_token";

  async function req(method, path, body) {
    const headers = {};
    const t = localStorage.getItem(T);
    if (t) headers.Authorization = "Bearer " + t;
    if (body !== undefined) headers["Content-Type"] = "application/json";
    let r;
    try {
      r = await fetch(BASE + "/api" + path, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
      });
    } catch (e) {
      throw "Cannot reach the server. Is the backend running?";
    }
    let d = null;
    try {
      d = await r.json();
    } catch (e) {}
    if (!r.ok) throw (d && d.error) || "Request failed (" + r.status + ").";
    return d;
  }

  window.Api = {
    get: (p) => req("GET", p),
    post: (p, b) => req("POST", p, b === undefined ? {} : b),
    put: (p, b) => req("PUT", p, b === undefined ? {} : b),
    del: (p) => req("DELETE", p),
    hasToken: () => !!localStorage.getItem(T),
    setToken: (t) => localStorage.setItem(T, t),
    clearToken: () => localStorage.removeItem(T),
  };
})();
