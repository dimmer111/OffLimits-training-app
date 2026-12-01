(() => {
  const DAYS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];
  // Az állapot a szerverről jön ({plan, log, pr}); minden módosítás a friss állapotot adja vissza.
  let cache = { plan: {}, log: [], pr: {} };
  const get = () => cache;
  const mut = async (p) => (cache = await p);
  const weekStart = () => {
    const n = new Date();
    n.setHours(0, 0, 0, 0);
    n.setDate(n.getDate() - ((n.getDay() + 6) % 7));
    return n;
  };
  const dayOf = (t) => DAYS[(t.getDay() + 6) % 7];
  window.Data = {
    DAYS,
    get,
    load: () => mut(Api.get("/data")),
    exercises: () => Api.get("/exercises"),
    today: () => dayOf(new Date()),
    addEx: (day, { id, name, cat }) =>
      mut(Api.post("/plan/exercises", { day, id: id ? +id : null, name, cat })),
    upd: (day, i, p) =>
      mut(Api.put("/plan/exercises/" + i, { sets: p.sets, reps: p.reps, kg: p.kg })),
    del: (day, i) => mut(Api.del("/plan/exercises/" + i)),
    finish: (day, minutes) => mut(Api.post("/workouts/finish", { day, minutes })),
    delLog: (i) => mut(Api.del("/workouts/" + i)),
    seedDemo: () => mut(Api.post("/workouts/demo")),
    week() {
      const d = get(),
        s = weekStart(),
        days = [
          ...new Set(
            d.log.filter((l) => new Date(l.date) >= s).map((l) => l.day),
          ),
        ];
      return {
        days,
        planned: DAYS.filter((x) => (d.plan[x] || []).length),
        done: days.length,
      };
    },
    stats() {
      const d = get(),
        L = d.log,
        now = new Date(),
        ws = weekStart(),
        days = new Set(L.map((l) => new Date(l.date).toDateString()));
      let s = 0,
        c = new Date();
      if (!days.has(c.toDateString())) c.setDate(c.getDate() - 1);
      while (days.has(c.toDateString())) {
        s++;
        c.setDate(c.getDate() - 1);
      }
      return {
        streak: s,
        total: L.length,
        minutes: L.reduce((a, l) => a + l.minutes, 0),
        pr: d.pr,
        weekVol: L.filter((l) => new Date(l.date) >= ws).reduce(
          (a, l) => a + l.volume,
          0,
        ),
        month: L.filter((l) => {
          const t = new Date(l.date);
          return (
            t.getMonth() === now.getMonth() &&
            t.getFullYear() === now.getFullYear()
          );
        }).length,
      };
    },
    csv: () => {
      const q = (v) => '"' + String(v).replace(/"/g, '""') + '"';
      return (
        "\ufeffDate,Workout,Exercises,Total weight (kg),Duration (min)\n" +
        get()
          .log.map((l) =>
            [
              q(new Date(l.date).toLocaleDateString("en-US")),
              q(l.name),
              l.count,
              l.volume,
              l.minutes,
            ].join(","),
          )
          .join("\n")
      );
    },
  };
})();
