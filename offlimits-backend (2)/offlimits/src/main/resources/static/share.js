(() => {
  // A megosztott tervek listája a szerverről jön; minden módosítás a friss listát adja vissza.
  let cache = [];
  const mut = async (p) => (cache = await p);

  window.Share = {
    all: () => cache,
    load: () => mut(Api.get("/shared")),
    avg(p) {
      const v = Object.values(p.ratings || {});
      return v.length ? v.reduce((a, b) => a + b, 0) / v.length : 0;
    },
    count: (p) => Object.keys(p.ratings || {}).length,
    publish: (day, title, desc) => mut(Api.post("/shared", { day, title, desc })),
    rate(pid, n) {
      const m = Auth.me(),
        p = cache.find((x) => x.id === pid);
      if (p && p.authorId === m.id) return Promise.reject("You can't rate your own plan.");
      if (!(n >= 1 && n <= 10)) return Promise.resolve();
      return mut(Api.put("/shared/" + pid + "/rating", { rating: n }));
    },
    comment(pid, text) {
      text = text.trim().slice(0, 300);
      if (!text) return Promise.resolve();
      return mut(Api.post("/shared/" + pid + "/comments", { text }));
    },
    delComment: (pid, cid) => mut(Api.del("/shared/" + pid + "/comments/" + cid)),
    remove: (pid) => mut(Api.del("/shared/" + pid)),
  };
})();
