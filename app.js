const KAABA = { lat: 21.422487, lon: 39.826206 };
const PRAYERS = [
  { key: "FAJR", name: "الفجر", symbol: "☾", obligatory: true },
  { key: "SUNRISE", name: "الشروق", symbol: "☼", obligatory: false },
  { key: "DHUHR", name: "الظهر", symbol: "☀", obligatory: true },
  { key: "ASR", name: "العصر", symbol: "◷", obligatory: true },
  { key: "MAGHRIB", name: "المغرب", symbol: "◒", obligatory: true },
  { key: "ISHA", name: "العشاء", symbol: "☽", obligatory: true },
];
const METHODS = {
  umm: { fajr: 18.5, isha: null, interval: 90 },
  mwl: { fajr: 18, isha: 17, interval: null },
  egypt: { fajr: 19.5, isha: 17.5, interval: null },
};
const DEFAULTS = { lat: 21.4225, lon: 39.8262, city: "مكة المكرمة", method: "umm", count: 0, rounds: 0, total: 0, phrase: "سُبْحَانَ الله", completed: {}, favorites: [], quizAnswered: [] };
let state = loadState();
let duas = [];
let questions = [];
let selectedCategory = "الكل";
let activeQuestion = null;
let orientationHandler = null;
const $ = (selector) => document.querySelector(selector);

