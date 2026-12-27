const app = document.querySelector("#app");
const notice = document.querySelector("#notice");
const query = new URLSearchParams(location.search);
let code = query.get("room") || "";
const guest = query.has("room") || query.has("guest");
let lang = localStorage.getItem("night.language") === "ar" ? 1 : 0;
let state = null,
  snapshot = "",
  networkDown = false,
  busy = false,
  loading = false;
let chosenAddress = "",
  alertTimer;
const t = (key) => (words[key] || words.unknown)[lang];
const esc = (value) =>
  String(value ?? "").replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );
const tokenKey = () => "night.player." + code;
const button = (key, action, disabled = false, style = "primary") =>
  '<button type="button" class="' +
  style +
  '" data-act="' +
  action +
  '" ' +
  (disabled ? "disabled" : "") +
  ">" +
  t(key) +
  "</button>";
const field = (key, id, max, required = false) =>
  "<label>" +
  t(key) +
  '<input id="' +
  id +
  '" name="' +
  id +
  '" maxlength="' +
  max +
  '" ' +
  (required ? "required" : "") +
  ' autocomplete="off"></label>';
const form = (action, body, key, disabled = false) =>
  '<form data-form="' +
  action +
  '">' +
  body +
  '<button class="primary" ' +
  (disabled ? "disabled" : "") +
  ">" +
  t(key) +
  "</button></form>";
