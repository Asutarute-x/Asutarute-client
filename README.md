# Asutarute Client

> 学习和参考 Alien 与 Mio 的 Crk（源码）制作的客户端壳。

![Java](https://img.shields.io/badge/Java-25-orange)
![Minecraft](https://img.shields.io/badge/Minecraft-26.2-green)
![Fabric](https://img.shields.io/badge/Fabric-0.20.1-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## 项目简介

Asutarute Client 是一个基于 Fabric 的 Minecraft 客户端壳，学习和参考 Alien 与 Mio 的 Crk（源码）实现。

当前版本没有实际游戏功能，仅完成界面与交互层：

- **ClickGUI**：模块分类、设置面板与颜色选择器
- **Key 绑定**：模块快捷键管理
- **OGG UI 音效**：悬停、点击等界面反馈音效

## 界面预览

![ClickGUI 预览](View/Demo.png)

## 快速开始

### 环境要求

- JDK 25

### 构建

```bash
./gradlew build
```

构建产物位于 `build/libs/`。

## 参与贡献

欢迎提交 PR，一起打造这个客户端。

1. Fork 本仓库
2. 创建功能分支：`git checkout -b feature/your-feature`
3. 提交改动并创建 Pull Request

## 许可证

本项目基于 [MIT License](LICENSE) 发布。