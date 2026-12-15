# ZimCut 1.0.3 — гайд / guide

Полный гайд на русском и английском. Тот же текст есть внутри приложения — кнопка **i**.

---

# 🇷🇺 Русский

**ZimCut — краткий гайд.**
Миниатюрный редактор для простого монтажа: видео-дорожка, аудио-дорожка, дорожка наложения и таймлайн снизу.

## Окна

- Любое окно блокирует проект; в диалоге `Esc` — отмена, `Ctrl+S` — применить, `Ctrl+Z` — закрыть без сохранения.
- Пока идёт рендер, ничего не нажимается.
- Один проект — одно окно: если проект уже открыт в другом окне ZimCut, появится предупреждение. Разные проекты открываются параллельно.
- Один и тот же проект нельзя открыть дважды даже кнопкой «Открыть проект».
- Не переименовывай `.zim` вручную: история отмены и бэкапы привязаны к имени файла, открытый проект продолжает писать по старому пути (появляется дубль). Переименовывай только с закрытым проектом.
- Если файл проекта пропал с диска, под именем проекта появляется «Отсутствуют файлы!», а кнопка «Рендер» краснеет.

## Блоки

- ПКМ выделяет блок, не двигая плейхед; клик колесом двигает плейхед (во время плея — seek), но не за последний блок.
- Зажми блок на 0.5 с — переносишь в любой промежуток; тем же удержанием фото и видео ходят между видеодорожкой и наложением.
- Что не влезает — рядом с курсором красный знак «нельзя», ничего не добавляется, без окон.
- Эффекты едут вместе с блоком: скорость, ВВОД/ВЫВОД, громкость, без звука, обрезка. Особые для наложения (прозрачность, размер, поворот, на весь кадр) возвращаются вместе с ним.
- Обрезка — за края, только у выделенного блока; слева без дырок; минимум 0.1 с.
- На видеодорожке `Q / X / R / U` работают по блоку под плейхедом; аудио и наложение сначала выдели.
- Рез или удаление во время плея — короткая пауза и дальше.

## Импорт

- Бросай файлы на дорожку: видео и фото — на видео или наложение, аудио — только на аудио. Крестик у курсора — сюда нельзя.
- Зелёная палка между блоками — точка вставки, зелёный фантом в конце — что добавится.
- Наложение: блок встаёт ровно туда, куда бросил; место занято или не влезает — ничего не добавляется.

## Между дорожками

- Цель меняется, как только курсор пересёк длинную кнопку между дорожками.
- На наложение: полный фантом появляется, только если блок влезает между блоками наложения и не выходит за видеодорожку. Нет места — рядом с курсором красный запрет, отпустил — блок остался на месте.
- На видео: как при импорте (палка / фантом). Длина, обрезка и скорость сохраняются; размер, поворот, прозрачность наложения и текст — нет.

## Переходы

- Наведи на стык — появится «add», клик добавляет; «del» на стыке убирает переход. Стыки у выделенного блока скрыты.
- Фото — любой длины от 0.1 с, звука нет: ВВОД/ВЫВОД и СКОРОСТЬ работают, ГРОМКОСТЬ — нет.

## Текст

- ТЕКСТ (`T`) + клик по наложению — блок на 1 с; двойной клик — ввод, `Ctrl+S` фиксирует текст.
- Выделенный текст правится на превью: зелёная точка — размер, красная — поворот (прилипает к 0°), за середину — перенос.
- Текст остаётся в кадре, не налезает на другой текст и прилипает к краям блоков, к концу аудио и к другим текстам.
- Прозрачность работает и для текста, а между дорожками текстовые блоки не переносятся.

## Медиа на наложении

- Зелёная точка — размер, красная — поворот, за середину — перенос. `Ctrl+F` растягивает на весь кадр (залочен до `Ctrl+Z`; `Ctrl+S` выходит).
- ОБРЕЗКА режет само фото/видео: углы — с пропорциями, стороны — свободно. Нужны плейхед на блоке и последний клик по нему.
- ПРОЗРАЧНОСТЬ 0–100 % для фото, видео и текста; пометки на блоках — скорость, ВВОД/ВЫВОД, громкость и весь кадр.
- За концом проекта ничего не живёт: если видеодорожка стала короче, блоки наложения за концом удаляются в том же шаге — `Ctrl+Z` вернёт их.
- Два живых видео 720p в 30 fps — тяжело: на слабой машине превью подтормаживает, на экспорт это не влияет.

## Эффекты

