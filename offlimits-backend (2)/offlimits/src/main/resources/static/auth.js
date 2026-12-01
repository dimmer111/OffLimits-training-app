(() => {
  const A = document.body.dataset.access || "user";
  const L = [
    ["index.html", "Home"],
    ["attekintes.html", "My Overview"],
    ["edzesterv.html", "My Weekly Plan"],
    ["gyakorlattar.html", "Exercise Library"],
    ["kozosseg.html", "Community"],
    ["profil.html", "My Profile"],
    ["kapcsolat.html", "Contact &amp; FAQ"],
  ];
  const esc = (s) =>
    String(s).replace(/[&<>"']/g, (c) => "&#" + c.charCodeAt(0) + ";");
  let user = null,
    usersCache = [],
    msgsCache = [];
  const me = () => user;
  const admin = () => user?.role === "admin";
  function toast(m, err) {
    let t = document.getElementById("toast");
    if (!t) {
      t = document.createElement("div");
      t.id = "toast";
      t.className = "toast-message";
      document.body.append(t);
    }
    t.textContent = m;
    t.classList.toggle("err", !!err);
    t.classList.add("visible");
    setTimeout(() => t.classList.remove("visible"), 2800);
  }
  const Auth = (window.Auth = {
    me,
    toast,
    esc,
    users: () => usersCache,
    async loadUsers() {
      if (admin()) usersCache = await Api.get("/admin/users");
    },
    async login(email, pw) {
      const d = await Api.post("/auth/login", { email, password: pw });
      Api.setToken(d.token);
      user = d.user;
    },
    async register(name, email, pw) {
      const d = await Api.post("/auth/register", { name, email, password: pw });
      Api.setToken(d.token);
      user = d.user;
    },
    logout() {
      Api.clearToken();
      location.href = "index.html";
    },
    async update({ name, goal, level }) {
      user = await Api.put("/auth/profile", { name, goal, level });
    },
    async setActive(id, v) {
      await Api.put("/admin/users/" + id + "/active", { active: v });
      await Auth.loadUsers();
    },
    async remove(id) {
      await Api.del("/admin/users/" + id);
      await Auth.loadUsers();
    },
    async changePassword(o, n) {
      if (n.length < 8) throw "The new password must be at least 8 characters.";
      await Api.post("/auth/change-password", { oldPassword: o, newPassword: n });
    },
    async sendMsg(m) {
      await Api.post("/messages", m);
    },
    messages: () => msgsCache,
    async loadMessages() {
      if (admin()) msgsCache = await Api.get("/admin/messages");
    },
    async setRead(id, v) {
      await Api.put("/admin/messages/" + id + "/read", { read: v });
      await Auth.loadMessages();
    },
    async delMsg(id) {
      await Api.del("/admin/messages/" + id);
      await Auth.loadMessages();
    },
    async onLogin(e) {
      e.preventDefault();
      const i = e.target.querySelectorAll("input");
      try {
        await Auth.login(i[0].value, i[1].value);
        const n = new URLSearchParams(location.search).get("next");
        location.href = [...L.map((l) => l[0]), "admin.html"].includes(n)
          ? n
          : "attekintes.html";
      } catch (x) {
        toast(String(x), 1);
      }
    },
    async onRegister(e) {
      e.preventDefault();
      const i = e.target.querySelectorAll("input");
      if (i[2].value.length < 8)
        return toast("Password must be at least 8 characters.", 1);
      if (i[2].value !== i[3].value)
        return toast("The two passwords do not match.", 1);
      try {
        await Auth.register(i[0].value, i[1].value, i[2].value);
        location.href = "attekintes.html";
      } catch (x) {
        toast(String(x), 1);
      }
    },
  });
  function nav(u) {
    const h = document.getElementById("site-nav");
    if (!h) return;
    const cur = location.pathname.split("/").pop() || "index.html";
    const links = u
      ? [...L, ...(u.role === "admin" ? [["admin.html", "Admin Panel"]] : [])]
          .map(
            ([f, t]) =>
              `<li class="nav-item"><a class="nav-link${f === cur ? " active" : ""}" href="${f}">${t}</a></li>`,
          )
          .join("")
      : "";
    const g = u && u.name.trim().split(/\s+/)[0];
    const right = u
      ? `<li class="nav-item ms-lg-2"><span class="nav-user"><i class="bi bi-person-circle"></i> ${esc(g)}</span></li><li class="nav-item"><button class="btn btn-outline-light btn-sm" onclick="Auth.logout()">Log out</button></li>`
      : `<li class="nav-item"><a class="btn btn-outline-light" href="#belepes">Log in</a></li><li class="nav-item"><a class="btn btn-pulse" href="#regisztracio">Sign up</a></li>`;
    h.outerHTML = `<nav class="navbar navbar-expand-lg navbar-dark fixed-top iron-nav" aria-label="Main navigation"><div class="container"><a class="navbar-brand fw-bold" href="index.html">OFF <span>LIMITS</span></a><button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav" aria-controls="mainNav" aria-expanded="false" aria-label="Toggle navigation"><span class="navbar-toggler-icon"></span></button><div class="collapse navbar-collapse" id="mainNav"><ul class="navbar-nav ms-auto align-items-lg-center gap-lg-2">${links}${right}</ul></div></div></nav>`;
  }
  function bind(u) {
    if (!u) return;
    const p = u.name.trim().split(/\s+/), g = p[0];
    const v = {
      first: g,
      firstEx: g + "!",
      name: u.name,
      email: u.email,
      initials: (p.length > 1 ? g[0] + p[p.length - 1][0] : g.slice(0, 2)).toUpperCase(),
      heroName:
        esc(g) +
        (p.length > 1 ? " <span>" + esc(p.slice(1).join(" ")) + "</span>" : ""),
    };
    document.querySelectorAll("[data-bind]").forEach((e) => {
      const k = e.dataset.bind;
      k === "heroName" ? (e.innerHTML = v[k]) : (e.textContent = v[k]);
    });
  }
  addEventListener("DOMContentLoaded", async () => {
    if (Api.hasToken()) {
      try {
        user = await Api.get("/auth/me");
      } catch (e) {
        Api.clearToken(); // lejárt token / letiltott fiók
      }
    }
    const u = user;
    if (A !== "public" && !u) {
      location.replace(
        "index.html?next=" + location.pathname.split("/").pop() + "#belepes",
      );
      return;
    }
    if (A === "admin" && u.role !== "admin") {
      location.replace("attekintes.html");
      return;
    }
    document
      .querySelectorAll(u ? "[data-guest-only]" : "[data-user-only]")
      .forEach((e) => e.remove());
    nav(u);
    bind(u);
    if (u && u.role !== "admin" && window.Data) {
      try {
        await Data.load();
      } catch (e) {
        toast(String(e), 1);
      }
    }
    document.body.classList.add("ready");
    dispatchEvent(new Event("authready"));
  });
})();
