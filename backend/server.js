const express = require('express');
const cors = require('cors');
const multer = require('multer');
const path = require('path');
const fs = require('fs');
const Database = require('better-sqlite3');

const PORT = process.env.PORT || 3000;
const CATEGORIES = ['Digital', '3D', 'Photo'];
const PALETTE = [
  ['#FF7A59', '#1B1464'], ['#2EC4B6', '#0B3C5D'], ['#FFD166', '#2B2D42'],
  ['#F9C74F', '#90323D'], ['#A8DADC', '#1D3557'], ['#B5179E', '#3A0CA3']
];

const app = express();
app.use(cors());
app.use(express.json());

// ---------- uploads ----------
const uploadDir = path.join(__dirname, 'uploads');
fs.mkdirSync(uploadDir, { recursive: true });
app.use('/uploads', express.static(uploadDir));

const upload = multer({
  storage: multer.diskStorage({
    destination: uploadDir,
    filename: (req, file, cb) => {
      const ext = (path.extname(file.originalname || '') || '.jpg').toLowerCase();
      cb(null, Date.now() + '-' + Math.round(Math.random() * 1e6) + ext);
    }
  }),
  limits: { fileSize: 10 * 1024 * 1024 },
  fileFilter: (req, file, cb) =>
    file.mimetype.startsWith('image/') ? cb(null, true) : cb(new Error('Only image files are allowed'))
});

// ---------- database ----------
const db = new Database(path.join(__dirname, 'artvault.db'));
db.exec(`
CREATE TABLE IF NOT EXISTS artworks (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  title TEXT NOT NULL,
  artist TEXT NOT NULL,
  category TEXT NOT NULL DEFAULT 'Digital',
  description TEXT DEFAULT '',
  tags TEXT DEFAULT '',
  year INTEGER,
  color TEXT,
  color2 TEXT,
  image TEXT,
  likes INTEGER DEFAULT 0,
  saves INTEGER DEFAULT 0,
  comments INTEGER DEFAULT 0,
  saved INTEGER DEFAULT 0,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);`);

if (db.prepare('SELECT COUNT(*) AS n FROM artworks').get().n === 0) {
  const ins = db.prepare(`INSERT INTO artworks
    (title, artist, category, description, tags, year, color, color2, likes, saves, comments)
    VALUES (?,?,?,?,?,?,?,?,?,?,?)`);
  [
    ['Neon Dunes', 'Ayesha K.', 'Digital', 'A desert at dusk reimagined in glowing gradients, created with a graphics tablet and layered brushes.', 'abstract,sunset,digital', 2026, '#FF7A59', '#1B1464', 1200, 86, 24],
    ['Deep Calm', 'Hamza R.', 'Digital', 'Layers of ocean blue that fade into a quiet horizon.', 'ocean,calm,blue', 2026, '#2EC4B6', '#0B3C5D', 640, 41, 12],
    ['Solar Bloom', 'Sana M.', 'Digital', 'A flower opening towards the sun, painted with soft digital brushes.', 'flower,sun,warm', 2025, '#FFD166', '#2B2D42', 910, 70, 18],
    ['Ember Lines', 'Bilal A.', 'Digital', 'Flowing lines that look like glowing embers in the dark.', 'lines,fire,abstract', 2026, '#F9C74F', '#90323D', 380, 22, 7],
    ['Glass City', 'Zara T.', '3D', 'A futuristic city rendered in glass and light.', 'city,3d,future', 2026, '#A8DADC', '#1D3557', 760, 55, 15],
    ['Violet Orbit', 'Usman D.', '3D', 'Planets and rings floating in a violet night sky.', 'space,3d,violet', 2025, '#B5179E', '#3A0CA3', 520, 33, 9],
    ['Golden Hour', 'Rida S.', 'Photo', 'Street photography captured just before sunset.', 'street,photo,golden', 2026, '#F6D365', '#FDA085', 430, 28, 6]
  ].forEach(r => ins.run(...r));
}

const toJson = r => ({
  id: r.id, title: r.title, artist: r.artist, category: r.category,
  description: r.description, tags: r.tags, year: r.year,
  color: r.color, color2: r.color2,
  imageUrl: r.image ? '/uploads/' + r.image : null,
  likes: r.likes, saves: r.saves, comments: r.comments, saved: !!r.saved
});
const getById = id => db.prepare('SELECT * FROM artworks WHERE id = ?').get(id);

// ---------- routes ----------
app.get('/api/health', (req, res) => res.json({ ok: true }));

app.get('/api/artworks', (req, res) => {
  const { category, q, saved } = req.query;
  const where = [], args = [];
  if (category && category !== 'All') { where.push('category = ? COLLATE NOCASE'); args.push(category); }
  if (q) { where.push('(title LIKE ? OR artist LIKE ?)'); args.push(`%${q}%`, `%${q}%`); }
  if (saved === '1') where.push('saved = 1');
  const sql = 'SELECT * FROM artworks' + (where.length ? ' WHERE ' + where.join(' AND ') : '') + ' ORDER BY id DESC';
  res.json(db.prepare(sql).all(...args).map(toJson));
});

app.get('/api/artworks/:id', (req, res) => {
  const row = getById(req.params.id);
  if (!row) return res.status(404).json({ error: 'Artwork not found' });
  res.json(toJson(row));
});

app.post('/api/artworks', upload.single('image'), (req, res) => {
  const title = (req.body.title || '').trim();
  const artist = (req.body.artist || '').trim();
  if (!title || !artist) return res.status(400).json({ error: 'title and artist are required' });
  const category = CATEGORIES.includes(req.body.category) ? req.body.category : 'Digital';
  const [c1, c2] = PALETTE[Math.floor(Math.random() * PALETTE.length)];
  const info = db.prepare(`INSERT INTO artworks (title, artist, category, description, year, color, color2, image)
    VALUES (?,?,?,?,?,?,?,?)`).run(
      title, artist, category, (req.body.description || '').trim(),
      new Date().getFullYear(), c1, c2, req.file ? req.file.filename : null);
  res.status(201).json(toJson(getById(info.lastInsertRowid)));
});

app.post('/api/artworks/:id/like', (req, res) => {
  const row = getById(req.params.id);
  if (!row) return res.status(404).json({ error: 'Artwork not found' });
  db.prepare('UPDATE artworks SET likes = likes + 1 WHERE id = ?').run(row.id);
  res.json(toJson(getById(row.id)));
});

app.post('/api/artworks/:id/save', (req, res) => {
  const row = getById(req.params.id);
  if (!row) return res.status(404).json({ error: 'Artwork not found' });
  const nowSaved = row.saved ? 0 : 1;
  db.prepare('UPDATE artworks SET saved = ?, saves = MAX(saves + ?, 0) WHERE id = ?')
    .run(nowSaved, nowSaved ? 1 : -1, row.id);
  res.json(toJson(getById(row.id)));
});

// ---------- errors ----------
app.use((err, req, res, next) => res.status(400).json({ error: err.message || 'Request failed' }));

app.listen(PORT, '0.0.0.0', () => console.log(`ArtVault API running on http://localhost:${PORT}`));