function loadState() {
  try { return { ...DEFAULTS, ...JSON.parse(localStorage.getItem("noor-web-state") || "{}") }; }
  catch { return { ...DEFAULTS }; }
}
function saveState() { localStorage.setItem("noor-web-state", JSON.stringify(state)); }
function toast(message) {
  const el = $("#toast"); el.textContent = message; el.classList.add("show");
  clearTimeout(toast.timer); toast.timer = setTimeout(() => el.classList.remove("show"), 2300);
}
function showPage(name) {
  document.querySelectorAll(".page").forEach((page) => page.classList.toggle("active", page.id === `page-${name}`));
  document.querySelectorAll(".nav-item").forEach((item) => item.classList.toggle("active", item.dataset.page === name));
  history.replaceState(null, "", `#${name}`);
  $("#main-content").focus({ preventScroll: true });
  window.scrollTo({ top: 0, behavior: "smooth" });
}
function toRad(degrees) { return degrees * Math.PI / 180; }
function sinD(degrees) { return Math.sin(toRad(degrees)); }
function cosD(degrees) { return Math.cos(toRad(degrees)); }
function fixAngle(angle) { return angle - 360 * Math.floor(angle / 360); }
function fixHour(hours) { return hours - 24 * Math.floor(hours / 24); }
function sunPosition(jd) {
  const d = jd - 2451545;
  const g = fixAngle(357.529 + 0.98560028 * d);
  const q = fixAngle(280.459 + 0.98564736 * d);
  const l = fixAngle(q + 1.915 * sinD(g) + 0.02 * sinD(2 * g));
  const e = 23.439 - 0.00000036 * d;
  const ra = Math.atan2(cosD(e) * sinD(l), cosD(l)) * 180 / Math.PI / 15;
  return { declination: Math.asin(sinD(e) * sinD(l)) * 180 / Math.PI, equation: q / 15 - fixHour(ra) };
}
function sunOffset(lat, decl, angle) {
  const numerator = -sinD(angle) - sinD(lat) * sinD(decl);
  const denominator = cosD(lat) * cosD(decl);
  const value = Math.max(-1, Math.min(1, numerator / denominator));
  return Math.acos(value) * 180 / Math.PI / 15;
}
function asrOffset(lat, decl) {
  const cotAngle = 1 + Math.tan(toRad(Math.abs(lat - decl)));
  return sunOffset(lat, decl, -Math.atan(1 / cotAngle) * 180 / Math.PI);
}
function julianDate(year, month, day) {
  let y = year, m = month;
  if (m <= 2) { y -= 1; m += 12; }
  const a = Math.floor(y / 100), b = 2 - a + Math.floor(a / 4);
  return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + day + b - 1524.5;
}
function dailyPrayerTimes(date) {
  const timezoneOffset = -date.getTimezoneOffset() / 60;
  const jd = julianDate(date.getFullYear(), date.getMonth() + 1, date.getDate()) - state.lon / (15 * 24);
  const sun = sunPosition(jd + 0.5);
  const transit = fixHour(12 + timezoneOffset - state.lon / 15 - sun.equation);
  const method = METHODS[state.method] || METHODS.umm;
  const fajr = transit - sunOffset(state.lat, sun.declination, method.fajr);
  const sunrise = transit - sunOffset(state.lat, sun.declination, 0.833);
  const dhuhr = transit + 2 / 60;
  const asr = transit + asrOffset(state.lat, sun.declination);
  const maghrib = transit + sunOffset(state.lat, sun.declination, 0.833);
  const isha = method.interval ? maghrib + method.interval / 60 : transit + sunOffset(state.lat, sun.declination, method.isha);
  return [fajr, sunrise, dhuhr, asr, maghrib, isha].map((hours) => {
    const minutes = Math.round(fixHour(hours) * 60) % (24 * 60);
    const time = new Date(date.getFullYear(), date.getMonth(), date.getDate(), Math.floor(minutes / 60), minutes % 60);
    return time;
  });
}
function timeText(date) { return new Intl.DateTimeFormat("ar", { hour: "2-digit", minute: "2-digit", hour12: true }).format(date); }
function dateKey(date) { return `${date.getFullYear()}-${date.getMonth() + 1}-${date.getDate()}`; }
function renderHome() {
  const now = new Date(), times = dailyPrayerTimes(now);
  $("#gregorian-date").textContent = new Intl.DateTimeFormat("ar", { weekday: "long", day: "numeric", month: "long", year: "numeric" }).format(now);
  try { $("#hijri-date").textContent = new Intl.DateTimeFormat("ar-SA-u-ca-islamic", { day: "numeric", month: "long", year: "numeric" }).format(now) + " هـ"; } catch { $("#hijri-date").textContent = ""; }
  $("#location-label").textContent = state.city;
  const nextIndex = times.findIndex((time) => time.getTime() > now.getTime());
  const next = nextIndex < 0 ? 0 : nextIndex;
  const nextTime = nextIndex < 0 ? new Date(times[0].getTime() + 86400000) : times[next];
  const prevTime = nextIndex < 0 ? times[times.length - 1] : (next === 0 ? new Date(times[times.length - 1].getTime() - 86400000) : times[next - 1]);
  const remaining = Math.max(0, nextTime - now);
  $("#next-prayer-name").textContent = PRAYERS[next].name;
  $("#next-prayer-label").textContent = PRAYERS[next].name;
  $("#next-prayer-time").textContent = timeText(nextTime);
  $("#countdown").textContent = [Math.floor(remaining / 3600000), Math.floor(remaining / 60000) % 60, Math.floor(remaining / 1000) % 60].map((n) => String(n).padStart(2, "0")).join(":");
  $("#prayer-progress").style.width = `${Math.max(0, Math.min(100, (now - prevTime) / (nextTime - prevTime) * 100))}%`;
  const todayKey = dateKey(now);
  $("#prayer-list").innerHTML = times.map((time, index) => {
    const prayer = PRAYERS[index], isNext = index === next, passed = time < now;
    const checked = prayer.obligatory && (state.completed[todayKey] || []).includes(prayer.key);
    return `<div class="prayer-row ${isNext ? "next" : ""} ${passed ? "passed" : ""}"><span class="prayer-name"><span class="prayer-symbol">${prayer.symbol}</span>${prayer.name}</span><span class="prayer-time">${timeText(time)}</span>${prayer.obligatory ? `<button class="prayer-check ${checked ? "done" : ""}" data-prayer="${prayer.key}" aria-label="${checked ? "إلغاء إكمال" : "تحديد"} ${prayer.name}">${checked ? "✓" : "○"}</button>` : "<span></span>"}</div>`;
  }).join("");
  $("#prayer-list").querySelectorAll("[data-prayer]").forEach((button) => button.addEventListener("click", () => {
    const done = state.completed[todayKey] || [];
    state.completed[todayKey] = done.includes(button.dataset.prayer) ? done.filter((item) => item !== button.dataset.prayer) : [...done, button.dataset.prayer];
    saveState(); renderHome();
  }));
  const verse = duas.length ? duas[Math.floor(now.getFullYear() * 1000 + now.getMonth() * 31 + now.getDate()) % duas.length] : null;
  $("#daily-verse").textContent = verse?.text || "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ";
  $("#daily-source").textContent = verse?.source || "سورة البقرة، الآية ٢٠١";
}
function renderDhikrCategories() {
  const categories = ["الكل", ...new Set(duas.map((item) => item.category))];
  $("#dhikr-categories").innerHTML = categories.map((category) => `<button class="filter-chip ${category === selectedCategory ? "active" : ""}" data-category="${escapeHtml(category)}" type="button">${escapeHtml(category)}</button>`).join("");
  $("#dhikr-categories").querySelectorAll("[data-category]").forEach((button) => button.addEventListener("click", () => {
    selectedCategory = button.dataset.category; renderDhikrCategories(); renderDuas();
  }));
}
function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[character]);
}
function renderDuas() {
  const filtered = duas.filter((item) => selectedCategory === "الكل" || item.category === selectedCategory);
  $("#dhikr-list").innerHTML = filtered.length ? filtered.map((item) => {
    const favorite = state.favorites.includes(item.id);
    return `<article class="content-card"><p>${escapeHtml(item.text)}</p><footer><span>${escapeHtml(item.source || item.category)}</span><span class="card-actions"><button class="card-action ${favorite ? "favorite" : ""}" data-favorite="${escapeHtml(item.id)}" type="button">${favorite ? "♥ محفوظ" : "♡ حفظ"}</button><button class="card-action" data-share="${escapeHtml(item.id)}" type="button">مشاركة</button></span></footer></article>`;
  }).join("") : '<div class="empty-state">لا توجد أدعية في هذا القسم.</div>';
  $("#dhikr-list").querySelectorAll("[data-favorite]").forEach((button) => button.addEventListener("click", () => {
    const id = button.dataset.favorite;
    state.favorites = state.favorites.includes(id) ? state.favorites.filter((item) => item !== id) : [...state.favorites, id];
    saveState(); renderDuas();
  }));
  $("#dhikr-list").querySelectorAll("[data-share]").forEach((button) => button.addEventListener("click", () => shareText(duas.find((item) => item.id === button.dataset.share)?.text || "")));
}
async function loadJsonChunks(prefix, count) {
  const results = await Promise.all(Array.from({ length: count }, (_, index) => fetch(`./app/src/main/assets/${prefix}_${index + 1}.json`).then((response) => {
    if (!response.ok) throw new Error(`تعذر تحميل ملف ${prefix}_${index + 1}`);
    return response.json();
  })));
  return results.flat();
}
function renderTasbih() {
  $("#tasbih-count").textContent = state.count;
  $("#tasbih-rounds").textContent = state.rounds;
  $("#tasbih-total").textContent = state.total;
  $("#tasbih-phrase").value = state.phrase;
}
function renderQibla() {
  const lat1 = toRad(state.lat), lon1 = toRad(state.lon), lat2 = toRad(KAABA.lat), lon2 = toRad(KAABA.lon), dLon = lon2 - lon1;
  const y = Math.sin(dLon) * Math.cos(lat2);
  const x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
  const bearing = (Math.atan2(y, x) * 180 / Math.PI + 360) % 360;
  const dLat = lat2 - lat1, deltaLon = dLon;
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) ** 2;
  const distance = 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  $("#qibla-bearing").textContent = `${Math.round(bearing)}°`;
  $("#qibla-distance").textContent = `${Math.round(distance).toLocaleString("ar")} كم`;
  $("#qibla-location").textContent = `من ${state.city}`;
  $("#compass-needle").style.transform = `rotate(${bearing}deg)`;
  $("#compass-instruction").textContent = `اتجه ${Math.round(bearing)}° من الشمال باتجاه القبلة`;
}
function renderQuiz() {
  if (!questions.length) return;
  const pool = questions.filter((question) => !state.quizAnswered.includes(question.id));
  activeQuestion = (pool.length ? pool : questions)[Math.floor(Math.random() * (pool.length || questions.length))];
  $("#quiz-card").innerHTML = `<span class="quiz-counter">${state.quizAnswered.length.toLocaleString("ar")} سؤالاً أُجيب عنه</span><h2 class="quiz-question">${escapeHtml(activeQuestion.q)}</h2><div class="quiz-options">${activeQuestion.o.map((option, index) => `<button class="quiz-option" data-answer="${index}" type="button">${escapeHtml(option)}</button>`).join("")}</div><p class="quiz-explanation" hidden></p><button class="primary-button quiz-next" hidden type="button">السؤال التالي</button>`;
  $("#quiz-card").querySelectorAll("[data-answer]").forEach((button) => button.addEventListener("click", () => {
    if (button.disabled) return;
    $("#quiz-card").querySelectorAll("[data-answer]").forEach((option) => {
      option.disabled = true;
      if (Number(option.dataset.answer) === activeQuestion.a) option.classList.add("correct");
    });
    const isCorrect = Number(button.dataset.answer) === activeQuestion.a;
    if (!isCorrect) button.classList.add("incorrect");
    const explanation = $("#quiz-card .quiz-explanation");
    explanation.textContent = activeQuestion.e || (isCorrect ? "إجابة صحيحة، أحسنت." : `الإجابة الصحيحة: ${activeQuestion.o[activeQuestion.a]}`);
    explanation.hidden = false;
    $("#quiz-card .quiz-next").hidden = false;
    if (!state.quizAnswered.includes(activeQuestion.id)) state.quizAnswered.push(activeQuestion.id);
    saveState();
  }));
  $("#quiz-card .quiz-next").addEventListener("click", renderQuiz);
}
function openSettings() {
  const select = $("#city-select");
  const option = [...select.options].find((item) => item.value.startsWith(`${state.lat},${state.lon},`)) || [...select.options].find((item) => item.value.endsWith(`,${state.city}`));
  if (option) select.value = option.value;
  $("#method-select").value = state.method;
  $("#settings-dialog").showModal();
}
function requestLocation() {
  if (!navigator.geolocation) { toast("الموقع الجغرافي غير متاح في هذا المتصفح."); return; }
  $("#gps-button").disabled = true; $("#gps-button").textContent = "جارٍ تحديد الموقع…";
  navigator.geolocation.getCurrentPosition((position) => {
    state.lat = position.coords.latitude; state.lon = position.coords.longitude; state.city = "موقعي الحالي";
    saveState(); renderHome(); renderQibla(); toast("تم تحديث الموقع.");
    $("#gps-button").disabled = false; $("#gps-button").textContent = "استخدام موقعي الحالي";
  }, () => {
    toast("تعذّر الوصول للموقع. تحقق من إذن المتصفح.");
    $("#gps-button").disabled = false; $("#gps-button").textContent = "استخدام موقعي الحالي";
  }, { enableHighAccuracy: false, timeout: 10000 });
}
async function enableCompass() {
  if (typeof DeviceOrientationEvent === "undefined") { toast("بوصلة الجهاز غير مدعومة؛ استخدم زاوية القبلة المعروضة."); return; }
  if (typeof DeviceOrientationEvent.requestPermission === "function") {
    try { if (await DeviceOrientationEvent.requestPermission() !== "granted") { toast("لم يُسمح بالوصول إلى مستشعر الاتجاه."); return; } }
    catch { toast("تعذّر تفعيل مستشعر الاتجاه."); return; }
  }
  if (orientationHandler) window.removeEventListener("deviceorientationabsolute", orientationHandler);
  orientationHandler = (event) => {
    const heading = event.webkitCompassHeading ?? (event.alpha == null ? null : (360 - event.alpha) % 360);
    if (heading == null) return;
    const bearing = Math.atan2(Math.sin(toRad(Number($("#qibla-bearing").textContent.replace("°", "")) - heading)), Math.cos(toRad(Number($("#qibla-bearing").textContent.replace("°", "")) - heading))) * 180 / Math.PI;
    $("#compass-needle").style.transform = `rotate(${bearing}deg)`;
    $("#compass-instruction").textContent = "وجّه السهم نحو القبلة";
  };
  window.addEventListener("deviceorientationabsolute", orientationHandler, true);
  window.addEventListener("deviceorientation", orientationHandler, true);
  toast("تم تفعيل بوصلة الجهاز.");
}
async function shareText(text) {
  if (!text) return;
  try {
    if (navigator.share) await navigator.share({ title: "نور — دعاء", text });
    else if (navigator.clipboard) { await navigator.clipboard.writeText(text); toast("نُسخ الدعاء."); }
    else toast(text);
  } catch (error) { if (error.name !== "AbortError") toast("تعذّرت مشاركة الدعاء."); }
}

