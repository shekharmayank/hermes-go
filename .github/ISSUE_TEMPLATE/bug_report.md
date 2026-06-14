---
name: Bug report
about: Report something that's broken or behaving unexpectedly
title: "[Bug]: "
labels: bug
assignees: ''
---

## Describe the bug

A clear and concise description of what the bug is.

## To reproduce

Steps to reproduce the behavior:

1. Go to '...'
2. Tap on '...'
3. Type '...'
4. See error

## Expected behavior

A clear and concise description of what you expected to happen.

## Screenshots / screen recordings

If applicable, add screenshots or a screen recording to help explain the problem.

## Environment

- Device: e.g. Pixel 8, Samsung Galaxy S22
- Android version: e.g. Android 14, 15
- App version / commit SHA: (visible in Settings → About, or the commit you're on)
- Hermes server version (if relevant):

## Logs

If you can, grab a logcat snippet from the time the bug occurred. Filter by `ChatVM` or `HermesRepo` / `HermesApi` for the most useful output:

```bash
adb logcat -d -s ChatVM HermesRepo HermesApi ChatStreamService:* | tail -200
```

**⚠️ Make sure to redact any API keys, hostnames, or other secrets before pasting logs.**

## Additional context

Anything else that might help — server config (without secrets), what you were doing right before, related issues, etc.
