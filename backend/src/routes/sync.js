const { Router } = require('express');
const { getData, save } = require('../data/store');
const authMiddleware = require('../middleware/auth');

const router = Router();
router.use(authMiddleware);

router.post('/pull', (req, res) => {
  const data = getData();
  const serverTime = Date.now();

  let events = data.events;
  let registrations = data.registrations;
  let bouncerAssignments = data.bouncerAssignments || [];

  if (req.user.role === 'ORGANIZER') {
    const myEventIds = events.filter(e => e.organizerId === req.user.id).map(e => e.id);
    events = events.filter(e => myEventIds.includes(e.id));
    registrations = registrations.filter(r => myEventIds.includes(r.eventId));
    bouncerAssignments = bouncerAssignments.filter(a => myEventIds.includes(a.eventId));
  } else if (req.user.role === 'BOUNCER') {
    const assignedEventIds = bouncerAssignments
      .filter(a => a.bouncerId === req.user.id)
      .map(a => a.eventId);
    events = events.filter(e => assignedEventIds.includes(e.id));
    registrations = registrations.filter(r => assignedEventIds.includes(r.eventId));
    bouncerAssignments = bouncerAssignments.filter(a => a.bouncerId === req.user.id);
  } else if (req.user.role === 'PARTICIPANT') {
    registrations = registrations.filter(r => r.participantId === req.user.id);
    bouncerAssignments = [];
  }

  res.json({ serverTime, events, registrations, bouncerAssignments });
});

router.post('/push', (req, res) => {
  const { clientTime, events: clientEvents, registrations: clientRegistrations, bouncerAssignments: clientAssignments } = req.body;
  const data = getData();
  const serverTime = Date.now();

  if (clientEvents) {
    for (const clientEvent of clientEvents) {
      if (!clientEvent.id) continue;
      const existing = data.events.find(e => e.id === clientEvent.id);
      const clientT = clientEvent.updatedAt || 0;
      const serverT = existing ? existing.updatedAt || 0 : 0;
      if (!existing) {
        data.events.push({ ...clientEvent, updatedAt: serverTime });
      } else if (clientT >= serverT) {
        Object.assign(existing, clientEvent, { updatedAt: serverTime });
      }
    }
  }

  if (clientRegistrations) {
    for (const clientReg of clientRegistrations) {
      if (!clientReg.id) continue;
      const existing = data.registrations.find(r => r.id === clientReg.id);
      const clientT = clientReg.updatedAt || 0;
      const serverT = existing ? existing.updatedAt || 0 : 0;
      if (!existing) {
        data.registrations.push({ ...clientReg, updatedAt: serverTime });
      } else if (clientT >= serverT) {
        Object.assign(existing, clientReg, { updatedAt: serverTime });
      }
    }
  }

  if (clientAssignments && req.user.role === 'ORGANIZER') {
    const organizerEventIds = data.events
      .filter(e => e.organizerId === req.user.id)
      .map(e => e.id);
    const validAssignments = clientAssignments.filter(a => organizerEventIds.includes(a.eventId));
    const existingAssignments = (data.bouncerAssignments || [])
      .filter(a => !organizerEventIds.includes(a.eventId));
    data.bouncerAssignments = [...existingAssignments, ...validAssignments];
  }

  save();

  let events = data.events;
  let registrations = data.registrations;
  let bouncerAssignments = data.bouncerAssignments || [];

  if (req.user.role === 'ORGANIZER') {
    const myEventIds = events.filter(e => e.organizerId === req.user.id).map(e => e.id);
    events = events.filter(e => myEventIds.includes(e.id));
    registrations = registrations.filter(r => myEventIds.includes(r.eventId));
    bouncerAssignments = bouncerAssignments.filter(a => myEventIds.includes(a.eventId));
  } else if (req.user.role === 'BOUNCER') {
    const assignedEventIds = bouncerAssignments
      .filter(a => a.bouncerId === req.user.id)
      .map(a => a.eventId);
    events = events.filter(e => assignedEventIds.includes(e.id));
    registrations = registrations.filter(r => assignedEventIds.includes(r.eventId));
    bouncerAssignments = bouncerAssignments.filter(a => a.bouncerId === req.user.id);
  } else if (req.user.role === 'PARTICIPANT') {
    registrations = registrations.filter(r => r.participantId === req.user.id);
    bouncerAssignments = [];
  }

  res.json({ serverTime, events, registrations, bouncerAssignments });
});

module.exports = router;
