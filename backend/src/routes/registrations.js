const { Router } = require('express');
const { getData, save, nextId } = require('../data/store');
const authMiddleware = require('../middleware/auth');

const router = Router();
router.use(authMiddleware);

router.get('/event/:eventId', (req, res) => {
  const data = getData();
  const regs = data.registrations.filter(r => r.eventId === req.params.eventId && !r.deleted);
  res.json(regs);
});

router.get('/user/:userId', (req, res) => {
  const data = getData();
  const regs = data.registrations.filter(r => r.participantId === req.params.userId && !r.deleted);
  res.json(regs);
});

router.post('/', (req, res) => {
  const { eventId } = req.body;
  if (!eventId) return res.status(400).json({ error: 'eventId is required' });

  if (req.user.role !== 'PARTICIPANT') {
    return res.status(403).json({ error: 'Only participants can register' });
  }

  const data = getData();
  const event = data.events.find(e => e.id === eventId && !e.deleted);
  if (!event) return res.status(404).json({ error: 'Event not found' });

  const exists = data.registrations.find(r => r.eventId === eventId && r.participantId === req.user.id && !r.deleted);
  if (exists) return res.status(409).json({ error: 'Already registered' });

  const id = nextId('registration');
  const now = Date.now();
  const reg = {
    id, eventId, participantId: req.user.id,
    checkedIn: false, registeredAt: now, updatedAt: now, deleted: false,
  };

  data.registrations.push(reg);
  save();
  res.status(201).json(reg);
});

router.put('/:id/checkin', (req, res) => {
  const data = getData();
  const reg = data.registrations.find(r => r.id === req.params.id && !r.deleted);
  if (!reg) return res.status(404).json({ error: 'Registration not found' });

  if (req.user.role !== 'BOUNCER' && req.user.role !== 'ORGANIZER') {
    return res.status(403).json({ error: 'Not authorized to check in' });
  }

  reg.checkedIn = true;
  reg.updatedAt = Date.now();
  save();
  res.json(reg);
});

router.delete('/event/:eventId/user/:userId', (req, res) => {
  const data = getData();
  const reg = data.registrations.find(
    r => r.eventId === req.params.eventId && r.participantId === req.params.userId && !r.deleted
  );
  if (!reg) return res.status(404).json({ error: 'Registration not found' });

  if (req.user.role !== 'PARTICIPANT' || reg.participantId !== req.user.id) {
    return res.status(403).json({ error: 'Not authorized to cancel this registration' });
  }

  reg.deleted = true;
  reg.updatedAt = Date.now();
  save();
  res.json({ message: 'Registration cancelled' });
});

module.exports = router;
