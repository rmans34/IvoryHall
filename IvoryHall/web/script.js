const $ = id => document.getElementById(id);
let movies = [], sold = 0, bookingRevenue = 0, admin = false, confirmAction = null, toastTimer = null;

function parse(text) {
  const [head, ...rows] = text.trim().split(/\r?\n/).filter(Boolean).map(line => line.split(','));
  return rows.map(row => Object.fromEntries(head.map((key, i) => [key, row[i]])));
}

function escapeHtml(text) {
  return String(text).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function money(amount) {
  return 'Rs ' + Number(amount).toLocaleString('en-US');
}

function toast(text) {
  const el = $('toast');
  el.textContent = text;
  el.hidden = false;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { el.hidden = true; }, 3200);
}

function closeModal() {
  $('modal').hidden = true;
  confirmAction = null;
}

function openModal(title, subtitle, bodyHtml, confirmText, action, danger) {
  $('modalTitle').textContent = title;
  $('modalSubtitle').textContent = subtitle;
  $('modalBody').innerHTML = bodyHtml;
  $('modalConfirm').textContent = confirmText;
  $('modalConfirm').className = 'btn ' + (danger ? 'btn-danger' : 'btn-primary');
  confirmAction = action;
  $('modal').hidden = false;
  const first = $('modalBody').querySelector('input');
  if (first) first.focus();
}

function bookDialog(m) {
  openModal('Book tickets', m.title + '  •  ' + money(m.price) + ' per seat',
    '<label class="field"><span>Number of seats (1 to 10)</span>' +
    '<input id="seatCount" type="number" min="1" max="10" value="2"></label>' +
    '<p class="total-line" id="seatTotal"></p>',
    'Confirm booking', () => {
      const input = $('seatCount');
      const seats = Number(input.value);
      if (!Number.isInteger(seats) || seats < 1 || seats > 10) {
        toast('Choose between 1 and 10 seats.');
        input.focus();
        return;
      }
      sold += seats;
      bookingRevenue += seats * Number(m.price);
      closeModal();
      draw();
      toast('Booked ' + seats + (seats === 1 ? ' seat' : ' seats') + ' for ' + m.title + '!');
    });
  const update = () => { $('seatTotal').textContent = 'Total: ' + money(Number($('seatCount').value) * Number(m.price)); };
  $('seatCount').addEventListener('input', update);
  update();
}

function deleteDialog(m) {
  openModal('Delete movie', 'Remove this showtime from IvoryHall',
    '<p>Delete <strong>' + escapeHtml(m.title) + '</strong> from the list?</p>',
    'Delete movie', () => {
      movies = movies.filter(x => x !== m);
      closeModal();
      draw();
      toast('Removed ' + m.title);
    }, true);
}

function draw() {
  const key = $('search').value.trim().toLowerCase();
  const by = $('sort').value;
  $('form').hidden = !admin;
  $('guide').hidden = admin;
  $('welcome').textContent = admin ? 'Manage your cinema catalogue' : 'Your next favourite film is waiting';

  $('stats').textContent = movies.length + ' showtimes  •  ' + sold + ' seats booked  •  ' + money(bookingRevenue) + ' total sales';
  $('statMovies').textContent = movies.length;
  $('statSeats').textContent = sold;
  $('statRevenue').textContent = money(bookingRevenue);

  const filtered = movies
    .filter(m => `${m.title} ${m.description} ${m.date}`.toLowerCase().includes(key))
    .sort((a, b) => by === 'price' ? Number(a.price) - Number(b.price)
      : by === 'date' ? String(a.date).localeCompare(String(b.date))
        : String(a.title).localeCompare(String(b.title)));

  $('resultCount').textContent = filtered.length + (filtered.length === 1 ? ' movie' : ' movies')
    + (key ? ' matching your search' : '');

  const list = $('list');
  list.replaceChildren();
  if (!filtered.length) {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = 6;
    td.className = 'empty';
    td.textContent = 'No movies found. Try another search or clear the filters.';
    tr.append(td);
    list.append(tr);
    return;
  }

  for (const m of filtered) {
    const tr = document.createElement('tr');
    for (const value of [m.title, m.description, m.date])
      tr.insertCell().textContent = value;

    const genreCell = tr.insertCell();
    const pill = document.createElement('span');
    pill.className = 'genre';
    pill.textContent = m.genre;
    genreCell.append(pill);

    const priceCell = tr.insertCell();
    priceCell.className = 'price';
    priceCell.textContent = money(m.price);

    const actionCell = tr.insertCell();
    actionCell.className = 'action';
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'btn ' + (admin ? 'btn-danger' : 'btn-primary') + ' btn-sm';
    button.textContent = admin ? 'Delete' : 'Book seats';
    button.onclick = () => admin ? deleteDialog(m) : bookDialog(m);
    actionCell.append(button);
    list.append(tr);
  }
}

function setRole(isAdmin) {
  admin = isAdmin;
  $('roleAdmin').classList.toggle('active', admin);
  $('roleCustomer').classList.toggle('active', !admin);
  draw();
}

$('roleAdmin').onclick = () => setRole(true);
$('roleCustomer').onclick = () => setRole(false);
$('search').oninput = draw;
$('sort').onchange = draw;
$('clear').onclick = () => { $('search').value = ''; $('sort').value = 'title'; draw(); };
$('modalCancel').onclick = closeModal;
$('modalConfirm').onclick = () => { if (confirmAction) confirmAction(); };
$('modal').addEventListener('click', e => { if (e.target === $('modal')) closeModal(); });
document.addEventListener('keydown', e => { if (e.key === 'Escape' && !$('modal').hidden) closeModal(); });

$('form').onsubmit = e => {
  e.preventDefault();
  const data = Object.fromEntries(new FormData(e.target));
  movies.push({ ...data, price: Number(data.price) });
  e.target.reset();
  draw();
  toast('Added ' + data.title + ' to Now Showing!');
};

function start(m) {
  movies = parse(m);
  sold = 0;
  bookingRevenue = 0;
  $('picker').hidden = true;
  draw();
}

async function load(file) {
  const response = await fetch('../data/' + file);
  if (!response.ok) throw new Error(file);
  return response.text();
}

$('files').onchange = async e => {
  const file = [...e.target.files].find(f => f.name === 'movies.csv');
  if (file) start(await file.text());
  else toast('Select movies.csv.');
};

load('movies.csv')
  .then(m => start(m))
  .catch(() => { $('picker').hidden = false; });
