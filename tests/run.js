// Headless-DOM regression suite for public/index.html.
// Run locally:  cd tests && npm install && npm test
// Runs automatically in CI via .github/workflows/frontend-tests.yml on every push.

const fs = require('fs');
const path = require('path');
const { JSDOM } = require('jsdom');

const htmlPath = path.join(__dirname, '..', 'public', 'index.html');
const html = fs.readFileSync(htmlPath, 'utf8');
const scriptSrc = html.match(/<script>([\s\S]*)<\/script>/)[1];

const results = [];
async function step(name, fn) {
  try {
    await fn();
    results.push({ name, status: 'PASS' });
  } catch (e) {
    results.push({ name, status: 'FAIL', error: (e && e.message) || String(e) });
  }
}

async function run() {
  const dom = new JSDOM(
    '<!doctype html><html><body><div id="app"></div><div id="toast" role="status"></div></body></html>',
    { url: 'https://example.com/', pretendToBeVisual: true, runScripts: 'outside-only' }
  );
  const { window } = dom;
  window.matchMedia = window.matchMedia || (q => ({ matches: false, media: q, addEventListener(){}, removeEventListener(){} }));
  window.HTMLCanvasElement.prototype.getContext = function () {
    const noop = () => {};
    return { clearRect: noop, beginPath: noop, moveTo: noop, lineTo: noop, arc: noop, fill: noop, stroke: noop, closePath: noop,
      set fillStyle(v){}, set globalAlpha(v){}, set strokeStyle(v){}, set lineWidth(v){} };
  };
  window.confirm = () => true;
  window.alert = () => {};
  const windowErrors = [];
  window.addEventListener('error', e => windowErrors.push(e.error ? e.error.stack : e.message));

  let evalError = null;
  try { window.eval(scriptSrc + '\nfunction __probe(expr){ return eval(expr); }'); } catch (e) { evalError = e; }
  const probe = expr => window.eval(`__probe(${JSON.stringify(expr)})`);

  const $ = s => window.document.querySelector(s);
  const need = s => { const el = $(s); if (!el) throw new Error('missing element: ' + s); return el; };
  function fire(el, type) { el.dispatchEvent(new window.Event(type, { bubbles: true, cancelable: true })); }
  function click(sel) { need(sel).click(); }
  function setVal(sel, v) { const el = need(sel); el.value = v; fire(el, 'input'); }
  const wait = ms => new Promise(r => setTimeout(r, ms));

  await step('Script evaluates without throwing', () => { if (evalError) throw evalError; });
  await step('Boots to login page', () => need('#loginForm'));
  await step('No window errors during boot', () => { if (windowErrors.length) throw new Error(windowErrors.join(' | ')); });

  await step('Empty login shows email error', () => {
    click('#li-submit');
    if (!need('#err-email').textContent.includes('Enter your email')) throw new Error('no email error shown');
  });

  await step('Wrong password rejected, stays on login', async () => {
    setVal('#li-email', 'nitesh@gatherly.io');
    setVal('#li-pass', 'wrongpass');
    click('#li-submit');
    await wait(1000);
    if (!need('#err-pass').textContent.toLowerCase().includes('don')) throw new Error('no mismatch message');
    if (!$('#loginForm')) throw new Error('left login page on failed login');
  });

  await step('Correct admin demo login (Nitesh) reaches dashboard', async () => {
    setVal('#li-email', 'nitesh@gatherly.io');
    setVal('#li-pass', 'admin123');
    click('#li-submit');
    await wait(1300);
    if (!$('.app')) throw new Error('dashboard did not render');
  });

  await step('Sidebar shows Nitesh as Senior Administrator', () => {
    const name = need('.who-id b').textContent;
    const title = need('.who-id div span').textContent;
    if (!name.includes('Nitesh') || !title.includes('Senior Administrator')) throw new Error('got: ' + name + ' / ' + title);
  });

  await step('Approving a pending event flips status', async () => {
    click('[data-a=nav][data-i=approvals]');
    const btn = need('[data-a=approve]');
    const id = btn.dataset.i;
    click('[data-a=approve]');
    await wait(500);
    const ev = probe(`S.events.find(e=>e.id==${id})`);
    if (ev.status !== 'approved') throw new Error('status is ' + ev.status);
  });

  await step('Logout, then Organizer demo (Atul) logs in', async () => {
    click('[data-a=logout]');
    setVal('#li-email', 'atul@gatherly.io');
    setVal('#li-pass', 'organizer123');
    click('#li-submit');
    await wait(1300);
    if (!$('.app')) throw new Error('organizer dashboard did not render');
    const title = need('.who-id div span').textContent;
    if (!title.includes('Organizer')) throw new Error('expected Organizer title, got ' + title);
  });

  await step('Logout, then Attendee demo (Aman) logs in', async () => {
    click('[data-a=logout]');
    setVal('#li-email', 'aman@gatherly.io');
    setVal('#li-pass', 'attendee123');
    click('#li-submit');
    await wait(1300);
    if (!$('.app')) throw new Error('attendee dashboard did not render');
    const title = need('.who-id div span').textContent;
    if (!title.includes('Attendee')) throw new Error('expected Attendee title, got ' + title);
  });

  await step('Signup rejects duplicate email', () => {
    click('[data-a=logout]');
    click('#go-signup');
    const modal = need('.modal');
    modal.querySelector('input[name=name]').value = 'Test User';
    modal.querySelector('input[name=email]').value = 'nitesh@gatherly.io';
    modal.querySelector('input[name=pass]').value = 'abcdef';
    modal.querySelector('button.btn:not([type=button])').click();
    if (!$('.modal')) throw new Error('modal closed despite duplicate email');
  });

  await step('Persistence: state actually saved to localStorage', () => {
    const x = $('.modal [data-x]'); if (x) x.click();
    const raw = window.localStorage.getItem('gatherly_demo_v1');
    if (!raw) throw new Error('nothing saved');
    const saved = JSON.parse(raw);
    if (!Array.isArray(saved.users) || saved.users.length < 3) throw new Error('bad saved state');
  });

  await step('No mousemove listener leak across login/logout cycles', async () => {
    let net = 0;
    const origAdd = window.addEventListener.bind(window);
    const origRemove = window.removeEventListener.bind(window);
    window.addEventListener = function (type, fn, opts) { if (type === 'mousemove') net++; return origAdd(type, fn, opts); };
    window.removeEventListener = function (type, fn, opts) { if (type === 'mousemove') net--; return origRemove(type, fn, opts); };
    for (let i = 0; i < 3; i++) {
      setVal('#li-email', 'nitesh@gatherly.io');
      setVal('#li-pass', 'admin123');
      click('#li-submit');
      await wait(1300);
      click('[data-a=logout]');
    }
    window.addEventListener = origAdd;
    window.removeEventListener = origRemove;
    if (net !== 0) throw new Error('listener leak regressed! net mousemove listeners = ' + net);
  });

  await step('Theme toggle cycles auto -> light -> dark -> auto', async () => {
    setVal('#li-email', 'nitesh@gatherly.io');
    setVal('#li-pass', 'admin123');
    click('#li-submit');
    await wait(1300);
    const toggle = need('#theme-toggle');
    click('#theme-toggle');
    const afterLight = window.document.documentElement.getAttribute('data-theme');
    click('#theme-toggle');
    const afterDark = window.document.documentElement.getAttribute('data-theme');
    click('#theme-toggle');
    const afterAuto = window.document.documentElement.getAttribute('data-theme');
    if (afterLight !== 'light' || afterDark !== 'dark' || afterAuto !== null) {
      throw new Error(`unexpected cycle: light=${afterLight} dark=${afterDark} auto=${afterAuto}`);
    }
  });

  console.log('\n==================== GATHERLY FRONTEND TESTS ====================');
  let pass = 0, fail = 0;
  for (const r of results) {
    if (r.status === 'PASS') { pass++; console.log('PASS - ' + r.name); }
    else { fail++; console.log('FAIL - ' + r.name + '\n       -> ' + r.error); }
  }
  console.log('===================================================================');
  console.log(`${pass} passed, ${fail} failed, ${results.length} total`);
  process.exit(fail > 0 ? 1 : 0);
}

run().catch(e => { console.error('TEST HARNESS CRASHED:', e); process.exit(2); });
setTimeout(() => { console.error('TEST HARNESS TIMED OUT'); process.exit(3); }, 20000).unref?.();
