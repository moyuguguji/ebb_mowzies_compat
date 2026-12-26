# Enhanced Boss Bars - Mowzie's Mobs Compat (`ebb_mowzies_compat`)

[中文](#中文简介) | [English](#english)

---

## 中文简介

适用于 **Minecraft 1.21.1 (NeoForge 21.1.267)** 的兼容性修复模组，用于修复 **[Enhanced Boss Bars](https://modrinth.com/mod/enhanced-boss-bars)**（[CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-boss-bars)）与 **[Mowzie's Mobs](https://modrinth.com/mod/mowzies-mobs)**（[CurseForge](https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs)）之间的 Boss 血条冲突，并兼容 **Jade**。

### 主要功能
- **修复重复 Boss 血条**：消除 Enhanced Boss Bars 与 Mowzie's Mobs 同时渲染导致的重复血条问题。
- **Jade 重叠兼容**：优化与 Jade 信息提示框重叠时的 Boss 血条显示布局。

### 依赖
- `Minecraft 1.21.1`
- `NeoForge >= 21.1.267`
- `Mowzie's Mobs`
- `Enhanced Boss Bars`
- `Jade`（可选兼容）

### 构建方式
```powershell
.\gradlew.bat build
```

> 本地编译前请将 `Jade-1.21.1-NeoForge-15.11.0.jar` 放入 `libs/` 目录。

### 许可证
MIT License

---

## English

A compatibility mod for **Minecraft 1.21.1 (NeoForge 21.1.267)** that fixes duplicate boss bars between **[Enhanced Boss Bars](https://modrinth.com/mod/enhanced-boss-bars)** ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/enhanced-boss-bars)) and **[Mowzie's Mobs](https://modrinth.com/mod/mowzies-mobs)** ([CurseForge](https://www.curseforge.com/minecraft/mc-mods/mowzies-mobs)), and adds **Jade** boss bar overlap compatibility.

### Key Features
- **Fix Duplicate Boss Bars**: Removes duplicate boss bar rendering between Enhanced Boss Bars and Mowzie's Mobs.
- **Jade Overlap Compatibility**: Resolves boss bar overlap issues with Jade tooltips.

### Dependencies
- `Minecraft 1.21.1`
- `NeoForge >= 21.1.267`
- `Mowzie's Mobs`
- `Enhanced Boss Bars`
- `Jade` (optional compat)

### Build & Run
```powershell
.\gradlew.bat build
```

> Place `Jade-1.21.1-NeoForge-15.11.0.jar` in `libs/` before building locally.

### License
MIT License
