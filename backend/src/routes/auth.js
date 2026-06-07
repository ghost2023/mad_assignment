const { Router } = require('express');
const crypto = require('crypto');
const { getData, save, nextId } = require('../data/store');
const authMiddleware = require('../middleware/auth');

const router = Router();

router.post('/login', (req, res) => {
  const { username, password } = req.body;
  if (!username || !password) {
    return res.status(400).json({ error: 'Username and password are required' });
  }

  const data = getData();
  const user = data.users.find(u => u.username === username && u.password === password);
  if (!user) {
    return res.status(401).json({ error: 'Invalid credentials' });
  }

  const token = crypto.randomUUID();
  data.tokens[token] = user.id;
  save();

  res.json({
    id: user.id,
    username: user.username,
    role: user.role,
    email: user.email,
    displayName: user.displayName,
    token,
  });
});

router.post('/signup', (req, res) => {
  const { username, password, email, displayName, role } = req.body;
  if (!username || !password || !email || !displayName || !role) {
    return res.status(400).json({ error: 'All fields are required' });
  }

  if (!['PARTICIPANT', 'ORGANIZER', 'BOUNCER'].includes(role)) {
    return res.status(400).json({ error: 'Invalid role' });
  }

  const data = getData();
  if (data.users.find(u => u.username === username)) {
    return res.status(409).json({ error: 'Username already taken' });
  }

  const id = nextId('user');
  const user = { id, username, password, role, email, displayName };
  data.users.push(user);

  const token = crypto.randomUUID();
  data.tokens[token] = id;
  save();

  res.status(201).json({
    id: user.id,
    username: user.username,
    role: user.role,
    email: user.email,
    displayName: user.displayName,
    token,
  });
});

router.get('/me', authMiddleware, (req, res) => {
  res.json({
    id: req.user.id,
    username: req.user.username,
    role: req.user.role,
    email: req.user.email,
    displayName: req.user.displayName,
  });
});

router.post('/logout', authMiddleware, (req, res) => {
  const data = getData();
  delete data.tokens[req.token];
  save();
  res.json({ message: 'Logged out' });
});

module.exports = router;