const promptText = (g, r = g) => r.custom || prompts[g.pack][r.prompt][lang];
const gameName = (g) => esc(g.name || t("title"));
function inform(key) {
  clearTimeout(alertTimer);
  notice.textContent = key ? t(key) : "";
  if (key && key !== "network")
    alertTimer = setTimeout(() => {
      notice.textContent = "";
    }, 6000);
}
function locale() {
  document.documentElement.lang = lang ? "ar" : "en";
  document.documentElement.dir = lang ? "rtl" : "ltr";
  document.title = t("title");
  document.querySelector("#brand").textContent = t("title");
  document.querySelector("#language").textContent = lang
    ? "English"
    : "العربية";
}
document.querySelector("#language").onclick = () => {
  lang = 1 - lang;
  localStorage.setItem("night.language", lang ? "ar" : "en");
  locale();
  render(true);
};
function setup() {
  const packs = Object.keys(prompts)
    .map((p) => '<option value="' + p + '">' + t(p) + "</option>")
    .join("");
  const options = [1, 2, 3, 4, 5]
    .map(
      (n) => "<option " + (n === 5 ? "selected" : "") + ">" + n + "</option>",
    )
    .join("");
  return (
    '<div class="grid"><div class="hero"><h1>' +
    t("hostTitle") +
    "</h1><p>" +
    t("intro") +
    '</p><div class="quote">' +
    esc(prompts.trips[0][lang]) +
    '</div></div><section class="card"><h2>' +
    t("settings") +
    "</h2>" +
    form(
      "create",
      field("roomName", "roomName", 48) +
        "<label>" +
        t("pack") +
        '<select id="pack">' +
        packs +
        "</select></label><label>" +
        t("rounds") +
        '<select id="limit">' +
        options +
        "</select></label>",
      "create",
    ) +
    "</section></div>"
  );
}
function joinPage(s) {
  let body;
  if (s.gone || s.joinable === false)
    body =
      "<p>" +
      t(s.gone ? "roomGone" : "started") +
      '</p><a class="button" href="/?guest">' +
      t("again") +
      "</a>";
  else if (s.joinable)
    body = form("join", field("nick", "nick", 28, true), "join");
  else
    body = form(
      "lookup",
      "<label>" +
        t("code") +
        '<input id="code" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" required></label>',
      "lookup",
    );
  return (
    '<div class="grid"><div class="hero"><h1>' +
    t("joinTitle") +
    "</h1><p>" +
    t("sameWifi") +
    '</p></div><section class="card"><h2>' +
    esc(s.name || t("room")) +
    "</h2>" +
    body +
    "</section></div>"
  );
}
function invite(g) {
  const addresses = state.addresses || [];
  if (!addresses.length) return "<p>" + t("noAddress") + "</p>";
  if (!addresses.includes(chosenAddress)) chosenAddress = addresses[0];
  const url = chosenAddress + "/?room=" + g.code;
  let picker = "";
  if (addresses.length > 1)
    picker =
      "<label>" +
      t("address") +
      '<select id="net">' +
      addresses
        .map(
          (a) =>
            "<option " +
            (a === chosenAddress ? "selected" : "") +
            ">" +
            esc(a) +
            "</option>",
        )
        .join("") +
      "</select></label><small>" +
      t("changeNet") +
      "</small>";
  return (
    '<section class="card"><h2>' +
    t("invite") +
    "</h2><p>" +
    t("scan") +
    "</p>" +
    picker +
    '<img class="qr" alt="QR" src="/api/qr?url=' +
    encodeURIComponent(url) +
    '"><a class="url" href="' +
    esc(url) +
    '" target="_blank" rel="noopener">' +
    esc(url) +
    "</a></section>"
  );
}
function nextForm(key, disabled = false) {
  const g = state.game;
  const options = g.available
    .map(
      (i) =>
        '<option value="' +
        i +
        '">' +
        esc(prompts[g.pack][i][lang]) +
        "</option>",
    )
    .join("");
  return form(
    "advance",
    "<label>" +
      t("choosePrompt") +
      '<select id="promptIndex">' +
      options +
      "</select></label>" +
      field("custom", "custom", 220),
    key,
    disabled,
  );
}
function lobby(g, h) {
  const chips = g.players
    .map((n) => '<span class="chip">' + esc(n) + "</span>")
    .join("");
  return (
    '<div class="grid"><div><span class="eyebrow">' +
    t("lobby") +
    " · " +
    t("room") +
    " " +
    g.code +
    "</span><h1>" +
    gameName(g) +
    "</h1><section><h2>" +
    t("players") +
    " (" +
    g.players.length +
    ')</h2><div class="chips">' +
    (chips || t("empty")) +
    "</div></section><section>" +
    (h
      ? nextForm("start", g.players.length < 2) +
        (g.players.length < 2 ? "<small>" + t("twoPlayers") + "</small>" : "")
      : "<p>" + t("waiting") + "</p>") +
    "</section></div>" +
    (h ? invite(g) : "") +
    "</div>"
  );
}
function ranking(entries, includeText) {
  const best = entries[0]?.points;
  const ties = entries.filter((e) => e.points === best).length > 1;
  return entries
    .map(
      (e) =>
        '<div class="row ' +
        (e.points === best ? "winner" : "") +
        '"><div>' +
        (e.points === best
          ? "<small>" + t(ties ? "tied" : "winner") + "</small><br>"
          : "") +
        (includeText ? "<b>" + esc(e.text) + "</b><br>" : "") +
        esc(e.name) +
        '</div><span class="tag">' +
        e.points +
        " " +
        t("pts") +
        "</span></div>",
    )
    .join("");
}
function round(g, h) {
  let body = "";
  const count = (label, n) =>
    '<p class="small">' +
    t(label) +
    " · " +
    n +
    " / " +
    g.players.length +
    "</p>";
  if (g.phase === "writing") {
    body =
      count("answers", g.answers) +
      (h
        ? button("openVote", "advance", g.answers < 2) +
          (g.answers < 2 ? '<p class="small">' + t("twoAnswers") + "</p>" : "")
        : g.answered
          ? "<p>" + t("saved") + "</p>"
          : form("answer", field("answer", "answer", 240, true), "submit"));
  } else if (g.phase === "voting") {
    body =
      count("votes", g.votes) +
      (h ? "" : "<p>" + t("voteHint") + "</p>") +
      g.choices
        .map((e) => {
          if (h) return '<div class="row">' + esc(e.text) + "</div>";
          const active = g.selection === e.id;
          return (
            '<button class="choice ' +
            (active ? "selected" : "") +
            '" data-choice="' +
            esc(e.id) +
            '" aria-pressed="' +
            active +
            '" ' +
            (e.own ? "disabled" : "") +
            "><b>" +
            esc(e.text) +
            "</b><small>" +
            (e.own ? t("own") : active ? t("selected") : "") +
            "</small></button>"
          );
        })
        .join("") +
      (h
        ? '<div class="actions">' +
          button("closeVote", "advance", !g.votes) +
          "</div>"
        : "");
  } else {
    body =
      ranking(g.result.entries, true) +
      "<section>" +
      (h
        ? g.number === g.limit
          ? button("finish", "advance")
          : nextForm("next")
        : t("locked")) +
      "</section>";
  }
  return (
    '<div class="narrow"><span class="eyebrow">' +
    t("round") +
    " " +
    g.number +
    " / " +
    g.limit +
    " · " +
    t(g.phase) +
    '</span><h1 class="prompt">' +
    esc(promptText(g)) +
    '</h1><section class="card">' +
    body +
    "</section></div>"
  );
}
function scores(g) {
  return Object.entries(g.scores)
    .map(([name, points]) => ({ name, points }))
    .sort((a, b) => b.points - a.points);
}
function finished(g, h) {
  return (
    '<div class="narrow"><span class="eyebrow">' +
    gameName(g) +
    "</span><h1>" +
    t("finished") +
    '</h1><section class="card">' +
    ranking(scores(g), false) +
    "</section><section><h2>" +
    t("history") +
    "</h2>" +
    g.history
      .map(
        (r) =>
          "<details><summary>" +
          esc(promptText(g, r)) +
          "</summary>" +
          ranking(r.entries, true) +
          "</details>",
      )
      .join("") +
    "</section>" +
    (h
      ? '<div class="actions">' +
        button("rematch", "rematch") +
        button("recap", "recap", false, "") +
        "</div>"
      : "") +
    "</div>"
  );
}
function render(keep = false) {
  if (!state) return;
  const values = keep
    ? Array.from(app.querySelectorAll("input,select")).map((e) => [
        e.id,
        e.value,
      ])
    : [];
  const focused = document.activeElement?.id;
  const g = state.game,
    h = state.host;
  app.innerHTML = g
    ? (g.phase === "lobby"
        ? lobby(g, h)
        : g.phase === "finished"
          ? finished(g, h)
          : round(g, h)) +
      (h
        ? '<div class="actions">' +
          button("end", "discard", false, "quiet danger") +
          "</div>"
        : "")
    : h
      ? setup()
      : joinPage(state);
  for (const [id, value] of values) {
    const el = document.getElementById(id);
    if (el) el.value = value;
  }
  if (keep && focused)
    document.getElementById(focused)?.focus({ preventScroll: true });
  app.setAttribute("aria-busy", "false");
}
function recap(g) {
  const lines = [
    g.name || t("title"),
    t("finished"),
    ...scores(g).map((s) => s.name + " — " + s.points + " " + t("pts")),
  ];
  for (const r of g.history)
    lines.push(
      "",
      promptText(g, r),
      ...r.entries.map((e) => e.text + " — " + e.name + " (" + e.points + ")"),
    );
  const href = URL.createObjectURL(
    new Blob([lines.join("\n")], { type: "text/plain;charset=utf-8" }),
  );
  const a = document.createElement("a");
  a.href = href;
  a.download = "game-night-recap.txt";
  a.click();
  setTimeout(() => URL.revokeObjectURL(href), 1000);
}
let requestVersion = 0;
async function refresh(force = false) {
  if (!force && (loading || busy)) return;
  const version = ++requestVersion;
  loading = true;
  try {
    const res = await fetch(
      "/api/state?" + new URLSearchParams({ code, guest }),
      {
        headers: { "X-Player": localStorage.getItem(tokenKey()) || "" },
        cache: "no-store",
      },
    );
    const data = await res.json();
    if (version !== requestVersion) return;
    if (res.status === 401) {
      localStorage.removeItem(tokenKey());
      snapshot = "";
      return;
    }
    if (!res.ok && data.error !== "roomGone") throw Error("network");
    const next = res.ok ? data : { host: false, gone: true };
    const serialized = JSON.stringify(next);
    if (networkDown) {
      inform("");
      networkDown = false;
    }
    if (serialized !== snapshot) {
      const keep =
        state &&
        state.game?.phase === next.game?.phase &&
        state.game?.number === next.game?.number &&
        state.joinable === next.joinable;
      state = next;
      snapshot = serialized;
      render(keep);
    }
  } catch {
    if (version === requestVersion) {
      networkDown = true;
      inform("network");
    }
  } finally {
    if (version === requestVersion) loading = false;
  }
}
const value = (id) => document.getElementById(id)?.value || "";
async function act(action, choice) {
  if (busy) return;
  if (action === "lookup") {
    location.search = "?room=" + encodeURIComponent(value("code"));
    return;
  }
  const g = state.game;
  if (action === "recap") {
    recap(g);
    return;
  }
  if (action === "discard" && !confirm(t("confirmEnd"))) return;
  busy = true;
  ++requestVersion;
  loading = false;
  try {
    const body = {
      code: g?.code || code,
      number: g?.number || 0,
      phase: g?.phase || "",
      choice,
      name: value(action === "join" ? "nick" : "roomName"),
      pack: value("pack"),
      limit: Number(value("limit")),
      promptIndex:
        value("promptIndex") === "" ? null : Number(value("promptIndex")),
      text: value(action === "answer" ? "answer" : "custom"),
    };
    const res = await fetch("/api/" + action, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-Game": "1",
        "X-Player": localStorage.getItem(tokenKey()) || "",
      },
      body: JSON.stringify(body),
    });
    const data = await res.json();
    if (!res.ok) inform(data.error || "unknown");
    else {
      inform("");
      if (data.token) localStorage.setItem(tokenKey(), data.token);
    }
    await refresh(true);
  } catch {
    networkDown = true;
    inform("network");
  } finally {
    busy = false;
  }
}
app.addEventListener("submit", (event) => {
  event.preventDefault();
  act(event.target.dataset.form);
});
app.addEventListener("click", (event) => {
  const b = event.target.closest("button");
  if (b?.dataset.act) act(b.dataset.act);
  else if (b?.dataset.choice) act("vote", b.dataset.choice);
});
app.addEventListener("change", (event) => {
  if (event.target.id === "net") {
    chosenAddress = event.target.value;
    render(true);
  }
});
locale();
refresh();
setInterval(refresh, 1200);