- **ВВОД / ВЫВОД** — везде (внутри — звук и видео; на фото и тексте звуковые ползунки серые).
- **СКОРОСТЬ** — только видео и аудио.
- **ГРОМКОСТЬ / БЕЗ ЗВУКА** — где есть звук (`U` берёт блок под курсором, выделение не важно; кнопка — по выделению).
- **ОБРЕЗКА** — всё, кроме аудио и текста.
- **ПРОЗРАЧНОСТЬ** — только наложение.
- Блоки 20+ мин: ВВОД/ВЫВОД отрезает 5-секундный кусок вместо перерендера всего блока.
- `Ctrl+S` в окне эффекта = Применить; «Применение…» можно отменить.
- Полоска на «Применение…» и «Пре-рендер…» настоящая — заполняется по реальной работе, рядом проценты.
- Эффекты только по звуку (громкость, звуковые фейды) применяются без перекодирования видео — секунды даже на длинных блоках.

## Аудио

- Аудио идёт только на аудио-дорожку (раскрой «Аудио-дорожка ▲»); `U` выключает звук видео-блока.
- Одна видимая аудиодорожка держит два набора блоков: `№1 / №2` или клавиши `1` и `2`. Набор 1 клеит блоки стык в стык, набор 2 — свободный: блоки лежат где угодно, промежутки разрешены.
- Оба набора звучат одновременно. Открытая дорожка сохраняется в проекте. Во время записи переключать нельзя.
- Микрофон: на наборе 1 дубль встаёт в конец дорожки, на наборе 2 — с плейхеда, на любое свободное место до конца проекта.

## Таймлайн

- Клик по линейке — перескок, `Ctrl + колесо` — зум; засечка справа — конец проекта.
- Метки времени внутри блока при мелком масштабе прореживаются: на длинном блоке подписи не наезжают друг на друга.

## Проект

- `Ctrl+S` сохраняет, дальше автосейв каждые 10 с; закрытие окна тоже сохраняет. Undo живёт рядом с проектом и переживает переоткрытие.
- Один проект на имя: занятое имя — красная надпись и погасший OK. Пустой проект не сохраняется.
- Новый проект сначала сохраняет текущий; в его окне `Ctrl+S` — сохранить и создать, `Ctrl+Z` — создать без сохранения, `Esc` — отмена.

## Горячие клавиши

| Клавиши | Действие |
|---|---|
| `Ctrl+N` | новый проект |
| `Ctrl+O` | открыть |
| `Ctrl+S` | сохранить (во время записи с микрофона: стоп, дубль в проект, сохранить) |
| `Ctrl+I` | импорт |
| `Ctrl+C / Ctrl+V` | копировать/вставить блок |
| `Ctrl+E` | экспорт |
| `Ctrl+F` | блок наложения на весь кадр |
| `Ctrl+Shift+C` | обложка из превью |
| `Ctrl+Shift+G` | видимый кадр в JPG |
| `Ctrl+Shift+P` | прокси включить |
| `Ctrl+Shift+O` | прокси выключить |
| `1 / 2` (или `Ctrl+1 / Ctrl+2`) | аудио-набор 1 / 2 |
| `3` | запись с микрофона вкл / выкл |
| `Space` | плей / пауза |
| `E` | ЭПИК |
| `T` | текст |
| `C` | обрезка |
| `S / O / V` | скорость / прозрачность / громкость (панель эффектов открыта) |
| `Ctrl+Z / Ctrl+Y` | отменить / вернуть |
| `Ctrl+A` | выделить всё для удаления (`Del` или `Ctrl+Y`) |
| `Ctrl+D` / `Esc` | снять выделение |
| `F11` / `Esc` | режим окна / выйти |

## Превью и прокси

- Превью 720p. «Идёт рендер превью…» — кадр в пути; «На этой позиции нет видео» — плейхед не на видеоблоке.
- Тяжёлые сцены встают на последний кадр; свернуть окно — стоп; плей ждёт загрузки проекта и звука.
- Приложение не занимает больше (физические ядра − 2).
- Прокси (↻ под «i») — лёгкие копии видео-блоков только для превью; экспорт всегда из оригиналов. После рендера собираются сами.
- Цвета стрелки: зелёная — включён и всё собрано; оранжевая — включён, но прокси устарели; красная — выключен; серая — видео-блоков нет.
- `Ctrl+Shift+P / Ctrl+Shift+O` переключают прокси даже посреди плея.

## Экспорт

