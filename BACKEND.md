# JARVIS Ultimate - Backend Deployment Guide

## Overview
The RemoteConnectionCentre in JARVIS Ultimate connects to a self-hosted backend
for device registration, remote commands, and status monitoring.

## Backend Endpoints

The backend must implement the following HTTP endpoints:

### POST /register
Register a device with the backend.
- Body: deviceId=<device_id>
- Response: JSON { status: "ok", deviceId: "<id>" }

### POST /command
Send a remote command to a device.
- Body: deviceId=<device_id>&command=<command>
- Response: JSON { status: "ok", command: "<command>" }

### GET /status
Get device status.
- Query: deviceId=<device_id>
- Response: JSON { status: "online", battery: "...", ... }

## Configuration
In the Remote Connection Centre screen of the app:
1. Enter your backend URL (e.g. https://jarvis.example.com)
2. Enter a unique Device ID
3. Tap "Save Configuration"
4. Tap "Register Device"

## Security
- All communication should use HTTPS
- Device IDs should be unique per installation
- Consider adding API key authentication on the backend
- The app does not store backend credentials in plain text beyond SharedPreferences

## Sample Backend (Node.js/Express)
```javascript
const express = require('express');
const app = express();
app.use(express.urlencoded({ extended: true }));

app.post('/register', (req, res) => {
    const { deviceId } = req.body;
    res.json({ status: 'ok', deviceId });
});

app.post('/command', (req, res) => {
    const { deviceId, command } = req.body;
    res.json({ status: 'ok', deviceId, command });
});

app.get('/status', (req, res) => {
    res.json({ status: 'online', deviceId: req.query.deviceId });
});

app.listen(3000);
```

## Deployment
Deploy on any cloud provider (Heroku, Railway, Render, AWS, DigitalOcean, etc.).
Free tiers are sufficient for low-traffic personal use.

## Limitations
- The backend is NOT included in the APK; you must deploy it separately.
- Without a backend, the Remote Connection Centre will show connection errors.
- This is expected behavior; remote features require self-hosted infrastructure.
