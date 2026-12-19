# Asutarute Client

> A Fabric-based Minecraft client shell built for learning and reference, based on the Crk source of Alien and Mio.

![Java](https://img.shields.io/badge/Java-25-orange)
![Minecraft](https://img.shields.io/badge/Minecraft-26.2-green)
![Fabric](https://img.shields.io/badge/Fabric-0.20.1-blue)
![Status](https://img.shields.io/badge/Status-WIP-yellow)
![License](https://img.shields.io/badge/License-MIT-yellow)

## Overview

Asutarute Client is a Fabric-based Minecraft client shell created for learning and reference purposes, based on the Crk source of Alien and Mio.

The current version has no actual gameplay features. Only the UI and interaction layer is implemented:

- **ClickGUI** — module categories, settings panel and color picker
- **Keybinds** — per-module key binding management
- **OGG UI Sounds** — hover and click feedback sounds

## Preview

![ClickGUI Preview](View/Demo.png)

## Getting Started

### Requirements

- JDK 25

### Build

```bash
./gradlew build
```

The build output is located in `build/libs/`.

## Contributing

PRs are welcome — let's build this client together.

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes and open a Pull Request

## License

Released under the [MIT License](LICENSE).

## Disclaimer

This project is intended for learning and reference purposes only. Use at your own risk.