- Формат, кодек, FPS, разрешение, качество и битрейт идут в файл; «Оригинал» берёт значения исходника.
- Два этапа: «Часть 1: 3/26» — блоки по очереди, «Часть 2: 45%» — финальный проход с наложениями и звуком. Неизменённые блоки берутся из кэша.
- Блок, который рендерится дольше минуты, показывает свой процент («Часть 1: 3/26 — 47%»); на следующем блоке счёт начинается заново.
- Аудио длиннее видео — чёрные кадры, звук не режется. Пока идёт рендер, можно работать.
- После успешного рендера «Render» гаснет — открой окно заново. Файлы — `video 1`, `video 2`…; «Открыть папку» выделяет последний.
- Обложка: `Ctrl+Shift+C` берёт кадр либо выбери фото в окне экспорта.

## Микрофон

- «Микрофон» (левый клик) или клавиша `3` включают и выключают запись; правый клик — выбор устройства (USB тоже). При записи ничего не обрабатывается.
- Зелёный фантом растёт от старта и сам встаёт об блок или об конец проекта.
- Стоп, `Ctrl+S` или `3` оставляют дубль аудио-блоком; `Esc` или `Ctrl+Z` отменяют.

## Репорт багов

Нашёл баг? Пиши на **zimcutdev@gmail.com** (или кнопка «Сообщить о баге» в гайде).

---

# 🇬🇧 English

**ZimCut — quick guide.**
A tiny editor for simple cutting: a video track, an audio track, an overlay track and the timeline at the bottom.

## Windows

- Any open window blocks the project; in a dialog `Esc` — cancel, `Ctrl+S` — apply, `Ctrl+Z` — close without saving.
- While a render runs nothing can be clicked.
- One project — one window: a project already open in another ZimCut window shows a warning. Different projects open in parallel just fine.
- The same project cannot be opened twice even with the Open project button.
- Do not rename `.zim` files by hand: the undo history and safety backups are tied to the file name, and an open project keeps saving to the old path. Rename only with the project closed.
- If a project file is gone from disk, a grey «Missing files!» line appears and the Render button turns red.

## Blocks

- Right click selects a block without moving the playhead; the wheel click only moves the playhead, never past the last block.
- Hold a block for 0.5 s to drag it into any gap — the same hold moves photos and videos between the video track and the overlay track.
- If something does not fit, a red «no» sign appears next to the cursor and nothing is added — no dialogs.
- Effects travel with the block: speed, IN/OUT, volume, audio off, crop. Overlay-only ones (opacity, size, rotation, full frame) come back with it.
- Trim by the edges, only the selected block; the left edge leaves no hole; the minimum is 0.1 s.
- On the video track `Q / X / R / U` work on the block under the playhead; audio and overlay blocks must be selected first.
- Cutting or deleting while playing pauses for a moment and carries on.

## Import

- Drop files onto a track: video and photos — video or overlay, audio — the audio track only. A cross cursor means not allowed.
- A green stick between blocks is the insert point, a green phantom at the end shows what gets added.
- Overlay: the block lands exactly where you dropped it; the spot is taken or the block doesn't fit — nothing is added.

## Between tracks

- The target switches as soon as the cursor crosses the long button between the tracks.
- To overlay: the full phantom appears only if the block fits between the overlay blocks and stays inside the video track. No room — a red sign follows the cursor, and releasing leaves the block where it was.
- To video: like an import (stick / phantom). Length, crop and speed survive; overlay size, rotation, opacity and text don't.

## Transitions

- Hover a seam — «add» appears, click it; «del» on a seam removes the transition. Seams next to the selected block hide.
- Photos take any length from 0.1 s and have no sound: IN/OUT and SPEED work, VOLUME does not.

## Text

- TEXT (`T`) + click the overlay track makes a 1 s block; double click it to type, `Ctrl+S` fixes the text.
- A selected text is edited on the preview: green dot — size, red dot — rotation (snaps to 0°), the middle — move.
- Text stays inside the frame, cannot overlap another text and snaps to block edges, to the audio end and to other texts.
- Opacity works for text too, and text blocks never move between tracks.

## Overlay media

- Green dot — size, red dot — rotation, the middle — move. `Ctrl+F` fits the whole frame (locked until `Ctrl+Z`; `Ctrl+S` leaves).
- CROP cuts the photo/video itself: corners keep proportions, sides are free. Needs the playhead on the block and the last click on it.
- OPACITY is 0–100 % for photos, videos and text; badges on blocks show speed, IN/OUT, volume and full frame.
- Nothing lives past the project end: once the video track gets shorter, overlay blocks beyond the end are removed in the same step — `Ctrl+Z` brings them back.
- Two live 720p videos at 30 fps are heavy: the preview may stutter on a weak machine, the export is unaffected.

## Effects

