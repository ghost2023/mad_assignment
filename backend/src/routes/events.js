const { Router } = require('express');
const { getData, save, nextId } = require('../data/store');
const authMiddleware = require('../middleware/auth');

const router = Router();
router.use(authMiddleware);

router.get('/', (req, res) => {
  const data = getData();
  const events = data.events.filter(e => !e.deleted);

  let result = events;
  if (req.user.role === 'ORGANIZER') {
    result = events.filter(e => e.organizerId === req.user.id);
  } else if (req.user.role === 'BOUNCER') {
    const assignedEventIds = (data.bouncerAssignments || [])
      .filter(a => a.bouncerId === req.user.id)
      .map(a => a.eventId);
    result = events.filter(e => assignedEventIds.includes(e.id));
  }

  res.json(result);
});

router.get('/:id', (req, res) => {
  const data = getData();
  const event = data.events.find(e => e.id === req.params.id && !e.deleted);
  if (!event) return res.status(404).json({ error: 'Event not found' });
  res.json(event);
});

router.post('/', (req, res) => {
  const { title, description, date, location, ticketPrice } = req.body;
  if (!title || !date || !location) {
    return res.status(400).json({ error: 'Title, date, and location are required' });
  }

  if (req.user.role !== 'ORGANIZER') {
    return res.status(403).json({ error: 'Only organizers can create events' });
  }

  const id = nextId('event');
  const event = {
    id,
    title,
    description: description || '',
    date,
    location,
    ticketPrice: ticketPrice || 0,
    organizerId: req.user.id,
    updatedAt: Date.now(),
    deleted: false,
  };

  const data = getData();
  data.events.push(event);
  save();

  res.status(201).json(event);
});

router.put('/:id', (req, res) => {
  const data = getData();
  const event = data.events.find(e => e.id === req.params.id && !e.deleted);
  if (!event) return res.status(404).json({ error: 'Event not found' });

  if (req.user.role !== 'ORGANIZER' || event.organizerId !== req.user.id) {
    return res.status(403).json({ error: 'Not authorized to edit this event' });
  }

  const { title, description, date, location, ticketPrice } = req.body;
  if (title !== undefined) event.title = title;
  if (description !== undefined) event.description = description;
  if (date !== undefined) event.date = date;
  if (location !== undefined) event.location = location;
  if (ticketPrice !== undefined) event.ticketPrice = ticketPrice;
  event.updatedAt = Date.now();

  save();
  res.json(event);
});

router.delete('/:id', (req, res) => {
  const data = getData();
  const event = data.events.find(e => e.id === req.params.id && !e.deleted);
  if (!event) return res.status(404).json({ error: 'Event not found' });

  if (req.user.role !== 'ORGANIZER' || event.organizerId !== req.user.id) {
    return res.status(403).json({ error: 'Not authorized to delete this event' });
  }

  event.deleted = true;
  event.updatedAt = Date.now();

  data.registrations.forEach(r => {
    if (r.eventId === event.id) { r.deleted = true; r.updatedAt = Date.now(); }
  });

  save();
  res.json({ message: 'Event deleted' });
});

module.exports = router;
