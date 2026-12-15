"use strict";
(() => {
  const el = id => document.getElementById(id);
  const progress = document.querySelector("progress");
  const choices = el("choices");
  const shuffle = array => {
    const values = [...array];
    for (let i = values.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [values[i], values[j]] = [values[j], values[i]];
    }
    return values;
  };
  let series, index, errors;
  function begin(items) {
    series = items;
    index = 0;
    errors = [];
    progress.max = items.length;
    show();
  }
  function score() {
    progress.value = index;
    el("score").textContent = "Score " + (index - errors.length) + " / " + index;
  }
  function action(label, fn, primary = false) {
    const btn = document.createElement("button");
    btn.textContent = label;
    if (primary) btn.className = "primary";
    btn.onclick = fn;
    choices.append(btn);
    return btn;
  }
  function show() {
    choices.replaceChildren();
    el("feedback").hidden = true;
    score();
    if (index === series.length) {
      el("index").textContent = "Bilan de la série";
      const grade = (20 * (index - errors.length) / index).toFixed(1).replace(".", ",");
      el("title").textContent = grade + " / 20";
      el("prompt").textContent = errors.length
        ? "À revoir · " + errors.map(c => c.title).join(" · ")
        : "Toutes les réponses de cette série sont correctes.";
      if (errors.length) action("Reprendre mes erreurs", () => begin(shuffle(errors)), true);
      action("Rejouer les 12 cas", () => begin(shuffle(casesAPS)), !errors.length);
    } else {
      const item = series[index];
      el("index").textContent = "Cas " + (index + 1) + " sur " + series.length;
      el("title").textContent = item.title;
      el("photo").src = "surete/" + item.id + ".webp";
      el("prompt").textContent = item.prompt;
      shuffle([item.answer, ...item.others]).forEach((text, n) => {
        const button = action(text, () => {
          if (button.disabled) return;
          const correct = text === item.answer;
          if (!correct) {
            errors.push(item);
            button.className = "wrong";
          }
          for (const option of choices.children) {
            option.disabled = true;
            if (option.dataset.answer === "yes") option.className = "right";
          }
          index++;
          score();
          el("feedback").hidden = false;
          el("result").textContent = correct ? "Bonne réponse" : "Réponse à revoir";
          el("reason").textContent = (correct ? "" : "Réponse attendue — " + item.answer + ". ") + item.why;
          el("next").textContent = index === series.length ? "Voir le bilan" : "Cas suivant";
          el("result").focus({preventScroll:true});
          el("feedback").scrollIntoView({block:"nearest"});
        });
        if (text === item.answer) button.dataset.answer = "yes";
        const letter = document.createElement("b");
        letter.textContent = "ABC"[n];
        button.prepend(letter);
      });
    }
    el("title").focus({preventScroll:true});
    window.scrollTo(0, 0);
  }
  el("next").onclick = show;
  begin(casesAPS);
})();