- **IN / OUT** — everywhere (inside: sound and video halves; on photos and text the sound sliders are greyed).
- **SPEED** — video and audio only.
- **VOLUME / AUDIO OFF** — where there is sound (`U` takes the hovered block, selection ignored; the button goes by selection).
- **CROP** — everything but audio and text.
- **OPACITY** — overlay only.
- Blocks of 20+ min: IN/OUT splits off a 5 s piece instead of re-rendering the whole block.
- `Ctrl+S` in an effect window = Apply; «Applying…» can be cancelled.
- The bar on «Applying…» and «Pre-render…» is real — it fills from the actual work, with percentages next to it.
- Sound-only effects (volume, audio fades) are applied without re-encoding the video — seconds even on long blocks.

## Audio

- Audio goes only to the audio track (open it with «Audio track ▲»); `U` mutes a video block.
- One visible audio track holds two sets of blocks: `№1 / №2` or keys `1` and `2`. Set 1 glues blocks end to end, set 2 is free: blocks lie anywhere, gaps are fine.
- Both sets sound at once. The open track is saved with the project. Not switching while recording.
- Microphone: on set 1 the take lands at the end of the track, on set 2 it starts from the playhead.

## Timeline

- Click the ruler to jump, `Ctrl + wheel` zooms; the right tick is the end of the project.
- Time marks inside a block thin out at a small zoom: on a long block the labels never overlap.

## Project

- `Ctrl+S` saves, then the project autosaves every 10 s; closing the window saves it too. Undo lives next to the project and survives reopening.
- One project per name: a taken name shows a red warning and OK goes off. An empty project can't be saved.
- New project saves the current one first; in that window `Ctrl+S` — save and create, `Ctrl+Z` — create without saving, `Esc` — cancel.

## Shortcuts

| Keys | Action |
|---|---|
| `Ctrl+N` | new project |
| `Ctrl+O` | open |
| `Ctrl+S` | save (during recording: stop, keep the take, save) |
| `Ctrl+I` | import |
| `Ctrl+C / Ctrl+V` | copy / paste a block |
| `Ctrl+E` | export |
| `Ctrl+F` | overlay block to full frame |
| `Ctrl+Shift+C` | cover from the preview |
| `Ctrl+Shift+G` | the visible frame as JPG |
| `Ctrl+Shift+P` | proxies on |
| `Ctrl+Shift+O` | proxies off |
| `1 / 2` (or `Ctrl+1 / Ctrl+2`) | audio set 1 / 2 |
| `3` | microphone recording on / off |
| `Space` | play / pause |
| `E` | Epic |
| `T` | text |
| `C` | crop |
| `S / O / V` | speed / opacity / volume (effects panel open) |
| `Ctrl+Z / Ctrl+Y` | undo / redo |
| `Ctrl+A` | select all for deletion (`Del` or `Ctrl+Y`) |
| `Ctrl+D` / `Esc` | drop the selection |
| `F11` / `Esc` | window mode / leave it |

## Preview & proxy

- Preview is 720p. «Rendering preview…» — the frame is on its way; «No video at this position» — the playhead isn't on a video block.
- Heavy scenes freeze on the last frame; minimizing stops playback; play waits until the project and its sound are loaded.
- The app never takes more than your physical cores − 2.
- Proxy (↻ under «i») — light copies of the video blocks for the preview only; export always comes from the originals. Built automatically after a render.
- Arrow colours: green — on and everything is built; orange — on, but proxies are stale; red — off; grey — no video blocks yet.
- `Ctrl+Shift+P / Ctrl+Shift+O` switch it on and off even in the middle of playback.

## Export

- Format, codec, FPS, resolution, quality and bitrate go into the file; «Original» keeps the source values.
- Two stages: «Part 1: 3/26» renders block by block, «Part 2: 45%» is the final pass with overlays and sound. Unchanged blocks come from the cache.
- A block that renders longer than a minute shows its own percentage («Part 1: 3/26 — 47%»); the next block starts counting from scratch.
- Audio longer than video — black padding, the sound is never cut. You can keep working while it renders.
- After a successful render «Render» goes off — reopen the window for another one. Files are `video 1`, `video 2`…; «Open folder» selects the last one.
- Cover: `Ctrl+Shift+C` takes the frame, or pick a photo in the export window.

## Microphone

- «Mic» (left click) or key `3` starts and stops recording; right click picks the device (USB mics too). Nothing is processed while recording.
- A green phantom grows from the start and stops by itself at the next block or the project end.
- Stop, `Ctrl+S` or key `3` keeps the take as an audio block; `Esc` or `Ctrl+Z` cancels.

## Bug reports

Found a bug? Write to **zimcutdev@gmail.com** (or the «Report a bug» button in the in-app guide).

---

ZimCut © 2026 ZimSoft · MIT License · @Zimberkik
