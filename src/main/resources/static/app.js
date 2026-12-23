const LOADERS = [
  { group: 'The problem', id: 'NAIVE', name: 'Plain query',
    why: 'One query gets the tickets. Then every row asks for its customer and its replies, and each of those is one more query.',
    code: 'select t from Ticket t\n\n// then, for each ticket:\nticket.getCustomer().getName()   // query\nticket.getReplies().size()       // query' },
  { group: 'The fixes', id: 'JOIN_FETCH', name: 'Join fetch',
    why: 'The query says what to load along with the tickets, so the loop finds everything already there.',
    code: 'select t from Ticket t\njoin fetch t.customer\nleft join fetch t.replies' },
  { id: 'ENTITY_GRAPH', name: 'Entity graph',
    why: 'The same idea as join fetch, declared with an annotation. It suits repository methods whose query you do not want to rewrite.',
    code: '@EntityGraph(attributePaths = {"customer", "replies"})' },
  { id: 'BATCH', name: 'Batch fetching',
    why: 'The code is the same as the plain query. Hibernate now fills up to 50 waiting customers or reply lists with one query.',
    code: 'hibernate.default_batch_fetch_size=50\n\n// this app sets it for one session:\nsession.setFetchBatchSize(50)' },
  { id: 'PROJECTION', name: 'DTO projection',
    why: 'The screen needs a count and a date, not the replies themselves, so the database works them out. No entities are built. The real inbox uses this one.',
    code: 'select new InboxRow(t.id, t.subject, c.name,\n    t.status, count(r), max(r.sentAt))\nfrom Ticket t join t.customer c\nleft join t.replies r\ngroup by ...' },
  { group: 'Before Hibernate 7.4', id: 'IN_MEMORY_PAGING', name: 'Paged join fetch',
    why: 'One query, but it reads every ticket in the table and Hibernate picks out the page in memory. Look at the entities, not the queries.',
    code: '// same query as Join fetch, plus the hint that\n// brings the old behaviour back:\norg.hibernate.limitInMemory = true' },
  { id: 'TWO_STEP', name: 'Ids first',
    why: 'The usual way around in-memory paging: get one page of ids, then join fetch only those tickets.',
    code: 'select t.id from Ticket t            // paged\n\nselect t from Ticket t\njoin fetch t.customer\nleft join fetch t.replies\nwhere t.id in :ids' },
];
const $ = id => document.getElementById(id);
let current = LOADERS[0], page = 0, openId = null, latest = 0;

function el(tag, text, cls) {
  const node = document.createElement(tag);
  if (text != null) node.textContent = text;   // textContent, so a reply can never inject HTML
  if (cls) node.className = cls;
  return node;
}

async function api(path, body) {
  const options = body === undefined ? {} :
    { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) };
  const res = await fetch('/api' + path, options);
  if (!res.ok) throw new Error(`Request failed (${res.status})`);
  return res.json();
}

function guard(action) {
  return async (...args) => {
    $('error').hidden = true;
    try { await action(...args); }
    catch (e) { $('error').textContent = e.message; $('error').hidden = false; }
  };
}

const when = t => t ? new Date(t).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' }) : '–';
const fetchLab = loader => api(`/lab/${loader.id}?page=${page}&size=${$('size').value}`);

function setCount(loader, result) {
  loader.badge.textContent = result.queries;
  loader.badge.className = result.queries > 10 ? 'bad' : '';
}

function clearCounts() { LOADERS.forEach(l => { l.badge.textContent = ''; }); }

const load = guard(async () => {
  const call = ++latest, loader = current;
  LOADERS.forEach(l => l.button.setAttribute('aria-pressed', l === loader));
  const r = await fetchLab(loader);
  if (call !== latest) return;               // a newer click won
  setCount(loader, r);

  $('rows').replaceChildren(...r.rows.map(t => {
    const row = el('tr'), first = el('td'), link = el('button', `#${t.id} ${t.subject}`, 'link');
    link.onclick = guard(() => openThread(t.id));
    first.append(link);
    row.append(first, el('td', t.customer), el('td', t.status === 'OPEN' ? 'Open' : 'Closed', t.status),
      el('td', t.replies, 'num'), el('td', when(t.lastReplyAt)));
    return row;
  }));

  $('queries').textContent = r.queries;
  $('queries').className = r.queries > 10 ? 'bad' : '';
  $('entities').textContent = r.entities;
  $('entities').className = r.entities > 500 ? 'bad' : '';
  $('wait').textContent = r.queries * 5 + ' ms';
  $('wait').className = r.queries > 10 ? 'bad' : '';
  $('why').textContent = loader.why;
  $('code').textContent = loader.code;

  const seen = new Map();
  r.sql.forEach(s => seen.set(s, (seen.get(s) || 0) + 1));
  $('sql').replaceChildren(...[...seen].map(([sql, n]) => {
    const li = el('li');
    li.append(el('b', n === 1 ? 'Ran once' : `Ran ${n} times`, n > 1 ? 'bad' : ''), el('div', sql));
    return li;
  }));

  $('page').textContent = 'Page ' + (page + 1);
  $('prev').disabled = page === 0;
  $('next').disabled = r.rows.length < Number($('size').value);
});

function showThread(t) {
  openId = t.id;
  $('subject').textContent = `#${t.id} ${t.subject}`;
  $('who').textContent = `${t.customer}, ${t.status === 'OPEN' ? 'open' : 'closed'}`;
  $('replies').replaceChildren(...(t.replies.length ? t.replies.map(r => {
    const li = el('li', r.message);
    li.prepend(el('small', when(r.sentAt)));
    return li;
  }) : [el('li', 'No replies yet.')]));
  $('form').hidden = t.status === 'CLOSED';
}

async function openThread(id) {
  showThread(await api('/tickets/' + id));
  $('message').value = '';
  $('thread').showModal();
}

for (const loader of LOADERS) {
  if (loader.group) $('loaders').append(el('h2', loader.group));
  loader.button = el('button', null, 'loader');
  loader.badge = el('b');
  loader.button.append(el('span', loader.name), loader.badge);
  loader.button.onclick = () => { current = loader; load(); };
  $('loaders').append(loader.button);
}

$('all').onclick = guard(async () => {
  for (const loader of LOADERS) setCount(loader, await fetchLab(loader));
});
$('prev').onclick = () => { page--; clearCounts(); load(); };
$('next').onclick = () => { page++; clearCounts(); load(); };
$('size').onchange = () => { page = 0; clearCounts(); load(); };
$('shut').onclick = () => $('thread').close();
$('thread').onclose = load;
$('form').onsubmit = guard(async e => {
  e.preventDefault();
  showThread(await api(`/tickets/${openId}/replies`, { message: $('message').value }));
  $('message').value = '';
});
$('close').onclick = guard(async () => showThread(await api(`/tickets/${openId}/close`, {})));
load();
