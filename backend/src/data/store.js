const fs = require('fs');
const path = require('path');

const DB_PATH = path.join(__dirname, '../../data.json');

const defaultData = {
  users: [
    { id: 'u1', username: 'organizer', password: 'pass', role: 'ORGANIZER', email: 'organizer@eventgates.test', displayName: 'Nora Organizer' },
    { id: 'u2', username: 'participant', password: 'pass', role: 'PARTICIPANT', email: 'participant@eventgates.test', displayName: 'Pat Participant' },
    { id: 'u3', username: 'bouncer', password: 'pass', role: 'BOUNCER', email: 'bouncer@eventgates.test', displayName: 'Ben Bouncer' },
  ],
  events: [
    { id: 'e1', title: 'Spring Music Fest', description: 'Annual spring music festival with live bands', date: '2026-06-15', location: 'Main Auditorium', ticketPrice: 25.0, organizerId: 'u1', updatedAt: Date.now(), deleted: false },
    { id: 'e2', title: 'Art Gallery Night', description: 'Student art exhibition and networking', date: '2026-06-20', location: 'Arts Building', ticketPrice: 10.0, organizerId: 'u1', updatedAt: Date.now(), deleted: false },
    { id: 'e3', title: 'Tech Hackathon', description: '24-hour coding competition', date: '2026-07-01', location: 'CS Building', ticketPrice: 0, organizerId: 'u1', updatedAt: Date.now(), deleted: false },
    { id: 'e4', title: 'Movie Night Under the Stars', description: 'Outdoor movie screening', date: '2026-07-10', location: 'Campus Lawn', ticketPrice: 5.0, organizerId: 'u1', updatedAt: Date.now(), deleted: false },
  ],
  registrations: [
    { id: 'r1', eventId: 'e1', participantId: 'u2', checkedIn: false, registeredAt: Date.now(), updatedAt: Date.now(), deleted: false },
  ],
  tokens: {},
  bouncerAssignments: [
    { eventId: 'e1', bouncerId: 'u3' },
  ],
  nextIds: { user: 4, event: 5, registration: 2 },
};

let data = null;

function load() {
  try {
    if (fs.existsSync(DB_PATH)) {
      const raw = fs.readFileSync(DB_PATH, 'utf-8');
      data = JSON.parse(raw);
      return data;
    }
  } catch (e) {
    console.warn('Failed to load data.json, using defaults');
  }
  data = JSON.parse(JSON.stringify(defaultData));
  save();
  return data;
}

function save() {
  try {
    const dir = path.dirname(DB_PATH);
    if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
    fs.writeFileSync(DB_PATH, JSON.stringify(data, null, 2), 'utf-8');
  } catch (e) {
    console.error('Failed to save data.json', e);
  }
}

function getData() {
  if (!data) load();
  return data;
}

function nextId(prefix) {
  const n = data.nextIds[prefix] || 1;
  data.nextIds[prefix] = n + 1;
  save();
  return prefix.charAt(0) + n;
}

load();

module.exports = { getData, save, nextId };
