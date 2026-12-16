"use strict";
(() => {
  const el = id => document.getElementById(id);
  const key = "calepin.terrain.v1";
  const roles = ["SSIAP 1 · Agent", "SSIAP 2 · Chef d’équipe"];
  const questions = new Map();
  function pair(scene) {
    return scene.questions.map((q, level) => scene.id + "-" + level);
  }
  for (const scene of terrainCases) {
    pair(scene).forEach((id, level) => questions.set(id, {scene, level, ...scene.questions[level]}));
  }

  const attempts = new Map();
  let saved = null;
  let series, answers, current;
  function temporary() {
    el("storage").textContent = "Stockage indisponible. Les résultats restent disponibles jusqu’à la fermeture ou l’actualisation de cette page.";
  }
  function restore() {
    try {
      const data = JSON.parse(localStorage.getItem(key));
      saved = null;
      attempts.clear();
      if (!data) return;
      for (const [id, correct] of Object.entries(data.history || {})) {
        if (questions.has(id) && typeof correct === "boolean") attempts.set(id, correct);
      }
      const s = data.saved;
      if (s && Array.isArray(s.series) && [10, 40].includes(s.series.length)
          && new Set(s.series).size === s.series.length
          && s.series.every((id, i) => questions.has(id) && questions.get(id).level === i % 2
            && (i % 2 === 0 || questions.get(id).scene === questions.get(s.series[i-1]).scene))
          && Array.isArray(s.answers) && s.answers.length < s.series.length
          && s.answers.every((a,i) => {
            const q = questions.get(s.series[i]);
            return [q.answer, ...q.others].includes(a);
          })) saved = s;
    } catch { temporary(); }
  }
  function save() {
    try { localStorage.setItem(key, JSON.stringify({history:Object.fromEntries(attempts), saved})); }
    catch { temporary(); }
  }
  function shuffle(items) {
    const copy = [...items];
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [copy[i],copy[j]] = [copy[j],copy[i]];
    }
    return copy;
  }
  function show(id) {
    for (const page of ["catalog", "exercise", "summary"]) el(page).hidden = page !== id;
    el(id).querySelector("h1").focus({preventScroll:true});
    window.scrollTo(0,0);
  }
  function add(parent, tag, text) {
    const node = document.createElement(tag);
    node.textContent = text;
    parent.append(node);
    return node;
  }
  function catalog() {
    el("gallery").replaceChildren();
    const errors = [...attempts.keys()].filter(id => !attempts.get(id));
    const done = attempts.size - errors.length;
    el("record").textContent = attempts.size
      ? done + " / 40 réponses correctes au dernier essai · " + (40-attempts.size) + " à découvrir"
      : "Chaque scène se joue en deux décisions.";
    el("review").hidden = !errors.length;
    el("review").textContent = "À revoir (" + errors.length + ") →";
    el("review").onclick = () => begin(errors);
    el("resume").hidden = el("replace").hidden = !saved;
    if (saved) el("resume").textContent = "Reprendre ma série · " + saved.answers.length + " / " + saved.series.length + " →";
    for (const scene of terrainCases) {
      const link = add(el("gallery"), "a", "");
      link.className = "tile";
      link.href = "?scene=" + scene.id;
      const image = new Image();
      image.alt = "";
      image.loading = "lazy";
      image.src = "terrain/" + scene.id + ".webp";
      link.append(image);
      add(link, "strong", scene.name);
      const results = pair(scene).map(id => attempts.get(id));
      const status = add(link, "small", "Jouer le duo →");
      if (results.every(Boolean)) {
        status.className = "passed";
        status.textContent = "✓ Duo réussi";
      } else if (results.includes(false)) {
        status.className = "revise";
        status.textContent = "À revoir";
      } else if (results.includes(true)) status.textContent = "1 décision réussie sur 2";
    }
    show("catalog");
  }
  // Les duos à la carte et les reprises ciblées préservent la série en cours.
  function begin(ids, completed = []) {
    series = ids;
    answers = completed;
    present();
  }
  function startSeries(size) {
    saved = {series:shuffle(terrainCases).slice(0,size).flatMap(pair), answers:[]};
    save();
    begin(saved.series, saved.answers);
  }
  function correct(i) { return answers[i] === questions.get(series[i]).answer; }
  function points() { return answers.filter((a,i) => correct(i)).length; }
  function update() {
    el("progress").max = series.length;
    el("progress").value = answers.length;
    el("score").textContent = "Score " + points() + " / " + series.length;
  }
  function present() {
    if (series.length === answers.length) return summary();
    current = questions.get(series[answers.length]);
    const {scene, level, title, prompt, answer, others} = current;
    el("role").textContent = roles[level] + " · " + (answers.length + 1) + " / " + series.length;
    el("role").classList.toggle("chief", level === 1);
    el("title").textContent = title;
    el("prompt").textContent = prompt;
    el("location").textContent = scene.name;
    el("photo").alt = scene.caption;
    el("photo").src = "terrain/" + scene.id + ".webp";
    el("feedback").hidden = true;
    el("answers").replaceChildren();
    shuffle([answer,...others]).forEach((choice,i) => {
      const btn = add(el("answers"), "button", "");
      const badge = add(btn, "b", "ABC"[i]);
      badge.setAttribute("aria-hidden","true");
      add(btn, "span", choice);
      btn.onclick = () => respond(btn, choice);
    });
    update();
    show("exercise");
  }
  function respond(button, choice) {
    if (button.disabled) return;
    const success = choice === current.answer;
    attempts.set(series[answers.length], success);
    answers.push(choice);
    if (saved && series === saved.series && answers.length === series.length) saved = null;
    save();
    update();
    for (const btn of el("answers").children) {
      btn.disabled = true;
      if (btn.lastChild.textContent === current.answer) {
        btn.className = "right";
        btn.firstChild.textContent = "✓";
      } else if (button === btn) {
        btn.className = "wrong";
        btn.firstChild.textContent = "✕";
      }
    }
    el("feedback").hidden = false;
    el("feedback").classList.toggle("error", !success);
    el("result").textContent = success ? "Bonne réponse" : "Réponse à revoir";
    el("why").textContent = (success ? "" : "Réponse attendue — " + current.answer + ". ") + current.why;
    const next = questions.get(series[answers.length]);
    el("next").textContent = !next ? "Voir mon bilan" :
      next.scene === current.scene ? "Passer au chef d’équipe →" : "Scène suivante →";
    el("result").focus({preventScroll:true});
    el("feedback").scrollIntoView({block:"nearest"});
  }
  function summary() {
    const errors = series.filter((id,i) => !correct(i));
    const score = points();
    el("grade").textContent = (20 * score / series.length).toLocaleString("fr-FR",{maximumFractionDigits:1}) + " / 20";
    el("total").textContent = score + " sur " + series.length + " · " + (errors.length ? "Retrouvez vos corrections ci-dessous." : "Toutes les réponses sont justes !");
    el("levels").replaceChildren();
    roles.forEach((role,level) => {
      const ids = series.filter(id => questions.get(id).level === level);
      if (!ids.length) return;
      const card = add(el("levels"), "div", role);
      add(card, "strong", ids.filter(id => !errors.includes(id)).length + " / " + ids.length);
    });
    el("missed").replaceChildren();
    for (const id of errors) {
      const q = questions.get(id);
      const item = add(el("missed"), "details", "");
      add(item,"summary", roles[q.level] + " · " + q.title);
      add(item,"p",q.prompt);
      add(item,"p","Votre choix — " + answers[series.indexOf(id)]);
      add(item,"b","Réponse attendue — " + q.answer);
      add(item,"p",q.why);
    }
    el("retry").hidden = !errors.length;
    el("retry").onclick = () => begin(errors);
    el("replay").onclick = () => begin(series);
    show("summary");
  }
  el("zoom").onclick = () => {
    el("large").src = el("photo").src;
    el("caption").textContent = current.scene.caption;
    el("detail").showModal();
  };
  el("short").onclick = () => startSeries(5);
  el("all").onclick = () => startSeries(20);
  el("resume").onclick = () => begin(saved.series, saved.answers);
  el("next").onclick = present;
  for (const button of document.querySelectorAll(".menu")) {
    button.onclick = () => {
      window.history.replaceState(null, "", location.pathname);
      catalog();
    };
  }
  restore();
  const sceneId = new URLSearchParams(location.search).get("scene");
  const scene = terrainCases.find(s => s.id === sceneId);
  if (scene) begin(pair(scene));
  else catalog();
  window.addEventListener("pageshow", event => {
    if (event.persisted && !el("catalog").hidden) {
      restore();
      catalog();
    }
  });
})();