document.querySelectorAll("[data-page]").forEach((button) => button.addEventListener("click", () => showPage(button.dataset.page)));
document.querySelectorAll("[data-go]").forEach((button) => button.addEventListener("click", () => showPage(button.dataset.go)));
$("#settings-open").addEventListener("click", openSettings);
$("#settings-open-inline").addEventListener("click", openSettings);
$("#gps-button").addEventListener("click", requestLocation);
$("#settings-form").addEventListener("submit", (event) => {
  if (event.submitter?.id !== "save-settings") return;
  const [lat, lon, city] = $("#city-select").value.split(",");
  state.lat = Number(lat); state.lon = Number(lon); state.city = city; state.method = $("#method-select").value;
  saveState(); renderHome(); renderQibla();
});
$("#tasbih-phrase").addEventListener("change", (event) => { state.phrase = event.target.value; saveState(); });
$("#tasbih-tap").addEventListener("click", () => {
  state.count += 1; state.total += 1;
  if (state.count >= 33) { state.count = 0; state.rounds += 1; toast("أتممت جولة من التسبيح، تقبّل الله."); }
  saveState(); renderTasbih();
});
$("#tasbih-reset").addEventListener("click", () => { state.count = 0; saveState(); renderTasbih(); toast("أُعيد العداد."); });
$("#compass-enable").addEventListener("click", enableCompass);
$("#share-dua").addEventListener("click", () => shareText($("#daily-verse").textContent));
window.addEventListener("hashchange", () => {
  const page = location.hash.slice(1);
  if (document.querySelector(`#page-${CSS.escape(page)}`)) showPage(page);
});

renderHome(); renderTasbih(); renderQibla();
if (location.hash && document.querySelector(`#page-${CSS.escape(location.hash.slice(1))}`)) showPage(location.hash.slice(1));
Promise.all([loadJsonChunks("duas", 5), loadJsonChunks("questions", 4)]).then(([duaRows, questionRows]) => {
  duas = duaRows.map((item) => ({ id: item.id, category: item.c, text: item.t, source: item.s }));
  questions = questionRows;
  renderHome(); renderDhikrCategories(); renderDuas(); renderQuiz();
}).catch((error) => {
  console.error(error);
  $("#dhikr-list").innerHTML = '<div class="empty-state">تعذّر تحميل الأدعية. تحقق من اتصالك ثم أعد تحميل الصفحة.</div>';
  $("#quiz-card").innerHTML = '<div class="empty-state">تعذّر تحميل الأسئلة. تحقق من اتصالك ثم أعد تحميل الصفحة.</div>';
});
setInterval(renderHome, 1000);
if ("serviceWorker" in navigator && location.protocol.startsWith("http")) navigator.serviceWorker.register("./sw.js").catch((error) => console.error("Service worker registration failed", error));
