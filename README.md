# ZimCut 1.0.0

**Видеоредактор для простого монтажа: видео, аудио, наложение и таймлайн.**
**A tiny video editor for simple cutting: video, audio, overlay and timeline.**

ZimCut © 2026 ZimSoft · MIT License · @Zimberkik · zimcutdev@gmail.com

[![Download](https://img.shields.io/github/v/release/Zimberkik/ZimCut?label=download&color=2ea44f)](https://github.com/Zimberkik/ZimCut/releases/latest) [![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE.txt)

**Скачать установщик:** [Releases → ZimCut-Setup-1.0.0-ffmpeg.exe](https://github.com/Zimberkik/ZimCut/releases/latest) (ffmpeg внутри, Java не нужна)

---

## 🇷🇺 Русский

### Что это

ZimCut — маленький, но серьёзный видеоредактор на Java. Три дорожки: видео, аудио и наложение.
Обрезка, разрез, переходы, эффекты (ВВОД/ВЫВОД, СКОРОСТЬ, ГРОМКОСТЬ, БЕЗ ЗВУКА, ОБРЕЗКА,
ПРОЗРАЧНОСТЬ, ЭПИК, ТЕКСТ), запись с микрофона, обложка, undo на 50 шагов, автосейв,
двухэтапный рендер с кэшем, прокси-превью в 720p, EN/RU.

### Установка

**Вариант 1 — установщик (ZimCut-Setup-1.0.0.exe)**

1. Запусти `ZimCut-Setup-1.0.0.exe`.
2. Укажи папку установки (по умолчанию `%LOCALAPPDATA%\Programs\ZimCut`, можно поменять).
3. Выбери ассоциации файлов:
   - **Без** — ничего не пишем в реестр;
   - **Только для меня** — ключи в `HKCU\Software\Classes` (без прав администратора);
   - **Для всех пользователей** — ключи в `HKLM\Software\Classes` (Windows спросит права администратора).
4. Поставь/сними галочки ярлыков (рабочий стол, меню Пуск) и жми **Установить**.

Удаление: «Параметры → Приложения» или `ZimCutUninstall.exe` в папке установки.

**Вариант 2 — архив (портативная, без установщика)**

1. Сначала **полностью распакуй** архив в папку на диске (ПКМ → «Извлечь всё»).
   Не запускай `ZimCut.exe` двойным кликом прямо из архива: Windows распакует
   во временную папку только сам exe, и приложение не найдёт `app\ZimCut.cfg`
   (ошибка «No such file or directory»).
2. Запусти `ZimCut.exe` из распакованной папки.
3. Ничего не пишется в реестр, ассоциации не ставятся, ярлыки не создаются.
   Удаление — просто удалить папку.

### Требования

- Windows 10/11 x64.
- **ffmpeg уже внутри** — в `app\ffmpeg\bin` лежат `ffmpeg.exe`, `ffprobe.exe` и dll
  (сборка BtbN, GPLv3, текст лицензии — `LICENSE-ffmpeg.txt`). Качать ничего не надо:
  ZimCut сам находит их рядом с собой при первом запуске и запоминает путь в
  `%APPDATA%\ZimCut\Config\ffmpeg-path.txt`. Интернет для работы не нужен.

### Где что лежит

| Что | Где |
|---|---|
| Проекты | `Видео\ZimCut\Projects` (`*.zim`) |
| Рендеры | `Видео\ZimCut\Renders` (`video N.mp4`) |
| Кадры превью (Ctrl+Shift+G) | `Видео\ZimCut\Previews` |
| Настройки, кэш, undo, бэкапы | `%APPDATA%\ZimCut` |

### Ассоциации

`.zim` → ZimCut Project, `.zimundo` → ZimCut Undo. Двойной клик открывает проект.
Учти: если у расширения уже есть выбор пользователя (UserChoice), Windows может
оставить его главным — тогда ассоциацию надо переопределить вручную.

### Сборка из исходников

Нужен JDK 21 (Windows x64).

1. Положи `ffmpeg.exe` и `ffprobe.exe` в `app\ffmpeg\bin` рядом с jar
   (в репозитории бинарников ffmpeg нет — GPLv3, см. `LICENSE-ffmpeg.txt`),
   либо укажи папку вручную при первом запуске приложения.
2. Запусти `build.bat` — получится `ZimCut.jar`.
3. Запуск: `java -jar ZimCut.jar`.

Весь код — один файл `ZimCut.java`, без сторонних библиотек (только JDK: Swing, Java Sound).
Установщик — `setup\Setup.cs` и `setup\Uninstall.cs` (сборка через `csc.exe` из .NET Framework).

### Лицензия

MIT. Пользуйся, меняй, раздавай — только сохраняй копирайт.
Полный текст — в `LICENSE.txt`.

---

## 🇬🇧 English

### What it is

ZimCut is a small but serious Java video editor. Three tracks: video, audio and overlay.
Trimming, cutting, transitions, effects (IN/OUT, SPEED, VOLUME, AUDIO OFF, CROP, OPACITY,
EPIC, TEXT), microphone recording, cover, 50-step undo, autosave, two-stage cached render,
720p proxy preview, EN/RU.

### Installation

**Option 1 — installer (ZimCut-Setup-1.0.0.exe)**

1. Run `ZimCut-Setup-1.0.0.exe`.
2. Pick the install folder (default `%LOCALAPPDATA%\Programs\ZimCut`, changeable).
3. Choose file associations:
   - **None** — nothing is written to the registry;
   - **Current user only** — keys in `HKCU\Software\Classes` (no admin rights);
   - **All users** — keys in `HKLM\Software\Classes` (Windows will ask for admin rights).
4. Toggle the shortcuts (desktop, Start menu) and press **Install**.

Uninstall: Settings → Apps, or `ZimCutUninstall.exe` in the install folder.

**Option 2 — archive (portable, no installer)**

1. **Extract the archive fully** into a folder on disk (right click → Extract All).
   Do not double-click `ZimCut.exe` inside the archive: Windows unpacks only the exe
   into a temp folder, and the app cannot find `app\ZimCut.cfg`
   ("No such file or directory").
2. Run `ZimCut.exe` from the extracted folder.
3. No registry writes, no associations, no shortcuts. Uninstall = delete the folder.

### Requirements

- Windows 10/11 x64.
- **ffmpeg is bundled** — `app\ffmpeg\bin` contains `ffmpeg.exe`, `ffprobe.exe` and the dlls
  (BtbN build, GPLv3, license text in `LICENSE-ffmpeg.txt`). Nothing to download:
  ZimCut finds them next to itself on first launch and remembers the path in
  `%APPDATA%\ZimCut\Config\ffmpeg-path.txt`. No internet needed.

### Where things live

| Item | Location |
|---|---|
| Projects | `Videos\ZimCut\Projects` (`*.zim`) |
| Renders | `Videos\ZimCut\Renders` (`video N.mp4`) |
| Preview frames (Ctrl+Shift+G) | `Videos\ZimCut\Previews` |
| Settings, cache, undo, backups | `%APPDATA%\ZimCut` |

### Associations

`.zim` → ZimCut Project, `.zimundo` → ZimCut Undo. Double-click opens a project.
Note: if the extension already has a per-user choice (UserChoice), Windows may keep it —
then set the association manually.

### Building from source

Requires JDK 21 (Windows x64).

1. Put `ffmpeg.exe` and `ffprobe.exe` into `app\ffmpeg\bin` next to the jar
   (no ffmpeg binaries are shipped in this repo — GPLv3, see `LICENSE-ffmpeg.txt`),
   or pick the folder manually on first launch.
2. Run `build.bat` — you get `ZimCut.jar`.
3. Run: `java -jar ZimCut.jar`.

All code lives in a single `ZimCut.java` file, no third-party libraries (JDK only: Swing, Java Sound).
The installer sources are in `setup\` (`Setup.cs`, `Uninstall.cs`, built with .NET Framework `csc.exe`).

### License

MIT. Use, modify, share — keep the copyright notice.
Full text in `LICENSE.txt`.
