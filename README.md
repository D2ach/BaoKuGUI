<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-26.2+-62B47A?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft"/>
  <img src="https://img.shields.io/badge/Paper-API-2C2C2C?style=for-the-badge" alt="Paper"/>
  <img src="https://img.shields.io/badge/Folia-Supported-8B5CF6?style=for-the-badge" alt="Folia"/>
  <img src="https://img.shields.io/badge/License-MIT-0EA5E9?style=for-the-badge" alt="MIT"/>
  <img src="https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
</p>

<h1 align="center">BaoKuGUI</h1>

<p align="center">
  <b>试炼宝库 GUI 插件</b><br/>
  用沉浸式界面开启普通 / 不祥宝库，掉落表贴近原版 Wiki 数据。
</p>

<p align="center">
  <a href="https://morndream.top">morndream.top</a> ·
  <a href="#-功能特性">功能</a> ·
  <a href="#-安装">安装</a> ·
  <a href="#-命令与权限">命令</a> ·
  <a href="#-配置">配置</a>
</p>

---

## ✨ 功能特性

| 特性 | 说明 |
|------|------|
| **双宝库类型** | 普通宝库（Trial Key）与不祥宝库（Ominous Trial Key） |
| **开启动画** | 缓动节奏的开箱动画，音效与视觉反馈齐全 |
| **原版掉落** | 权重池对齐 Java 版试炼密室 Wiki 数据 |
| **一键领取** | 结果界面集中展示，点击领取；关闭时自动发放 |
| **可配置** | 钥匙开关、点击冷却、消息文案均可自定义 |
| **热重载** | `/baoku reload` 重载配置，兼容 PlugMan |
| **Folia** | `folia-supported: true`，适配区域化调度环境 |

---

## 📦 安装

1. 准备 **Paper 1.21+ / API 26.2+**（或兼容的 Folia 服务端）
2. 将构建产物 `baokugui-v1.0.jar` 放入服务器 `plugins/` 目录
3. 重启服务器或热加载插件
4. 按需编辑 `plugins/BaoKuGUI/config.yml`

### 从源码构建

```bash
git clone https://github.com/<your-username>/BaoKuGUI.git
cd BaoKuGUI
mvn clean package
```

产物位于 `target/baokugui-v1.0.jar`。

---

## 🎮 命令与权限

### 命令

| 命令 | 说明 |
|------|------|
| `/baoku open` | 打开宝库选择 GUI |
| `/baoku reload` | 重载配置文件 |

### 权限

| 权限节点 | 默认 | 说明 |
|----------|------|------|
| `baoku.use` | `true` | 使用 `/baoku open` |
| `baoku.reload` | `op` | 使用 `/baoku reload` |

---

## ⚙️ 配置

```yaml
# 点击冷却时间 (毫秒)
click-cooldown-ms: 500

# 是否需要钥匙才能开启
require-key: true

# 消息配置
messages:
  no-trial-key: "§c你没有 Trial Key！"
  no-ominous-key: "§c你没有 Ominous Trial Key！"
  loot-claimed: "§6已领取宝库奖励！"
  loot-auto-delivered: "§6宝库奖励已自动发放至背包！"
  player-only: "§c只有玩家可以使用此命令！"
  usage: "§e用法: /baoku open | /baoku reload"
```

| 选项 | 默认值 | 说明 |
|------|--------|------|
| `click-cooldown-ms` | `500` | GUI 点击防抖间隔 |
| `require-key` | `true` | 是否消耗对应试炼钥匙 |
| `messages.*` | — | 提示文本（支持 `§` 颜色码） |

---

## 🏛️ 玩法流程

```text
/baoku open
    │
    ├─ 普通宝库 ── Trial Key ──► 开启动画 ──► 领取奖励
    │
    └─ 不祥宝库 ── Ominous Trial Key ──► 开启动画 ──► 领取奖励
```

- **普通宝库**：绿宝石、附魔装备、风弹、不祥之瓶等
- **不祥宝库**：更高级奖励，含重锤相关附魔书、附魔金苹果、钻石块等

关闭奖励界面时，未领取物品会自动发放到背包。

---

## 🛠️ 技术栈

- **语言**：Java 25
- **构建**：Maven（`maven-compiler-plugin` + `maven-shade-plugin`）
- **API**：Paper API `26.2+`
- **包名**：`top.morndream.baoKuGUI`

---

## 📄 许可证

本项目基于 [MIT License](LICENSE) 开源。

```
Copyright (c) 2026 Xin_Yu_Han / Morndream Server
```

---

## 👤 作者

**Morndream Server** · [morndream.top](https://morndream.top)

欢迎 Issue / Pull Request。若本插件对你有帮助，给个 Star 就很感激 ⭐
