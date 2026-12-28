# Java Socket Chat Application

A real-time, multi-user chat application using a client-server architecture over TCP/IP.

## Features

- Multiple users connected at the same time (tested with 6)
- Real-time messaging
- One thread per client
- Join and leave notifications
- Handles unexpected disconnections

## How to run

```bash
cd src
javac *.java
java ChatServer        # terminal 1
java ChatClient        # one new terminal per user
```

To connect from another computer on the same network, use the server's IP address:
`java ChatClient 192.168.1.10` (replace with the real IP)

Type `/quit` to leave.

## Screenshots

![Server with users joined](screenshots/2-unexpected-disconnect.png)

![Server with users joined](screenshots/1-server-users-joined.png)

See the `screenshots` folder.
