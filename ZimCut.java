import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.MouseInputAdapter;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleConsumer;

public class ZimCut extends JFrame {

    private static final Color WELCOME_CARD = new Color(0x47, 0x4B, 0x53);
    private static final Color G_TOP = new Color(0x3C, 0x40, 0x48);
    private static final Color G_BOTTOM = new Color(0x2B, 0x2D, 0x32);
    private static final Color D_CENTER = new Color(0x45, 0x49, 0x53);
    private static final Color D_EDGE = new Color(0x2A, 0x2C, 0x31);

    private static final Color PANEL = new Color(0x3A, 0x3D, 0x44);
    private static final Color PANEL_HOVER = new Color(0x4C, 0x50, 0x5A);
    private static final Color HOVER = new Color(0x4A, 0x4F, 0x59);
    private static final Color LINE = new Color(0x8E, 0x93, 0x9C);
    private static final Color TEXT = new Color(0xED, 0xEF, 0xF2);
    private static final Color MUTED = new Color(0xB3, 0xB9, 0xC3);
    private static final Color PROXY_IDLE = new Color(0x6E, 0x73, 0x7C);
    private static final Color TITLE = new Color(0xC9, 0xA3, 0xE8);

    private static final Color GREEN = new Color(0x9B, 0xD7, 0x9A);
    private static final Color GREEN_DARK = new Color(0x6F, 0xA8, 0x6E);
    private static final Color BLUE = new Color(0x7F, 0xB8, 0xE0);
    private static final Color GRAY_BTN = new Color(0x42, 0x46, 0x4E);
    private static final Color WHITE = new Color(0xFF, 0xFF, 0xFF);

    private static final Color CYAN = new Color(0x3E, 0x8C, 0x86);
    private static final Color ORANGE = new Color(0xC9, 0x80, 0x3A);
    private static final Color ICON_BLUE = new Color(0x3E, 0x8F, 0xD0);
    private static final Color RED = new Color(0xE0, 0x5B, 0x4A);

    private static final Color VIDEO_CLIP = new Color(0x4E, 0x6E, 0x8E);
    private static final Color AUDIO_CLIP = new Color(0x8A, 0x64, 0x38);
    private static final Color EPIC_CLIP = new Color(0xCC, 0xA9, 0xBD);
    private static final Color EPIC_CLIP_OFF = new Color(0x5C, 0x52, 0x70);
    private static final Color OVERLAY_CLIP = new Color(0xA8, 0x5C, 0x9E);
    private static final Color IMAGE_CLIP = new Color(0x35, 0x7E, 0x72);
    private static final Color VIDEO_OVERLAY_CLIP = new Color(0x3E, 0x6C, 0xB5);
    private static final Color TEXT_CLIP = new Color(0x8A, 0x5C, 0x82);
    // аудиодорожка 2 — чуть другой оттенок ярлыка, чтобы было видно, какая открыта
    private static final Color BANK2_BG = new Color(0x42, 0x4E, 0x5A);
    private static final Color BANK2_FG = new Color(0xA9, 0xCF, 0xE8);
    private static final String BUG_MAIL = "zimcutdev@gmail.com";
    private static final Color CLIP_OFF = new Color(0x55, 0x59, 0x62);
    private static final Color CLIP_BORDER = new Color(0xE6, 0xEA, 0xF0);

    // ==================== ПАПКИ ПРИЛОЖЕНИЯ ====================
    // Две корневые папки, всё остальное — внутри них:
    //   %APPDATA%\ZimCut  — системное: проекты, кэш, настройки
    //   Videos\ZimCut     — только готовые видео
    private static final String OUT_DIR =
            new File(System.getProperty("user.home"), "Videos" + File.separator + "ZimCut")
                    .getAbsolutePath();

    private static String appDataRoot() {
        String a = System.getenv("APPDATA");
        if (a == null || a.trim().isEmpty()) {
            a = System.getProperty("user.home") + File.separator + "AppData"
                    + File.separator + "Roaming";
        }
        return new File(a, "ZimCut").getAbsolutePath();
    }

    private static final String APP_DIR = appDataRoot();
    // внутри Videos\ZimCut — две понятные папки: проекты и готовые видео
    private static final String DIR_PROJECTS = new File(OUT_DIR, "Projects").getAbsolutePath();
    private static final String DIR_RENDERS = new File(OUT_DIR, "Renders").getAbsolutePath();
    // кадры превью рендера (Ctrl+Shift+G) — рядом с проектами и готовыми видео
    private static final String DIR_PREVIEWS = new File(OUT_DIR, "Previews").getAbsolutePath();
    private static final String DIR_CACHE = new File(APP_DIR, "Cache").getAbsolutePath();
    private static final String DIR_EFFECTS = new File(DIR_CACHE, "Effects").getAbsolutePath();
    private static final String DIR_TEXT = new File(DIR_CACHE, "Text").getAbsolutePath();
    private static final String DIR_COVERS = new File(DIR_CACHE, "Covers").getAbsolutePath();
    private static final String DIR_PARTS = new File(DIR_CACHE, "Parts").getAbsolutePath();
    private static final String DIR_FINAL = new File(DIR_CACHE, "Final").getAbsolutePath();
    private static final String DIR_AUDIO = new File(DIR_CACHE, "Audio").getAbsolutePath();
    private static final String DIR_UNDO = new File(DIR_CACHE, "Undo").getAbsolutePath();
    private static final String DIR_PROXY = new File(DIR_CACHE, "Proxy").getAbsolutePath();
    private static final String DIR_MIC = new File(DIR_CACHE, "Mic").getAbsolutePath();
    private static final String DIR_LOCKS = new File(DIR_CACHE, "Locks").getAbsolutePath();
    private static final String DIR_CONFIG = new File(APP_DIR, "Config").getAbsolutePath();
    private static final String DIR_BACKUPS = new File(APP_DIR, "Backups").getAbsolutePath();
    private static final double MIN_CLIP = 0.1;
    private static final double TRANSITION = 0.5;
    private static final double SNAP_GAP = 0.3;

    private JPanel rootPanel;
    // стартовый экран (проект не открыт): превью и «Инструменты» прячем
    private JPanel topBoxRef;
    private JPanel previewColRef;
    private JPanel welcomeCardRef;    // карточка заставки в верхней полосе
    private JPanel infoCornerRef;     // кнопка «i» в левом верхнем углу заставки
    private JPanel tracksRowRef;      // ряд дорожек (на старте скрыт)
    private JPanel timelineRowRef;    // ряд таймлайна (на старте скрыт)
    private JPanel effectsColRef;
    private JPanel actionsColRef;
    private JPanel instrumentsPanel;
    private GridBagConstraints gbTopBox;
    // рамки колонок и верхней полосы: на старте линии разделов убираем
    private javax.swing.border.Border effectsColBorder, actionsColBorder, topBoxBorder;
    private Component glueLeft, glueRight;
    private JPanel effectsSub;
    private boolean effectsOpen = false;   // панель «ЭФФЕКТЫ» раскрыта
    private boolean filesOpen = false;     // панель «ФАЙЛ» раскрыта
    private JLabel projectLabel;           // имя проекта рядом с «Превью»
    private JLabel missingLabel;           // «Отсутствуют файлы!» под именем проекта
    private JPanel actionsSub;
    private JDialog inOutDialog;
    private JDialog speedDialog;
    private JDialog volumeDialog;
    private JButton opacityBtn;
    private JDialog exportDialog;
    private JDialog busyDialog;
    private JLabel busyLabel;
    private JProgressBar busyProgress;   // честная полоска «Применение…» / «Пре-рендер…»
    private JLabel busyPct;              // проценты рядом с полоской
    private JDialog infoDialog;

    private Dropdown formatDd, codecDd, fpsDd, resDd, qualityDd, audioDd;
    private File coverFile = null;
    private JButton exportCoverBtn;
    private JLabel exportCoverLbl;
    private CoverThumb coverThumb;
    private JButton exportOkBtn, exportCancelBtn, exportOpenBtn;
    private File lastRenderFile = null;
    private boolean exportShowing = false;   // окно экспорта открыто — проект заблокирован
    private JProgressBar exportProgress;
    private JLabel exportStatus;
    private boolean rendering = false;
    private volatile boolean renderCanceled = false;
    // ЖЁСТКИЙ ПОТОЛОК: приложение не занимает больше (физические ядра − 2).
    // Системе остаются 2 честных ядра, поэтому ПК не умирает во время рендера.
    private static final int PHYS_CORES = detectPhysicalCores();
    private static final int WORK_CORES = Math.max(1, PHYS_CORES - 2);

    private static final int MAX_CORES;
    private static final int SMT_RATIO;

    static {
        int logical = Math.max(1, Runtime.getRuntime().availableProcessors());
        // SMT: одно физическое ядро = 2 логических потока (округляем вверх, чтобы не занизить)
        SMT_RATIO = Math.max(1, (logical + PHYS_CORES - 1) / PHYS_CORES);
        MAX_CORES = Math.max(1, Math.min(logical, WORK_CORES * SMT_RATIO));
        // общий пул JVM (parallel streams, ForkJoin) — иначе Java сама расползается по всем ядрам
        String key = "java.util.concurrent.ForkJoinPool.common.parallelism";
        if (System.getProperty(key) == null) System.setProperty(key, String.valueOf(MAX_CORES));
    }

    private static final int MAX_THREADS = MAX_CORES;

    // экспорт идёт в тех же рамках, что и всё остальное: не больше (физические ядра − 2)
    private static final int EXPORT_THREADS = MAX_CORES;

    // физические ядра без SMT: wmic → запасной вариант (логические / 2)
    private static int detectPhysicalCores() {
        int logical = Math.max(1, Runtime.getRuntime().availableProcessors());
        try {
            Process p = new ProcessBuilder("wmic", "cpu", "get", "NumberOfCores", "/value")
                    .redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            p.waitFor();
            int sum = 0;
            for (String line : out.split("\\R")) {
                int eq = line.indexOf('=');
                if (eq > 0 && "NumberOfCores".equalsIgnoreCase(line.substring(0, eq).trim())) {
                    try {
                        sum += Integer.parseInt(line.substring(eq + 1).trim());
                    } catch (Exception ignored) {
                    }
                }
            }
            if (sum > 0) return sum;
        } catch (Exception ignored) {
        }
        return Math.max(1, logical / 2);
    }

    // уже запущены с ограничением ядер?
    private static boolean coresLimited() {
        for (String a : java.lang.management.ManagementFactory.getRuntimeMXBean().getInputArguments()) {
            if (a.startsWith("-XX:ActiveProcessorCount")) return true;
        }
        return false;
    }

    // вставляет -threads перед выходным файлом, если его ещё нет
    private static List<String> withThreadLimit(List<String> cmd) {
        if (cmd == null || cmd.size() < 2) return cmd;
        if (cmd.contains("-threads")) return cmd;
        List<String> out = new ArrayList<>(cmd);
        out.add(out.size() - 1, "-threads");
        out.add(out.size() - 1, String.valueOf(MAX_CORES));
        return out;
    }
    private volatile int renderSession = 0;   // сессия рендера: старые потоки не трогают UI
    private volatile int partsFromCache = 0;  // сколько частей взяли готовыми из кэша
    private volatile int partsFromProxy = 0;  // сколько частей собрали из прокси
    private volatile Process renderProc = null;

    private final List<Clip> videoClips = new ArrayList<>();
    private final List<Clip> audioClips = new ArrayList<>();
    // аудиодорожка 1/2: место на экране одно, а наборов блоков два —
    // активный лежит в audioClips, второй (скрытый) — здесь
    private final List<Clip> audioBankOther = new ArrayList<>();
    private int audioBank = 1;            // какая дорожка сейчас открыта: 1 или 2
    private JButton audioBankBtn;         // кнопка-переключатель на ярлыке дорожки

    // ---------- микрофон ----------
    private volatile boolean micRecording = false;
    private volatile double micLen = 0;      // сколько уже записано, сек
    private double micStart = 0;             // где на аудиодорожке растёт запись
    private double micLimit = -1;            // конец проекта на момент старта (-1 = без лимита)
    private long micStartMs = 0;
    private double micGhostEnd = 0;   // отменённая запись: палочка висит в пустоте (только вид, не длина проекта)
    private javax.sound.sampled.TargetDataLine micLine;
    private ByteArrayOutputStream micBuf;
    private javax.sound.sampled.AudioFormat micFormat;
    private Timer micTimer;
    private ToolButton micBtn;
    private javax.sound.sampled.Mixer.Info micMixer;   // выбранное устройство записи
    private boolean micDeviceLoaded = false;
    private JDialog micDialog;
    private JPanel micDevPanel;
    private JPanel guideIdea;
    private JEditorPane guideTop;
    private JEditorPane guideBottom;
    private JPanel guideMicBox;
    private JScrollPane guideScroll;
    private JLabel micStatusLabel;
    private final Set<Clip> selection = new HashSet<>();
    private Clip selectedClip = null;

    // Ctrl+C / Ctrl+V: один скопированный блок живёт в памяти проекта и в .zim
    private Clip cbClip = null;
    private TextClip cbText = null;
    // живые источники копии: правки оригинала сразу видны в копированном
    private Clip cbSrcClip = null;
    private TextClip cbSrcText = null;


    private double playheadVideo = 0;
    private double playheadAudio = 0;
    private int activeTrack = 0;
    private boolean playing = false;
    private double playTime = 0;
    private double zoom = 1.0;

    private JLabel videoTrackLabel;
    private JLabel audioTrackLabel;
    private double dropPrevLen = 5.0;      // длина файла, который сейчас тащат
    private String dropPrevPath = "";
    private File dropPrevFile;             // сам файл (для проверки дорожки)
    private boolean dropLenKnown;          // длина файла уже известна
    private final Map<String, Double> DUR_CACHE = new HashMap<>();   // кэш длительностей для дропа
    private final Map<String, Integer> rotCache = new HashMap<>();    // поворот кадра (rotate=90 у телефонных видео)
    private int dropPrevX = -1;            // где сейчас курсор при перетаскивании
    private JComponent dropPrevStrip;
    private int dropPrevKind = -1;
    private TrackStrip videoStrip;
    private TrackStrip audioStrip;
    private TimelineBar timelineBar;
    private JLabel timelineLabel;
    private ToolButton playBtn;
    private JLabel speedValueLabel;
    private PreviewArea previewArea;
    private JPanel previewHead;   // подписи над превью (в вертикали подтягиваем ближе)
    private PreviewStream stream;
    private OverlayVideoStream ovStream;
    private MarqueeLayer marquee;

    private JPanel audioRow;
    private JButton audioToggle;
    private boolean audioCollapsed = true;

    private JPanel overlayRow;
    private JButton overlayToggle;
    private boolean overlayCollapsed = true;

    private OverlayStrip overlayStrip;
    private final List<TextClip> overlayClips = new ArrayList<>();
    private boolean textAddMode = false;
    private JDialog textDialog;
    private TextClip textTarget;   // блок, который сейчас редактируется в окне текста
    private JTextArea textArea;
    private JButton textBtn;
    private JButton cropBtn;
    private boolean cropMode = false;
    private Clip cropOrigClip;
    private TextClip cropOrigText;
    private double cropOrigX, cropOrigY, cropOrigW = 1, cropOrigH = 1;
    private boolean cropUndoPushed = false;
    private int cropFocus = 0;   // 0 — дорожка видео, 1 — дорожка наложения
    private int lastSelTrack = -1;  // 0 — видео, 1 — аудио, 2 — наложение: что выделили ПОСЛЕДНИМ
    private TextClip fullscreenLock;
    private TextClip inOutTextTarget = null;

    private KnobSlider sAudioIn, sAudioOut, sVideoIn, sVideoOut, sVolume, sSpeed;

    private String ffmpegDir = null;
    private volatile String lastProbeError = "";

    private volatile Image previewFrame = null;
    // последний ЖИВОЙ кадр: в сложных сценах показываем его (фриз), а не чёрный экран
    private volatile Image lastGoodFrame = null;
    // кадр уже собран под формат проекта (кроп блока и поля внутри картинки),
    // а не сырой кадр источника — превью рисует его как есть, без повторного кропа
    private volatile boolean previewFrameCanvas = false;
    private volatile boolean lastGoodFrameCanvas = false;

    // формат проекта: горизонтальный 16:9 или вертикальный 9:16;
    // у вертикального два режима: заливка (кадр по центру, пустое место — размытый фон)
    // и обрезка (кадр режется по центру под 9:16 и встаёт на весь экран)
    private boolean verticalProject = false;
    private boolean verticalCrop = false;
    private boolean projectOpen = false;      // проект открыт (иначе — стартовый экран «Ctrl+N»)
    private JPanel tracksCards;               // CardLayout зоны дорожек: подсказка / сами дорожки
    private CardLayout tracksCardsLayout;
    private volatile boolean frameFresh = false;   // кадр принадлежит текущему проекту/позиции
    private volatile double frameTarget = -1;
    private volatile boolean frameBusy = false;
    private volatile Process liveStill = null;   // кадр на паузе (его можно прервать новым скрабом)
    private volatile long frameUrgentUntil = 0;  // тянут плейхед в паузе — троттлинг не мешает
    private long lastFrameRequest = 0;

    private long saveMarkUntil = 0;
    private boolean saveMarkOrange = false;
    // номер вспышки галочки: быстрый второй хоткей её перебивает, а не гасит раньше времени
    private int saveMarkGen = 0;
    // ---------- перенос блоков видео <-> наложение ----------
    private Timer movePoll = null;          // опрос курсора во время переноса
    private Clip mvClip = null;             // видео-блок в переносе
    private TextClip mvText = null;         // блок наложения в переносе
    private boolean mvOverOverlay = false;  // курсор над наложением
    private boolean mvOverVideo = false;    // курсор над видеодорожкой
    private File currentProjectFile = null;
    private File projectLockFile = null;   // .lock этого окна (один проект — одно окно)
    private Timer autoSaveTimer;

    private final Map<String, File> wavCache = new HashMap<>();
    private final Set<String> wavPending = new HashSet<>();
    // проект ещё грузится (чтение .zim, превью, звук) — плей в это время запрещён
    private volatile boolean projectLoading = false;
    private volatile long projectLoadedAt = 0;   // когда закончилась загрузка проекта
    private volatile boolean initialFramePending = false;   // первый кадр после открытия ещё не показан
    // общая заморозка масштаба таймлайна: пока тянешь край блока, дорожки не пересчитывают масштаб
    private Double frozenViewTotal = null;    // глобальная блокировка кнопок на время загрузки (подсветка при наведении остаётся)
    private static volatile boolean UI_LOCKED = false;
    private final Map<Clip, javax.sound.sampled.Clip> readyAudio = new HashMap<>();
    private final Set<Clip> audioOpening = new HashSet<>();
    private final Map<Clip, javax.sound.sampled.Clip> playingAudio = new HashMap<>();

    private Timer playTimer;
    private long lastTickNanos = 0;

    private final Deque<Snapshot> undoStack = new ArrayDeque<>();
    private final Deque<Snapshot> redoStack = new ArrayDeque<>();

    private int winStage = 0;
    private Rectangle savedBounds;

    static class Clip {
        String name;

        File file;
        double start;
        double end;
        double headGap;
        // аудиодорожка №2 живёт свободно, как наложения: блоки стоят где угодно
        boolean freePos;
        double pos;

        File srcFile;
        double srcStart;
        double srcEnd;

        double speed = 1.0;
        double speedApplied = 1.0;
        double volApplied = 1.0;
        double fileDur;

        double fadeInApplied;
        double fadeOutApplied;
        double audioInApplied;
        double audioOutApplied;

        boolean hasSpeed;
        boolean photo;
        boolean audioOff;
        boolean transitionAfter;
        boolean transitionAudio;
        boolean epic;

        // перенос наложение <-> видео: состояние наложения переживает дорогу туда-обратно
        double ovOpacity = 1.0;
        double ovSize = 0;
        double ovRot = 0;
        boolean ovFullscreen;

        double videoIn;
        double videoOut;
        double audioIn;
        double audioOut;

        double cropX = 0;
        double cropY = 0;
        double cropW = 1;
        double cropH = 1;

        // авто-обрезка ждёт настоящих размеров видео (поворот/проб):
        // пока ждёт — превью держит текущий кадр, а не показывает неверную обрезку
        boolean autoCropPending;
        long autoCropAt;

        Image thumb;
        boolean thumbTried;
        boolean baking;

        Clip(String name, File file, double start, double end) {
            this.name = name;
            this.file = file;
            this.start = start;
            this.end = end;
            this.srcFile = file;
            this.srcStart = start;
            this.srcEnd = end;
        }

        double len() {
            return end - start;
        }

        double slot() {
            return headGap + len();
        }
    }

    static class Snapshot {
        List<Clip> video;
        List<Clip> audio;
        List<Clip> audioOther;   // второй набор аудиодорожки (та, что сейчас закрыта)
        int audioBank = 1;       // какая аудиодорожка была открыта
        List<TextClip> overlay;
        double playheadVideo;
        double playheadAudio;
        int activeTrack;
    }

    static class TextClip {
        double start;
        double end;
        String text;
        double fadeIn;
        double fadeOut;
        double size;   // доля высоты превью, 0 = авто
        double rot;    // угол в градусах
        double cx = 0.5;
        double cy = 0.5;

        File image;              // картинка или видео на дорожке наложения (null = текст)
        boolean videoOverlay;    // true = image это видео
        boolean fullscreen;      // растянуто на весь кадр (по пропорциям)
        double cropX = 0;
        double cropY = 0;
        double cropW = 1;
        double cropH = 1;
        double opacity = 1.0;    // 0..1
        // звук медиа-наложения (только для видео-наложения)
        double volApplied = 1.0;
        boolean audioOff = false;
        double audioIn = 0;
        double audioOut = 0;
        double speedApplied = 1.0;   // скорость медиа-наложения
        Image imgCache;          // кэш загруженной картинки
        Image vidFrame;          // последний кадр видео-наложения
        double vidFrameAt = -1;  // время внутри клипа, на которое взят кадр
        boolean vidPending;
        Image stripThumb;        // миниатюра в блоке на дорожке
        double stripThumbAt = -1;
        boolean stripPending;
        double vidW, vidH;       // размеры исходного видео

        TextClip(double start, double end, String text) {
            this.start = start;
            this.end = end;
            this.text = text;
        }

        boolean isImage() {
            return image != null && !videoOverlay;
        }

        boolean isVideo() {
            return image != null && videoOverlay;
        }

        boolean isMedia() {
            return image != null;
        }

        double len() {
            return end - start;
        }
    }

    static class CropTarget {
        Clip clip;
        TextClip text;
        double cropX, cropY, cropW = 1, cropH = 1;

        static CropTarget ofClip(Clip c) {
            CropTarget t = new CropTarget();
            t.clip = c;
            t.cropX = c.cropX;
            t.cropY = c.cropY;
            t.cropW = c.cropW;
            t.cropH = c.cropH;
            return t;
        }

        static CropTarget ofText(TextClip c) {
            CropTarget t = new CropTarget();
            t.text = c;
            t.cropX = c.cropX;
            t.cropY = c.cropY;
            t.cropW = c.cropW;
            t.cropH = c.cropH;
            return t;
        }

        void flush() {
            if (clip != null) {
                clip.cropX = cropX;
                clip.cropY = cropY;
                clip.cropW = cropW;
                clip.cropH = cropH;
                // свап-обрезка тоже считается резом: «Звук In / Звук Out» снимаем целиком
                if (cropW < 0.999 || cropH < 0.999 || cropX > 0.001 || cropY > 0.001) {
                    clip.fadeInApplied = 0;
                    clip.fadeOutApplied = 0;
                    clip.audioInApplied = 0;
                    clip.audioOutApplied = 0;
                }
            } else if (text != null) {
                text.cropX = cropX;
                text.cropY = cropY;
                text.cropW = cropW;
                text.cropH = cropH;
            }
        }
    }

    public static void main(String[] args) {
        // любая необработанная ошибка (в т.ч. в EDT) — в debug.log, чтобы не терялась в пустом javaw
        Thread.setDefaultUncaughtExceptionHandler((t, ex) -> {
            try {
                File dir = new File(DIR_CONFIG);
                dir.mkdirs();
                File f = new File(dir, "debug.log");
                StringWriter sw = new StringWriter();
                ex.printStackTrace(new PrintWriter(sw));
                Files.writeString(f.toPath(),
                        new java.text.SimpleDateFormat("dd.MM HH:mm:ss").format(new java.util.Date())
                                + "  EXCEPTION in " + t.getName() + ": " + sw + "\n",
                        StandardCharsets.UTF_8,
                        java.nio.file.StandardOpenOption.CREATE,
                        java.nio.file.StandardOpenOption.APPEND);
            } catch (Exception ignored) {
            }
        });
        ensureDirs();
        // эмодзи-картинки распаковываем заранее в фоне — чтоб окно текста не подвисало
        Thread emojiWarm = new Thread(ZimCut::emojiInit, "emoji-warmup");
        emojiWarm.setDaemon(true);
        emojiWarm.start();
        migrateOldLayout();
        migrateToVideos();
        tidyOldBackups();
        tidyProxies();
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        // страховка: если какое-то окно всё же создастся системное — красим его в наши цвета
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.PLAIN, 12));
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 12));
        SwingUtilities.invokeLater(() -> {
            ZimCut app = new ZimCut();
            app.setVisible(true);
            if (args.length > 0) {
                File f = new File(args[0]);
                // сначала окно рисуется (видна заглушка и «Загрузка…»), потом грузим проект
                if (f.isFile()) SwingUtilities.invokeLater(() -> app.loadProjectFile(f));
            }
        });
    }

    private static boolean RU = false;

    // создаём всю структуру папок при старте
    private static void ensureDirs() {
        String[] dirs = {DIR_PROJECTS, DIR_RENDERS, DIR_PREVIEWS, DIR_EFFECTS, DIR_TEXT, DIR_COVERS,
                DIR_PARTS, DIR_FINAL, DIR_AUDIO, DIR_UNDO, DIR_PROXY, DIR_CONFIG, DIR_BACKUPS, OUT_DIR, DIR_LOCKS};
        for (String d : dirs) {
            try {
                new File(d).mkdirs();
            } catch (Exception ignored) {
            }
        }
    }

    // переезд со старой структуры (всё лежало в Videos\ZimCut) на новую:
    // системное — в %APPDATA%\ZimCut, готовые видео — в Videos\ZimCut
    private static void migrateOldLayout() {
        File legacy = new File(OUT_DIR);
        File oldEdits = new File(legacy, "Edits");
        File oldTemp = new File(legacy, "TEMP");
        File oldAudio = new File(legacy, "Audio");
        File oldVideo = new File(legacy, "Video");
        boolean anything = oldEdits.isDirectory() || oldTemp.isDirectory()
                || oldAudio.isDirectory() || oldVideo.isDirectory()
                || new File(legacy, "ffmpeg-path.txt").isFile()
                || new File(legacy, "lang.txt").isFile();
        if (!anything) return;

        // 1) проекты
        moveDir(oldEdits, new File(DIR_PROJECTS));
        // 2) кэш эффектов и частей
        moveDir(new File(oldTemp, "parts_cache"), new File(DIR_PARTS));
        moveDir(new File(oldTemp, "final_cache"), new File(DIR_FINAL));
        moveDir(new File(oldTemp, "projects"), new File(DIR_PROJECTS));
        File[] leftovers = oldTemp.listFiles();
        if (leftovers != null) {
            for (File f : leftovers) {
                if (f.isDirectory()) continue;
                String n = f.getName();
                String target = n.startsWith("txt_") ? DIR_TEXT
                        : n.startsWith("cover_") ? DIR_COVERS
                        : DIR_EFFECTS;
                moveFile(f, new File(target, n));
            }
        }
        // 3) звук и готовые видео
        moveDir(oldAudio, new File(DIR_AUDIO));
        moveDir(oldVideo, legacy);
        // 4) настройки
        moveFile(new File(legacy, "ffmpeg-path.txt"), new File(DIR_CONFIG, "ffmpeg-path.txt"));
        moveFile(new File(legacy, "lang.txt"), new File(DIR_CONFIG, "lang.txt"));

        // 5) в проектах правим старые абсолютные пути на новые
        File[] zims = new File(DIR_PROJECTS).listFiles((d, n) -> n.endsWith(".zim"));
        if (zims != null) {
            for (File z : zims) {
                try {
                    String txt = Files.readString(z.toPath(), StandardCharsets.UTF_8);
                    String fixed = txt
                            .replace(OUT_DIR + "\\TEMP\\cover_", DIR_COVERS + "\\cover_")
                            .replace(OUT_DIR + "\\TEMP\\txt_", DIR_TEXT + "\\txt_")
                            .replace(OUT_DIR + "\\TEMP", DIR_EFFECTS)
                            .replace(OUT_DIR + "\\Audio", DIR_AUDIO)
                            .replace(OUT_DIR + "\\Edits", DIR_PROJECTS);
                    if (!fixed.equals(txt)) {
                        Files.writeString(z.toPath(), fixed, StandardCharsets.UTF_8);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        // 6) пустые старые папки убираем
        deleteIfEmpty(oldTemp);
        deleteIfEmpty(oldEdits);
        deleteIfEmpty(oldAudio);
        deleteIfEmpty(oldVideo);
    }

    // проекты переехали из %APPDATA% в Videos\ZimCut\Projects, рендеры — в Videos\ZimCut\Renders
    private static void migrateToVideos() {
        File oldProjects = new File(APP_DIR, "Projects");
        if (oldProjects.isDirectory()) {
            File[] files = oldProjects.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile()) moveFile(f, new File(DIR_PROJECTS, f.getName()));
                }
            }
            deleteIfEmpty(oldProjects);
        }
        // старые истории <имя>.zim.undo переезжают в Cache\Undo как <имя>.zimundo
        File[] undos = new File(DIR_PROJECTS).listFiles((d, n) -> n.endsWith(".zim.undo"));
        if (undos != null) {
            for (File f : undos) {
                String n = f.getName();
                n = n.substring(0, n.length() - ".zim.undo".length());
                moveFile(f, new File(DIR_UNDO, n + ".zimundo"));
            }
        }
        // старые рендеры лежали прямо в корне Videos\ZimCut
        File root = new File(OUT_DIR);
        File[] videos = root.listFiles((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(".mp4"));
        if (videos != null) {
            for (File f : videos) moveFile(f, new File(DIR_RENDERS, f.getName()));
        }
        // настройки не должны валяться в Videos\ZimCut — переносим в Config
        moveFile(new File(OUT_DIR, "ffmpeg-path.txt"), new File(DIR_CONFIG, "ffmpeg-path.txt"));
        moveFile(new File(OUT_DIR, "lang.txt"), new File(DIR_CONFIG, "lang.txt"));
    }

    // старые бэкапы проектов (имя_<миллисекунды>.zim) убираем в Backups
    private static void tidyProxies() {
        try {
            File[] files = new File(DIR_PROXY).listFiles();
            if (files == null) return;
            long cut = System.currentTimeMillis() - 30L * 24 * 3600 * 1000;
            for (File f : files) {
                if (f.isFile() && f.lastModified() < cut) f.delete();
            }
        } catch (Exception ignored) {
        }
    }
    private static void tidyOldBackups() {
        File[] files = new File(DIR_PROJECTS).listFiles();
        if (files == null) return;
        File to = new File(DIR_BACKUPS);
        for (File f : files) {
            if (f.isFile() && f.getName().matches(".*_\\d{13}\\.zim")) {
                to.mkdirs();
                moveFile(f, new File(to, f.getName()));
            }
        }
    }

    private static void moveFile(File from, File to) {
        try {
            if (!from.isFile()) return;
            to.getParentFile().mkdirs();
            if (to.isFile()) from.delete();
            else Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {
        }
    }

    private static void moveDir(File from, File to) {
        if (!from.isDirectory()) return;
        File[] files = from.listFiles();
        if (files == null) return;
        to.mkdirs();
        for (File f : files) {
            moveFile(f, new File(to, f.getName()));
        }
        deleteIfEmpty(from);
    }

    private static void deleteIfEmpty(File dir) {
        try {
            File[] left = dir.listFiles();
            if (dir.isDirectory() && (left == null || left.length == 0)) dir.delete();
        } catch (Exception ignored) {
        }
    }

    private static String T(String en, String ru) {
        return RU ? ru : en;
    }

    private File langFile() {
        return new File(DIR_CONFIG, "lang.txt");
    }

    private void loadLang() {
        try {
            File f = langFile();
            if (f.isFile()) {
                RU = "ru".equalsIgnoreCase(Files.readString(f.toPath(), StandardCharsets.UTF_8).trim());
            }
        } catch (Exception ignored) {
        }
    }

    private String guideCache;   // HTML гайда собирается один раз на язык — иначе окно открывается медленно

    private void toggleLanguage() {
        guideCache = null;
        try {
            Files.writeString(langFile().toPath(), RU ? "en" : "ru", StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
        if (currentProjectFile != null && currentProjectFile.exists()) {
            writeProject(currentProjectFile, false);
        }
        restartApp();
    }

    private void restartApp() {
        try {
            String exe = System.getProperty("java.home") + File.separator + "bin"
                    + File.separator + "javaw.exe";
            File self = new File(ZimCut.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            List<String> cmd = new ArrayList<>();
            cmd.add(exe);
            // потолок ядер переносится и в перезапущенный процесс (если он ещё не задан)
            if (!coresLimited()) cmd.add("-XX:ActiveProcessorCount=" + MAX_CORES);
            if (self.isFile()) {
                cmd.add("-jar");
                cmd.add(self.getAbsolutePath());
            } else {
                cmd.add("-cp");
                cmd.add(self.getAbsolutePath());
                cmd.add("ZimCut");
            }
            // открытый проект возвращается после смены языка
            if (currentProjectFile != null && currentProjectFile.isFile()) {
                cmd.add(currentProjectFile.getAbsolutePath());
            }
            releaseProjectLock();   // новое окно должно успеть взять замок
            new ProcessBuilder(cmd).start();
        } catch (Exception ignored) {
        }
        System.exit(0);
    }

    // защита: при закрытии окна или Alt+F4 проект сохраняется сам
    private void installCloseSave() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (micRecording) stopMicRecording(false);
                onWindowClose();
            }
        });
        // свернули окно — плей не должен идти в фоне (звук и декодирование впустую)
        addWindowStateListener(e -> {
            if (e.getNewState() == ICONIFIED && playing) stopPlayback();
        });
    }

    // своё окно вместо JOptionPane — в общем стиле приложения
    private void showNote(String title, String message) {
        showNote(title, message, TEXT);
    }

    private void showNote(String title, String message, Color color) {
        JDialog d = new JDialog(this, title, false);
        d.setResizable(false);

        JPanel p = dialogContent();

        String txt = message == null ? "" : message;
        // длинный или многострочный текст — переносим по словам, чтобы окно не разъехалось
        JLabel t;
        if (txt.contains("\n") || txt.length() > 70) {
            t = label("<html><div style='width:400px;text-align:center;'>"
                    + htmlEsc(txt).replace("\n", "<br>") + "</div></html>", color, 12, false);
        } else {
            t = label(txt, color, 12, false);
        }
        t.setFont(fontFor(txt, 12, Font.PLAIN));
        t.setHorizontalAlignment(SwingConstants.CENTER);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(14));

        JButton ok = flat("OK", GREEN, Color.BLACK, 190, 26);
        ok.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok.addActionListener(e -> d.dispose());
        p.add(ok);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    // экранирование для html-меток: & < >
    private static String htmlEsc(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '&') b.append("&amp;");
            else if (ch == '<') b.append("&lt;");
            else if (ch == '>') b.append("&gt;");
            else b.append(ch);
        }
        return b.toString();
    }

    // ── блокировка проекта: один .zim открывается только в одном окне ──────
    private File lockFileFor(File project) {
        String key;
        try {
            key = md5(project.getCanonicalPath().toLowerCase());
        } catch (Exception e) {
            key = md5(project.getAbsolutePath().toLowerCase());
        }
        return new File(DIR_LOCKS, key + ".lock");
    }

    private static long lockPid(File lf) {
        try {
            String s = new String(Files.readAllBytes(lf.toPath()), StandardCharsets.UTF_8).trim();
            int nl = s.indexOf('\n');
            if (nl > 0) s = s.substring(0, nl);
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private static boolean pidAlive(long pid) {
        return pid > 0 && ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false);
    }

    // один и тот же файл проекта? (разный регистр и \..\ не считаются другим проектом)
    private static boolean sameProjectFile(File a, File b) {
        try {
            return a.getCanonicalPath().equalsIgnoreCase(b.getCanonicalPath());
        } catch (Exception e) {
            return a.getAbsolutePath().equalsIgnoreCase(b.getAbsolutePath());
        }
    }

    // захватить проект: true — можно открывать
    private boolean acquireProjectLock(File project) {
        File lf = lockFileFor(project);
        if (projectLockFile != null && projectLockFile.equals(lf)) return true;
        try {
            lf.getParentFile().mkdirs();
        } catch (Exception ignored) {
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            try {
                if (!lf.createNewFile()) {
                    long pid = lockPid(lf);
                    if (pid == ProcessHandle.current().pid()) return true;
                    if (pidAlive(pid)) return false;
                    lf.delete();   // протух — пробуем ещё раз
                    continue;
                }
                Files.write(lf.toPath(), (ProcessHandle.current().pid() + "\n"
                        + project.getAbsolutePath() + "\n" + System.currentTimeMillis())
                        .getBytes(StandardCharsets.UTF_8));
                releaseProjectLock();
                projectLockFile = lf;
                return true;
            } catch (Exception e) {
                return true;   // не смогли завести файл — не мешаем работать
            }
        }
        return false;
    }

    private void releaseProjectLock() {
        if (projectLockFile == null) return;
        try {
            if (projectLockFile.isFile()
                    && lockPid(projectLockFile) == ProcessHandle.current().pid()) {
                projectLockFile.delete();
            }
        } catch (Exception ignored) {
        }
        projectLockFile = null;
    }

    // вопрос при закрытии: сохранить / закрыть без сохранения / отмена
    private void askCloseSave(final Runnable onSave, final Runnable onDiscard) {
        JDialog d = new JDialog(this, T("Close", "Закрытие"), false);
        d.setResizable(false);

        JPanel p = dialogContent();

        JLabel t = label(T("The project is not saved. Save it before closing?",
                "Проект не сохранён. Сохранить перед закрытием?"), TEXT, 12, false);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(14));

        JButton save = flat(T("Save and close", "Сохранить и закрыть"), GREEN, Color.BLACK, 210, 26);
        save.setAlignmentX(Component.CENTER_ALIGNMENT);
        save.addActionListener(e -> {
            d.dispose();
            if (onSave != null) onSave.run();
        });

        JButton no = flat(T("Close without saving", "Закрыть без сохранения"), GRAY_BTN, TEXT, 210, 26);
        no.setAlignmentX(Component.CENTER_ALIGNMENT);
        no.addActionListener(e -> {
            d.dispose();
            if (onDiscard != null) onDiscard.run();
        });

        JButton cancel = flat(T("Cancel", "Отмена"), GRAY_BTN, TEXT, 210, 26);
        cancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancel.addActionListener(e -> d.dispose());

        p.add(save);
        p.add(Box.createVerticalStrut(6));
        p.add(no);
        p.add(Box.createVerticalStrut(6));
        p.add(cancel);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);

        JRootPane rp = d.getRootPane();
        // Ctrl+S — сохранить и закрыть
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "closeSave");
        rp.getActionMap().put("closeSave", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                d.dispose();
                if (onSave != null) onSave.run();
            }
        });
        // Ctrl+Z — закрыть без сохранения
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "closeNoSave");
        rp.getActionMap().put("closeNoSave", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                d.dispose();
                if (onDiscard != null) onDiscard.run();
            }
        });
        // Esc — вернуться (ничего не закрываем)
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeCancel");
        rp.getActionMap().put("closeCancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                d.dispose();
            }
        });

        d.setVisible(true);
    }

    private void onWindowClose() {
        if (rendering) {
            showNote(T("Close", "Закрытие"),
                    T("A render is running — wait until it finishes.",
                            "Идёт рендер — дождись его окончания."), RED);
            return;
        }
        if (currentProjectFile != null) {
            // сначала страховочная копия прошлого состояния, потом сохранение
            backupProjectFile(currentProjectFile);
            writeProject(currentProjectFile, false, true);
            exitApp();
            return;
        }
        if (projectEmpty()) {
            exitApp();
            return;
        }
        askCloseSave(() -> saveProject(this::exitApp), this::exitApp);
    }

    private void exitApp() {
        try {
            stopPlayback();
        } catch (Exception ignored) {
        }
        releaseProjectLock();
        dispose();
        System.exit(0);
    }

    public ZimCut() {
        super("ZimCut");
        loadLang();
        installCloseSave();
        // если процесс убьют не через exitApp — замок всё равно снимаем
        Runtime.getRuntime().addShutdownHook(new Thread(this::releaseProjectLock));
        setSize(1180, 680);
        setMinimumSize(new Dimension(1000, 638));   // меньше — лезут баги вёрстки
        setLocationRelativeTo(null);

        java.net.URL iconUrl = ZimCut.class.getResource("/icon.png");
        if (iconUrl != null) {
            setIconImage(Toolkit.getDefaultToolkit().getImage(iconUrl));
        }

        cleanupRootAudio();

        playTimer = new Timer(33, e -> onTick());
        stream = new PreviewStream();
        ovStream = new OverlayVideoStream();

        autoSaveTimer = new Timer(10000, e -> {
            // во время обрезки не сохраняем — только по Ctrl+S или клику по пустому месту
            if (currentProjectFile != null && !cropMode) {
                writeProject(currentProjectFile, false);
            }
        });
        autoSaveTimer.start();

        rootPanel = new GradientPanel(new GridBagLayout(), false);
        rootPanel.setBorder(null);
        getRootPane().setBorder(null);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;

        c.gridy = 0;
        c.weighty = 0.40;
        // именно этот объект уходит в layout: иначе смена weighty на старте не работает
        gbTopBox = new GridBagConstraints();
        gbTopBox.gridx = 0;
        gbTopBox.weightx = 1;
        gbTopBox.fill = GridBagConstraints.BOTH;
        gbTopBox.gridy = 0;
        gbTopBox.weighty = 0.40;
        rootPanel.add(buildTopBox(), gbTopBox);

        c.gridy = 1;
        c.weighty = 0.09;
        instrumentsPanel = buildInstruments();
        rootPanel.add(instrumentsPanel, c);

        c.gridy = 2;
        c.weighty = 0.42;
        tracksRowRef = buildTracksCards();
        rootPanel.add(tracksRowRef, c);

        c.gridy = 3;
        c.weighty = 0.09;
        timelineRowRef = buildTimelineRow();
        rootPanel.add(timelineRowRef, c);

        setContentPane(rootPanel);

        marquee = new MarqueeLayer();
        setGlassPane(marquee);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentMoved(java.awt.event.ComponentEvent e) {
                recenterBusy();
            }

            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                recenterBusy();
            }
        });

        installKeys();
        // страховка: «стеклянная» блокировка не должна залипать после закрытых окон
        Timer glassGuard = new Timer(1200, e -> {
            if (getGlassPane() != null && getGlassPane().isVisible() && !anyWindowShowing()) {
                setUiBlocked(false);
            }
        });
        glassGuard.start();
        installKeyRepeatGuard();
        installWheelPan();
        installTextModeGuard();
        installDrop();
        installGlobalDeselect();
        refreshTimeline();
        showWelcome();   // без проекта вместо дорожек — подсказка «Ctrl+N»
    }

    // зона дорожек: либо сами дорожки, либо подсказка «нажми Ctrl+N» (верх окна остаётся на месте)
    private JPanel buildTracksCards() {
        tracksCardsLayout = new CardLayout();
        tracksCards = new JPanel(tracksCardsLayout);
        tracksCards.setOpaque(false);
        tracksCards.add(buildWelcome(), "hint");
        tracksCards.add(buildTracksArea(), "tracks");
        return tracksCards;
    }

    // карточка заставки: скруглённый прямоугольник чуть светлее фона
    private static class CardPanel extends JPanel {
        CardPanel(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WELCOME_CARD);
            Insets in = getInsets();
            g2.fillRoundRect(in.left, in.top,
                    Math.max(1, getWidth() - in.left - in.right - 1),
                    Math.max(1, getHeight() - in.top - in.bottom - 1), 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // карточка стартового экрана: слева от колонки «ФАЙЛ», текст по центру
    private JPanel buildWelcomeCard() {
        // без карточек: просто текст по центру свободного места на фоне
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 40, 14, 40));
        card.setPreferredSize(new Dimension(420, 240));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        welcomeCardRef = card;
        card.setVisible(false);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel big = label(T("Press Ctrl+N to create a new project",
                "Нажмите Ctrl+N, чтобы создать новый проект"), TEXT, 18, true);
        big.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel small = label(T("or Ctrl+O to open an existing one",
                "или Ctrl+O — открыть существующий"), MUTED, 12, false);
        small.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logo = label("ZimCut", GREEN, 74, true);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 74));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(logo);
        box.add(Box.createVerticalStrut(22));
        box.add(big);
        box.add(Box.createVerticalStrut(10));
        box.add(small);
        card.add(box);

        return card;
    }

    private JPanel buildWelcome() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);

        CardPanel card = new CardPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(680, 170));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);

        JLabel big = label(T("Press Ctrl+N to create a new project",
                "Нажмите Ctrl+N, чтобы создать новый проект"), TEXT, 18, true);
        big.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel small = label(T("or Ctrl+O to open an existing one",
                "или Ctrl+O — открыть существующий"), MUTED, 12, false);
        small.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(big);
        box.add(Box.createVerticalStrut(10));
        box.add(small);
        card.add(box);
        p.add(card);
        return p;
    }

    private void showWelcome() {
        projectOpen = false;
        if (tracksCardsLayout != null && tracksCards != null) tracksCardsLayout.show(tracksCards, "hint");
        updateWelcomeLayout();
    }

    private void showEditor() {
        projectOpen = true;
        if (tracksCardsLayout != null && tracksCards != null) tracksCardsLayout.show(tracksCards, "tracks");
        updateWelcomeLayout();
        updatePreviewHeadGap();   // вертикаль — подписи ближе к кадру
        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }
    }

    // стартовый экран: без проекта остаются только две колонки тумблеров,
    // превью и «Инструменты» убираем, верхняя полоса сжимается под кнопки
    private void updateWelcomeLayout() {
        boolean start = !projectOpen;
        if (previewColRef != null) previewColRef.setVisible(!start);
        if (instrumentsPanel != null) instrumentsPanel.setVisible(!start);
        if (tracksRowRef != null) tracksRowRef.setVisible(!start);
        if (timelineRowRef != null) timelineRowRef.setVisible(!start);
        // на старте: карточка слева, колонка «ФАЙЛ» у правого края, «ЭФФЕКТЫ» нет
        if (welcomeCardRef != null) welcomeCardRef.setVisible(start);
        if (infoCornerRef != null) infoCornerRef.setVisible(start);
        if (effectsColRef != null) effectsColRef.setVisible(!start);
        if (topBoxRef != null) {
            topBoxRef.setPreferredSize(new Dimension(0, start ? startStripHeight() : 300));
            // на старте полоса занимает всё окно и без линии снизу
            topBoxRef.setBorder(start ? null : topBoxBorder);
        }
        if (gbTopBox != null && topBoxRef != null && rootPanel != null
                && rootPanel.getLayout() instanceof GridBagLayout) {
            gbTopBox.weighty = start ? 1.0 : 0.40;
            // GridBagLayout клонирует constraints при add — меняем через setConstraints
            ((GridBagLayout) rootPanel.getLayout()).setConstraints(topBoxRef, gbTopBox);
        }
        // пружины на старте не нужны: карточка сама забирает всё место слева
        if (glueLeft != null) glueLeft.setVisible(false);
        if (glueRight != null) glueRight.setVisible(false);
        if (effectsColRef != null) {
            effectsColRef.setBorder(start ? BorderFactory.createEmptyBorder(14, 10, 10, 10) : effectsColBorder);
        }
        if (actionsColRef != null) {
            actionsColRef.setBorder(start ? BorderFactory.createEmptyBorder(14, 14, 8, 14) : actionsColBorder);
        }
        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }
    }

    // высота верхней полосы на старте: сразу под раскрытые панели, чтобы раскрытие кнопок
    // не сдвигало ни тумблеры, ни заставку
    private int startStripHeight() {
        int h = 64;
        if (effectsSub != null) h = Math.max(h, 30 + 10 + effectsSub.getPreferredSize().height + 26);
        if (actionsSub != null) h = Math.max(h, 30 + 10 + actionsSub.getPreferredSize().height + 26);
        return h;
    }

    // ---------- формат проекта ----------
    private double canvasAspect() {
        return verticalProject ? 9.0 / 16.0 : 16.0 / 9.0;
    }

    // размер кадра превью (и скраба) под формат проекта
    private int previewW() {
        return verticalProject ? 720 : 1280;
    }

    private int previewH() {
        return verticalProject ? 1280 : 720;
    }

    private int scrubW() {
        return verticalProject ? 360 : 640;
    }

    private int scrubH() {
        return verticalProject ? 640 : 360;
    }

    // в вертикальном кадре превью узкое — подписи над ним подтягиваем ближе
    private void updatePreviewHeadGap() {
        if (previewHead == null) return;
        previewHead.setBorder(BorderFactory.createEmptyBorder(2, 0, verticalProject ? 2 : 10, 0));
        previewHead.revalidate();
        if (previewArea != null) previewArea.revalidate();
    }

    // максимальный размер прокси под формат проекта
    private int proxyW() {
        return verticalProject ? 540 : 960;
    }

    private int proxyH() {
        return verticalProject ? 960 : 540;
    }

    // ручная обрезка блока: превью показывает сырой кадр источника (без кропа и полей)
    private boolean cropUiRaw() {
        return cropMode && cropFocus != 1;
    }

    // цвет полей кадра превью — под фон окна, чтобы пустое место не выглядело чёрным
    private static final String PREVIEW_PAD = "0x2E3138";

    private static boolean croppedClip(Clip c) {
        return c != null && (c.cropW < 0.9999 || c.cropH < 0.9999
                || c.cropX > 0.0001 || c.cropY > 0.0001);
    }

    // фильтр обрезки блока: доли кадра → пиксели (ширина/высота чётные)
    private String cropFilter(Clip c) {
        return "crop=w=floor(iw*" + fmtNum(c.cropW) + "/2)*2:h=floor(ih*" + fmtNum(c.cropH) + "/2)*2"
                + ":x=iw*" + fmtNum(c.cropX) + ":y=ih*" + fmtNum(c.cropY);
    }

    // фильтр кадра проекта W:H: кроп блока (если есть) + вписывание по центру
    // canvasFrame = true: на входе уже готовый кадр проекта (прокси) — ни кроп, ни поля не нужны
    private String frameVf(int w, int h, Clip c, boolean canvasFrame) {
        if (canvasFrame) {
            return "scale=" + w + ":" + h + ",setsar=1";
        }
        StringBuilder vf = new StringBuilder();
        if (croppedClip(c)) vf.append(cropFilter(c)).append(',');
        vf.append("scale=").append(w).append(":").append(h)
                .append(":force_original_aspect_ratio=decrease:force_divisible_by=2,")
                .append("pad=").append(w).append(":").append(h)
                .append(":(ow-iw)/2:(oh-ih)/2:color=").append(PREVIEW_PAD)
                .append(",setsar=1");
        return vf.toString();
    }

    // размеры кадра источника: для фото — по картинке, для видео — ffprobe
    private int[] contentSize(Clip c, File src, String dir) {
        if (src == null) return null;
        if (c != null && c.photo) {
            try {
                Image img = c.thumb != null ? c.thumb : ImageIO.read(src);
                if (img != null && img.getWidth(null) > 0 && img.getHeight(null) > 0) {
                    return new int[]{img.getWidth(null), img.getHeight(null)};
                }
            } catch (Exception ignored) {
            }
            return null;
        }
        if (dir == null) return null;
        String[] lines = probeVideoLine(src, dir).split("\\s+");
        if (lines.length >= 2) {
            try {
                int w = Integer.parseInt(lines[0].trim());
                int h = Integer.parseInt(lines[1].trim());
                if (w > 0 && h > 0) {
                    // телефонное видео: 1920x1080 с поворотом 90 — на экране 1080x1920
                    int rot = videoRotation(src, dir);
                    if (rot == 90 || rot == 270) {
                        int t = w;
                        w = h;
                        h = t;
                    }
                    return new int[]{w, h};
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    // поворот кадра из метаданных (0/90/180/270), с кэшем: ffprobe на каждый кадр не гоняем
    private int videoRotation(File f, String dir) {
        if (f == null || dir == null) return 0;
        String key = f.getAbsolutePath() + "|" + f.lastModified();
        Integer hit = rotCache.get(key);
        if (hit != null) return hit;
        int rot = 0;
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-select_streams", "v:0",
                    "-show_entries", "stream_side_data=rotation",
                    "-of", "default=nw=1:nk=1",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            for (String line : out.split("\\s+")) {
                if (line.isEmpty()) continue;
                try {
                    int r = (int) Math.round(Double.parseDouble(line));
                    r = ((r % 360) + 360) % 360;
                    rot = (r == 90 || r == 180 || r == 270) ? r : 0;
                } catch (NumberFormatException ignored) {
                }
                break;
            }
        } catch (Exception ignored) {
        }
        rotCache.put(key, rot);
        return rot;
    }

    // нужно ли заполнять пустое место: пропорции содержимого (после кропа) не совпадают с кадром проекта
    private boolean fillNeeded(Clip c, File src, String dir, double canvasAspect) {
        double cw = croppedClip(c) ? c.cropW : 1.0;
        double ch = croppedClip(c) ? c.cropH : 1.0;
        int[] sz = contentSize(c, src, dir);
        if (sz == null) return false;
        double aspect = (sz[0] * cw) / (sz[1] * ch);
        return Math.abs(aspect - canvasAspect) / canvasAspect > 0.015;
    }

    // вертикальный режим «обрезка»: новый блок сразу режется по центру под 9:16
    // (максимально крупно, без растяжения). Доли секунды — никакой плашки «Применение…»
    private void applyAutoCropIfNeeded(Clip c) {
        if (c == null || !verticalProject || !verticalCrop) return;
        File src = c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file;
        int[] sz = contentSize(c, src, resolveFfmpegDir());
        if (sz == null) {
            // размеров ещё нет (проб/поворот) — режем, как только узнаем,
            // а превью до этого держит кадр (без кривой обрезки на секунду)
            c.autoCropPending = true;
            c.autoCropAt = System.currentTimeMillis();
            return;
        }
        c.autoCropPending = false;
        double iw = sz[0], ih = sz[1];
        if (iw <= 0 || ih <= 0) return;
        double target = 9.0 / 16.0;
        double a = iw / ih;
        if (Math.abs(a - target) < 0.01) {
            c.cropX = 0;
            c.cropY = 0;
            c.cropW = 1;
            c.cropH = 1;
        } else if (a > target) {
            double w = (ih * target) / iw;   // шире, чем 9:16 — режем бока
            c.cropW = w;
            c.cropH = 1;
            c.cropX = (1 - w) / 2;
            c.cropY = 0;
        } else {
            double h = (iw / target) / ih;   // уже, чем 9:16 — режем верх и низ
            c.cropW = 1;
            c.cropH = h;
            c.cropX = 0;
            c.cropY = (1 - h) / 2;
        }
    }

    // авто-обрезка ждала размеров видео — доделываем, как только они стали известны
    private void finishPendingAutoCrop(Clip c) {
        if (c == null || !c.autoCropPending) return;
        if (!verticalProject || !verticalCrop) {
            c.autoCropPending = false;
            return;
        }
        File src = c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file;
        if (contentSize(c, src, resolveFfmpegDir()) == null) return;   // всё ещё не знаем
        applyAutoCropIfNeeded(c);
        if (c.autoCropPending) return;
        invalidateScrub();
        grabStill(playheadVideo);
        if (videoStrip != null) videoStrip.repaint();
        if (previewArea != null) previewArea.repaint();
    }

    private void installWheelPan() {
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (!(ev instanceof MouseWheelEvent)) return;
            MouseWheelEvent we = (MouseWheelEvent) ev;
            // только главное окно: в диалогах колесо работает как обычно
            Component src = we.getComponent();
            Window win = src instanceof Window ? (Window) src : SwingUtilities.getWindowAncestor(src);
            if (win != this) return;
            if (we.isControlDown()) return;
            int rot = we.getWheelRotation();
            if (rot == 0) return;
            we.consume();
            panStep(rot < 0 ? 1 : -1, 0.02);
        }, AWTEvent.MOUSE_WHEEL_EVENT_MASK);
    }

    private void installTextModeGuard() {
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (!textAddMode) return;
            if (!(ev instanceof MouseEvent)) return;
            MouseEvent me = (MouseEvent) ev;
            int id = me.getID();
            if (id != MouseEvent.MOUSE_PRESSED && id != MouseEvent.MOUSE_RELEASED
                    && id != MouseEvent.MOUSE_CLICKED) return;
            if (overlayStrip != null && me.getSource() == overlayStrip) return;
            if (textBtn != null && me.getSource() == textBtn) return;
            me.consume();
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void installGlobalDeselect() {
        Toolkit.getDefaultToolkit().addAWTEventListener(ev -> {
            if (!(ev instanceof MouseEvent)) return;
            MouseEvent me = (MouseEvent) ev;
            if (me.getID() != MouseEvent.MOUSE_PRESSED) return;
            Object src = me.getSource();
            if (!(src instanceof Component)) return;
            Component comp = (Component) src;
            if (comp instanceof TrackStrip) return;
            if (SwingUtilities.getAncestorOfClass(TrackStrip.class, comp) != null) return;
            if (comp instanceof OverlayStrip) return;
            if (SwingUtilities.getAncestorOfClass(OverlayStrip.class, comp) != null) return;
            if (comp instanceof PreviewArea) return;
            if (SwingUtilities.getAncestorOfClass(PreviewArea.class, comp) != null) return;
            if (comp instanceof AbstractButton) return;
            if (SwingUtilities.getAncestorOfClass(AbstractButton.class, comp) != null) return;
            Window win = comp instanceof Window ? (Window) comp : SwingUtilities.getWindowAncestor(comp);
            if (win != this) return;
            boolean hasOverlay = overlayStrip != null && overlayStrip.selected() != null;
            if (selectedClip == null && selection.isEmpty() && !hasOverlay) return;
            selectedClip = null;
            selection.clear();
            cancelCropMode();
            if (overlayStrip != null) overlayStrip.clearSelection();
            repaintTimeline();
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void cleanupRootAudio() {
        File dir = new File(DIR_AUDIO);
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isFile() && f.getName().startsWith("audio_") && f.getName().endsWith(".wav")) {
                f.delete();
            }
        }
    }

    static class GradientPanel extends JPanel {
        private final boolean fromCenter;

        GradientPanel(LayoutManager lm, boolean fromCenter) {
            super(lm);
            this.fromCenter = fromCenter;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            int w = getWidth();
            int h = getHeight();

            if (fromCenter) {
                g2.setPaint(new RadialGradientPaint(
                        new Point2D.Float(w / 2f, h / 2f),
                        Math.max(w, h) * 0.75f,
                        new float[]{0f, 1f},
                        new Color[]{D_CENTER, D_EDGE}));
                g2.fillRect(0, 0, w, h);
            } else {
                g2.setPaint(new GradientPaint(0, 0, G_TOP, 0, h, G_BOTTOM));
                g2.fillRect(0, 0, w, h);

                g2.setPaint(new GradientPaint(w, 0, new Color(255, 255, 255, 55),
                        0, h, new Color(255, 255, 255, 0)));
                g2.fillRect(0, 0, w, h);

                g2.setPaint(new GradientPaint(0, h, new Color(255, 255, 255, 55),
                        w, 0, new Color(255, 255, 255, 0)));
                g2.fillRect(0, 0, w, h);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JButton flat(String text, Color fill, Color textColor, int w, int h) {
        return flat(text, fill, textColor, w, h, LINE);
    }

    private JButton flat(String text, Color fill, Color textColor, int w, int h, Color border) {
        JButton b = new FlatButton(text, fill, border, textColor);
        b.setFont(fontFor(text, 12, Font.PLAIN));
        b.setMargin(new Insets(0, 0, 0, 0));
        Dimension d = new Dimension(w, h);
        b.setPreferredSize(d);
        b.setMinimumSize(d);
        b.setMaximumSize(d);
        b.setFocusable(false);
        return b;
    }

    // шрифт, который реально рисует текст: китайские имена устройств Segoe UI показывает квадратами
    private static java.util.Set<String> fontFamilies;

    private static boolean hasFontFamily(String name) {
        if (fontFamilies == null) {
            fontFamilies = new java.util.HashSet<>();
            for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
                fontFamilies.add(f);
            }
        }
        return fontFamilies.contains(name);
    }

    private static Font fontFor(String text, int size, int style) {
        String[] chain = {"Segoe UI", "Microsoft YaHei UI", "Microsoft YaHei", "SimSun", "NSimSun",
                "Yu Gothic UI", "Meiryo UI"};
        if (text != null && !text.isEmpty()) {
            for (String fam : chain) {
                if (!hasFontFamily(fam)) continue;
                Font f = new Font(fam, style, size);
                if (f.canDisplayUpTo(text) < 0) return f;
            }
        }
        return new Font("Segoe UI", style, size);
    }

    private JLabel label(String text, Color color, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(fontFor(text, size, bold ? Font.BOLD : Font.PLAIN));
        return l;
    }

    private JPanel buildTopBox() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.X_AXIS));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LINE));
        topBoxBorder = box.getBorder();
        box.setPreferredSize(new Dimension(0, 300));
        box.setMinimumSize(new Dimension(0, 170));
        topBoxRef = box;

        JPanel effectsCol = new JPanel();
        effectsCol.setLayout(new BoxLayout(effectsCol, BoxLayout.Y_AXIS));
        effectsCol.setOpaque(false);
        effectsCol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 2, LINE),
                BorderFactory.createEmptyBorder(14, 10, 10, 10)));
        effectsColBorder = effectsCol.getBorder();
        effectsCol.setPreferredSize(new Dimension(210, 0));
        effectsCol.setMinimumSize(new Dimension(210, 0));
        effectsCol.setMaximumSize(new Dimension(210, Integer.MAX_VALUE));
        effectsColRef = effectsCol;

        JButton effectsBtn = flat(T("EFFECTS", "ЭФФЕКТЫ"), GREEN, Color.BLACK, 130, 30, WHITE);
        effectsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        effectsBtn.setFont(effectsBtn.getFont().deriveFont(Font.BOLD));
        effectsBtn.addActionListener(e -> toggleEffects());

        effectsSub = new JPanel();
        effectsSub.setLayout(new BoxLayout(effectsSub, BoxLayout.Y_AXIS));
        effectsSub.setOpaque(false);
        effectsSub.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        effectsSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        effectsSub.setMaximumSize(new Dimension(185, 200));

        JButton inOut = flat(T("IN / OUT", "ВВОД / ВЫВОД"), BLUE, Color.BLACK, 130, 23, WHITE);
        inOut.setAlignmentX(Component.CENTER_ALIGNMENT);
        inOut.addActionListener(e -> showInOut());

        JButton speed = flat(T("SPEED (S)", "СКОРОСТЬ (S)"), BLUE, Color.BLACK, 130, 23, WHITE);
        speed.setFont(speed.getFont().deriveFont(11f));
        speed.setAlignmentX(Component.CENTER_ALIGNMENT);
        speed.addActionListener(e -> showSpeed());

        JButton volume = flat(T("VOLUME (V)", "ГРОМКОСТЬ (V)"), BLUE, Color.BLACK, 130, 23, WHITE);
        volume.setFont(volume.getFont().deriveFont(11f));
        volume.setAlignmentX(Component.CENTER_ALIGNMENT);
        volume.addActionListener(e -> showVolume());

        opacityBtn = flat(T("OPACITY (O)", "ПРОЗРАЧНОСТЬ (O)"), BLUE, Color.BLACK, 130, 23, WHITE);
        opacityBtn.setFont(opacityBtn.getFont().deriveFont(11f));
        opacityBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        opacityBtn.addActionListener(e -> showOpacity());

        textBtn = flat(T("TEXT", "ТЕКСТ"), BLUE, Color.BLACK, 130, 23, WHITE);
        textBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        textBtn.addActionListener(e -> startTextMode());
        JButton text = textBtn;

        effectsSub.add(inOut);
        effectsSub.add(Box.createVerticalStrut(5));
        effectsSub.add(speed);
        effectsSub.add(Box.createVerticalStrut(5));
        effectsSub.add(volume);
        effectsSub.add(Box.createVerticalStrut(5));
        effectsSub.add(opacityBtn);
        effectsSub.add(Box.createVerticalStrut(5));
        effectsSub.add(text);

        cropBtn = flat(T("CROP", "ОБРЕЗКА"), BLUE, Color.BLACK, 130, 23, WHITE);
        cropBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cropBtn.addActionListener(e -> startCropMode());
        effectsSub.add(Box.createVerticalStrut(5));
        effectsSub.add(cropBtn);

        effectsSub.setVisible(false);

        effectsCol.add(effectsBtn);
        effectsCol.add(Box.createVerticalStrut(10));
        effectsCol.add(effectsSub);
        effectsCol.add(Box.createVerticalGlue());

        JPanel actionsCol = new JPanel();
        actionsCol.setLayout(new BoxLayout(actionsCol, BoxLayout.Y_AXIS));
        actionsCol.setOpaque(false);
        actionsCol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 2, LINE),
                BorderFactory.createEmptyBorder(14, 14, 8, 14)));
        actionsColBorder = actionsCol.getBorder();
        actionsCol.setPreferredSize(new Dimension(210, 0));
        actionsCol.setMinimumSize(new Dimension(210, 0));
        actionsCol.setMaximumSize(new Dimension(210, Integer.MAX_VALUE));
        actionsColRef = actionsCol;

        JButton openToggle = flat(T("OPEN", "ФАЙЛ"), GREEN, Color.BLACK, 130, 30, WHITE);
        openToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        openToggle.setFont(openToggle.getFont().deriveFont(Font.BOLD));
        openToggle.addActionListener(e -> toggleActions());

        actionsSub = new JPanel();
        actionsSub.setLayout(new BoxLayout(actionsSub, BoxLayout.Y_AXIS));
        actionsSub.setOpaque(false);
        actionsSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        actionsSub.setMaximumSize(new Dimension(185, 260));

        JButton newPrj = flat(T("New project", "Новый проект"), BLUE, Color.BLACK, 130, 23, WHITE);
        newPrj.setAlignmentX(Component.CENTER_ALIGNMENT);
        newPrj.addActionListener(e -> newProject());

        JButton open = flat(T("Open folder", "Открыть папку"), BLUE, Color.BLACK, 130, 23, WHITE);
        open.setAlignmentX(Component.CENTER_ALIGNMENT);
        open.addActionListener(e -> openFolder());

        JButton imp = flat(T("Import", "Импорт"), BLUE, Color.BLACK, 130, 23, WHITE);
        imp.setAlignmentX(Component.CENTER_ALIGNMENT);
        imp.addActionListener(e -> importFile());

        JButton exp = flat(T("Export", "Экспорт"), BLUE, Color.BLACK, 130, 23, WHITE);
        exp.setAlignmentX(Component.CENTER_ALIGNMENT);
        exp.addActionListener(e -> showExport());

        JButton save = flat(T("Save", "Сохранить"), BLUE, Color.BLACK, 130, 23, WHITE);
        save.setAlignmentX(Component.CENTER_ALIGNMENT);
        save.addActionListener(e -> saveProject());

        JButton openPrj = flat(T("Open project", "Открыть проект"), BLUE, Color.BLACK, 130, 23, WHITE);
        openPrj.setAlignmentX(Component.CENTER_ALIGNMENT);
        openPrj.addActionListener(e -> loadProject());

        actionsSub.add(newPrj);
        actionsSub.add(Box.createVerticalStrut(5));
        actionsSub.add(open);
        actionsSub.add(Box.createVerticalStrut(5));
        actionsSub.add(imp);
        actionsSub.add(Box.createVerticalStrut(5));
        actionsSub.add(exp);
        actionsSub.add(Box.createVerticalStrut(5));
        actionsSub.add(save);
        actionsSub.add(Box.createVerticalStrut(5));
        actionsSub.add(openPrj);
        actionsSub.setVisible(false);

        actionsCol.add(openToggle);
        actionsCol.add(Box.createVerticalStrut(10));
        actionsCol.add(actionsSub);
        actionsCol.add(Box.createVerticalGlue());

        JPanel previewCol = new JPanel(new BorderLayout());
        previewCol.setOpaque(false);
        previewCol.setBorder(BorderFactory.createEmptyBorder(8, 12, 14, 14));
        previewCol.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        previewColRef = previewCol;

        JPanel head = new JPanel(new BorderLayout(6, 0));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(2, 0, 10, 0));
        previewHead = head;

        JPanel headText = new JPanel();
        headText.setLayout(new BoxLayout(headText, BoxLayout.Y_AXIS));
        headText.setOpaque(false);

        JLabel previewTitle = label(T("Preview", "Превью"), TITLE, 12, true);
        previewTitle.setHorizontalAlignment(SwingConstants.CENTER);
        previewTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton infoBtn = flat("i", GRAY_BTN, TEXT, 20, 20);
        infoBtn.setToolTipText(T("Guide & shortcuts", "Гайд и горячие клавиши"));
        infoBtn.setFont(infoBtn.getFont().deriveFont(Font.BOLD, 12f));
        infoBtn.setFocusable(false);   // иначе Space «нажимает» её вместо плея

        // переключатель прокси-плея: зелёная — включён и всё собрано, оранжевая — включён,
        // но проект менялся, красная — выключен, серая — видео-блоков ещё нет
        JButton proxyBtn = new JButton();
        proxyBtn.setPreferredSize(new Dimension(22, 22));
        proxyBtn.setMinimumSize(new Dimension(22, 22));
        proxyBtn.setMaximumSize(new Dimension(22, 22));
        proxyBtn.setBorder(BorderFactory.createEmptyBorder());
        proxyBtn.setContentAreaFilled(false);
        proxyBtn.setBorderPainted(false);
        proxyBtn.setFocusPainted(false);
        proxyBtn.setOpaque(false);
        proxyBtn.setFocusable(false);   // иначе Space «нажимает» её вместо плея
        proxyBtn.setMargin(new Insets(0, 0, 0, 0));
        proxyBtn.setVerticalAlignment(SwingConstants.CENTER);
        proxyBtn.setHorizontalAlignment(SwingConstants.CENTER);
        proxyIconRef = new ProxyIcon(PROXY_IDLE);   // по умолчанию проект пустой — включать нечего
        proxyBtn.setIcon(proxyIconRef);
        proxyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        proxyBtn.addActionListener(e -> toggleProxyPlayback());
        proxyBtnRef = proxyBtn;
        updateProxyBtnState();

        // обёртка, чтобы BorderLayout не растягивал кнопки по высоте:
        // «i» и стрелка прокси — в один ряд, иначе они сжимаются и иконки режутся
        JPanel infoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        infoWrap.setOpaque(false);
        infoWrap.setPreferredSize(new Dimension(54, 22));
        infoWrap.setMinimumSize(new Dimension(54, 22));
        infoBtn.setPreferredSize(new Dimension(20, 20));
        infoBtn.setMinimumSize(new Dimension(20, 20));
        infoBtn.setMaximumSize(new Dimension(20, 20));
        infoWrap.add(infoBtn);
        infoWrap.add(proxyBtn);
        infoBtn.addActionListener(e -> showInfo());

        projectLabel = label("", MUTED, 11, false);
        projectLabel.setHorizontalAlignment(SwingConstants.CENTER);
        projectLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // серая приписка под именем проекта: файлы пропали с диска
        missingLabel = label(T("Missing files!", "Отсутствуют файлы!"), MUTED, 11, false);
        missingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        missingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        missingLabel.setVisible(false);

        headText.add(previewTitle);
        headText.add(Box.createVerticalStrut(2));
        headText.add(projectLabel);
        headText.add(missingLabel);

        head.add(headText, BorderLayout.CENTER);
        // слева такой же отступ, как справа под кнопки — подписи ровно по центру превью
        JPanel headLeftPad = new JPanel();
        headLeftPad.setOpaque(false);
        headLeftPad.setPreferredSize(new Dimension(54, 1));
        headLeftPad.setMinimumSize(new Dimension(54, 1));
        head.add(headLeftPad, BorderLayout.WEST);
        head.add(infoWrap, BorderLayout.EAST);

        previewArea = new PreviewArea();

        previewCol.add(head, BorderLayout.NORTH);
        previewCol.add(previewArea, BorderLayout.CENTER);

        // на старте (без превью) колонки стоят по центру: две пружины по краям
        glueLeft = Box.createHorizontalGlue();
        glueRight = Box.createHorizontalGlue();
        glueLeft.setVisible(false);
        glueRight.setVisible(false);

        // «i» в левом верхнем углу — о программе (на уровне кнопки «ФАЙЛ»)
        JPanel infoCorner = new JPanel();
        infoCorner.setLayout(new BoxLayout(infoCorner, BoxLayout.Y_AXIS));
        infoCorner.setOpaque(false);
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 18));
        infoRow.setOpaque(false);
        // фиксируем высоту строки: иначе BoxLayout растягивает её и FlowLayout
        // центрирует кнопку по вертикали — она уезжает в середину окна
        infoRow.setPreferredSize(new Dimension(46, 60));
        infoRow.setMinimumSize(new Dimension(46, 60));
        infoRow.setMaximumSize(new Dimension(46, 60));
        // зелёная заливка как у «ФАЙЛ» — только на стартовом экране (в редакторе кнопки нет)
        JButton infoTop = flat("i", GREEN, Color.BLACK, 22, 22, WHITE);
        infoTop.setFont(fontFor("i", 13, Font.BOLD));
        infoTop.setToolTipText(T("About ZimCut", "О программе"));
        infoTop.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showInfo();
            }
        });
        infoRow.add(infoTop);
        infoCorner.add(infoRow);
        infoCorner.add(Box.createVerticalGlue());
        // панель тянется на всю высоту полосы: BoxLayout ставит её в 0 по X_AXIS
        // только при alignmentY = CENTER, а строка внутри и так прижата к верху
        infoCorner.setAlignmentY(Component.CENTER_ALIGNMENT);
        infoCorner.setPreferredSize(new Dimension(46, 60));
        infoCorner.setMinimumSize(new Dimension(46, 0));
        infoCorner.setMaximumSize(new Dimension(46, Integer.MAX_VALUE));
        infoCornerRef = infoCorner;
        box.add(infoCorner);

        box.add(glueLeft);
        box.add(buildWelcomeCard());
        box.add(effectsCol);
        box.add(actionsCol);
        box.add(previewCol);
        box.add(glueRight);

        return box;
    }

    private void toggleEffects() {
        effectsOpen = !effectsOpen;
        effectsSub.setVisible(effectsOpen);
        updateWelcomeLayout();
    }

    private void toggleActions() {
        filesOpen = !filesOpen;
        actionsSub.setVisible(filesOpen);
        updateWelcomeLayout();
    }

    // состояние раскрытых панелей «ЭФФЕКТЫ» / «ФАЙЛ» живёт в проекте
    private void applyPanelState() {
        if (effectsSub != null) effectsSub.setVisible(effectsOpen);
        if (actionsSub != null) actionsSub.setVisible(filesOpen);
        updateWelcomeLayout();
    }

    private JPanel buildInstruments() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, LINE),
                BorderFactory.createEmptyBorder(0, 0, 6, 0)));

        JLabel title = label(T("Instruments", "Инструменты"), TITLE, 12, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        ToolButton del = new ToolButton("del", T("Delete (Y)", "Удалить (Y)"), e -> deleteClip(), RED);
        ToolButton play = new ToolButton("play", T("Play (Space)", "Играть (Space)"), e -> togglePlay(), GREEN);
        ToolButton cutLeft = new ToolButton("left", T("Cut left (Q)", "Резать слева (Q)"), e -> cutLeft(), BLUE);
        ToolButton cut = new ToolButton("cut", T("Cut (X)", "Разрез (X)"), e -> cut(), BLUE);
        ToolButton cutRight = new ToolButton("right", T("Cut right (R)", "Резать справа (R)"), e -> cutRight(), BLUE);
        ToolButton audio = new ToolButton("mute", T("Audio off (U)", "Без звука (U)"), e -> toggleAudioOff(), ORANGE);
        ToolButton epic = new ToolButton("epic", T("Epic (E)", "ЭПИК (E)"), e -> applyEpic(), ORANGE);
        ToolButton mic = new ToolButton("mic", T("Mic (3)", "Микрофон (3)"), e -> toggleMic(), ORANGE);
        mic.setOnRightClick(this::openMicDialog);
        mic.setToolTipText(T("Click: start / stop recording. Right click: pick the device.",
                "Клик: начать / остановить запись. Правый клик: выбор устройства."));
        micBtn = mic;

        playBtn = play;

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        row.add(del);
        row.add(play);
        row.add(cutLeft);
        row.add(cut);
        row.add(cutRight);
        row.add(audio);
        row.add(epic);
        row.add(mic);

        p.add(Box.createVerticalGlue());
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(row);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private JPanel buildTracksArea() {
        JPanel tracks = new JPanel();
        tracks.setLayout(new BoxLayout(tracks, BoxLayout.Y_AXIS));
        tracks.setOpaque(false);
        tracks.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        tracks.add(Box.createVerticalGlue());

        overlayRow = buildOverlayRow();
        overlayRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        overlayRow.setPreferredSize(new Dimension(0, 84));
        overlayRow.setMinimumSize(new Dimension(0, 44));
        overlayRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        tracks.add(overlayRow);

        overlayToggle = new FlatButton(T("Overlay track ▲", "Дорожка-наложение ▲"), GRAY_BTN, LINE, TEXT);
        overlayToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        overlayToggle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        overlayToggle.setPreferredSize(new Dimension(0, 16));
        overlayToggle.setMinimumSize(new Dimension(0, 16));
        overlayToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        overlayToggle.setFocusable(false);
        if (overlayToggle instanceof FlatButton) ((FlatButton) overlayToggle).setHoverGlow(false);
        overlayToggle.addActionListener(e -> toggleOverlayTrack());
        tracks.add(overlayToggle);

        JPanel vRow = buildTrackRow(true);
        vRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        vRow.setPreferredSize(new Dimension(0, 84));
        vRow.setMinimumSize(new Dimension(0, 44));
        vRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        tracks.add(vRow);

        audioToggle = new FlatButton(T("Audio track ▼", "Аудио-дорожка ▼"), GRAY_BTN, LINE, TEXT);
        audioToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        audioToggle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        audioToggle.setPreferredSize(new Dimension(0, 16));
        audioToggle.setMinimumSize(new Dimension(0, 16));
        audioToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        audioToggle.setFocusable(false);
        if (audioToggle instanceof FlatButton) ((FlatButton) audioToggle).setHoverGlow(false);
        audioToggle.addActionListener(e -> toggleAudioTrack());
        tracks.add(audioToggle);

        audioRow = buildTrackRow(false);
        audioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        audioRow.setPreferredSize(new Dimension(0, 84));
        audioRow.setMinimumSize(new Dimension(0, 44));
        audioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        tracks.add(audioRow);

        applyOverlayCollapse();
        applyAudioCollapse();
        return tracks;
    }

    private JPanel buildOverlayRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LINE));

        JLabel label = new JLabel(T("<html><div style='text-align:center;'>Overlay<br>Track</div></html>",
                "<html><div style='text-align:center;'>Дорожка<br>наложения</div></html>"),
                SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(PANEL);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setPreferredSize(new Dimension(95, 0));
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, LINE));

        overlayStrip = new OverlayStrip();
        overlayStrip.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return canAcceptFiles(support, 2) && overlayDropFits(support);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) return false;
                try {
                    int x = 0;
                    try {
                        x = support.getDropLocation().getDropPoint().x;
                    } catch (Exception ignored) {
                    }
                    double at = overlayStrip.timeAtX(x);
                    Object data = support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    boolean any = false;
                    if (data instanceof java.util.List) {
                        for (Object o : (java.util.List<?>) data) {
                            if (o instanceof File) {
                                addOverlayMedia((File) o, at);
                                at = -1;
                                any = true;
                            }
                        }
                    }
                    if (overlayStrip != null) overlayStrip.clearDropPreview();
                    return any;
                } catch (Exception ignored) {
                }
                return false;
            }
        });

        row.add(label, BorderLayout.WEST);
        row.add(overlayStrip, BorderLayout.CENTER);
        installDropFeedback(overlayStrip, label, 2);
        return row;
    }

    // сброс состояния перетаскивания (чтобы ffprobe не воскрешал превью после дропа)
    private void resetDropState() {
        dropPrevX = -1;
        dropPrevStrip = null;
        dropPrevKind = -1;
        dropPrevFile = null;
        setNoDrop(null);
    }

    // пересчёт превью в текущей точке (в т.ч. когда ffprobe досчитал длину)
    private void refreshDropPreview() {
        if (dropPrevX < 0 || dropPrevStrip == null) return;
        if (dropPrevKind == 2) {
            updateOverlayDropPreview(dropPrevX);
        } else if (dropPrevStrip instanceof TrackStrip) {
            updateTrackDropPreview((TrackStrip) dropPrevStrip, dropPrevX);
        }
    }

    private void clearStripPreview(JComponent strip) {
        if (strip instanceof OverlayStrip) ((OverlayStrip) strip).clearDropPreview();
        else if (strip instanceof TrackStrip) ((TrackStrip) strip).clearDropPreview();
    }

    private File firstFileOf(java.awt.datatransfer.Transferable t) {
        if (t == null) return null;
        try {
            Object data = t.getTransferData(DataFlavor.javaFileListFlavor);
            if (!(data instanceof java.util.List)) return null;
            java.util.List<?> list = (java.util.List<?>) data;
            if (list.isEmpty() || !(list.get(0) instanceof File)) return null;
            return (File) list.get(0);
        } catch (Exception e) {
            return null;
        }
    }

    private void probeDropLen(java.awt.datatransfer.Transferable t) {
        dropPrevLen = 5.0;
        dropPrevPath = "";
        dropPrevFile = null;
        dropLenKnown = false;
        if (t == null) return;
        try {
            Object data = t.getTransferData(DataFlavor.javaFileListFlavor);
            if (!(data instanceof java.util.List)) return;
            java.util.List<?> list = (java.util.List<?>) data;
            if (list.isEmpty() || !(list.get(0) instanceof File)) return;
            final File f = (File) list.get(0);
            dropPrevFile = f;
            dropPrevPath = f.getAbsolutePath();
            if (isImageName(f.getName().toLowerCase(Locale.ROOT))) {
                dropLenKnown = true;   // фото — длина известна сразу
                return;
            }
            final String path = dropPrevPath;
            Double cached = DUR_CACHE.get(path);
            if (cached != null && cached > 0) {
                dropPrevLen = cached;
                dropLenKnown = true;
                return;
            }
            final String dir = resolveFfmpegDir();
            if (dir == null) return;
            new Thread(() -> {
                double d = probeDuration(f, dir);
                if (d > 0) SwingUtilities.invokeLater(() -> {
                    if (path.equals(dropPrevPath)) {
                        dropPrevLen = d;
                        dropLenKnown = true;
                        DUR_CACHE.put(path, d);
                        refreshDropPreview();
                    }
                });
            }).start();
        } catch (Exception ignored) {
        }
    }

    // конец последнего блока наложения
    private double overlayLastEnd() {
        double end = 0;
        for (TextClip o : overlayClips) end = Math.max(end, o.end);
        return end;
    }

    // по существующему блоку бросать нельзя, в свободный промежуток — можно
    private boolean overlayBusyAt(double t) {
        for (TextClip o : overlayClips) {
            if (t >= o.start - 1e-6 && t <= o.end + 1e-6) return true;
        }
        return false;
    }

    private void updateOverlayDropPreview(int x) {
        if (overlayStrip == null) return;
        if (videoClips.isEmpty()) {   // пустая видеодорожка — наложение не предлагаем
            overlayStrip.clearDropPreview();
            return;
        }
        double at = overlayStrip.timeAtX(x);
        // по существующему блоку бросать нельзя
        if (overlayBusyAt(at)) {
            overlayStrip.clearDropPreview();
            return;
        }
        double[] place = overlayPlacement(at, Math.max(MIN_CLIP, dropPrevLen));
        if (place == null) {
            overlayStrip.clearDropPreview();
            return;
        }
        // фантом не должен вылезать на следующий блок
        double end = place[1];
        for (TextClip o : overlayClips) {
            if (o.start > place[0] + 1e-6 && o.start < end) end = o.start;
        }
        // на наложении всегда фантом, без палки
        overlayStrip.setDropPreview(place[0], end, false);
    }

    // влезает ли наложение в проект в точке дропа
    private boolean overlayDropFits(TransferHandler.TransferSupport support) {
        // на пустой видеодорожке наложению не на что лечь — не принимаем вообще
        if (videoClips.isEmpty()) return false;
        // пока длину не знаем — считаем, что не влезает (иначе мелькает Move)
        if (!dropLenKnown) return false;
        try {
            Point p = support.getDropLocation().getDropPoint();
            double at = overlayStrip.timeAtX(p.x);
            if (overlayBusyAt(at)) return false;   // навели на блок — нельзя
            return overlayPlacement(at, Math.max(MIN_CLIP, dropPrevLen)) != null;
        } catch (Exception e) {
            return true;
        }
    }

    // ------------------------------------------------------------------
    // ПЕРЕНОС БЛОКОВ между видеодорожкой и дорожкой наложения
    // (зажал 0.5 с → тащишь на другую дорожку → зелёный фантом показывает место)
    // ------------------------------------------------------------------
    private static Point pointerNow() {
        try {
            PointerInfo pi = MouseInfo.getPointerInfo();
            return pi == null ? null : new Point(pi.getLocation());
        } catch (Exception e) {
            return null;
        }
    }

    private static Point localPoint(Component c, Point screen) {
        if (c == null || screen == null) return null;
        Point p = new Point(screen);
        SwingUtilities.convertPointFromScreen(p, c);
        return p;
    }

    private static boolean insideArea(Component c, Point p) {
        return c != null && c.isShowing() && p != null
                && p.x >= 0 && p.y >= 0 && p.x < c.getWidth() && p.y < c.getHeight();
    }

    private void beginMovePoll(Clip c) {
        mvClip = c;
        mvText = null;
        mvOverOverlay = false;
        mvOverVideo = false;
        startMovePoll();
    }

    private void beginMovePoll(TextClip t) {
        mvText = t;
        mvClip = null;
        mvOverOverlay = false;
        mvOverVideo = false;
        startMovePoll();
    }

    private void startMovePoll() {
        stopMovePoll();
        movePoll = new Timer(45, e -> pollMove());
        movePoll.setRepeats(true);
        movePoll.start();
    }

    private void stopMovePoll() {
        if (movePoll != null) {
            movePoll.stop();
            movePoll = null;
        }
        if (overlayStrip != null) overlayStrip.clearDropPreview();
        if (videoStrip != null) videoStrip.clearDropPreview();
        mvOverOverlay = false;
        mvOverVideo = false;
        setNoDrop(null);
    }

    // 🚫 рядом с курсором, когда блоку некуда встать (рисуют сами дорожки)
    private volatile Point noDropScreen = null;

    // курсор в экранных координатах (во время DnD MouseInfo отдаёт актуальную точку)
    private static Point cursorScreen() {
        try {
            PointerInfo pi = MouseInfo.getPointerInfo();
            return pi == null ? null : pi.getLocation();
        } catch (Exception e) {
            return null;
        }
    }

    // короткая вспышка «нельзя» у курсора после неудачного броска
    private void flashNoDrop() {
        Point p = cursorScreen();
        if (p == null) return;
        setNoDrop(p);
        javax.swing.Timer t = new javax.swing.Timer(800, ev -> setNoDrop(null));
        t.setRepeats(false);
        t.start();
    }

    private void setNoDrop(Point screen) {
        boolean had = noDropScreen != null;
        if (!had && screen == null) return;
        noDropScreen = screen;
        if (videoStrip != null) videoStrip.repaint();
        if (audioStrip != null) audioStrip.repaint();
        if (overlayStrip != null) overlayStrip.repaint();
    }

    // общий рисунок «нельзя» — точка в экранных координатах, компонент переводит сам
    private void paintNoDrop(Graphics2D g2, JComponent comp) {
        Point sp = noDropScreen;
        if (sp == null || comp == null) return;
        Rectangle r = screenRect(comp);
        if (r == null || !r.contains(sp)) return;
        Graphics2D gg = (Graphics2D) g2.create();
        gg.setClip(0, 0, comp.getWidth(), comp.getHeight());
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int d = 8;
        int x = sp.x - r.x + 6;
        int y = sp.y - r.y + 6;
        if (y + d > comp.getHeight() - 2) y = comp.getHeight() - d - 2;
        if (y < 2) y = 2;
        if (x + d > comp.getWidth() - 2) x = Math.max(2, comp.getWidth() - d - 2);
        gg.setColor(new Color(0xFF, 0xFF, 0xFF, 195));
        gg.fillOval(x - 2, y - 2, d + 4, d + 4);
        gg.setColor(new Color(0xE0, 0x5B, 0x4A, 245));
        gg.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gg.drawOval(x, y, d, d);
        gg.drawLine(x + 2, y + d - 2, x + d - 2, y + 2);
        gg.dispose();
    }

    private static Rectangle screenRect(Component c) {
        if (c == null || !c.isShowing()) return null;
        if (c.getWidth() <= 0 || c.getHeight() <= 0) return null;
        try {
            Point p = c.getLocationOnScreen();
            return new Rectangle(p.x, p.y, c.getWidth(), c.getHeight());
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean inRectX(Rectangle r, Point p) {
        return r != null && p != null && p.x >= r.x && p.x < r.x + r.width;
    }

    // зона «наверх, на наложение»: от верхнего края дорожки наложения до линии-кнопки
    // (линия-кнопка = верх видеодорожки). Мышь пересекла кнопку — уже едем наверх.
    private boolean zoneOverOverlay(Point screen) {
        Rectangle ov = screenRect(overlayStrip);
        Rectangle vd = screenRect(videoStrip);
        if (ov == null || vd == null || screen == null) return false;
        if (!inRectX(ov, screen)) return false;
        return screen.y >= ov.y && screen.y <= vd.y;
    }

    // зона «вниз, на видео»: от линии-кнопки (низ наложения) до низа видеодорожки
    private boolean zoneOverVideo(Point screen) {
        Rectangle ov = screenRect(overlayStrip);
        Rectangle vd = screenRect(videoStrip);
        if (ov == null || vd == null || screen == null) return false;
        if (!inRectX(vd, screen)) return false;
        return screen.y >= ov.y + ov.height && screen.y <= vd.y + vd.height;
    }

    // фантом на «чужой» дорожке прямо во время переноса
    private void pollMove() {
        if (mvClip == null && mvText == null) {
            stopMovePoll();
            return;
        }
        applyMoveHover(pointerNow());
    }

    // пересчёт положения мыши: вызывается и таймером, и каждым drag-событием (без задержки)
    private void applyMoveHover(Point screen) {
        if ((mvClip == null && mvText == null) || screen == null) return;

        if (mvClip != null) {
            boolean overOther = zoneOverOverlay(screen);
            boolean overOwn = insideArea(videoStrip, localPoint(videoStrip, screen));
            if (overOther) {
                Point p = localPoint(overlayStrip, screen);
                double at = snapOverlayDropTime(overlayStrip.timeAtX(p.x),
                        Math.max(MIN_CLIP, mvClip.len()));
                double[] place = crossOverlayPlaceFor(mvClip, at);
                if (place != null) {
                    // фантом не должен вылезать на следующий блок
                    double end = place[1];
                    for (TextClip o : overlayClips) {
                        if (o.start > place[0] + 1e-6 && o.start < end) end = o.start;
                    }
                    overlayStrip.setDropPreview(place[0], end, false);
                    mvOverOverlay = true;
                    setNoDrop(null);
                } else {
                    overlayStrip.clearDropPreview();
                    mvOverOverlay = false;
                    setNoDrop(screen);   // места нет — рисуем «нельзя» у курсора
                }
            } else if (mvOverOverlay) {
                overlayStrip.clearDropPreview();
                overlayStrip.snapAt = -1;
                mvOverOverlay = false;
            }
            // фантом блока виден только когда мышь на своей дорожке;
            // на чужой — только зелёное место вставки, вне дорожек — вообще ничего
            boolean hideGhost = overOther || !overOwn;
            if (!overOther) setNoDrop(null);
            if (videoStrip != null && videoStrip.moveOutside != hideGhost) {
                videoStrip.moveOutside = hideGhost;
                videoStrip.repaint();
            }
            return;
        }

        boolean overOther = zoneOverVideo(screen) && mvText.isMedia();   // текст между дорожками не переносим
        boolean overOwn = insideArea(overlayStrip, localPoint(overlayStrip, screen));
        if (overOther) {
            Point p = localPoint(videoStrip, screen);
            List<Clip> l = videoClips;
            int idx = videoStrip.dropIndexAt(p.x);
            double len = Math.max(MIN_CLIP, mvText.len());
            // точно как при импорте: стык — палка, конец — фантом
            double at = idx >= l.size() ? trackTotal(l) : clipStart(l, l.get(idx));
            boolean phantom = idx >= l.size();
            videoStrip.setDropPreview(at, at + len, !phantom);
            mvOverVideo = true;
        } else if (mvOverVideo) {
            videoStrip.clearDropPreview();
            mvOverVideo = false;
        }
        boolean hideGhost = overOther || !overOwn;
        if (overlayStrip != null && overlayStrip.moveOutside != hideGhost) {
            overlayStrip.moveOutside = hideGhost;
            overlayStrip.repaint();
        }
    }

    // отпустили кнопку мыши — решаем, куда встал блок
    private void finishMove() {
        if (mvClip == null && mvText == null) {
            stopMovePoll();
            return;
        }
        Clip c = mvClip;
        TextClip t = mvText;
        mvClip = null;
        mvText = null;
        Point screen = pointerNow();
        stopMovePoll();

        if (c != null) {
            // блок аудио отпущен на своей дорожке: №1 — стыки как на видео, №2 — свободно
            if (audioStrip != null && (audioClips.contains(c) || audioBankOther.contains(c))
                    && insideArea(audioStrip, localPoint(audioStrip, screen))) {
                audioStrip.commitMove();
                return;
            }
            if (zoneOverOverlay(screen)) {
                Point po = localPoint(overlayStrip, screen);
                if (videoStrip != null) videoStrip.abortMoveState();
                double at = snapOverlayDropTime(overlayStrip.timeAtX(po.x),
                        Math.max(MIN_CLIP, c.len()));
                moveClipToOverlay(c, at);
                return;
            }
            if (insideArea(videoStrip, localPoint(videoStrip, screen))) {
                if (videoStrip != null) videoStrip.commitMove();
                return;
            }
            // отпустили вне дорожек — блок остаётся на месте
            if (videoStrip != null) videoStrip.abortMoveState();
            return;
        }

        if (t != null && t.isMedia() && zoneOverVideo(screen)) {
            Point pv = localPoint(videoStrip, screen);
            if (overlayStrip != null) overlayStrip.abortMoveState();
            moveTextToVideo(t, pv.x);
            return;
        }
        if (insideArea(overlayStrip, localPoint(overlayStrip, screen))) {
            if (overlayStrip != null) overlayStrip.commitMove();
            return;
        }
        if (overlayStrip != null) overlayStrip.abortMoveState();
    }

    // место на наложении для видео-блока: {start, end} или null
    private double[] crossOverlayPlaceFor(Clip c, double at) {
        if (c == null) return null;
        double len = Math.max(MIN_CLIP, c.len());
        // длина проекта считается и по наложениям, поэтому за конец блок не выйдет
        return overlayPlacement(at, len);
    }

    // липнем к краям блоков дорожек (видео и наложений) — и началом, и концом блока
    private double snapOverlayDropTime(double at, double len) {
        if (overlayStrip == null) return at;
        double s = overlayStrip.snapTime(at, null);
        double e = overlayStrip.snapTime(at + len, null);
        double dS = Math.abs(s - at);
        double dE = Math.abs(e - (at + len));
        if (dE > 1e-9 && dE < dS) {
            overlayStrip.snapAt = e;   // линия-подсказка в месте стыка
            return Math.max(0, e - len);
        }
        overlayStrip.snapAt = dS > 1e-9 ? s : -1;
        return Math.max(0, s);
    }

    // видео/фото с видеодорожки → на дорожку наложения
    private boolean moveClipToOverlay(Clip c, double at) {
        if (c == null || !videoClips.contains(c)) return false;
        double[] place = crossOverlayPlaceFor(c, at);
        if (place == null) return false;
        File src = c.srcFile != null ? c.srcFile : c.file;
        if (src == null) return false;

        double len = Math.max(MIN_CLIP, c.len());
        TextClip tc = new TextClip(place[0], place[0] + len, "");
        tc.image = src;
        tc.videoOverlay = !c.photo;
        // эффекты переезжают вместе с блоком
        tc.opacity = Math.max(0, Math.min(1, c.ovOpacity <= 0 ? 1.0 : c.ovOpacity));
        tc.size = c.ovSize;
        tc.rot = c.ovRot;
        tc.fullscreen = c.ovFullscreen && tc.size <= 0.0001;
        tc.cropX = c.cropX;
        tc.cropY = c.cropY;
        tc.cropW = c.cropW;
        tc.cropH = c.cropH;
        tc.speedApplied = Math.max(0.01, c.speedApplied);
        tc.fadeIn = Math.max(0, c.fadeInApplied);
        tc.fadeOut = Math.max(0, c.fadeOutApplied);
        tc.audioIn = Math.max(0, c.audioInApplied);
        tc.audioOut = Math.max(0, c.audioOutApplied);
        tc.volApplied = c.volApplied <= 0 ? 1.0 : c.volApplied;
        tc.audioOff = c.audioOff;

        if (playing) stopPlayback();
        pushUndo();   // перенос на другую дорожку — один шаг истории
        dropClip(videoClips, c);
        selection.remove(c);
        if (selectedClip == c) selectedClip = null;
        overlayClips.add(tc);
        activeTrack = 0;
        if (overlayCollapsed) {
            overlayCollapsed = false;
            applyOverlayCollapse();
        }
        cancelTextMode();
        if (overlayStrip != null) overlayStrip.select(tc);
        refreshTimeline();
        refreshOverlay();
        if (tc.isVideo()) {
            requestOverlayStripThumb(tc);
            requestOverlayVideoFrame(tc, 0);
        }
        return true;
    }

    // блок наложения → видео-блок
    private Clip clipFromOverlay(TextClip t) {
        if (t == null || t.image == null || !t.image.isFile()) return null;
        double len = Math.max(MIN_CLIP, t.len());
        boolean photo = !t.videoOverlay;
        Clip c = new Clip(t.image.getName(), t.image, 0, len);
        c.srcFile = t.image;
        c.srcStart = 0;
        c.srcEnd = len;
        c.photo = photo;
        c.cropX = t.cropX;
        c.cropY = t.cropY;
        c.cropW = t.cropW;
        c.cropH = t.cropH;
        // эффекты едут обратно вместе с блоком
        c.fadeInApplied = Math.max(0, t.fadeIn);
        c.fadeOutApplied = Math.max(0, t.fadeOut);
        c.audioInApplied = Math.max(0, t.audioIn);
        c.audioOutApplied = Math.max(0, t.audioOut);
        c.volApplied = t.volApplied <= 0 ? 1.0 : t.volApplied;
        c.audioOff = t.audioOff;
        c.ovOpacity = Math.max(0.01, Math.min(1, t.opacity <= 0 ? 1.0 : t.opacity));
        c.ovSize = t.size;
        c.ovRot = t.rot;
        c.ovFullscreen = t.fullscreen;
        if (photo) {
            try {
                c.thumb = ImageIO.read(t.image);
                c.thumbTried = true;
            } catch (Exception ignored) {
            }
            c.fileDur = len;
        } else {
            double sp = Math.max(0.01, t.speedApplied);
            c.speedApplied = sp;
            c.hasSpeed = Math.abs(sp - 1.0) > 0.005;
            c.srcEnd = len * sp;
            c.fileDur = 0;   // настоящую длину досчитаем в фоне
        }
        return c;
    }

    // --- Ctrl+C / Ctrl+V ---
    private static Point mouseOnScreen() {
        try {
            PointerInfo pi = MouseInfo.getPointerInfo();
            return pi == null ? null : pi.getLocation();
        } catch (Exception e) {
            return null;
        }
    }

    private Clip copyClipDeep(Clip s) {
        Clip c = new Clip(s.name, s.file, s.start, s.end);
        c.srcFile = s.srcFile;
        c.srcStart = s.srcStart;
        c.srcEnd = s.srcEnd;
        c.speed = s.speed;
        c.speedApplied = s.speedApplied;
        c.volApplied = s.volApplied;
        c.fileDur = s.fileDur;
        c.fadeInApplied = s.fadeInApplied;
        c.fadeOutApplied = s.fadeOutApplied;
        c.audioInApplied = s.audioInApplied;
        c.audioOutApplied = s.audioOutApplied;
        c.hasSpeed = s.hasSpeed;
        c.photo = s.photo;
        c.audioOff = s.audioOff;
        c.transitionAfter = s.transitionAfter;
        c.transitionAudio = s.transitionAudio;
        c.epic = s.epic;
        c.ovOpacity = s.ovOpacity;
        c.ovSize = s.ovSize;
        c.ovRot = s.ovRot;
        c.ovFullscreen = s.ovFullscreen;
        c.videoIn = s.videoIn;
        c.videoOut = s.videoOut;
        c.audioIn = s.audioIn;
        c.audioOut = s.audioOut;
        c.cropX = s.cropX;
        c.cropY = s.cropY;
        c.cropW = s.cropW;
        c.cropH = s.cropH;
        c.thumb = s.thumb;
        // нет картинки — нет и отметки «пробовали»: иначе блок навсегда остаётся без иконки
        c.thumbTried = s.thumb != null && s.thumbTried;
        c.freePos = false;
        c.pos = -1;
        c.headGap = 0;
        return c;
    }

    private TextClip copyTextDeep(TextClip s) {
        TextClip t = new TextClip(s.start, s.end, s.text);
        t.fadeIn = s.fadeIn;
        t.fadeOut = s.fadeOut;
        t.size = s.size;
        t.rot = s.rot;
        t.cx = s.cx;
        t.cy = s.cy;
        t.image = s.image;
        t.videoOverlay = s.videoOverlay;
        t.fullscreen = s.fullscreen;
        t.cropX = s.cropX;
        t.cropY = s.cropY;
        t.cropW = s.cropW;
        t.cropH = s.cropH;
        t.opacity = s.opacity;
        t.volApplied = s.volApplied;
        t.audioOff = s.audioOff;
        t.audioIn = s.audioIn;
        t.audioOut = s.audioOut;
        t.speedApplied = s.speedApplied;
        t.vidW = s.vidW;
        t.vidH = s.vidH;
        return t;
    }

    // Ctrl+C — копируем один блок: тот, что выделен (при двух выделениях — под мышью)
    private void copySelectedBlock() {
        // копировать можно ТОЛЬКО один блок: выделено больше — молчим
        java.util.LinkedHashSet<Object> picked = new java.util.LinkedHashSet<>();
        if (selectedClip != null
                && (videoClips.contains(selectedClip) || audioClips.contains(selectedClip))) {
            picked.add(selectedClip);
        }
        picked.addAll(selection);
        if (overlayStrip != null && !overlayCollapsed) picked.addAll(overlayStrip.selectedList());
        if (picked.size() > 1) return;

        Clip c = selectedClip;
        if (c == null && selection.size() == 1) c = selection.iterator().next();
        if (c != null && !videoClips.contains(c) && !audioClips.contains(c)) c = null;
        TextClip t = (overlayStrip != null && !overlayCollapsed) ? overlayStrip.selected() : null;

        if (c != null && t != null) {
            // оба выделены: клик по блоку снимает выделение наложения, значит наложение — свежее.
            // Берём его, только если мышь не на видеодорожке
            Point m = mouseOnScreen();
            boolean overVideo = m != null && insideArea(videoStrip, localPoint(videoStrip, m));
            if (overVideo) t = null;
            else c = null;
        }
        if (c != null) {
            cbClip = copyClipDeep(c);
            cbSrcClip = c;
            cbText = null;
            cbSrcText = null;
            return;
        }
        if (t != null) {
            cbText = copyTextDeep(t);
            cbSrcText = t;
            cbClip = null;
            cbSrcClip = null;
        }
    }

    // копия живёт вместе с оригиналом: изменил блок — изменилась и копия
    private void refreshCopySnapshots() {
        if (cbSrcClip != null
                && (videoClips.contains(cbSrcClip) || audioClips.contains(cbSrcClip)
                || audioBankOther.contains(cbSrcClip))) {
            cbClip = copyClipDeep(cbSrcClip);
        }
        if (cbSrcText != null && overlayClips.contains(cbSrcText)) {
            cbText = copyTextDeep(cbSrcText);
        }
    }

    // Ctrl+V — куда смотрит мышь, туда и вставляем
    private void pasteCopiedBlock() {
        if (cbClip == null && cbText == null) return;
        refreshCopySnapshots();
        Point m = mouseOnScreen();
        if (m == null) return;

        if (overlayStrip != null && !overlayCollapsed
                && insideArea(overlayStrip, localPoint(overlayStrip, m))) {
            Point p = localPoint(overlayStrip, m);
            pasteToOverlay(overlayStrip.timeAtX(p.x));
            return;
        }
        if (audioStrip != null && !audioCollapsed
                && insideArea(audioStrip, localPoint(audioStrip, m))) {
            Point p = localPoint(audioStrip, m);
            pasteToAudio(audioStrip.timeAtX(p.x));
            return;
        }
        if (videoStrip != null && insideArea(videoStrip, localPoint(videoStrip, m))) {
            pasteToVideo();
        }
    }

    // видео/1-я аудио — всегда в самый конец дорожки
    private void pasteToVideo() {
        Clip c = null;
        if (cbClip != null) c = copyClipDeep(cbClip);
        else if (cbText != null && cbText.isMedia()) c = clipFromOverlay(cbText);
        if (c == null) return;
        String n = (c.file == null ? "" : c.file.getName()).toLowerCase(Locale.ROOT);
        if (!isImageName(n) && !isVideoName(n)) return;   // звук на видеодорожку не кладём

        if (playing) stopPlayback();
        pushUndo();
        c.headGap = 0;
        c.freePos = false;
        c.pos = -1;
        c.transitionAfter = false;
        c.transitionAudio = false;
        videoClips.add(c);
        if (!croppedClip(c)) applyAutoCropIfNeeded(c);   // вертикаль + обрезка: блок без кропа режем под 9:16
        activeTrack = 0;
        selectedClip = c;
        selection.clear();
        if (overlayStrip != null) overlayStrip.clearSelection();
        ensureThumb(c);
        if (c.photo) bakePhoto(c);
        else ensureWav(c);
        refreshTimeline();
    }

    private void pasteToAudio(double at) {
        Clip c = null;
        if (cbClip != null) c = copyClipDeep(cbClip);
        else if (cbText != null && cbText.isVideo()) c = clipFromOverlay(cbText);
        if (c == null) return;
        c.name = audioNameFor(c.name);
        double len = Math.max(MIN_CLIP, c.len());

        if (playing) stopPlayback();
        if (audioBank == 2) {
            double[] place = audioFreePlace(null, Math.max(0, at), len);
            if (place == null) return;   // не влезает — тихо
            pushUndo();
            c.headGap = 0;
            c.freePos = true;
            c.pos = place[0];
            c.transitionAfter = false;
            c.transitionAudio = false;
            audioClips.add(c);
            audioClips.sort((x1, x2) -> Double.compare(x1.pos, x2.pos));
        } else {
            pushUndo();
            c.headGap = 0;
            c.freePos = false;
            c.pos = -1;
            c.transitionAfter = false;
            c.transitionAudio = false;
            audioClips.add(c);
        }
        activeTrack = 1;
        selectedClip = c;
        selection.clear();
        if (overlayStrip != null) overlayStrip.clearSelection();
        audioCollapsed = false;
        applyAudioCollapse();
        if (!c.photo) ensureWav(c);
        refreshTimeline();
    }

    private void pasteToOverlay(double at) {
        double len;
        if (cbText != null) len = Math.max(MIN_CLIP, cbText.len());
        else if (cbClip != null) len = Math.max(MIN_CLIP, cbClip.len());
        else return;
        double[] place = overlayPlacement(Math.max(0, at), len);
        if (place == null) return;   // не влезает — тихо

        if (cbText != null) {
            if (playing) stopPlayback();
            pushUndo();
            TextClip t = copyTextDeep(cbText);
            t.start = place[0];
            t.end = place[0] + len;
            overlayClips.add(t);
            if (overlayCollapsed) {
                overlayCollapsed = false;
                applyOverlayCollapse();
            }
            if (overlayStrip != null) overlayStrip.select(t);
            refreshTimeline();
            refreshOverlay();
            if (t.isVideo()) {
                requestOverlayStripThumb(t);
                requestOverlayVideoFrame(t, 0);
            }
            return;
        }

        // клип → медиа-наложение (только картинка/видео)
        File src = cbClip.srcFile != null ? cbClip.srcFile : cbClip.file;
        if (src == null) return;
        String n = src.getName().toLowerCase(Locale.ROOT);
        boolean vid = isVideoName(n);
        if (!vid && !isImageName(n)) return;

        if (playing) stopPlayback();
        pushUndo();
        TextClip tc = new TextClip(place[0], place[0] + len, "");
        tc.image = src;
        tc.videoOverlay = vid;
        tc.opacity = Math.max(0, Math.min(1, cbClip.ovOpacity <= 0 ? 1.0 : cbClip.ovOpacity));
        tc.size = cbClip.ovSize;
        tc.rot = cbClip.ovRot;
        tc.fullscreen = cbClip.ovFullscreen && tc.size <= 0.0001;
        tc.cropX = cbClip.cropX;
        tc.cropY = cbClip.cropY;
        tc.cropW = cbClip.cropW;
        tc.cropH = cbClip.cropH;
        tc.speedApplied = Math.max(0.01, cbClip.speedApplied);
        tc.fadeIn = Math.max(0, cbClip.fadeInApplied);
        tc.fadeOut = Math.max(0, cbClip.fadeOutApplied);
        tc.audioIn = Math.max(0, cbClip.audioInApplied);
        tc.audioOut = Math.max(0, cbClip.audioOutApplied);
        tc.volApplied = cbClip.volApplied <= 0 ? 1.0 : cbClip.volApplied;
        tc.audioOff = cbClip.audioOff;
        overlayClips.add(tc);
        if (overlayCollapsed) {
            overlayCollapsed = false;
            applyOverlayCollapse();
        }
        if (overlayStrip != null) overlayStrip.select(tc);
        refreshTimeline();
        refreshOverlay();
        if (tc.isVideo()) {
            requestOverlayStripThumb(tc);
            requestOverlayVideoFrame(tc, 0);
        }
    }

    private boolean moveTextToVideo(TextClip t, int x) {
        if (t == null || !overlayClips.contains(t) || videoStrip == null) return false;
        Clip c = clipFromOverlay(t);
        if (c == null) return false;
        if (playing) stopPlayback();
        pushUndo();   // перенос на видео — один шаг истории

        int idx = videoStrip.dropIndexAt(x);
        if (idx < 0) idx = 0;
        if (idx > videoClips.size()) idx = videoClips.size();
        overlayClips.remove(t);
        if (fullscreenLock == t) fullscreenLock = null;
        if (idx > 0) videoClips.get(idx - 1).transitionAfter = false;
        videoClips.add(idx, c);
        if (!croppedClip(c)) applyAutoCropIfNeeded(c);   // вертикаль + обрезка: блок без кропа режем под 9:16

        activeTrack = 0;
        selectedClip = c;
        selection.clear();
        if (overlayStrip != null) overlayStrip.clearSelection();
        ensureThumb(c);
        if (c.photo) bakePhoto(c);
        else {
            ensureWav(c);
            probeFileDurAsync(c);
        }
        refreshTimeline();
        refreshOverlay();
        return true;
    }

    private void probeFileDurAsync(final Clip c) {
        if (c == null || c.photo || c.file == null) return;
        final String dir = resolveFfmpegDir();
        if (dir == null) return;
        Thread th = new Thread(() -> {
            double d = probeDuration(c.file, dir);
            if (d > 0) c.fileDur = d;
            SwingUtilities.invokeLater(() -> finishPendingAutoCrop(c));
        });
        th.setDaemon(true);
        th.start();
    }

    // ==================== ПРОКСИ-ВОСПРОИЗВЕДЕНИЕ ====================
    // Один раз собираем маленький mp4 на блок (обрезка + скорость уже в нём), и плеер
    // играет его вместо исходника: плей/пауза и скрабы без рывков.
    private static String proxyPathTag(File f) {
        String p = f == null ? "" : f.getAbsolutePath();
        return Long.toHexString(Math.abs((long) p.hashCode()));
    }

    // ключ прокси: файл + границы + скорость + кроп блока + формат проекта.
    // Кроп и формат в ключе — чтобы после обрезки/смены формата заливка пересобралась под блок
    private String proxyKey(File f, double srcStart, double srcEnd, double speed,
                            double cropX, double cropY, double cropW, double cropH, String fmt) {
        String p = f == null ? "" : f.getAbsolutePath();
        long mt = f == null ? 0 : f.lastModified();
        long sz = f == null ? 0 : f.length();
        long h = (p + "|" + mt + "|" + sz + "|" + Math.round(srcStart * 1000) + "|"
                + Math.round(srcEnd * 1000) + "|" + Math.round(Math.max(0.01, speed) * 1000)
                + "|" + Math.round(cropX * 10000) + "|" + Math.round(cropY * 10000)
                + "|" + Math.round(cropW * 10000) + "|" + Math.round(cropH * 10000)
                + "|" + fmt).hashCode();
        // префикс = файл, хвост = параметры: по префиксу находим устаревшие версии
        return proxyPathTag(f) + "_" + Long.toHexString(Math.abs(h));
    }

    // прокси видео-наложения: без кропа и без формата проекта — просто уменьшенный исходник
    private String proxyKey(File f, double srcStart, double srcEnd, double speed) {
        return proxyKey(f, srcStart, srcEnd, speed, 0, 0, 1, 1, "");
    }

    private String clipProxyKey(Clip c, File src, double s0, double s1, double speed) {
        String fmt = verticalProject ? (verticalCrop ? "v9c" : "v9f") : "h16f";
        return proxyKey(src, s0, s1, speed, c.cropX, c.cropY, c.cropW, c.cropH, fmt);
    }

    private static File proxyFileFor(String key) {
        File f = new File(DIR_PROXY, key + ".mp4");
        return (f.isFile() && f.length() > 1024) ? f : null;
    }

    // готовый прокси блока видео-дорожки — без оглядки на то, включён ли прокси-плей
    private File proxyReady(Clip c) {
        if (c == null || c.photo || c.file == null) return null;
        File src = c.srcFile != null ? c.srcFile : c.file;
        double s0 = Math.max(0, c.srcStart);
        double s1 = c.srcEnd > s0 ? c.srcEnd : s0 + Math.max(MIN_CLIP, c.len());
        return proxyFileFor(clipProxyKey(c, src, s0, s1, c.speedApplied));
    }

    // готовый прокси видео на наложении — тоже без оглядки на переключатель
    private File proxyReady(TextClip t) {
        if (t == null || !t.isVideo() || t.image == null) return null;
        double sp = Math.max(0.01, t.speedApplied);
        return proxyFileFor(proxyKey(t.image, 0, Math.max(MIN_CLIP, t.len()) * sp, sp));
    }

    // прокси для плея: только если прокси-плей включён
    private File proxyFor(Clip c) {
        if (proxyPlayOff) return null;   // Ctrl+Shift+O: играем от исходников
        return proxyReady(c);
    }

    // прокси для плея (видео на наложении): только если прокси-плей включён
    private File proxyFor(TextClip t) {
        if (proxyPlayOff) return null;
        return proxyReady(t);
    }

    private void setBusyText(String txt) {
        if (busyLabel != null) busyLabel.setText(txt);
    }

    // Ctrl+Shift+P / кнопка 🔁 — собрать (или обновить) прокси всех блоков
    private volatile boolean proxyBuilding = false;
    private volatile boolean proxyCanceled = false;
    private volatile boolean proxyPlayOff = true;   // по умолчанию прокси-плей выключен — включается только вручную
    private JButton proxyBtnRef;
    private ProxyIcon proxyIconRef;

    // стрелка прокси-плея, нарисованная вручную (в шрифтах символа ↻ нет — был квадратик)
    private static final class ProxyIcon implements Icon {
        private Color color;

        ProxyIcon(Color c) { color = c; }

        void setColor(Color c) { color = c; }

        public int getIconWidth() { return 16; }

        public int getIconHeight() { return 16; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // круг с разрывом справа
            g2.drawArc(x + 2, y + 3, 11, 11, 100, 260);
            // наконечник стрелки
            Polygon head = new Polygon();
            head.addPoint(x + 13, y + 4);
            head.addPoint(x + 11, y + 9);
            head.addPoint(x + 15, y + 9);
            g2.fillPolygon(head);
            g2.dispose();
        }
    }

    // Состояния прокси-плея:
    //   серая стрелка  — в проекте нет видео-блоков, включать нечего (пустой проект);
    //   красная        — выключен, играем исходники через ffmpeg;
    //   оранжевая      — включён, но проект менялся: часть прокси устарела/не собрана;
    //   зелёная        — включён, все прокси на месте.
    private static final int PX_IDLE = 0;
    private static final int PX_OFF = 1;
    private static final int PX_STALE = 2;
    private static final int PX_ON = 3;
    private Timer proxyStateTimer;

    // есть ли на что собирать прокси: видео на дорожке или видео на наложении
    private boolean proxyHasTargets() {
        for (Clip c : videoClips) {
            if (!c.photo && c.file != null) return true;
        }
        for (TextClip t : overlayClips) {
            if (t.isVideo() && t.image != null) return true;
        }
        return false;
    }

    // сколько блоков ещё без прокси
    private int proxyMissingCount() {
        int miss = 0;
        for (Clip c : videoClips) {
            if (!c.photo && c.file != null && proxyReady(c) == null) miss++;
        }
        for (TextClip t : overlayClips) {
            if (t.isVideo() && t.image != null && proxyReady(t) == null) miss++;
        }
        return miss;
    }

    // Ctrl+Shift+O / клик по ↻ — переключатель.
    // Клавиши строго по смыслу: O — выключить, P — включить (и дособрать прокси).
    private void toggleProxyPlayback() {
        setProxyPlayback(proxyPlayOff);
    }

    private void setProxyPlayback(boolean on) {
        if (on && !proxyHasTargets()) {   // пустой проект: включать нечего
            updateProxyBtnState();
            return;
        }
        boolean changed = proxyPlayOff != !on;
        proxyPlayOff = !on;
        updateProxyBtnState();
        if (changed) {
            invalidateScrub();   // следующий кадр и скрабы пойдут уже по новому способу
            restartStreamForProxy();   // переключение на лету: звук не рвётся, кадр может моргнуть
            grabStill(playheadVideo);   // кадр перерисовываем сразу: с заливкой/без неё
            if (previewArea != null) previewArea.repaint();
        }
        // включили, а чего-то не хватает (новый блок, поменяли обрезку/скорость) — дособерём
        if (on && proxyMissingCount() > 0) buildProxies();
    }

    // перезапуск текущего потока превью (прокси включили/выключили во время плея)
    private void restartStreamForProxy() {
        if (!playing || stream == null) return;
        Clip c = stream.curClip();
        if (c == null || c.photo || c.file == null) return;
        double local = playheadVideo - clipStart(videoClips, c);
        if (local < 0 || local >= c.len()) return;
        stream.start(c, local);
    }

    // состояние стрелки прямо сейчас
    private int proxyState() {
        if (!proxyHasTargets()) return PX_IDLE;
        if (proxyPlayOff) return PX_OFF;
        return proxyMissingCount() == 0 ? PX_ON : PX_STALE;
    }

    private void updateProxyBtnState() {
        if (proxyBtnRef == null) return;
        // пустой проект: прокси-плей не может быть включён
        if (!proxyHasTargets() && !proxyPlayOff) proxyPlayOff = true;
        int st = proxyState();
        if (proxyIconRef != null) {
            proxyIconRef.setColor(st == PX_ON ? GREEN
                    : st == PX_STALE ? ORANGE
                    : st == PX_OFF ? RED : PROXY_IDLE);
            proxyBtnRef.repaint();
        }
        String tip;
        if (st == PX_IDLE) {
            tip = T("Proxy playback: no video blocks in the project yet (the arrow is grey)",
                    "Прокси-плей: в проекте ещё нет видео-блоков (стрелка серая)");
        } else if (st == PX_OFF) {
            tip = T("Proxy playback OFF (the arrow is red) — Ctrl+Shift+P turns it on",
                    "Прокси-плей ВЫКЛЮЧЕН (стрелка красная) — Ctrl+Shift+P включает");
        } else if (st == PX_STALE) {
            tip = T("Proxy playback ON, but the project has changed (the arrow is orange) — Ctrl+Shift+P rebuilds the proxies",
                    "Прокси-плей ВКЛЮЧЁН, но проект менялся (стрелка оранжевая) — Ctrl+Shift+P обновит прокси");
        } else {
            tip = T("Proxy playback ON (the arrow is green) — Ctrl+Shift+O turns it off",
                    "Прокси-плей ВКЛЮЧЁН (стрелка зелёная) — Ctrl+Shift+O выключает");
        }
        if (!tip.equals(proxyBtnRef.getToolTipText())) proxyBtnRef.setToolTipText(tip);
    }

    // правки идут пачками — состояние стрелки пересчитываем чуть позже, один раз
    private void scheduleProxyStateCheck() {
        if (proxyStateTimer == null) {
            proxyStateTimer = new Timer(150, e -> updateProxyBtnState());
            proxyStateTimer.setRepeats(false);
        }
        if (!proxyStateTimer.isRunning()) proxyStateTimer.start();
    }

    private void buildProxies() {
        buildProxies(false);
    }

    // silent = фоновая доготовка (например, сразу после рендера):
    // без плашки «Пре-рендер…», чтобы её не путали с самим рендером
    private void buildProxies(boolean silent) {
        if (rendering || proxyBuilding) return;
        final String dir = resolveFfmpegDir();
        if (dir == null) return;

        final List<Clip> vids = new ArrayList<>();
        for (Clip c : videoClips) {
            if (!c.photo && c.file != null) vids.add(c);
        }
        final List<TextClip> ovs = new ArrayList<>();
        for (TextClip t : overlayClips) {
            if (t.isVideo()) ovs.add(t);
        }
        if (vids.isEmpty() && ovs.isEmpty()) {
            updateProxyBtnState();   // собирать нечего — стрелка не зелёная
            return;
        }

        proxyCanceled = false;
        bakeCanceled = false;   // «Отмена» в плашке гасит и пре-рендер
        proxyBuilding = true;
        if (!silent) {
            pausePlaybackKeepFrame();   // пауза настоящая: кадр остаётся, новый не запрашиваем
            showBusy(T("Pre-render…", "Пре-рендер…"));
        }
        new Thread(() -> {
            try {
                java.util.Set<String> needed = new java.util.HashSet<>();
                int total = vids.size() + ovs.size();
                int n = 0;
                for (Clip c : vids) {
                    if (proxyCanceled || bakeCanceled) break;
                    n++;
                    final String txt = T("Pre-render… ", "Пре-рендер… ") + n + "/" + total;
                    SwingUtilities.invokeLater(() -> setBusyText(txt));
                    File src = c.srcFile != null ? c.srcFile : c.file;
                    double s0 = Math.max(0, c.srcStart);
                    double s1 = c.srcEnd > s0 ? c.srcEnd : s0 + Math.max(MIN_CLIP, c.len());
                    double sp = Math.max(0.01, c.speedApplied);
                    String key = clipProxyKey(c, src, s0, s1, sp);
                    needed.add(key);
                    setBusyProgress((int) Math.round((n - 1) * 100.0 / Math.max(1, total)));
                    makeProxy(dir, src, s0, s1, sp, key, n, total, c);
                }
                for (TextClip t : ovs) {
                    if (proxyCanceled || bakeCanceled) break;
                    n++;
                    final String txt = T("Pre-render… ", "Пре-рендер… ") + n + "/" + total;
                    SwingUtilities.invokeLater(() -> setBusyText(txt));
                    double sp = Math.max(0.01, t.speedApplied);
                    double s1 = Math.max(MIN_CLIP, t.len()) * sp;
                    String key = proxyKey(t.image, 0, s1, sp);
                    needed.add(key);
                    setBusyProgress((int) Math.round((n - 1) * 100.0 / Math.max(1, total)));
                    makeProxy(dir, t.image, 0, s1, sp, key, n, total, null);
                }
                if (!proxyCanceled && !bakeCanceled) cleanStaleProxies(needed);
            } finally {
                proxyBuilding = false;
                SwingUtilities.invokeLater(() -> {
                    if (!silent) hideBusy();
                    invalidateScrub();   // скраб теперь пойдёт по прокси, кадр не трогаем
                    restartStreamForProxy();   // и плей тоже — без паузы
                    grabStill(playheadVideo);   // свежий кадр уже с заливкой
                    updateProxyBtnState();   // всё собралось — стрелка станет зелёной
                });
            }
        }).start();
    }

    // устаревшие прокси текущего проекта удаляем: блок изменился — старая версия не нужна
    private void cleanStaleProxies(java.util.Set<String> needed) {
        try {
            File[] files = new File(DIR_PROXY).listFiles();
            if (files == null) return;
            java.util.Set<String> tags = new java.util.HashSet<>();
            for (String k : needed) {
                int i = k.indexOf('_');
                if (i > 0) tags.add(k.substring(0, i));
            }
            for (File f : files) {
                String n = f.getName();
                if (n.endsWith(".tmp.mp4")) {
                    f.delete();   // недоделанные не храним
                    continue;
                }
                if (!n.endsWith(".mp4")) continue;
                String base = n.substring(0, n.length() - 4);
                int i = base.indexOf('_');
                if (i <= 0) continue;
                String tag = base.substring(0, i);
                if (tags.contains(tag) && !needed.contains(base)) f.delete();
            }
        } catch (Exception ignored) {
        }
    }

    private void makeProxy(String dir, File file, double s0, double s1, double speed, String key,
                           int pn, int pall, Clip clip) {
        File tmp = null;
        try {
            if (proxyCanceled || bakeCanceled) return;
            if (file == null || !file.isFile()) return;
            File out = new File(DIR_PROXY, key + ".mp4");
            if (out.isFile() && out.length() > 1024) return;   // уже готов — не трогаем
            new File(DIR_PROXY).mkdirs();
            tmp = new File(DIR_PROXY, key + ".tmp.mp4");

            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-ss");
            cmd.add(fmtNum(Math.max(0, s0)));
            cmd.add("-t");
            cmd.add(fmtNum(Math.max(MIN_CLIP, s1 - s0)));
            cmd.add("-i");
            cmd.add(file.getAbsolutePath());
            cmd.add("-an");
            StringBuilder vf = new StringBuilder();
            if (clip != null) {
                // прокси видео-блока — это готовый кадр проекта: кроп блока + заливка/вписывание
                // (после включения прокси-плея заливка видна и в превью)
                int pw = proxyW(), ph = proxyH();
                if (croppedClip(clip)) vf.append(cropFilter(clip)).append(',');
                if (fillNeeded(clip, file, dir, pw / (double) ph)) {
                    int sw = Math.max(2, ((pw / 8) / 2) * 2);
                    int sh = Math.max(2, ((ph / 8) / 2) * 2);
                    vf.append("split=2[bgs][fgs];");
                    vf.append("[bgs]scale=").append(pw).append(":").append(ph)
                            .append(":force_original_aspect_ratio=increase,crop=").append(pw).append(":").append(ph)
                            .append(",scale=").append(sw).append(":").append(sh).append(":flags=area,gblur=sigma=3")
                            .append(",scale=").append(pw).append(":").append(ph).append(":flags=bilinear[bgb];");
                    vf.append("[fgs]scale=").append(pw).append(":").append(ph)
                            .append(":force_original_aspect_ratio=decrease:force_divisible_by=2[fgc];");
                    vf.append("[bgb][fgc]overlay=(W-w)/2:(H-h)/2,setsar=1");
                } else {
                    vf.append("scale=").append(pw).append(":").append(ph)
                            .append(":force_original_aspect_ratio=increase,crop=").append(pw).append(":").append(ph)
                            .append(",setsar=1");
                }
            } else {
                vf.append("scale=w='min(960,iw)':h='min(540,ih)':force_original_aspect_ratio=decrease,");
                vf.append("scale=trunc(iw/2)*2:trunc(ih/2)*2");
            }
            if (Math.abs(speed - 1.0) > 0.001) vf.append(",setpts=PTS/").append(fmtNum(speed));
            vf.append(",fps=30");
            cmd.add("-vf");
            cmd.add(vf.toString());
            cmd.add("-c:v");
            cmd.add("libx264");
            cmd.add("-preset");
            cmd.add("veryfast");
            cmd.add("-crf");
            cmd.add("23");
            cmd.add("-pix_fmt");
            cmd.add("yuv420p");
            cmd.add("-movflags");
            cmd.add("+faststart");
            cmd.add("-threads");
            cmd.add(String.valueOf(Math.max(2, WORK_CORES)));
            cmd.add("-progress");
            cmd.add("pipe:1");
            cmd.add("-nostats");
            cmd.add(tmp.getAbsolutePath());

            final double total = Math.max(MIN_CLIP, s1 - s0) / Math.max(0.01, speed);
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            bakeProc = p;
            StringBuilder log = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (proxyCanceled || bakeCanceled) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        break;
                    }
                    log.append(line).append('\n');
                    if (log.length() > 2000) log.delete(0, log.length() - 1000);
                    int k = line.indexOf("out_time_us=");
                    if (k >= 0 && total > 0) {
                        try {
                            double us = Double.parseDouble(line.substring(k + 12).trim());
                            double frac = Math.min(1.0, us / 1000000.0 / total);
                            setBusyProgress((int) Math.round(
                                    ((pn - 1) + frac) / Math.max(1, pall) * 100));
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
            p.waitFor();
            bakeProc = null;
            if (proxyCanceled || bakeCanceled) {
                tmp.delete();   // недоделанный не храним; готовые остаются на месте
                return;
            }
            if (tmp.isFile() && tmp.length() > 1024) {
                Files.move(tmp.toPath(), out.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } else {
                tmp.delete();
            }
        } catch (Exception ignored) {
            if (tmp != null) tmp.delete();
        }
    }

    // один слушатель на дорожку: подсветка плашки + превью места вставки
    private void installDropFeedback(JComponent strip, JLabel label, final int kind) {
        if (strip == null) return;
        DropTarget dt = strip.getDropTarget();
        if (dt == null) return;
        try {
            dt.addDropTargetListener(new DropTargetAdapter() {
                @Override
                public void dragEnter(DropTargetDragEvent e) {
                    probeDropLen(e.getTransferable());
                    boolean ok = dropPrevFile != null && acceptsOnTrack(dropPrevFile, kind);
                    if (label != null) label.setBackground(ok ? PANEL_HOVER : PANEL);
                }

                @Override
                public void dragOver(DropTargetDragEvent e) {
                    // на чужую дорожку ничего не предлагаем — проверяем файл прямо сейчас
                    File cur = firstFileOf(e.getTransferable());
                    if (cur == null || !acceptsOnTrack(cur, kind)) {
                        clearStripPreview(strip);
                        setNoDrop(null);
                        return;
                    }
                    // на наложении ждём реальную длину — иначе фантом мелькнёт там, где нельзя
                    if (kind == 2 && !dropLenKnown) {
                        clearStripPreview(strip);
                        return;
                    }
                    dropPrevX = e.getLocation().x;
                    dropPrevStrip = strip;
                    dropPrevKind = kind;
                    refreshDropPreview();
                }

                @Override
                public void dragExit(DropTargetEvent e) {
                    if (label != null) label.setBackground(PANEL);
                    clearStripPreview(strip);
                    resetDropState();
                }

                @Override
                public void drop(DropTargetDropEvent e) {
                    if (label != null) label.setBackground(PANEL);
                    clearStripPreview(strip);
                    resetDropState();
                }
            });
        } catch (Exception ignored) {
        }
    }

    private void toggleOverlayTrack() {
        overlayCollapsed = !overlayCollapsed;
        applyOverlayCollapse();
    }

    private void applyOverlayCollapse() {
        if (overlayRow == null) return;
        overlayRow.setVisible(!overlayCollapsed);
        if (overlayToggle != null) {
            overlayToggle.setText(overlayCollapsed
                    ? T("Overlay track ▼", "Дорожка-наложение ▼")
                    : T("Overlay track ▲", "Дорожка-наложение ▲"));
        }
        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }
    }

    private JPanel buildTrackRow(boolean video) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LINE));

        String text = video
                ? T("<html><div style='text-align:center;'>Video<br>(photo)<br>Track</div></html>",
                        "<html><div style='text-align:center;'>Видео<br>(фото)<br>Дорожка</div></html>")
                : T("<html><div style='text-align:center;'>Audio<br>Track</div></html>",
                        "<html><div style='text-align:center;'>Аудио<br>Дорожка</div></html>");

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(PANEL);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setPreferredSize(new Dimension(95, 0));
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, LINE));

        TrackStrip strip = new TrackStrip(video);
        if (video) {
            videoStrip = strip;
        } else {
            audioStrip = strip;
        }

        row.add(label, BorderLayout.WEST);
        row.add(strip, BorderLayout.CENTER);
        if (video) {
            videoTrackLabel = label;
        } else {
            audioTrackLabel = label;
            // под ярлыком аудиодорожки — кнопка-переключатель 1/2 (места на две дорожки нет)
            label.setBorder(BorderFactory.createEmptyBorder());
            audioBankBtn = flat("№1", GRAY_BTN, TEXT, 95, 19);
            audioBankBtn.setFont(new Font("Segoe UI", Font.BOLD, 10));
            audioBankBtn.setToolTipText(T("Switch the audio track 1 / 2 (key 1 or 2)",
                    "Переключить аудиодорожку 1 / 2 (клавиша 1 или 2)"));
            audioBankBtn.addActionListener(e -> switchAudioBank(audioBank == 1 ? 2 : 1));
            JPanel left = new JPanel(new BorderLayout());
            left.setOpaque(false);
            left.setPreferredSize(new Dimension(95, 0));
            left.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, LINE));
            left.add(label, BorderLayout.CENTER);
            left.add(audioBankBtn, BorderLayout.SOUTH);
            row.remove(label);
            row.add(left, BorderLayout.WEST);
            applyAudioBankUi();   // сразу показываем номер и цвет открытой дорожки
        }
        return row;
    }

    // Переключатель аудиодорожки 1/2: открыта всегда одна, вторая ждёт в audioBankOther.
    // Блоки и всё, что на них есть, переезжают вместе с набором — ничего не теряется.
    private void switchAudioBank(int n) {
        if (rendering || UI_LOCKED) return;
        if (micRecording) return;   // во время записи дорожку не переключаем
        if (n != 1 && n != 2) return;
        if (n != audioBank) {
            // плей не тормозим: звук открытого набора замолкает сам, новый подхватывается на лету
            List<Clip> tmp = new ArrayList<>(audioClips);
            audioClips.clear();
            audioClips.addAll(audioBankOther);
            audioBankOther.clear();
            audioBankOther.addAll(tmp);
            audioBank = n;
            normalizeFreeBank();   // набор №2 всегда свободный — флаги доводим сразу
            selection.clear();
            selectedClip = null;
            if (audioStrip != null) {
                audioStrip.hoverClip = null;
                audioStrip.repaint();
            }
            // историю undo НЕ чистим: снапшоты хранят оба набора аудио и номер
            // открытой дорожки, поэтому откат после переключения работает
        }
        applyAudioBankUi();
        if (playing) {
            // плей идёт: есть куда играть — палочка встаёт на место воспроизведения
            // и едет дальше синхронно, нет — замирает на конце дорожки
            playheadAudio = Math.min(playTime, audioPlayheadMax());
        } else {
            playheadAudio = Math.min(playheadAudio, audioPlayheadMax());
        }
        if (timelineBar != null) timelineBar.repaint();
        if (rootPanel != null) rootPanel.revalidate();
        if (rootPanel != null) rootPanel.repaint();
    }

    private void applyAudioBankUi() {
        if (audioBankBtn != null) {
            audioBankBtn.setText(audioBank == 1 ? "№1" : "№2");
        }
        if (audioTrackLabel == null) return;
        String text = audioBank == 1
                ? T("<html><div style='text-align:center;'>Audio<br>Track<br><b>1</b></div></html>",
                        "<html><div style='text-align:center;'>Аудио<br>дорожка<br><b>1</b></div></html>")
                : T("<html><div style='text-align:center;'>Audio<br>Track<br><b>2</b></div></html>",
                        "<html><div style='text-align:center;'>Аудио<br>дорожка<br><b>2</b></div></html>");
        audioTrackLabel.setText(text);
        audioTrackLabel.setBackground(audioBank == 1 ? PANEL : BANK2_BG);
        audioTrackLabel.setForeground(audioBank == 1 ? TEXT : BANK2_FG);
        audioTrackLabel.repaint();
    }

    // ---------- микрофон: пишем со встроенного драйвера Windows, без обработки ----------
    private void toggleMic() {
        if (!projectOpen) return;   // стартовый экран — записывать некуда
        if (micRecording) stopMicRecording(true);
        else startMicRecording();
    }

    private void showMicError(String msg) {
        showNote(T("Microphone", "Микрофон"), msg, RED);
    }

    private void startMicRecording() {
        if (rendering || UI_LOCKED) return;
        loadMicDevice();
        javax.sound.sampled.TargetDataLine line = openMicLine();
        if (line == null) {
            showMicError(T("Could not open the recording device: ", "Не удалось открыть устройство записи: ")
                    + (micMixer != null ? micMixer.getName() : T("system default", "по умолчанию"))
                    + T("\nPick another one in the «Mic» block.", "\nВыбери другое в блоке «Микрофон»."));
            return;
        }
        javax.sound.sampled.AudioFormat fmt = micFormat;
        micFormat = fmt;
        micLine = line;
        micBuf = new ByteArrayOutputStream(1 << 20);
        if (audioFreeBank()) {
            // дорожка №2 свободная: пишем с любого свободного места (с плейхеда)
            double lim = audioFreeLimit();
            double want = Math.max(0, Math.min(playheadAudio, Math.max(0, lim - MIN_CLIP)));
            micStart = nextFreeAudioSpot(want);
        } else {
            micStart = trackTotal(audioClips);
        }
        micGhostEnd = 0;
        double projEnd = timelineTotal();
        micLimit = projEnd > micStart + 0.05 ? projEnd : -1;   // дальше — конец проекта
        micRecording = true;
        micLen = 0;
        micStartMs = System.currentTimeMillis();
        if (micBtn != null) micBtn.setActive(true);
        if (audioCollapsed) {
            audioCollapsed = false;
            applyAudioCollapse();
        }
        if (audioStrip != null) audioStrip.viewLock = null;
        playheadAudio = micStart;
        // плей не рушим: если играло — оно просто поедет от точки записи
        if (playing) {
            playTime = micStart;
            lastTickNanos = System.nanoTime();
        }
        final javax.sound.sampled.TargetDataLine fl = line;
        Thread th = new Thread(() -> {
            byte[] buf = new byte[4096];
            try {
                while (micRecording) {
                    int n = fl.read(buf, 0, buf.length);
                    if (n > 0) micBuf.write(buf, 0, n);
                }
            } catch (Exception ignored) {
            }
        }, "mic-record");
        th.setDaemon(true);
        th.start();
        micTimer = new Timer(60, e -> {
            if (!micRecording) return;
            micLen = micBuf.size()
                    / (double) Math.max(1, (int) micFormat.getFrameRate() * micFormat.getFrameSize());
            playheadAudio = micStart + micLen;
            // в паузе плейхед всё равно идёт вместе с записью
            if (!playing) applyPlayTime(Math.min(recPos(), Math.max(0, timelineTotal())));
            updateMicDialogState();
            if (micLimit > 0 && micStart + micLen >= micLimit - 0.02) {
                micLen = Math.max(0, micLimit - micStart);
                stopMicRecording(true);
                return;
            }
            repaintTimeline();
        });
        micTimer.start();
        repaintTimeline();
    }

    // позиция записи «сейчас» — по часам, чтобы превью шло плавно, а не рывками по 60 мс
    private double recPos() {
        if (!micRecording) return playheadAudio;
        double p = micStart + Math.max(0, (System.currentTimeMillis() - micStartMs) / 1000.0);
        if (micLimit > 0) p = Math.min(p, micLimit);
        return p;
    }

    private void stopMicRecording(boolean save) {
        if (!micRecording) return;
        micRecording = false;
        if (micTimer != null) {
            micTimer.stop();
            micTimer = null;
        }
        try {
            if (micLine != null) {
                micLine.stop();
                micLine.close();
            }
        } catch (Exception ignored) {
        }
        if (micBtn != null) micBtn.setActive(false);
        final byte[] data = micBuf != null ? micBuf.toByteArray() : new byte[0];
        final javax.sound.sampled.AudioFormat fmt = micFormat;
        micLine = null;
        micBuf = null;
        double len = 0;
        if (fmt != null && fmt.getFrameSize() > 0) {
            len = data.length / (double) (fmt.getFrameRate() * fmt.getFrameSize());
        }
        micLen = 0;
        updateMicDialogState();
        if (!save || data.length == 0 || len < MIN_CLIP) {
            if (!save) {
                // отмена: палочка остаётся там, где оборвалась запись, и висит в пустоте
                playheadAudio = micStart + len;
                micGhostEnd = Math.max(micGhostEnd, playheadAudio);
            }
            repaintTimeline();
            return;
        }

        File dir = new File(DIR_MIC);
        dir.mkdirs();
        File wav = new File(dir, "mic_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".wav");
        try {
            javax.sound.sampled.AudioInputStream ais = new javax.sound.sampled.AudioInputStream(
                    new ByteArrayInputStream(data), fmt,
                    data.length / Math.max(1, fmt.getFrameSize()));
            javax.sound.sampled.AudioSystem.write(ais,
                    javax.sound.sampled.AudioFileFormat.Type.WAVE, wav);
        } catch (Exception ex) {
            showMicError(T("Could not save the recording:\n" + ex.getMessage(),
                    "Не удалось сохранить запись:\n" + ex.getMessage()));
            repaintTimeline();
            return;
        }

        pushUndo();
        Clip c = new Clip(wav.getName(), wav, 0, len);
        c.fileDur = len;
        c.speedApplied = 1.0;
        c.volApplied = 1.0;
        c.srcFile = wav;
        c.srcStart = 0;
        c.srcEnd = len;
        c.freePos = audioFreeBank();   // на дорожке №2 дубль встаёт туда, где писали
        c.pos = micStart;
        audioClips.add(c);
        wavCache.put(wavKey(c), wav);   // готовый WAV — без ffmpeg
        if (audioCollapsed) {
            audioCollapsed = false;
            applyAudioCollapse();
        }
        refreshTimeline();
        ensureWav(c);
        denoiseMicAsync(c, wav);

        // диагностика: если в записи одна тишина — подсказываем сменить устройство
        boolean silent = true;
        for (int i = 0; i + 1 < data.length; i += 2) {
            int s = (short) ((data[i] & 0xFF) | (data[i + 1] << 8));
            if (s > 200 || s < -200) {
                silent = false;
                break;
            }
        }
        if (silent) {
            showNote(T("Microphone", "Микрофон"),
                    T("The take is pure silence — pick another device in the «Mic» block.",
                            "Запись получилась тишиной — выбери другое устройство в блоке «Микрофон»."),
                    ORANGE);
        }
    }


    // один проход: срез инфраниза (шумодав убран — с ним голос хуже)
    private boolean runDenoise(String dir, File model, double dur, File raw, File clean) {
        try {
            String af = "highpass=f=90";
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-i");
            cmd.add(raw.getAbsolutePath());
            cmd.add("-af");
            cmd.add(af);
            cmd.add("-ac");
            cmd.add("1");
            cmd.add("-ar");
            cmd.add("44100");
            cmd.add("-c:a");
            cmd.add("pcm_s16le");
            cmd.add(clean.getAbsolutePath());
            ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
            if (model != null) pb.directory(model.getParentFile());
            Process p = pb.start();
            p.waitFor();
            return p.exitValue() == 0 && clean.isFile() && clean.length() > 1000;
        } catch (Exception ignored) {
            return false;
        }
    }

    // подготовка микрофона: срез низа, файл подменяется в фоне
    private void denoiseMicAsync(final Clip c, final File raw) {
        final String dir = ffmpegDir;
        if (dir == null || dir.isEmpty()) return;
        final double dur = Math.max(0.1, c.fileDur > 0 ? c.fileDur : c.srcEnd);
        final File clean = new File(raw.getParentFile(), raw.getName().replace(".wav", "_clean.wav"));
        Thread th = new Thread(() -> {
            try {
                boolean ok = runDenoise(dir, null, dur, raw, clean);
                if (ok && clean.isFile() && clean.length() > 1000) {
                    SwingUtilities.invokeLater(() -> {
                        c.file = clean;
                        c.srcFile = clean;
                        c.name = clean.getName();
                        wavCache.put(wavKey(c), clean);
                        if (audioStrip != null) audioStrip.repaint();
                    });
                }
            } catch (Exception ignored) {
            }
        }, "mic-denoise");
        th.setDaemon(true);
        th.start();
    }

    // ---------- выбор устройства записи ----------
    private List<javax.sound.sampled.Mixer.Info> micMixers() {
        List<javax.sound.sampled.Mixer.Info> out = new ArrayList<>();
        for (javax.sound.sampled.Mixer.Info mi : javax.sound.sampled.AudioSystem.getMixerInfo()) {
            try {
                javax.sound.sampled.Mixer mx = javax.sound.sampled.AudioSystem.getMixer(mi);
                for (javax.sound.sampled.Line.Info li : mx.getTargetLineInfo()) {
                    if (li instanceof javax.sound.sampled.DataLine.Info
                            && ((javax.sound.sampled.DataLine.Info) li).getLineClass()
                            == javax.sound.sampled.TargetDataLine.class) {
                        out.add(mi);
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    private void loadMicDevice() {
        if (micDeviceLoaded) return;
        micDeviceLoaded = true;
        File f = new File(DIR_CONFIG, "mic-device.txt");
        if (!f.isFile()) return;
        try {
            String name = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim();
            if (name.isEmpty()) return;
            for (javax.sound.sampled.Mixer.Info mi : micMixers()) {
                if (mi.getName().equals(name)) {
                    micMixer = mi;
                    return;
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void saveMicDevice() {
        try {
            File f = new File(DIR_CONFIG, "mic-device.txt");
            File parent = f.getParentFile();
            if (parent != null) parent.mkdirs();
            Files.write(f.toPath(), (micMixer != null ? micMixer.getName() : "")
                    .getBytes(StandardCharsets.UTF_8));
        } catch (Exception ignored) {
        }
    }

    // открываем линию выбранного устройства, перебирая форматы: 44.1/48, моно/стерео
    private javax.sound.sampled.TargetDataLine openMicLine() {
        javax.sound.sampled.Mixer mx = null;
        if (micMixer != null) {
            try {
                mx = javax.sound.sampled.AudioSystem.getMixer(micMixer);
            } catch (Exception ignored) {
            }
        }
        javax.sound.sampled.AudioFormat[] fmts = {
                new javax.sound.sampled.AudioFormat(44100f, 16, 1, true, false),
                new javax.sound.sampled.AudioFormat(48000f, 16, 1, true, false),
                new javax.sound.sampled.AudioFormat(44100f, 16, 2, true, false),
                new javax.sound.sampled.AudioFormat(48000f, 16, 2, true, false)
        };
        for (javax.sound.sampled.AudioFormat f : fmts) {
            try {
                javax.sound.sampled.DataLine.Info info = new javax.sound.sampled.DataLine.Info(
                        javax.sound.sampled.TargetDataLine.class, f);
                if (mx != null) {
                    if (!mx.isLineSupported(info)) continue;
                } else if (!javax.sound.sampled.AudioSystem.isLineSupported(info)) {
                    continue;
                }
                javax.sound.sampled.TargetDataLine line = (javax.sound.sampled.TargetDataLine)
                        (mx != null ? mx.getLine(info) : javax.sound.sampled.AudioSystem.getLine(info));
                line.open(f, (int) (f.getFrameRate() * f.getFrameSize() * 0.5));
                line.start();
                micFormat = f;
                return line;
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private void updateMicDialogState() {
        if (micStatusLabel == null) return;
        micStatusLabel.setText(micRecording
                ? T("● Recording ", "● Идёт запись ") + fmt(micLen)
                : T("Ready", "Готово"));
    }

    private void fillMicDevices() {
        if (micDevPanel == null) return;
        micDevPanel.removeAll();
        loadMicDevice();
        List<javax.sound.sampled.Mixer.Info> list = micMixers();
        if (list.isEmpty()) {
            JLabel none = label(T("No recording devices found", "Устройств записи не найдено"),
                    RED, 11, false);
            none.setAlignmentX(Component.CENTER_ALIGNMENT);
            micDevPanel.add(none);
        }
        for (javax.sound.sampled.Mixer.Info mi : list) {
            boolean sel = micMixer != null && micMixer.getName().equals(mi.getName());
            String nm = mi.getName();
            if (nm.length() > 42) nm = nm.substring(0, 40) + "…";
            JButton b = flat((sel ? "● " : "○ ") + nm,
                    sel ? GREEN : GRAY_BTN, sel ? Color.BLACK : TEXT, 360, 24);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.addActionListener(e -> {
                micMixer = mi;
                saveMicDevice();
                fillMicDevices();
            });
            micDevPanel.add(b);
            micDevPanel.add(Box.createVerticalStrut(4));
        }
        micDevPanel.revalidate();
        micDevPanel.repaint();
    }

    private void openMicDialog() {
        if (micDialog != null && micDialog.isShowing()) {
            micDialog.toFront();
            return;
        }
        JDialog d = new JDialog(this, T("Microphone recording", "Запись микрофона"), false);
        d.setResizable(false);
        JPanel p = dialogContent();

        JLabel t = label(T("Recording device", "Устройство записи"), TITLE, 12, true);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(8));

        micDevPanel = new JPanel();
        micDevPanel.setLayout(new BoxLayout(micDevPanel, BoxLayout.Y_AXIS));
        micDevPanel.setOpaque(false);
        micDevPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(micDevPanel);

        p.add(Box.createVerticalStrut(8));
        micStatusLabel = label(T("Ready", "Готово"), TEXT, 11, false);
        micStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(micStatusLabel);
        p.add(Box.createVerticalStrut(10));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btns.setOpaque(false);
        btns.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton rec = flat(T("● Record", "● Запись"), GREEN, Color.BLACK, 140, 26);
        rec.addActionListener(e -> {
            if (!micRecording) startMicRecording();
            updateMicDialogState();
        });
        JButton stop = flat(T("■ Stop", "■ Стоп"), RED, Color.WHITE, 120, 26);
        stop.addActionListener(e -> {
            stopMicRecording(true);
            updateMicDialogState();
        });
        JButton close = flat(T("Close", "Закрыть"), GRAY_BTN, TEXT, 110, 26);
        close.addActionListener(e -> d.dispose());
        btns.add(rec);
        btns.add(stop);
        btns.add(close);
        p.add(btns);

        d.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                micDialog = null;
                micDevPanel = null;
                micStatusLabel = null;
            }
        });

        micDialog = d;
        d.setContentPane(p);
        // хоткеи проекта сквозь окно не пробиваются — Ctrl+S делаем прямо в окне
        d.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "micSave");
        d.getRootPane().getActionMap().put("micSave", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (micRecording) {
                    stopMicRecording(true);
                    if (currentProjectFile != null) writeProject(currentProjectFile, false);   // без галочки
                    else saveProject();
                    return;
                }
                saveProject();
            }
        });
        // Space в окне записи — плей/пауза, запись при этом продолжается
        d.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "micPlay");
        d.getRootPane().getActionMap().put("micPlay", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePlay();
            }
        });
        d.pack();
        // ставим справа сверху, чтобы не закрывать таймлайн с растущим фантомом
        Point loc = getLocationOnScreen();
        d.setLocation(Math.max(loc.x + 10, loc.x + getWidth() - d.getWidth() - 14), loc.y + 80);
        fillMicDevices();
        updateMicDialogState();
        d.setVisible(true);
    }

    private void toggleAudioTrack() {
        audioCollapsed = !audioCollapsed;
        applyAudioCollapse();
    }

    private void applyAudioCollapse() {
        if (audioRow == null) return;
        audioRow.setVisible(!audioCollapsed);
        if (audioToggle != null) {
            audioToggle.setText(audioCollapsed
                ? T("Audio track ▼", "Аудио-дорожка ▼")
                : T("Audio track ▲", "Аудио-дорожка ▲"));
        }
        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }
    }

    private JPanel buildTimelineRow() {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);

        timelineLabel = label(T("Timeline (00:00 / 00:00)", "Таймлайн (00:00 / 00:00)"), MUTED, 12, false);
        timelineLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        timelineLabel.setPreferredSize(new Dimension(160, 0));

        timelineBar = new TimelineBar();

        JPanel rightPad = new JPanel();
        rightPad.setOpaque(false);
        rightPad.setPreferredSize(new Dimension(15, 0));

        row.add(timelineLabel, BorderLayout.WEST);
        row.add(timelineBar, BorderLayout.CENTER);
        row.add(rightPad, BorderLayout.EAST);
        row.setMinimumSize(new Dimension(0, 40));
        return row;
    }

    private JPanel dialogContent() {
        GradientPanel p = new GradientPanel(null, true);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, LINE),
                BorderFactory.createEmptyBorder(12, 16, 14, 16)));
        return p;
    }

    private boolean projectEmpty() {
        return videoClips.isEmpty() && audioClips.isEmpty();
    }

    private void flashDialog(final JDialog d) {
        if (d == null || !d.isShowing()) return;
        // никаких Toolkit.beep() — звук Windows больше не играет
        final Timer t = new Timer(90, null);
        t.addActionListener(ev -> {
            int n = flashCount(d) + 1;
            setFlashCount(d, n);
            boolean on = n % 2 == 1;
            d.getRootPane().setBorder(on ? BorderFactory.createLineBorder(ORANGE, 2) : null);
            if (n >= 4) {
                t.stop();
                d.getRootPane().setBorder(null);
                setFlashCount(d, 0);
            }
        });
        t.start();
    }

    private final Map<JDialog, Integer> flashCounts = new HashMap<>();

    private int flashCount(JDialog d) {
        Integer v = flashCounts.get(d);
        return v == null ? 0 : v;
    }

    private void setFlashCount(JDialog d, int v) {
        flashCounts.put(d, v);
    }

    // окно и так блокирует проект — мигание и системный звук при клике мимо больше не нужны
    private void attachFlash(final JDialog d) {
    }

    private Clip effectTarget() {
        if (lastSelOverlay()) return null;   // последним выдели наложение — блоки не трогаем
        Clip c = actionClip();
        if (c != null) return c;
        // один блок, выделенный рамкой — цель именно он, а не блок под плейхедом
        if (selection.size() == 1) return selection.iterator().next();
        return clipAt(activeClips(), activePlayhead());
    }

    private Clip fxTarget = null;
    private List<Clip> fxTargets = null;   // мультивыбор: все цели эффекта

    // кто выделен ПОСЛЕДНИМ (визуально выделены могут быть несколько дорожек сразу)
    private boolean lastSelOverlay() {
        return lastSelTrack == 2 && !overlayCollapsed && overlayStrip != null
                && overlayStrip.selected() != null;
    }

    private boolean lastSelClip() {
        if (selectedClip == null) return false;
        if (lastSelTrack == 0) return videoClips.contains(selectedClip);
        if (lastSelTrack == 1) return audioClips.contains(selectedClip);
        return false;
    }

    private Clip fxClip() {
        if (fxTarget != null && (videoClips.contains(fxTarget) || audioClips.contains(fxTarget))) {
            return fxTarget;
        }
        return effectTarget();
    }

    // ----------------------------------------------------------------
    // мультивыделение рамкой: эффект идёт сразу на все выделенные блоки,
    // но только если они одного типа и с одной дорожки и эффект им подходит.
    // Ctrl+A — отдельный режим: он существует только для удаления (Y / Del).
    // ----------------------------------------------------------------
    private boolean selectionByCtrlA = false;
    private List<Clip> ctrlASnapshot = null;   // что именно выделил Ctrl+A

    // режим Ctrl+A: только если выделение всё ещё ровно то, что выделил Ctrl+A
    private boolean ctrlAMode() {
        if (!selectionByCtrlA || ctrlASnapshot == null) return false;
        if (selection.size() != ctrlASnapshot.size()) return false;
        return selection.containsAll(ctrlASnapshot);
    }

    private static final int FX_FADE = 0;
    private static final int FX_SPEED = 1;
    private static final int FX_VOL = 2;
    private static final int FX_MUTE = 3;

    // все блоки выделения — одна дорожка и один тип (видео / фото / аудио)
    private boolean sameTrackAndType(List<Clip> sel) {
        boolean v = false, a = false, photo = false, clip = false;
        for (Clip c : sel) {
            if (videoClips.contains(c)) {
                v = true;
                if (c.photo) photo = true;
                else clip = true;
            } else if (audioClips.contains(c)) {
                a = true;
            } else {
                return false;
            }
        }
        if (v && a) return false;            // разные дорожки
        return !(photo && clip);             // разные типы
    }

    // список целей для эффекта; null — обычный одиночный режим
    private List<Clip> multiTargets() {
        if (selectionByCtrlA || selection.size() < 2) return null;
        if (!sameTrackAndType(new ArrayList<>(selection))) return null;
        return new ArrayList<>(selection);
    }

    // что к чему применимо:
    //   ВВОД/ВЫВОД — везде (внутри делятся на звук / видео)
    //   СКОРОСТЬ — видео и аудио, но не фото и не текст
    //   ГРОМКОСТЬ / БЕЗ ЗВУКА — всё, где есть звук (не фото, не текст)
    //   ОБРЕЗКА — любой блок, кроме аудио и текста
    //   ПРОЗРАЧНОСТЬ — только наложение (не аудио и не видео-дорожка)
    private boolean supportsFx(Clip c, int kind) {
        switch (kind) {
            case FX_FADE:
                return true;
            case FX_SPEED:
                return !c.photo;             // фото — статичная картинка, скорость не к чему
            case FX_VOL:
            case FX_MUTE:
                return !c.photo;             // у фото нет звука
            default:
                return false;
        }
    }

    // цели эффекта: мультивыбор (если валиден) или одиночный блок.
    // null — кнопка молчит (но подсветка при наведении остаётся).
    private List<Clip> fxList(int kind) {
        if (mixedTracksSelected()) return null;   // разные дорожки — ничего не применяем
        List<Clip> multi = multiTargets();
        if (multi != null) {
            for (Clip c : multi) {
                if (!supportsFx(c, kind)) return null;
            }
            return multi;
        }
        if (ctrlAMode()) return null;   // Ctrl+A — только удаление
        if (selection.size() > 1) return null;   // мультивыбор не подходит — кнопка молчит
        // выбраны элементы наложения — эффекты блоков не трогаем
        if (lastSelOverlay()) return null;
        // БЕЗ ЗВУКА — можно просто навестись на блок, выделять не обязательно
        if (kind == FX_MUTE && selection.isEmpty()
                && (selectedClip == null || !(videoClips.contains(selectedClip) || audioClips.contains(selectedClip)))) {
            Clip hov = hoveredClip();
            if (hov != null) {
                if (!supportsFx(hov, kind)) return null;   // фото под курсором — молча
                List<Clip> one = new ArrayList<>();
                one.add(hov);
                return one;
            }
        }
        Clip c = effectTarget();
        if (c == null || !supportsFx(c, kind)) return null;
        List<Clip> one = new ArrayList<>();
        one.add(c);
        return one;
    }

    // рамкой выбрано больше одного блока (видео/аудио или наложение)
    private boolean marqueeMulti() {
        if (selection.size() > 1) return true;
        return !overlayCollapsed && overlayStrip != null
                && overlayStrip.selectedList().size() > 1;
    }

    // выделены блоки РАЗНЫХ дорожек или разных типов — эффекты не применяются.
    // Просто мультивыбор одного типа (например несколько видео) — это нормально.
    private boolean mixedTracksSelected() {
        // последнее выделение однозначно — работаем с ним, остальное не мешает
        if (lastSelOverlay() || lastSelClip()) return false;
        // скрытая (свёрнутая) дорожка наложения не считается — её выделение неактуально
        boolean overlaySel = !overlayCollapsed && overlayStrip != null
                && overlayStrip.selected() != null;
        if (overlaySel && !selection.isEmpty()) return true;   // блоки + наложение
        if (selection.size() > 1 && !sameTrackAndType(new ArrayList<>(selection))) return true;
        if (overlayStrip != null) {
            List<TextClip> sel = overlayStrip.selectedList();
            if (sel.size() > 1) {
                boolean txt = false, vid = false, img = false;
                for (TextClip t : sel) {
                    if (t.isVideo()) vid = true;
                    else if (t.isImage()) img = true;
                    else txt = true;
                }
                if ((txt ? 1 : 0) + (vid ? 1 : 0) + (img ? 1 : 0) > 1) return true;
            }
        }
        return false;
    }

    // мультивыбор для эффектов наложения (текст / фото / видео на дорожке наложения)
    private List<TextClip> fxOverlayList() {
        if (ctrlAMode()) return null;   // Ctrl+A — только удаление
        if (!lastSelOverlay()) return null;   // последним выдели не наложение — его не трогаем
        if (overlayStrip == null) return null;
        List<TextClip> list = overlayStrip.selectedList();
        if (list.isEmpty()) {
            TextClip one = overlayStrip.selected();
            if (one == null) return null;
            list.add(one);
        }
        if (list.size() > 1) {
            // тип файла: текст / фото / видео — если не все одного типа, кнопки молчат
            boolean txt = false, vid = false, img = false;
            for (TextClip t : list) {
                if (t.isVideo()) vid = true;
                else if (t.isImage()) img = true;
                else txt = true;
            }
            int kinds = (txt ? 1 : 0) + (vid ? 1 : 0) + (img ? 1 : 0);
            if (kinds > 1) return null;
        }
        return list;
    }

    private Runnable pendingRevert = null;

    private void splitFades(Clip c, double nIn, double nOut, double aIn, double aOut) {
        List<Clip> list = listOf(c);
        double len = c.len();
        double piece = Math.min(5.0, Math.max(MIN_CLIP * 2, len / 2));

        if (nIn > 0 && nOut > 0) {
            Clip rest = splitClip(c, piece);
            Clip tail = splitClip(rest, Math.max(MIN_CLIP, rest.len() - piece));

            c.fadeInApplied = nIn;
            c.audioInApplied = aIn;
            c.fadeOutApplied = 0;
            c.audioOutApplied = 0;

            rest.fadeInApplied = 0;
            rest.fadeOutApplied = 0;
            rest.audioInApplied = 0;
            rest.audioOutApplied = 0;

            tail.fadeInApplied = 0;
            tail.audioInApplied = 0;
            tail.fadeOutApplied = nOut;
            tail.audioOutApplied = aOut;

            list.add(list.indexOf(rest) + 1, tail);
            ensureThumb(rest);
            ensureThumb(tail);
        } else if (nIn > 0) {
            Clip rest = splitClip(c, piece);
            c.fadeInApplied = nIn;
            c.audioInApplied = aIn;
            c.fadeOutApplied = 0;
            c.audioOutApplied = 0;
            rest.fadeInApplied = 0;
            rest.fadeOutApplied = 0;
            rest.audioInApplied = 0;
            rest.audioOutApplied = 0;
            ensureThumb(rest);
        } else {
            Clip tail = splitClip(c, Math.max(MIN_CLIP, len - piece));
            tail.fadeOutApplied = nOut;
            tail.audioOutApplied = aOut;
            tail.fadeInApplied = 0;
            tail.audioInApplied = 0;
            c.fadeInApplied = 0;
            c.fadeOutApplied = 0;
            c.audioInApplied = 0;
            c.audioOutApplied = 0;
            ensureThumb(tail);
        }

        refreshTimeline();
        if (previewArea != null) previewArea.repaint();
    }

    private void startCropMode() {
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (marqueeMulti()) return;   // обрезка — только для одного блока
        TextClip otc = (overlayStrip == null) ? null : overlayStrip.selected();
        Clip c = selectedClip;
        boolean overlayMode = cropFocus == 1 && otc != null && otc.isMedia();
        if (!overlayMode && (c == null || !videoClips.contains(c))) return;
        if (playing) stopPlayback();   // обрезка и плей несовместимы
        if (!cropMode) {
            // запоминаем состояние, чтобы можно было откатить незавершённую обрезку
            cropOrigClip = overlayMode ? null : c;
            cropOrigText = overlayMode ? otc : null;
            TextClip t = cropOrigText;
            if (t != null) {
                cropOrigX = t.cropX;
                cropOrigY = t.cropY;
                cropOrigW = t.cropW;
                cropOrigH = t.cropH;
            } else {
                cropOrigX = c.cropX;
                cropOrigY = c.cropY;
                cropOrigW = c.cropW;
                cropOrigH = c.cropH;
            }
            cropUndoPushed = false;
        }
        cropMode = !cropMode;
        if (!cropMode) {
            cropOrigClip = null;
            cropOrigText = null;
        }
        if (cropBtn instanceof FlatButton) ((FlatButton) cropBtn).setActive(cropMode);
        invalidateScrub();
        if (previewArea != null) previewArea.repaint();
        grabStill(playheadVideo);   // в обрезке — сырой кадр источника, после неё — готовый кадр проекта
    }

    // один шаг undo на всю сессию обрезки — Ctrl+Z возвращает к состоянию до неё
    private void pushCropUndo() {
        if (cropUndoPushed) return;
        cropUndoPushed = true;
        pushUndo();
    }

    // откат незавершённой обрезки
    private void revertCrop() {
        if (cropOrigClip != null) {
            cropOrigClip.cropX = cropOrigX;
            cropOrigClip.cropY = cropOrigY;
            cropOrigClip.cropW = cropOrigW;
            cropOrigClip.cropH = cropOrigH;
            cropOrigClip = null;
        }
        if (cropOrigText != null) {
            cropOrigText.cropX = cropOrigX;
            cropOrigText.cropY = cropOrigY;
            cropOrigText.cropW = cropOrigW;
            cropOrigText.cropH = cropOrigH;
            cropOrigText = null;
        }
    }

    // подтвердить обрезку: Ctrl+S или клик по пустому месту
    private void commitCrop() {
        if (!cropMode) return;
        cropMode = false;
        cropOrigClip = null;
        cropOrigText = null;
        if (cropBtn instanceof FlatButton) ((FlatButton) cropBtn).setActive(false);
        if (currentProjectFile != null) writeProject(currentProjectFile, false);
        invalidateScrub();
        if (previewArea != null) previewArea.repaint();
        grabStill(playheadVideo);
    }

    private void cancelCropMode() {
        if (!cropMode) return;
        cropMode = false;
        revertCrop();
        cropOrigText = null;
        if (cropBtn instanceof FlatButton) ((FlatButton) cropBtn).setActive(false);
        invalidateScrub();
        if (previewArea != null) previewArea.repaint();
        grabStill(playheadVideo);
    }

    // кнопка всегда отражает реальное состояние режима
    // в режиме обрезки Esc / Ctrl+Z снимают фуллскрин, поставленный Ctrl+F
    private boolean cancelFullscreenInCrop() {
        if (!cropMode) return false;
        TextClip tc = (overlayStrip == null) ? null : overlayStrip.selected();
        boolean any = false;
        if (tc != null && tc.fullscreen) {
            tc.fullscreen = false;
            any = true;
        }
        if (fullscreenLock != null) {
            if (fullscreenLock.fullscreen) {
                fullscreenLock.fullscreen = false;
                any = true;
            }
            fullscreenLock = null;
            any = true;
        }
        if (!any) return false;
        if (overlayStrip != null) overlayStrip.repaint();
        if (previewArea != null) previewArea.repaint();
        if (currentProjectFile != null) writeProject(currentProjectFile, false);
        return true;
    }

    // видео-блок на аудиодорожке переименовывается: video… → audio…
    private static String audioNameFor(String name) {
        if (name == null) return "audio";
        if (name.toLowerCase(Locale.ROOT).startsWith("video")) {
            return "audio" + name.substring(5);
        }
        return name;
    }

    private void syncCropButton() {
        TextClip otc = (overlayStrip == null) ? null : overlayStrip.selected();
        boolean valid = (selectedClip != null && videoClips.contains(selectedClip))
                || (cropFocus == 1 && otc != null && otc.isMedia());
        if (cropMode && !valid) {
            cropMode = false;
            revertCrop();
            invalidateScrub();
            grabStill(playheadVideo);
            if (previewArea != null) previewArea.repaint();
        }
        if (cropBtn instanceof FlatButton) {
            ((FlatButton) cropBtn).setActive(cropMode && valid);
        }
    }

    // свободное место на дорожке наложения начиная с t
    private double[] freeOverlaySlot(double t, double len, double tot) {
        double s = Math.max(0, Math.min(t, Math.max(0, tot - len)));
        for (int i = 0; i < 200; i++) {
            double e = Math.min(tot, s + len);
            double bump = -1;
            for (TextClip o : overlayClips) {
                if (s < o.end - 1e-6 && e > o.start + 1e-6) bump = Math.max(bump, o.end);
            }
            if (bump < 0) return new double[]{s, e};
            if (bump + len > tot + 1e-6) return new double[]{s, e};
            s = bump;
        }
        return new double[]{Math.max(0, t), Math.min(tot, t + len)};
    }

    private void addOverlayMedia(File f, double at) {
        if (f == null || !f.isFile()) return;
        if (videoClips.isEmpty()) return;   // пустая видеодорожка — наложению негде стоять
        String n = f.getName().toLowerCase(Locale.ROOT);
        if (isImageName(n)) {
            addOverlayItem(f, at, 5.0, false, null);
            return;
        }
        if (isVideoName(n)) {
            String dir = resolveFfmpegDir();
            if (dir == null) return;
            showBusy(T("Reading video…", "Читаю видео…"));
            new Thread(() -> {
                double dur = probeDuration(f, dir);
                int[] sz = probeVideoSize(f, dir);
                SwingUtilities.invokeLater(() -> {
                    hideBusy();
                    addOverlayItem(f, at, dur > 0 ? dur : 5.0, true, sz);
                });
            }).start();
            return;
        }
        flashNoDrop();   // нельзя — только «нельзя» у курсора, без окна
    }

    // строгое место вставки: {start, end, 0} или null, если в эту точку не влезает
    private double[] overlayPlacement(double at, double len) {
        double tot = Math.max(timelineTotal(), MIN_CLIP);
        double t = Math.max(0, Math.min(tot, at));
        if (overlapsOther(null, t, t + len)) return null;
        if (t + len > tot + 1e-6) return null;
        return new double[]{t, t + len, 0};
    }

    // для импорта из окна файлов: если в точку не влезает — ставим после последнего блока
    private double[] overlayPlacementAppend(double at, double len) {
        double[] p = overlayPlacement(at, len);
        if (p != null) return p;
        double tot = Math.max(timelineTotal(), MIN_CLIP);
        double end = overlayLastEnd();
        if (end + len > tot + 1e-6) return null;
        return new double[]{end, end + len, 1};
    }

    private void addOverlayItem(File f, double at, double wantedLen, boolean video, int[] size) {
        double len = Math.max(MIN_CLIP, wantedLen);
        double[] place = at >= 0
                ? overlayPlacement(at, len)
                : overlayPlacementAppend(playheadVideo, len);
        if (place == null) {
            flashNoDrop();
            return;
        }
        double t = place[0];

        pushUndo();
        TextClip tc = new TextClip(t, t + len, "");
        tc.image = f;
        tc.videoOverlay = video;
        if (video && size != null && size.length >= 2) {
            tc.vidW = size[0];
            tc.vidH = size[1];
        }
        tc.opacity = 1.0;
        tc.size = 0;   // авто: 40% высоты кадра
        overlayClips.add(tc);

        if (overlayCollapsed) {
            overlayCollapsed = false;
            applyOverlayCollapse();
        }
        cancelTextMode();
        if (playing) stopPlayback();
        setTrackPlayhead(0, tc.start);
        if (overlayStrip != null) overlayStrip.select(tc);
        refreshOverlay();
    }

    // миниатюра видео-наложения для блока на дорожке (кадр с учётом IN/OUT)
    private void requestOverlayStripThumb(TextClip tc) {
        if (!tc.videoOverlay || tc.image == null) return;
        double tt = 0;
        if (tc.fadeIn > 0.01) tt = Math.min(tc.fadeIn, Math.max(0, tc.len() - MIN_CLIP));
        if (tc.stripThumb != null && Math.abs(tc.stripThumbAt - tt) < 0.05) return;
        if (tc.stripPending) return;
        String dir = resolveFfmpegDir();
        if (dir == null) return;
        tc.stripPending = true;
        final double at = tt;
        final File f = tc.image;
        new Thread(() -> {
            Image img = null;
            try {
                byte[] bytes = grabFrame(dir, f, at);
                if (bytes.length > 0) img = ImageIO.read(new ByteArrayInputStream(bytes));
            } catch (Exception ignored) {
            }
            final Image got = img;
            SwingUtilities.invokeLater(() -> {
                tc.stripPending = false;
                if (got != null) {
                    tc.stripThumb = got;
                    tc.stripThumbAt = at;
                    if (overlayStrip != null) overlayStrip.repaint();
                }
            });
        }).start();
    }

    // кадр видео-наложения для превью (в фоне, с кэшем по времени)
    private void requestOverlayVideoFrame(TextClip tc, double localT) {
        if (tc.image == null || !tc.videoOverlay || tc.vidPending) return;
        if (tc.vidFrame != null && Math.abs(tc.vidFrameAt - localT) < 0.2) return;
        String dir = resolveFfmpegDir();
        if (dir == null) return;
        tc.vidPending = true;
        final double at = Math.max(0, localT);
        final File f = tc.image;
        new Thread(() -> {
            Image img = null;
            try {
                File pxy = proxyFor(tc);
                double seek = pxy != null ? at / Math.max(0.01, tc.speedApplied) : at;
                byte[] bytes = grabFrameCapped(dir, pxy != null ? pxy : f, seek, "scale=480:-2", 1);
                if (bytes.length > 0) img = ImageIO.read(new ByteArrayInputStream(bytes));
            } catch (Exception ignored) {
            }
            final Image got = img;
            SwingUtilities.invokeLater(() -> {
                tc.vidPending = false;
                if (got != null) {
                    tc.vidFrame = got;
                    tc.vidFrameAt = at;
                    if (tc.vidW <= 0) tc.vidW = got.getWidth(null);
                    if (tc.vidH <= 0) tc.vidH = got.getHeight(null);
                    if (previewArea != null) previewArea.repaint();
                }
            });
        }).start();
    }

    // Ctrl+F по выделенному фото/видео наложению — на весь кадр с сохранением пропорций
    private void applyOverlayFullscreen() {
        TextClip tc = (overlayStrip == null) ? null : overlayStrip.selected();
        if (tc == null || !tc.isMedia()) return;
        if (tc.fullscreen) return;
        pushUndo();
        tc.fullscreen = true;
        tc.cx = 0.5;
        tc.cy = 0.5;
        fullscreenLock = tc;
        if (currentProjectFile != null) writeProject(currentProjectFile, false);
        if (previewArea != null) previewArea.repaint();
        if (overlayStrip != null) overlayStrip.repaint();
    }

    private void startTextMode() {
        if (videoClips.isEmpty()) return;
        if (textAddMode) {
            cancelTextMode();
            return;
        }
        // текст работает всегда: снимает любое выделение и включает режим текста
        selectionByCtrlA = false;
        selectedClip = null;
        selection.clear();
        if (overlayStrip != null) overlayStrip.clearSelection();
        if (overlayCollapsed) {
            overlayCollapsed = false;
            applyOverlayCollapse();
        }
        textAddMode = true;
        if (textBtn instanceof FlatButton) ((FlatButton) textBtn).setActive(true);
        if (overlayStrip != null) {
            overlayStrip.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }
        repaintTimeline();
    }

    private void cancelTextMode() {
        textAddMode = false;
        if (textBtn instanceof FlatButton) ((FlatButton) textBtn).setActive(false);
        if (overlayStrip != null) {
            overlayStrip.setCursor(Cursor.getDefaultCursor());
        }
        repaintTimeline();
    }

    // ==================== ЦВЕТНЫЕ ЭМОДЗИ ====================
    // Java 2D не умеет цветные шрифты (COLR/CBDT), поэтому эмодзи рисуем картинками Twemoji.
    // Набор (4009 png, ~4 МБ) лежит в jar как emoji.zip и при первом запуске
    // распаковывается в %APPDATA%\ZimCut\Emoji — дальше читаем прямо оттуда.
    private static final String EMOJI_SET = "twemoji-14.0.2";
    private static final java.util.HashMap<String, String> emojiIndex = new java.util.HashMap<>();
    private static final java.util.HashMap<String, BufferedImage> emojiImg = new java.util.HashMap<>();
    private static final java.util.HashMap<String, BufferedImage> emojiShade = new java.util.HashMap<>();
    private static final java.util.HashSet<String> emojiMiss = new java.util.HashSet<>();
    private static File emojiDir = null;
    private static boolean emojiInitDone = false;

    // какие кодпоинты вообще бывают эмодзи (быстрая проверка, чтобы не искать зря)
    private static final int[] EMOJI_RANGES = {
            0x23, 0x23, 0x2A, 0x2A, 0x30, 0x39,
            0xA9, 0xA9, 0xAE, 0xAE,
            0x203C, 0x203C, 0x2049, 0x2049, 0x20E3, 0x20E3, 0x2122, 0x2122, 0x2139, 0x2139,
            0x2194, 0x21AA, 0x231A, 0x231B, 0x2328, 0x2328, 0x23CF, 0x23CF,
            0x23E9, 0x23FA, 0x24C2, 0x24C2, 0x25AA, 0x25AB, 0x25B6, 0x25B6,
            0x25C0, 0x25C0, 0x25FB, 0x25FE, 0x2600, 0x27BF, 0x2934, 0x2935,
            0x2B05, 0x2B55, 0x3030, 0x3030, 0x303D, 0x303D, 0x3297, 0x3297,
            0x3299, 0x3299, 0x1F000, 0x1FAFF
    };

    private static boolean isEmojiStart(int cp) {
        if (cp < 0x23) return false;
        for (int i = 0; i < EMOJI_RANGES.length; i += 2) {
            if (cp >= EMOJI_RANGES[i] && cp <= EMOJI_RANGES[i + 1]) return true;
        }
        return false;
    }

    private static synchronized void emojiInit() {
        if (emojiInitDone) return;
        emojiInitDone = true;
        try {
            File dir = new File(APP_DIR, "Emoji");
            File mark = new File(dir, "set.txt");
            String have = "";
            try {
                if (mark.isFile()) {
                    have = new String(Files.readAllBytes(mark.toPath()), StandardCharsets.UTF_8).trim();
                }
            } catch (Exception ignored) {
            }
            if (!EMOJI_SET.equals(have)) {
                emojiWipe(dir);
                dir.mkdirs();
                InputStream in = ZimCut.class.getResourceAsStream("/emoji.zip");
                if (in != null) {
                    byte[] buf = new byte[16384];
                    try (java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(
                            new java.io.BufferedInputStream(in))) {
                        java.util.zip.ZipEntry e;
                        while ((e = z.getNextEntry()) != null) {
                            if (e.isDirectory()) continue;
                            String nm = e.getName();
                            int sl = nm.lastIndexOf('/');
                            if (sl >= 0) nm = nm.substring(sl + 1);
                            if (!nm.endsWith(".png")) continue;
                            try (OutputStream fo = new java.io.BufferedOutputStream(
                                    new java.io.FileOutputStream(new File(dir, nm)))) {
                                int n;
                                while ((n = z.read(buf)) > 0) fo.write(buf, 0, n);
                            }
                        }
                    }
                }
                Files.write(mark.toPath(), EMOJI_SET.getBytes(StandardCharsets.UTF_8));
            }
            File[] fs = dir.listFiles();
            if (fs != null) {
                for (File f : fs) {
                    String nm = f.getName();
                    if (!nm.endsWith(".png")) continue;
                    String base = nm.substring(0, nm.length() - 4);
                    emojiIndex.put(base, nm);
                    String norm = emojiNorm(base);
                    if (!norm.equals(base)) emojiIndex.put(norm, nm);
                    String pad = emojiPad(base);
                    if (!pad.equals(base)) emojiIndex.put(pad, nm);
                }
            }
            emojiDir = dir;
            // прогреваем ImageIO и кэш: самая первая картинка декодируется заметно дольше
            emojiImage("1f600");
        } catch (Throwable t) {
            emojiDir = null;
        }
    }

    private static void emojiWipe(File f) {
        if (f == null || !f.exists()) return;
        File[] kids = f.listFiles();
        if (kids != null) for (File k : kids) emojiWipe(k);
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    // Twemoji зовёт файлы коротко («23-20e3»), но бывают и варианты с нулями («0023»)
    private static String emojiPad(String key) {
        StringBuilder sb = new StringBuilder();
        for (String part : key.split("-")) {
            String h = part;
            while (h.length() < 4) h = "0" + h;
            if (sb.length() > 0) sb.append('-');
            sb.append(h);
        }
        return sb.toString();
    }

    // «1f3f3-fe0f-200d-1f308» и «1f3f3-200d-1f308» — один и тот же эмодзи
    private static String emojiNorm(String key) {
        StringBuilder sb = new StringBuilder();
        for (String part : key.split("-")) {
            if (part.equals("fe0f")) continue;
            if (sb.length() > 0) sb.append('-');
            sb.append(part);
        }
        return sb.toString();
    }

    // самый длинный эмодзи с позиции i: «1f469-200d-1f4bb», флаг, ключ-кнопка и т.п.
    private static String emojiKeyAt(String s, int i, int[] outLen) {
        emojiInit();
        if (emojiIndex.isEmpty()) return null;
        StringBuilder key = new StringBuilder();
        String best = null;
        int bestLen = 0;
        int p = i;
        int parts = 0;
        while (p < s.length() && parts < 12) {
            int cp = s.codePointAt(p);
            int n = Character.charCount(cp);
            if (cp == 0xFE0E) break;                    // текстовый вид — это не эмодзи
            if (cp == 0xFE0F) {
                p += n;
                continue;
            }
            if (cp == 0x200D) {                         // склейка (ZWJ)
                if (key.length() == 0) break;
                key.append("-200d");
                p += n;
                parts++;
                continue;
            }
            if (!isEmojiStart(cp)) break;
            if (key.length() > 0) key.append('-');
            key.append(Integer.toHexString(cp));
            p += n;
            parts++;
            if (emojiIndex.containsKey(key.toString())) {
                best = key.toString();
                bestLen = p - i;
            }
        }
        if (best == null) return null;
        if (outLen != null) outLen[0] = bestLen;
        return best;
    }

    private static BufferedImage emojiImage(String key) {
        if (key == null) return null;
        if (emojiMiss.contains(key)) return null;
        BufferedImage img = emojiImg.get(key);
        if (img != null) return img;
        emojiInit();
        String fn = emojiIndex.get(key);
        if (fn == null) fn = emojiIndex.get(emojiNorm(key));
        if (fn == null || emojiDir == null) {
            emojiMiss.add(key);
            return null;
        }
        try {
            img = ImageIO.read(new File(emojiDir, fn));
        } catch (Exception e) {
            img = null;
        }
        if (img == null) {
            emojiMiss.add(key);
            return null;
        }
        emojiImg.put(key, img);
        return img;
    }

    // чёрный силуэт для тени (как у текста)
    private static BufferedImage emojiShadow(String key) {
        BufferedImage img = emojiImage(key);
        if (img == null) return null;
        BufferedImage sh = emojiShade.get(key);
        if (sh != null) return sh;
        try {
            sh = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = sh.createGraphics();
            g.drawImage(img, 0, 0, null);
            g.setComposite(AlphaComposite.SrcIn);
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, sh.getWidth(), sh.getHeight());
            g.dispose();
        } catch (Throwable t) {
            return null;
        }
        emojiShade.put(key, sh);
        return sh;
    }

    // кусок строки: либо обычный текст, либо эмодзи-картинка
    private static final class EmojiSeg {
        final String text;
        final String key;

        EmojiSeg(String text, String key) {
            this.text = text;
            this.key = key;
        }

        boolean isEmoji() {
            return key != null;
        }
    }

    private static List<EmojiSeg> emojiSegments(String ln) {
        List<EmojiSeg> out = new ArrayList<>();
        if (ln == null || ln.isEmpty()) return out;
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < ln.length()) {
            int cp = ln.codePointAt(i);
            String key = null;
            int len = 0;
            if (isEmojiStart(cp)) {
                int[] got = new int[1];
                String k = emojiKeyAt(ln, i, got);
                if (k != null && emojiImage(k) != null) {
                    key = k;
                    len = got[0];
                }
            }
            if (key == null) {
                sb.appendCodePoint(cp);
                i += Character.charCount(cp);
                continue;
            }
            if (sb.length() > 0) {
                out.add(new EmojiSeg(sb.toString(), null));
                sb.setLength(0);
            }
            out.add(new EmojiSeg(null, key));
            i += len;
        }
        if (sb.length() > 0) out.add(new EmojiSeg(sb.toString(), null));
        return out;
    }

    private static int emojiSize(int fs) {
        return Math.max(4, Math.round(fs * 1.02f));
    }

    private static int emojiAdvance(int fs) {
        return Math.max(4, Math.round(fs * 1.12f));
    }

    // ширина строки с учётом эмодзи (для центровки и подгонки размера)
    private static int emojiLineWidth(String ln, FontMetrics fm, int fs) {
        int w = 0;
        for (EmojiSeg s : emojiSegments(ln)) {
            w += s.isEmoji() ? emojiAdvance(fs) : fm.stringWidth(s.text);
        }
        return w;
    }

    private static void emojiDraw(Graphics2D g, BufferedImage img, int x, int y, int size, double alpha) {
        if (img == null || alpha <= 0.01) return;
        Composite oc = g.getComposite();
        Object oi = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                (float) Math.max(0.01, Math.min(1, alpha))));
        g.drawImage(img, x, y, size, size, null);
        g.setComposite(oc);
        if (oi != null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oi);
    }

    // строка текста: обычные буквы + цветные эмодзи, тень как раньше
    private static void drawEmojiLine(Graphics2D g, String ln, Font f, int fs, int x, int baseline, double alpha) {
        List<EmojiSeg> segs = emojiSegments(ln);
        if (segs.isEmpty()) return;
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int esz = emojiSize(fs);
        int eadv = emojiAdvance(fs);
        int ey = baseline - (fm.getAscent() - fm.getDescent()) / 2 - esz / 2;

        int cx = x;                       // проход 1 — тень
        for (EmojiSeg s : segs) {
            if (s.isEmoji()) {
                emojiDraw(g, emojiShadow(s.key), cx, ey, esz, alpha * 0.67);
                cx += eadv;
            } else {
                g.setFont(f);
                g.setColor(new Color(0, 0, 0, (int) Math.round(170 * alpha)));
                g.drawString(s.text, cx + 1, baseline + 1);
                cx += fm.stringWidth(s.text);
            }
        }
        cx = x;                           // проход 2 — сам текст
        for (EmojiSeg s : segs) {
            if (s.isEmoji()) {
                emojiDraw(g, emojiImage(s.key), cx, ey, esz, alpha);
                cx += eadv;
            } else {
                g.setFont(f);
                g.setColor(new Color(255, 255, 255, (int) Math.round(255 * alpha)));
                g.drawString(s.text, cx, baseline);
                cx += fm.stringWidth(s.text);
            }
        }
    }

    // поле ввода текста: обычный JTextArea, но поверх системных квадратиков-тофу
    // рисуем цветные эмодзи — так ввод выглядит как в превью
    static class EmojiTextArea extends JTextArea {
        EmojiTextArea(int rows, int cols) {
            super(rows, cols);
            // FE0F (селектор вариации) в Java ломает метрики строки: всё после него
            // съезжает в одну точку. На вид он ничего не меняет — просто не пускаем его в текст.
            if (getDocument() instanceof javax.swing.text.AbstractDocument) {
                ((javax.swing.text.AbstractDocument) getDocument())
                        .setDocumentFilter(new javax.swing.text.DocumentFilter() {
                            @Override
                            public void insertString(FilterBypass fb, int offset, String str,
                                                     javax.swing.text.AttributeSet attr)
                                    throws javax.swing.text.BadLocationException {
                                super.insertString(fb, offset, stripVs(str), attr);
                            }

                            @Override
                            public void replace(FilterBypass fb, int offset, int length, String text,
                                                javax.swing.text.AttributeSet attrs)
                                    throws javax.swing.text.BadLocationException {
                                super.replace(fb, offset, length, stripVs(text), attrs);
                            }
                        });
            }
            getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    preload(getText());
                    refreshSoon();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    refreshSoon();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    refreshSoon();
                }
            });
        }

        /** После правки документа заставляем поле пересчитать разбивку и перерисоваться. */
        private void refreshSoon() {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    relayoutNow();
                    repaint();
                }
            });
        }

        private static String stripVs(String s) {
            return s == null ? null : s.replace("\uFE0F", "");
        }

        // Поле иногда держит старую разбивку строк (после вставки эмодзи текст
        // «уезжает» на вторую строку). Пересчитываем разбивку по текущей ширине.
        private void relayoutNow() {
            try {
                javax.swing.plaf.TextUI ui = getUI();
                if (ui instanceof javax.swing.plaf.basic.BasicTextUI) {
                    javax.swing.text.View v =
                            ((javax.swing.plaf.basic.BasicTextUI) ui).getRootView(this);
                    java.awt.Insets in = getInsets();
                    int w = Math.max(1, getWidth() - in.left - in.right);
                    int h = Math.max(1, getHeight() - in.top - in.bottom);
                    // размер не менялся — заставляем пересчитать разбивку заново
                    v.setSize(0, 0);
                    v.setSize(w, h);
                    // после вставки эмодзи Java включает i18n-вид, который сам ужимается
                    // до ширины текста — растягиваем его на всю ширину поля, иначе строка рвётся
                    for (int i = 0; i < v.getViewCount(); i++) {
                        v.getView(i).setSize(w, h);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void dumpView() {
            try {
                javax.swing.plaf.TextUI ui = getUI();
                if (ui instanceof javax.swing.plaf.basic.BasicTextUI) {
                    javax.swing.text.View v =
                            ((javax.swing.plaf.basic.BasicTextUI) ui).getRootView(this);
                    StringBuilder sb = new StringBuilder("  root=")
                            .append(v.getClass().getSimpleName())
                            .append(' ').append((int) v.getPreferredSpan(javax.swing.text.View.X_AXIS))
                            .append('x').append((int) v.getPreferredSpan(javax.swing.text.View.Y_AXIS))
                            .append(" kids=");
                    for (int k = 0; k < v.getViewCount(); k++) {
                        javax.swing.text.View c = v.getView(k);
                        sb.append(c.getClass().getSimpleName()).append(' ')
                                .append((int) c.getPreferredSpan(javax.swing.text.View.X_AXIS))
                                .append('x')
                                .append((int) c.getPreferredSpan(javax.swing.text.View.Y_AXIS))
                                .append("; ");
                    }
                    dbg(sb.toString());
                }
            } catch (Throwable ignored) {
            }
        }

        private static void dbg(String s) {
            try {
                java.io.File fl = new java.io.File(System.getProperty("java.io.tmpdir"),
                        "zimcut_emojilog.txt");
                if (fl.length() > 60000) return;
                try (java.io.FileWriter w = new java.io.FileWriter(fl, true)) {
                    w.write(s + "\n");
                }
            } catch (Throwable ignored) {
            }
        }

        // заранее раскодируем картинки эмодзи из текста — чтобы первый же кадр
        // рисовался сразу готовым, без промежуточного квадратика
        private void preload(String s) {
            if (s == null || s.isEmpty()) return;
            int i = 0;
            while (i < s.length()) {
                int cp = s.codePointAt(i);
                if (!isEmojiStart(cp)) {
                    i += Character.charCount(cp);
                    continue;
                }
                int[] got = new int[1];
                String k = emojiKeyAt(s, i, got);
                if (k != null) emojiImage(k);
                i += Math.max(1, got[0]);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            relayoutNow();
            super.paintComponent(g);
            String s = getText();
            if (s == null || s.isEmpty()) return;
            dbg("paint w=" + getWidth() + " txt=[" + s.replace("\n", "\\n") + "]");
            dumpView();
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int i = 0;
                while (i < s.length()) {
                    int cp = s.codePointAt(i);
                    if (!isEmojiStart(cp)) {
                        i += Character.charCount(cp);
                        continue;
                    }
                    int[] got = new int[1];
                    String key = emojiKeyAt(s, i, got);
                    BufferedImage img = key == null ? null : emojiImage(key);
                    if (img == null || got[0] <= 0) {
                        i += Character.charCount(cp);
                        continue;
                    }
                    try {
                        java.awt.geom.Rectangle2D r1 = modelToView2D(i);
                        java.awt.geom.Rectangle2D r2 = modelToView2D(i + got[0]);
                        if (r1 != null) {
                            int hCell = (int) Math.round(r1.getHeight());
                            int wCell = r2 == null ? 0 : (int) Math.round(r2.getX() - r1.getX());
                            dbg("  emoji i=" + i + " x=" + (int) r1.getX() + " y=" + (int) r1.getY()
                                    + " wCell=" + wCell);
                            int size = Math.max(4, Math.min(hCell,
                                    Math.max(wCell, (int) Math.round(hCell * 0.8))));
                            int dx = (int) Math.round(r1.getX());
                            if (wCell >= size) dx += (wCell - size) / 2;
                            int dy = (int) Math.round(r1.getY()) + (hCell - size) / 2;
                            g2.drawImage(img, dx, dy, size, size, null);
                        }
                    } catch (Exception ignored) {
                    }
                    i += got[0];
                }
            } finally {
                g2.dispose();
            }
        }
    }

    private void showTextDialog(final TextClip tc) {
        if (tc == null) return;
        textTarget = tc;   // окно одно на всё приложение — цель берём из поля, а не из захвата
        if (textDialog == null || !textDialog.isDisplayable()) {
            textDialog = new JDialog(this, T("Text", "Текст"), false);
            attachFlash(textDialog);
            textDialog.setResizable(false);

            JPanel p = dialogContent();

            textArea = new EmojiTextArea(3, 24);
            // без переноса: строка в поле — ровно та строка, что уйдёт в видео
            // (в кадре текст не переносится, а ужимается по ширине)
            textArea.setLineWrap(false);
            // Dialog — логический шрифт Java: в нём и кириллица, и латиница;
            // эмодзи поверх квадратиков рисуем сами (EmojiTextArea)
            textArea.setFont(new Font("Dialog", Font.PLAIN, 13));
            // Tab в тексте не нужен — не даём ему вставлять отступы
            textArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "noTabIndent");
            textArea.getActionMap().put("noTabIndent", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                }
            });
            // вставка из буфера: без лишних переводов строк по краям
            // (из некоторых панелей эмодзи копируется вместе с \n)
            textArea.getActionMap().put("paste", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String s = null;
                    try {
                        java.awt.datatransfer.Transferable t =
                                Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
                        if (t != null && t.isDataFlavorSupported(
                                java.awt.datatransfer.DataFlavor.stringFlavor)) {
                            s = (String) t.getTransferData(
                                    java.awt.datatransfer.DataFlavor.stringFlavor);
                        }
                    } catch (Exception ignored) {
                    }
                    if (s == null) return;
                    s = s.replace("\r", "");
                    s = s.replaceAll("^\\n+", "").replaceAll("\\n+$", "");
                    textArea.replaceSelection(s);
                }
            });
            textArea.setBackground(new Color(0x2B, 0x2D, 0x32));
            textArea.setForeground(TEXT);
            textArea.setCaretColor(TEXT);
            textArea.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

            JScrollPane sp = new JScrollPane(textArea);
            sp.setPreferredSize(new Dimension(280, 84));
            sp.setBorder(BorderFactory.createLineBorder(LINE, 1));
            // горизонтальный скроллбар не нужен: каретка сама подкручивает вид,
            // а от его появления ширина поля не скачет
            sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

            JButton ok = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
            ok.setAlignmentX(Component.CENTER_ALIGNMENT);
            ok.addActionListener(e -> {
                if (textTarget == null) {
                    textDialog.setVisible(false);
                    return;
                }
                String v = textArea.getText();
                if (v == null) v = "";
                v = v.replace("\r", "");
                pushUndo();
                textTarget.text = v;
                textDialog.setVisible(false);
                if (overlayStrip != null) overlayStrip.repaint();
                if (previewArea != null) previewArea.repaint();
            });

            // Ctrl+S в окне текста = «Применить»
            JComponent root = textDialog.getRootPane();
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "saveText");
            root.getActionMap().put("saveText", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent ev) {
                    ok.doClick();
                }
            });

            p.add(sp);
            p.add(Box.createVerticalStrut(12));
            p.add(ok);

            textDialog.setContentPane(p);
            textDialog.pack();
        }
        textArea.setText(tc.text == null ? "" : tc.text);
        placeDialog(textDialog, 40);
        blockFor(textDialog);
        textDialog.setVisible(true);
        textArea.requestFocusInWindow();
    }

    private void showInOut() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        TextClip txt = lastSelOverlay() ? overlayStrip.selected() : null;
        if (txt == null && projectEmpty()) return;

        if (txt == null) {
            List<Clip> targets = fxList(FX_FADE);
            if (targets == null || targets.isEmpty()) return;
            for (Clip c : targets) {
                if (c.len() < MIN_CLIP + 0.05) return;   // слишком короткий — эффект не применяем
            }
            fxTarget = targets.get(0);
            fxTargets = targets;
        } else {
            fxTargets = null;
        }
        inOutTextTarget = txt;

        if (inOutDialog == null || !inOutDialog.isDisplayable()) {
            inOutDialog = new JDialog(this, T("In/Out", "ВВОД / ВЫВОД"), false);
            attachFlash(inOutDialog);
            inOutDialog.setResizable(false);

            JPanel p = dialogContent();

            JLabel audio = label(T("Audio (fade, sec)", "Звук (фейд, сек)"), TEXT, 12, false);
            audio.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel video = label(T("Video (fade, sec)", "Видео (фейд, сек)"), TEXT, 12, false);
            video.setAlignmentX(Component.CENTER_ALIGNMENT);
            video.setBorder(BorderFactory.createEmptyBorder(14, 0, 4, 0));

            sAudioIn = makeFadeSlider(true, true);
            sAudioOut = makeFadeSlider(true, false);
            sVideoIn = makeFadeSlider(false, true);
            sVideoOut = makeFadeSlider(false, false);

            p.add(audio);
            p.add(Box.createVerticalStrut(8));
            p.add(sliderRow(T("In", "Ввод"), sAudioIn));
            p.add(Box.createVerticalStrut(8));
            p.add(sliderRow(T("Out", "Вывод"), sAudioOut));
            p.add(video);
            p.add(sliderRow(T("In", "Ввод"), sVideoIn));
            p.add(Box.createVerticalStrut(8));
            p.add(sliderRow(T("Out", "Вывод"), sVideoOut));

            JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
            apply.setAlignmentX(Component.CENTER_ALIGNMENT);
            bindCtrlS(inOutDialog, apply);
            apply.addActionListener(e -> {
                if (inOutTextTarget != null) {
                    List<TextClip> tcs = fxOverlayList();
                    if (tcs == null) tcs = new ArrayList<>();
                    if (tcs.isEmpty()) tcs.add(inOutTextTarget);
                    pushUndo();
                    for (TextClip t : tcs) {
                        double maxF = Math.max(0.1, t.len());
                        t.fadeIn = Math.min(sVideoIn.getValue(), maxF);
                        t.fadeOut = Math.min(sVideoOut.getValue(), maxF);
                        if (t.isVideo()) {   // у видео-наложения есть звук
                            t.audioIn = Math.min(sAudioIn.getValue(), maxF);
                            t.audioOut = Math.min(sAudioOut.getValue(), maxF);
                        }
                    }
                    stopOverlayAudio();
                    if (playing) syncOverlayAudio(playheadVideo);
                    inOutDialog.setVisible(false);
                    refreshOverlay();
                    return;
                }

                List<Clip> targets = fxTargets;
                if (targets == null || targets.isEmpty()) {
                    inOutDialog.setVisible(false);
                    return;
                }

                final List<Clip> tcs = new ArrayList<>(targets);
                final double[][] olds = new double[tcs.size()][4];
                for (int i = 0; i < tcs.size(); i++) {
                    Clip c = tcs.get(i);
                    olds[i][0] = c.fadeInApplied;
                    olds[i][1] = c.fadeOutApplied;
                    olds[i][2] = c.audioInApplied;
                    olds[i][3] = c.audioOutApplied;
                }
                pendingRevert = () -> {
                    for (int i = 0; i < tcs.size(); i++) {
                        Clip c = tcs.get(i);
                        c.fadeInApplied = olds[i][0];
                        c.fadeOutApplied = olds[i][1];
                        c.audioInApplied = olds[i][2];
                        c.audioOutApplied = olds[i][3];
                    }
                };

                // сначала считаем новые значения — если ничего не меняется, окно просто закрывается
                final double[][] vals = new double[tcs.size()][4];
                boolean changed = false;
                for (int i = 0; i < tcs.size(); i++) {
                    Clip c = tcs.get(i);
                    boolean isAudioClip = audioClips.contains(c);
                    double maxFade = Math.max(0.1, Math.min(5.0, c.len() - MIN_CLIP));
                    vals[i][0] = isAudioClip ? 0 : Math.min(sVideoIn.getValue(), maxFade);
                    vals[i][1] = isAudioClip ? 0 : Math.min(sVideoOut.getValue(), maxFade);
                    vals[i][2] = c.photo ? 0 : Math.min(sAudioIn.getValue(), maxFade);
                    vals[i][3] = c.photo ? 0 : Math.min(sAudioOut.getValue(), maxFade);
                    if (Math.abs(vals[i][0] - olds[i][0]) > 0.005
                            || Math.abs(vals[i][1] - olds[i][1]) > 0.005
                            || Math.abs(vals[i][2] - olds[i][2]) > 0.005
                            || Math.abs(vals[i][3] - olds[i][3]) > 0.005) {
                        changed = true;
                    }
                }
                if (!changed) {
                    inOutDialog.setVisible(false);
                    return;
                }

                pushUndo();
                inOutDialog.setVisible(false);
                for (int i = 0; i < tcs.size(); i++) {
                    Clip c = tcs.get(i);
                    double nIn = vals[i][0];
                    double nOut = vals[i][1];
                    double aIn = vals[i][2];
                    double aOut = vals[i][3];
                    if (Math.abs(nIn - olds[i][0]) < 0.005
                            && Math.abs(nOut - olds[i][1]) < 0.005
                            && Math.abs(aIn - olds[i][2]) < 0.005
                            && Math.abs(aOut - olds[i][3]) < 0.005) {
                        continue;
                    }
                    c.fadeInApplied = nIn;
                    c.fadeOutApplied = nOut;
                    c.audioInApplied = aIn;
                    c.audioOutApplied = aOut;
                    if (c.photo) {
                        bakePhoto(c);
                    } else if (c.len() >= 1200 && (nIn > 0 || nOut > 0)) {
                        splitFades(c, nIn, nOut, aIn, aOut);
                    } else if (videoClips.contains(c)) {
                        c.thumbTried = false;
                        c.thumb = null;
                        ensureThumb(c);
                    }
                }
                refreshTimeline();
                if (previewArea != null) previewArea.repaint();
            });
            p.add(Box.createVerticalStrut(12));
            p.add(apply);

            inOutDialog.setContentPane(p);
            inOutDialog.pack();
        }
        if (txt != null) {
            double maxFade = Math.max(0.1, Math.min(5.0, txt.len()));
            sVideoIn.setRange(0, maxFade);
            sVideoOut.setRange(0, maxFade);
            sAudioIn.setRange(0, maxFade);
            sAudioOut.setRange(0, maxFade);
            sVideoIn.setEnabled(true);
            sVideoOut.setEnabled(true);
            boolean ovSound = txt.isVideo();   // звук есть только у видео-наложения
            sAudioIn.setEnabled(ovSound);
            sAudioOut.setEnabled(ovSound);
            sVideoIn.setValue(Math.min(txt.fadeIn, maxFade));
            sVideoOut.setValue(Math.min(txt.fadeOut, maxFade));
            sAudioIn.setValue(ovSound ? Math.min(txt.audioIn, maxFade) : 0);
            sAudioOut.setValue(ovSound ? Math.min(txt.audioOut, maxFade) : 0);
            placeDialog(inOutDialog, 110);
            blockFor(inOutDialog);
            inOutDialog.setVisible(true);
            return;
        }

        Clip cur = fxClip();
        // мультивыбор: диапазон фейда — по самому короткому блоку, тип — общий для всех
        double maxFade = 5.0;
        if (fxTargets != null && !fxTargets.isEmpty()) {
            maxFade = 5.0;
            for (Clip c : fxTargets) {
                maxFade = Math.min(maxFade, Math.max(0.1, Math.min(5.0, c.len() - MIN_CLIP)));
            }
        } else if (cur != null) {
            maxFade = Math.max(0.1, Math.min(5.0, cur.len() - MIN_CLIP));
        }
        sVideoIn.setRange(0, maxFade);
        sVideoOut.setRange(0, maxFade);
        sAudioIn.setRange(0, maxFade);
        sAudioOut.setRange(0, maxFade);

        // блокировки по типу блока — те же, что и для одного блока
        Clip typeRef = (fxTargets != null && !fxTargets.isEmpty()) ? fxTargets.get(0) : cur;
        boolean curAudio = typeRef != null && audioClips.contains(typeRef);
        boolean curPhoto = typeRef != null && typeRef.photo;
        sVideoIn.setEnabled(!curAudio);
        sVideoOut.setEnabled(!curAudio);
        sAudioIn.setEnabled(!curPhoto);
        sAudioOut.setEnabled(!curPhoto);

        syncInOut();
        placeDialog(inOutDialog, 110);
        blockFor(inOutDialog);
        inOutDialog.setVisible(true);
    }

    private KnobSlider makeFadeSlider(boolean audio, boolean in) {
        KnobSlider s = new KnobSlider(audio ? GREEN : BLUE);
        s.setPreferredSize(new Dimension(100, 22));
        s.setRange(0.0, 5.0);
        return s;
    }

    private void syncInOut() {
        Clip c = fxClip();
        sAudioIn.setValue(c == null ? 0 : c.audioInApplied);
        sAudioOut.setValue(c == null ? 0 : c.audioOutApplied);
        sVideoIn.setValue(c == null ? 0 : c.fadeInApplied);
        sVideoOut.setValue(c == null ? 0 : c.fadeOutApplied);

        // состояние ползунков — по типу цели (одиночной или мультивыбора)
        Clip ref = (fxTargets != null && !fxTargets.isEmpty()) ? fxTargets.get(0) : c;
        boolean isAudio = ref != null && audioClips.contains(ref);
        boolean isPhoto = ref != null && ref.photo;
        sVideoIn.setEnabled(!isAudio);
        sVideoOut.setEnabled(!isAudio);
        sAudioIn.setEnabled(!isPhoto);
        sAudioOut.setEnabled(!isPhoto);
    }

    private void showSpeed() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (lastSelOverlay()) {
            showOverlaySpeed();   // скорость медиа-наложения
            return;
        }
        if (projectEmpty()) return;

        List<Clip> sTargets = fxList(FX_SPEED);
        if (sTargets == null || sTargets.isEmpty()) return;
        for (Clip c : sTargets) {
            if (c.len() < MIN_CLIP + 0.05) return;
        }
        fxTarget = sTargets.get(0);
        fxTargets = sTargets;

        if (speedDialog == null || !speedDialog.isDisplayable()) {
            speedDialog = new JDialog(this, T("Speed", "Скорость"), false);
            attachFlash(speedDialog);
            speedDialog.setResizable(false);

            JPanel p = dialogContent();

            speedValueLabel = label("1.00x", TEXT, 12, false);
            speedValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            sSpeed = new KnobSlider(BLUE);
            sSpeed.setPreferredSize(new Dimension(160, 22));
            sSpeed.setRange(0.25, 4.0);
            sSpeed.setValue(1.0);
            sSpeed.addListener(v -> speedValueLabel.setText(String.format(Locale.US, "%.2fx", v)));

            p.add(speedValueLabel);
            p.add(Box.createVerticalStrut(10));
            p.add(sSpeed);

            JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
            apply.setAlignmentX(Component.CENTER_ALIGNMENT);
            bindCtrlS(speedDialog, apply);
            apply.addActionListener(e -> {
                List<Clip> targets = fxTargets;
                if (targets == null || targets.isEmpty()) {
                    speedDialog.setVisible(false);
                    return;
                }

                final double target = sSpeed.getValue();
                final List<Clip> changed = new ArrayList<>();
                final List<double[]> olds = new ArrayList<>();
                for (Clip c : targets) {
                    if (Math.abs(target - c.speedApplied) < 0.005) continue;
                    changed.add(c);
                    olds.add(new double[]{c.speedApplied, c.end, c.hasSpeed ? 1.0 : 0.0});
                }
                if (changed.isEmpty()) {
                    speedDialog.setVisible(false);
                    return;
                }

                pendingRevert = () -> {
                    for (int i = 0; i < changed.size(); i++) {
                        Clip c = changed.get(i);
                        double[] o = olds.get(i);
                        c.speedApplied = o[0];
                        c.end = o[1];
                        c.hasSpeed = o[2] > 0.5;
                    }
                };

                pushUndo();
                speedDialog.setVisible(false);

                List<Clip> toBake = new ArrayList<>();
                for (Clip c : changed) {
                    if (c.photo) {
                        double prev = Math.max(0.01, c.speedApplied);
                        double ratio = target / prev;
                        c.end = c.start + Math.max(MIN_CLIP, c.len() / ratio);
                        c.speedApplied = target;
                        c.hasSpeed = true;
                        bakePhoto(c);
                    } else {
                        c.speedApplied = target;
                        c.hasSpeed = true;
                        toBake.add(c);
                    }
                }
                if (!toBake.isEmpty()) bakeManyAsync(toBake);
            });
            p.add(Box.createVerticalStrut(12));
            p.add(apply);

            speedDialog.setContentPane(p);
            speedDialog.pack();
        }

        Clip c = fxClip();
        sSpeed.setValue(c == null ? 1.0 : c.speedApplied);

        placeDialog(speedDialog, 60);
        blockFor(speedDialog);
        speedDialog.setVisible(true);
    }

    // кнопка прозрачности всегда выглядит активной, но без медиа-блока на наложении
    // просто ничего не делает (проверка внутри showOpacity)
    private void updateOpacityButton() {
    }

    private void showOpacity() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        List<TextClip> targets = fxOverlayList();
        if (targets == null || targets.isEmpty()) return;   // прозрачность — только для наложения

        final List<TextClip> tcs = new ArrayList<>(targets);
        final TextClip tc = tcs.get(0);
        final double old = Math.max(0, Math.min(1, tc.opacity));
        final int startPct = (int) Math.round(old * 100);

        JDialog d = new JDialog(this, T("Opacity", "Прозрачность"), false);
        d.setResizable(false);

        JPanel p = dialogContent();

        final JLabel val = label(startPct + "%", TEXT, 12, false);
        val.setAlignmentX(Component.CENTER_ALIGNMENT);

        final boolean[] pushed = {false};
        final KnobSlider sl = new KnobSlider(BLUE);
        sl.setPreferredSize(new Dimension(160, 22));
        sl.setRange(1.0, 100.0);
        sl.setValue(startPct);
        sl.addListener(v -> {
            int pct = (int) Math.round(v);
            val.setText(pct + "%");
            if (!pushed[0]) {
                pushUndo();          // снимок до изменения — один на всё окно
                pushed[0] = true;
            }
            tc.opacity = Math.max(0.01, pct / 100.0);   // 0% не даём — блок не должен исчезать насовсем
            for (TextClip t : tcs) {
                t.opacity = Math.max(0.01, pct / 100.0);
            }
            if (previewArea != null) previewArea.repaint();
            if (overlayStrip != null) overlayStrip.repaint();
        });

        p.add(val);
        p.add(Box.createVerticalStrut(10));
        p.add(sl);

        JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
        apply.setAlignmentX(Component.CENTER_ALIGNMENT);
        bindCtrlS(d, apply);
        apply.addActionListener(e -> {
            int pct = (int) Math.round(sl.getValue());
            double nv = Math.max(0.01, pct / 100.0);
            boolean any = false;
            for (TextClip t : tcs) {
                if (Math.abs(nv - t.opacity) > 0.0001) any = true;
            }
            if (!pushed[0] && any) pushUndo();
            for (TextClip t : tcs) {
                t.opacity = nv;
            }
            d.setVisible(false);
            updateOpacityButton();
            if (previewArea != null) previewArea.repaint();
            if (overlayStrip != null) overlayStrip.repaint();
        });
        p.add(Box.createVerticalStrut(12));
        p.add(apply);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    private void showOverlaySpeed() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        List<TextClip> targets = fxOverlayList();
        if (targets == null || targets.isEmpty()) return;
        final List<TextClip> tcs = new ArrayList<>();
        for (TextClip t : targets) {
            if (t.isMedia()) tcs.add(t);   // текст скорости не имеет
        }
        if (tcs.isEmpty()) return;

        final TextClip first = tcs.get(0);
        JDialog d = new JDialog(this, T("Speed", "Скорость"), false);
        d.setResizable(false);
        JPanel p = dialogContent();

        final JLabel val = label(String.format(Locale.US, "%.2fx", first.speedApplied), TEXT, 12, false);
        val.setAlignmentX(Component.CENTER_ALIGNMENT);

        final KnobSlider sl = new KnobSlider(BLUE);
        sl.setPreferredSize(new Dimension(160, 22));
        sl.setRange(0.25, 4.0);
        sl.setValue(Math.max(0.25, Math.min(4.0, first.speedApplied)));
        sl.addListener(v -> val.setText(String.format(Locale.US, "%.2fx", v)));

        p.add(val);
        p.add(Box.createVerticalStrut(10));
        p.add(sl);

        JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
        apply.setAlignmentX(Component.CENTER_ALIGNMENT);
        bindCtrlS(d, apply);
        apply.addActionListener(e -> {
            double target = sl.getValue();
            pushUndo();
            for (TextClip t : tcs) {
                if (t.isVideo()) {
                    t.speedApplied = target;   // длина на таймлайне та же, быстрее играет исходник
                } else {
                    // фото: скорость меняет длительность, как у блоков видеодорожки
                    double prev = Math.max(0.01, t.speedApplied);
                    double ratio = target / prev;
                    double len = Math.max(MIN_CLIP, t.len() / ratio);
                    t.end = t.start + len;
                    t.speedApplied = target;
                }
            }
            d.setVisible(false);
            stopOverlayAudio();
            if (playing) syncOverlayAudio(playheadVideo);
            refreshOverlay();
        });
        p.add(Box.createVerticalStrut(12));
        p.add(apply);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    private void showOverlayVolume() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        List<TextClip> targets = fxOverlayList();
        if (targets == null || targets.isEmpty()) return;
        final List<TextClip> tcs = new ArrayList<>();
        for (TextClip t : targets) {
            if (t.isVideo()) tcs.add(t);
        }
        if (tcs.isEmpty()) return;   // у текста и фото звука нет

        final TextClip first = tcs.get(0);
        JDialog d = new JDialog(this, T("Volume", "Громкость"), false);
        d.setResizable(false);
        JPanel p = dialogContent();

        final JLabel val = label(Math.round(first.volApplied * 100) + "%", TEXT, 12, false);
        val.setAlignmentX(Component.CENTER_ALIGNMENT);

        final KnobSlider sl = new KnobSlider(ORANGE);
        sl.setPreferredSize(new Dimension(160, 22));
        sl.setRange(0.0, 5.0);
        sl.setValue(Math.max(0, Math.min(5, first.volApplied)));
        sl.addListener(v -> val.setText(Math.round(v * 100) + "%"));

        p.add(val);
        p.add(Box.createVerticalStrut(10));
        p.add(sl);

        JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
        apply.setAlignmentX(Component.CENTER_ALIGNMENT);
        bindCtrlS(d, apply);
        apply.addActionListener(e -> {
            double target = sl.getValue();
            pushUndo();
            for (TextClip t : tcs) {
                t.volApplied = target;
                t.audioOff = target <= 0.001;   // 0% = «без звука»
            }
            d.setVisible(false);
            stopOverlayAudio();
            if (playing) syncOverlayAudio(playheadVideo);
            if (overlayStrip != null) overlayStrip.repaint();
        });
        p.add(Box.createVerticalStrut(12));
        p.add(apply);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    private void showVolume() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (lastSelOverlay()) {
            showOverlayVolume();   // громкость видео-наложения
            return;
        }
        if (projectEmpty()) return;

        List<Clip> vTargets = fxList(FX_VOL);
        if (vTargets == null || vTargets.isEmpty()) return;
        fxTarget = vTargets.get(0);
        fxTargets = vTargets;

        if (volumeDialog == null || !volumeDialog.isDisplayable()) {
            volumeDialog = new JDialog(this, T("Volume", "Громкость"), false);
            attachFlash(volumeDialog);
            volumeDialog.setResizable(false);

            JPanel p = dialogContent();

            JLabel val = label("100%", TEXT, 12, false);
            val.setAlignmentX(Component.CENTER_ALIGNMENT);

            sVolume = new KnobSlider(ORANGE);
            sVolume.setPreferredSize(new Dimension(160, 22));
            sVolume.setRange(0.0, 5.0);
            sVolume.setValue(1.0);
            sVolume.addListener(v -> val.setText(Math.round(v * 100) + "%"));

            p.add(val);
            p.add(Box.createVerticalStrut(10));
            p.add(sVolume);

            JButton apply = flat(T("Apply", "Применить"), GREEN, Color.BLACK, 120, 26);
            apply.setAlignmentX(Component.CENTER_ALIGNMENT);
            bindCtrlS(volumeDialog, apply);
            apply.addActionListener(e -> {
                List<Clip> targets = fxTargets;
                if (targets == null || targets.isEmpty()) {
                    volumeDialog.setVisible(false);
                    return;
                }

                final double target = sVolume.getValue();
                final List<Clip> changed = new ArrayList<>();
                final List<Double> olds = new ArrayList<>();
                for (Clip c : targets) {
                    if (c.photo) continue;
                    if (Math.abs(target - c.volApplied) < 0.005) continue;
                    changed.add(c);
                    olds.add(c.volApplied);
                }
                if (changed.isEmpty()) {
                    volumeDialog.setVisible(false);
                    return;
                }

                pendingRevert = () -> {
                    for (int i = 0; i < changed.size(); i++) {
                        changed.get(i).volApplied = olds.get(i);
                        changed.get(i).audioOff = olds.get(i) <= 0.001;
                    }
                };

                pushUndo();
                for (Clip c : changed) {
                    c.volApplied = target;
                    c.audioOff = target <= 0.001;   // 0% = «без звука»
                }
                volumeDialog.setVisible(false);
                bakeManyAsync(changed);
            });
            p.add(Box.createVerticalStrut(12));
            p.add(apply);

            volumeDialog.setContentPane(p);
            volumeDialog.pack();
        }

        Clip c = fxClip();
        sVolume.setValue(c == null ? 1.0 : c.volApplied);

        placeDialog(volumeDialog, 60);
        blockFor(volumeDialog);
        volumeDialog.setVisible(true);
    }

    private String shortName(String name) {
        if (name.length() <= 16) return name;
        return name.substring(0, 15) + "…";
    }

    private void recenterBusy() {
        if (busyDialog != null && busyDialog.isShowing()) {
            busyDialog.setLocationRelativeTo(this);
        }
    }

    private volatile boolean bakeCanceled = false;
    private volatile Process bakeProc = null;
    private boolean busyWanted = false;
    private boolean busyBlocked = false;

    private void showBusy(String text) {
        busyDialog = new JDialog(this, "ZimCut", false);
        busyDialog.setUndecorated(true);

        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 2),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        JLabel l = label(text, TEXT, 12, false);
        busyLabel = l;
        // полоска честная: пока прогресса нет — бегущая, как придёт цифра — станет шкалой 0..100
        final JProgressBar pb = new JProgressBar(0, 100);
        pb.setIndeterminate(true);
        pb.setPreferredSize(new Dimension(150, 8));
        pb.setMinimumSize(new Dimension(150, 8));
        pb.setBorderPainted(false);
        pb.setForeground(BLUE);
        pb.setBackground(PANEL);
        busyProgress = pb;
        busyPct = label("", TEXT, 11, false);
        busyPct.setPreferredSize(new Dimension(34, 16));
        busyPct.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton cancel = flat(T("Cancel", "Отмена"), GRAY_BTN, TEXT, 90, 24);
        cancel.addActionListener(e -> {
            bakeCanceled = true;
            if (pendingRevert != null) {
                pendingRevert.run();
                pendingRevert = null;
                refreshTimeline();
                if (previewArea != null) previewArea.repaint();
            }
            Process pr = bakeProc;
            if (pr != null) {
                try {
                    pr.destroyForcibly();
                } catch (Exception ignored) {
                }
            }
            hideBusy();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(busyPct);
        right.add(pb);
        right.add(cancel);

        p.add(l, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);

        busyDialog.setContentPane(p);
        busyDialog.pack();
        busyDialog.setLocationRelativeTo(this);
        attachFlash(busyDialog);

        busyWanted = true;
        SwingUtilities.invokeLater(() -> {
            if (busyWanted && busyDialog != null) {
                blockFor(busyDialog);
                busyBlocked = true;
                busyDialog.setVisible(true);
            }
        });
    }

    // реальный прогресс плашки, 0..100; отрицательное число — снова «бегущая» полоска
    private void setBusyProgress(final int pct) {
        SwingUtilities.invokeLater(() -> {
            JProgressBar pb = busyProgress;
            if (pb == null) return;
            if (pct < 0) {
                pb.setIndeterminate(true);
                if (busyPct != null) busyPct.setText("");
                return;
            }
            int v = Math.max(0, Math.min(100, pct));
            if (pb.isIndeterminate()) pb.setIndeterminate(false);
            pb.setValue(v);
            if (busyPct != null) busyPct.setText(v + "%");
        });
    }

    // блоки применяются пачкой: полоска считает прогресс по всем блокам сразу
    private volatile int bakePartNo = 1;
    private volatile int bakePartAll = 1;

    private void hideBusy() {
        busyWanted = false;
        busyLabel = null;
        busyProgress = null;
        busyPct = null;
        if (busyDialog != null) {
            busyDialog.dispose();
            busyDialog = null;
        }
        // плашка могла быть закрыта до того, как её успели показать,
        // и тогда блокировка проекта оставалась висеть — снимаем явно
        if (busyBlocked) {
            busyBlocked = false;
            setUiBlocked(false);
        }
    }

    private void bakeAsync(Clip c) {
        final List<Clip> list = listOf(c);
        final int idx = list.indexOf(c);
        if (idx < 0) return;

        bakeCanceled = false;
        bakePartAll = 1;
        bakePartNo = 1;
        showBusy(T("Applying…", "Применение…"));

        new Thread(() -> {
            Object[] res = doBake(c);
            SwingUtilities.invokeLater(() -> {
                hideBusy();
                pendingRevert = null;
                if (bakeCanceled) return;
                if (res[0] != null) {
                    showNote(T("Effect", "Эффект"),
                            T("Failed to apply effect:", "Не удалось применить эффект:")
                                    + "\n" + res[0], RED);
                    return;
                }
                Clip nc = (Clip) res[1];
                if (idx >= 0 && idx < list.size()) {
                    list.set(idx, nc);
                }
                if (selectedClip == c) selectedClip = nc;   // выделение едет на новый блок
                refreshTimeline();
            });
        }).start();
    }

    // последовательная запись нескольких блоков за один проход (мультивыделение)
    private void bakeManyAsync(final List<Clip> targets) {
        if (targets == null || targets.isEmpty()) return;
        if (targets.size() == 1) {
            bakeAsync(targets.get(0));
            return;
        }

        bakeCanceled = false;
        bakePartAll = targets.size();
        bakePartNo = 1;
        showBusy(T("Applying…", "Применение…"));

        new Thread(() -> {
            String err = null;
            for (final Clip c : targets) {
                if (bakeCanceled) break;
                final List<Clip> list = listOf(c);
                if (list.indexOf(c) < 0) continue;
                Object[] res = doBake(c);   // bakePartNo — номер текущего блока в пачке
                if (res[0] != null) {
                    err = String.valueOf(res[0]);
                    break;
                }
                final Clip nc = (Clip) res[1];
                SwingUtilities.invokeLater(() -> {
                    int i = list.indexOf(c);
                    if (i >= 0) list.set(i, nc);
                    if (selectedClip == c) selectedClip = nc;
                    refreshTimeline();
                });
                bakePartNo++;   // блок готов — полоска идёт дальше
            }
            final String e = err;
            SwingUtilities.invokeLater(() -> {
                hideBusy();
                pendingRevert = null;
                if (bakeCanceled) return;
                if (e != null) {
                    showNote(T("Effect", "Эффект"),
                            T("Failed to apply effect:", "Не удалось применить эффект:")
                                    + "\n" + e, RED);
                }
            });
        }).start();
    }

    // цепочка atempo для скоростей вне диапазона 0.5..2.0
    private String atempoChain(double tempo) {
        StringBuilder b = new StringBuilder();
        double t = tempo;
        while (t > 2.0001) {
            b.append(",atempo=2.0");
            t /= 2.0;
        }
        while (t < 0.4999) {
            b.append(",atempo=0.5");
            t /= 0.5;
        }
        b.append(",atempo=").append(fmtNum(t));
        return b.toString();
    }

    private void addAtempo(List<String> af, double tempo) {        double t = tempo;
        while (t > 2.0001) {
            af.add("atempo=2.0");
            t /= 2.0;
        }
        while (t < 0.4999) {
            af.add("atempo=0.5");
            t /= 0.5;
        }
        af.add("atempo=" + fmtNum(t));
    }

    private Object[] doBake(Clip c) {
        String dir = resolveFfmpegDir();
        if (dir == null) return new Object[]{"ffmpeg not found.", null};

        File src = c.srcFile != null ? c.srcFile : c.file;
        if (src == null) return new Object[]{"clip has no file.", null};

        double s0 = c.srcFile != null ? c.srcStart : c.start;
        double s1 = c.srcFile != null ? c.srcEnd : c.end;
        double inDur = Math.max(0.01, s1 - s0);
        double outDur = inDur / Math.max(0.01, c.speedApplied);

        boolean videoSrc = hasStream(src, dir, "v");
        boolean audioSrc = hasStream(src, dir, "a");

        File tempDir = new File(DIR_EFFECTS);
        tempDir.mkdirs();
        File out = new File(tempDir, "fx_" + System.currentTimeMillis()
                + (videoSrc ? ".mp4" : ".m4a"));

        List<String> vf = new ArrayList<>();
        List<String> af = new ArrayList<>();

        if (Math.abs(c.speedApplied - 1.0) > 0.001) {
            vf.add("setpts=PTS/" + fmtNum(c.speedApplied));
            addAtempo(af, c.speedApplied);
        }

        double fadeIn = Math.min(c.fadeInApplied, outDur);
        double fadeOut = Math.min(c.fadeOutApplied, outDur);
        double aIn = Math.min(c.audioInApplied, outDur);
        double aOut = Math.min(c.audioOutApplied, outDur);

        if (fadeIn > 0) {
            vf.add("fade=t=in:st=0:d=" + fmtNum(fadeIn));
        }
        if (fadeOut > 0) {
            vf.add("fade=t=out:st=" + fmtNum(Math.max(0, outDur - fadeOut))
                    + ":d=" + fmtNum(fadeOut));
        }
        if (aIn > 0) {
            af.add("afade=t=in:st=0:d=" + fmtNum(aIn));
        }
        if (aOut > 0) {
            af.add("afade=t=out:st=" + fmtNum(Math.max(0, outDur - aOut))
                    + ":d=" + fmtNum(aOut));
        }
        if (audioSrc && Math.abs(c.volApplied - 1.0) > 0.001) {
            af.add("volume=" + fmtNum(c.volApplied));
        }

        // БЫСТРЫЙ ПУТЬ. Видео не меняется вовсе (только громкость/фейды звука):
        // поток можно просто КОПИРОВАТЬ — вместо минут перекодирования остаются секунды.
        // Но рез обязан попасть ровно в ключевой кадр, иначе блок сдвинется.
        boolean copyVideo = videoSrc && vf.isEmpty() && keyframeHit(dir, src, s0);

        String err = runBakeFfmpeg(bakeCmd(dir, src, s0, inDur, vf, af,
                videoSrc, audioSrc, copyVideo, out), outDur);
        if (err != null && copyVideo) {
            out.delete();   // копия не легла в контейнер — честно перекодируем, как раньше
            err = runBakeFfmpeg(bakeCmd(dir, src, s0, inDur, vf, af,
                    videoSrc, audioSrc, false, out), outDur);
        }
        if (err != null) return new Object[]{"ffmpeg: " + err, null};

        double dur = probeDuration(out, dir);
        if (dur <= 0) return new Object[]{"could not read the result.", null};

        Clip nc = new Clip(c.name, out, 0, dur);
        nc.headGap = 0;
        nc.srcFile = src;
        nc.fileDur = dur;
        nc.srcStart = s0;
        nc.srcEnd = s1;
        nc.photo = false;
        nc.speed = 1.0;
        nc.speedApplied = c.speedApplied;
        nc.volApplied = c.volApplied;
        nc.fadeInApplied = c.fadeInApplied;
        nc.fadeOutApplied = c.fadeOutApplied;
        nc.audioInApplied = c.audioInApplied;
        nc.audioOutApplied = c.audioOutApplied;
        nc.hasSpeed = c.hasSpeed;
        nc.audioOff = c.audioOff;
        nc.transitionAfter = c.transitionAfter;
        nc.transitionAudio = c.transitionAudio;
        // позиция на свободной дорожке №2 — такая же часть блока, как имя и файл.
        // Раньше эффект её не переносил: блок падал в «стык в стык», рендер ставил
        // его в самый конец дорожки — и голос после рендера «пропадал»
        nc.freePos = c.freePos;
        nc.pos = c.pos;
        // обрезка блока (ручная или авто под 9:16) — часть блока, эффект её не снимает
        nc.cropX = c.cropX;
        nc.cropY = c.cropY;
        nc.cropW = c.cropW;
        nc.cropH = c.cropH;

        ensureThumb(nc);
        ensureWav(nc);

        return new Object[]{null, nc};
    }

    // команда пережатия блока для плашки «Применение…»
    // copyVideo = перекодирование не нужно: видео идёт как есть (ключевой кадр пойман)
    private List<String> bakeCmd(String dir, File src, double s0, double inDur,
                                 List<String> vf, List<String> af,
                                 boolean videoSrc, boolean audioSrc,
                                 boolean copyVideo, File out) {
        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-v");
        cmd.add("error");
        cmd.add("-ss");
        cmd.add(fmtNum(s0));
        cmd.add("-t");
        cmd.add(fmtNum(inDur));
        cmd.add("-i");
        cmd.add(src.getAbsolutePath());

        if (videoSrc) {
            if (copyVideo) {
                cmd.add("-c:v");
                cmd.add("copy");
            } else {
                if (!vf.isEmpty()) {
                    cmd.add("-vf");
                    cmd.add(String.join(",", vf));
                }
                cmd.add("-c:v");
                cmd.add("libx264");
                // промежуточный файл: важна скорость, битрейт не жалеем
                cmd.add("-preset");
                cmd.add("ultrafast");
                cmd.add("-crf");
                cmd.add("17");
                cmd.add("-pix_fmt");
                cmd.add("yuv420p");
            }
        } else {
            cmd.add("-vn");
        }

        if (audioSrc) {
            if (!af.isEmpty()) {
                cmd.add("-af");
                cmd.add(String.join(",", af));
            }
            cmd.add("-c:a");
            cmd.add("aac");
            cmd.add("-b:a");
            cmd.add("192k");
        } else {
            cmd.add("-an");
        }

        cmd.add("-progress");
        cmd.add("pipe:1");
        cmd.add("-nostats");
        cmd.add(out.getAbsolutePath());
        return cmd;
    }

    // старт блока ровно на ключевом кадре? тогда рез копией ничего не сдвинет
    private boolean keyframeHit(String dir, File f, double s0) {
        if (s0 <= 0.05) return true;   // с самого начала файла рез всегда точный
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-read_intervals", fmtNum(Math.max(0, s0 - 4)) + "%+" + fmtNum(8),
                    "-select_streams", "v:0",
                    "-show_entries", "packet=pts_time,flags",
                    "-of", "csv=p=0",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String dump = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            p.waitFor();
            double best = -1;
            for (String line : dump.split("\\R")) {
                int comma = line.indexOf(',');
                if (comma <= 0) continue;
                String flags = line.substring(comma + 1).trim();
                if (flags.indexOf('K') < 0) continue;   // K = ключевой кадр
                try {
                    double t = Double.parseDouble(line.substring(0, comma).trim());
                    if (t <= s0 + 0.034 && t > best) best = t;
                } catch (NumberFormatException ignored) {
                }
            }
            return best >= 0 && Math.abs(best - s0) <= 0.034;
        } catch (Exception e) {
            return false;
        }
    }

    // то же, что runFfmpeg, но читает -progress: полоска в плашке двигается по-настоящему
    private String runBakeFfmpeg(List<String> cmd, double total) {
        try {
            ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            bakeProc = p;

            StringBuilder log = new StringBuilder();
            double lastUs = -1;
            long lastMove = System.currentTimeMillis();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (bakeCanceled || renderCanceled) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        break;
                    }
                    // сторож: слишком долго без движения — считаем зависанием
                    if (System.currentTimeMillis() - lastMove > 300000) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        return "stalled";
                    }
                    log.append(line).append('\n');
                    if (log.length() > 4000) log.delete(0, log.length() - 2000);
                    int k = line.indexOf("out_time_us=");
                    if (k >= 0 && total > 0) {
                        try {
                            double us = Double.parseDouble(line.substring(k + 12).trim());
                            if (us > lastUs + 1000) {
                                lastUs = us;
                                lastMove = System.currentTimeMillis();
                            }
                            double frac = Math.min(1.0, us / 1000000.0 / total);
                            setBusyProgress((int) Math.round(
                                    ((bakePartNo - 1) + frac) / Math.max(1, bakePartAll) * 100));
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            int code = p.waitFor();
            bakeProc = null;
            if (bakeCanceled || renderCanceled) return "cancelled";
            if (code != 0) return "code " + code + "\n" + log;
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    private void bakePhoto(Clip c) {
        if (c == null || c.baking) return;
        if (!videoClips.contains(c)) return;

        c.baking = true;
        bakeCanceled = false;
        bakePartAll = 1;
        bakePartNo = 1;
        showBusy(T("Applying…", "Применение…"));

        new Thread(() -> {
            Object[] res = doBakePhoto(c);
            SwingUtilities.invokeLater(() -> {
                c.baking = false;
                hideBusy();
                if (bakeCanceled) return;
                if (res[0] != null) {
                    showNote(T("Photo", "Фото"),
                            T("Failed to apply photo:", "Не удалось применить фото:")
                                    + "\n" + res[0], RED);
                    return;
                }
                refreshTimeline();
                if (previewArea != null) previewArea.repaint();
            });
        }).start();
    }

    private Object[] doBakePhoto(Clip c) {
        String dir = resolveFfmpegDir();
        if (dir == null) return new Object[]{"ffmpeg not found."};

        File img = c.srcFile != null ? c.srcFile : c.file;
        if (img == null || !img.exists()) return new Object[]{"no image."};

        double dur = Math.max(MIN_CLIP, c.len());

        File tempDir = new File(DIR_EFFECTS);
        tempDir.mkdirs();
        File out = new File(tempDir, "ph_" + System.currentTimeMillis() + ".mp4");

        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-loop");
        cmd.add("1");
        cmd.add("-t");
        cmd.add(fmtNum(dur));
        cmd.add("-i");
        cmd.add(img.getAbsolutePath());
        double fi = Math.min(c.fadeInApplied, dur);
        double fo = Math.min(c.fadeOutApplied, dur);
        StringBuilder vf = new StringBuilder(
                "scale=" + previewW() + ":" + previewH() + ":force_original_aspect_ratio=decrease,"
                        + "pad=" + previewW() + ":" + previewH() + ":(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30");
        if (fi > 0) vf.append(",fade=t=in:st=0:d=").append(fmtNum(fi));
        if (fo > 0) {
            vf.append(",fade=t=out:st=").append(fmtNum(Math.max(0, dur - fo)))
                    .append(":d=").append(fmtNum(fo));
        }

        cmd.add("-vf");
        cmd.add(vf.toString());
        cmd.add("-c:v");
        cmd.add("libx264");
        cmd.add("-threads");
        cmd.add(String.valueOf(EXPORT_THREADS));
        cmd.add("-preset");
        cmd.add("veryfast");
        cmd.add("-crf");
        cmd.add("20");
        cmd.add("-pix_fmt");
        cmd.add("yuv420p");
        cmd.add("-an");
        cmd.add("-progress");
        cmd.add("pipe:1");
        cmd.add("-nostats");
        cmd.add(out.getAbsolutePath());

        String err = runBakeFfmpeg(cmd, dur);
        if (err != null) return new Object[]{"ffmpeg: " + err};

        c.file = out;
        c.start = 0;
        c.end = dur;
        c.fileDur = dur;
        c.photo = true;
        if (c.srcFile == null) c.srcFile = img;

        return new Object[]{null};
    }

    private boolean hasStream(File f, String dir, String type) {
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-select_streams", type,
                    "-show_entries", "stream=index",
                    "-of", "csv=p=0",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            return !out.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private void chooseCover() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(T("Choose cover image", "Выбери картинку для обложки"));
        fc.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg", "bmp", "webp"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            coverFile = fc.getSelectedFile();
            updateCoverLabel();
            // сразу сохраняем, чтобы обложка не потерялась при перезаходе
            if (currentProjectFile != null) writeProject(currentProjectFile, false);
        }
    }

    // обложка из превью (Ctrl+Shift+C) лежит в Cache\Covers с именем cover_*.jpg
    private boolean coverIsFrame() {
        if (coverFile == null || coverFile.getParentFile() == null) return false;
        String parent = coverFile.getParentFile().getAbsolutePath();
        String temp = new File(DIR_COVERS).getAbsolutePath();
        return coverFile.getName().startsWith("cover_") && parent.equalsIgnoreCase(temp);
    }

    // миниатюра обложки 16:9 (или серая плашка с «–»)
    class CoverThumb extends JComponent {
        private Image img;
        private String loaded;

        CoverThumb() {
            // мини-превью в пропорциях проекта: вертикаль — 9:16, горизонталь — 16:9
            int tw = verticalProject ? 29 : 52;
            int th = verticalProject ? 52 : 29;
            setPreferredSize(new Dimension(tw, th));
            setMinimumSize(new Dimension(tw, th));
            setMaximumSize(new Dimension(tw, th));
            setOpaque(false);
        }

        void refresh() {
            String p = (coverFile == null) ? null : coverFile.getAbsolutePath();
            if (p == null) {
                img = null;
                loaded = null;
                repaint();
                return;
            }
            if (p.equals(loaded)) {
                repaint();
                return;
            }
            loaded = p;
            img = null;
            try {
                img = ImageIO.read(coverFile);
            } catch (Exception ignored) {
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();
            if (img != null && img.getWidth(null) > 0) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                double ir = img.getWidth(null) / (double) Math.max(1, img.getHeight(null));
                int iw = w;
                int ih = (int) Math.round(w / ir);
                if (ih > h) {
                    ih = h;
                    iw = (int) Math.round(h * ir);
                }
                g2.drawImage(img, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            } else {
                g2.setColor(new Color(0x3A, 0x3D, 0x44));
                g2.fillRect(0, 0, w, h);
                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                String s = "–";
                g2.drawString(s, (w - fm.stringWidth(s)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(0, 0, w - 1, h - 1);
            g2.dispose();
        }
    }

    private void updateCoverLabel() {
        if (exportCoverLbl != null) {
            if (coverFile == null) {
                exportCoverLbl.setText(T("not chosen", "не выбрано"));
            } else if (coverIsFrame()) {
                exportCoverLbl.setText(T("Saved from frame!", "Сохранено из кадра!"));
            } else {
                exportCoverLbl.setText(T("Saved from photo!", "Сохранено из фото!"));
            }
            exportCoverLbl.setToolTipText(coverFile == null ? null : coverFile.getAbsolutePath());
        }
        if (coverThumb != null) coverThumb.refresh();
    }

    // любое окно блокирует проект (как окно рендера): Esc = закрыть/отмена,
    // Ctrl+S (где есть) = применить и закрыть
    private void blockFor(JDialog d) {
        if (d == null) return;
        if (Boolean.TRUE.equals(d.getRootPane().getClientProperty("zimBlock"))) {
            setUiBlocked(true);
            return;
        }
        d.getRootPane().putClientProperty("zimBlock", Boolean.TRUE);
        // окно может закрыться и через dispose, и через setVisible(false), и крестиком —
        // ловим все три случая, иначе блокировка проекта зависает
        d.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setUiBlocked(false);
            }

            @Override
            public void windowClosing(WindowEvent e) {
                setUiBlocked(false);
            }
        });
        d.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentHidden(ComponentEvent e) {
                setUiBlocked(false);
            }
        });
        JRootPane rp = d.getRootPane();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escCloseZim");
        rp.getActionMap().put("escCloseZim", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                d.dispose();
            }
        });
        setUiBlocked(true);
    }

    // Ctrl+S в любом окне эффектов = «Применить» (без рендера)
    // блокировка всего UI главного окна на время рендера (стеклянная панель съедает клики)
    private JComponent uiBlocker;

    private void setUiBlocked(boolean blocked) {
        if (uiBlocker == null) {
            uiBlocker = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                }
            };
            uiBlocker.setOpaque(false);
            MouseAdapter eat = new MouseAdapter() {
            };
            uiBlocker.addMouseListener(eat);
            uiBlocker.addMouseMotionListener(eat);
            uiBlocker.addMouseWheelListener(eat);
            setGlassPane(uiBlocker);
        }
        uiBlocker.setVisible(blocked);
    }

    private static void bindCtrlS(JDialog d, JButton apply) {
        if (d == null || apply == null) return;
        JRootPane rp = d.getRootPane();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "applyCtrlS");
        rp.getActionMap().put("applyCtrlS", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (apply.isEnabled()) apply.doClick();
            }
        });
    }

    private static final Map<String, Image> OVERLAY_IMG_CACHE = new HashMap<>();

    private static boolean isImageName(String n) {
        return n.matches(".*\\.(png|jpg|jpeg|bmp|gif)$");
    }

    private static boolean isVideoName(String n) {
        return n.matches(".*\\.(mp4|mkv|mov|webm|avi|m4v)$");
    }

    private static boolean isAudioName(String n) {
        return n.matches(".*\\.(mp3|wav|m4a|aac|ogg|flac|opus)$");
    }

    private int[] probeVideoSize(File f, String dir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-select_streams", "v:0",
                    "-show_entries", "stream=width,height",
                    "-of", "default=nw=1:nk=1", f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            String[] parts = out.split("\\s+");
            if (parts.length >= 2) {
                return new int[]{Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())};
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // размеры исходника наложения: картинка или видео
    private Dimension overlaySourceSize(TextClip tc) {
        if (tc.isVideo()) {
            double vw = tc.vidW > 0 ? tc.vidW
                    : (tc.vidFrame != null ? tc.vidFrame.getWidth(null) : 16);
            double vh = tc.vidH > 0 ? tc.vidH
                    : (tc.vidFrame != null ? tc.vidFrame.getHeight(null) : 9);
            return new Dimension(Math.max(1, (int) Math.round(vw)),
                    Math.max(1, (int) Math.round(vh)));
        }
        Image img = overlayImageOf(tc);
        return new Dimension(img == null ? 1 : Math.max(1, img.getWidth(null)),
                img == null ? 1 : Math.max(1, img.getHeight(null)));
    }

    private Image overlayImageOf(TextClip tc) {
        if (tc.image == null) return null;
        if (tc.imgCache != null) return tc.imgCache;
        try {
            String key = tc.image.getAbsolutePath() + "|" + tc.image.lastModified();
            Image cached = OVERLAY_IMG_CACHE.get(key);
            if (cached == null) {
                BufferedImage bi = ImageIO.read(tc.image);
                if (bi == null) return null;
                cached = bi;
                OVERLAY_IMG_CACHE.put(key, bi);
            }
            tc.imgCache = cached;
            return cached;
        } catch (Exception e) {
            return null;
        }
    }

    // размер картинки/видео на кадре: высота = size * высота кадра (0 = авто 0.4)
    private Dimension imageBoxPx(TextClip tc, int w, int h) {
        Dimension src = overlaySourceSize(tc);
        // обрезка меняет и пропорции видимой части
        double iw = Math.max(1, src.width * (tc.cropW > 0.0001 ? tc.cropW : 1));
        double ih = Math.max(1, src.height * (tc.cropH > 0.0001 ? tc.cropH : 1));
        if (tc.fullscreen) {
            // вписываем в кадр целиком, с учётом поворота
            double rad = Math.toRadians(tc.rot);
            double cs = Math.abs(Math.cos(rad));
            double sn = Math.abs(Math.sin(rad));
            double k = Math.min(w / (iw * cs + ih * sn), h / (iw * sn + ih * cs));
            return new Dimension(Math.max(2, (int) Math.round(iw * k)),
                    Math.max(2, (int) Math.round(ih * k)));
        }
        double fh = (tc.size > 0.0001 ? tc.size : 0.4) * h;
        fh = Math.min(fh, h * 0.8);          // запас, чтобы кружки не лезли за превью
        if (fh < h * 0.12) fh = h * 0.12;    // и не сжимались в точку
        double fw = fh * iw / ih;
        if (fw > w * 0.9) {
            fw = w * 0.9;
            fh = fw * ih / iw;
        }
        return new Dimension(Math.max(2, (int) Math.round(fw)), Math.max(2, (int) Math.round(fh)));
    }

    private void paintImageInto(Graphics2D g, TextClip tc, int w, int h, double alpha) {
        Image img = tc.isVideo() ? tc.vidFrame : overlayImageOf(tc);
        if (img == null || alpha <= 0.01) return;
        Dimension d = imageBoxPx(tc, w, h);
        int cx = (int) Math.round(tc.cx * w);
        int cy = (int) Math.round(tc.cy * h);

        int iw = Math.max(1, img.getWidth(null));
        int ih = Math.max(1, img.getHeight(null));
        int sx = (int) Math.round(tc.cropX * iw);
        int sy = (int) Math.round(tc.cropY * ih);
        int sw = Math.max(1, (int) Math.round(tc.cropW * iw));
        int sh = Math.max(1, (int) Math.round(tc.cropH * ih));
        if (sx + sw > iw) sw = iw - sx;
        if (sy + sh > ih) sh = ih - sy;

        AffineTransform old = g.getTransform();
        Composite oldC = g.getComposite();
        g.rotate(Math.toRadians(tc.rot), cx, cy);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                (float) Math.max(0, Math.min(1, alpha))));
        // 9-аргументный drawImage ждёт КОНЕЧНЫЕ координаты (dx2/dy2), а не ширину/высоту
        g.drawImage(img, cx - d.width / 2, cy - d.height / 2,
                cx - d.width / 2 + d.width, cy - d.height / 2 + d.height,
                sx, sy, sx + sw, sy + sh, null);
        g.setComposite(oldC);
        g.setTransform(old);
    }

    private void paintOverlayInto(Graphics2D g, TextClip tc, int w, int h, double alpha) {
        if (tc.isMedia()) paintImageInto(g, tc, w, h, alpha);
        else paintTextInto(g, tc, w, h, alpha);
    }

    private void paintTextInto(Graphics2D g, TextClip tc, int w, int h, double alpha) {
        String txt = tc.text == null ? "" : tc.text.trim();
        if (txt.isEmpty() || alpha <= 0.01) return;

        int fs = (tc.size > 0.0001)
                ? (int) Math.round(tc.size * h)
                : Math.max(8, (int) Math.round(h / 14.0));
        fs = Math.max(6, fs);
        fs = Math.min(fs, maxFontFor(txt, w, h));

        Font f = new Font("Dialog", Font.BOLD, fs);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();

        String[] lines = txt.split("\n");
        int cx = (int) Math.round(tc.cx * w);
        int cy = (int) Math.round(tc.cy * h);

        AffineTransform old = g.getTransform();
        g.rotate(Math.toRadians(tc.rot), cx, cy);

        int lh = Math.max(fm.getHeight(), emojiSize(fs) + 2);
        int totalH = lines.length * lh;
        int ty = cy - totalH / 2 + fm.getAscent();
        for (String ln : lines) {
            int tw = emojiLineWidth(ln, fm, fs);
            int tx = cx - tw / 2;
            drawEmojiLine(g, ln, f, fs, tx, ty, alpha);
            ty += lh;
        }
        g.setTransform(old);
    }

    private double textAlphaAt(TextClip tc, double t) {
        double alpha = 1.0;
        if (tc.fadeIn > 0.001) {
            double d = t - tc.start;
            if (d < tc.fadeIn) alpha = Math.min(alpha, Math.max(0, d / tc.fadeIn));
        }
        if (tc.fadeOut > 0.001) {
            double d = tc.end - t;
            if (d < tc.fadeOut) alpha = Math.min(alpha, Math.max(0, d / tc.fadeOut));
        }
        return alpha;
    }

    // быстрая запись JPEG с нужным качеством (0..1) — в разы легче и быстрее PNG
    private static void writeJpeg(BufferedImage img, File out, float quality) {
        try {
            javax.imageio.ImageWriter w = null;
            java.util.Iterator<javax.imageio.ImageWriter> it = ImageIO.getImageWritersByFormatName("jpeg");
            if (it.hasNext()) w = it.next();
            if (w == null) {
                ImageIO.write(img, "jpg", out);
                return;
            }
            try (javax.imageio.stream.ImageOutputStream ios =
                         ImageIO.createImageOutputStream(out)) {
                javax.imageio.ImageWriteParam p = w.getDefaultWriteParam();
                if (p.canWriteCompressed()) {
                    p.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                    p.setCompressionQuality(Math.max(0.1f, Math.min(1f, quality)));
                }
                w.setOutput(ios);
                w.write(null, new javax.imageio.IIOImage(img, null, null), p);
            } finally {
                w.dispose();
            }
        } catch (Exception e) {
            try {
                ImageIO.write(img, "jpg", out);
            } catch (Exception ignored) {
            }
        }
    }

    // Ctrl+Shift+G — сохранить текущий кадр превью в Videos\ZimCut\Previews
    // собранный кадр превью: кадр + переходы/фейды + наложения + текст (maxW=0 — без масштаба)
    private BufferedImage composePreviewImage(int maxW) {
        return composeFrameImage(maxW, false);
    }

    // кадр для Ctrl+Shift+C/G: ВСЕГДА отрендеренный кадр проекта (кроп + заливка как в финале),
    // кроме режима ручной обрезки — там нужен сырой кадр, который видит пользователь
    private BufferedImage composeRenderedImage(int maxW) {
        return composeFrameImage(maxW, true);
    }

    // настоящий кадр проекта в точке плейхеда: кроп + заливка + масштаб как в рендере
    private BufferedImage renderStillFrameImage() {
        try {
            if (cropUiRaw()) return null;   // ручная обрезка — берём сырой кадр превью
            Clip c = clipAt(videoClips, playheadVideo);
            if (c == null) return null;
            String dir = resolveFfmpegDir();
            if (dir == null) return null;
            File src = c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file;
            if (src == null || !src.exists()) return null;

            int w = previewW(), h = previewH();
            double local = Math.max(0, playheadVideo - clipStart(videoClips, c));
            double sp = Math.max(0.01, c.speedApplied);
            double at;
            if (c.photo) at = 0;
            else if (isBaked(c)) at = Math.max(0, clipFileOffset(c) + local * sp);
            else at = Math.max(0, c.start + local * sp);

            StringBuilder vf = new StringBuilder();
            if (croppedClip(c)) vf.append(cropFilter(c)).append(',');
            if (fillNeeded(c, src, dir, w / (double) h)) {
                int sw = Math.max(2, ((w / 8) / 2) * 2);
                int sh = Math.max(2, ((h / 8) / 2) * 2);
                vf.append("split=2[bgs][fgs];");
                vf.append("[bgs]scale=").append(w).append(":").append(h)
                        .append(":force_original_aspect_ratio=increase,crop=").append(w).append(":").append(h)
                        .append(",scale=").append(sw).append(":").append(sh).append(":flags=area,gblur=sigma=3")
                        .append(",scale=").append(w).append(":").append(h).append(":flags=bilinear[bgb];");
                vf.append("[fgs]scale=").append(w).append(":").append(h)
                        .append(":force_original_aspect_ratio=decrease:force_divisible_by=2[fgc];");
                vf.append("[bgb][fgc]overlay=(W-w)/2:(H-h)/2,setsar=1");
            } else {
                vf.append("scale=").append(w).append(":").append(h)
                        .append(":force_original_aspect_ratio=increase,crop=").append(w).append(":").append(h)
                        .append(",setsar=1");
            }
            byte[] bytes = grabFrameCapped(dir, src, at, vf.toString(), 2);
            if (bytes.length == 0) return null;
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            return null;
        }
    }

    private BufferedImage composeFrameImage(int maxW, boolean useRender) {
        try {
            Image base = null;
            boolean baseCanvas = false;
            Clip cur = clipAt(videoClips, playheadVideo);
            BufferedImage still = useRender ? renderStillFrameImage() : null;
            if (still != null) {
                base = still;
                baseCanvas = true;   // готовый кадр проекта — уже с кропом и полями
            } else if (cur != null && cur.photo) base = photoSource(cur);
            else if (frameFresh) {
                base = previewFrame;
                baseCanvas = previewFrameCanvas;
            }

            // кадр проекта — всегда под формат проекта (1280x720 или 720x1280)
            int w = previewW();
            int h = previewH();
            if (maxW > 0 && w > maxW) {
                h = Math.max(1, (int) Math.round(h * (double) maxW / w));
                w = maxW;
            }

            BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = bi.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, w, h);

            if (base != null) {
                int iw = base.getWidth(null);
                int ih = base.getHeight(null);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (baseCanvas) {
                    // готовый кадр проекта (прокси/скраб) — уже с кропом и полями
                    g.drawImage(base, 0, 0, w, h, null);
                } else if (iw > 0 && ih > 0) {
                    // обрезка: превью режет кадр на экране — сохранённый кадр режем так же,
                    // иначе выбранный из обрезанного блока кадр сохраняется необрезанным
                    double cx0 = 0, cy0 = 0, cw0 = 1, ch0 = 1;
                    if (cur != null) {
                        cx0 = cur.cropX;
                        cy0 = cur.cropY;
                        cw0 = cur.cropW;
                        ch0 = cur.cropH;
                    }
                    boolean croppedNow = cw0 < 0.9999 || ch0 < 0.9999
                            || cx0 > 0.0001 || cy0 > 0.0001;
                    int sx = 0, sy = 0, sw = iw, sh = ih;
                    if (croppedNow) {
                        sx = Math.max(0, (int) Math.round(cx0 * iw));
                        sy = Math.max(0, (int) Math.round(cy0 * ih));
                        sw = Math.max(1, (int) Math.round(cw0 * iw));
                        sh = Math.max(1, (int) Math.round(ch0 * ih));
                        if (sx + sw > iw) sw = iw - sx;
                        if (sy + sh > ih) sh = ih - sy;
                        if (sw < 1) sw = 1;
                        if (sh < 1) sh = 1;
                    }
                    // как в превью: вписываем по центру, без растяжения
                    double sc = Math.min(w / (double) sw, h / (double) sh);
                    int dw = Math.max(1, (int) Math.round(sw * sc));
                    int dh = Math.max(1, (int) Math.round(sh * sc));
                    g.drawImage(base, (w - dw) / 2, (h - dh) / 2,
                            (w - dw) / 2 + dw, (h - dh) / 2 + dh,
                            sx, sy, sx + sw, sy + sh, null);
                }
            }

            // затемнение перехода/фейда — как в превью
            double blackA = (base == null) ? 0
                    : Math.max(transitionAlpha(playheadVideo), clipFadeAlpha(playheadVideo));
            if (blackA > 0.001) {
                g.setColor(new Color(0, 0, 0, (int) Math.round(blackA * 255)));
                g.fillRect(0, 0, w, h);
            }

            // текст и картинки/видео на дорожке наложения
            for (TextClip tc : overlayClips) {
                if (playheadVideo + 1e-6 < tc.start || playheadVideo >= tc.end) continue;
                if (tc.isVideo() && tc.vidFrame == null) continue;
                double a = textAlphaAt(tc, playheadVideo)
                        * Math.max(0, Math.min(1, tc.opacity <= 0 ? 1 : tc.opacity));
                paintOverlayInto(g, tc, w, h, a);
            }
            g.dispose();
            return bi;
        } catch (Exception e) {
            return null;
        }
    }

    // картинка -> base64 JPEG (для хранения внутри .zim)
    private static String jpegBase64(BufferedImage bi, float q) {
        try {
            if (bi == null) return "";
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            java.util.Iterator<javax.imageio.ImageWriter> it = ImageIO.getImageWritersByFormatName("jpeg");
            if (!it.hasNext()) return "";
            javax.imageio.ImageWriter wr = it.next();
            try (javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(bos)) {
                javax.imageio.ImageWriteParam p = wr.getDefaultWriteParam();
                p.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                p.setCompressionQuality(Math.max(0.1f, Math.min(1f, q)));
                wr.setOutput(ios);
                wr.write(null, new javax.imageio.IIOImage(bi, null, null), p);
            } finally {
                wr.dispose();
            }
            return java.util.Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }

    // оранжевая галочка «кадр сохранён»: у каждой вспышки свой номер,
    // чтобы второй хоткей подряд не гасил её раньше времени и не давал зелёную
    private void flashSaveMark() {
        saveMarkGen++;
        final int gen = saveMarkGen;
        saveMarkOrange = true;
        saveMarkUntil = System.currentTimeMillis() + 1000;
        if (previewArea != null) previewArea.repaint();
        Timer t = new Timer(1050, ev -> {
            if (gen != saveMarkGen) return;   // вспышку уже перебили — чужую не трогаем
            saveMarkOrange = false;
            saveMarkUntil = 0;
            if (previewArea != null) previewArea.repaint();
        });
        t.setRepeats(false);
        t.start();
    }

    private void savePreviewImage() {
        try {
            BufferedImage bi = composeRenderedImage(0);   // всегда отрендеренный кадр проекта
            if (bi == null) return;

            File dir = new File(DIR_PREVIEWS);
            dir.mkdirs();
            String name = "preview_" + new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
            File out = new File(dir, name + ".jpg");
            int n = 2;
            while (out.isFile()) {
                out = new File(dir, name + "_" + n + ".jpg");
                n++;
            }
            writeJpeg(bi, out, 0.94f);

            // только оранжевая галочка — как у обложки (Ctrl+Shift+C), без подписей
            flashSaveMark();
        } catch (Exception ignored) {
        }
    }

    private void grabCoverFromPreview() {
        // обложка — ровно отрендеренный кадр проекта (кроп + заливка + наложения),
        // в режиме обрезки — то, что видно в превью
        if (clipAt(videoClips, playheadVideo) == null && previewFrame == null) return;
        BufferedImage bi = composeRenderedImage(0);
        if (bi == null) return;
        try {
            File dir = new File(DIR_COVERS);
            dir.mkdirs();
            File out = new File(dir, "cover_" + System.currentTimeMillis() + ".jpg");
            writeJpeg(bi, out, 0.95f);
            coverFile = out;
            updateCoverLabel();
            // сразу сохраняем в проект — обложка должна пережить перезаход
            if (currentProjectFile != null) writeProject(currentProjectFile, false);
            flashSaveMark();
        } catch (Exception ignored) {
        }
    }

    private static final BufferedImage MEASURE_IMG =
            new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    private static boolean textFits(String txt, int fs, int w, int h) {
        String[] lines = (txt == null ? "" : txt.trim()).split("\n");
        Graphics2D g = MEASURE_IMG.createGraphics();
        Font mf = new Font("Dialog", Font.BOLD, Math.max(6, fs));
        g.setFont(mf);
        FontMetrics fm = g.getFontMetrics();
        int bw = 1;
        for (String ln : lines) bw = Math.max(bw, emojiLineWidth(ln, fm, Math.max(6, fs)));
        int bh = Math.max(fm.getHeight(), lines.length * fm.getHeight());
        g.dispose();
        return bw <= w - 36 && bh <= h - 36;
    }

    // максимальный размер шрифта, при котором текст влезает в кадр
    private static int maxFontFor(String txt, int w, int h) {
        int lo = 6;
        int hi = Math.max(6, h);
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (textFits(txt, mid, w, h)) lo = mid;
            else hi = mid - 1;
        }
        return lo;
    }

    private File renderOverlayPng(TextClip tc, int w, int h) {
        if (tc.isVideo()) return null;
        if (tc.isImage()) return renderImagePng(tc, w, h);
        return renderTextPng(tc, w, h);
    }

    private File renderImagePng(TextClip tc, int w, int h) {
        try {
            if (overlayImageOf(tc) == null) return null;
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            paintImageInto(g, tc, w, h, tc.opacity <= 0 ? 1 : Math.min(1, tc.opacity));
            g.dispose();

            File dir = new File(DIR_EFFECTS);
            dir.mkdirs();
            File out = new File(dir, "img_" + System.currentTimeMillis() + "_"
                    + Math.abs(tc.hashCode()) + ".png");
            ImageIO.write(img, "png", out);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private File renderTextPng(TextClip tc, int w, int h) {
        try {
            String txt = tc.text == null ? "" : tc.text.trim();
            if (txt.isEmpty()) return null;

            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int fs = (tc.size > 0.0001)
                    ? (int) Math.round(tc.size * h)
                    : Math.max(8, (int) Math.round(h / 14.0));
            fs = Math.max(6, fs);
            fs = Math.min(fs, maxFontFor(txt, w, h));

            Font f = new Font("Dialog", Font.BOLD, fs);
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();

            // прозрачность текста при рендере (как у картинок)
            double a = Math.max(0.01, Math.min(1, tc.opacity <= 0 ? 1 : tc.opacity));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) a));

            String[] lines = txt.split("\n");
            int cx = (int) Math.round(tc.cx * w);
            int cy = (int) Math.round(tc.cy * h);

            g.rotate(Math.toRadians(tc.rot), cx, cy);

            int lh = Math.max(fm.getHeight(), emojiSize(fs) + 2);
            int totalH = lines.length * lh;
            int ty = cy - totalH / 2 + fm.getAscent();
            for (String ln : lines) {
                int tw = emojiLineWidth(ln, fm, fs);
                int tx = cx - tw / 2;
                drawEmojiLine(g, ln, f, fs, tx, ty, 1.0);
                ty += lh;
            }
            g.dispose();

            File dir = new File(DIR_TEXT);
            dir.mkdirs();
            File out = new File(dir, "txt_" + System.currentTimeMillis() + "_"
                    + Math.abs(tc.hashCode()) + ".png");
            ImageIO.write(img, "png", out);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private void showExport() {
        if (!projectOpen) return;   // стартовый экран — экспортировать нечего
        renderDoneThisSession = false;   // новое открытие окна — рендер снова доступен
        if (exportDialog == null || !exportDialog.isDisplayable()) {
            exportDialog = new JDialog(this, T("Export settings", "Настройки экспорта"), false);
            exportDialog.setResizable(false);
            exportDialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            exportDialog.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    exportShowing = false;
                    if (rendering) cancelRender();
                    resetExportDialogState();
                    exportDialog.dispose();
                    exportDialog = null;   // чтобы окно собралось заново при следующем открытии
                    setUiBlocked(false);
                }
            });

            JPanel p = dialogContent();

            formatDd = new Dropdown(new String[]{"MP4", "MKV", "MOV", "WEBM", "AVI"}, "MP4");
            codecDd = new Dropdown(new String[]{"H.264", "H.265", "VP9"}, "H.264");
            fpsDd = new Dropdown(new String[]{T("Source", "Оригинал"), "24", "30", "60"},
                    T("Source", "Оригинал"));
            resDd = new Dropdown(verticalProject
                    ? new String[]{T("Source", "Оригинал"), "1080x1920", "720x1280", "480x854"}
                    : new String[]{T("Source", "Оригинал"), "1920x1080", "1280x720", "854x480"},
                    T("Source", "Оригинал"));
            qualityDd = new Dropdown(new String[]{"High", "Medium", "Low"}, "High");
            audioDd = new Dropdown(new String[]{"320 kbps", "192 kbps", "128 kbps"}, "192 kbps");

            p.add(settingRow(T("Format", "Формат"), formatDd));
            p.add(Box.createVerticalStrut(8));
            p.add(settingRow(T("Codec", "Кодек"), codecDd));
            p.add(Box.createVerticalStrut(8));
            p.add(settingRow("FPS", fpsDd));
            p.add(Box.createVerticalStrut(8));
            p.add(settingRow(T("Resolution", "Разрешение"), resDd));
            p.add(Box.createVerticalStrut(8));
            p.add(settingRow(T("Quality", "Качество"), qualityDd));
            p.add(Box.createVerticalStrut(8));
            p.add(settingRow(T("Audio", "Звук"), audioDd));
            p.add(Box.createVerticalStrut(8));

            exportCoverBtn = flat(T("Choose photo…", "Выбрать фото…"), GRAY_BTN, TEXT, 150, 24);
            exportCoverBtn.addActionListener(e -> chooseCover());

            coverThumb = new CoverThumb();

            JPanel coverLine1 = new JPanel(new BorderLayout(8, 0));
            coverLine1.setOpaque(false);
            coverLine1.add(exportCoverBtn, BorderLayout.WEST);
            JPanel thumbWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            thumbWrap.setOpaque(false);
            thumbWrap.add(coverThumb);
            coverLine1.add(thumbWrap, BorderLayout.CENTER);
            coverLine1.setMaximumSize(new Dimension(Integer.MAX_VALUE, verticalProject ? 58 : 34));

            // подпись обложки — по центру окна, той же строкой
            exportCoverLbl = label(T("not chosen", "не выбрано"), MUTED, 11, false);
            exportCoverLbl.setHorizontalAlignment(SwingConstants.CENTER);
            exportCoverLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            exportCoverLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

            JPanel coverRight = new JPanel();
            coverRight.setLayout(new BoxLayout(coverRight, BoxLayout.Y_AXIS));
            coverRight.setOpaque(false);
            coverRight.add(coverLine1);

            JPanel coverRow = new JPanel(new BorderLayout(10, 0));
            coverRow.setOpaque(false);
            coverRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, verticalProject ? 82 : 58));
            JLabel coverName = label(T("Cover", "Обложка"), MUTED, 12, false);
            coverName.setPreferredSize(new Dimension(90, 20));
            coverRow.add(coverName, BorderLayout.WEST);
            coverRow.add(coverRight, BorderLayout.CENTER);
            p.add(coverRow);
            p.add(Box.createVerticalStrut(2));
            p.add(exportCoverLbl);
            p.add(Box.createVerticalStrut(8));

            exportProgress = new JProgressBar(0, 100);
            exportProgress.setIndeterminate(false);
            exportProgress.setValue(0);
            exportProgress.setVisible(false);
            exportProgress.setPreferredSize(new Dimension(240, 8));
            exportProgress.setForeground(BLUE);
            exportProgress.setBackground(PANEL);
            exportProgress.setBorder(BorderFactory.createLineBorder(LINE, 1));

            exportStatus = label(" ", GREEN, 12, true);
            exportStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
            exportStatus.setVisible(false);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.setOpaque(false);

            exportCancelBtn = flat(T("Cancel", "Отмена"), GRAY_BTN, TEXT, 90, 28);
            exportCancelBtn.addActionListener(e -> {
                if (rendering) {
                    cancelRender();
                    resetExportDialogState();
                } else {
                    exportShowing = false;
                    resetExportDialogState();
                    exportDialog.setVisible(false);
                    setUiBlocked(false);
                }
            });

            exportOkBtn = flat(T("Render", "Рендер"), BLUE, Color.BLACK, 100, 28);
            exportOkBtn.addActionListener(e -> startRender());

            // кнопка есть всегда: после рендера выделяет файл, до него — просто открывает папку
            exportOpenBtn = flat(T("Open folder", "Открыть папку"), GRAY_BTN, TEXT, 110, 28);
            exportOpenBtn.addActionListener(e -> openExportFolder());

            buttons.add(exportOpenBtn);
            buttons.add(exportCancelBtn);
            buttons.add(exportOkBtn);

            // полоска на всю ширину окна, проценты — по центру под ней
            exportProgress.setAlignmentX(Component.CENTER_ALIGNMENT);
            exportProgress.setPreferredSize(new Dimension(10, 8));
            exportProgress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
            exportStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
            exportStatus.setHorizontalAlignment(SwingConstants.CENTER);
            exportStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

            p.add(Box.createVerticalStrut(6));
            p.add(exportProgress);
            p.add(Box.createVerticalStrut(2));
            p.add(exportStatus);
            p.add(Box.createVerticalStrut(10));
            p.add(buttons);

            exportDialog.setContentPane(p);
            exportDialog.pack();
        }

        updateRenderButton();
        updateCoverLabel();
        // окно — по центру главного, а не где-то в стороне
        exportDialog.pack();
        exportDialog.setLocationRelativeTo(this);
        // пока окно открыто — проект не трогается (как у остальных окон)
        blockFor(exportDialog);
        exportShowing = true;
        // Esc в окне экспорта = отмена (как кнопка «Отмена»)
        JRootPane erp = exportDialog.getRootPane();
        erp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "escExport");
        erp.getActionMap().put("escExport", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (rendering) return;   // во время рендера Esc не работает
                exportShowing = false;
                resetExportDialogState();
                exportDialog.setVisible(false);
                setUiBlocked(false);
            }
        });

        exportDialog.setVisible(true);
    }

    private boolean renderDoneThisSession;   // рендер уже был в этом открытом окне

    private void resetExportDialogState() {
        if (exportProgress != null) {
            exportProgress.setValue(0);
            exportProgress.setVisible(false);
        }
        if (exportStatus != null) {
            exportStatus.setText(" ");
            exportStatus.setVisible(false);
        }
        if (exportOpenBtn != null) {
            exportOpenBtn.setEnabled(true);
        }
        // после рендера/ошибки кнопка была «ОК» — возвращаем «Отмена»
        if (exportCancelBtn != null) {
            exportCancelBtn.setText(T("Cancel", "Отмена"));
        }
        // без рендера окно компактное
        if (exportDialog != null && exportDialog.isDisplayable()) {
            java.awt.Point loc = exportDialog.getLocation();
            exportDialog.pack();
            exportDialog.setLocation(loc);
        }
    }

    private void updateRenderButton() {
        if (exportOkBtn == null) return;
        int miss = missingProjectFiles().size();
        boolean canRender = !videoClips.isEmpty() && !rendering && !renderDoneThisSession && miss == 0;
        exportOkBtn.setEnabled(canRender);
        if (exportOkBtn instanceof FlatButton) {
            FlatButton fb = (FlatButton) exportOkBtn;
            fb.setFill(miss > 0 ? RED : BLUE);   // файлов нет — кнопка красная и мёртвая
            fb.setHoverGlow(canRender);          // и не подсвечивается при наведении
        }
        exportOkBtn.setCursor(Cursor.getPredefinedCursor(
                canRender ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        exportOkBtn.setToolTipText(canRender ? null
                : (miss > 0
                        ? T("Project has missing files", "В проекте отсутствуют файлы")
                        : (renderDoneThisSession
                                ? T("Close and reopen the window to render again",
                                        "Закрой и открой окно заново, чтобы рендерить ещё раз")
                                : T("Add a video clip first", "Сначала добавь видео"))));
    }

    private void startRender() {
        if (rendering || videoClips.isEmpty()) return;
        if (!missingProjectFiles().isEmpty()) return;   // без исходников рендерить нечего

        // если от прошлого рендера остался живой ffmpeg — добиваем его,
        // иначе два процесса одновременно пишут прогресс
        if (renderProc != null || bakeProc != null) {
            try {
                if (renderProc != null) renderProc.destroyForcibly();
            } catch (Exception ignored) {
            }
            try {
                if (bakeProc != null) bakeProc.destroyForcibly();
            } catch (Exception ignored) {
            }
            renderProc = null;
            bakeProc = null;
        }
        final int session = ++renderSession;

        // освобождаем диск и декодеры под рендер — превью больше не мешает
        if (playing) stopPlayback();
        if (stream != null) stream.stop();
        if (ovStream != null) ovStream.stop();
        invalidateScrub();

        normalizeFreeBank();   // рендер видит дорожки ровно так, как они стоят на таймлайне
        final List<Clip> clips = new ArrayList<>(videoClips);
        final List<Clip> audio = new ArrayList<>();
        audio.addAll(audioClips);
        audio.addAll(audioBankOther);   // рендер слышит оба набора
        final String ext = formatExt();
        final RenderSettings rs = renderSettings(clips);

        File videoDir = new File(DIR_RENDERS);
        videoDir.mkdirs();
        final String outPath = nextExportFile(videoDir, ext).getAbsolutePath();

        rendering = true;
        renderCanceled = false;
        proxyCanceled = true;   // пре-рендер прокси и рендер не работают одновременно
        setUiBlocked(true);   // пока идёт рендер — в проекте ничего не нажимается
        lastRenderFile = new File(outPath);
        if (exportOpenBtn != null) exportOpenBtn.setEnabled(false);
        exportOkBtn.setText(T("Rendering...", "Рендер..."));
        exportOkBtn.setEnabled(false);
        exportProgress.setIndeterminate(false);
        exportProgress.setValue(0);
        exportProgress.setVisible(true);
        exportStatus.setVisible(true);
        exportStatus.setText(" ");
        setFieldsEnabled(false);
        // рендер идёт — окно разворачивается с полоской и процентами
        if (exportDialog != null && exportDialog.isDisplayable()) {
            java.awt.Point loc = exportDialog.getLocation();
            exportDialog.pack();
            exportDialog.setLocation(loc);
        }

        new Thread(() -> {
            String error;
            try {
                error = doRender(clips, audio, outPath, rs);
            } catch (Throwable t) {
                // любая неожиданная ошибка рендера должна дойти до нашего окна,
                // а не остаться в пустом javaw и подвесить кнопки
                error = "render crashed: " + t + "\n" + stackText(t);
            }
            final String errFinal = error;
            SwingUtilities.invokeLater(() -> {
                if (session != renderSession) return;   // это старый рендер — UI не трогаем
                rendering = false;
                // рендер закончился — проект больше не блокируем: иначе окно экспорта,
                // оставленное открытым, глушит мышку и сохранение насовсем
                setUiBlocked(false);
                if (exportDialog != null && exportDialog.isShowing()) exportDialog.toFront();
                exportOkBtn.setText(T("Render", "Рендер"));
                if (exportOpenBtn != null) exportOpenBtn.setEnabled(true);
                setFieldsEnabled(true);
                // рендер был — повторный в этом же окне запрещён, и после успеха, и после ошибки
                if (!renderCanceled) renderDoneThisSession = true;
                updateRenderButton();

                if (renderCanceled) {
                    deletePartialFile(lastRenderFile);   // недописанный файл тоже подчищаем
                    return;
                }

                // рендер закончился (успех или ошибка) — дальше только «ОК»
                if (exportCancelBtn != null) {
                    exportCancelBtn.setText(T("OK", "ОК"));
                }

                if (errFinal == null) {
                    exportProgress.setValue(100);
                    exportStatus.setForeground(GREEN);
                    exportStatus.setText(T("Done!", "Готово!"));
                    buildProxies(true);   // после рендера сразу готовим прокси для плавного плея — молча, без плашки «Пре-рендер…»
                } else {
                    exportProgress.setVisible(false);
                    exportStatus.setForeground(RED);
                    exportStatus.setText(T("Error", "Ошибка"));
                    showRenderError(errFinal);
                }
            });
        }).start();
    }

    private void cancelRender() {
        renderCanceled = true;
        rendering = false;

        Process proc = renderProc;
        if (proc == null) proc = bakeProc;
        final Process p = proc;
        if (p != null) {
            try {
                p.destroyForcibly();
            } catch (Exception ignored) {
            }
        }
        renderProc = null;
        bakeProc = null;
        setUiBlocked(exportShowing);

        // недописанный файл удаляем после того, как ffmpeg точно умрёт
        // (иначе Windows держит его занятым и delete() молча не срабатывает)
        final File partial = lastRenderFile;
        if (partial != null) {
            new Thread(() -> {
                if (p != null) {
                    try {
                        p.waitFor();
                    } catch (Exception ignored) {
                    }
                }
                for (int i = 0; i < 40; i++) {
                    if (!partial.exists() || partial.delete()) return;
                    try {
                        Thread.sleep(100);
                    } catch (Exception ignored) {
                        return;
                    }
                }
            }).start();
        }

        if (exportOpenBtn != null) exportOpenBtn.setEnabled(true);
        resetExportUi();
    }

    // удаляем файл, когда он перестанет быть занятым
    private void deletePartialFile(final File f) {
        if (f == null) return;
        new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                if (!f.exists()) return;
                if (f.delete()) return;
                try {
                    Thread.sleep(100);
                } catch (Exception ignored) {
                    return;
                }
            }
        }).start();
    }

    // стек исключения текстом — для окна «Лог»
    private static String stackText(Throwable t) {
        java.io.StringWriter sw = new java.io.StringWriter();
        t.printStackTrace(new java.io.PrintWriter(sw));
        String s = sw.toString();
        return s.length() > 4000 ? s.substring(0, 4000) : s;
    }

    private File nextExportFile(File dir, String ext) {
        for (int i = 1; i < 100000; i++) {
            File f = new File(dir, "video " + i + "." + ext);
            if (!f.exists()) return f;
        }
        return new File(dir, "video " + System.currentTimeMillis() + "." + ext);
    }

    private void showRenderError(String error) {
        // владелец — главное окно: иконка та же, что у остальных окон
        JDialog d = new JDialog(this, "ZimCut", false);
        d.setResizable(false);

        JPanel p = dialogContent();

        JLabel msg = label(T("Something went wrong.", "\u041f\u0440\u043e\u0438\u0437\u043e\u0448\u0451\u043b \u0441\u0431\u043e\u0439."), RED, 13, true);
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(msg);
        p.add(Box.createVerticalStrut(6));

        JLabel sub = label(T("The render did not finish.", "\u0420\u0435\u043d\u0434\u0435\u0440 \u043d\u0435 \u0437\u0430\u0432\u0435\u0440\u0448\u0438\u043b\u0441\u044f."), MUTED, 11, false);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(sub);
        p.add(Box.createVerticalStrut(14));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.setOpaque(false);

        JButton logBtn = flat(T("Log", "\u041b\u043e\u0433"), GRAY_BTN, TEXT, 110, 26);
        logBtn.addActionListener(e -> showRenderLog(d, error));

        JButton ok = flat("OK", BLUE, Color.BLACK, 110, 26);
        ok.addActionListener(e -> d.dispose());

        buttons.add(logBtn);
        buttons.add(ok);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(buttons);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    private void showRenderLog(JDialog parent, String error) {
        JDialog ld = new JDialog(parent, T("Render log", "\u041b\u043e\u0433 \u0440\u0435\u043d\u0434\u0435\u0440\u0430"), false);
        ld.setResizable(false);

        JPanel lp = dialogContent();

        JTextArea area = new JTextArea(error == null || error.isEmpty() ? " " : error);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 11));
        area.setBackground(new Color(0x2B, 0x2D, 0x32));
        area.setForeground(TEXT);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        area.setCaretPosition(0);

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(LINE, 1));
        sp.setPreferredSize(new Dimension(640, 320));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        lp.add(sp);

        JButton ok2 = flat("OK", BLUE, Color.BLACK, 80, 26);
        ok2.setAlignmentX(Component.CENTER_ALIGNMENT);
        ok2.addActionListener(ev -> ld.dispose());
        lp.add(Box.createVerticalStrut(10));
        lp.add(ok2);

        ld.setContentPane(lp);
        ld.pack();
        ld.setLocationRelativeTo(parent);
        blockFor(ld);
        ld.setVisible(true);
    }

    private int qualityCrf() {
        String q = qualityDd == null ? "High" : qualityDd.getValue();
        if ("Medium".equals(q)) return 23;
        if ("Low".equals(q)) return 28;
        return 18;
    }

    private String formatExt() {
        String f = formatDd == null ? "MP4" : formatDd.getValue();
        if ("MKV".equals(f)) return "mkv";
        if ("MOV".equals(f)) return "mov";
        if ("WEBM".equals(f)) return "webm";
        if ("AVI".equals(f)) return "avi";
        return "mp4";
    }

    static class RenderSettings {
        int w = 1280;
        int h = 720;
        int fps = 30;
        int crf = 20;
        int abr = 192;
        int ar = 44100;
        String vcodec = "libx264";
        String acodec = "aac";
        String ext = "mp4";
    }

    private RenderSettings renderSettings(List<Clip> clips) {
        RenderSettings rs = new RenderSettings();
        rs.ext = formatExt();
        rs.crf = qualityCrf();

        String res = resDd == null ? "Source" : resDd.getValue();
        if (res != null && res.contains("x")) {
            try {
                String[] p = res.split("x");
                rs.w = Integer.parseInt(p[0].trim());
                rs.h = Integer.parseInt(p[1].trim());
            } catch (Exception ignored) {
            }
        } else {
            // «Оригинал»: холст проекта — под его формат (16:9 или 9:16), как в превью
            int[] sz = firstVideoSize(clips);
            int basis = Math.max(sz[0], sz[1]);
            if (verticalProject) {
                rs.h = Math.max(2, basis);
                rs.w = Math.max(2, (int) Math.round(basis * 9.0 / 16.0));
            } else {
                rs.w = Math.max(2, basis);
                rs.h = Math.max(2, (int) Math.round(basis * 9.0 / 16.0));
            }
        }

        String fpsV = fpsDd == null ? "Source" : fpsDd.getValue();
        if (fpsV == null || "Source".equals(fpsV) || "Оригинал".equals(fpsV)) {
            rs.fps = firstVideoFps(clips);
        } else {
            try {
                rs.fps = Integer.parseInt(fpsV.trim());
            } catch (Exception ignored) {
            }
        }

        String codec = codecDd == null ? "H.264" : codecDd.getValue();
        if ("H.265".equals(codec)) rs.vcodec = "libx265";
        else if ("VP9".equals(codec)) rs.vcodec = "libvpx-vp9";
        else rs.vcodec = "libx264";

        if ("webm".equals(rs.ext)) {
            rs.vcodec = "libvpx-vp9";
            rs.acodec = "libopus";
            rs.ar = 48000;
        } else if ("avi".equals(rs.ext)) {
            if ("libvpx-vp9".equals(rs.vcodec)) rs.vcodec = "libx264";
            rs.acodec = "libmp3lame";
        }

        String ab = audioDd == null ? "192 kbps" : audioDd.getValue();
        try {
            rs.abr = Integer.parseInt(ab.replaceAll("[^0-9]", ""));
        } catch (Exception ignored) {
        }
        if (rs.abr <= 0) rs.abr = 192;

        rs.w = Math.max(2, rs.w - (rs.w % 2));
        rs.h = Math.max(2, rs.h - (rs.h % 2));
        if (rs.fps <= 0) rs.fps = 30;
        return rs;
    }

    private String probeVideoLine(File f, String dir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-select_streams", "v:0",
                    "-show_entries", "stream=width,height,r_frame_rate",
                    "-of", "default=nw=1:nk=1",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            return out;
        } catch (Exception e) {
            return "";
        }
    }

    private int[] firstVideoSize(List<Clip> clips) {
        String dir = resolveFfmpegDir();
        if (dir != null) {
            for (Clip c : clips) {
                if (c.photo || c.file == null) continue;
                String[] lines = probeVideoLine(c.file, dir).split("\\s+");
                if (lines.length >= 2) {
                    try {
                        int w = Integer.parseInt(lines[0].trim());
                        int h = Integer.parseInt(lines[1].trim());
                        if (w > 0 && h > 0) return new int[]{w, h};
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return verticalProject ? new int[]{720, 1280} : new int[]{1280, 720};
    }

    private int firstVideoFps(List<Clip> clips) {
        String dir = resolveFfmpegDir();
        if (dir != null) {
            for (Clip c : clips) {
                if (c.photo || c.file == null) continue;
                String[] lines = probeVideoLine(c.file, dir).split("\\s+");
                if (lines.length >= 3) {
                    try {
                        String rate = lines[2].trim();
                        if (rate.contains("/")) {
                            String[] p = rate.split("/");
                            double v = Double.parseDouble(p[0]) / Double.parseDouble(p[1]);
                            if (v > 0) return (int) Math.round(v);
                        } else {
                            double v = Double.parseDouble(rate);
                            if (v > 0) return (int) Math.round(v);
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return 30;
    }

    // нарезка куска исходника без перекодирования: быстро и без seek'ов в большой файл
    private File cutSegment(File src, double from, double len, String dir) {
        if (src == null || !src.isFile() || dir == null) return null;
        double start = Math.max(0, from - 3.0);
        double dur = len + 6.0;
        File out = new File(new File(DIR_EFFECTS), "seg_" + System.nanoTime() + ".mkv");
        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-v");
        cmd.add("error");
        cmd.add("-ss");
        cmd.add(fmtNum(start));
        cmd.add("-t");
        cmd.add(fmtNum(dur));
        cmd.add("-copyts");   // сохраняем абсолютные таймстемпы — потом ищем по ним
        cmd.add("-i");
        cmd.add(src.getAbsolutePath());
        cmd.add("-c");
        cmd.add("copy");
        cmd.add(out.getAbsolutePath());
        String err = runFfmpeg(cmd);
        if (err != null || !out.isFile()) return null;
        return out;
    }

    // стартовый таймстемп файла (для нарезок с -copyts)
    private double probeStart(File f, String dir) {
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-show_entries", "format=start_time", "-of", "default=nw=1:nk=1",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            return Double.parseDouble(out);
        } catch (Exception e) {
            return 0;
        }
    }

    // подпись всего рендера: блоки + звук + наложения + обложка + настройки
    private String renderSignature(List<Clip> clips, List<Clip> audio, RenderSettings rs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clips.size(); i++) sb.append(partKey(clips, i, rs)).append(';');
        for (Clip c : audio) {
            sb.append(c.file == null ? "" : c.file.getAbsolutePath()).append('|')
                    .append(c.start).append('|').append(c.end).append('|')
                    .append(c.srcStart).append('|').append(c.srcEnd).append('|')
                    .append(c.headGap).append('|').append(c.audioInApplied).append('|')
                    .append(c.audioOutApplied).append('|').append(c.audioOff).append('|')
                    .append(c.freePos).append('|').append(c.pos).append(';');
        }
        for (TextClip t : overlayClips) {
            sb.append(t.start).append('|').append(t.end).append('|').append(t.text).append('|')
                    .append(t.image == null ? "" : t.image.getAbsolutePath()).append('|')
                    .append(t.image == null ? 0 : t.image.lastModified()).append('|')
                    .append(t.fadeIn).append('|').append(t.fadeOut).append('|').append(t.size).append('|')
                    .append(t.rot).append('|').append(t.cx).append('|').append(t.cy).append('|')
                    .append(t.opacity).append('|').append(t.fullscreen).append('|')
                    .append(t.cropX).append('|').append(t.cropY).append('|')
                    .append(t.cropW).append('|').append(t.cropH).append(';');
        }
        sb.append(coverFile == null ? "" : coverFile.getAbsolutePath() + "|" + coverFile.lastModified());
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] dg = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : dg) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(sb.toString().hashCode());
        }
    }

    private String md5(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] dg = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : dg) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }

    // ключ кэша части: всё, что влияет на её картинку и звук
    private String partKey(List<Clip> clips, int i, RenderSettings rs) {
        Clip c = clips.get(i);
        StringBuilder sb = new StringBuilder();
        sb.append(c.file == null ? "" : c.file.getAbsolutePath()).append('|')
                .append(c.file == null ? 0 : c.file.length()).append('|')
                .append(c.file == null ? 0 : c.file.lastModified()).append('|')
                .append(c.start).append('|')
                .append(c.srcStart).append('|').append(c.srcEnd).append('|')
                .append(c.photo).append('|').append(c.audioOff).append('|')
                .append(c.fadeInApplied).append('|').append(c.fadeOutApplied).append('|')
                .append(c.audioInApplied).append('|').append(c.audioOutApplied).append('|')
                .append(c.transitionAfter).append('|').append(c.epic).append('|')
                .append(c.cropX).append('|').append(c.cropY).append('|')
                .append(c.cropW).append('|').append(c.cropH).append('|')
                .append(i > 0 && clips.get(i - 1).transitionAfter).append('|')
                .append(i < clips.size() - 1).append('|')
                .append(rs.w).append('x').append(rs.h).append('@').append(rs.fps)
                .append('|').append(rs.crf).append('|').append(rs.ar).append("|v3");
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] dg = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : dg) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(sb.toString().hashCode());
        }
    }

    // чёрная вставка со тишиной — если звук длиннее видео
    private File renderBlackPart(double dur, RenderSettings rs, String dir) {
        if (dur <= 0.01 || dir == null) return null;
        File part = new File(new File(DIR_EFFECTS), "black_" + System.nanoTime() + ".mp4");
        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-v");
        cmd.add("error");
        cmd.add("-f");
        cmd.add("lavfi");
        cmd.add("-i");
        cmd.add("color=c=black:s=" + rs.w + "x" + rs.h + ":r=" + rs.fps);
        cmd.add("-f");
        cmd.add("lavfi");
        cmd.add("-i");
        cmd.add("anullsrc=r=" + rs.ar + ":cl=stereo");
        cmd.add("-t");
        cmd.add(fmtNum(dur));
        cmd.add("-c:v");
        cmd.add("libx264");
        cmd.add("-threads");
        cmd.add(String.valueOf(EXPORT_THREADS));
        cmd.add("-preset");
        cmd.add("veryfast");
        cmd.add("-crf");
        cmd.add(String.valueOf(Math.max(12, rs.crf - 6)));
        cmd.add("-pix_fmt");
        cmd.add("yuv420p");
        cmd.add("-r");
        cmd.add(String.valueOf(rs.fps));
        cmd.add("-c:a");
        cmd.add("aac");
        cmd.add("-b:a");
        cmd.add("192k");
        cmd.add("-ar");
        cmd.add(String.valueOf(rs.ar));
        cmd.add("-ac");
        cmd.add("2");
        cmd.add(part.getAbsolutePath());
        String err = runFfmpeg(cmd);
        return (err == null && part.isFile()) ? part : null;
    }

    // ЭТАП 1: один блок -> готовый файл part_N.mp4 (со всеми его фильтрами и фейдами)
    // блок испечён в свой файл (скорость/фейды/громкость уже внутри):
    // srcStart/srcEnd — координаты ИСХОДНИКА, к испечённому файлу они не годятся
    private boolean isBaked(Clip c) {
        return c != null && c.srcFile != null && c.file != null
                && !c.srcFile.equals(c.file);
    }

    // смещение чтения ВНУТРИ файла блока: у испечённого файла своя координата
    // (0 = начало блока, обрезка слева сдвигает c.start), у обычного — координата исходника
    private double clipFileOffset(Clip c) {
        if (c == null) return 0;
        return isBaked(c) ? Math.max(0, c.start) : Math.max(0, c.srcStart);
    }

    // отступ ВНУТРИ ФАЙЛА для звукового блока (дорожка звука)
    // превью (wavFor) и рендер ОБЯЗАНЫ брать одно и то же — иначе звук в рендере
    // играет не с того места, что в пректе
    private double audioFileOffset(Clip c) {
        return c == null ? 0 : Math.max(0, c.start);
    }

    private File renderPart(List<Clip> clips, int i, RenderSettings rs, String dir, List<File> segTemps) {
        Clip c = clips.get(i);
        double len = Math.max(MIN_CLIP, c.len());
        File src = c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file;
        if (src == null || !src.exists()) return null;

        boolean hasA = !c.photo && !c.audioOff && hasStream(c.file, dir, "a");
        boolean hasV = c.photo || hasStream(c.file, dir, "v");

        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-v");
        cmd.add("error");

        int vI = 0;
        int aI = 1;
        File pxExport = proxyForExport(c, rs, len, dir);
        if (pxExport != null) {
            // прокси уже уменьшен и без звука: видео берём готовое, звук — из исходника;
            // это включается только когда финал всё равно не крупнее прокси
            cmd.add("-t");
            cmd.add(fmtNum(len));
            cmd.add("-i");
            cmd.add(pxExport.getAbsolutePath());
            vI = 0;
            aI = 1;
            if (hasA) {
                if (isBaked(c)) {
                    double fileDur = probeDuration(c.file, dir);
                    double off = clipFileOffset(c);
                    if (fileDur > 0 && off > fileDur - MIN_CLIP) off = Math.max(0, fileDur - MIN_CLIP);
                    double dur = fileDur > 0 ? Math.min(len, Math.max(MIN_CLIP, fileDur - off)) : len;
                    if (off > 0.0001) {
                        cmd.add("-ss");
                        cmd.add(fmtNum(off));
                    }
                    cmd.add("-t");
                    cmd.add(fmtNum(Math.max(MIN_CLIP, dur)));
                } else {
                    double s0 = Math.max(0, c.srcStart);
                    double s1 = c.srcEnd > s0 ? c.srcEnd : s0 + len;
                    cmd.add("-ss");
                    cmd.add(fmtNum(s0));
                    cmd.add("-t");
                    cmd.add(fmtNum(Math.max(MIN_CLIP, s1 - s0)));
                }
                cmd.add("-i");
                cmd.add(c.file.getAbsolutePath());
                partsFromProxy++;
            }
        } else if (c.photo) {
            cmd.add("-loop");
            cmd.add("1");
            cmd.add("-t");
            cmd.add(fmtNum(len));
            cmd.add("-i");
            cmd.add(src.getAbsolutePath());
            vI = 0;
            aI = 1;
        } else if (isBaked(c)) {
            // испечённый файл читаем от начала БЛОКА: c.start — смещение внутри него
            // (после реза/обрезки), иначе блок снова стартует с самого начала
            double fileDur = probeDuration(src, dir);
            double off = clipFileOffset(c);
            if (fileDur > 0 && off > fileDur - MIN_CLIP) off = Math.max(0, fileDur - MIN_CLIP);
            double dur = fileDur > 0 ? Math.min(len, Math.max(MIN_CLIP, fileDur - off)) : len;
            if (off > 0.0001) {
                cmd.add("-ss");
                cmd.add(fmtNum(off));
            }
            cmd.add("-t");
            cmd.add(fmtNum(Math.max(MIN_CLIP, dur)));
            cmd.add("-i");
            cmd.add(src.getAbsolutePath());
            vI = 0;
            aI = hasA ? 0 : 1;
        } else {
            double s0 = Math.max(0, c.srcStart);
            double s1 = c.srcEnd > s0 ? c.srcEnd : s0 + len;
            double dur = Math.max(MIN_CLIP, s1 - s0);
            File segFile = cutSegment(src, s0, dur, dir);
            String inputPath = src.getAbsolutePath();
            double seekIn = s0;
            if (segFile != null) {
                segTemps.add(segFile);
                inputPath = segFile.getAbsolutePath();
                seekIn = Math.max(0, s0 - probeStart(segFile, dir));
            }
            cmd.add("-ss");
            cmd.add(fmtNum(seekIn));
            cmd.add("-t");
            cmd.add(fmtNum(dur));
            cmd.add("-i");
            cmd.add(inputPath);
            vI = 0;
            aI = hasA ? 0 : 1;
        }

        if (!hasA) {
            cmd.add("-f");
            cmd.add("lavfi");
            cmd.add("-t");
            cmd.add(fmtNum(len));
            cmd.add("-i");
            cmd.add("anullsrc=r=" + rs.ar + ":cl=stereo");
        }
        if (!hasV) {
            cmd.add("-f");
            cmd.add("lavfi");
            cmd.add("-t");
            cmd.add(fmtNum(len));
            cmd.add("-i");
            cmd.add("color=c=black:s=" + rs.w + "x" + rs.h + ":r=" + rs.fps);
            vI = inputIdxAfter(cmd);
        }

        StringBuilder vf = new StringBuilder("[" + vI + ":v]");
        boolean cropped = croppedClip(c);
        // вход — уже готовый кадр проекта (прокси): ни кроп, ни заливка не нужны
        boolean proxyIn = pxExport != null;
        if (proxyIn) {
            vf.append("scale=").append(rs.w).append(":").append(rs.h).append(",");
        } else {
            if (cropped) vf.append(cropFilter(c)).append(',');
            // ЗАЛИВКА: пропорции содержимого не совпадают с кадром проекта —
            // видео встаёт по центру, пустое место закрывает размытая копия кадра
            // (оттенок берётся из цвета самого кадра). Если пропорции совпадают —
            // растягиваем с запасом и режем по центру: без полей и без размытия
            if (fillNeeded(c, src, dir, rs.w / (double) rs.h)) {
                int sw = Math.max(2, ((rs.w / 8) / 2) * 2);
                int sh = Math.max(2, ((rs.h / 8) / 2) * 2);
                vf.append("split=2[bgs][fgs];");
                vf.append("[bgs]scale=").append(rs.w).append(":").append(rs.h)
                        .append(":force_original_aspect_ratio=increase,crop=").append(rs.w).append(":").append(rs.h)
                        .append(",scale=").append(sw).append(":").append(sh).append(":flags=area,gblur=sigma=3")
                        .append(",scale=").append(rs.w).append(":").append(rs.h).append(":flags=bilinear[bgb];");
                vf.append("[fgs]scale=").append(rs.w).append(":").append(rs.h)
                        .append(":force_original_aspect_ratio=decrease:force_divisible_by=2[fgc];");
                vf.append("[bgb][fgc]overlay=(W-w)/2:(H-h)/2[vx];");
                vf.append("[vx]");
            } else {
                vf.append("scale=").append(rs.w).append(":").append(rs.h)
                        .append(":force_original_aspect_ratio=increase,crop=").append(rs.w).append(":").append(rs.h)
                        .append(",");
            }
        }
        vf.append("setsar=1,fps=").append(rs.fps).append(",format=yuv420p,setpts=PTS-STARTPTS");
        if (i > 0 && clips.get(i - 1).transitionAfter) {
            vf.append(",fade=t=in:st=0:d=").append(fmtNum(TRANSITION));
        }
        if (c.transitionAfter && i < clips.size() - 1) {
            vf.append(",fade=t=out:st=").append(fmtNum(Math.max(0, len - TRANSITION)))
                    .append(":d=").append(fmtNum(TRANSITION));
        }
        // у испечённого блока фейды уже внутри файла — второй раз не накладываем
        boolean bakedClip = isBaked(c);
        double fadeIn = bakedClip ? 0 : Math.min(c.fadeInApplied, len);
        double fadeOut = bakedClip ? 0 : Math.min(c.fadeOutApplied, len);
        if (fadeIn > 0) vf.append(",fade=t=in:st=0:d=").append(fmtNum(fadeIn));
        if (fadeOut > 0) {
            vf.append(",fade=t=out:st=").append(fmtNum(Math.max(0, len - fadeOut)))
                    .append(":d=").append(fmtNum(fadeOut));
        }
        if (c.epic) {
            int epicFrames = (int) Math.max(1, Math.round(len * 30));
            int epicTailF = Math.max(0, epicFrames - 3);
            vf.append(",drawbox=x=0:y=0:w=iw:h=ih:color=black:t=fill")
                    .append(":enable='lt(round(t*30),3)+gte(round(t*30),").append(epicTailF)
                    .append(")+lt(mod(round(t*30),3),1)'");
        }
        vf.append(",tpad=stop_mode=clone:stop_duration=").append(fmtNum(len + 1))
                .append(",trim=duration=").append(fmtNum(len)).append("[pv]");

        StringBuilder af = new StringBuilder("[" + aI + ":a]");
        af.append("aformat=sample_fmts=fltp:sample_rates=").append(rs.ar)
                .append(":channel_layouts=stereo,asetpts=PTS-STARTPTS");
        if (i > 0 && clips.get(i - 1).transitionAfter) {
            af.append(",afade=t=in:st=0:d=").append(fmtNum(TRANSITION));
        }
        if (c.transitionAfter && i < clips.size() - 1) {
            af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - TRANSITION)))
                    .append(":d=").append(fmtNum(TRANSITION));
        }
        double aFadeIn = bakedClip ? 0 : Math.min(Math.max(0, c.audioInApplied), len);
        double aFadeOut = bakedClip ? 0 : Math.min(Math.max(0, c.audioOutApplied), len);
        if (aFadeIn > 0) af.append(",afade=t=in:st=0:d=").append(fmtNum(aFadeIn));
        if (aFadeOut > 0) {
            af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - aFadeOut)))
                    .append(":d=").append(fmtNum(aFadeOut));
        }
        af.append(",apad,atrim=0:").append(fmtNum(len)).append("[pa]");

        File part = new File(new File(DIR_PARTS), partKey(clips, i, rs) + ".mp4");
        part.getParentFile().mkdirs();
        // уже рендерили такую же часть — берём готовую, но только целиком дописанную:
        // прерванный рендер оставляет недописанный mp4, и раньше он шёл в склейку как есть
        if (part.isFile()) {
            if (partLooksGood(part, len, dir)) {
                partsFromCache++;
                return part;
            }
            part.delete();
        }
        cmd.add("-filter_complex");
        cmd.add(vf + ";" + af);
        cmd.add("-map");
        cmd.add("[pv]");
        cmd.add("-map");
        cmd.add("[pa]");
        cmd.add("-c:v");
        cmd.add("libx264");
        cmd.add("-threads");
        cmd.add(String.valueOf(EXPORT_THREADS));
        cmd.add("-preset");
        cmd.add("veryfast");
        cmd.add("-crf");
        cmd.add(String.valueOf(Math.max(12, rs.crf - 6)));
        cmd.add("-pix_fmt");
        cmd.add("yuv420p");
        cmd.add("-r");
        cmd.add(String.valueOf(rs.fps));
        cmd.add("-c:a");
        cmd.add("aac");
        cmd.add("-b:a");
        cmd.add("192k");
        cmd.add("-ar");
        cmd.add(String.valueOf(rs.ar));
        cmd.add("-ac");
        cmd.add("2");
        // пишем во временный файл: готовым часть становится только после удачного закрытия mp4
        File tmpPart = new File(part.getParentFile(), part.getName() + ".tmp.mp4");
        cmd.add("-progress");
        cmd.add("pipe:1");
        cmd.add("-nostats");
        cmd.add(tmpPart.getAbsolutePath());

        String err = runFfmpegPartProgress(cmd, len, i + 1, clips.size());
        if (err != null || !tmpPart.isFile()) {
            tmpPart.delete();
            return null;
        }
        if (!partLooksGood(tmpPart, len, dir)) {
            tmpPart.delete();   // недописан/битый — в кэш не пускаем
            return null;
        }
        try {
            Files.move(tmpPart.toPath(), part.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            tmpPart.delete();
            return null;
        }
        return part;
    }

    // заново проверить кэш всех частей текущего рендера и убить битое
    private void healPartsCache(List<Clip> clips, RenderSettings rs, String dir) {
        File dp = new File(DIR_PARTS);
        File[] tmps = dp.listFiles((d, n) -> n.endsWith(".tmp.mp4"));
        if (tmps != null) {
            for (File t : tmps) {
                try {
                    t.delete();   // недоделанные от прошлых срывов
                } catch (Exception ignored) {
                }
            }
        }
        for (int i = 0; i < clips.size(); i++) {
            if (renderCanceled) return;
            final int pn = i + 1;
            final int pall = clips.size();
            SwingUtilities.invokeLater(() -> {
                if (exportStatus != null && rendering) {
                    exportStatus.setText(T("Checking cache ", "Проверка кэша ") + pn + "/" + pall);
                }
            });
            File p = new File(dp, partKey(clips, i, rs) + ".mp4");
            if (!p.isFile()) continue;
            double len = Math.max(MIN_CLIP, clips.get(i).len());
            if (!partLooksGood(p, len, dir)) {
                p.delete();   // битая — рендер соберёт её заново, остальные останутся
            }
        }
    }

    private void removeCachedPart(List<Clip> clips, int i, RenderSettings rs) {
        try {
            new File(new File(DIR_PARTS), partKey(clips, i, rs) + ".mp4").delete();
        } catch (Exception ignored) {
        }
    }

    // ожидаемая длина проекта: видео-дорожка, а если звук длиннее — по звуку
    private double expectedTotal(List<Clip> clips, List<Clip> audio) {
        double vid = 0;
        for (Clip c : clips) vid += Math.max(MIN_CLIP, c.len());
        double aud = 0;
        for (Clip a : audio) {
            if (a.freePos) aud = Math.max(aud, Math.max(0, a.pos) + Math.max(MIN_CLIP, a.len()));
            else aud += Math.max(0, a.headGap) + Math.max(MIN_CLIP, a.len());
        }
        return Math.max(vid, aud);
    }

    // часть из кэша годна, только если её длина совпадает с длиной блока
    private boolean partLooksGood(File f, double want, String dir) {
        if (f == null || !f.isFile() || f.length() < 1000) return false;
        double d = probeDuration(f, dir);
        if (d <= 0.05) return false;   // mp4 без дописанного moov — так выглядит прерванный рендер
        double tol = Math.max(0.35, want * 0.02);
        return Math.abs(d - want) <= tol;
    }

    // прокси в экспорте: только если финал не крупнее прокси (960x540),
    // блок без кропа (кроп по долям от прокси съест качество) и прокси целый
    private File proxyForExport(Clip c, RenderSettings rs, double len, String dir) {
        if (c == null || c.photo || c.file == null) return null;
        if (rs.w > proxyW() || rs.h > proxyH()) return null;
        if (Math.abs(rs.w / (double) rs.h - canvasAspect()) > 0.01) return null;
        File px = proxyReady(c);   // прокси уже собран под формат проекта: кроп и заливка внутри
        if (px == null) return null;
        double d = probeDuration(px, dir);
        if (d <= 0.05) return null;
        if (Math.abs(d - len) > Math.max(0.4, len * 0.05)) return null;
        return px;
    }

    private int inputIdxAfter(List<String> cmd) {
        int n = 0;
        for (String s : cmd) if ("-i".equals(s)) n++;
        return n - 1;
    }

    // ЭТАП 2: склейка частей без перекодирования
    private File concatParts(List<File> parts, String dir) {
        try {
            File tempDir = new File(DIR_EFFECTS);
            tempDir.mkdirs();
            File out = new File(tempDir, "joined_" + System.nanoTime() + ".mp4");
            if (parts.size() == 1) {
                Files.copy(parts.get(0).toPath(), out.toPath(), StandardCopyOption.REPLACE_EXISTING);
                return out;
            }
            File list = new File(tempDir, "parts_" + System.nanoTime() + ".txt");
            StringBuilder sb = new StringBuilder();
            for (File p : parts) {
                sb.append("file '").append(p.getAbsolutePath().replace("\\", "/")).append("'\n");
            }
            Files.writeString(list.toPath(), sb.toString(), StandardCharsets.UTF_8);
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-f");
            cmd.add("concat");
            cmd.add("-safe");
            cmd.add("0");
            cmd.add("-i");
            cmd.add(list.getAbsolutePath());
            cmd.add("-c");
            cmd.add("copy");
            cmd.add(out.getAbsolutePath());
            String err = runFfmpeg(cmd);
            try {
                list.delete();
            } catch (Exception ignored) {
            }
            if (err != null || !out.isFile()) return null;
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private String doRender(List<Clip> clips, List<Clip> audio, String outPath, RenderSettings rs) {
        String dir = resolveFfmpegDir();
        if (dir == null) return "ffmpeg not found.";

        // всё то же самое уже рендерилось — отдаём готовый файл
        String sig = renderSignature(clips, audio, rs);
        File cacheDir = new File(DIR_FINAL);
        cacheDir.mkdirs();
        File cachedFinal = new File(cacheDir, sig + ".mp4");
        if (cachedFinal.isFile() && cachedFinal.length() > 10000) {
            // кэш финала тоже проверяем: рендер мог сорваться и оставить укороченный файл
            double cd = probeDuration(cachedFinal, dir);
            double want = expectedTotal(clips, audio);
            boolean usable = cd > 0.05 && (want <= 0.1 || cd >= want * 0.9 - 1.0);
            if (usable) {
                try {
                    Files.copy(cachedFinal.toPath(), new File(outPath).toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                    SwingUtilities.invokeLater(() -> {
                        if (exportProgress != null) exportProgress.setValue(100);
                        if (exportStatus != null) exportStatus.setText(T("Done! (from cache)", "Готово! (из кэша)"));
                    });
                    return null;
                } catch (Exception ignored) {
                }
            } else {
                cachedFinal.delete();   // огрызок от сорванного рендера — вон
            }
        }
        if (clips.isEmpty()) return "no clips to render.";

        List<String> cmd = new ArrayList<>();
        cmd.add(exe(dir, "ffmpeg"));
        cmd.add("-y");
        cmd.add("-hide_banner");

        List<String> filters = new ArrayList<>();
        StringBuilder concatIn = new StringBuilder();
        List<File> segTemps = new ArrayList<>();
        // подчищаем нарезки от прошлых рендеров
        File[] oldSegs = new File(DIR_EFFECTS).listFiles(
                (d, n) -> n.startsWith("seg_") && n.endsWith(".mkv"));
        if (oldSegs != null) {
            for (File f : oldSegs) f.delete();
        }
        int inputIdx = 0;
        int seg = 0;
        double total = 0;

        // ---------- ЭТАП 1: каждый блок рендерится в свой файл ----------
        for (int i = 0; i < clips.size(); i++) {
            total += Math.max(MIN_CLIP, clips.get(i).len());
        }
        double vidTotal = total;
        double audTotal = 0;
        for (Clip a : audio) {
            if (a.freePos) audTotal = Math.max(audTotal, Math.max(0, a.pos) + Math.max(MIN_CLIP, a.len()));
            else audTotal += Math.max(0, a.headGap) + Math.max(MIN_CLIP, a.len());
        }
        if (audTotal > vidTotal + 0.01) total = audTotal;

        partsFromCache = 0;
        partsFromProxy = 0;
        // как с отсутствующими файлами: сначала проверяем кэш, но битые части
        // (недописанный mp4 от прерванного рендера) сразу выкидываем — они рвут склейку
        healPartsCache(clips, rs, dir);
        List<File> parts = new ArrayList<>();
        for (int i = 0; i < clips.size(); i++) {
            if (renderCanceled) return "cancelled";
            final int pn = i + 1;
            final int pall = clips.size();
            SwingUtilities.invokeLater(() -> {
                if (exportStatus != null && rendering) {
                    String tag = "";
                    // «+N кэш» больше не выводим: кэш работает, но в статусе не светится
                    if (partsFromProxy > 0) tag += " +" + partsFromProxy + T(" proxy", " прокси");
                    exportStatus.setText(T("Part 1: ", "Часть 1: ") + pn + "/" + pall + tag);
                }
            });
            File part = renderPart(clips, i, rs, dir, segTemps);
            if (part == null && !renderCanceled) {
                // второй шанс — только для этого блока: чистим его кэш и рендерим заново,
                // остальные части не трогаем
                removeCachedPart(clips, i, rs);
                part = renderPart(clips, i, rs, dir, segTemps);
            }
            if (part == null) {
                Clip bad = clips.get(i);
                return "part failed: clip " + (i + 1) + " (" + bad.name + ")";
            }
            parts.add(part);
        }
        // ---------- ЭТАП 2: склейка без перекодирования ----------
        if (audTotal > vidTotal + 0.01) {
            File black = renderBlackPart(audTotal - vidTotal, rs, dir);
            if (black != null) parts.add(black);
        }
        File joined = concatParts(parts, dir);
        if (joined == null) return "concat failed";
        // предохранитель: склейка не может быть короче проекта, иначе тихо получился бы обрезанный файл
        double joinedDur = probeDuration(joined, dir);
        if (joinedDur > 0.1 && total > 1.0 && joinedDur < total * 0.9 - 1.0) {
            joined.delete();
            return "concat shortened: " + fmtNum(joinedDur) + "s of " + fmtNum(total) + "s";
        }

        // всё уже готово в частях: без наложений, отдельного звука и обложки
        // второй проход не нужен — отдаём склейку как есть (без перекодирования)
        boolean noExtras = overlayClips.isEmpty() && audio.isEmpty() && coverFile == null
                && "mp4".equals(rs.ext) && "libx264".equals(rs.vcodec);
        if (noExtras) {
            try {
                Files.copy(joined.toPath(), new File(outPath).toPath(), StandardCopyOption.REPLACE_EXISTING);
                joined.delete();
                try {
                    Files.copy(new File(outPath).toPath(), cachedFinal.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception ignored) {
                }
                for (File t : segTemps) {
                    try {
                        t.delete();
                    } catch (Exception ignored) {
                    }
                }
                return null;
            } catch (Exception ignored) {
                // не вышло скопировать — идём обычным путём
            }
        }
        cmd.add("-i");
        cmd.add(joined.getAbsolutePath());
        inputIdx = 1;
        filters.add("[0:v]setsar=1,format=yuv420p,setpts=PTS-STARTPTS[v0]");
        filters.add("[0:a]aformat=sample_fmts=fltp:sample_rates=" + rs.ar
                + ":channel_layouts=stereo,asetpts=PTS-STARTPTS[a0]");
        concatIn.setLength(0);
        concatIn.append("[v0][a0]");
        seg = 1;

        for (int i = 0; i < 0; i++) {   // блоки уже отрендерены на этапе 1
            if (renderCanceled) return "cancelled";
            Clip c = clips.get(i);
            if (c.file == null) return "clip has no file: " + c.name;

            if (c.headGap > 0.01) {
                double g = c.headGap;
                cmd.add("-f");
                cmd.add("lavfi");
                cmd.add("-t");
                cmd.add(fmtNum(g));
                cmd.add("-i");
                cmd.add("color=c=black:s=" + rs.w + "x" + rs.h + ":r=" + rs.fps);
                int gv = inputIdx++;
                cmd.add("-f");
                cmd.add("lavfi");
                cmd.add("-t");
                cmd.add(fmtNum(g));
                cmd.add("-i");
                cmd.add("anullsrc=r=" + rs.ar + ":cl=stereo");
                int ga = inputIdx++;

                filters.add("[" + gv + ":v]format=yuv420p,setsar=1,fps=" + rs.fps
                        + ",trim=duration=" + fmtNum(g) + "[v" + seg + "]");
                filters.add("[" + ga + ":a]aformat=sample_fmts=fltp:sample_rates=" + rs.ar
                        + ":channel_layouts=stereo,apad,atrim=0:" + fmtNum(g) + "[a" + seg + "]");
                concatIn.append("[v").append(seg).append("][a").append(seg).append("]");
                seg++;
                total += g;
            }

            double len = Math.max(MIN_CLIP, c.len());
            File src = c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file;
            if (src == null || !src.exists()) return "file not found: " + c.name;

            boolean hasV = c.photo || hasStream(c.file, dir, "v");
            boolean hasA = !c.photo && !c.audioOff && hasStream(c.file, dir, "a");

            int vI;
            if (c.photo) {
                cmd.add("-loop");
                cmd.add("1");
                cmd.add("-t");
                cmd.add(fmtNum(len));
                cmd.add("-i");
                cmd.add(src.getAbsolutePath());
                vI = inputIdx++;
            } else {
                double s0 = Math.max(0, c.srcStart);
                double s1 = c.srcEnd > s0 ? c.srcEnd : s0 + len;
                double dur = Math.max(MIN_CLIP, s1 - s0);
                final int segNo = i + 1;
                final int segAll = clips.size();
                SwingUtilities.invokeLater(() -> {
                    if (exportStatus != null && rendering) {
                        exportStatus.setText(T("Preparing ", "Подготовка ") + segNo + "/" + segAll);
                    }
                });
                // сначала режем кусок на диск, потом читаем его — большой исходник больше не ищем
                File segFile = cutSegment(src, s0, dur, dir);
                String inputPath = src.getAbsolutePath();
                double seekIn = s0;
                if (segFile != null) {
                    segTemps.add(segFile);
                    inputPath = segFile.getAbsolutePath();
                    // -ss внутри файла считается от его начала — вычитаем стартовый таймстемп
                    seekIn = Math.max(0, s0 - probeStart(segFile, dir));
                }
                cmd.add("-ss");
                cmd.add(fmtNum(seekIn));
                cmd.add("-t");
                cmd.add(fmtNum(dur));
                cmd.add("-i");
                cmd.add(inputPath);
                vI = inputIdx++;
            }

            int aI;
            if (hasA) {
                aI = vI;
            } else {
                cmd.add("-f");
                cmd.add("lavfi");
                cmd.add("-t");
                cmd.add(fmtNum(len));
                cmd.add("-i");
                cmd.add("anullsrc=r=" + rs.ar + ":cl=stereo");
                aI = inputIdx++;
            }

            int vSrc = vI;
            if (!hasV) {
                cmd.add("-f");
                cmd.add("lavfi");
                cmd.add("-t");
                cmd.add(fmtNum(len));
                cmd.add("-i");
                cmd.add("color=c=black:s=" + rs.w + "x" + rs.h + ":r=" + rs.fps);
                vSrc = inputIdx++;
            }

            StringBuilder vf = new StringBuilder();
            vf.append("[").append(vSrc).append(":v]");
            if (c.cropW < 0.9999 || c.cropH < 0.9999 || c.cropX > 0.0001 || c.cropY > 0.0001) {
                vf.append("crop=w=floor(iw*").append(fmtNum(c.cropW)).append("/2)*2")
                        .append(":h=floor(ih*").append(fmtNum(c.cropH)).append("/2)*2")
                        .append(":x=iw*").append(fmtNum(c.cropX))
                        .append(":y=ih*").append(fmtNum(c.cropY)).append(",");
            }
            boolean cropped = c.cropW < 0.9999 || c.cropH < 0.9999
                    || c.cropX > 0.0001 || c.cropY > 0.0001;
            if (cropped) {
                vf.append("scale=").append(rs.w).append(":").append(rs.h)
                        .append(":force_original_aspect_ratio=disable,");
            } else {
                vf.append("scale=").append(rs.w).append(":").append(rs.h)
                        .append(":force_original_aspect_ratio=decrease,");
                vf.append("pad=").append(rs.w).append(":").append(rs.h)
                        .append(":(ow-iw)/2:(oh-ih)/2,");
            }
            vf.append("setsar=1,fps=").append(rs.fps).append(",format=yuv420p,setpts=PTS-STARTPTS");
            if (i > 0 && clips.get(i - 1).transitionAfter) {
                vf.append(",fade=t=in:st=0:d=").append(fmtNum(TRANSITION));
            }
            if (c.transitionAfter && i < clips.size() - 1) {
                vf.append(",fade=t=out:st=").append(fmtNum(Math.max(0, len - TRANSITION)))
                        .append(":d=").append(fmtNum(TRANSITION));
            }
            double fadeIn = Math.min(c.fadeInApplied, len);
            double fadeOut = Math.min(c.fadeOutApplied, len);
            if (fadeIn > 0) {
                vf.append(",fade=t=in:st=0:d=").append(fmtNum(fadeIn));
            }
            if (fadeOut > 0) {
                vf.append(",fade=t=out:st=").append(fmtNum(Math.max(0, len - fadeOut)))
                        .append(":d=").append(fmtNum(fadeOut));
            }
            if (c.epic) {
                // «ЭПИК» в целых кадрах 30 fps: по краям 3 кадра чёрного, в середине 1 кадр из 3
                int epicFrames = (int) Math.max(1, Math.round(len * 30));
                int epicTailF = Math.max(0, epicFrames - 3);
                vf.append(",drawbox=x=0:y=0:w=iw:h=ih:color=black:t=fill")
                        .append(":enable='lt(round(t*30),3)+gte(round(t*30),").append(epicTailF)
                        .append(")+lt(mod(round(t*30),3),1)'");
            }
            vf.append(",tpad=stop_mode=clone:stop_duration=").append(fmtNum(len + 1))
                    .append(",trim=duration=").append(fmtNum(len));
            vf.append("[v").append(seg).append("]");
            filters.add(vf.toString());

            StringBuilder af = new StringBuilder();
            af.append("[").append(aI).append(":a]");
            af.append("aformat=sample_fmts=fltp:sample_rates=" + rs.ar + ":channel_layouts=stereo");
            af.append(",asetpts=PTS-STARTPTS");
            if (i > 0 && clips.get(i - 1).transitionAfter) {
                af.append(",afade=t=in:st=0:d=").append(fmtNum(TRANSITION));
            }
            if (c.transitionAfter && i < clips.size() - 1) {
                af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - TRANSITION)))
                        .append(":d=").append(fmtNum(TRANSITION));
            }
            if (fadeIn > 0) {
                af.append(",afade=t=in:st=0:d=").append(fmtNum(fadeIn));
            }
            if (fadeOut > 0) {
                af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - fadeOut)))
                        .append(":d=").append(fmtNum(fadeOut));
            }
            double aFadeIn = Math.min(Math.max(0, c.audioInApplied), len);
            double aFadeOut = Math.min(Math.max(0, c.audioOutApplied), len);
            if (aFadeIn > 0) {
                af.append(",afade=t=in:st=0:d=").append(fmtNum(aFadeIn));
            }
            if (aFadeOut > 0) {
                af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - aFadeOut)))
                        .append(":d=").append(fmtNum(aFadeOut));
            }
            af.append(",apad,atrim=0:").append(fmtNum(len));
            af.append("[a").append(seg).append("]");
            filters.add(af.toString());

            concatIn.append("[v").append(seg).append("][a").append(seg).append("]");
            seg++;
            total += len;
        }

        if (seg <= 0) return "nothing to render.";

        filters.add(concatIn + "concat=n=" + seg + ":v=1:a=1[vout][aout]");

        // --- аудиодорожка: подмешиваем её в общий звук по позициям на таймлайне ---
        String aOut = "[aout]";
        List<String> aMix = new ArrayList<>();
        aMix.add("[aout]");
        double aPos = 0;
        for (Clip c : audio) {
            double aLen = Math.max(MIN_CLIP, c.len());
            double aStart;
            if (c.freePos) {
                aStart = Math.max(0, c.pos);
            } else {
                aStart = aPos + Math.max(0, c.headGap);
                aPos = aStart + aLen;
            }
            if (c.file == null || !c.file.exists()) continue;
            if (aStart >= total - 0.001) continue;
            if (!hasStream(c.file, dir, "a")) continue;

            // ВАЖНО: у звуковых блоков смещение В САМОМ ФАЙЛЕ — это c.start
            // (именно так режет превью в wavFor). Раньше рендер брал srcStart —
            // из-за этого обрезка не применялась и звук играл с начала исходника
            double s0 = audioFileOffset(c);
            double fileDur = probeDuration(c.file, dir);
            double avail = fileDur > 0 ? Math.max(0, fileDur - s0) : aLen;
            double dur = Math.max(MIN_CLIP, Math.min(Math.min(aLen, avail), total - aStart));

            cmd.add("-ss");
            cmd.add(fmtNum(s0));
            cmd.add("-t");
            cmd.add(fmtNum(dur));
            cmd.add("-i");
            cmd.add(c.file.getAbsolutePath());
            int ai = inputIdx++;

            long ms = Math.max(0, Math.round(aStart * 1000.0));
            double fIn = Math.min(Math.max(0, c.audioInApplied), dur);
            double fOut = Math.min(Math.max(0, c.audioOutApplied), dur);
            StringBuilder afx = new StringBuilder();
            afx.append("aformat=sample_fmts=fltp:sample_rates=").append(rs.ar)
                    .append(":channel_layouts=stereo,asetpts=PTS-STARTPTS,atrim=0:").append(fmtNum(dur));
            if (fIn > 0) {
                afx.append(",afade=t=in:st=0:d=").append(fmtNum(fIn));
            }
            if (fOut > 0) {
                afx.append(",afade=t=out:st=").append(fmtNum(Math.max(0, dur - fOut)))
                        .append(":d=").append(fmtNum(fOut));
            }
            afx.append(",adelay=").append(ms).append("|").append(ms)
                    .append(",apad=whole_dur=").append(fmtNum(total))
                    .append(",atrim=0:").append(fmtNum(total));
            filters.add("[" + ai + ":a]" + afx + "[am" + ai + "]");
            aMix.add("[am" + ai + "]");
            dbgSave("audio block " + c.file.getName() + " ss=" + fmtNum(s0)
                    + " dur=" + fmtNum(dur) + " at=" + fmtNum(aStart)
                    + " start=" + fmtNum(c.start) + " srcStart=" + fmtNum(c.srcStart));
        }

        // --- текст, картинки и видео на дорожке наложения ---
        String vOut = "[vout]";
        int tIdx = 0;
        for (TextClip tc : overlayClips) {
            if (tc.isVideo()) {
                double tLen = Math.max(MIN_CLIP, tc.len());
                cmd.add("-stream_loop");
                cmd.add("-1");
                double ovSpeed = Math.max(0.01, tc.speedApplied);
                cmd.add("-t");
                cmd.add(fmtNum(tLen * ovSpeed));
                cmd.add("-i");
                cmd.add(tc.image.getAbsolutePath());
                int idx = inputIdx++;

                // звук видео-наложения — подмешиваем в общий звук
                if (!tc.audioOff && hasStream(tc.image, dir, "a")) {
                    double aStart = Math.max(0, tc.start);
                    double aDur = Math.min(tLen, Math.max(MIN_CLIP, total - aStart));
                    long ms = Math.max(0, Math.round(aStart * 1000.0));
                    double fInA = Math.min(Math.max(0, tc.audioIn), aDur);
                    double fOutA = Math.min(Math.max(0, tc.audioOut), aDur);
                    StringBuilder ax = new StringBuilder();
                    ax.append("aformat=sample_fmts=fltp:sample_rates=").append(rs.ar)
                            .append(":channel_layouts=stereo,asetpts=PTS-STARTPTS,atrim=0:")
                            .append(fmtNum(aDur));
                    if (Math.abs(ovSpeed - 1.0) > 0.001) {
                        ax.append(atempoChain(ovSpeed));
                    }
                    ax.append(",volume=").append(fmtNum(Math.max(0, tc.volApplied)));
                    if (fInA > 0) {
                        ax.append(",afade=t=in:st=0:d=").append(fmtNum(fInA));
                    }
                    if (fOutA > 0) {
                        ax.append(",afade=t=out:st=").append(fmtNum(Math.max(0, aDur - fOutA)))
                                .append(":d=").append(fmtNum(fOutA));
                    }
                    ax.append(",adelay=").append(ms).append("|").append(ms)
                            .append(",apad=whole_dur=").append(fmtNum(total))
                            .append(",atrim=0:").append(fmtNum(total));
                    filters.add("[" + idx + ":a]" + ax + "[ovam" + idx + "]");
                    aMix.add("[ovam" + idx + "]");
                }

                Dimension src = overlaySourceSize(tc);
                double cw = Math.max(0.0001, tc.cropW > 0.0001 ? tc.cropW : 1);
                double ch = Math.max(0.0001, tc.cropH > 0.0001 ? tc.cropH : 1);
                double srcW = src.width * cw;
                double srcH = src.height * ch;
                double fw, fh;
                if (tc.fullscreen) {
                    double rad = Math.toRadians(tc.rot);
                    double cs = Math.abs(Math.cos(rad));
                    double sn = Math.abs(Math.sin(rad));
                    double k = Math.min(rs.w / (srcW * cs + srcH * sn),
                            rs.h / (srcW * sn + srcH * cs));
                    fw = srcW * k;
                    fh = srcH * k;
                } else {
                    fh = (tc.size > 0.0001 ? tc.size : 0.4) * rs.h;
                    fh = Math.min(fh, rs.h * 0.8);
                    if (fh < rs.h * 0.12) fh = rs.h * 0.12;
                    fw = fh * srcW / srcH;
                    if (fw > rs.w * 0.9) {
                        fw = rs.w * 0.9;
                        fh = fw * srcH / srcW;
                    }
                }
                int sw = Math.max(2, ((int) Math.round(fw)) & ~1);
                int sh = Math.max(2, ((int) Math.round(fh)) & ~1);

                int px = (int) Math.round(tc.cx * rs.w - sw / 2.0);
                int py = (int) Math.round(tc.cy * rs.h - sh / 2.0);
                int px2 = px;
                int py2 = py;

                StringBuilder tb = new StringBuilder();
                tb.append("[").append(idx).append(":v]");
                if (tc.cropW < 0.9999 || tc.cropH < 0.9999
                        || tc.cropX > 0.0001 || tc.cropY > 0.0001) {
                    tb.append("crop=w=floor(iw*").append(fmtNum(tc.cropW)).append("/2)*2")
                            .append(":h=floor(ih*").append(fmtNum(tc.cropH)).append("/2)*2")
                            .append(":x=iw*").append(fmtNum(tc.cropX))
                            .append(":y=ih*").append(fmtNum(tc.cropY)).append(",");
                }
                tb.append("format=rgba,scale=")
                        .append(sw).append(":").append(sh)
                        .append(":force_original_aspect_ratio=disable,setsar=1,fps=").append(rs.fps);
                if (Math.abs(ovSpeed - 1.0) > 0.001) {
                    tb.append(",setpts=PTS/").append(fmtNum(ovSpeed));
                }
                double fIn = Math.max(0, tc.fadeIn);
                double fOut = Math.max(0, tc.fadeOut);
                if (fIn > 0.001) {
                    tb.append(",fade=t=in:st=0:d=").append(fmtNum(Math.min(fIn, tLen)))
                            .append(":alpha=1");
                }
                if (fOut > 0.001) {
                    double d = Math.min(fOut, tLen);
                    tb.append(",fade=t=out:st=").append(fmtNum(Math.max(0, tLen - d)))
                            .append(":d=").append(fmtNum(d)).append(":alpha=1");
                }
                tb.append(",colorchannelmixer=aa=")
                        .append(fmtNum(Math.max(0.01, Math.min(1, tc.opacity))));
                if (Math.abs(tc.rot) > 0.01) {
                    // поворот в том же кадре — без раздувания и отступов
                    tb.append(",rotate=").append(fmtNum(Math.toRadians(tc.rot)))
                            .append(":c=none:ow=iw:oh=ih");
                }
                tb.append(",setpts=PTS-STARTPTS+").append(fmtNum(Math.max(0, tc.start))).append("/TB");
                tb.append("[ovv").append(tIdx).append("]");
                filters.add(tb.toString());

                String nv = "[vovl" + tIdx + "]";
                filters.add(vOut + "[ovv" + tIdx + "]overlay=x=" + px2 + ":y=" + py2
                        + ":eof_action=pass:enable='between(t," + fmtNum(Math.max(0, tc.start))
                        + "," + fmtNum(Math.max(0, tc.end)) + ")'" + nv);
                vOut = nv;
                tIdx++;
                continue;
            }
            File png = renderOverlayPng(tc, rs.w, rs.h);
            if (png == null) continue;

            double tLen = Math.max(MIN_CLIP, tc.len());
            cmd.add("-loop");
            cmd.add("1");
            cmd.add("-t");
            cmd.add(fmtNum(tLen));
            cmd.add("-i");
            cmd.add(png.getAbsolutePath());
            int idx = inputIdx++;

            StringBuilder tb = new StringBuilder();
            tb.append("[").append(idx).append(":v]format=rgba,setpts=PTS-STARTPTS");
            double fIn = Math.max(0, tc.fadeIn);
            double fOut = Math.max(0, tc.fadeOut);
            if (fIn > 0.001) {
                tb.append(",fade=t=in:st=0:d=").append(fmtNum(Math.min(fIn, tLen)))
                        .append(":alpha=1");
            }
            if (fOut > 0.001) {
                double d = Math.min(fOut, tLen);
                tb.append(",fade=t=out:st=").append(fmtNum(Math.max(0, tLen - d)))
                        .append(":d=").append(fmtNum(d)).append(":alpha=1");
            }
            tb.append(",setpts=PTS-STARTPTS+").append(fmtNum(Math.max(0, tc.start))).append("/TB");
            tb.append("[txtv").append(tIdx).append("]");
            filters.add(tb.toString());

            String nv = "[vtxt" + tIdx + "]";
            filters.add(vOut + "[txtv" + tIdx + "]overlay=0:0:eof_action=pass"
                    + ":enable='between(t," + fmtNum(Math.max(0, tc.start))
                    + "," + fmtNum(Math.max(0, tc.end)) + ")'" + nv);
            vOut = nv;
            tIdx++;
        }

        // звук видео-наложения собираем в общий микс уже после всех входов
        if (aMix.size() > 1) {
            filters.add(String.join("", aMix) + "amix=inputs=" + aMix.size()
                    + ":duration=first:dropout_transition=0:normalize=0[aoutall]");
            aOut = "[aoutall]";
        }

        // обложка (attached picture)
        int coverIdx = -1;        if (coverFile != null && coverFile.isFile()
                && !"webm".equals(rs.ext) && !"avi".equals(rs.ext)) {
            cmd.add("-i");
            cmd.add(coverFile.getAbsolutePath());
            coverIdx = inputIdx++;
        }

        // однопоточный фильтр-граф: ночные сборки ffmpeg мёртво встают на многопоточном concat
        cmd.add("-filter_complex_threads");
        cmd.add("1");
        cmd.add("-filter_complex");
        cmd.add(String.join(";", filters));
        cmd.add("-map");
        cmd.add(vOut);
        cmd.add("-map");
        cmd.add(aOut);
        if (coverIdx >= 0) {
            cmd.add("-map");
            cmd.add(coverIdx + ":v");
        }

        if ("libvpx-vp9".equals(rs.vcodec)) {
            cmd.add("-c:v");
            cmd.add("libvpx-vp9");
            cmd.add("-b:v");
            cmd.add("0");
            cmd.add("-crf");
            cmd.add(String.valueOf(rs.crf));
            cmd.add("-row-mt");
            cmd.add("1");
        } else if ("libx265".equals(rs.vcodec)) {
            cmd.add("-c:v");
            cmd.add("libx265");
            cmd.add("-preset");
            cmd.add("veryfast");
            cmd.add("-crf");
            cmd.add(String.valueOf(rs.crf));
            cmd.add("-tag:v");
            cmd.add("hvc1");
        } else {
            cmd.add("-c:v");
            cmd.add("libx264");
            cmd.add("-preset");
            cmd.add("veryfast");
            cmd.add("-crf");
            cmd.add(String.valueOf(rs.crf));
        }

        cmd.add("-pix_fmt");
        cmd.add("yuv420p");
        if (coverIdx >= 0) {
            cmd.add("-c:v:1");
            cmd.add("mjpeg");
            cmd.add("-pix_fmt:1");
            cmd.add("yuvj420p");
            cmd.add("-disposition:v:1");
            cmd.add("attached_pic");
        }
        cmd.add("-c:a");
        cmd.add(rs.acodec);
        cmd.add("-b:a");
        cmd.add(rs.abr + "k");
        cmd.add("-ar");
        cmd.add(String.valueOf(rs.ar));
        cmd.add("-ac");
        cmd.add("2");
        cmd.add("-r");
        cmd.add(String.valueOf(rs.fps));
        if (!"webm".equals(rs.ext) && !"avi".equals(rs.ext)) {
            cmd.add("-movflags");
            cmd.add("+faststart");
        }
        cmd.add("-progress");
        cmd.add("pipe:1");
        cmd.add("-nostats");
        cmd.add(outPath);

        String err = runFfmpegProgress(cmd, total);
        // нарезки и части больше не нужны
        for (File t : segTemps) {
            try {
                t.delete();
            } catch (Exception ignored) {
            }
        }
        for (File t : parts) {
            if (t.getParentFile() != null
                    && "Parts".equals(t.getParentFile().getName())) continue;   // кэш не трогаем
            try {
                t.delete();
            } catch (Exception ignored) {
            }
        }
        try {
            joined.delete();
        } catch (Exception ignored) {
        }
        if (err != null) return err + "\n\nCMD: " + String.join(" ", cmd);
        try {
            Files.copy(new File(outPath).toPath(), cachedFinal.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            if (exportProgress != null) exportProgress.setValue(100);
        });
        return null;
    }

    private String runFfmpegProgress(List<String> cmd, double total) {
        try {
            if (renderCanceled) return "cancelled";
            final int session = renderSession;
            ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            renderProc = p;
            bakeProc = p;

            StringBuilder log = new StringBuilder();
            double lastUs = -1;
            long lastMove = System.currentTimeMillis();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (renderCanceled) {   // отмена — сразу гасим ffmpeg
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        break;
                    }
                    // сторож: три минуты без движения прогресса — считаем зависанием
                    if (System.currentTimeMillis() - lastMove > 180000) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        return "stalled at " + fmtDur(lastUs / 1000000.0) + "\n"
                                + T("Render stalled: ffmpeg produced no frames for 3 minutes. The seek to this point in the source file hangs — try trimming that clip or re-exporting the source.",
                                "Рендер завис: ffmpeg 3 минуты не выдавал кадры. Зависает переход к этому месту исходника — попробуй подрезать этот блок или пересоздать исходник.");
                    }
                    log.append(line).append('\n');
                    if (log.length() > 6000) {
                        log.delete(0, log.length() - 6000);
                    }
                    int k = line.indexOf("out_time_us=");
                    if (k >= 0 && total > 0) {
                        try {
                            double us = Double.parseDouble(line.substring(k + 12).trim());
                            if (us > lastUs + 1000) {
                                lastUs = us;
                                lastMove = System.currentTimeMillis();
                            }
                            int pct = (int) Math.round(Math.min(0.99, us / 1000000.0 / total) * 100);
                            SwingUtilities.invokeLater(() -> {
                                if (session != renderSession || renderCanceled || !rendering) return;
                                if (exportProgress != null) exportProgress.setValue(pct);
                                // проценты под полоской; на 100% — только «Готово!»
                                if (exportStatus != null && pct < 100) {
                                    exportStatus.setForeground(GREEN);
                                    exportStatus.setText(T("Part 2: ", "Часть 2: ") + pct + "%");
                                }
                            });
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            int code = p.waitFor();
            renderProc = null;
            bakeProc = null;
            if (renderCanceled) return "cancelled";
            if (code != 0) {
                return "code " + code + "\n" + log;
            }
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }


    private String runFfmpeg(List<String> cmd) {
        try {
            if (renderCanceled) return "cancelled";
            ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            bakeProc = p;

            StringBuilder log = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    log.append(line).append('\n');
                    if (log.length() > 4000) {
                        log.delete(0, log.length() - 4000);
                    }
                }
            }

            int code = p.waitFor();
            bakeProc = null;
            if (code != 0) {
                return "code " + code + "\n" + log;
            }
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    // рендер одной части с прогрессом: процент блока показываем, только если
    // блок рендерится дольше 20 секунд (короткие блоки не мигают цифрами)
    private String runFfmpegPartProgress(List<String> cmd, double total, int pn, int pall) {
        try {
            if (renderCanceled) return "cancelled";
            final int session = renderSession;
            ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            renderProc = p;
            bakeProc = p;

            long partStart = System.currentTimeMillis();
            StringBuilder log = new StringBuilder();
            double lastUs = -1;
            long lastMove = System.currentTimeMillis();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (renderCanceled) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        break;
                    }
                    if (System.currentTimeMillis() - lastMove > 180000) {
                        try {
                            p.destroyForcibly();
                        } catch (Exception ignored) {
                        }
                        return "stalled at " + fmtDur(lastUs / 1000000.0) + "\n"
                                + T("Render stalled: ffmpeg produced no frames for 3 minutes. The seek to this point in the source file hangs — try trimming that clip or re-exporting the source.",
                                "Рендер завис: ffmpeg 3 минуты не выдавал кадры. Зависает переход к этому месту исходника — попробуй подрезать этот блок или пересоздать исходник.");
                    }
                    log.append(line).append('\n');
                    if (log.length() > 6000) {
                        log.delete(0, log.length() - 6000);
                    }
                    int k = line.indexOf("out_time_us=");
                    if (k >= 0 && total > 0) {
                        try {
                            double us = Double.parseDouble(line.substring(k + 12).trim());
                            if (us > lastUs + 1000) {
                                lastUs = us;
                                lastMove = System.currentTimeMillis();
                            }
                            double frac = Math.min(0.99, us / 1000000.0 / total);
                            if (System.currentTimeMillis() - partStart >= 20000) {
                                final int bpct = (int) Math.round(frac * 100);
                                final int allPct = (int) Math.round(((pn - 1) + frac) / Math.max(1, pall) * 100);
                                SwingUtilities.invokeLater(() -> {
                                    if (session != renderSession || renderCanceled || !rendering) return;
                                    if (exportProgress != null) exportProgress.setValue(Math.min(99, allPct));
                                    if (exportStatus != null) {
                                        exportStatus.setForeground(GREEN);
                                        exportStatus.setText(T("Part 1: ", "Часть 1: ") + pn + "/" + pall + " — " + bpct + "%");
                                    }
                                });
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            int code = p.waitFor();
            renderProc = null;
            bakeProc = null;
            if (renderCanceled) return "cancelled";
            if (code != 0) return "code " + code + "\n" + log;
            return null;
        } catch (Exception e) {
            return e.getMessage() == null ? e.toString() : e.getMessage();
        }
    }

    private String fmtNum(double v) {
        return String.format(Locale.US, "%.3f", v);
    }

    private void resetExportUi() {
        rendering = false;
        exportOkBtn.setText("Render");
        exportProgress.setVisible(false);
        setFieldsEnabled(true);
        updateRenderButton();
    }

    private void setFieldsEnabled(boolean enabled) {
        Dropdown[] all = {formatDd, codecDd, fpsDd, resDd, qualityDd, audioDd};
        for (Dropdown d : all) {
            if (d != null) d.setEnabled(enabled);
        }
        // во время рендера обложку менять нельзя
        if (exportCoverBtn != null) exportCoverBtn.setEnabled(enabled);
    }

    private JPanel settingRow(String name, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel l = label(name, MUTED, 12, false);
        l.setPreferredSize(new Dimension(90, 20));

        row.add(l, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private JPanel sliderRow(String name, KnobSlider slider) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel l = label(name, MUTED, 12, false);
        l.setPreferredSize(new Dimension(46, 20));

        JLabel val = label("0.0 s", MUTED, 11, false);
        val.setPreferredSize(new Dimension(46, 20));
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        slider.addListener(v -> val.setText(String.format(Locale.US, "%.1f s", v)));

        row.add(l, BorderLayout.WEST);
        row.add(slider, BorderLayout.CENTER);
        row.add(val, BorderLayout.EAST);
        return row;
    }

    private void placeDialog(JDialog d, int extraY) {
        int x = getX() + getWidth() / 2 - d.getWidth() / 2 + 160;
        int y = getY() + 80 + extraY;
        d.setLocation(x, y);
    }

    private static final String G_HEAD = "#C9A3E8";
    private static final String G_TEXT = "#EDEFF2";
    private static final String G_MUTED = "#B3B9C3";
    private static final String G_KEY = "#9BD79A";
    private static final String G_ACC = "#7FB8E0";

    // устройство записи — живыми кнопками прямо в тексте гайда, в конце блока «Микрофон»
    private void selectMicDevice(int idx) {
        List<javax.sound.sampled.Mixer.Info> list = micMixers();
        if (idx < 0 || idx >= list.size()) return;
        micMixer = list.get(idx);
        saveMicDevice();
        fillMicDevices();
        if (guideIdea == null) return;
        int pos = guideScroll.getVerticalScrollBar().getValue();
        guideMicBox = buildGuideMicButtons();
        layoutGuideStack();
        SwingUtilities.invokeLater(() -> {
            fitGuideParts();
            guideScroll.getVerticalScrollBar().setValue(pos);
        });
    }

    // ссылка (href) в точке клика, если она есть
    private void guideSection(StringBuilder sb, String title, String[] lines) {
        sb.append("<p style='margin-top:10px; margin-bottom:2px;'>")
                .append("<font color='").append(G_HEAD).append("' size='3'><b>")
                .append(title).append("</b></font></p><ul style='margin-top:0;'>");
        for (String l : lines) {
            sb.append("<li>").append(l).append("</li>");
        }
        sb.append("</ul>");
    }

    private String guideHtml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:Segoe UI,Microsoft YaHei UI,Microsoft YaHei,SimSun; font-size:11px; color:")
                .append(G_TEXT).append(";'>");

        sb.append("<p style='margin-bottom:2px;'><font color='").append(G_HEAD)
                .append("' size='5'><b>ZimCut</b></font> <font color='").append(G_MUTED)
                .append("'>").append(T("— quick guide", "— краткий гайд")).append("</font></p>");
        sb.append("<p style='margin-top:0;'><font color='").append(G_MUTED).append("'>")
                .append(T("Tiny editor for simple cutting: video track, audio track, "
                                + "overlay track and the timeline at the bottom.",
                        "Миниатюрный редактор для простого монтажа: видео-дорожка, "
                                + "аудио-дорожка, дорожка наложения и таймлайн снизу."))
                .append("</font></p>");

        guideSection(sb, T("WINDOWS", "ОКНА"), new String[]{
                T("Any open window blocks the project; in a dialog Esc — cancel, Ctrl+S — apply, Ctrl+Z — close without saving.",
                        "Любое окно блокирует проект; в диалоге Esc — отмена, Ctrl+S — применить, Ctrl+Z — закрыть без сохранения."),
                T("While a render runs nothing can be clicked.",
                        "Пока идёт рендер, ничего не нажимается."),
                T("One project — one window: a project already open in another ZimCut window shows a warning. Different projects open in parallel just fine.",
                        "Один проект — одно окно: если проект уже открыт в другом окне ZimCut, появится предупреждение. Разные проекты открываются параллельно спокойно."),
                T("The same project cannot be opened twice even with the Open project button — the warning pops up instead of reloading.",
                        "Один и тот же проект нельзя открыть дважды даже кнопкой «Открыть проект» — вместо перезагрузки появится предупреждение."),
                T("Do not rename .zim files by hand: the undo history and safety backups are tied to the file name, and an open project keeps saving to the old path (a duplicate appears). Need another name — rename only with the project closed.",
                        "Не переименовывай .zim вручную: история отмены и страховочные копии привязаны к имени файла, а открытый проект продолжает сохраняться по старому пути (появляется дубль). Нужно другое имя — переименовывай только с закрытым проектом."),
                T("If a project file is gone from disk, a grey «Missing files!» line appears under the project name, and the Render button in the export window turns red and stays disabled.",
                        "Если файл проекта пропал с диска, под именем проекта появляется серая надпись «Отсутствуют файлы!», а кнопка «Рендер» в окне экспорта краснеет и не нажимается.")
        });

        guideSection(sb, T("PROJECT FORMAT", "ФОРМАТ ПРОЕКТА"), new String[]{
                T("Ctrl+N asks for the format: horizontal 16:9 or vertical 9:16. A vertical project also asks how to fit the video: crop or fill.",
                        "Ctrl+N спрашивает формат: горизонтальный 16:9 или вертикальный 9:16. Для вертикального — ещё и как вписать видео: обрезка или заливка."),
                T("Without a project the window shows a hint instead of the tracks: Ctrl+N — create, Ctrl+O — open.",
                        "Без проекта вместо дорожек показывается подсказка: Ctrl+N — создать, Ctrl+O — открыть."),
                T("The green «i» in the top left corner of the start screen opens this guide; in the editor the same button sits in the Preview header, next to the proxy arrow.",
                        "Зелёная «i» в левом верхнем углу заставки открывает этот гайд; в редакторе та же кнопка — в шапке превью, рядом со стрелкой прокси."),
                T("Fill: the video stays centred, the empty space gets a blurred copy of the frame, so the hue follows the video. In the preview the fill appears once the proxy is built (Ctrl+Shift+P).",
                        "Заливка: видео стоит по центру, пустое место заполняет размытая копия кадра, поэтому оттенок меняется вместе с видео. В превью заливка видна после сборки прокси (Ctrl+Shift+P)."),
                T("Vertical + crop: every new block is cropped to 9:16 in the centre at the largest size and fills the whole screen. The CROP button (C) still lets you adjust it by hand.",
                        "Вертикаль + обрезка: каждый новый блок сразу режется по центру под 9:16 максимально крупно и занимает весь экран. Кнопка ОБРЕЗКА (C) по-прежнему даёт поправить вручную."),
                T("Nothing is ever stretched: a custom-size video keeps its proportions and touches the frame edges, the rest is filled.",
                        "Ничего не растягивается: видео любого разрешения сохраняет пропорции и касается краёв кадра, остальное закрывает заливка.")
        });

        guideSection(sb, T("BLOCKS", "БЛОКИ"), new String[]{
                T("Right click selects a block without moving the playhead; the wheel click only moves the playhead (a seek during playback) — never past the last block.",
                        "ПКМ выделяет блок, не двигая плейхед; клик колесом только двигает плейхед (во время плея это seek) — но не за последний блок."),
                T("Hold a block for 0.5 s to drag it into any gap — the same hold moves photos and videos between the video track and the overlay track.",
                        "Зажми блок на 0.5 с — переносишь в любой промежуток; тем же удержанием фото и видео ходят между видеодорожкой и наложением."),
                T("If something does not fit, a red \"no\" sign appears next to the cursor and nothing is added — no dialogs.",
                        "Если что-то не влезает, рядом с курсором появляется красный знак «нельзя» и ничего не добавляется — никаких окон."),
                T("Effects travel with the block: speed, IN/OUT, volume, audio off, crop. Overlay-only ones (opacity, size, rotation, full frame) come back with it.",
                        "Эффекты едут вместе с блоком: скорость, ВВОД/ВЫВОД, громкость, без звука, обрезка. Особые для наложения (прозрачность, размер, поворот, на весь кадр) возвращаются вместе с ним."),
                T("Trim by the edges, only the selected block; the left edge leaves no hole; the minimum is 0.1 s.",
                        "Обрезка — за края, только у выделенного блока; слева без дырок; минимум 0.1 с."),
                T("On the video track Q / X / R / U work on the block under the playhead; audio and overlay blocks must be selected first.",
                        "На видеодорожке Q / X / R / U работают по блоку под плейхедом; аудио и наложение сначала выдели."),
                T("Cutting or deleting while playing pauses for a moment and carries on.",
                        "Рез или удаление во время плея — короткая пауза и дальше.")
        });

        guideSection(sb, T("IMPORT", "ИМПОРТ"), new String[]{
                T("Drop files onto a track: video and photos — video or overlay, audio — the audio track only. A cross cursor means not allowed.",
                        "Бросай файлы на дорожку: видео и фото — на видео или наложение, аудио — только на аудио. Крестик у курсора — сюда нельзя."),
                T("A green stick between blocks is the insert point, a green phantom at the end shows what gets added.",
                        "Зелёная палка между блоками — точка вставки, зелёный фантом в конце — что добавится."),
                T("Overlay: the block lands exactly where you dropped it; the spot is taken or the block doesn't fit — nothing is added.",
                        "Наложение: блок встаёт ровно туда, куда бросил; место занято или не влезает — ничего не добавляется.")
        });

        guideSection(sb, T("BETWEEN TRACKS", "МЕЖДУ ДОРОЖКАМИ"), new String[]{
                T("The target switches as soon as the cursor crosses the long button between the tracks — no need to reach the other track.",
                        "Цель меняется, как только курсор пересёк длинную кнопку между дорожками — до самой дорожки тащить не нужно."),
                T("To overlay: the full phantom appears only if the block fits between the overlay blocks and stays inside the video track. No room — a red 🚫 follows the cursor, and releasing leaves the block where it was.",
                        "На наложение: полный фантом появляется, только если блок влезает между блоками наложения и не выходит за видеодорожку. Нет места — рядом с курсором красный 🚫, отпустил — блок остался на месте."),
                T("To video: like an import (stick / phantom). Length, crop and speed survive; overlay size, rotation, opacity and text don't.",
                        "На видео: как при импорте (палка / фантом). Длина, обрезка и скорость сохраняются; размер, поворот, прозрачность наложения и текст — нет.")
        });

        guideSection(sb, T("TRANSITIONS", "ПЕРЕХОДЫ"), new String[]{
                T("Hover a seam — «add» appears, click it; «del» on a seam removes the transition. Seams next to the selected block hide.",
                        "Наведи на стык — появится «add», клик добавляет; «del» на стыке убирает переход. Стыки у выделенного блока скрыты."),
                T("Photos take any length from 0.1 s and have no sound: IN/OUT and SPEED work, VOLUME does not.",
                        "Фото — любой длины от 0.1 с, звука нет: ВВОД/ВЫВОД и СКОРОСТЬ работают, ГРОМКОСТЬ — нет.")
        });

        guideSection(sb, T("TEXT", "ТЕКСТ"), new String[]{
                T("TEXT (T) + click the overlay track makes a 1 s block; double click it to type, Ctrl+S fixes the text.",
                        "ТЕКСТ (T) + клик по наложению — блок на 1 с; двойной клик — ввод, Ctrl+S фиксирует текст."),
                T("A selected text is edited on the preview: green dot — size, red dot — rotation (snaps to 0°), the middle — move.",
                        "Выделенный текст правится на превью: зелёная точка — размер, красная — поворот (прилипает к 0°), за середину — перенос."),
                T("Text stays inside the frame, cannot overlap another text and snaps to block edges, to the audio end and to other texts.",
                        "Текст остаётся в кадре, не налезает на другой текст и прилипает к краям блоков, к концу аудио и к другим текстам."),
                T("Opacity works for text too, and text blocks never move between tracks.",
                        "Прозрачность работает и для текста, а между дорожками текстовые блоки не переносятся."),
                T("Emoji in the text are drawn in colour (Twemoji): type or paste them and they show up in the input field, in the preview and in the export.",
                        "Эмодзи в тексте рисуются цветными (Twemoji): набери или вставь — они видны в окне ввода, в превью и в экспорте.")
        });

        guideSection(sb, T("OVERLAY MEDIA", "МЕДИА НА НАЛОЖЕНИИ"), new String[]{
                T("Green dot — size, red dot — rotation, the middle — move. Ctrl+F fits the whole frame (locked until Ctrl+Z; Ctrl+S leaves).",
                        "Зелёная точка — размер, красная — поворот, за середину — перенос. Ctrl+F растягивает на весь кадр (залочен до Ctrl+Z; Ctrl+S выходит)."),
                T("CROP cuts the photo/video itself: corners keep proportions, sides are free. Needs the playhead on the block and the last click on it.",
                        "ОБРЕЗКА режет само фото/видео: углы — с пропорциями, стороны — свободно. Нужны плейхед на блоке и последний клик по нему."),
                T("OPACITY is 0–100 % for photos, videos and text; badges on blocks show speed, IN/OUT, volume and full frame.",
                        "ПРОЗРАЧНОСТЬ 0–100 % для фото, видео и текста; пометки на блоках — скорость, ВВОД/ВЫВОД, громкость и весь кадр."),
                T("Nothing lives past the project end: once the video track gets shorter, overlay blocks beyond the end (or sticking out) are removed in the same step — Ctrl+Z brings them back.",
                        "За концом проекта ничего не живёт: если видеодорожка стала короче, блоки наложения за концом (или торчащие за него) удаляются в том же шаге — Ctrl+Z вернёт их."),
                T("Two live 720p videos at 30 fps are heavy: the preview may stutter on a weak machine, the export is unaffected.",
                        "Два живых видео 720p в 30 fps — тяжело: на слабой машине превью подтормаживает, на экспорт это не влияет.")
        });

        guideSection(sb, T("EFFECTS", "ЭФФЕКТЫ"), new String[]{
                acc(T("IN / OUT", "ВВОД / ВЫВОД")) + T(" — everywhere (inside: sound and video halves; on photos and text the sound sliders are greyed). ",
                        " — везде (внутри — звук и видео; на фото и тексте звуковые ползунки серые). ")
                        + acc(T("SPEED", "СКОРОСТЬ")) + T(" — video and audio only. ", " — только видео и аудио. ")
                        + acc(T("VOLUME", "ГРОМКОСТЬ")) + T(" / ", " / ") + acc(T("AUDIO OFF", "БЕЗ ЗВУКА"))
                        + T(" — where there is sound (U takes the hovered block, selection ignored; the button goes by selection). ",
                        " — где есть звук (U берёт блок прямо под курсором, выделение не важно; кнопка — по выделению). ")
                        + acc(T("CROP", "ОБРЕЗКА")) + T(" — everything but audio and text. ", " — всё, кроме аудио и текста. ")
                        + acc(T("OPACITY", "ПРОЗРАЧНОСТЬ")) + T(" — overlay only.", " — только наложение."),
                T("Blocks of 20+ min: IN/OUT splits off a 5 s piece instead of re-rendering the whole block.",
                        "Блоки 20+ мин: ВВОД/ВЫВОД отрезает 5-секундный кусок вместо перерендера всего блока."),
                T("Ctrl+S in an effect window = Apply; «Applying…» can be cancelled.",
                        "Ctrl+S в окне эффекта = Применить; «Применение…» можно отменить."),
                T("The bar on «Applying…» and «Pre-render…» is real — it fills from the actual work. Effects that touch only the sound (volume, audio fades) are applied without re-encoding the video, so they finish fast even on long blocks.",
                        "Полоска на «Применение…» и «Пре-рендер…» настоящая — заполняется по реальной работе. Эффекты, которые меняют только звук (громкость, звуковые фейды), применяются без перекодирования видео, поэтому быстрые даже на длинных блоках.")
        });

        guideSection(sb, T("AUDIO", "АУДИО"), new String[]{
                T("Audio goes only to the audio track (open it with «Audio track ▲»); U mutes a video block.",
                        "Аудио идёт только на аудио-дорожку (раскрой её «Аудио-дорожка ▲»); U выключает звук видео-блока."),
                T("One visible audio track holds two sets of blocks: №1 / №2 or keys 1 and 2. Set 1 glues blocks end to end, set 2 is free: blocks lie anywhere, gaps are fine, and they may lie on top of each other — overlapping blocks are mixed, voice over music stays voice over music.",
                        "Одна видимая аудиодорожка держит два набора блоков: №1 / №2 или клавиши 1 и 2. Набор 1 клеит блоки стык в стык, набор 2 — свободный: блоки лежат где угодно, промежутки разрешены, и их можно класть друг на друга — внахлёст звук суммируется, озвучка поверх музыки остаётся озвучкой поверх музыки."),
                T("Switching keeps playing and both sets sound at once. The open track is the one you see and it is saved with the project. Not switching while recording.",
                        "Переключение не тормозит плей, и оба набора звучат одновременно. Открытая дорожка — та, что видишь, и она сохраняется в проекте. Во время записи переключать нельзя."),
                T("Microphone recording: on set 1 the take lands at the end of the track, on set 2 it starts from the playhead, at any free spot before the end of the project.",
                        "Запись с микрофона: на наборе 1 дубль встаёт в конец дорожки, на наборе 2 — с плейхеда, на любое свободное место до конца проекта.")
        });

        guideSection(sb, T("TIMELINE", "ТАЙМЛАЙН"), new String[]{
                T("Click the ruler to jump, Ctrl + wheel zooms; the right tick is the end of the project.",
                        "Клик по линейке — перескок, Ctrl + колесо — зум; засечка справа — конец проекта."),
                T("Time marks inside a block thin out at a small zoom: on a long block the labels never overlap.",
                        "Метки времени внутри блока при мелком масштабе прореживаются: на длинном блоке подписи не наезжают друг на друга.")
        });

        guideSection(sb, T("PROJECT", "ПРОЕКТ"), new String[]{
                T("Ctrl+S saves, then the project autosaves every 10 s; closing the window saves it too. Undo lives next to the project and survives reopening.",
                        "Ctrl+S сохраняет, дальше автосейв каждые 10 с; закрытие окна тоже сохраняет. Undo живёт рядом с проектом и переживает переоткрытие."),
                T("One project per name: a taken name shows a red warning and OK goes off (case is ignored, spaces matter). An empty project can't be saved.",
                        "Один проект на имя: занятое имя — красная надпись и погасший OK (регистр не важен, пробелы важны). Пустой проект не сохраняется."),
                T("New project saves the current one first; in that window Ctrl+S — save and create, Ctrl+Z — create without saving, Esc — cancel.",
                        "Новый проект сначала сохраняет текущий; в его окне Ctrl+S — сохранить и создать, Ctrl+Z — создать без сохранения, Esc — отмена.")
        });

        guideSection(sb, T("SHORTCUTS", "ГОРЯЧИЕ КЛАВИШИ"), new String[]{
                key("Ctrl+N") + T(" — new project", " — новый проект"),
                key("Ctrl+O") + T(" — open", " — открыть"),
                key("Ctrl+S") + T(" — save (during microphone recording: stop, keep the take, save)",
                        " — сохранить (во время записи с микрофона: стоп, дубль в проект, сохранить)"),
                key("Ctrl+I") + T(" — import", " — импорт"),
                key("Ctrl+C / Ctrl+V") + T(" — copy one block and paste it: on the overlay and audio track 2 it lands where the mouse points (only if it fits), on the video track and audio track 1 it goes to the end of the track",
                        " — скопировать один блок и вставить: на наложении и аудио №2 — куда смотрит мышь (только если влезает), на видео и аудио №1 — в конец дорожки"),
                key("Ctrl+E") + T(" — export", " — экспорт"),
                key("Ctrl+F") + T(" — overlay block to full frame", " — блок наложения на весь кадр"),
                key("Ctrl+Shift+C") + T(" — cover from the preview", " — обложка из превью"),
                key("Ctrl+Shift+G") + T(" — the visible frame as JPG", " — видимый кадр в JPG"),
                key("Ctrl+Shift+P") + T(" — proxies on (built right away if missing)", " — прокси включить (недостающие сразу соберёт)"),
                key("Ctrl+Shift+O") + T(" — proxies off (originals through ffmpeg)", " — прокси выключить (исходники через ffmpeg)"),
                key("1 / 2") + T(" (or Ctrl+1 / Ctrl+2) — audio set 1 / 2", " (или Ctrl+1 / Ctrl+2) — аудио-набор 1 / 2"),
                key("3") + T(" — microphone recording on / off", " — запись с микрофона вкл / выкл"),
                key("Space") + T(" — play / pause; while recording the playhead keeps following the recording, Space only turns the preview frames and sound on or off",
                        " — плей / пауза; во время записи плейхед всегда идёт вместе с записью, Space только включает/выключает кадры и звук превью"),
                key("E") + T(" — Epic, ", " — ЭПИК, ") + key("T") + T(" — text, ", " — текст, ")
                        + key("C") + T(" — crop", " — обрезка"),
                key("S / O / V") + T(" — speed / opacity / volume, only with the effects panel open",
                        " — скорость / прозрачность / громкость, только при раскрытой панели эффектов"),
                key("Ctrl+Z / Ctrl+Y") + T(" — undo / redo (Ctrl+Z also cancels a drag)", " — отменить / вернуть (Ctrl+Z отменяет и перенос)"),
                key("Ctrl+A") + T(" — select all for deletion (Del or Ctrl+Y only)", " — выделить всё для удаления (только Del или Ctrl+Y)"),
                key("Ctrl+D") + T(" — drop every selection, ", " — снять все выделения, ")
                        + key("Esc") + T(" — drop the selection", " — снять выделение"),
                key("F11") + T(" — window mode, ", " — режим окна, ") + key("Esc") + T(" — leave it", " — выйти")
        });

        guideSection(sb, T("PREVIEW & PROXY", "ПРЕВЬЮ И ПРОКСИ"), new String[]{
                T("Preview is 720p. «Rendering preview…» — the frame is on its way; «No video at this position» — the playhead isn't on a video block.",
                        "Превью 720p. «Идёт рендер превью…» — кадр в пути; «На этой позиции нет видео» — плейхед не на видеоблоке."),
                T("Heavy scenes freeze on the last frame instead of going black, minimizing stops playback, and play waits until the project and its sound are loaded.",
                        "Тяжёлые сцены встают на последний кадр, а не в черноту; свернуть окно — стоп; плей ждёт загрузки проекта и звука."),
                T("The app never takes more than your physical cores − 2: two cores always stay free for the system.",
                        "Приложение не занимает больше (физические ядра − 2): два ядра всегда свободны для системы."),
                T("Proxy (↻ under «i») — light copies of the video blocks for the preview only; export always comes from the originals. Built automatically after a render.",
                        "Прокси (↻ под «i») — лёгкие копии видео-блоков только для превью; экспорт всегда из оригиналов. После рендера собираются сами."),
                T("Arrow colours: green — on and everything is built; orange — on, but the project has changed and the proxies are stale (Ctrl+Shift+P rebuilds); red — off; grey — no video blocks yet, so there is nothing to turn on.",
                        "Цвета стрелки: зелёная — включён и всё собрано; оранжевая — включён, но проект менялся и прокси устарели (Ctrl+Shift+P пересоберёт); красная — выключен; серая — видео-блоков ещё нет, включать нечего."),
                T("The switch state is saved with the project: opened later, it is the way you left it (an empty project always starts with it off).",
                        "Положение переключателя хранится в проекте: откроешь позже — будет как оставил (в пустом проекте он всегда выключен)."),
                T("Ctrl+Shift+P / Ctrl+Shift+O switch it on and off even in the middle of playback — the preview switches right away (a frame may blink).",
                        "Ctrl+Shift+P / Ctrl+Shift+O включают и выключают его даже посреди плея — превью переключается сразу (кадр может моргнуть).")
        });

        guideSection(sb, T("EXPORT", "ЭКСПОРТ"), new String[]{
                T("Format, codec, FPS, resolution, quality and bitrate go into the file; «Original» keeps the source values.",
                        "Формат, кодек, FPS, разрешение, качество и битрейт идут в файл; «Оригинал» берёт значения исходника."),
                T("Two stages: «Part 1: 3/26» renders block by block, «Part 2: 45%» is the final pass with overlays and sound. Unchanged blocks come from the cache.",
                        "Два этапа: «Часть 1: 3/26» — блоки по очереди, «Часть 2: 45%» — финальный проход с наложениями и звуком. Неизменённые блоки берутся из кэша."),
                T("A block that renders longer than 20 seconds shows its own percentage («Part 1: 3/26 — 47%»); the next block starts counting from scratch.",
                        "Блок, который рендерится дольше 20 секунд, показывает свой процент («Часть 1: 3/26 — 47%»); на следующем блоке счёт начинается заново."),
                T("Audio longer than video — black padding, the sound is never cut. You can keep working while it renders.",
                        "Аудио длиннее видео — чёрные кадры, звук не режется. Пока идёт рендер, можно работать."),
                T("After a successful render «Render» goes off — reopen the window for another one. Files are video 1, video 2…; «Open folder» selects the last one.",
                        "После успешного рендера «Render» гаснет — открой окно заново. Файлы — video 1, video 2…; «Открыть папку» выделяет последний."),
                T("Cover: Ctrl+Shift+C takes the frame, or pick a photo in this window.",
                        "Обложка: Ctrl+Shift+C берёт кадр либо выбери фото в этом окне.")
        });

        guideSection(sb, T("MICROPHONE", "МИКРОФОН"), new String[]{
                T("«Mic» (left click) or key 3 starts and stops recording; right click picks the device (USB mics too). Nothing is processed while recording.",
                        "«Микрофон» (левый клик) или клавиша 3 включают и выключают запись; правый клик — выбор устройства (USB тоже). При записи ничего не обрабатывается."),
                T("A green phantom grows from the start and stops by itself at the next block or the project end.",
                        "Зелёный фантом растёт от старта и сам встаёт об блок или об конец проекта."),
                T("Stop, Ctrl+S or key 3 keeps the take as an audio block; Esc or Ctrl+Z cancels — the playhead stays where the take broke off.",
                        "Стоп, Ctrl+S или клавиша 3 оставляют дубль аудио-блоком; Esc или Ctrl+Z отменяют — палочка остаётся там, где оборвалась запись.")
        });

        // выбор устройства записи — живыми кнопками прямо в тексте гайда
        sb.append("<p style='margin-top:10px; margin-bottom:2px;'>")
                .append("<font color='").append(G_HEAD).append("' size='3'><b>")
                .append(T("Recording device", "Устройство записи")).append("</b></font></p>");
        sb.append("<!--MICDEV-->");

        guideSection(sb, T("BUG REPORT", "РЕПОРТ БАГОВ"), new String[]{
                T("Found a bug? Press the «Report a bug» button below or write to "
                                + "<a href='mailto:zimcutdev@gmail.com?subject=ZimCut%20bug'>zimcutdev@gmail.com</a>.",
                        "Нашёл баг? Нажми кнопку «Сообщить о баге» ниже или напиши на "
                                + "<a href='mailto:zimcutdev@gmail.com?subject=ZimCut%20bug'>zimcutdev@gmail.com</a>.")
        });

        guideSection(sb, T("LICENSE — MIT", "ЛИЦЕНЗИЯ — MIT"), new String[]{
                T("ZimCut © 2026 ZimSoft — free software under the MIT License: use, change and share it freely.",
                        "ZimCut © 2026 ZimSoft — свободное ПО по лицензии MIT: пользуйся, меняй и раздавай свободно.")
        });

        sb.append("</body></html>");
        return sb.toString();
    }

    private String key(String s) {
        return "<font color='" + G_KEY + "'><b>" + s + "</b></font>";
    }

    private String acc(String s) {
        return "<font color='" + G_ACC + "'><b>" + s + "</b></font>";
    }

    // «Сообщить о баге»: открываем почтовик с нашим адресом — текст письма пишет уже сам
    private void openBugMail() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop d = Desktop.getDesktop();
                if (d.isSupported(Desktop.Action.MAIL)) {
                    d.mail(new URI("mailto:" + BUG_MAIL + "?subject=ZimCut%20bug"));
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        // почтовик не настроен — адрес в буфер, чтобы отправить вручную
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(BUG_MAIL), null);
        } catch (Exception ignored) {
        }
        showNote(T("Bug report", "Репорт бага"),
                T("No mail app found.\nThe address is copied to the clipboard:\n" + BUG_MAIL,
                        "Почтовая программа не найдена.\nАдрес скопирован в буфер:\n" + BUG_MAIL));
    }


    private static final String MIC_MARK = "<!--MICDEV-->";

    private String htmlOpen() {
        return "<html><body style='font-family:Segoe UI,Microsoft YaHei UI,Microsoft YaHei,SimSun; "
                + "font-size:11px; color:" + G_TEXT + ";'>";
    }

    private JEditorPane htmlPane(String html) {
        JEditorPane a = new JEditorPane("text/html", html);
        a.setEditable(false);
        a.setOpaque(false);
        a.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        a.setForeground(TEXT);
        return a;
    }

    // высота HTML-куска под текущую ширину — чтобы он лёг в общий столбец как обычный текст
    private void fitGuidePart(JEditorPane a, int width) {
        if (a == null || width <= 0) return;
        a.setSize(new Dimension(width, Short.MAX_VALUE));
        int h = a.getPreferredSize().height;
        a.setPreferredSize(new Dimension(width, h));
        a.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
        a.setMinimumSize(new Dimension(0, h));
        a.revalidate();
    }

    private void fitGuideParts() {
        if (guideIdea == null || guideTop == null) return;
        Insets in = guideIdea.getInsets();
        int w = guideIdea.getWidth() - in.left - in.right;
        if (w < 100) w = 446;
        fitGuidePart(guideTop, w);
        fitGuidePart(guideBottom, w);
        guideIdea.revalidate();
        guideIdea.repaint();
    }

    // гайд разбит на два HTML-куска: устройства записи — живыми кнопками между ними
    private void rebuildGuideText() {
        guideCache = guideHtml();
        int k = guideCache.indexOf(MIC_MARK);
        String topHtml = k < 0 ? guideCache : guideCache.substring(0, k) + "</body></html>";
        String botHtml = k < 0 ? null : htmlOpen() + guideCache.substring(k + MIC_MARK.length());
        if (guideTop == null) {
            guideTop = htmlPane(topHtml);
        } else {
            guideTop.setText(topHtml);
        }
        if (botHtml != null) {
            if (guideBottom == null) guideBottom = htmlPane(botHtml);
            else guideBottom.setText(botHtml);
        }
    }

    private JPanel buildGuideMicButtons() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(2, 0, 10, 0));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadMicDevice();
        List<javax.sound.sampled.Mixer.Info> list = micMixers();
        if (list.isEmpty()) {
            JLabel l = label(T("No recording devices found", "Устройств записи не найдено"),
                    new Color(0xE0, 0x6C, 0x6C), 12, false);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.add(l);
            return box;
        }
        for (int i = 0; i < list.size(); i++) {
            final int idx = i;
            boolean sel = micMixer != null && micMixer.getName().equals(list.get(i).getName());
            JButton b = new FlatButton((sel ? "● " : "○ ") + list.get(i).getName(),
                    sel ? GREEN_DARK : new Color(0x2A, 0x2D, 0x32), LINE,
                    sel ? Color.WHITE : new Color(0xD5, 0xD8, 0xDD));
            b.setFont(fontFor(b.getText(), 12, Font.PLAIN));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setMargin(new Insets(0, 8, 0, 8));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension d = new Dimension(10, 24);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
            b.addActionListener(e -> selectMicDevice(idx));
            box.add(b);
            box.add(Box.createVerticalStrut(3));
        }
        return box;
    }

    private void layoutGuideStack() {
        if (guideIdea == null || guideMicBox == null) return;
        guideIdea.removeAll();
        if (guideTop != null) guideIdea.add(guideTop);
        guideIdea.add(guideMicBox);
        if (guideBottom != null) guideIdea.add(guideBottom);
        fitGuideParts();
        guideIdea.revalidate();
        guideIdea.repaint();
    }

    private void showInfo() {
        if (infoDialog == null || !infoDialog.isDisplayable()) {
            infoDialog = new JDialog(this, T("ZimCut — guide", "ZimCut — гайд"), false);
            attachFlash(infoDialog);
            infoDialog.setResizable(false);

            JPanel p = new JPanel(new BorderLayout(0, 10));
            p.setBackground(PANEL);
            p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            Color gbg = new Color(0x2B, 0x2D, 0x32);
            guideIdea = new JPanel();
            guideIdea.setLayout(new BoxLayout(guideIdea, BoxLayout.Y_AXIS));
            guideIdea.setBackground(gbg);
            guideIdea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

            rebuildGuideText();
            guideMicBox = buildGuideMicButtons();
            layoutGuideStack();

            JScrollPane sp = new JScrollPane(guideIdea);
            sp.setBorder(BorderFactory.createLineBorder(LINE, 1));
            sp.setPreferredSize(new Dimension(470, 380));
            sp.getViewport().setBackground(gbg);
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            guideScroll = sp;

            // mailto в гайде открывает почту с готовым адресом
            if (guideTop != null) {
                guideTop.addHyperlinkListener(ev -> {
                    if (ev.getEventType() != HyperlinkEvent.EventType.ACTIVATED) return;
                    if (ev.getURL() != null && "mailto".equalsIgnoreCase(ev.getURL().getProtocol())) openBugMail();
                });
            }

            guideIdea.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent ce) {
                    fitGuideParts();
                }
            });
            SwingUtilities.invokeLater(this::fitGuideParts);

            JButton lang = flat(T("Change language", "Сменить язык"), GRAY_BTN, TEXT, 160, 26);
            lang.addActionListener(e -> toggleLanguage());

            JButton bug = flat(T("Report a bug", "Сообщить о баге"), GRAY_BTN, TEXT, 150, 26);
            bug.setToolTipText(BUG_MAIL);
            bug.addActionListener(e -> openBugMail());

            JButton ok = flat("OK", BLUE, Color.BLACK, 90, 26);
            ok.addActionListener(e -> infoDialog.dispose());

            // кнопки — внизу: слева язык и баг, справа OK
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            left.setOpaque(false);
            left.add(lang);
            left.add(bug);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            right.setOpaque(false);
            right.add(ok);

            JPanel bottom = new JPanel(new BorderLayout(8, 0));
            bottom.setOpaque(false);
            bottom.add(left, BorderLayout.WEST);
            bottom.add(right, BorderLayout.EAST);

            p.add(sp, BorderLayout.CENTER);
            p.add(bottom, BorderLayout.SOUTH);

            infoDialog.setContentPane(p);
            infoDialog.pack();
        } else {
            // пересобираем: список устройств записи мог измениться
            int pos = guideScroll.getVerticalScrollBar().getValue();
            rebuildGuideText();
            guideMicBox = buildGuideMicButtons();
            layoutGuideStack();
            infoDialog.pack();
            SwingUtilities.invokeLater(() -> {
                fitGuideParts();
                guideScroll.getVerticalScrollBar().setValue(pos);
            });
        }
        placeDialog(infoDialog, 40);
        blockFor(infoDialog);
        infoDialog.setVisible(true);
    }
    private void installKeys() {
        bind(KeyEvent.VK_F11, this::cycleWindow);
        bind(KeyEvent.VK_ESCAPE, () -> {
            // запись с микрофона: Esc = отмена (стоп без блока)
            if (micRecording) {
                stopMicRecording(false);
                return;
            }
            if (micDialog != null && micDialog.isShowing()) {
                micDialog.dispose();
                return;
            }
            // окно экспорта: Esc закрывает только когда рендер НЕ идёт
            if (exportDialog != null && exportDialog.isShowing()) {
                if (rendering) return;
                resetExportDialogState();
                exportDialog.setVisible(false);
                setUiBlocked(false);
                return;
            }
            if (infoDialog != null && infoDialog.isShowing()) {
                infoDialog.dispose();
                return;
            }
            if (textDialog != null && textDialog.isShowing()) {
                textDialog.dispose();
                return;
            }
            if (inOutDialog != null && inOutDialog.isShowing()) {
                inOutDialog.dispose();
                return;
            }
            if (speedDialog != null && speedDialog.isShowing()) {
                speedDialog.dispose();
                return;
            }
            if (volumeDialog != null && volumeDialog.isShowing()) {
                volumeDialog.dispose();
                return;
            }
            if (nameDialog != null && nameDialog.isShowing()) {
                nameDialog.dispose();
                return;
            }
            if (rendering) return;
            if (textAddMode) {
                cancelTextMode();
                return;
            }
            if (cropMode) {
                // сначала снимаем фуллскрин от Ctrl+F, только потом выходим из обрезки
                if (cancelFullscreenInCrop()) return;
                cancelCropMode();
                return;
            }
            if (cancelActiveDrag()) return;
            if (winStage == 0 && clearSelection()) return;
            while (winStage != 0) cycleWindow();
        });
        bind(KeyEvent.VK_X, this::cut);
        bind(KeyEvent.VK_Q, this::cutLeft);
        bind(KeyEvent.VK_R, this::cutRight);
        bind(KeyEvent.VK_DELETE, this::deleteClip);
        // обычный Y удаляет только когда ничего не выделено; при выделении — Del или Ctrl+Y
        bind(KeyEvent.VK_Y, () -> {
            boolean anySel = !selection.isEmpty()
                    || (overlayStrip != null && overlayStrip.selected() != null);
            if (!ctrlAMode() && !anySel) deleteClip();
        });
        bind(KeyEvent.VK_SPACE, this::togglePlay);
        bindRepeatable(KeyEvent.VK_LEFT, () -> panStep(-1, 0.005));
        bindRepeatable(KeyEvent.VK_RIGHT, () -> panStep(1, 0.005));
        bind(KeyEvent.VK_U, this::toggleAudioOffByHover);
        bind(KeyEvent.VK_E, this::applyEpic);
        bind(KeyEvent.VK_T, this::startTextMode);
        bind(KeyEvent.VK_C, this::startCropMode);
        bind(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK, this::selectAllBlocks);
        bind(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK, this::clearAllSelections);
        bind(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, () -> {
            // во время записи Ctrl+Z = отмена записи (стоп + удаление)
            if (micRecording) {
                stopMicRecording(false);
                return;
            }
            // в обрезке Ctrl+Z снимает фуллскрин от Ctrl+F — всегда, независимо от истории
            if (cancelFullscreenInCrop()) return;
            // во время переноса/обрезки Ctrl+Z работает как Esc — отмена действия
            if (cancelActiveDrag()) return;
            undo();
        });
        bind(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK, () -> {
            if (cancelActiveDrag()) return;   // во время переноса — отмена, как Esc
            boolean anySel = !selection.isEmpty()
                    || (overlayStrip != null && overlayStrip.selected() != null);
            if (ctrlAMode() || anySel) deleteClip();   // удаление выделенного
            else redo();
        });
        bind(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK, () -> {
            dbgSave("Ctrl+S");
            // идёт запись микрофона — Ctrl+S останавливает и сохраняет дубль (как клавиша 3)
            if (micRecording) {
                stopMicRecording(true);
                saveQuiet();
                return;
            }
            // фулскрин-режим — выход, как по клику в пустое поле
            if (fullscreenLock != null) {
                fullscreenLock = null;
                if (overlayStrip != null) overlayStrip.clearSelection();
                saveQuiet();
                if (previewArea != null) previewArea.repaint();
                return;
            }
            // в режиме обрезки — применить (не отмена!), сохранить и выйти
            if (cropMode) {
                commitCrop();
                saveQuiet();
                return;
            }
            // при работе с текстом — зафиксировать и снять выделение, без галочки
            if (overlayStrip != null && overlayStrip.selected() != null) {
                overlayStrip.clearSelection();
                saveQuiet();
                return;
            }
            saveProject();
        });
        bind(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK, this::loadProject);
        // эффекты с клавиатуры — работают всегда, даже если панель «ЭФФЕКТЫ» скрыта
        bind(KeyEvent.VK_S, this::showSpeed);
        bind(KeyEvent.VK_O, this::showOpacity);
        bind(KeyEvent.VK_V, this::showVolume);
        bind(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK, this::copySelectedBlock);
        bind(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK, this::pasteCopiedBlock);
        bind(KeyEvent.VK_1, () -> switchAudioBank(1));         // 1 — аудиодорожка 1
        bind(KeyEvent.VK_2, () -> switchAudioBank(2));         // 2 — аудиодорожка 2
        bind(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK, () -> switchAudioBank(1));   // Ctrl+1 — тоже
        bind(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK, () -> switchAudioBank(2));   // Ctrl+2 — тоже
        bind(KeyEvent.VK_3, this::toggleMic);   // 3 — запись с микрофона вкл / выкл
        bind(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK, this::newProject);
        bind(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK, this::importFile);
        bind(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK, this::applyOverlayFullscreen);
        bind(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK, this::showExport);
        bind(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                this::grabCoverFromPreview);
        bind(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                this::savePreviewImage);
        bind(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                () -> setProxyPlayback(false));   // Ctrl+Shift+O — выключить прокси-плей
        bind(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                () -> setProxyPlayback(true));    // Ctrl+Shift+P — включить (нет прокси — сразу соберёт)

        // TEMP DEBUG: показать окно сбоя рендера с пустым логом (Ctrl+Alt+E)
        bind(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK | InputEvent.ALT_DOWN_MASK,
                () -> showRenderError(""));
    }

    private void bind(int keyCode, Runnable action) {
        bind(keyCode, 0, action);
    }

    // антиповтор по времени: раньше клавиша жила в heldKeys до KEY_RELEASED,
    // и если отпускание терялось (фокус ушёл в окно) — хоткей замолкал НАВСЕГДА
    private final Map<Integer, Long> lastKeyTime = new HashMap<>();

    private void installKeyRepeatGuard() {
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent e) {
                lastKeyTime.clear();
            }

            @Override
            public void windowLostFocus(WindowEvent e) {
                cancelAllDrags();
            }
        });
    }

    private boolean cancelActiveDrag() {
        boolean any = false;
        if (videoStrip != null && videoStrip.isBusy()) {
            videoStrip.cancelDrag();
            any = true;
        }
        if (audioStrip != null && audioStrip.isBusy()) {
            audioStrip.cancelDrag();
            any = true;
        }
        if (overlayStrip != null && overlayStrip.isBusy()) {
            overlayStrip.cancelDrag();
            any = true;
        }
        return any;
    }

    private void cancelAllDrags() {
        try {
            if (videoStrip != null) videoStrip.cancelDrag();
            if (audioStrip != null) audioStrip.cancelDrag();
            if (overlayStrip != null) overlayStrip.cancelDrag();
            if (marquee != null && marquee.isActive()) marquee.finish();
        } catch (Exception ignored) {
        }
    }

    private void bind(int keyCode, int modifiers, Runnable action) {
        String key = "k" + keyCode + "_" + modifiers;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, modifiers), key);
        getRootPane().getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (rendering) return;   // во время рендера никакие клавиши не работают (и Esc тоже)
                if (UI_LOCKED) return;   // пока проект грузится — клавиши тоже молчат
                // Ctrl+S сохраняет ВСЕГДА — даже если сверху висит окно экспорта
                final boolean forceSave = keyCode == KeyEvent.VK_S
                        && modifiers == InputEvent.CTRL_DOWN_MASK;
                // пока открыто любое окно — хоткеи проекта не пробиваются сквозь него
                if (anyDialogShowing() && keyCode != KeyEvent.VK_ESCAPE && !forceSave) return;
                // антиповтор: 220 мс на клавишу, залипнуть навсегда уже нечему
                long now = System.currentTimeMillis();
                Long last = lastKeyTime.get(keyCode);
                if (last != null && now - last < 220) return;
                lastKeyTime.put(keyCode, now);
                action.run();
            }
        });
    }

    private void panStep(double dir, double frac) {
        double total = timelineTotal();
        if (total <= 0) return;
        double cur = playing ? playTime : activePlayhead();
        double t = Math.max(0, Math.min(total, cur + dir * total * frac));
        if (Math.abs(t - cur) < 1e-6) return;
        if (playing) {
            // прокрутка колесом во время плея — seek, а не остановка
            t = Math.min(t, Math.max(0, total - 0.001));
            playTime = t;
            lastTickNanos = System.nanoTime();
            seekAudio(t);
            if (stream != null) stream.stop();
            applyPlayTime(t);
            if (videoStrip != null) videoStrip.repaint();
            if (audioStrip != null) audioStrip.repaint();
            return;
        }
        setBothPlayheads(t);
    }

    private void bindRepeatable(int keyCode, Runnable action) {
        String key = "r" + keyCode;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, 0), key);
        getRootPane().getActionMap().put(key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void cycleWindow() {
        boolean wasPlaying = playTimer != null && playTimer.isRunning();
        if (wasPlaying) {
            playTimer.stop();
            stopAudio();
        }

        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        Rectangle screen = gd.getDefaultConfiguration().getBounds();

        if (winStage == 0) {
            savedBounds = getBounds();
            dispose();
            setUndecorated(false);
            setAlwaysOnTop(false);
            setExtendedState(MAXIMIZED_BOTH);
            setVisible(true);
            winStage = 1;
        } else if (winStage == 1) {
            dispose();
            setExtendedState(NORMAL);
            setUndecorated(true);
            setAlwaysOnTop(true);
            setBounds(screen);
            setVisible(true);
            winStage = 2;
        } else {
            dispose();
            setUndecorated(false);
            setAlwaysOnTop(false);
            setExtendedState(NORMAL);
            setBounds(savedBounds);
            setVisible(true);
            winStage = 0;
        }

        validate();
        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }

        if (wasPlaying) {
            lastTickNanos = System.nanoTime();
            playTimer.start();
            syncAudio(playTime);
        }
    }

    private void openFolder() {
        try {
            File dir = new File(DIR_RENDERS);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            Desktop.getDesktop().open(dir);
        } catch (Exception ex) {
            showNote(T("Open folder", "Открыть папку"),
                    T("Could not open folder:", "Не удалось открыть папку:") + "\n" + DIR_RENDERS, RED);
        }
    }

    // кнопка «Открыть папку» в окне экспорта: есть всегда
    private void openExportFolder() {
        try {
            File target = lastRenderFile;
            if (target != null && target.isFile()) {
                // открыть папку и сразу выделить последний отрендеренный файл
                Runtime.getRuntime().exec("explorer.exe /select,\"" + target.getAbsolutePath() + "\"");
                return;
            }
            File dir = new File(DIR_RENDERS);
            if (!dir.exists()) dir.mkdirs();
            Desktop.getDesktop().open(dir);
        } catch (Exception ignored) {
        }
    }

    private JDialog nameDialog;   // окно имени проекта — пока открыто, хоткеи проекта молчат

    private boolean anyWindowShowing() {
        for (java.awt.Window w : java.awt.Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) return true;
        }
        return false;
    }

    private boolean anyDialogShowing() {
        return (nameDialog != null && nameDialog.isShowing())
                || (exportDialog != null && exportDialog.isShowing())
                || (infoDialog != null && infoDialog.isShowing())
                || (textDialog != null && textDialog.isShowing())
                || (inOutDialog != null && inOutDialog.isShowing())
                || (speedDialog != null && speedDialog.isShowing())
                || (volumeDialog != null && volumeDialog.isShowing());
    }

    private void askProjectName(String initial, java.util.function.Consumer<String> cb) {
        // эти окна возвращают результат — они должны быть модальными, иначе метод вернёт null сразу
        JDialog d = new JDialog(this, T("Save project", "Сохранить проект"), false);
        nameDialog = d;
        d.setResizable(false);
        d.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (nameDialog == d) nameDialog = null;
            }
        });

        JPanel p = dialogContent();

        JLabel cap = label(T("Project name", "Имя проекта"), TEXT, 12, false);
        cap.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field = new JTextField(initial == null ? "project" : initial);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(0x2E, 0x31, 0x37));
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setSelectionColor(new Color(0x4E, 0x6E, 0x8E));
        field.setSelectedTextColor(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        field.setPreferredSize(new Dimension(260, 30));
        field.setMaximumSize(new Dimension(260, 30));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.selectAll();

        final String[] result = {null};

        // под строкой ввода — красная ошибка, если такое имя уже занято
        final JLabel err = label(" ", RED, 11, false);
        err.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton ok = flat("OK", GREEN, Color.BLACK, 110, 26);
        JButton cancel = flat(T("Cancel", "Отмена"), GRAY_BTN, TEXT, 110, 26);

        // Ctrl+A в окне имени = выделить всё (без системного «дзыня»)
        JRootPane nrp = d.getRootPane();
        nrp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK), "selectAllName");
        nrp.getActionMap().put("selectAllName", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                field.requestFocusInWindow();
                field.selectAll();
            }
        });

        Runnable validate = () -> {
            String v = field.getText() == null ? "" : field.getText();
            boolean bad = !normProjectName(v).isEmpty() && projectNameExists(v);
            err.setText(bad ? T("This name already exists", "Такое название уже существует") : " ");
            ok.setEnabled(!bad);
        };
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                validate.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                validate.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                validate.run();
            }
        });

        ok.addActionListener(e -> {
            if (!ok.isEnabled()) return;
            String v = field.getText();
            d.dispose();
            if (cb != null) cb.accept(v);
        });
        cancel.addActionListener(e -> d.dispose());
        field.addActionListener(e -> {
            if (!ok.isEnabled()) return;
            String v = field.getText();
            d.dispose();
            if (cb != null) cb.accept(v);
        });

        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setOpaque(false);
        row.add(ok);
        row.add(cancel);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(cap);
        p.add(Box.createVerticalStrut(10));
        p.add(field);
        p.add(Box.createVerticalStrut(4));
        p.add(err);
        p.add(Box.createVerticalStrut(10));
        p.add(row);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        SwingUtilities.invokeLater(field::requestFocusInWindow);
        validate.run();
        blockFor(d);
        d.setVisible(true);
    }

    // имя проекта без учёта регистра, но пробелы значимы: «My Project» ≠ «MyProject»
    private static String normProjectName(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase(Locale.ROOT);
    }

    private boolean projectNameExists(String name) {
        String norm = normProjectName(name);
        if (norm.isEmpty()) return false;
        File dir = new File(DIR_PROJECTS);
        File[] fs = dir.listFiles();
        if (fs == null) return false;
        for (File f : fs) {
            if (!f.isFile()) continue;
            String n = f.getName();
            if (!n.toLowerCase(Locale.ROOT).endsWith(".zim")) continue;
            String base = n.substring(0, n.length() - 4);
            if (normProjectName(base).equals(norm)) return true;
        }
        return false;
    }

    // диагностика сохранения — пишем в %APPDATA%\ZimCut\Config\debug.log
    private void dbgSave(String msg) {
        try {
            File dir = new File(DIR_CONFIG);
            dir.mkdirs();
            File f = new File(dir, "debug.log");
            if (f.length() > 300000) f.delete();
            String line = new java.text.SimpleDateFormat("dd.MM HH:mm:ss").format(new java.util.Date())
                    + "  " + msg
                    + "  | rendering=" + rendering
                    + " uiLocked=" + UI_LOCKED
                    + " dlg=" + anyDialogShowing()
                    + " exp=" + exportShowing
                    + " crop=" + cropMode
                    + " mic=" + micRecording
                    + " full=" + (fullscreenLock != null)
                    + " ovSel=" + (overlayStrip != null && overlayStrip.selected() != null)
                    + " empty=" + projectEmpty()
                    + " prj=" + (currentProjectFile == null ? "-" : currentProjectFile.getName())
                    + "\n";
            Files.writeString(f.toPath(), line, StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }

    private void saveProject() {
        saveProject(null);
    }

    // тихое сохранение: пишем только если у проекта уже есть файл —
    // никаких окон «сохранить как новый» при применении эффекта по Ctrl+S
    private void saveQuiet() {
        if (currentProjectFile != null) writeProject(currentProjectFile, false);
    }

    private void saveProject(final Runnable after) {
        dbgSave("saveProject");
        // пустой проект без имени сохранять нечего; с именем — сохраняем как есть
        if (projectEmpty() && currentProjectFile == null) return;   // пустой проект — сохранять нечего

        if (currentProjectFile != null) {
            writeProject(currentProjectFile, true);
            if (after != null) after.run();
            return;
        }

        dbgSave("askProjectName");
        askProjectName("project", name -> {
            if (name == null) return;

            String n = name.trim();
            if (n.isEmpty()) n = "project";
            n = n.replaceAll("[\\\\/:*?\"<>|]", "_");

            // one instance per project: an existing name is blocked
            if (projectNameExists(n)) {
                dbgSave("name exists: " + n);
                return;
            }

            File dir = new File(DIR_PROJECTS);
            dir.mkdirs();
            currentProjectFile = new File(dir, n + ".zim");
            acquireProjectLock(currentProjectFile);   // новый проект тоже занимаем за собой

            dbgSave("write new project: " + currentProjectFile.getAbsolutePath());
            writeProject(currentProjectFile, true);
            if (after != null) after.run();
        });
    }

    // наше окно вместо стандартного: 0 = отмена, 1 = сохранить и создать, 2 = создать без сохранения
    private void askNewProject(java.util.function.Consumer<Integer> cb) {
        final int[] res = {0};
        // окно возвращает выбор — только модальное, иначе вернёт 0 сразу
        JDialog d = new JDialog(this, T("New project", "Новый проект"), false);
        d.setResizable(false);

        JPanel p = dialogContent();

        JLabel t = label(T("The project is not saved. What do we do?",
                "Проект не сохранён. Что делаем?"), TEXT, 12, false);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(14));

        JButton saveNew = flat(T("Save and create", "Сохранить и создать"), GREEN, Color.BLACK, 190, 26);
        saveNew.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveNew.addActionListener(e -> {
            res[0] = 1;
            d.dispose();
            if (cb != null) cb.accept(1);
        });

        JButton create = flat(T("Create without saving", "Создать без сохранения"), GRAY_BTN, TEXT, 190, 26);
        create.setAlignmentX(Component.CENTER_ALIGNMENT);
        create.addActionListener(e -> {
            res[0] = 2;
            d.dispose();
            if (cb != null) cb.accept(2);
        });

        JButton cancel = flat(T("Cancel", "Отмена"), GRAY_BTN, TEXT, 190, 26);
        cancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancel.addActionListener(e -> {
            res[0] = 0;
            d.dispose();
            if (cb != null) cb.accept(0);
        });

        p.add(saveNew);
        p.add(Box.createVerticalStrut(6));
        p.add(create);
        p.add(Box.createVerticalStrut(6));
        p.add(cancel);

        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);

        // Ctrl+S в этом окне = «Сохранить и создать»
        JRootPane rp = d.getRootPane();
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "saveNewPrj");
        rp.getActionMap().put("saveNewPrj", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                res[0] = 1;
                d.dispose();
                if (cb != null) cb.accept(1);
            }
        });

        // Ctrl+Z в этом окне = «Создать без сохранения»
        rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "createNoSave");
        rp.getActionMap().put("createNoSave", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                res[0] = 2;
                d.dispose();
                if (cb != null) cb.accept(2);
            }
        });

        d.setVisible(true);
    }

    private void newProject() {
        if (rendering) return;
        // сначала — формат: горизонтальный 16:9 или вертикальный 9:16 (у вертикального — обрезка или заливка)
        askProjectFormat(fmt -> {
            if (fmt == null) return;
            startNewProject(fmt[0] != 0, fmt[1] != 0);
        });
    }

    // после выбора формата: сохранить/спросить и создать
    private void startNewProject(boolean vertical, boolean crop) {
        if (!projectOpen || (projectEmpty() && currentProjectFile == null)) {
            doNewProject(vertical, crop);
            return;
        }
        // current project has a file: save it + safety copy, then start fresh
        if (currentProjectFile != null && currentProjectFile.exists()) {
            writeProject(currentProjectFile, false);
            backupProjectFile(currentProjectFile);
            doNewProject(vertical, crop);
            return;
        }
        // unsaved project: ask in our own window (Esc = cancel, Ctrl+S = save, Ctrl+Z = no save)
        askNewProject(r -> {
            if (r == null || r == 0) return;
            if (r == 1) saveProject(() -> doNewProject(vertical, crop));
            else doNewProject(vertical, crop);
        });
    }

    // окно выбора формата нового проекта: два шага — формат, потом режим вертикального
    private void askProjectFormat(final java.util.function.Consumer<int[]> cb) {
        final JDialog d = new JDialog(this, T("New project", "Новый проект"), false);
        d.setResizable(false);
        final JPanel content = dialogContent();

        final CardLayout cl = new CardLayout();
        final JPanel pages = new JPanel(cl);
        pages.setOpaque(false);
        pages.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ---------- шаг 1: формат ----------
        JPanel pFmt = new JPanel();
        pFmt.setLayout(new BoxLayout(pFmt, BoxLayout.Y_AXIS));
        pFmt.setOpaque(false);

        JLabel t1 = label(T("Project format", "Формат проекта"), TEXT, 14, true);
        t1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h1 = label(T("Choose how the finished video will look",
                "Выбери, как будет выглядеть готовое видео"), MUTED, 11, false);
        h1.setAlignmentX(Component.CENTER_ALIGNMENT);
        pFmt.add(t1);
        pFmt.add(Box.createVerticalStrut(4));
        pFmt.add(h1);
        pFmt.add(Box.createVerticalStrut(14));

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 0));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton horiz = modeButton(T("Horizontal 16:9", "Горизонтальный 16:9"), null, ICON_H, 200, 132, 92);
        horiz.addActionListener(e -> {
            d.dispose();
            if (cb != null) cb.accept(new int[]{0, 0});
        });
        JButton vert = modeButton(T("Vertical 9:16", "Вертикальный 9:16"), null, ICON_V, 200, 132, 92);
        vert.addActionListener(e -> cl.show(pages, "mode"));

        cards.add(horiz);
        cards.add(vert);
        pFmt.add(cards);
        pFmt.add(Box.createVerticalStrut(10));

        // ---------- шаг 2: режим вертикального ----------
        JPanel pMode = new JPanel();
        pMode.setLayout(new BoxLayout(pMode, BoxLayout.Y_AXIS));
        pMode.setOpaque(false);

        JLabel t2 = label(T("Vertical 9:16", "Вертикальный 9:16"), TEXT, 14, true);
        t2.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel h2 = label(T("How should the video fit the vertical frame?",
                "Как вписать видео в вертикальный кадр?"), MUTED, 11, false);
        h2.setAlignmentX(Component.CENTER_ALIGNMENT);
        pMode.add(t2);
        pMode.add(Box.createVerticalStrut(4));
        pMode.add(h2);
        pMode.add(Box.createVerticalStrut(14));

        JPanel modeCards = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 0));
        modeCards.setOpaque(false);
        modeCards.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton crop = modeButton(T("Crop", "Обрезка"),
                T("The video is cropped to 9:16 in the centre and fills the whole screen",
                        "Видео обрежется по центру под 9:16 и займёт весь экран"), ICON_CROP, 238, 178, 84);
        crop.addActionListener(e -> {
            d.dispose();
            if (cb != null) cb.accept(new int[]{1, 1});
        });
        JButton fill = modeButton(T("Fill", "Заливка"),
                T("The video stays centred, the empty space gets a blurred copy of the frame",
                        "Видео встанет по центру, пустое место заполнится размытым фоном из кадра"), ICON_FILL, 238, 178, 84);
        fill.addActionListener(e -> {
            d.dispose();
            if (cb != null) cb.accept(new int[]{1, 0});
        });
        modeCards.add(crop);
        modeCards.add(fill);
        pMode.add(modeCards);
        pMode.add(Box.createVerticalStrut(10));

        JButton back = flat(T("← Back", "← Назад"), GRAY_BTN, TEXT, 120, 24);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> cl.show(pages, "fmt"));
        pMode.add(back);

        pages.add(pFmt, "fmt");
        pages.add(pMode, "mode");
        content.add(pages);

        d.setContentPane(content);
        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    // кнопка выбора (формат/режим): своя иконка и светлая подпись прямо на тёмном фоне,
    // без рамок и плашек — только иконка и текст
    private JButton modeButton(String title, String hint, int kind, int w, int h, int iconSize) {
        String text = (hint == null || hint.isEmpty())
                ? title
                : "<html><div align='center'><b>" + escHtml(title)
                + "</b><br><font color='#9AA0AA' size='2'>" + wrapHtml(hint, 27) + "</font></div></html>";
        JButton b = new JButton(text);
        final FormatIcon ic = new FormatIcon(kind, iconSize, iconSize);
        b.setIcon(ic);
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        b.setIconTextGap(8);
        b.setFocusPainted(false);
        b.setFocusable(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setOpaque(false);
        b.setForeground(TEXT);
        b.setFont(fontFor(title, 12, Font.BOLD));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        b.setPreferredSize(new Dimension(w, h));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                ic.setHot(true);
                b.setForeground(GREEN);
                b.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ic.setHot(false);
                b.setForeground(TEXT);
                b.repaint();
            }
        });
        return b;
    }

    // надпись-заглушка по центру кадра с переносом по словам:
    // в вертикальном кадре строка шире картинки и раньше обрезалась по краям
    private void drawHintCentered(Graphics2D g2, String text, int x, int y, int pw, int ph) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();
        int maxW = Math.max(40, pw - 20);
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            if (word.isEmpty()) continue;
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        int lh = fm.getHeight();
        int total = lines.size() * lh;
        int cy = y + (ph - total) / 2 + fm.getAscent();
        for (String line : lines) {
            g2.drawString(line, x + (pw - fm.stringWidth(line)) / 2, cy);
            cy += lh;
        }
    }

    private static String escHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // перенос длинной подписи по словам под ширину карточки (Swing HTML сам не переносит)
    private static String wrapHtml(String s, int maxChars) {
        if (s == null || s.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        int lineLen = 0;
        for (String w : s.split(" ")) {
            if (w.isEmpty()) continue;
            if (lineLen > 0 && lineLen + 1 + w.length() > maxChars) {
                out.append("<br>");
                lineLen = 0;
            } else if (lineLen > 0) {
                out.append(' ');
                lineLen++;
            }
            out.append(escHtml(w));
            lineLen += w.length();
        }
        return out.toString();
    }

    private static final int ICON_H = 0, ICON_V = 1, ICON_CROP = 2, ICON_FILL = 3;

    // свои иконки выбора: формат кадра (16:9 / 9:16) и режим вертикального (обрезка / заливка)
    private static final class FormatIcon implements Icon {
        private final int kind, boxW, boxH;
        private boolean hot;

        FormatIcon(int kind, int boxW, int boxH) {
            this.kind = kind;
            this.boxW = boxW;
            this.boxH = boxH;
        }

        void setHot(boolean v) {
            hot = v;
        }

        public int getIconWidth() {
            return boxW;
        }

        public int getIconHeight() {
            return boxH;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color line = hot ? GREEN : new Color(0xC9, 0xCE, 0xD6);
            Color dark = new Color(0x2C, 0x30, 0x37);
            Color vid = hot ? GREEN : new Color(0x9B, 0xD7, 0x9A);

            int pad = 6;
            int availW = boxW - pad * 2, availH = boxH - pad * 2;
            double aspect = (kind == ICON_H) ? 16.0 / 9.0 : 9.0 / 16.0;
            int w, h;
            if (aspect >= 1) {
                w = availW;
                h = (int) Math.round(w / aspect);
                if (h > availH) {
                    h = availH;
                    w = (int) Math.round(h * aspect);
                }
            } else {
                h = availH;
                w = (int) Math.round(h * aspect);
                if (w > availW) {
                    w = availW;
                    h = (int) Math.round(w / aspect);
                }
            }
            int rx = x + (boxW - w) / 2, ry = y + (boxH - h) / 2;

            g2.setColor(dark);
            g2.fillRoundRect(rx, ry, w, h, 10, 10);

            if (kind == ICON_H || kind == ICON_V) {
                // кадр нужных пропорций с треугольником «плей»
                g2.setColor(line);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(rx, ry, w, h, 10, 10);
                int cx = rx + w / 2, cy = ry + h / 2, s = Math.max(5, Math.min(w, h) / 4);
                Polygon tri = new Polygon();
                tri.addPoint(cx - s / 2, cy - s);
                tri.addPoint(cx - s / 2, cy + s);
                tri.addPoint(cx + s, cy);
                g2.setColor(vid);
                g2.fillPolygon(tri);
            } else if (kind == ICON_CROP) {
                // вертикальный кадр, внутри — широкое видео, края обрезаны (пунктир)
                int bandH = Math.max(8, (int) Math.round(w * 9.0 / 16.0));
                int by = ry + (h - bandH) / 2;
                Shape oldClip = g2.getClip();
                g2.setClip(rx + 2, ry + 2, Math.max(1, w - 4), Math.max(1, h - 4));
                g2.setColor(new Color(0x50, 0x56, 0x5E));
                g2.fillRect(rx - w, by, w * 3, bandH);
                g2.setColor(vid);
                g2.fillRect(rx, by, w, bandH);
                g2.setClip(oldClip);
                g2.setColor(line);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(rx, ry, w, h, 10, 10);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{4f, 3f}, 0f));
                g2.drawLine(rx + 1, ry + 4, rx + 1, ry + h - 4);
                g2.drawLine(rx + w - 2, ry + 4, rx + w - 2, ry + h - 4);
            } else {
                // заливка: видео по центру, сверху и снизу — мягкие размытые полосы
                int bandH = Math.max(8, (int) Math.round(w * 9.0 / 16.0));
                int by = ry + (h - bandH) / 2;
                int topH = Math.max(1, by - ry - 2);
                int botH = Math.max(1, ry + h - 2 - (by + bandH));
                g2.setPaint(new GradientPaint(0, ry + 2, new Color(0x6F, 0xA8, 0x6E),
                        0, by, new Color(0x2C, 0x30, 0x37)));
                g2.fillRect(rx + 2, ry + 2, Math.max(1, w - 4), topH);
                g2.setPaint(new GradientPaint(0, by + bandH, new Color(0x6F, 0xA8, 0x6E),
                        0, ry + h - 2, new Color(0x2C, 0x30, 0x37)));
                g2.fillRect(rx + 2, by + bandH, Math.max(1, w - 4), botH);
                g2.setColor(vid);
                g2.fillRect(rx + 2, by, Math.max(1, w - 4), bandH);
                g2.setColor(line);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(rx, ry, w, h, 10, 10);
            }
            g2.dispose();
        }
    }

    private void doNewProject(boolean vertical, boolean crop) {
        cancelCropMode();
        stopPlayback();
        stopAudio();
        micGhostEnd = 0;

        verticalProject = vertical;
        verticalCrop = vertical && crop;
        updatePreviewHeadGap();
        previewFrameCanvas = false;
        lastGoodFrameCanvas = false;

        videoClips.clear();
        audioClips.clear();
        overlayClips.clear();
        if (overlayStrip != null) overlayStrip.repaint();
        selection.clear();
        selectedClip = null;
        cbClip = null;
        cbText = null;
        cbSrcClip = null;
        cbSrcText = null;
        undoStack.clear();
        redoStack.clear();

        playheadVideo = 0;
        playheadAudio = 0;
        playTime = 0;
        activeTrack = 0;
        zoom = 1.0;
        previewFrame = null;
        lastGoodFrame = null;
        previewFrameCanvas = false;
        lastGoodFrameCanvas = false;
        frameFresh = false;
        frameTarget = -1;

        currentProjectFile = null;
        releaseProjectLock();      // старый проект больше не занят этим окном
        coverFile = null;          // обложка старого проекта не должна висеть в окне экспорта
        proxyPlayOff = true;       // новый проект — прокси-плей выключен
        updateCoverLabel();
        updateProjectLabel();
        audioCollapsed = true;
        overlayCollapsed = true;
        effectsOpen = false;
        filesOpen = false;
        applyOverlayCollapse();
        applyAudioCollapse();
        applyPanelState();

        refreshTimeline();
        showEditor();   // проект создан — показываем редактор
        if (previewArea != null) previewArea.repaint();
    }

    // страховочная копия проекта перед обнулением/перезаписью
    private void backupProjectFile(File src) {
        try {
            File dir = new File(DIR_BACKUPS);
            dir.mkdirs();
            String base = src.getName();
            if (base.toLowerCase(Locale.ROOT).endsWith(".zim")) {
                base = base.substring(0, base.length() - 4);
            }
            base = base.replaceAll("[^A-Za-z0-9._\\- ]", "_");
            String stamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date());
            File out = new File(dir, base + "_" + stamp + ".zim");
            Files.copy(src.toPath(), out.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {
        }
    }

    // миниатюра блока -> base64 JPEG (хранится прямо в .zim)
    private static String thumbToBase64(Image img) {
        try {
            if (img == null) return "";
            int w = img.getWidth(null);
            int h = img.getHeight(null);
            if (w <= 0 || h <= 0) return "";
            if (w > 200) {   // в проекте держим только маленькую иконку
                h = Math.max(1, (int) Math.round(h * 200.0 / w));
                w = 200;
            }
            BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = bi.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(img, 0, 0, w, h, null);
            g.dispose();

            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            java.util.Iterator<javax.imageio.ImageWriter> it = ImageIO.getImageWritersByFormatName("jpeg");
            if (!it.hasNext()) return "";
            javax.imageio.ImageWriter wr = it.next();
            try (javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(bos)) {
                javax.imageio.ImageWriteParam p = wr.getDefaultWriteParam();
                p.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                p.setCompressionQuality(0.85f);
                wr.setOutput(ios);
                wr.write(null, new javax.imageio.IIOImage(bi, null, null), p);
            } finally {
                wr.dispose();
            }
            return java.util.Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (Exception e) {
            return "";
        }
    }

    private static Image thumbFromBase64(String s) {
        try {
            if (s == null || s.isEmpty()) return null;
            byte[] b = java.util.Base64.getDecoder().decode(s);
            if (b.length == 0) return null;
            return ImageIO.read(new ByteArrayInputStream(b));
        } catch (Exception e) {
            return null;
        }
    }

    private boolean writeProject(File out, boolean showMark) {
        // кадр превью пишем только при ручном сохранении/закрытии, не на автосейве
        return writeProject(out, showMark, showMark);
    }

    private boolean writeProject(File out, boolean showMark, boolean withPreview) {
        StringBuilder sb = new StringBuilder();
        sb.append("ZIMCUT1\n");
        sb.append("zoom=").append(zoom).append('\n');
        sb.append("pv=").append(playheadVideo).append('\n');
        sb.append("pa=").append(playheadAudio).append('\n');
        // прокрутку сохраняем только если её реально крутили руками:
        // иначе при открытии вид должен сам центрироваться на плейхеде
        if (videoStrip != null && videoStrip.viewLock != null) {
            sb.append("vs=").append(videoStrip.viewLock).append('\n');
        }
        sb.append("oc=").append(overlayCollapsed ? 1 : 0).append('\n');
        sb.append("ac=").append(audioCollapsed ? 1 : 0).append('\n');
        sb.append("fx=").append(effectsOpen ? 1 : 0).append('\n');
        sb.append("fl=").append(filesOpen ? 1 : 0).append('\n');
        sb.append("px=").append(proxyPlayOff ? 0 : 1).append('\n');   // положение прокси-плея
        sb.append("fmt=").append(verticalProject ? "9x16" : "16x9").append('\n');   // формат проекта
        sb.append("vm=").append(verticalCrop ? "crop" : "fill").append('\n');   // режим вертикального
        if (coverFile != null) sb.append("cover=").append(coverFile.getAbsolutePath()).append('\n');
        for (Clip c : videoClips) sb.append(clipLine("V", c)).append('\n');
        for (Clip c : audioClips) sb.append(clipLine("A", c)).append('\n');
        // скрытая аудиодорожка (второй набор) — при открытии проекта ничего не пропадёт
        for (Clip c : audioBankOther) sb.append(clipLine("A2", c)).append('\n');
        sb.append("ab=").append(audioBank).append('\n');
        for (TextClip t : overlayClips) {
            if (t.isMedia()) {
                String tag = (t.isVideo() ? "W" : "G") + (t.fullscreen ? "F" : "") + "|";
                sb.append(tag).append(t.start).append('|').append(t.end)
                        .append('|').append(t.fadeIn).append('|').append(t.fadeOut)
                        .append('|').append(t.size).append('|').append(t.rot)
                        .append('|').append(t.cx).append('|').append(t.cy)
                        .append('|').append(t.opacity)
                        .append('|').append(t.cropX).append('|').append(t.cropY)
                        .append('|').append(t.cropW).append('|').append(t.cropH).append('|')
                        .append(t.image.getAbsolutePath()).append('\n');
                continue;
            }
            sb.append("O|").append(t.start).append('|').append(t.end)
                    .append('|').append(t.fadeIn).append('|').append(t.fadeOut)
                    .append('|').append(t.size).append('|').append(t.rot)
                    .append('|').append(t.cx).append('|').append(t.cy).append('|')
                    .append(t.text == null ? "" : t.text.replace("\n", "\\n")).append('\n');
        }

        // Ctrl+C: скопированный блок живёт вместе с проектом (только один)
        if (cbClip != null) sb.append(clipLine("CB", cbClip)).append('\n');
        if (cbText != null) sb.append("CBT").append(overlayLine(cbText).substring(1)).append('\n');

        // иконки блоков — прямо в проекте: при открытии не надо дёргать ffmpeg
        int thIdx = 0;
        for (Clip c : videoClips) {
            if (!c.photo && c.thumb != null) {
                String b64 = thumbToBase64(c.thumb);
                if (!b64.isEmpty()) sb.append("TH|V|").append(thIdx).append('|').append(b64).append('\n');
            }
            thIdx++;
        }

        // последний кадр превью — чтобы проект открывался с картинкой, а не с заглушкой
        if (withPreview && (!videoClips.isEmpty() || !overlayClips.isEmpty())) {
            try {
                String pf = jpegBase64(composePreviewImage(640), 0.8f);
                if (!pf.isEmpty()) sb.append("PF|").append(pf).append('\n');
            } catch (Exception ignored) {
            }
        }

        try {
            Files.writeString(out.toPath(), sb.toString(), StandardCharsets.UTF_8);
            dbgSave("written ok: " + out.getAbsolutePath() + " (" + sb.length() + ")");
            updateProjectLabel();
            writeUndoHistory(out);
            if (showMark) {
                // зелёная галочка — сохранение проекта; перебивает оранжевую вспышку кадра
                saveMarkGen++;
                final int mg = saveMarkGen;
                saveMarkOrange = false;
                saveMarkUntil = System.currentTimeMillis() + 1000;
                if (previewArea != null) previewArea.repaint();
                Timer t = new Timer(1000, e -> {
                    if (mg != saveMarkGen) return;
                    saveMarkUntil = 0;
                    if (previewArea != null) previewArea.repaint();
                });
                t.setRepeats(false);
                t.start();
            }
            return true;
        } catch (Exception e) {
            dbgSave("WRITE FAILED: " + out.getAbsolutePath() + " -> " + e);
            if (showMark) {
                showNote(T("Save", "Сохранение"),
                        T("Could not save:", "Не удалось сохранить:") + "\n" + e.getMessage(), RED);
            }
            return false;
        }
    }

    // история undo — системный файл в %APPDATA%\ZimCut\Cache\Undo\<имя>.zimundo
    private File undoFileFor(File project) {
        if (project == null) return null;
        String n = project.getName();
        if (n.toLowerCase(Locale.ROOT).endsWith(".zim")) n = n.substring(0, n.length() - 4);
        File dir = new File(DIR_UNDO);
        dir.mkdirs();
        return new File(dir, n + ".zimundo");
    }

    private String overlayLine(TextClip t) {
        return "O|" + t.start + "|" + t.end + "|" + t.fadeIn + "|" + t.fadeOut + "|" + t.size
                + "|" + t.rot + "|" + t.cx + "|" + t.cy + "|" + t.opacity
                + "|" + t.cropX + "|" + t.cropY + "|" + t.cropW + "|" + t.cropH
                + "|" + t.videoOverlay + "|" + t.fullscreen
                + "|" + (t.image == null ? "" : t.image.getAbsolutePath())
                + "|" + (t.text == null ? "" : t.text.replace("\n", "\\n"))
                + "|" + t.volApplied + "|" + t.audioOff
                + "|" + t.audioIn + "|" + t.audioOut + "|" + t.speedApplied;
    }

    private void writeUndoHistory(File project) {
        File uf = undoFileFor(project);
        if (uf == null) return;
        List<Snapshot> list = new ArrayList<>(undoStack);
        java.util.Collections.reverse(list);   // от старых к новым
        if (list.size() > 50) list = list.subList(list.size() - 50, list.size());
        StringBuilder sb = new StringBuilder();
        sb.append("ZIMCUTU1\n");
        for (Snapshot s : list) {
            sb.append("S|").append(s.playheadVideo).append('|').append(s.playheadAudio)
                    .append('|').append(s.activeTrack).append('|').append(s.audioBank).append('\n');
            for (Clip c : s.video) sb.append(clipLine("V", c)).append('\n');
            for (Clip c : s.audio) sb.append(clipLine("A", c)).append('\n');
            if (s.audioOther != null) {
                for (Clip c : s.audioOther) sb.append(clipLine("A2", c)).append('\n');
            }
            for (TextClip t : s.overlay) sb.append(overlayLine(t)).append('\n');
        }
        try {
            Files.writeString(uf.toPath(), sb.toString(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private void readUndoHistory(File project) {
        undoStack.clear();
        redoStack.clear();
        File uf = undoFileFor(project);
        if (uf == null || !uf.isFile()) return;
        try {
            List<String> lines = Files.readAllLines(uf.toPath(), StandardCharsets.UTF_8);
            if (lines.isEmpty() || !lines.get(0).startsWith("ZIMCUTU1")) return;
            Snapshot cur = null;
            List<Snapshot> all = new ArrayList<>();
            for (String line : lines) {
                if (line.startsWith("S|")) {
                    if (cur != null) all.add(cur);
                    cur = new Snapshot();
                    cur.video = new ArrayList<>();
                    cur.audio = new ArrayList<>();
                    cur.audioOther = new ArrayList<>();
                    cur.overlay = new ArrayList<>();
                    String[] a = line.split("\\|", -1);
                    if (a.length >= 4) {
                        cur.playheadVideo = pd(a[1], 0);
                        cur.playheadAudio = pd(a[2], 0);
                        cur.activeTrack = (int) pd(a[3], 0);
                    }
                    if (a.length >= 5) cur.audioBank = "2".equals(a[4].trim()) ? 2 : 1;
                } else if (cur != null && (line.startsWith("V|") || line.startsWith("A|"))) {
                    Clip c = clipFromUndoLine(line);
                    if (c == null) continue;
                    if (line.startsWith("V|")) cur.video.add(c);
                    else cur.audio.add(c);
                } else if (cur != null && line.startsWith("A2|")) {
                    Clip c = clipFromUndoLine(line);
                    if (c != null) cur.audioOther.add(c);
                } else if (cur != null && line.startsWith("O|")) {
                    TextClip t = overlayFromUndoLine(line);
                    if (t != null) cur.overlay.add(t);
                }
            }
            if (cur != null) all.add(cur);
            for (Snapshot s : all) undoStack.push(s);   // последний в файле — верх стека
        } catch (Exception ignored) {
        }
    }

    private Clip clipFromUndoLine(String line) {
        String[] a = line.split("\\|", -1);
        if (a.length < 14) return null;
        File file = new File(a[2]);
        if (!file.isFile()) return null;
        Clip c = new Clip(a[1], file, pd(a[3], 0), pd(a[4], 1));
        c.speed = pd(a[5], 1.0);
        c.photo = Boolean.parseBoolean(a[6]);
        c.audioOff = Boolean.parseBoolean(a[7]);
        c.transitionAfter = Boolean.parseBoolean(a[8]);
        c.transitionAudio = Boolean.parseBoolean(a[9]);
        c.videoIn = pd(a[10], 0);
        c.videoOut = pd(a[11], 0);
        c.audioIn = pd(a[12], 0);
        c.audioOut = pd(a[13], 0);
        if (a.length >= 15) c.speedApplied = pd(a[14], 1.0);
        if (a.length >= 16) c.volApplied = pd(a[15], 1.0);
        if (a.length >= 17) c.hasSpeed = "true".equalsIgnoreCase(a[16]);
        if (a.length >= 18) c.fadeInApplied = pd(a[17], 0);
        if (a.length >= 19) c.fadeOutApplied = pd(a[18], 0);
        if (a.length >= 20) c.audioInApplied = pd(a[19], 0);
        if (a.length >= 21) c.audioOutApplied = pd(a[20], 0);
        if (a.length >= 24 && !a[21].isEmpty()) {
            File src = new File(a[21]);
            if (src.isFile()) {
                c.srcFile = src;
                c.srcStart = pd(a[22], 0);
                c.srcEnd = pd(a[23], 0);
            }
        }
        if (a.length >= 25) c.headGap = Math.max(0, pd(a[24], 0));
        if (a.length >= 26) c.epic = Boolean.parseBoolean(a[25].trim());
        c.pos = -1;   // -1 = позиции нет (старый проект)
        if (a.length >= 30) {
            c.cropX = pd(a[26], 0);
            c.cropY = pd(a[27], 0);
            c.cropW = pd(a[28], 1);
            c.cropH = pd(a[29], 1);
            if (c.cropW <= 0.01) c.cropW = 1;
            if (c.cropH <= 0.01) c.cropH = 1;
        }
        if (a.length >= 32) {
            c.freePos = Boolean.parseBoolean(a[30].trim());
            c.pos = Math.max(-1, pd(a[31], -1));
        }
        if (c.srcFile == null) {
            c.srcFile = c.file;
            c.srcStart = c.start;
            c.srcEnd = c.end;
        }
        if (c.srcEnd <= c.srcStart) {
            c.srcStart = c.start;
            c.srcEnd = c.end;
        }
        if (c.speedApplied <= 0) c.speedApplied = 1.0;
        if (c.volApplied <= 0) c.volApplied = 1.0;
        return c;
    }

    private TextClip overlayFromUndoLine(String line) {
        String[] a = line.split("\\|", -1);
        if (a.length < 18) return null;
        TextClip t = new TextClip(pd(a[1], 0), pd(a[2], 1), a[17].replace("\\n", "\n"));
        t.fadeIn = pd(a[3], 0);
        t.fadeOut = pd(a[4], 0);
        t.size = pd(a[5], 0);
        t.rot = pd(a[6], 0);
        t.cx = pd(a[7], 0.5);
        t.cy = pd(a[8], 0.5);
        t.opacity = pd(a[9], 1);
        t.cropX = pd(a[10], 0);
        t.cropY = pd(a[11], 0);
        t.cropW = pd(a[12], 1);
        t.cropH = pd(a[13], 1);
        t.videoOverlay = Boolean.parseBoolean(a[14]);
        t.fullscreen = Boolean.parseBoolean(a[15]);
        if (!a[16].isEmpty()) {
            File img = new File(a[16]);
            if (img.isFile()) t.image = img;
        }
        return t;
    }

    private String clipLine(String tag, Clip c) {
        return tag + "|" + c.name + "|" + (c.file == null ? "" : c.file.getAbsolutePath())
                + "|" + c.start + "|" + c.end + "|" + c.speed + "|" + c.photo + "|" + c.audioOff
                + "|" + c.transitionAfter + "|" + c.transitionAudio
                + "|" + c.videoIn + "|" + c.videoOut + "|" + c.audioIn + "|" + c.audioOut
                + "|" + c.speedApplied + "|" + c.volApplied + "|" + c.hasSpeed
                + "|" + c.fadeInApplied + "|" + c.fadeOutApplied
                + "|" + c.audioInApplied + "|" + c.audioOutApplied
                + "|" + (c.srcFile == null ? "" : c.srcFile.getAbsolutePath())
                + "|" + c.srcStart + "|" + c.srcEnd
                + "|" + c.headGap
                + "|" + c.epic
                + "|" + c.cropX + "|" + c.cropY + "|" + c.cropW + "|" + c.cropH
                + "|" + c.freePos + "|" + c.pos;
    }

    private double pd(String s, double def) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return def;
        }
    }

    // выбор файла тоже модальный: результат нужен сразу после закрытия
    private void pickFile(String title, File startDir, FileNameExtensionFilter filter,
                          boolean dirsOnly, boolean filesAndDirs,
                          java.util.function.Consumer<File> cb) {
        JFileChooser fc = new JFileChooser();
        if (startDir != null && startDir.isDirectory()) fc.setCurrentDirectory(startDir);
        fc.setDialogTitle(title);
        fc.setAcceptAllFileFilterUsed(true);
        if (filter != null) fc.addChoosableFileFilter(filter);
        if (dirsOnly) fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (filesAndDirs) fc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fc.setPreferredSize(new Dimension(780, 520));

        JDialog d = new JDialog(this, title, false);
        d.setResizable(false);
        d.setContentPane(fc);

        final File[] out = new File[1];
        fc.addActionListener(e -> {
            String cmd = e.getActionCommand();
            if (JFileChooser.APPROVE_SELECTION.equals(cmd)) {
                out[0] = fc.getSelectedFile();
                d.dispose();
                if (out[0] != null && cb != null) cb.accept(out[0]);
            } else if (JFileChooser.CANCEL_SELECTION.equals(cmd)) {
                d.dispose();
            }
        });

        d.pack();
        d.setLocationRelativeTo(this);
        blockFor(d);
        d.setVisible(true);
    }

    private void loadProject() {
        File dir = new File(DIR_PROJECTS);
        pickFile("Open project", dir.exists() ? dir : new File(OUT_DIR),
                new FileNameExtensionFilter("ZimCut project", "zim"), false, false,
                f -> loadProjectFile(f));
    }

    void loadProjectFile(File f) {
        // этот же проект уже открыт здесь — второй раз не грузим (потерялись бы правки)
        if (currentProjectFile != null && sameProjectFile(currentProjectFile, f)) {
            showNote(T("Project is already open", "Проект уже открыт"),
                    T("This project is already open in this window.\nClose it first, then open it again.",
                            "Этот проект уже открыт в этом окне.\nЗакрой его — и открывай заново."), RED);
            return;
        }
        // один и тот же проект не открывается в двух окнах
        if (!acquireProjectLock(f)) {
            showNote(T("Project is already open", "Проект уже открыт"),
                    T("This project is already open in another ZimCut window.\nClose it there first.",
                            "Этот проект уже открыт в другом окне ZimCut.\nЗакрой его там — и открывай здесь."), RED);
            return;
        }
        projectLoading = true;   // до конца загрузки плей заблокирован
        micGhostEnd = 0;
        UI_LOCKED = true;        // и кнопки тоже не нажимаются
        try {
            List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
            if (lines.isEmpty() || !lines.get(0).startsWith("ZIMCUT1")) {
                showNote(T("Open", "Открытие"),
                        T("This is not a ZimCut project file.",
                                "Это не файл проекта ZimCut."), RED);
                return;
            }

            stopPlayback();
            resolveFfmpegDir();

            // иконки блоков, сохранённые в проекте (TH|V|индекс|base64)
            Map<Integer, Image> savedThumbs = new HashMap<>();
            Image savedPreview = null;
            boolean proxyOnSaved = false;   // был ли прокси-плей включён при сохранении
            boolean loadedBank2 = false;   // какой набор аудио был открыт при сохранении
            for (String line : lines) {
                if (line.startsWith("TH|V|")) {
                    int p1 = line.indexOf('|', 5);
                    if (p1 < 0) continue;
                    try {
                        int idx = Integer.parseInt(line.substring(5, p1));
                        Image img = thumbFromBase64(line.substring(p1 + 1));
                        if (img != null) savedThumbs.put(idx, img);
                    } catch (Exception ignored) {
                    }
                } else if (line.startsWith("PF|")) {
                    Image img = thumbFromBase64(line.substring(3));
                    if (img != null) savedPreview = img;
                } else if (line.startsWith("ab=")) {
                    loadedBank2 = "2".equals(line.substring(3).trim());
                } else if (line.startsWith("px=")) {
                    proxyOnSaved = "1".equals(line.substring(3).trim());
                }
            }

            videoClips.clear();
            audioClips.clear();
            audioBankOther.clear();
            audioBank = 1;
            overlayClips.clear();
            if (overlayStrip != null) overlayStrip.repaint();
            selection.clear();
            cbClip = null;
            cbText = null;
            cbSrcClip = null;
            cbSrcText = null;
            verticalProject = false;   // старые проекты — горизонтальные 16:9 с заливкой
            verticalCrop = false;
            double savedViewStart = -1;   // куда был прокручен таймлайн при сохранении

            for (String line : lines) {
                // блоки скрытой аудиодорожки помечены A2| — читаем их как обычные A|,
                // но складываем в отдельный список
                boolean bank2Line = line.startsWith("A2|");
                if (bank2Line) line = "A" + line.substring(2);
                if (line.startsWith("zoom=")) {
                    zoom = Double.parseDouble(line.substring(5));
                } else if (line.startsWith("pv=")) {
                    playheadVideo = Double.parseDouble(line.substring(3));
                } else if (line.startsWith("pa=")) {
                    playheadAudio = Double.parseDouble(line.substring(3));
                } else if (line.startsWith("vs=")) {
                    savedViewStart = Double.parseDouble(line.substring(3));
                } else if (line.startsWith("oc=")) {
                    overlayCollapsed = "1".equals(line.substring(3).trim());
                } else if (line.startsWith("ac=")) {
                    audioCollapsed = "1".equals(line.substring(3).trim());
                } else if (line.startsWith("fx=")) {
                    effectsOpen = "1".equals(line.substring(3).trim());
                } else if (line.startsWith("fl=")) {
                    filesOpen = "1".equals(line.substring(3).trim());
                } else if (line.startsWith("ab=")) {
                    // какой набор аудиодорожки был открыт
                    audioBank = "2".equals(line.substring(3).trim()) ? 2 : 1;
                } else if (line.startsWith("fmt=")) {
                    verticalProject = "9x16".equals(line.substring(4).trim());
                } else if (line.startsWith("vm=")) {
                    verticalCrop = "crop".equals(line.substring(3).trim());
                } else if (line.startsWith("cover=")) {
                    File cf = new File(line.substring(6).trim());
                    coverFile = cf.isFile() ? cf : null;
                    updateCoverLabel();
                } else if (line.startsWith("G|") || line.startsWith("W|")
                        || line.startsWith("GF|") || line.startsWith("WF|")) {
                    boolean isVid = line.startsWith("W");
                    boolean isFull = line.startsWith("GF") || line.startsWith("WF");
                    String[] a = line.split("\\|", -1);
                    if (a.length >= 15) {
                        StringBuilder pb = new StringBuilder(a[14]);
                        for (int i = 15; i < a.length; i++) pb.append('|').append(a[i]);
                        File imgF = new File(pb.toString());
                        if (imgF.isFile()) {
                            TextClip tc = new TextClip(pd(a[1], 0), pd(a[2], 1), "");
                            tc.image = imgF;
                            tc.videoOverlay = isVid;
                            tc.fullscreen = isFull;
                            tc.fadeIn = pd(a[3], 0);
                            tc.fadeOut = pd(a[4], 0);
                            tc.size = pd(a[5], 0);
                            tc.rot = pd(a[6], 0);
                            tc.cx = pd(a[7], 0.5);
                            tc.cy = pd(a[8], 0.5);
                            tc.opacity = pd(a[9], 1);
                            tc.cropX = pd(a[10], 0);
                            tc.cropY = pd(a[11], 0);
                            tc.cropW = pd(a[12], 1);
                            tc.cropH = pd(a[13], 1);
                            overlayClips.add(tc);
                        }
                    } else if (a.length >= 11) {
                        StringBuilder pb = new StringBuilder(a[10]);
                        for (int i = 11; i < a.length; i++) pb.append('|').append(a[i]);
                        File imgF = new File(pb.toString());
                        if (imgF.isFile()) {
                            TextClip tc = new TextClip(pd(a[1], 0), pd(a[2], 1), "");
                            tc.image = imgF;
                            tc.videoOverlay = isVid;
                            tc.fullscreen = isFull;
                            tc.fadeIn = pd(a[3], 0);
                            tc.fadeOut = pd(a[4], 0);
                            tc.size = pd(a[5], 0);
                            tc.rot = pd(a[6], 0);
                            tc.cx = pd(a[7], 0.5);
                            tc.cy = pd(a[8], 0.5);
                            tc.opacity = pd(a[9], 1);
                            overlayClips.add(tc);
                        }
                    }
                } else if (line.startsWith("O|")) {
                    String[] a = line.split("\\|", -1);
                    if (a.length >= 10) {
                        TextClip tc = new TextClip(pd(a[1], 0), pd(a[2], 1), a[9].replace("\\n", "\n"));
                        tc.fadeIn = pd(a[3], 0);
                        tc.fadeOut = pd(a[4], 0);
                        tc.size = pd(a[5], 0);
                        tc.rot = pd(a[6], 0);
                        tc.cx = pd(a[7], 0.5);
                        tc.cy = pd(a[8], 0.5);
                        if (a.length >= 22) {
                            tc.volApplied = pd(a[18], 1.0);
                            tc.audioOff = Boolean.parseBoolean(a[19].trim());
                            tc.audioIn = pd(a[20], 0);
                            tc.audioOut = pd(a[21], 0);
                            if (tc.volApplied <= 0) tc.volApplied = 1.0;
                        }
                        if (a.length >= 23) {
                            tc.speedApplied = pd(a[22], 1.0);
                            if (tc.speedApplied <= 0) tc.speedApplied = 1.0;
                        }
                        overlayClips.add(tc);
                    } else if (a.length >= 6) {
                        TextClip tc = new TextClip(pd(a[1], 0), pd(a[2], 1), a[5].replace("\\n", "\n"));
                        tc.fadeIn = pd(a[3], 0);
                        tc.fadeOut = pd(a[4], 0);
                        overlayClips.add(tc);
                    } else if (a.length >= 4) {
                        String txt = a[3].replace("\\n", "\n");
                        overlayClips.add(new TextClip(pd(a[1], 0), pd(a[2], 1), txt));
                    }
                } else if (line.startsWith("CBT|")) {
                    // копия с дорожки наложения/текста
                    TextClip t = overlayFromUndoLine("O" + line.substring(3));
                    if (t != null) cbText = t;
                } else if (line.startsWith("CB|")) {
                    // копия видео/аудио-блока
                    Clip c = clipFromUndoLine(line);
                    if (c != null) cbClip = c;
                } else if (line.startsWith("V|") || line.startsWith("A|")) {
                    String[] a = line.split("\\|", -1);
                    if (a.length < 14) continue;

                    File file = new File(a[2]);
                    if (!file.isFile()) continue;

                    Clip c = new Clip(a[1], file,
                            Double.parseDouble(a[3]), Double.parseDouble(a[4]));
                    c.speed = pd(a[5], 1.0);
                    c.photo = Boolean.parseBoolean(a[6]);
                    c.audioOff = Boolean.parseBoolean(a[7]);
                    if (c.photo) c.audioOff = false;
                    c.transitionAfter = Boolean.parseBoolean(a[8]);
                    c.transitionAudio = Boolean.parseBoolean(a[9]);
                    c.videoIn = pd(a[10], 0);
                    c.videoOut = pd(a[11], 0);
                    c.audioIn = pd(a[12], 0);
                    c.audioOut = pd(a[13], 0);

                    if (a.length >= 15) c.speedApplied = pd(a[14], 1.0);
                    if (a.length >= 16) c.volApplied = pd(a[15], 1.0);
                    if (a.length >= 17) c.hasSpeed = "true".equalsIgnoreCase(a[16]);
                    if (a.length >= 18) c.fadeInApplied = pd(a[17], 0);
                    if (a.length >= 19) c.fadeOutApplied = pd(a[18], 0);
                    if (a.length >= 20) c.audioInApplied = pd(a[19], 0);
                    if (a.length >= 21) c.audioOutApplied = pd(a[20], 0);

                    if (a.length >= 24 && !a[21].isEmpty()) {
                        File src = new File(a[21]);
                        if (src.isFile()) {
                            c.srcFile = src;
                            c.srcStart = pd(a[22], 0);
                            c.srcEnd = pd(a[23], 0);
                        }
                    }
                    if (a.length >= 25) c.headGap = Math.max(0, pd(a[24], 0));
                    if (a.length >= 26) c.epic = Boolean.parseBoolean(a[25].trim());
                    c.pos = -1;   // -1 = позиции нет (старый проект)
                    if (a.length >= 30) {
                        c.cropX = pd(a[26], 0);
                        c.cropY = pd(a[27], 0);
                        c.cropW = pd(a[28], 1);
                        c.cropH = pd(a[29], 1);
                        if (c.cropW <= 0.01) c.cropW = 1;
                        if (c.cropH <= 0.01) c.cropH = 1;
                        c.cropX = Math.max(0, Math.min(1 - c.cropW, c.cropX));
                        c.cropY = Math.max(0, Math.min(1 - c.cropH, c.cropY));
                    }
                    if (a.length >= 32) {
                        c.freePos = Boolean.parseBoolean(a[30].trim());
                        c.pos = Math.max(-1, pd(a[31], -1));
                    }

                    if (c.srcFile == null) {
                        c.srcFile = c.file;
                        c.srcStart = c.start;
                        c.srcEnd = c.end;
                    }
                    if (c.srcEnd <= c.srcStart) {
                        c.srcStart = c.start;
                        c.srcEnd = c.end;
                    }
                    if (c.speedApplied <= 0) c.speedApplied = 1.0;
                    if (c.volApplied <= 0) c.volApplied = 1.0;

                    if ("V".equals(a[0])) {
                        videoClips.add(c);
                        Image saved = savedThumbs.get(videoClips.size() - 1);
                        if (saved != null) {
                            c.thumb = saved;
                            c.thumbTried = true;   // иконка из проекта — ffmpeg не нужен
                        }
                        ensureThumb(c);
                    } else {
                        boolean bank2Clip = bank2Line != loadedBank2;
                        if (bank2Clip) c.freePos = true;   // дорожка №2 — свободная
                        if (bank2Line) audioBankOther.add(c);
                        else audioClips.add(c);
                    }
                    if (!c.photo) ensureWav(c);
                }
            }

            // аудиодорожка №2 свободная: у старых проектов позиций нет — раскладываем как было
            List<Clip> bank2List = loadedBank2 ? audioClips : audioBankOther;
            double acc2 = 0;
            for (Clip c : bank2List) {
                c.freePos = true;
                if (c.pos < 0) c.pos = acc2;
                acc2 = c.pos + c.len();
            }
            bank2List.sort((x1, x2) -> Double.compare(x1.pos, x2.pos));

            currentProjectFile = f;
            previewFrame = null;
            lastGoodFrame = null;
            previewFrameCanvas = false;
            lastGoodFrameCanvas = false;
            frameFresh = false;
            if (savedPreview != null) {
                // сохранённый в проекте кадр показываем сразу, настоящий придёт следом
                previewFrame = savedPreview;
                lastGoodFrame = savedPreview;
                previewFrameCanvas = true;   // кадр из проекта — уже под формат проекта
                lastGoodFrameCanvas = true;
                frameFresh = true;
            }
            readUndoHistory(f);
            if (audioClips.isEmpty()) audioCollapsed = true;
            applyAudioBankUi();   // цифра и цвет ярлыка — по сохранённой дорожке
            // палочка аудио не может стоять дальше своего предела
            playheadAudio = Math.min(playheadAudio, audioPlayheadMax());
            // сохранённый плейхед мог остаться ровно на конце дорожки (досмотрел до конца) —
            // там уже нет блока, и превью открывалось пустым. Ставим на последний кадр.
            // Но если он просто стоит в промежутке между блоками — не трогаем, это его место.
            double vTot = trackTotal(videoClips);
            if (vTot > 0 && playheadVideo > vTot - 0.001) {
                playheadVideo = Math.max(0, vTot - 0.001);
            }
            // если плейхед встал ровно на начало фейда/перехода — превью было бы чёрным.
            // сдвигаем на пару кадров вперёд, чтобы сразу был виден кадр
            if (Math.max(transitionAlpha(playheadVideo), clipFadeAlpha(playheadVideo)) > 0.98) {
                playheadVideo = Math.min(playheadVideo + 0.06, Math.max(0, vTot - 0.001));
            }
            applyOverlayCollapse();
            applyAudioCollapse();
            applyPanelState();
            refreshTimeline();
            if (savedPreview != null && previewFrame == null) {
                // проект без видео, но с наложением — кадр из проекта всё равно показываем
                previewFrame = savedPreview;
                previewFrameCanvas = true;
                frameFresh = true;
            }
            // возвращаем горизонтальную прокрутку таймлайна — как было при сохранении
            if (savedViewStart > 0.001) {
                if (videoStrip != null) videoStrip.viewLock = savedViewStart;
                if (audioStrip != null) audioStrip.viewLock = savedViewStart;
            }
            lastFrameRequest = 0;
            proxyPlayOff = !proxyOnSaved;   // состояние прокси-плея — как было при сохранении
            updateProxyBtnState();
            showEditor();   // проект открыт — показываем редактор
            requestFrame(playheadVideo);
        } catch (Exception e) {
            showNote(T("Open", "Открытие"),
                    T("Could not open project:", "Не удалось открыть проект:")
                            + "\n" + e.getMessage(), RED);
        } finally {
            projectLoading = false;
            projectLoadedAt = System.currentTimeMillis();
            initialFramePending = true;
            // кнопки разблокируем, когда догрузится звук; 20 с — страховка на всякий случай
            if (wavPending.isEmpty()) {
                UI_LOCKED = false;
            } else {
                Timer unlock = new Timer(20000, e -> UI_LOCKED = false);
                unlock.setRepeats(false);
                unlock.start();
            }
            updateProjectLabel();   // снимаем «(Загрузка…)»
            if (previewArea != null) previewArea.repaint();
        }
    }

    // 0 — видеодорожка, 1 — аудиодорожка, 2 — дорожка наложения
    private void installDrop() {
        if (videoStrip != null) {
            videoStrip.setTransferHandler(makeFileHandler(0));
            installDropFeedback(videoStrip, videoTrackLabel, 0);
        }
        if (audioStrip != null) {
            audioStrip.setTransferHandler(makeFileHandler(1));
            installDropFeedback(audioStrip, audioTrackLabel, 1);
        }
    }

    private TransferHandler makeFileHandler(final int kind) {
        return new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return canAcceptFiles(support, kind);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) return false;
                java.util.List<?> list = fileListOf(support);
                dndLog("drop kind=" + kind + " list=" + (list == null ? "null" : list.size()));
                if (list == null) return false;
                int idx = -1;
                int dropX = -1;
                if (kind != 2) {
                    try {
                        Point p = support.getDropLocation().getDropPoint();
                        TrackStrip st = kind == 1 ? audioStrip : videoStrip;
                        if (st != null) {
                            idx = st.dropIndexAt(p.x);
                            dropX = p.x;
                        }
                    } catch (Exception ignored) {
                    }
                }
                boolean any = false;
                for (Object o : list) {
                    if (o instanceof File && acceptsOnTrack((File) o, kind)) {
                        addFileTo((File) o, kind, idx, dropX);
                        any = true;
                        idx = -1;   // остальные файлы — подряд
                        dropX = -1;
                    }
                }
                clearStripPreview(kind == 1 ? audioStrip : videoStrip);
                return any;
            }
        };
    }

    private java.util.List<?> fileListOf(TransferHandler.TransferSupport support) {
        try {
            Object data = support.getTransferable()
                    .getTransferData(DataFlavor.javaFileListFlavor);
            return data instanceof java.util.List ? (java.util.List<?>) data : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static void dndLog(String s) {
        try {
            File f = new File(System.getenv("LOCALAPPDATA"), "ZimCut/temp/dnd.log");
            f.getParentFile().mkdirs();
            Files.writeString(f.toPath(), new SimpleDateFormat("HH:mm:ss").format(new Date())
                    + " " + s + System.lineSeparator(), StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception ignored) {
        }
    }

    // можно ли бросить эти файлы именно на эту дорожку
    private boolean canAcceptFiles(TransferHandler.TransferSupport support, int kind) {
        if (!support.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) return false;
        if (kind == 1 && audioBank == 2) return false;   // на аудиодорожку 2 аудио не бросаем
        java.util.List<?> list = fileListOf(support);
        if (list == null) return true;   // данные ещё не отдаются — проверим при дропе
        if (list.isEmpty()) return false;
        for (Object o : list) {
            if (!(o instanceof File)) return false;
            if (!acceptsOnTrack((File) o, kind)) return false;
        }
        return true;
    }

    private static boolean acceptsOnTrack(File f, int kind) {
        String n = f.getName().toLowerCase(Locale.ROOT);
        boolean img = isImageName(n);
        boolean vid = isVideoName(n);
        boolean aud = isAudioName(n);
        if (kind == 1) return aud;          // аудио — только на аудио-дорожку
        return img || vid;                  // видео и фото — на видео или наложение
    }

    private void addFileTo(final File f, int kind, int index, int dropX) {
        if (f == null || !f.isFile()) return;
        String n = f.getName().toLowerCase(Locale.ROOT);
        if (kind == 2) {
            addOverlayMedia(f, -1);
            return;
        }
        if (kind == 1) {
            if (isAudioName(n)) importClip(f, false, true, index, dropX);
            return;
        }
        if (isImageName(n)) {
            addClipToTrackAt(f, 3.0, true, false, index);
        } else if (isVideoName(n)) {
            importClip(f, false, false, index);
        }
    }

    // превью места вставки на видео/аудио дорожке
    private void updateTrackDropPreview(TrackStrip strip, int x) {
        if (strip == null) return;
        List<Clip> l = strip.clips();
        double len = Math.max(MIN_CLIP, dropPrevLen);
        double vs = strip.viewStart();
        double vd = strip.viewDuration();
        if (strip == audioStrip && audioBank == 2) {
            // свободная дорожка 2: фантом там, куда бросили
            double[] place = audioFreePlace(null, strip.timeAtX(x), len);
            if (place == null) {
                strip.clearDropPreview();
                setNoDrop(cursorScreen());   // места нет — «нельзя» у курсора
                return;
            }
            if (place[0] < vs - 1e-6 || place[0] > vs + vd + 1e-6) {
                strip.clearDropPreview();
                setNoDrop(null);
                return;
            }
            strip.setDropPreview(place[0], place[1], false);
            setNoDrop(null);
            return;
        }
        int idx = strip.dropIndexAt(x);
        double tot = Math.max(timelineTotal(), MIN_CLIP);
        double at = idx >= l.size() ? trackTotal(l) : clipStart(l, l.get(idx));
        // только в видимой части дорожки — за границей обзора ничего не обещаем
        if (at < vs - 1e-6 || at > vs + vd + 1e-6) {
            strip.clearDropPreview();
            return;
        }
        // на аудиодорожке — всегда палка; на видео в конец — всегда фантом, даже если клип длиннее проекта
        boolean phantom = strip != audioStrip && idx >= l.size();
        strip.setDropPreview(at, at + len, !phantom);
    }

    private void importClip(final File f, final boolean photo, final boolean audio, final int index) {
        importClip(f, photo, audio, index, -1);
    }

    private void importClip(final File f, final boolean photo, final boolean audio, final int index,
                            final int dropX) {
        final String dir = resolveFfmpegDir();
        if (dir == null) return;
        Thread th = new Thread(() -> {
            final double dur = probeDuration(f, dir);
            SwingUtilities.invokeLater(() -> {
                if (dur <= 0) {
                    showNote(T("Import", "Импорт"),
                            T("Could not read file:", "Не удалось прочитать файл:")
                                    + "\n" + f.getName() + "\n\n" + lastProbeError, RED);
                    return;
                }
                addClipToTrackAt(f, dur, photo, audio, index, dropX);
            });
        });
        th.setDaemon(true);
        th.start();
    }

    private void importFile() {
        if (!projectOpen) return;   // сначала новый проект (Ctrl+N) или открыть существующий (Ctrl+O)
        File dir = new File(OUT_DIR);
        pickFile("Import",
                dir.exists() ? dir : new File(System.getProperty("user.home")),
                new FileNameExtensionFilter("Video / Audio / Image",
                        "mp4", "mkv", "mov", "webm", "avi",
                        "mp3", "wav", "m4a", "aac", "ogg", "flac", "opus",
                        "png", "jpg", "jpeg", "bmp", "gif"), false, false,
                f -> addFile(f));
    }

    private void addFile(final File f) {
        if (f == null || !f.isFile()) return;

        final String name = f.getName().toLowerCase(Locale.ROOT);
        final boolean photo = isImageName(name);
        final boolean audio = isAudioName(name);

        if (photo) {
            // фото по умолчанию — на дорожку наложения
            addOverlayMedia(f, -1);
            return;
        }

        final String dir = resolveFfmpegDir();
        if (dir == null) return;

        Thread th = new Thread(() -> {
            final double dur = probeDuration(f, dir);
            SwingUtilities.invokeLater(() -> {
                if (dur <= 0) {
                    showNote(T("Import", "Импорт"),
                            T("Could not read file:", "Не удалось прочитать файл:")
                                    + "\n" + f.getName() + "\n\n" + lastProbeError, RED);
                    return;
                }
                addClipToTrack(f, dur, false, audio);
            });
        });
        th.setDaemon(true);
        th.start();
    }

    private void addClipToTrack(File f, double dur, boolean photo, boolean audio) {
        addClipToTrackAt(f, dur, photo, audio, -1);
    }

    private void addClipToTrackAt(File f, double dur, boolean photo, boolean audio, int index) {
        addClipToTrackAt(f, dur, photo, audio, index, -1);
    }

    private void addClipToTrackAt(File f, double dur, boolean photo, boolean audio, int index, int dropX) {
        if (audio && audioBank == 2) {   // на второй аудиодорожке аудио не добавляем
            showNote(T("Audio track 2", "Аудиодорожка 2"),
                    T("Audio is not added to audio track 2.",
                            "На аудиодорожку 2 аудио не добавляется."), RED);
            return;
        }
        pushUndo();
        if (dur < MIN_CLIP) dur = MIN_CLIP;

        Clip c = new Clip(f.getName(), f, 0, dur);
        c.srcFile = f;
        c.srcStart = 0;
        c.srcEnd = dur;
        c.photo = photo;
        c.fileDur = dur;

        if (photo) {
            try {
                c.thumb = ImageIO.read(f);
                c.thumbTried = true;
            } catch (Exception ignored) {
            }
        }

        if (audio) {
            if (audioBank == 2) {
                // дорожка №2 свободная: ставим туда, куда бросили
                double want = (dropX >= 0 && audioStrip != null) ? audioStrip.timeAtX(dropX) : playheadAudio;
                double[] place = audioFreePlace(null, want, Math.max(MIN_CLIP, c.len()));
                if (place == null) {
                    // места нет — никаких окон, только «нельзя» у курсора
                    flashNoDrop();
                    return;
                }
                c.freePos = true;
                c.pos = place[0];
                audioClips.add(c);
                audioClips.sort((x1, x2) -> Double.compare(x1.pos, x2.pos));
            } else if (index >= 0 && index <= audioClips.size()) {
                // вставляем в место перехода — переход снимается
                if (index > 0) audioClips.get(index - 1).transitionAfter = false;
                audioClips.add(index, c);
            } else {
                audioClips.add(c);
            }
            activeTrack = 1;
            audioCollapsed = false;
            applyAudioCollapse();
        } else {
            if (index >= 0 && index <= videoClips.size()) {
                // вставляем в место перехода — переход снимается
                if (index > 0) videoClips.get(index - 1).transitionAfter = false;
                videoClips.add(index, c);
            } else {
                videoClips.add(c);
            }
            activeTrack = 0;
            ensureThumb(c);
        }

        if (!photo) ensureWav(c);
        if (!audio) applyAutoCropIfNeeded(c);   // вертикальный режим «обрезка» — сразу режем под 9:16
        refreshTimeline();
        if (photo) bakePhoto(c);
    }

    private double thumbTime(Clip c) {
        double t = c.start;
        if (c.fadeInApplied > 0) {
            double off = c.fadeInApplied * Math.max(0.01, c.speedApplied);
            double maxOff = Math.max(0, c.len() - MIN_CLIP);
            t = c.start + Math.min(off, maxOff);
        }
        return Math.max(0, t);
    }

    // РЕЗ БЛОКА ЛЮБЫМ СПОСОБОМ (X / Q / R / ручки дорожки / свап-обрезка) снимает
    // «Звук In / Звук Out» ЦЕЛИКОМ: фейд — эффект про края блока, после реза он
    // «переезжает» на чужие блоки и звучит там, где его не ставили
    private void clearFades(Clip c) {
        if (c == null) return;
        boolean changed = c.fadeInApplied != 0 || c.fadeOutApplied != 0
                || c.audioInApplied != 0 || c.audioOutApplied != 0;
        if (!changed) return;
        c.fadeInApplied = 0;
        c.fadeOutApplied = 0;
        c.audioInApplied = 0;
        c.audioOutApplied = 0;
        refreshTimeline();
        if (previewArea != null) previewArea.repaint();
    }

    private Image photoSource(Clip c) {
        if (c == null) return null;
        if (c.thumb != null) return c.thumb;
        try {
            File src = c.srcFile != null ? c.srcFile : c.file;
            if (src != null && src.isFile()) {
                c.thumb = ImageIO.read(src);
                return c.thumb;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // не больше двух «мелких» ffmpeg одновременно (превью, wav) — иначе загрузка проекта съедает все ядра
    private static final java.util.concurrent.Semaphore MINI_FFMPEG =
            new java.util.concurrent.Semaphore(2);

    // один кадр → PNG-байты; жёстко 1 поток на процесс
    private byte[] grabFrame(String dir, File file, double at) {
        return grabFrameCapped(dir, file, at, "scale=160:-2", 1);
    }

    // кадр через ffmpeg с потолком: 1–2 потока и не больше двух процессов сразу
    private byte[] grabFrameCapped(String dir, File file, double at, String vf, int threads) {
        boolean slot = false;
        try {
            // кадр превью (1280) — приоритетный: не ждёт в очереди за превьюшками и WAV
            boolean priority = vf != null && vf.contains("1280");
            if (!priority) {
                slot = MINI_FFMPEG.tryAcquire(10, java.util.concurrent.TimeUnit.SECONDS);
            }
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-threads");
            cmd.add(String.valueOf(Math.max(1, Math.min(threads, MAX_CORES))));
            cmd.add("-ss");
            cmd.add(fmtNum(at));
            cmd.add("-i");
            cmd.add(file.getAbsolutePath());
            cmd.add("-frames:v");
            cmd.add("1");
            cmd.add("-vf");
            cmd.add(vf);
            cmd.add("-f");
            cmd.add("image2pipe");
            cmd.add("-vcodec");
            cmd.add("mjpeg");
            cmd.add("-q:v");
            cmd.add("3");
            cmd.add("pipe:1");
            Process p = new ProcessBuilder(cmd).start();
            if (priority) liveStill = p;   // кадр на паузе — можно прервать новым скрабом
            new Thread(() -> {
                try {
                    p.getErrorStream().transferTo(OutputStream.nullOutputStream());
                } catch (Exception ignored) {
                }
            }).start();
            byte[] bytes = p.getInputStream().readAllBytes();
            p.waitFor();
            if (priority) liveStill = null;
            return bytes;
        } catch (Exception e) {
            return new byte[0];
        } finally {
            if (slot) MINI_FFMPEG.release();
        }
    }

    // иконка-превью обязана быть у КАЖДОГО блока видео/фото: undo, загрузка проекта
    // и снапшоты миниатюр не хранят — дорисовываем заново (звук и текст не трогаем)
    private void ensureAllThumbs() {
        for (Clip c : videoClips) {
            if (c.thumb == null && !c.thumbTried) ensureThumb(c);
        }
    }

    private void ensureThumb(Clip c) {
        if (c.thumb != null || c.thumbTried) return;
        c.thumbTried = true;

        if (c.photo && c.file != null) {
            try {
                c.thumb = ImageIO.read(c.srcFile != null ? c.srcFile : c.file);
            } catch (Exception ignored) {
            }
            finishPendingAutoCrop(c);   // размеры картинки теперь есть
            return;
        }

        final String dir = resolveFfmpegDir();
        if (dir == null || c.file == null) return;

        new Thread(() -> {
            try {
                byte[] bytes = grabFrame(dir, c.file, thumbTime(c));
                if (bytes.length > 0) {
                    final Image img = ImageIO.read(new ByteArrayInputStream(bytes));
                    SwingUtilities.invokeLater(() -> {
                        c.thumb = img;
                        finishPendingAutoCrop(c);   // размеры видео теперь есть
                        if (videoStrip != null) videoStrip.repaint();
                    });
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void ensureWav(Clip c) {
        if (c.photo || c.file == null) return;
        String key = wavKey(c);
        if (key.isEmpty()) return;
        if (wavCache.containsKey(key) || wavPending.contains(key)) return;
        wavPending.add(key);
        Thread th = new Thread(() -> {
            try {
                wavFor(c);
            } finally {
                wavPending.remove(key);
                // всё догрузилось — снимаем «(Загрузка…)» с имени проекта и отпускаем кнопки
                if (wavPending.isEmpty()) {
                    UI_LOCKED = false;
                    SwingUtilities.invokeLater(this::updateProjectLabel);
                }
            }
        });
        th.setDaemon(true);
        th.start();
    }

    private void prewarmAudio(double t) {
        prewarmList(videoClips, t);
        prewarmList(audioClips, t);
        prewarmList(audioBankOther, t);
    }

    private void prewarmList(List<Clip> list, double t) {
        for (Clip c : list) {
            if (c.photo || c.file == null || c.audioOff) continue;
            double s = clipStart(list, c);
            if (s >= t - 0.05 && s - t < 2.5) {
                ensureWav(c);
                // заранее открываем звук, чтобы старт блока не читал WAV в UI-потоке
                if (!playingAudio.containsKey(c)) openAudioAsync(c);
            }
        }
    }

    // открыть WAV в фоне и положить в «готовые»
    private void openAudioAsync(final Clip c) {
        if (audioOpening.contains(c) || readyAudio.containsKey(c) || playingAudio.containsKey(c)) return;
        File wav = wavCache.get(wavKey(c));
        if (wav == null || !wav.isFile()) return;   // ещё готовится через ensureWav
        audioOpening.add(c);
        Thread th = new Thread(() -> {
            javax.sound.sampled.Clip opened = null;
            try {
                javax.sound.sampled.AudioInputStream ais =
                        javax.sound.sampled.AudioSystem.getAudioInputStream(wav);
                opened = javax.sound.sampled.AudioSystem.getClip();
                opened.open(ais);
            } catch (Exception ignored) {
            }
            final javax.sound.sampled.Clip fin = opened;
            SwingUtilities.invokeLater(() -> {
                audioOpening.remove(c);
                if (fin == null) return;
                if (!videoClips.contains(c) && !audioClips.contains(c) && !audioBankOther.contains(c)) {
                    try {
                        fin.close();
                    } catch (Exception ignored) {
                    }
                    return;
                }
                if (playingAudio.containsKey(c)) {
                    try {
                        fin.close();
                    } catch (Exception ignored) {
                    }
                    return;
                }
                readyAudio.put(c, fin);
                while (readyAudio.size() > 3) {   // держим не больше трёх готовых
                    Clip old = readyAudio.keySet().iterator().next();
                    javax.sound.sampled.Clip oc = readyAudio.remove(old);
                    try {
                        if (oc != null) oc.close();
                    } catch (Exception ignored) {
                    }
                }
            });
        });
        th.setDaemon(true);
        th.start();
    }

    private String wavKey(Clip c) {
        if (c == null || c.file == null) return "";
        return c.file.getAbsolutePath() + "|" + fmtNum(c.start) + "|" + fmtNum(c.len())
                + "|" + fmtNum(c.audioInApplied) + "|" + fmtNum(c.audioOutApplied)
                + "|" + fmtNum(c.volApplied);
    }

    private File wavFor(Clip c) {
        if (c.file == null || c.photo) return null;
        String key = wavKey(c);
        File cached = wavCache.get(key);
        if (cached != null && cached.isFile()) return cached;

        String dir = ffmpegDir;
        if (dir == null) return null;

        File audioDir = new File(DIR_AUDIO);
        audioDir.mkdirs();

        File out = new File(audioDir,
                "audio_" + Math.abs(key.hashCode()) + ".wav");
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-ss");
            cmd.add(fmtNum(audioFileOffset(c)));
            cmd.add("-t");
            cmd.add(fmtNum(Math.max(MIN_CLIP, c.len())));
            cmd.add("-i");
            cmd.add(c.file.getAbsolutePath());

            // фейды «Звук In/Out» слышны уже в превью
            double wavLen = Math.max(MIN_CLIP, c.len());
            double wIn = Math.min(Math.max(0, c.audioInApplied), wavLen);
            double wOut = Math.min(Math.max(0, c.audioOutApplied), wavLen);
            if (wIn > 0 || wOut > 0) {
                StringBuilder waf = new StringBuilder();
                if (wIn > 0) {
                    waf.append("afade=t=in:st=0:d=").append(fmtNum(wIn));
                }
                if (wOut > 0) {
                    if (waf.length() > 0) waf.append(',');
                    waf.append("afade=t=out:st=").append(fmtNum(Math.max(0, wavLen - wOut)))
                            .append(":d=").append(fmtNum(wOut));
                }
                cmd.add("-af");
                cmd.add(waf.toString());
            }

            cmd.add("-vn");
            cmd.add("-ac");
            cmd.add("2");
            cmd.add("-ar");
            cmd.add("44100");
            cmd.add("-threads");
            cmd.add("2");
            cmd.add("-f");
            cmd.add("wav");
            cmd.add(out.getAbsolutePath());

            // звук качаем не больше двух раз одновременно — иначе загрузка проекта ест все ядра
            boolean slot = MINI_FFMPEG.tryAcquire(10, java.util.concurrent.TimeUnit.SECONDS);
            String err;
            try {
                err = runFfmpeg(cmd);
            } finally {
                if (slot) MINI_FFMPEG.release();
            }
            if (err != null || !out.isFile() || out.length() < 2000) return null;

            wavCache.put(key, out);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private void syncAudio(double t) {
        for (Clip c : videoClips) syncClipAudio(videoClips, c, t);
        for (Clip c : audioClips) syncClipAudio(audioClips, c, t);
        // скрытый набор аудиодорожки слышно всегда — как и открытый
        for (Clip c : audioBankOther) syncClipAudio(audioBankOther, c, t);
        muteRemovedAudio();
    }

    // звук блоков, которых больше нет в проекте, должен замолчать сразу,
    // а не доигрывать до конца файла
    private void muteRemovedAudio() {
        for (Clip c : new ArrayList<>(playingAudio.keySet())) {
            if (videoClips.contains(c) || audioClips.contains(c) || audioBankOther.contains(c)) continue;
            javax.sound.sampled.Clip ac = playingAudio.remove(c);
            if (ac == null) continue;
            try {
                ac.stop();
                ac.close();
            } catch (Exception ignored) {
            }
        }
        for (Clip c : new ArrayList<>(readyAudio.keySet())) {
            if (videoClips.contains(c) || audioClips.contains(c) || audioBankOther.contains(c)) continue;
            javax.sound.sampled.Clip ac = readyAudio.remove(c);
            try {
                if (ac != null) ac.close();
            } catch (Exception ignored) {
            }
        }
    }

    // ==================== звук медиа-наложения (видео) ====================
    private final Map<TextClip, javax.sound.sampled.Clip> overlayAudio = new HashMap<>();
    private final Set<String> overlayAudioPending = new HashSet<>();
    private final Map<String, File> overlayWavCache = new HashMap<>();

    private String overlayWavKey(TextClip tc) {
        if (tc == null || tc.image == null || !tc.videoOverlay) return "";
        return tc.image.getAbsolutePath() + "|" + fmtNum(tc.len()) + "|" + fmtNum(tc.volApplied)
                + "|" + fmtNum(tc.audioIn) + "|" + fmtNum(tc.audioOut)
                + "|" + fmtNum(tc.speedApplied);
    }

    private File overlayWavFor(TextClip tc) {
        String key = overlayWavKey(tc);
        if (key.isEmpty()) return null;
        File cached = overlayWavCache.get(key);
        if (cached != null && cached.isFile()) return cached;
        String dir = ffmpegDir;
        if (dir == null) return null;
        File audioDir = new File(DIR_AUDIO);
        audioDir.mkdirs();
        File out = new File(audioDir, "ov_" + Math.abs(key.hashCode()) + ".wav");
        if (out.isFile() && out.length() > 2000) {
            overlayWavCache.put(key, out);
            return out;
        }
        try {
            double len = Math.max(MIN_CLIP, tc.len());
            List<String> cmd = new ArrayList<>();
            cmd.add(exe(dir, "ffmpeg"));
            cmd.add("-y");
            cmd.add("-v");
            cmd.add("error");
            cmd.add("-t");
            cmd.add(fmtNum(len));
            cmd.add("-i");
            cmd.add(tc.image.getAbsolutePath());
            StringBuilder af = new StringBuilder();
            if (Math.abs(tc.speedApplied - 1.0) > 0.001) {
                af.append(atempoChain(Math.max(0.01, tc.speedApplied)).substring(1));
                af.append(",");
            }
            af.append("volume=").append(fmtNum(Math.max(0, tc.volApplied)));
            double fIn = Math.min(Math.max(0, tc.audioIn), len);
            double fOut = Math.min(Math.max(0, tc.audioOut), len);
            if (fIn > 0) af.append(",afade=t=in:st=0:d=").append(fmtNum(fIn));
            if (fOut > 0) {
                af.append(",afade=t=out:st=").append(fmtNum(Math.max(0, len - fOut)))
                        .append(":d=").append(fmtNum(fOut));
            }
            cmd.add("-af");
            cmd.add(af.toString());
            cmd.add("-vn");
            cmd.add("-ac");
            cmd.add("2");
            cmd.add("-ar");
            cmd.add("44100");
            cmd.add("-threads");
            cmd.add("2");
            cmd.add("-f");
            cmd.add("wav");
            cmd.add(out.getAbsolutePath());
            boolean slot = MINI_FFMPEG.tryAcquire(10, java.util.concurrent.TimeUnit.SECONDS);
            String err;
            try {
                err = runFfmpeg(cmd);
            } finally {
                if (slot) MINI_FFMPEG.release();
            }
            if (err != null || !out.isFile() || out.length() < 2000) return null;
            overlayWavCache.put(key, out);
            return out;
        } catch (Exception e) {
            return null;
        }
    }

    private void ensureOverlayWav(final TextClip tc) {
        String key = overlayWavKey(tc);
        if (key.isEmpty()) return;
        if (overlayWavCache.containsKey(key) || overlayAudioPending.contains(key)) return;
        overlayAudioPending.add(key);
        Thread th = new Thread(() -> {
            try {
                overlayWavFor(tc);
            } finally {
                overlayAudioPending.remove(key);
            }
        });
        th.setDaemon(true);
        th.start();
    }

    // держим звук наложения в синхроне с плейхедом
    private void syncOverlayAudio(double t) {
        for (TextClip tc : new ArrayList<>(overlayAudio.keySet())) {
            boolean on = overlayClips.contains(tc) && tc.isVideo() && !tc.audioOff
                    && t >= tc.start && t < tc.end;
            if (!on) {
                javax.sound.sampled.Clip ac = overlayAudio.remove(tc);
                if (ac != null) {
                    try {
                        ac.stop();
                        ac.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        for (TextClip tc : overlayClips) {
            if (!tc.isVideo() || tc.audioOff || tc.image == null) continue;
            if (t < tc.start || t >= tc.end) continue;
            if (overlayAudio.containsKey(tc)) continue;
            File wav = overlayWavCache.get(overlayWavKey(tc));
            if (wav == null || !wav.isFile()) {
                ensureOverlayWav(tc);
                continue;
            }
            try {
                javax.sound.sampled.AudioInputStream ais =
                        javax.sound.sampled.AudioSystem.getAudioInputStream(wav);
                javax.sound.sampled.Clip ac = javax.sound.sampled.AudioSystem.getClip();
                ac.open(ais);
                long micros = (long) Math.max(0, (t - tc.start) * 1_000_000L);
                if (micros < ac.getMicrosecondLength()) {
                    ac.setMicrosecondPosition(micros);
                    ac.start();
                    overlayAudio.put(tc, ac);
                } else {
                    ac.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void stopOverlayAudio() {
        for (javax.sound.sampled.Clip ac : overlayAudio.values()) {
            try {
                ac.stop();
                ac.close();
            } catch (Exception ignored) {
            }
        }
        overlayAudio.clear();
    }

    private void syncClipAudio(List<Clip> list, Clip c, double t) {        double s = clipStart(list, c);
        double e = s + c.len();
        boolean active = t >= s && t < e && !c.audioOff && !c.photo && c.file != null;

        javax.sound.sampled.Clip ac = playingAudio.get(c);

        if (active && ac == null) {
            // уже открыт заранее — стартуем мгновенно, без чтения WAV в UI-потоке
            javax.sound.sampled.Clip ready = readyAudio.remove(c);
            if (ready != null) {
                long micros = (long) Math.max(0, (t - s) * 1_000_000L);
                try {
                    if (micros < ready.getMicrosecondLength()) {
                        ready.setMicrosecondPosition(micros);
                        ready.start();
                        playingAudio.put(c, ready);
                    } else {
                        ready.close();
                    }
                } catch (Exception ignored) {
                }
                return;
            }
            File wav = wavCache.get(wavKey(c));
            if (wav == null || !wav.isFile()) {
                ensureWav(c);
                return;
            }
            try {
                javax.sound.sampled.AudioInputStream ais =
                        javax.sound.sampled.AudioSystem.getAudioInputStream(wav);
                ac = javax.sound.sampled.AudioSystem.getClip();
                ac.open(ais);
                long micros = (long) Math.max(0, (t - s) * 1_000_000L);
                if (micros < ac.getMicrosecondLength()) {
                    ac.setMicrosecondPosition(micros);
                    ac.start();
                    playingAudio.put(c, ac);
                } else {
                    ac.close();
                }
            } catch (Exception ignored) {
            }
        } else if (!active && ac != null) {
            try {
                ac.stop();
                ac.close();
            } catch (Exception ignored) {
            }
            playingAudio.remove(c);
        }
    }

    // переставить звук на новое время без полного стопа: играющие клипы прыгают по позиции
    private void seekAudio(double t) {
        for (Clip c : new ArrayList<>(playingAudio.keySet())) {
            javax.sound.sampled.Clip ac = playingAudio.get(c);
            if (ac == null) continue;
            List<Clip> list = videoClips.contains(c) ? videoClips : audioClips;
            double s = clipStart(list, c);
            double e = s + c.len();
            if (t < s || t >= e) {
                try {
                    ac.stop();
                    ac.close();
                } catch (Exception ignored) {
                }
                playingAudio.remove(c);
                continue;
            }
            long micros = (long) Math.max(0, (t - s) * 1_000_000L);
            try {
                if (micros < ac.getMicrosecondLength()) {
                    ac.setMicrosecondPosition(micros);
                    if (!ac.isRunning()) ac.start();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void stopAudio() {
        stopOverlayAudio();
        for (javax.sound.sampled.Clip ac : playingAudio.values()) {
            try {
                ac.stop();
                ac.close();
            } catch (Exception ignored) {
            }
        }
        playingAudio.clear();
        for (javax.sound.sampled.Clip ac : readyAudio.values()) {
            try {
                ac.close();
            } catch (Exception ignored) {
            }
        }
        readyAudio.clear();
    }

    private void requestFrameThrottled(double t) {
        long now = System.currentTimeMillis();
        boolean urgent = !playing && now < frameUrgentUntil;
        if (!urgent && now - lastFrameRequest < 40) return;
        lastFrameRequest = now;
        requestFrame(t);
    }

    private final List<Image> scrubFrames = new ArrayList<>();
    private double scrubFrom = -1;
    private volatile boolean scrubBusy = false;
    private int scrubGen = 0;

    // после любой правки таймлайна кеш кадров больше не соответствует проекту —
    // иначе на паузе показываются кадры из старых мест
    private void invalidateScrub() {
        scrubGen++;
        scrubFrom = -1;
        scrubFrames.clear();
    }
    private static final int SCRUB_W = 640;
    private static final int SCRUB_H = 360;
    private static final double SCRUB_STEP = 0.1;
    private static final double SCRUB_SPAN = 2.5;
    private Image scrubFrame(double t) {
        if (scrubFrom < 0 || scrubFrames.isEmpty()) return null;
        double local = t - scrubFrom;
        if (local < -0.05 || local > scrubFrames.size() * SCRUB_STEP) return null;
        int idx = (int) Math.round(local / SCRUB_STEP);
        idx = Math.max(0, Math.min(scrubFrames.size() - 1, idx));
        return scrubFrames.get(idx);
    }

    private void fillScrubCache(final double t) {
        if (scrubBusy) return;
        if (cropUiRaw()) return;   // в ручной обрезке показываем сырой кадр, скраб-кэш не нужен
        final double from = Math.max(0, t - 0.5);
        final int gen = scrubGen;
        scrubBusy = true;
        final int sw = scrubW(), sh = scrubH();
        Thread th = new Thread(() -> {
            List<Image> frames = new ArrayList<>();
            try {
                String dir = resolveFfmpegDir();
                Clip c = clipAt(videoClips, from + 0.05);
                if (dir != null && c != null && !c.photo && c.file != null) {
                    File pxy = proxyFor(c);
                    List<String> cmd = new ArrayList<>();
                    cmd.add(exe(dir, "ffmpeg"));
                    cmd.add("-v");
                    cmd.add("error");
                    cmd.add("-ss");
                    cmd.add(fmtNum(pxy != null
                            ? Math.max(0, from - clipStart(videoClips, c))
                            : Math.max(0, c.start + (from - clipStart(videoClips, c)))));
                    cmd.add("-t");
                    cmd.add(fmtNum(SCRUB_SPAN));
                    cmd.add("-i");
                    cmd.add(pxy != null ? pxy.getAbsolutePath() : c.file.getAbsolutePath());
                    cmd.add("-vf");
                    cmd.add("fps=10," + frameVf(sw, sh, c, pxy != null));
                    cmd.add("-f");
                    cmd.add("rawvideo");
                    cmd.add("-pix_fmt");
                    cmd.add("bgr24");
                    cmd.add("pipe:1");

                    ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
                    pb.redirectError(ProcessBuilder.Redirect.DISCARD);
                    Process p = pb.start();
                    InputStream in = p.getInputStream();
                    byte[] buf = new byte[sw * sh * 3];
                    while (true) {
                        int off = 0;
                        while (off < buf.length) {
                            int r = in.read(buf, off, buf.length - off);
                            if (r < 0) break;
                            off += r;
                        }
                        if (off < buf.length) break;
                        BufferedImage img = new BufferedImage(sw, sh,
                                BufferedImage.TYPE_3BYTE_BGR);
                        byte[] data = ((java.awt.image.DataBufferByte)
                                img.getRaster().getDataBuffer()).getData();
                        System.arraycopy(buf, 0, data, 0, buf.length);
                        frames.add(img);
                    }
                    p.destroy();
                }
            } catch (Exception ignored) {
            } finally {
                scrubBusy = false;
                final List<Image> done = frames;
                final double fromDone = from;
                SwingUtilities.invokeLater(() -> {
                    if (gen != scrubGen) return;   // таймлайн успел измениться — кадры устарели
                    scrubFrames.clear();
                    scrubFrames.addAll(done);
                    scrubFrom = fromDone;
                    if (previewFrame == null && !playing) {
                        Image f = scrubFrame(activePlayhead());
                        if (f != null) {
                            previewFrame = f;
                            previewFrameCanvas = true;   // скраб-кадр — готовый кадр проекта
                            if (previewArea != null) previewArea.repaint();
                        }
                    }
                });
            }
        });
        th.setDaemon(true);
        th.start();
    }

    private void requestFrame(double t) {
        if (ffmpegDir == null) return;

        Image cached = cropUiRaw() ? null : scrubFrame(t);
        if (cached != null) {
            previewFrame = cached;
            previewFrameCanvas = true;   // скраб-кадр — готовый кадр проекта
            frameFresh = true;
            if (previewArea != null) previewArea.repaint();
            if (t < scrubFrom + 0.5 || t > scrubFrom + SCRUB_SPAN - 0.5) fillScrubCache(t);
            scheduleSharp(t);
            return;
        }
        fillScrubCache(t);
        grabStill(t);
    }

    private Timer sharpTimer = null;

    private void scheduleSharp(final double t) {
        if (sharpTimer != null) sharpTimer.stop();
        sharpTimer = new Timer(220, e -> {
            sharpTimer.stop();
            if (playing) return;
            if (Math.abs(activePlayhead() - t) < 0.02) grabStill(t);
        });
        sharpTimer.setRepeats(false);
        sharpTimer.start();
    }

    private volatile boolean grabFrameCanvas = false;   // последний кадр grabFrame — готовый кадр проекта (прокси)

    private void grabStill(double t) {
        // авто-обрезка ещё не знает размеров видео — держим текущий кадр (микро-фриз),
        // иначе на секунду видна неправильная обрезка
        Clip pending = clipAt(videoClips, t);
        if (pending != null && pending.autoCropPending
                && System.currentTimeMillis() - pending.autoCropAt < 2500) return;
        frameTarget = t;
        if (frameBusy) {
            // тянут плейхед: недочитанный кадр не ждём — убиваем ffmpeg,
            // цикл ниже сразу возьмёт новый target
            Process p = liveStill;
            if (p != null) {
                try {
                    p.destroy();
                } catch (Exception ignored) {
                }
            }
            return;
        }
        frameBusy = true;

        // режим ручной обрезки — сырой кадр источника, иначе — кадр проекта
        final boolean rawUi = cropUiRaw();
        Thread th = new Thread(() -> {
            try {
                while (true) {
                    double target = frameTarget;
                    Image img = grabFrame(target, rawUi);
                    if (Math.abs(frameTarget - target) < 0.0001) {
                        final Image frame = img;
                        final boolean canvas = grabFrameCanvas;
                        SwingUtilities.invokeLater(() -> {
                            if (frame != null) {   // пустотой старый кадр не стираем
                                previewFrame = frame;
                                previewFrameCanvas = canvas;
                            }
                            if (frame != null && !looksBlack(frame)) {
                                lastGoodFrame = frame;
                                lastGoodFrameCanvas = canvas;
                            }
                            frameFresh = true;
                            if (previewArea != null) {
                                previewArea.revalidate();
                                previewArea.repaint();
                            }
                        });
                        break;
                    }
                }
            } finally {
                frameBusy = false;
            }
        });
        th.setDaemon(true);
        th.start();
    }

    private Image grabFrame(double t, boolean raw) {
        grabFrameCanvas = false;
        Clip c = clipAt(videoClips, t);
        if (c == null) return null;

        if (c.photo) {
            if (c.thumb == null && c.file != null) {
                try {
                    c.thumb = ImageIO.read(c.file);
                } catch (Exception ignored) {
                }
            }
            return c.thumb;
        }

        String dir = ffmpegDir;
        if (dir == null || c.file == null) return null;

        double local = t - clipStart(videoClips, c);
        double src = c.start + local;
        File file = c.file;
        // в ручной обрезке прокси не берём: нужен сырой кадр источника
        File proxy = raw ? null : proxyFor(c);
        if (proxy != null) {
            file = proxy;          // кадр на паузе тоже берём из прокси — быстрее скраб
            src = Math.max(0, local);
        }
        grabFrameCanvas = proxy != null;
        String vf = proxy != null
                ? "scale=" + previewW() + ":" + previewH() + ",setsar=1"
                : "scale=" + previewW() + ":" + previewH()
                + ":force_original_aspect_ratio=decrease:force_divisible_by=2";

        // один повтор: на первом заходе ffmpeg иногда отдаёт пустой кадр
        for (int attempt = 0; attempt < 2; attempt++) {
            if (Math.abs(frameTarget - t) > 0.0001) return null;   // кадр уже не нужен
            try {
                byte[] bytes = grabFrameCapped(dir, file, src, vf, 2);
                if (bytes.length > 0) {
                    Image img = ImageIO.read(new ByteArrayInputStream(bytes));
                    if (img != null) return img;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    class PreviewStream {
        private int W = 1280;   // размер кадра потока — под формат проекта (ставится в start)
        private int H = 720;

        private Process proc;
        private Thread reader;
        private volatile boolean running;
        private volatile BufferedImage frame;
        private volatile Clip clip;
        private volatile long lastFrameMs = 0;
        private BufferedImage lastSeen;
        private double from = -1, to = -1;   // с какими границами запущен поток

        boolean isFor(Clip c) {
            // границы тоже часть «своего» блока: после обрезки поток надо поднять заново,
            // иначе он дочитывает старый кусок, молчит и плей встаёт на паузу
            return running && clip == c && from == c.srcStart && to == c.srcEnd;
        }

        Clip curClip() {
            return clip;
        }

        void start(Clip c, double local) {
            stop();
            if (c == null || c.photo || c.file == null) return;

            String dir = ffmpegDir;
            if (dir == null) return;

            clip = c;
            from = c.srcStart;
            to = c.srcEnd;
            running = true;
            lastSeen = null;
            lastFrameMs = System.currentTimeMillis();
            File proxy = proxyFor(c);   // есть прокси — играем его, а не исходник
            final int fw = previewW(), fh = previewH();
            W = fw;
            H = fh;
            String vf;
            if (proxy != null) {
                vf = "scale=" + fw + ":" + fh + ",setsar=1,fps=30";
            } else {
                StringBuilder b = new StringBuilder();
                if (croppedClip(c)) b.append(cropFilter(c)).append(',');
                b.append("scale=").append(fw).append(":").append(fh)
                        .append(":force_original_aspect_ratio=decrease:force_divisible_by=2,")
                        .append("pad=").append(fw).append(":").append(fh)
                        .append(":(ow-iw)/2:(oh-ih)/2:color=").append(PREVIEW_PAD)
                        .append(",setsar=1,fps=30");
                vf = b.toString();
            }

            try {
                List<String> cmd = new ArrayList<>();
                cmd.add(exe(dir, "ffmpeg"));
                cmd.add("-re");
                cmd.add("-ss");
                cmd.add(fmtNum(proxy != null ? Math.max(0, local) : c.start + local));
                cmd.add("-i");
                cmd.add(proxy != null ? proxy.getAbsolutePath() : c.file.getAbsolutePath());
                cmd.add("-t");
                cmd.add(fmtNum(Math.max(MIN_CLIP, c.len() - local)));
                cmd.add("-vf");
                cmd.add(vf);
                cmd.add("-threads");
                cmd.add(String.valueOf(Math.max(2, WORK_CORES)));
                cmd.add("-f");
                cmd.add("rawvideo");
                cmd.add("-pix_fmt");
                cmd.add("bgr24");
                cmd.add("pipe:1");

                ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
                pb.redirectError(ProcessBuilder.Redirect.DISCARD);
                proc = pb.start();

                final InputStream in = proc.getInputStream();
                reader = new Thread(() -> {
                    byte[] buf = new byte[fw * fh * 3];
                    // три буфера по кругу — ни одной аллокации на кадр
                    BufferedImage[] pool = new BufferedImage[]{
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR),
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR),
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR)};
                    int pi = 0;
                    try {
                        while (running) {
                            int off = 0;
                            while (off < buf.length && running) {
                                int r = in.read(buf, off, buf.length - off);
                                if (r < 0) {
                                    running = false;
                                    break;
                                }
                                off += r;
                            }
                            if (off < buf.length) break;

                            BufferedImage img = pool[pi];
                            pi = (pi + 1) % pool.length;
                            byte[] data = ((java.awt.image.DataBufferByte)
                                    img.getRaster().getDataBuffer()).getData();
                            System.arraycopy(buf, 0, data, 0, buf.length);
                            frame = img;
                        }
                    } catch (Exception ignored) {
                    }
                });
                reader.setDaemon(true);
                reader.start();
            } catch (Exception e) {
                running = false;
            }
        }

        BufferedImage take() {
            BufferedImage f = frame;
            if (f != lastSeen) {   // пришёл новый кадр — отмечаем время
                lastSeen = f;
                if (f != null) lastFrameMs = System.currentTimeMillis();
            }
            return f;
        }

        // сколько миллисекунд поток молчит: сложная сцена не успевает за плеем
        long silentMs() {
            long t = lastFrameMs;
            return t <= 0 ? 0 : System.currentTimeMillis() - t;
        }

        void stop() {
            running = false;
            if (proc != null) {
                try {
                    proc.destroyForcibly();
                } catch (Exception ignored) {
                }
                proc = null;
            }
            reader = null;
            frame = null;
            clip = null;
        }
    }

    class OverlayVideoStream {
        private Process proc;
        private Thread reader;
        private volatile boolean running;
        private volatile BufferedImage frame;
        private volatile TextClip clip;
        private volatile double startLocal = -1;
        private volatile long startNanos = 0;
        private volatile int ow = 480, oh = 270;

        boolean isFor(TextClip c) {
            return running && clip == c;
        }

        // кадр видео-наложения во время плея: поток идёт сам, перезапуск — только при реальном seek
        Image frameFor(TextClip c, double local) {
            if (c == null) return null;
            if (c != clip || !running) {
                start(c, local);
                return frame;
            }
            double elapsed = (System.nanoTime() - startNanos) / 1_000_000_000.0;
            double expected = startLocal + elapsed;
            // уехали от реального времени больше чем на полсекунды — это seek, а не дрейф
            if (Math.abs(local - expected) > 0.45) start(c, local);
            return frame;
        }

        void start(TextClip c, double local) {
            BufferedImage keep = (c == clip) ? frame : null;
            stop();
            frame = keep;
            if (c == null || !c.videoOverlay || c.image == null) return;
            String dir = ffmpegDir;
            if (dir == null) return;

            double aspect = (c.vidW > 0 && c.vidH > 0) ? c.vidW / c.vidH : 16.0 / 9.0;
            ow = 480;
            oh = Math.max(2, (int) Math.round(480 / aspect));
            if (oh > 480) {
                oh = 480;
                ow = Math.max(2, (int) Math.round(480 * aspect));
            }
            ow = Math.max(2, ow & ~1);
            oh = Math.max(2, oh & ~1);

            clip = c;
            startLocal = local;
            startNanos = System.nanoTime();
            running = true;

            try {
                File proxy = proxyFor(c);   // видео-наложение тоже играем с прокси
                List<String> cmd = new ArrayList<>();
                cmd.add(exe(dir, "ffmpeg"));
                cmd.add("-re");
                cmd.add("-stream_loop");
                cmd.add("-1");
                cmd.add("-ss");
                cmd.add(fmtNum(Math.max(0, local)));
                cmd.add("-i");
                cmd.add(proxy != null ? proxy.getAbsolutePath() : c.image.getAbsolutePath());
                cmd.add("-vf");
                // pad обязателен: без него ffmpeg может выдать 478x270 вместо 480x270,
                // и тогда байты кадра сдвигаются — картинка «плывёт» и двоится на плеере
                cmd.add("scale=" + ow + ":" + oh + ":force_original_aspect_ratio=decrease,"
                        + "pad=" + ow + ":" + oh + ":(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30");
                cmd.add("-threads");
                cmd.add("2");   // маленький кадр — две потока хватает, CPU остаётся основному видео
                cmd.add("-f");
                cmd.add("rawvideo");
                cmd.add("-pix_fmt");
                cmd.add("bgr24");
                cmd.add("pipe:1");

                ProcessBuilder pb = new ProcessBuilder(withThreadLimit(cmd));
                pb.redirectError(ProcessBuilder.Redirect.DISCARD);
                proc = pb.start();

                final InputStream in = proc.getInputStream();
                final int fw = ow, fh = oh;
                reader = new Thread(() -> {
                    byte[] buf = new byte[fw * fh * 3];
                    // три буфера по кругу: никаких аллокаций на каждый кадр (меньше GC — меньше рывков)
                    BufferedImage[] pool = new BufferedImage[]{
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR),
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR),
                            new BufferedImage(fw, fh, BufferedImage.TYPE_3BYTE_BGR)};
                    int pi = 0;
                    try {
                        while (running) {
                            int off = 0;
                            while (off < buf.length && running) {
                                int r = in.read(buf, off, buf.length - off);
                                if (r < 0) {
                                    running = false;
                                    break;
                                }
                                off += r;
                            }
                            if (off < buf.length) break;

                            BufferedImage img = pool[pi];
                            pi = (pi + 1) % pool.length;
                            byte[] data = ((java.awt.image.DataBufferByte)
                                    img.getRaster().getDataBuffer()).getData();
                            System.arraycopy(buf, 0, data, 0, buf.length);
                            frame = img;
                        }
                    } catch (Exception ignored) {
                    }
                });
                reader.setDaemon(true);
                reader.start();
            } catch (Exception e) {
                running = false;
            }
        }

        void stop() {
            running = false;
            if (proc != null) {
                try {
                    proc.destroyForcibly();
                } catch (Exception ignored) {
                }
                proc = null;
            }
            reader = null;
            clip = null;
            startLocal = -1;
        }
    }

    private String resolveFfmpegDir() {
        if (ffmpegDir != null) return ffmpegDir;

        String saved = readSavedFfmpeg();
        if (saved != null && hasFfmpeg(saved)) {
            ffmpegDir = saved;
            return saved;
        }

        if (commandWorks("ffprobe")) {
            ffmpegDir = "";
            return "";
        }

        String[] candidates = {
                "C:\\ffmpeg\\bin",
                "C:\\Program Files\\ffmpeg\\bin",
                "C:\\Program Files (x86)\\ffmpeg\\bin",
                new File(System.getProperty("user.home"), "ffmpeg" + File.separator + "bin")
                        .getAbsolutePath(),
                new File(System.getProperty("user.home"),
                        "Downloads" + File.separator + "ffmpeg" + File.separator + "bin")
                        .getAbsolutePath(),
                new File(APP_DIR, "ffmpeg" + File.separator + "bin").getAbsolutePath(),
                APP_DIR + "\\ffmpeg\\bin"
        };

        for (String cand : candidates) {
            if (hasFfmpeg(cand)) {
                ffmpegDir = cand;
                saveFfmpeg(cand);
                return cand;
            }
        }

        try {
            File jar = new File(ZimCut.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File base = jar.isFile() ? jar.getParentFile() : jar;
            String[] rel = {"ffmpeg\\bin", "ffmpeg", "bin"};
            for (String r : rel) {
                File d = new File(base, r);
                if (hasFfmpeg(d.getAbsolutePath())) {
                    ffmpegDir = d.getAbsolutePath();
                    saveFfmpeg(ffmpegDir);
                    return ffmpegDir;
                }
            }
        } catch (Exception ignored) {
        }

        // ffmpeg не найден — открываем наш выбор папки (немодально); после выбора действие можно повторить
        pickFile("Select ffmpeg.exe or the bin folder with ffmpeg", null, null, false, true, sel -> {
            String dir = sel.isDirectory() ? sel.getAbsolutePath()
                    : sel.getParentFile().getAbsolutePath();
            if (hasFfmpeg(dir)) {
                ffmpegDir = dir;
                saveFfmpeg(dir);
            } else {
                showNote("ffmpeg",
                        T("This folder has no ffmpeg.exe / ffprobe.exe.",
                                "В этой папке нет ffmpeg.exe / ffprobe.exe."), RED);
            }
        });

        return null;
    }

    private boolean hasFfmpeg(String dir) {
        if (dir == null || dir.isEmpty()) return false;
        return new File(dir, "ffmpeg.exe").isFile() && new File(dir, "ffprobe.exe").isFile();
    }

    private boolean commandWorks(String cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd, "-version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            p.getInputStream().readAllBytes();
            return p.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private File settingsFile() {
        // настройки живут только в %APPDATA%\ZimCut\Config — в Videos\ZimCut ничего системного
        File dir = new File(DIR_CONFIG);
        dir.mkdirs();
        return new File(dir, "ffmpeg-path.txt");
    }

    private String readSavedFfmpeg() {
        try {
            File f = settingsFile();
            if (!f.isFile()) return null;
            String s = Files.readString(f.toPath(), StandardCharsets.UTF_8).trim();
            return s.isEmpty() ? null : s;
        } catch (Exception e) {
            return null;
        }
    }

    private void saveFfmpeg(String dir) {
        try {
            Files.writeString(settingsFile().toPath(), dir, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private String exe(String dir, String name) {
        if (dir == null || dir.isEmpty()) return name;
        return new File(dir, name + ".exe").getAbsolutePath();
    }

    private double probeDuration(File f, String dir) {
        lastProbeError = "";
        try {
            ProcessBuilder pb = new ProcessBuilder(exe(dir, "ffprobe"), "-v", "error",
                    "-show_entries", "format=duration",
                    "-of", "default=nw=1:nk=1",
                    f.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            p.waitFor();
            if (out.isEmpty()) {
                lastProbeError = "ffprobe returned an empty response.";
                return -1;
            }
            String first = out.split("\\s+")[0];
            return Double.parseDouble(first);
        } catch (Exception e) {
            lastProbeError = e.getMessage() == null ? e.toString() : e.getMessage();
            return -1;
        }
    }

    private double fileDuration(Clip c) {
        if (c == null || c.file == null || c.photo) return 0;
        if (c.fileDur > 0) return c.fileDur;
        String dir = resolveFfmpegDir();
        if (dir == null) return 0;
        double d = probeDuration(c.file, dir);
        if (d > 0) c.fileDur = d;
        return d > 0 ? d : 0;
    }

    private double trackTotal(List<Clip> list) {
        double t = 0;
        for (Clip c : list) {
            if (c.freePos) t = Math.max(t, Math.max(0, c.pos) + c.len());
            else t += c.slot();
        }
        return t;
    }

    // докуда вообще может стоять белая палочка на аудиодорожке:
    // набор 1 — конец последнего блока дорожки, набор 2 — конец проекта в целом
    private double audioPlayheadMax() {
        if (audioFreeBank()) return Math.max(trackTotal(audioClips), timelineTotal());
        return Math.max(0, trackTotal(audioClips));
    }

    // --- аудиодорожка №2: свободная раскладка (как у наложений) ---
    private boolean audioFreeBank() {
        return audioBank == 2;
    }

    // правило дорожек: №1 клеит блоки стык в стык, №2 живёт по своей позиции pos.
    // Флаги доводим до правды перед рендером и переключением набора: блок мог
    // приехать из другого набора, из записи или из эффекта — и тогда рендер
    // ставил его в конец дорожки, а не туда, где он стоит на таймлайне
    private void normalizeFreeBank() {
        List<Clip> free = audioFreeBank() ? audioClips : audioBankOther;
        List<Clip> seq = audioFreeBank() ? audioBankOther : audioClips;
        for (Clip c : seq) {
            c.freePos = false;
            c.pos = -1;
        }
        double acc = 0;
        for (Clip c : free) {
            c.freePos = true;
            if (c.pos < 0) c.pos = acc;
            acc = Math.max(acc, c.pos + c.len());
        }
        free.sort((x1, x2) -> Double.compare(x1.pos, x2.pos));
    }

    // конец проекта без учёта аудио — дальше этого блокам и записи нельзя
    private double projectEndNoAudio() {
        double t = trackTotal(videoClips);
        for (TextClip o : overlayClips) {
            if (o.end > t) t = o.end;
        }
        return t;
    }

    private double audioFreeLimit() {
        double v = projectEndNoAudio();
        if (v > 0.05) return v;
        return Math.max(timelineTotal(), 60.0);   // видео нет — дорожка сама задаёт предел
    }

    private boolean audioOverlaps(Clip except, double s, double e) {
        for (Clip c : audioClips) {
            if (c == except) continue;
            double cs = clipStart(audioClips, c);
            double ce = cs + c.len();
            if (s < ce - 1e-6 && e > cs + 1e-6) return true;
        }
        return false;
    }

    // куда встанет свободный блок: {start, end} или null, если не влезает
    private double[] audioFreePlace(Clip except, double at, double len) {
        double lim = audioFreeLimit();
        if (len > lim + 1e-6) return null;
        double t = Math.max(0, Math.min(at, Math.max(0, lim - len)));
        if (t + len > lim + 1e-6) return null;
        // внахлёст на дорожке №2 — можно: в рендере блоки складываются через amix,
        // озвучка ложится поверх музыки, а не выталкивает её
        return new double[]{t, t + len};
    }

    // точка занята блоком — встаём сразу за ним
    private double nextFreeAudioSpot(double t) {
        double p = Math.max(0, t);
        for (int guard = 0; guard < 500; guard++) {
            boolean hit = false;
            for (Clip c : audioClips) {
                double s = clipStart(audioClips, c);
                double e = s + c.len();
                if (p > s + 1e-6 && p < e - 1e-6) {
                    p = e;
                    hit = true;
                }
            }
            if (!hit) return p;
        }
        return p;
    }

    // звук обоих наборов аудиодорожки — для плея и рендера
    private List<Clip> allAudioClips() {
        List<Clip> out = new ArrayList<>(audioClips);
        out.addAll(audioBankOther);
        return out;
    }

    private double timelineTotal() {
        // длина проекта — видео, аудио и наложения: без видео проект с одним наложением
        // должен жить (плей, плейхед, таймлайн)
        double t = Math.max(trackTotal(videoClips), trackTotal(audioClips));
        t = Math.max(t, trackTotal(audioBankOther));   // скрытый набор тоже звучит и задаёт длину
        for (TextClip o : overlayClips) {
            if (o.end > t) t = o.end;
        }
        if (micRecording) t = Math.max(t, micStart + micLen);   // запись растёт — таймлайн тоже
        return t;
    }

    private List<Clip> activeClips() {
        return activeTrack == 0 ? videoClips : audioClips;
    }

    private double activePlayhead() {
        return activeTrack == 0 ? playheadVideo : playheadAudio;
    }

    private void setTrackPlayhead(int track, double t) {
        micGhostEnd = 0;
        initialFramePending = false;
        if (!playing) frameUrgentUntil = System.currentTimeMillis() + 300;   // скраб в паузе — кадр вперёд
        if (videoStrip != null) videoStrip.viewLock = null;
        if (audioStrip != null) audioStrip.viewLock = null;
        double total = timelineTotal();
        double v = Math.max(0, Math.min(total, t));
        if (track == 0) {
            playheadVideo = v;
        } else {
            playheadAudio = Math.min(v, audioPlayheadMax());
        }
        if (playing) stream.stop();
        updateTimelineLabel();
        repaintTimeline();
        if (!playing && track == 0) requestFrameThrottled(playheadVideo);
    }

    private void setBothPlayheads(double t) {
        micGhostEnd = 0;
        initialFramePending = false;
        if (!playing) frameUrgentUntil = System.currentTimeMillis() + 300;   // скраб в паузе — кадр вперёд
        if (videoStrip != null) videoStrip.viewLock = null;
        if (audioStrip != null) audioStrip.viewLock = null;
        double total = timelineTotal();
        double v = Math.max(0, Math.min(total, t));
        playheadVideo = Math.min(v, timelineTotal());
        playheadAudio = Math.min(v, audioPlayheadMax());
        if (playing) stream.stop();
        updateTimelineLabel();
        repaintTimeline();
        if (!playing) requestFrameThrottled(playheadVideo);
        if (playing) {
            stopAudio();
            syncAudio(v);
        }
    }

    // кадр практически чёрный — значит настоящий кадр ещё не пришёл
    private boolean looksBlack(Image img) {
        try {
            if (!(img instanceof BufferedImage)) return false;
            BufferedImage b = (BufferedImage) img;
            int w = b.getWidth(), h = b.getHeight();
            if (w < 8 || h < 8) return false;
            long sum = 0;
            int n = 0;
            for (int i = 1; i <= 4; i++) {
                for (int j = 1; j <= 4; j++) {
                    int rgb = b.getRGB(w * i / 5, h * j / 5);
                    sum += ((rgb >> 16) & 0xFF) + ((rgb >> 8) & 0xFF) + (rgb & 0xFF);
                    n += 3;
                }
            }
            return sum / n < 10;
        } catch (Exception e) {
            return false;
        }
    }

    private void repaintTimeline() {
        syncCropButton();
        if (overlayStrip != null) overlayStrip.repaint();
        if (videoStrip != null) videoStrip.repaint();
        if (audioStrip != null) audioStrip.repaint();
        if (timelineBar != null) timelineBar.repaint();
    }

    private Clip clipAt(List<Clip> list, double t) {
        double acc = 0;
        for (Clip c : list) {
            double s = c.freePos ? Math.max(0, c.pos) : acc + c.headGap;
            if (t >= s && t < s + c.len()) return c;
            acc = s + c.len();
        }
        return null;
    }

    private double clipStart(List<Clip> list, Clip clip) {
        if (clip.freePos) return Math.max(0, clip.pos);
        double acc = 0;
        for (Clip c : list) {
            double s = c.freePos ? Math.max(0, c.pos) : acc + c.headGap;
            if (c == clip) return s;
            acc = s + c.len();
        }
        return 0;
    }

    private void prune() {
        clampLen(videoClips);
        clampLen(audioClips);
        trimOverlayToProject();
        clampOverlayLen();
    }

    // наложение не может жить дальше конца проекта: после любой правки видео
    // (удаление блока, обрезка) лишнее убираем сразу — откат вернёт его целиком
    private void trimOverlayToProject() {
        if (videoClips.isEmpty() || overlayClips.isEmpty()) return;
        double end = trackTotal(videoClips);
        if (end <= 0.05) return;
        boolean changed = false;
        for (int i = overlayClips.size() - 1; i >= 0; i--) {
            TextClip t = overlayClips.get(i);
            if (t.start >= end - 1e-6) {
                overlayClips.remove(i);
                changed = true;
            } else if (t.end > end + 1e-6) {
                t.end = end;
                if (t.len() < MIN_CLIP) t.end = t.start + MIN_CLIP;
                changed = true;
            }
        }
        if (changed && overlayStrip != null) {
            overlayStrip.pruneSelection(overlayClips);
            if (overlayCollapsed) overlayStrip.clearSelection();
        }
    }

    // минимум 0,1 с для блоков наложения
    private void clampOverlayLen() {
        for (TextClip t : overlayClips) {
            if (t.len() < MIN_CLIP - 0.0001) {
                t.end = t.start + MIN_CLIP;
            }
        }
    }

    private void clampLen(List<Clip> list) {
        for (Clip c : list) {
            if (c.len() < MIN_CLIP - 0.0001) {
                c.end = c.start + MIN_CLIP;
                if (!c.photo) {
                    c.srcEnd = Math.max(c.srcStart + MIN_CLIP * c.speedApplied, c.srcEnd);
                }
            }
        }
    }

    private void dropClip(List<Clip> list, Clip c) {
        int idx = list.indexOf(c);
        if (idx < 0) return;
        if (idx > 0) list.get(idx - 1).transitionAfter = false;
        list.remove(idx);
    }

    private Clip actionClip() {
        if (selectedClip == null) return null;
        if (!videoClips.contains(selectedClip) && !audioClips.contains(selectedClip)) return null;
        return selectedClip;
    }

    // операции таймлайна: выделенный блок главнее, иначе — видеоблок под плейхедом.
    // работает только для видеодорожки: аудио и наложение сначала выделяем
    private Clip timelineActionClip() {
        Clip c = actionClip();
        if (c != null) return c;
        if (selection.size() == 1) return selection.iterator().next();
        return clipAt(videoClips, playheadVideo);
    }

    private List<Clip> listOf(Clip c) {
        return videoClips.contains(c) ? videoClips : audioClips;
    }

    private double playheadOf(Clip c) {
        return videoClips.contains(c) ? playheadVideo : playheadAudio;
    }

    // Ctrl+A — выделить все блоки на видимых дорожках
    private void selectAllBlocks() {
        if (rendering) return;
        selectionByCtrlA = true;   // Ctrl+A — режим только для удаления (Y / Del)
        selectedClip = null;
        selection.clear();
        lastSelTrack = -1;
        selection.addAll(videoClips);
        if (!audioCollapsed) selection.addAll(audioClips);
        if (overlayStrip != null) {
            if (overlayCollapsed) overlayStrip.clearSelection();
            else overlayStrip.selectAll();
        }
        ctrlASnapshot = new ArrayList<>(selection);   // запоминаем, что именно выделили
        repaintTimeline();
        if (previewArea != null) previewArea.repaint();
    }

    // Esc — снять любое выделение; true, если что-то было выделено
    private boolean clearSelection() {
        boolean had = selectedClip != null || !selection.isEmpty()
                || (overlayStrip != null && overlayStrip.selected() != null);
        if (!had) return false;
        selectionByCtrlA = false;
        selectedClip = null;
        selection.clear();
        lastSelTrack = -1;
        if (overlayStrip != null) overlayStrip.clearSelection();
        repaintTimeline();
        if (previewArea != null) previewArea.repaint();
        return true;
    }

    // Ctrl+D — снять все выделения, включая блоки на скрытых дорожках
    private void clearAllSelections() {
        if (rendering) return;
        selectionByCtrlA = false;
        selectedClip = null;
        selection.clear();
        lastSelTrack = -1;
        if (overlayStrip != null) overlayStrip.clearSelection();
        repaintTimeline();
        if (previewArea != null) previewArea.repaint();
    }

    private TrackStrip hoveredJunctionStrip() {
        if (videoStrip != null && videoStrip.hoverJunction >= 0) return videoStrip;
        if (audioStrip != null && audioStrip.hoverJunction >= 0) return audioStrip;
        return null;
    }

    private Clip hoveredClip() {
        if (videoStrip != null && videoStrip.hoverClip != null) return videoStrip.hoverClip;
        if (audioStrip != null && audioStrip.hoverClip != null) return audioStrip.hoverClip;
        return null;
    }

    private void clearHoverClips() {
        if (videoStrip != null) videoStrip.hoverClip = null;
        if (audioStrip != null) audioStrip.hoverClip = null;
        if (overlayStrip != null) overlayStrip.hoverClip = null;
    }

    private void deleteClip() {
        // Ctrl+A — строго удаление выделенного: ни стыки, ни «под курсором»
        if (ctrlAMode()) {
            deleteSelectedBlocks();
            return;
        }

        // 1) переход (стык) под курсором — снимаем переход
        TrackStrip js = hoveredJunctionStrip();
        if (js != null) {
            List<Clip> jl = js.clips();
            int ji = js.hoverJunction;
            if (ji >= 0 && ji < jl.size() - 1) {
                pushUndo();
                jl.get(ji).transitionAfter = false;
                refreshTimeline();
                return;
            }
        }

        // 2) блок под курсором мыши — удаляем его, без всякого выделения
        Clip hc = hoveredClip();
        if (hc != null) {
            if (playing) stopPlayback();
            pushUndo();
            dropClip(listOf(hc), hc);
            if (selectedClip == hc) selectedClip = null;
            selection.remove(hc);
            clearHoverClips();
            refreshTimeline();
            return;
        }

        // 3) элемент наложения под курсором
        if (overlayStrip != null && overlayStrip.hoverClip != null) {
            if (playing) stopPlayback();
            pushUndo();
            overlayClips.remove(overlayStrip.hoverClip);
            clearHoverClips();
            overlayStrip.clearSelection();
            refreshOverlay();
            refreshTimeline();
            return;
        }

        // 4) наложение и/или выделенные блоки — удаляем всё, что выделено
        if ((overlayStrip != null && overlayStrip.selected() != null) || !selection.isEmpty()) {
            deleteSelectedBlocks();
            return;
        }

        Clip c = actionClip();
        if (c == null) return;
        if (playing) stopPlayback();   // удаление на ходу = пауза, звук сразу глохнет
        pushUndo();
        dropClip(listOf(c), c);
        selectedClip = null;
        refreshTimeline();
    }

    // удалить всё выделенное: блоки наложения + блоки видео/аудио
    private void deleteSelectedBlocks() {
        boolean hasOverlay = overlayStrip != null && overlayStrip.selected() != null;
        if (!hasOverlay && selection.isEmpty()) return;
        if (playing) stopPlayback();   // удаление на ходу = пауза, звук сразу глохнет
        pushUndo();
        if (hasOverlay) overlayStrip.deleteSelected();
        for (Clip c : new ArrayList<>(selection)) {
            dropClip(videoClips, c);
            dropClip(audioClips, c);
        }
        selection.clear();
        selectionByCtrlA = false;
        selectedClip = null;
        refreshOverlay();
        refreshTimeline();
    }

    private Clip splitClip(Clip c, double local) {
        double srcOffset = local * c.speedApplied;
        Clip right = new Clip(c.name, c.file, c.start + local, c.end);
        right.headGap = 0;
        right.freePos = c.freePos;
        right.pos = c.freePos ? c.pos + local : 0;
        right.srcFile = c.srcFile;
        right.srcStart = c.srcStart + srcOffset;
        right.srcEnd = c.srcEnd;
        right.speed = c.speed;
        right.speedApplied = c.speedApplied;
        right.volApplied = c.volApplied;
        right.fadeInApplied = c.fadeInApplied;
        right.fadeOutApplied = c.fadeOutApplied;
        right.audioInApplied = c.audioInApplied;
        right.audioOutApplied = c.audioOutApplied;
        right.hasSpeed = c.hasSpeed;
        right.photo = c.photo;
        right.audioOff = c.audioOff;
        right.fileDur = c.fileDur;
        right.transitionAfter = c.transitionAfter;
        right.epic = c.epic;
        right.cropX = c.cropX;
        right.cropY = c.cropY;
        right.cropW = c.cropW;
        right.cropH = c.cropH;
        c.srcEnd = c.srcStart + srcOffset;
        c.end = c.start + local;
        c.transitionAfter = false;
        return right;
    }

    private void cut() {
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (marqueeMulti()) return;   // при рамке работает только удаление
        Clip c = timelineActionClip();
        if (c == null) return;
        List<Clip> list = listOf(c);
        double ph = playheadOf(c);

        double local = ph - clipStart(list, c);
        if (local < MIN_CLIP || c.len() - local < MIN_CLIP) return;

        boolean wasPlaying = playing;   // рез на ходу: кадр замирает, плей вернётся сам
        if (wasPlaying) pausePlaybackKeepFrame();
        pushUndo();

        Clip right = splitClip(c, local);
        list.add(list.indexOf(c) + 1, right);
        if (videoClips.contains(c)) ensureThumb(right);
        ensureWav(c);
        ensureWav(right);
        clearFades(c);
        clearFades(right);
        refreshTimeline();
        if (wasPlaying) resumePlaySoon();
    }

    private void cutLeft() {
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (marqueeMulti()) return;   // при рамке работает только удаление
        Clip c = timelineActionClip();
        if (c == null) return;
        List<Clip> list = listOf(c);
        double ph = playheadOf(c);

        double local = ph - clipStart(list, c);
        if (local < MIN_CLIP || c.len() - local < MIN_CLIP) return;

        boolean wasPlaying = playing;   // обрезка на ходу: кадр замирает, плей вернётся сам
        if (wasPlaying) pausePlaybackKeepFrame();
        pushUndo();

        // 1) split at the playhead
        Clip right = splitClip(c, local);
        right.headGap = c.headGap;

        // 2) drop the left half
        int idx = list.indexOf(c);
        if (idx >= 0) list.remove(idx);
        list.add(Math.max(0, Math.min(idx, list.size())), right);

        // выделение не трогаем: было выделено — едет на оставшуюся часть,
        // не было — ничего и не выделяем
        if (selectedClip == c) selectedClip = right;
        if (videoClips.contains(right)) ensureThumb(right);
        ensureWav(right);
        clearFades(right);

        // новый плейхед = текущий минус отрезанная слева часть (это и есть новый стык);
        // двигаем оба курсора, чтобы линия вернулась к стыку, а не уезжала вперёд
        // один кадр от нового файла после обрезки, а не сам стык
        double seam = Math.max(0, ph - local) + 1.0 / 30.0;
        activeTrack = videoClips.contains(right) ? 0 : 1;
        playheadVideo = Math.min(seam, trackTotal(videoClips));
        playheadAudio = Math.min(seam, audioPlayheadMax());
        if (videoStrip != null) videoStrip.viewLock = null;
        if (audioStrip != null) audioStrip.viewLock = null;
        refreshTimeline();
        if (wasPlaying) resumePlaySoon();
    }

    private void cutRight() {
        if (ctrlAMode()) return;   // Ctrl+A — только удаление
        if (marqueeMulti()) return;   // при рамке работает только удаление
        Clip c = timelineActionClip();
        if (c == null) return;
        List<Clip> list = listOf(c);
        double ph = playheadOf(c);

        double local = ph - clipStart(list, c);
        if (local < MIN_CLIP || c.len() - local < MIN_CLIP) return;

        boolean wasPlaying = playing;   // обрезка справа на ходу: кадр замирает, плей вернётся сам
        if (wasPlaying) pausePlaybackKeepFrame();
        pushUndo();

        c.srcEnd = c.srcStart + local * c.speedApplied;
        c.end = c.start + local;

        ensureWav(c);
        clearFades(c);
        refreshTimeline();
        if (wasPlaying) resumePlaySoon();
    }

    private static final double EPIC_LEN = 1.0;

    private void applyEpic() {
        if (videoClips.isEmpty()) return;
        if (ctrlAMode()) return;          // Ctrl+A — только удаление
        if (marqueeMulti()) return;   // ЭПИК — только для одного блока
        Clip c = clipAt(videoClips, playheadVideo);
        if (c == null) return;

        double local = playheadVideo - clipStart(videoClips, c);
        if (c.len() - local < 0.2) local = Math.max(0, c.len() - EPIC_LEN);

        pushUndo();

        int idx = videoClips.indexOf(c);
        if (idx < 0) return;

        Clip mid = c;
        if (local > MIN_CLIP) {
            mid = splitClip(c, local);
            videoClips.add(idx + 1, mid);
            ensureThumb(mid);
            ensureWav(mid);
            clearFades(c);
            clearFades(mid);
        }

        double epicDur = Math.min(EPIC_LEN, mid.len());
        if (mid.len() - epicDur >= MIN_CLIP) {
            Clip tail = splitClip(mid, epicDur);
            int mi = videoClips.indexOf(mid);
            videoClips.add(mi + 1, tail);
            ensureThumb(tail);
            ensureWav(tail);
            clearFades(tail);
        }

        mid.epic = true;
        mid.transitionAfter = false;

        selectedClip = mid;
        activeTrack = 0;
        refreshTimeline();
    }

    private void togglePlay() {
        if (!projectOpen) return;
        if (cropMode) return;   // во время обрезки плей не работает
        if (playing) {
            stopPlayback();
            return;
        }
        // пока проект и звук не готовы — не играем: иначе первые секунды шли бы без музыки
        if (projectLoading || audioNotReady()) return;
        double total = timelineTotal();
        if (total <= 0) return;

        if (micRecording) {
            // во время записи плей стартует ровно с позиции записи
            playTime = Math.min(recPos(), Math.max(0, total - 0.001));
        } else {
            playTime = activePlayhead();
            if (playTime >= total - 0.001) playTime = 0;
        }

        playing = true;
        lastTickNanos = System.nanoTime();
        playTimer.start();
        syncAudio(playTime);
        syncTimelineCursor();

        Clip vc = clipAt(videoClips, playheadVideo);
        if (vc != null && !vc.photo) {
            stream.start(vc, playheadVideo - clipStart(videoClips, vc));
        } else if (vc != null) {
            previewFrame = vc.thumb;
            previewFrameCanvas = false;   // фото — сырая картинка
        }

        if (playBtn != null) {
            playBtn.setKind("pause");
            playBtn.setCaption(T("Pause (Space)", "Пауза (Space)"));
        }
    }

    private void stopPlayback() {
        playing = false;
        if (playTimer != null) playTimer.stop();
        stopAudio();
        if (stream != null) stream.stop();
        if (ovStream != null) ovStream.stop();
        syncTimelineCursor();
        if (playBtn != null) {
            playBtn.setKind("play");
            playBtn.setCaption(T("Play (Space)", "Играть (Space)"));
        }
        requestFrameThrottled(playheadVideo);
    }

    // пауза без перезапроса кадра: текущий кадр остаётся на месте (фриз),
    // поэтому пре-рендер и тяжёлые сцены не дают чёрного экрана
    private void pausePlaybackKeepFrame() {
        if (!playing) return;
        playing = false;
        if (playTimer != null) playTimer.stop();
        stopAudio();
        if (stream != null) stream.stop();
        if (ovStream != null) ovStream.stop();
        syncTimelineCursor();
        if (playBtn != null) {
            playBtn.setKind("play");
            playBtn.setCaption(T("Play (Space)", "Играть (Space)"));
        }
    }

    // рез на ходу: кадр замирает, а плей включается сам, как только готов новый звук.
    // Раньше сразу звался togglePlay — он молча отказывал, пока готовился WAV,
    // и ролик оставался на паузе
    private void resumePlaySoon() {
        final int[] tries = {0};
        javax.swing.Timer t = new javax.swing.Timer(150, null);
        t.addActionListener(ev -> {
            if (playing || cropMode || rendering) {
                t.stop();
                return;
            }
            if (projectLoading || audioNotReady()) {
                if (++tries[0] > 240) t.stop();   // ~35 с на обработку — дальше не держим
                return;
            }
            t.stop();
            togglePlay();
        });
        t.setRepeats(true);
        t.start();
    }

    private void syncTimelineCursor() {
        if (timelineBar == null) return;
        timelineBar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void onTick() {
        long now = System.nanoTime();
        double dt = (now - lastTickNanos) / 1_000_000_000.0;
        lastTickNanos = now;

        playTime += dt;
        if (micRecording) playTime = recPos();   // плей всегда идёт нога в ногу с записью
        double total = timelineTotal();

        if (playTime >= total) {
            if (micRecording) {
                // запись ещё идёт — плей не останавливаем, просто держим конец таймлайна
                applyPlayTime(total);
                return;
            }
            playTime = total;
            applyPlayTime(playTime);
            stopPlayback();
            return;
        }
        prewarmAudio(playTime);
        applyPlayTime(playTime);
    }

    private void applyPlayTime(double t) {
        playheadVideo = Math.min(t, timelineTotal());
        if (!micRecording) playheadAudio = Math.min(t, audioPlayheadMax());
        updateTimelineLabel();
        repaintTimeline();

        if (!playing) {
            requestFrameThrottled(playheadVideo);
            return;
        }

        syncAudio(playheadVideo);
        syncOverlayAudio(playheadVideo);

        Clip vc = clipAt(videoClips, playheadVideo);
        if (vc == null) {
            stream.stop();
            // в паузе честно очищаем, а на плеере держим предыдущий кадр —
            // иначе между блоками на долю секунды мелькает «Идёт рендер превью»
            if (!playing) previewFrame = null;
        } else if (vc.photo) {
            stream.stop();
            if (vc.thumb != null) {
                previewFrame = vc.thumb;
                previewFrameCanvas = false;   // фото — сырая картинка
                frameFresh = true;
                lastGoodFrame = vc.thumb;
                lastGoodFrameCanvas = false;
            }
        } else {
            if (!stream.isFor(vc)) {
                stream.start(vc, playheadVideo - clipStart(videoClips, vc));
            }
            BufferedImage f = stream.take();
            if (f != null) {
                previewFrame = f;
                previewFrameCanvas = true;   // кадр потока — уже под формат проекта
                frameFresh = true;
                if (!looksBlack(f)) {
                    lastGoodFrame = f;
                    lastGoodFrameCanvas = true;
                }
            } else if (playing && stream.silentMs() > 1500) {
                // источник не успевает (сложная сцена) — честная пауза с замороженным кадром:
                // лучше фриз, чем чёрный экран и рассинхрон со звуком
                stopPlayback();
                return;
            }
        }

        if (previewArea != null) previewArea.repaint();
    }

    // U по бинду: цель — блок под курсором, выделение не смотрим (кнопка — наоборот)
    // навёлся на фото — молчим: звука там нет, и другую цель не ищем
    private void toggleAudioOffByHover() {
        Clip hov = hoveredClip();
        if (hov != null) {
            if (hov.photo) return;
            pushUndo();
            boolean on = !hov.audioOff;
            hov.audioOff = on;
            if (on) hov.volApplied = 0;                        // без звука = 0%
            else if (hov.volApplied <= 0.001) hov.volApplied = 1.0; // вернули звук — 100%
            refreshTimeline();
            if (playing) {
                stopAudio();
                syncAudio(playTime);
            }
            return;
        }
        toggleAudioOff();   // курсор не над блоком — старое поведение
    }

    private void toggleAudioOff() {
        // разные дорожки в выделении — ни эффект, ни инструмент не применяется
        if (mixedTracksSelected()) return;
        // выбрано наложение — глушим/включаем именно его звук
        if (lastSelOverlay()) {
            List<TextClip> tcs = fxOverlayList();
            if (tcs == null) return;
            List<TextClip> vids = new ArrayList<>();
            for (TextClip t : tcs) {
                if (t.isVideo()) vids.add(t);
            }
            if (vids.isEmpty()) return;   // у текста и фото звука нет
            boolean anyOn = false;
            for (TextClip t : vids) {
                if (!t.audioOff) anyOn = true;
            }
            pushUndo();
            for (TextClip t : vids) {
                t.audioOff = anyOn;
                if (anyOn) t.volApplied = 0;                       // без звука = 0%
                else if (t.volApplied <= 0.001) t.volApplied = 1.0; // вернули звук — 100%
            }
            stopOverlayAudio();
            if (playing) syncOverlayAudio(playheadVideo);
            refreshTimeline();
            return;
        }
        List<Clip> targets = fxList(FX_MUTE);
        if (targets == null || targets.isEmpty()) return;

        // у фото нет звука — U на него не действует
        List<Clip> work = new ArrayList<>();
        for (Clip c : targets) {
            if (!c.photo) work.add(c);
        }
        if (work.isEmpty()) {
            // фото: звука нет, но флаг могли выставить раньше — просто снимаем
            boolean any = false;
            for (Clip c : targets) {
                if (c.audioOff) any = true;
            }
            if (!any) return;
            pushUndo();
            for (Clip c : targets) {
                c.audioOff = false;
            }
            refreshTimeline();
            return;
        }

        // мультивыбор: если хоть у одного звук включён — глушим все, иначе включаем все
        boolean anyOn = false;
        for (Clip c : work) {
            if (!c.audioOff) anyOn = true;
        }
        pushUndo();
        for (Clip c : work) {
            c.audioOff = anyOn;
            if (anyOn) c.volApplied = 0;                       // без звука = 0%
            else if (c.volApplied <= 0.001) c.volApplied = 1.0; // вернули звук — 100%
        }
        refreshTimeline();
        if (playing) {
            stopAudio();
            syncAudio(playTime);
        }
    }

    private void refreshTimeline() {
        prune();
        ensureAllThumbs();   // у каждого блока видео/фото должна быть иконка-превью
        updateOpacityButton();
        updateProjectLabel();
        invalidateScrub();
        // после любого действия превью дропа не должно зависать
        resetDropState();
        clearStripPreview(videoStrip);
        clearStripPreview(audioStrip);
        clearStripPreview(overlayStrip);
        // после правки пересчитываем, что сейчас под курсором — иначе повторный Y
        // не видит блок и срабатывает только после шевеления мыши
        if (videoStrip != null) videoStrip.refreshHover();
        if (audioStrip != null) audioStrip.refreshHover();
        if (overlayStrip != null) overlayStrip.refreshHover();
        if (selectedClip != null
                && !videoClips.contains(selectedClip)
                && !audioClips.contains(selectedClip)) {
            selectedClip = null;
        }
        playheadVideo = Math.min(playheadVideo, timelineTotal());
        playheadAudio = Math.min(playheadAudio, audioPlayheadMax());

        if (videoClips.isEmpty()) {
            previewFrame = null;
            lastGoodFrame = null;
            previewFrameCanvas = false;
            lastGoodFrameCanvas = false;
        }

        updateTimelineLabel();
        repaintTimeline();
        if (overlayStrip != null) overlayStrip.repaint();
        if (previewArea != null) previewArea.repaint();
        if (!proxyHasTargets() && !proxyPlayOff) proxyPlayOff = true;   // пустой проект — только выкл
        scheduleProxyStateCheck();   // стрелка прокси: зелёная / оранжевая / красная / серая
        updateRenderButton();
        if (!playing) requestFrameThrottled(playheadVideo);

        if (rootPanel != null) {
            rootPanel.revalidate();
            rootPanel.repaint();
        }
    }

    // имя открытого проекта рядом с «Превью»; пустой проект — без надписи
    private void updateProjectLabel() {
        if (projectLabel == null) return;
        String txt = "";
        String prefix = T("Project: ", "Проект: ");
        if (currentProjectFile != null) {
            String n = currentProjectFile.getName();
            if (n.toLowerCase(Locale.ROOT).endsWith(".zim")) n = n.substring(0, n.length() - 4);
            txt = prefix + n;
        } else if (!videoClips.isEmpty() || !audioClips.isEmpty() || !overlayClips.isEmpty()) {
            txt = prefix + T("unsaved", "не сохранённый");
        }
        // второй этап загрузки: пока превью и звук не готовы — дописываем «(Загрузка…)»
        if (!txt.isEmpty() && (projectLoading || audioNotReady())) {
            txt = txt + T(" (Loading…)", " (Загрузка…)");
        }
        // формат проекта — сразу видно, в каком кадре работаем
        if (!txt.isEmpty()) {
            String fmt = verticalProject
                    ? (verticalCrop ? T("9:16 crop", "9:16 обрезка") : T("9:16 fill", "9:16 заливка"))
                    : "16:9";
            txt = txt + "  ·  " + fmt;
        }
        if (!txt.equals(projectLabel.getText())) projectLabel.setText(txt);
        updateMissingLabel();
    }

    // файлы, на которые ссылается проект, но которых больше нет на диске
    private List<File> missingProjectFiles() {
        List<File> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Clip c : videoClips) {
            addMissingFile(out, seen, c.photo ? (c.srcFile != null ? c.srcFile : c.file) : c.file);
        }
        for (Clip c : audioClips) addMissingFile(out, seen, c.file);
        for (Clip c : audioBankOther) addMissingFile(out, seen, c.file);
        for (TextClip t : overlayClips) {
            if (t.image != null) addMissingFile(out, seen, t.image);
        }
        return out;
    }

    private static void addMissingFile(List<File> out, java.util.Set<String> seen, File f) {
        if (f == null) return;
        if (!seen.add(f.getAbsolutePath())) return;
        if (!f.isFile()) out.add(f);
    }

    // надпись под именем проекта: показываем только если файлы реально пропали
    private void updateMissingLabel() {
        if (missingLabel == null) return;
        List<File> miss = missingProjectFiles();
        boolean show = !miss.isEmpty();
        if (show) {
            String mt = T("Missing files!", "Отсутствуют файлы!");
            if (!mt.equals(missingLabel.getText())) missingLabel.setText(mt);
        }
        if (missingLabel.isVisible() != show) {
            missingLabel.setVisible(show);
            if (missingLabel.getParent() != null) missingLabel.getParent().revalidate();
        }
    }

    private void updateTimelineLabel() {
        if (timelineLabel != null) {
            timelineLabel.setText(T("Timeline (", "Таймлайн (") + fmt(activePlayhead()) + " / " + fmt(timelineTotal()) + ")");
        }
    }

    // звук ещё дописывается в фоне?
    private boolean audioNotReady() {
        // страховка: через 20 с после загрузки не держим «Загрузка…» и плей вечно
        if (projectLoadedAt > 0 && System.currentTimeMillis() - projectLoadedAt > 20000) return false;
        return !wavPending.isEmpty();
    }

    private String fmtDur(double sec) {
        int total = (int) Math.round(sec);
        int h = total / 3600;
        int m = (total % 3600) / 60;
        int s = total % 60;
        if (h > 0) return String.format("%d:%02d:%02d", h, m, s);
        return String.format("%d:%02d", m, s);
    }

    private String fmt(double sec) {
        return fmtDur(sec);
    }

    private String fmtZoom(double sec) {
        if (zoom >= 20) {
            int t100 = (int) Math.round(sec * 100);
            int s = t100 / 100;
            int c = Math.abs(t100 % 100);
            return String.format("%d:%02d.%02d", s / 60, s % 60, c);
        }
        if (zoom >= 10) {
            int t10 = (int) Math.round(sec * 10);
            int s = t10 / 10;
            int d = Math.abs(t10 % 10);
            return String.format("%d:%02d.%d", s / 60, s % 60, d);
        }
        int s = (int) Math.round(sec);
        return String.format("%d:%02d", s / 60, s % 60);
    }

    private String fmtStep(double sec, double step) {
        if (step >= 1) {
            int s = (int) Math.round(sec);
            return String.format("%d:%02d", s / 60, s % 60);
        }
        if (step >= 0.1) {
            int t10 = (int) Math.round(sec * 10);
            int s = t10 / 10;
            int d = Math.abs(t10 % 10);
            return String.format("%d:%02d.%d", s / 60, s % 60, d);
        }
        int t100 = (int) Math.round(sec * 100);
        int s = t100 / 100;
        int c = Math.abs(t100 % 100);
        return String.format("%d:%02d.%02d", s / 60, s % 60, c);
    }

    private double niceStep(double raw) {
        if (raw <= 0.1) return 0.1;
        if (raw <= 0.2) return 0.2;
        if (raw <= 0.5) return 0.5;
        if (raw <= 1) return 1;
        if (raw <= 2) return 2;
        if (raw <= 5) return 5;
        if (raw <= 10) return 10;
        if (raw <= 15) return 15;
        if (raw <= 30) return 30;
        return 60;
    }

    private double niceStepSmall(double raw) {
        double[] steps = {0.01, 0.02, 0.05, 0.1, 0.2, 0.5, 1, 2, 5, 10, 15, 30, 60};
        for (double s : steps) {
            if (raw <= s) return s;
        }
        // длинный блок при мелком масштабе: шаг кратным минуте, иначе подписи
        // времени лезут друг на друга (было жёстко 60 с)
        return Math.ceil(raw / 60.0) * 60.0;
    }

    private Snapshot snapshot() {
        Snapshot s = new Snapshot();
        s.video = copyClips(videoClips);
        s.audio = copyClips(audioClips);
        s.audioOther = copyClips(audioBankOther);
        s.audioBank = audioBank;
        s.overlay = new ArrayList<>();
        for (TextClip t : overlayClips) {
            TextClip n = new TextClip(t.start, t.end, t.text);
            n.fadeIn = t.fadeIn;
            n.fadeOut = t.fadeOut;
            n.size = t.size;
            n.rot = t.rot;
            n.cx = t.cx;
            n.cy = t.cy;
            n.image = t.image;
            n.videoOverlay = t.videoOverlay;
            n.fullscreen = t.fullscreen;
            n.cropX = t.cropX;
            n.cropY = t.cropY;
            n.cropW = t.cropW;
            n.cropH = t.cropH;
            n.opacity = t.opacity;
            n.imgCache = t.imgCache;
            n.vidFrame = t.vidFrame;
            n.vidFrameAt = t.vidFrameAt;
            n.stripThumb = t.stripThumb;
            n.stripThumbAt = t.stripThumbAt;
            n.vidW = t.vidW;
            n.vidH = t.vidH;
            n.volApplied = t.volApplied;
            n.audioOff = t.audioOff;
            n.audioIn = t.audioIn;
            n.audioOut = t.audioOut;
            n.speedApplied = t.speedApplied;
            s.overlay.add(n);
        }
        s.playheadVideo = playheadVideo;
        s.playheadAudio = playheadAudio;
        s.activeTrack = activeTrack;
        return s;
    }

    private List<Clip> copyClips(List<Clip> src) {
        List<Clip> out = new ArrayList<>();
        for (Clip c : src) {
            Clip n = new Clip(c.name, c.file, c.start, c.end);
            n.headGap = c.headGap;
            n.freePos = c.freePos;
            n.pos = c.pos;
            n.epic = c.epic;
            n.ovOpacity = c.ovOpacity;
            n.ovSize = c.ovSize;
            n.ovRot = c.ovRot;
            n.ovFullscreen = c.ovFullscreen;
        n.cropX = c.cropX;
        n.cropY = c.cropY;
        n.cropW = c.cropW;
        n.cropH = c.cropH;
            n.srcFile = c.srcFile;
            n.srcStart = c.srcStart;
            n.srcEnd = c.srcEnd;
            n.speed = c.speed;
            n.speedApplied = c.speedApplied;
            n.volApplied = c.volApplied;
            n.fadeInApplied = c.fadeInApplied;
            n.fadeOutApplied = c.fadeOutApplied;
            n.audioInApplied = c.audioInApplied;
            n.audioOutApplied = c.audioOutApplied;
            n.hasSpeed = c.hasSpeed;
            n.photo = c.photo;
            n.audioOff = c.audioOff;
            n.transitionAfter = c.transitionAfter;
            n.transitionAudio = c.transitionAudio;
            n.videoIn = c.videoIn;
            n.videoOut = c.videoOut;
            n.audioIn = c.audioIn;
            n.audioOut = c.audioOut;
            n.thumb = c.thumb;
            // важно: если миниатюры ещё нет, разрешаем её запросить заново
            n.thumbTried = c.thumb != null;
            n.fileDur = c.fileDur;
            out.add(n);
        }
        return out;
    }

    private void pushUndo() {
        undoStack.push(snapshot());
        while (undoStack.size() > 50) {
            undoStack.removeLast();
        }
        redoStack.clear();
    }

    private void undo() {
        if (textAddMode) {
            cancelTextMode();
            return;
        }
        fullscreenLock = null;
        if (undoStack.isEmpty()) return;
        redoStack.push(snapshot());
        restore(undoStack.pop());
    }

    private void redo() {
        if (redoStack.isEmpty()) return;
        undoStack.push(snapshot());
        restore(redoStack.pop());
    }

    private void restore(Snapshot s) {
        stopPlayback();
        // старый кадр оставляем до прихода нового — иначе мелькает «Идёт рендер превью»
        videoClips.clear();
        videoClips.addAll(s.video);
        audioClips.clear();
        audioBankOther.clear();
        // вид не переключаем сами: наборы раскладываем по текущей открытой дорожке
        List<Clip> open = s.audio != null ? s.audio : new ArrayList<>();
        List<Clip> shut = s.audioOther != null ? s.audioOther : new ArrayList<>();
        if ((s.audioBank == 2) != (audioBank == 2)) {
            List<Clip> tmp = open;
            open = shut;
            shut = tmp;
        }
        audioClips.addAll(open);
        audioBankOther.addAll(shut);
        applyAudioBankUi();
        overlayClips.clear();
        if (s.overlay != null) overlayClips.addAll(s.overlay);
        if (overlayStrip != null) overlayStrip.repaint();
        selection.clear();
        selectedClip = null;
        selectionByCtrlA = false;
        ctrlASnapshot = null;
        if (overlayStrip != null) overlayStrip.clearSelection();
        playheadVideo = s.playheadVideo;
        playheadAudio = s.playheadAudio;
        activeTrack = s.activeTrack;
        applyOverlayCollapse();
        applyAudioCollapse();
        // снапшоты из файла .zimundo не хранят миниатюры — просим их заново,
        // иначе после Ctrl+Z блоки остаются без превью
        for (Clip c : videoClips) {
            if (c.thumb == null) {
                c.thumbTried = false;   // снимаем возможную «пометку неудачи»
                ensureThumb(c);
            }
        }
        ensureAllThumbs();
        refreshTimeline();
    }

    // рамка протяжки рисуется прямо на дорожках — так её видно всегда
    private void paintMarquee(Graphics2D g2, JComponent comp) {
        if (marquee == null || !marquee.isActive()) return;
        Rectangle r = marquee.screenRect();
        if (r == null) return;
        Point a = new Point(r.x, r.y);
        Point b = new Point(r.x + r.width, r.y + r.height);
        SwingUtilities.convertPointFromScreen(a, comp);
        SwingUtilities.convertPointFromScreen(b, comp);
        int x = Math.min(a.x, b.x);
        int y = Math.min(a.y, b.y);
        int w = Math.abs(a.x - b.x);
        int h = Math.abs(a.y - b.y);
        g2.setColor(WHITE);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 4f}, 0f));
        g2.drawRect(x, y, w, h);
        g2.setStroke(new BasicStroke(1f));
    }

    class MarqueeLayer extends JComponent {
        private Point screenStart;
        private Point screenEnd;
        private java.awt.event.AWTEventListener releaseHook;

        MarqueeLayer() {
            setOpaque(false);
            setVisible(false);
        }

        // панель только хранит координаты — рисуют дорожки через paintMarquee
        void begin(Point screen) {
            screenStart = screen;
            screenEnd = screen;
            installReleaseHook();
            repaintTimeline();
        }

        boolean isActive() {
            return screenStart != null;
        }

        void update(Point screen) {
            if (screenStart == null) return;
            screenEnd = screen;
            repaintTimeline();
        }

        void finish() {
            if (screenStart == null) return;
            finishSelection();
        }

        // кнопку могут отпустить над любым компонентом — ловим глобально
        private void installReleaseHook() {
            if (releaseHook != null) return;
            releaseHook = e -> {
                if (e instanceof MouseEvent && e.getID() == MouseEvent.MOUSE_RELEASED) {
                    screenEnd = ((MouseEvent) e).getLocationOnScreen();
                    finishSelection();
                }
            };
            Toolkit.getDefaultToolkit().addAWTEventListener(releaseHook,
                    AWTEvent.MOUSE_EVENT_MASK);
        }

        private void removeReleaseHook() {
            if (releaseHook == null) return;
            Toolkit.getDefaultToolkit().removeAWTEventListener(releaseHook);
            releaseHook = null;
        }

        Rectangle screenRect() {
            if (screenStart == null || screenEnd == null) return null;
            int x1 = Math.min(screenStart.x, screenEnd.x);
            int y1 = Math.min(screenStart.y, screenEnd.y);
            int x2 = Math.max(screenStart.x, screenEnd.x);
            int y2 = Math.max(screenStart.y, screenEnd.y);
            return new Rectangle(x1, y1, Math.max(1, x2 - x1), Math.max(1, y2 - y1));
        }

        private void finishSelection() {
            removeReleaseHook();
            Rectangle r = screenRect();
            screenStart = null;
            screenEnd = null;
            if (r == null) {
                repaintTimeline();
                return;
            }

            selection.clear();
            selectionByCtrlA = false;   // рамка — не Ctrl+A: эффекты на мультивыбор разрешены

            // свёрнутая (скрытая) дорожка ничего не выделяет — её блоков на экране нет
            if (videoStrip != null) selectIn(videoStrip, videoClips, r);
            if (audioStrip != null && !audioCollapsed) selectIn(audioStrip, audioClips, r);
            if (overlayStrip != null) {
                if (overlayCollapsed) overlayStrip.clearSelection();   // скрытая дорожка ничего не держит
                else overlayStrip.selectInRect(r);
            }

            // кто выделен последним: рамка может зацепить несколько дорожек — тогда никакой
            boolean ovSel = overlayStrip != null && !overlayCollapsed && overlayStrip.selected() != null;
            boolean vSel = false, aSel = false;
            for (Clip c : selection) {
                if (videoClips.contains(c)) vSel = true;
                else if (audioClips.contains(c)) aSel = true;
            }
            int kinds = (ovSel ? 1 : 0) + (vSel ? 1 : 0) + (aSel ? 1 : 0);
            if (kinds > 1) lastSelTrack = -1;
            else if (ovSel) lastSelTrack = 2;
            else if (vSel) lastSelTrack = 0;
            else if (aSel) lastSelTrack = 1;
            else lastSelTrack = -1;

            repaintTimeline();
        }

        private void selectIn(TrackStrip strip, List<Clip> list, Rectangle r) {
            for (Clip c : list) {
                Rectangle cb = strip.screenBoundsOf(c);
                if (cb != null && r.intersects(cb)) {
                    selection.add(c);
                }
            }
        }
    }

    static class FlatButton extends JButton {
        private Color fill;
        private final Color border;
        private boolean active;
        private boolean hoverGlow = true;

        // пока проект грузится — кнопки не срабатывают, но подсветка при наведении остаётся
        @Override
        protected void fireActionPerformed(ActionEvent event) {
            if (UI_LOCKED) return;
            super.fireActionPerformed(event);
        }

        void setHoverGlow(boolean b) {
            hoverGlow = b;
            repaint();
        }

        // цвет заливки можно менять на ходу (например, кнопка рендера краснеет)
        void setFill(Color c) {
            if (c == null || c.equals(fill)) return;
            fill = c;
            repaint();
        }

        void setActive(boolean a) {
            active = a;
            repaint();
        }

        FlatButton(String text, Color fill, Color border, Color textColor) {
            super(text);
            this.fill = fill;
            this.border = border;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Color c = fill;
            if (active) {
                // режим ожидания: бледнее, с серым оттенком
                c = new Color(
                        Math.min(255, (fill.getRed() + 0xB4) / 2),
                        Math.min(255, (fill.getGreen() + 0xB6) / 2),
                        Math.min(255, (fill.getBlue() + 0xBA) / 2));
            } else if (hoverGlow && isEnabled() && getModel().isRollover()) {
                c = new Color(
                        Math.min(255, fill.getRed() + 18),
                        Math.min(255, fill.getGreen() + 18),
                        Math.min(255, fill.getBlue() + 18));
            }
            if (isEnabled() && getModel().isPressed()) {
                c = new Color(
                        Math.max(0, fill.getRed() - 15),
                        Math.max(0, fill.getGreen() - 15),
                        Math.max(0, fill.getBlue() - 15));
            }
            g2.setColor(c);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(border);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class Dropdown extends JButton {
        private final String[] options;
        private String value;
        private JDialog popup;

        Dropdown(String[] options, String initial) {
            this.options = options;
            this.value = initial;
            setText("  " + value);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(TEXT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(150, 26));
            addActionListener(e -> openMenu());
        }

        String getValue() {
            return value;
        }

        private void openMenu() {
            if (!isEnabled()) return;

            if (popup != null && popup.isVisible()) {
                popup.dispose();
                return;
            }

            Window owner = SwingUtilities.getWindowAncestor(this);
            popup = new JDialog(owner, Dialog.ModalityType.MODELESS);
            popup.setUndecorated(true);

            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBackground(PANEL);
            p.setBorder(BorderFactory.createLineBorder(LINE, 1));

            for (String option : options) {
                JLabel item = new JLabel("  " + option);
                item.setOpaque(true);
                item.setBackground(PANEL);
                item.setForeground(TEXT);
                item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                item.setPreferredSize(new Dimension(150, 26));
                item.setMaximumSize(new Dimension(150, 26));
                item.setCursor(new Cursor(Cursor.HAND_CURSOR));

                item.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        item.setBackground(HOVER);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        item.setBackground(PANEL);
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        value = option;
                        setText("  " + value);
                        popup.dispose();
                    }
                });

                p.add(item);
            }

            popup.setContentPane(p);
            popup.pack();

            Point loc = getLocationOnScreen();
            popup.setLocation(loc.x, loc.y + getHeight());

            popup.addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowLostFocus(WindowEvent e) {
                    popup.dispose();
                }
            });

            popup.setVisible(true);
            popup.requestFocus();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(getModel().isRollover() && isEnabled() ? HOVER : PANEL);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(LINE);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
            g2.dispose();

            super.paintComponent(g);

            Graphics2D g3 = (Graphics2D) g.create();
            g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int ax = getWidth() - 16;
            int ay = getHeight() / 2;
            g3.setColor(TEXT);
            g3.fillPolygon(
                    new int[]{ax - 4, ax + 4, ax},
                    new int[]{ay - 2, ay - 2, ay + 3}, 3);
            g3.dispose();
        }
    }

    static class ToolButton extends JButton {
        private String kind;
        private String caption;
        private Color outline;
        private boolean active;
        private Runnable onRightClick;

        void setOnRightClick(Runnable r) {
            onRightClick = r;
        }

        ToolButton(String kind, String caption, java.awt.event.ActionListener action, Color outline) {
            this.kind = kind;
            this.caption = caption;
            this.outline = outline;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFocusable(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            applySize();
            addActionListener(action);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent e) {
                    if (onRightClick != null && SwingUtilities.isRightMouseButton(e)) {
                        onRightClick.run();
                        e.consume();
                    }
                }
            });
        }

        private void applySize() {
            Dimension d = new Dimension(widthFor(caption), 30);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        private int widthFor(String text) {
            FontMetrics fm = getFontMetrics(new Font("Segoe UI", Font.PLAIN, 12));
            return 52 + fm.stringWidth(text);
        }

        void setKind(String k) {
            kind = k;
            repaint();
        }

        void setCaption(String c) {
            caption = c;
            applySize();
            revalidate();
            repaint();
        }

        void setActive(boolean a) {
            active = a;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(active || getModel().isRollover() ? HOVER : PANEL);
            g2.fillRect(0, 0, w, h);
            g2.setColor(active ? GREEN : outline);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRect(1, 1, w - 3, h - 3);

            int ix = 6;
            int iy = (h - 20) / 2;
            drawIcon(g2, ix, iy);

            Font f = new Font("Segoe UI", Font.PLAIN, 12);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(active ? GREEN : TEXT);
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(caption, ix + 20 + 8, ty);

            g2.dispose();
        }

        private void drawIcon(Graphics2D g2, int ix, int iy) {
            int s = 20;

            if ("cut".equals(kind)) {
                g2.setColor(new Color(0xE6, 0xEA, 0xF0));
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(ix + 4, iy + 4, ix + 12, iy + 12);
                g2.drawLine(ix + 16, iy + 4, ix + 8, iy + 12);
                g2.setColor(RED);
                g2.drawOval(ix + 1, iy + 12, 6, 6);
                g2.drawOval(ix + 13, iy + 12, 6, 6);
            } else if ("left".equals(kind)) {
                g2.setColor(ICON_BLUE);
                g2.fillRect(ix, iy, s, s);
                g2.setColor(Color.WHITE);
                g2.fillRect(ix + 3, iy + 4, 2, 12);
                g2.fillPolygon(
                        new int[]{ix + 15, ix + 15, ix + 7},
                        new int[]{iy + 4, iy + 16, iy + 10}, 3);
            } else if ("right".equals(kind)) {
                g2.setColor(ICON_BLUE);
                g2.fillRect(ix, iy, s, s);
                g2.setColor(Color.WHITE);
                g2.fillRect(ix + 15, iy + 4, 2, 12);
                g2.fillPolygon(
                        new int[]{ix + 5, ix + 5, ix + 13},
                        new int[]{iy + 4, iy + 16, iy + 10}, 3);
            } else if ("del".equals(kind)) {
                g2.setColor(new Color(0xE6, 0xEA, 0xF0));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRect(ix + 5, iy + 6, 10, 11);
                g2.drawLine(ix + 3, iy + 6, ix + 17, iy + 6);
                g2.drawLine(ix + 8, iy + 3, ix + 12, iy + 3);
                g2.drawLine(ix + 8, iy + 9, ix + 8, iy + 14);
                g2.drawLine(ix + 12, iy + 9, ix + 12, iy + 14);
            } else if ("play".equals(kind)) {
                g2.setColor(ICON_BLUE);
                g2.fillRect(ix, iy, s, s);
                g2.setColor(Color.WHITE);
                g2.fillPolygon(
                        new int[]{ix + 6, ix + 6, ix + 15},
                        new int[]{iy + 4, iy + 16, iy + 10}, 3);
            } else if ("pause".equals(kind)) {
                g2.setColor(ICON_BLUE);
                g2.fillRect(ix, iy, s, s);
                g2.setColor(Color.WHITE);
                g2.fillRect(ix + 5, iy + 4, 3, 12);
                g2.fillRect(ix + 12, iy + 4, 3, 12);
            } else if ("mute".equals(kind)) {
                g2.setColor(RED);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(ix + 2, iy + 2, 16, 16);
                g2.drawLine(ix + 4, iy + 16, ix + 16, iy + 4);
            } else if ("epic".equals(kind)) {
                g2.setColor(new Color(0xFF, 0xD5, 0x4A));
                g2.fillPolygon(new int[]{ix + 13, ix + 5, ix + 10, ix + 8, ix + 16, ix + 11},
                        new int[]{iy + 1, iy + 11, iy + 11, iy + 19, iy + 8, iy + 8}, 6);
                g2.setColor(new Color(0x1A, 0x1C, 0x20));
                g2.setStroke(new BasicStroke(1f));
                g2.drawPolygon(new int[]{ix + 13, ix + 5, ix + 10, ix + 8, ix + 16, ix + 11},
                        new int[]{iy + 1, iy + 11, iy + 11, iy + 19, iy + 8, iy + 8}, 6);
            } else if ("mic".equals(kind)) {
                g2.setColor(ORANGE);
                g2.fillRoundRect(ix + 7, iy + 1, 6, 10, 6, 6);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawArc(ix + 4, iy + 5, 12, 10, 0, 180);
                g2.drawLine(ix + 10, iy + 15, ix + 10, iy + 18);
                g2.drawLine(ix + 6, iy + 18, ix + 14, iy + 18);
            }
        }
    }

    static class KnobSlider extends JComponent {
        private final Color knobColor;
        private double value = 0.0;
        private double min = 0;
        private double max = 1;
        private final List<DoubleConsumer> listeners = new ArrayList<>();

        KnobSlider(Color knobColor) {
            this.knobColor = knobColor;
            setPreferredSize(new Dimension(100, 22));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            MouseInputAdapter a = new MouseInputAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!isEnabled()) return;
                    update(e.getX());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (!isEnabled()) return;
                    update(e.getX());
                }
            };
            addMouseListener(a);
            addMouseMotionListener(a);
        }

        void setRange(double min, double max) {
            this.min = min;
            this.max = max;
        }

        void addListener(DoubleConsumer c) {
            listeners.add(c);
        }

        void setValue(double actual) {
            value = (actual - min) / Math.max(0.0001, max - min);
            value = Math.max(0, Math.min(1, value));
            fire();
            repaint();
        }

        double getValue() {
            return min + value * (max - min);
        }

        private void fire() {
            for (DoubleConsumer l : listeners) {
                l.accept(getValue());
            }
        }

        private void update(int x) {
            int pad = 10;
            double v = (x - pad) / (double) Math.max(1, getWidth() - 2 * pad);
            value = Math.max(0, Math.min(1, v));
            fire();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int y = getHeight() / 2;
            int pad = 10;
            boolean on = isEnabled();

            g2.setColor(on ? new Color(0x8A, 0x90, 0x9A) : new Color(0x55, 0x59, 0x62));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(pad, y, getWidth() - pad, y);

            int kx = pad + (int) Math.round(value * (getWidth() - 2 * pad));
            g2.setColor(on ? knobColor : new Color(0x5A, 0x5E, 0x66));
            g2.fillOval(kx - 8, y - 8, 16, 16);
            g2.setColor(new Color(0x1A, 0x1C, 0x20));
            g2.drawOval(kx - 8, y - 8, 16, 16);

            g2.dispose();
        }
    }

    class PreviewArea extends JComponent {
        private int dragMode = 0;      // 1 = перенос, 2 = размер, 3 = поворот
        private double dragStartSize = 0;
        private double dragStartDist = 1;
        private double dragDirX = 1;
        private double dragDirY = 0;
        private double dragStartAngle = 0;
        private double dragStartRot = 0;
        private int dragStartX = 0;
        private int dragStartY = 0;
        private double dragStartCx = 0.5;
        private double dragStartCy = 0.5;

        private int cropDrag = 0;      // 1..4 углы, 5..8 стороны
        private double cropStartX = 0, cropStartY = 0, cropStartW = 1, cropStartH = 1;
        private int cropPressX = 0, cropPressY = 0;

        PreviewArea() {
            setBackground(new Color(0x25, 0x27, 0x2C));
            setOpaque(false);

            MouseAdapter pm = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    previewPress(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    previewDrag(e);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    dragMode = 0;
                    cropDrag = 0;
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    previewHover(e);
                }
            };
            addMouseListener(pm);
            addMouseMotionListener(pm);

            // при смене размера окна/фулскрина пересчитываем ограничения —
            // иначе текст «застревает» у края и рисуется не там
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    Rectangle fr = frameRect();
                    for (TextClip t : overlayClips) clampText(t, fr);
                    repaint();
                }
            });
        }

        private Rectangle frameRect() {
            int w = getWidth();
            int h = getHeight();
            int pw = w - 4;
            int ph = (int) Math.round(pw / canvasAspect());
            if (ph > h - 4) {
                ph = h - 4;
                pw = (int) Math.round(ph * canvasAspect());
            }
            return new Rectangle((w - pw) / 2, (h - ph) / 2, Math.max(1, pw), Math.max(1, ph));
        }

        private CropTarget cropTarget() {
            if (!cropMode) return null;
            // режется тот, по которому кликнули последним
            if (cropFocus == 1) {
                TextClip otc = selText();
                if (otc != null && otc.isMedia()
                        && playheadVideo + 1e-6 >= otc.start && playheadVideo < otc.end) {
                    return CropTarget.ofText(otc);
                }
            }
            Clip s = selectedClip;
            if (s == null) return null;
            if (!videoClips.contains(s)) return null;
            double st = clipStart(videoClips, s);
            if (playheadVideo < st - 1e-6 || playheadVideo > st + s.len() + 1e-6) return null;
            return CropTarget.ofClip(s);
        }

        private void drawVideoFrame(Graphics2D g2, Image img, int x, int y, int pw, int ph,
                                    Clip cur, CropTarget ctp, boolean canvasFrame) {
            int iw = img.getWidth(null);
            int ih = img.getHeight(null);
            if (iw <= 0 || ih <= 0) return;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);

            if (ctp != null) {
                Rectangle fd = frameDrawRect();
                g2.drawImage(img, fd.x, fd.y, fd.width, fd.height, null);
                drawCropOverlay(g2, ctp, fd);
                return;
            }
            // готовый кадр проекта (прокси, скраб, поток) — уже с кропом и полями
            if (canvasFrame) {
                g2.drawImage(img, x, y, pw, ph, null);
                return;
            }

            double cx0 = 0, cy0 = 0, cw0 = 1, ch0 = 1;
            if (cur != null) {
                cx0 = cur.cropX;
                cy0 = cur.cropY;
                cw0 = cur.cropW;
                ch0 = cur.cropH;
            }
            boolean croppedNow = cw0 < 0.9999 || ch0 < 0.9999
                    || cx0 > 0.0001 || cy0 > 0.0001;
            if (croppedNow) {
                int sx = (int) Math.round(cx0 * iw);
                int sy = (int) Math.round(cy0 * ih);
                int sw = Math.max(1, (int) Math.round(cw0 * iw));
                int sh = Math.max(1, (int) Math.round(ch0 * ih));
                if (sx + sw > iw) sw = iw - sx;
                if (sy + sh > ih) sh = ih - sy;
                // обрезанный кусок вписываем в кадр по центру — без растяжения
                double sc = Math.min(pw / (double) sw, ph / (double) sh);
                int dw = Math.max(1, (int) Math.round(sw * sc));
                int dh = Math.max(1, (int) Math.round(sh * sc));
                int dx = x + (pw - dw) / 2;
                int dy = y + (ph - dh) / 2;
                g2.drawImage(img, dx, dy, dx + dw, dy + dh, sx, sy, sx + sw, sy + sh, null);
            } else {
                double sc = Math.min(pw / (double) iw, ph / (double) ih);
                int dw = Math.max(1, (int) Math.round(iw * sc));
                int dh = Math.max(1, (int) Math.round(ih * sc));
                g2.drawImage(img, x + (pw - dw) / 2, y + (ph - dh) / 2, dw, dh, null);
            }
        }

        private Rectangle frameDrawRect() {
            Rectangle fr = frameRect();
            TextClip otc = selText();
            if (otc != null && otc.isMedia() && cropMode) {
                Image ov = otc.isVideo() ? otc.vidFrame : overlayImageOf(otc);
                if (ov == null) return fr;
                int iw = ov.getWidth(null);
                int ih = ov.getHeight(null);
                if (iw <= 0 || ih <= 0) return fr;
                double sc = Math.min(fr.width / (double) iw, fr.height / (double) ih);
                int dw = Math.max(1, (int) Math.round(iw * sc));
                int dh = Math.max(1, (int) Math.round(ih * sc));
                return new Rectangle(fr.x + (fr.width - dw) / 2, fr.y + (fr.height - dh) / 2, dw, dh);
            }
            Clip selC = selectedClip;
            Image f = (selC != null && selC.photo) ? photoSource(selC) : previewFrame;
            if (f == null) return fr;
            int iw = f.getWidth(null);
            int ih = f.getHeight(null);
            if (iw <= 0 || ih <= 0) return fr;
            double sc = Math.min(fr.width / (double) iw, fr.height / (double) ih);
            int dw = Math.max(1, (int) Math.round(iw * sc));
            int dh = Math.max(1, (int) Math.round(ih * sc));
            return new Rectangle(fr.x + (fr.width - dw) / 2, fr.y + (fr.height - dh) / 2, dw, dh);
        }

        private Rectangle cropRectPx(CropTarget c) {
            Rectangle fd = frameDrawRect();
            int cx = fd.x + (int) Math.round(c.cropX * fd.width);
            int cy = fd.y + (int) Math.round(c.cropY * fd.height);
            int cw = Math.max(2, (int) Math.round(c.cropW * fd.width));
            int ch = Math.max(2, (int) Math.round(c.cropH * fd.height));
            return new Rectangle(cx, cy, cw, ch);
        }

        private int cropHandleAt(CropTarget c, int mx, int my) {
            Rectangle r = cropRectPx(c);
            int tol = 12;
            boolean nearL = Math.abs(mx - r.x) <= tol;
            boolean nearR = Math.abs(mx - (r.x + r.width)) <= tol;
            boolean nearT = Math.abs(my - r.y) <= tol;
            boolean nearB = Math.abs(my - (r.y + r.height)) <= tol;
            boolean inX = mx >= r.x - tol && mx <= r.x + r.width + tol;
            boolean inY = my >= r.y - tol && my <= r.y + r.height + tol;
            if (nearL && nearT) return 1;
            if (nearR && nearT) return 2;
            if (nearL && nearB) return 3;
            if (nearR && nearB) return 4;
            if (nearL && inY) return 5;
            if (nearR && inY) return 6;
            if (nearT && inX) return 7;
            if (nearB && inX) return 8;
            return 0;
        }

        private void drawCropOverlay(Graphics2D g2, CropTarget c, Rectangle fd) {
            Rectangle r = cropRectPx(c);
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillRect(fd.x, fd.y, fd.width, r.y - fd.y);
            g2.fillRect(fd.x, r.y + r.height, fd.width, fd.y + fd.height - (r.y + r.height));
            g2.fillRect(fd.x, r.y, r.x - fd.x, r.height);
            g2.fillRect(r.x + r.width, r.y, fd.x + fd.width - (r.x + r.width), r.height);

            // белая тонкая обводка области обрезки
            g2.setColor(new Color(255, 255, 255, 225));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRect(r.x, r.y, r.width, r.height);

            // зелёные уголки
            g2.setColor(new Color(0x9B, 0xD7, 0x9A));
            int L = 18;
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(r.x, r.y, r.x + L, r.y);
            g2.drawLine(r.x, r.y, r.x, r.y + L);
            g2.drawLine(r.x + r.width, r.y, r.x + r.width - L, r.y);
            g2.drawLine(r.x + r.width, r.y, r.x + r.width, r.y + L);
            g2.drawLine(r.x, r.y + r.height, r.x + L, r.y + r.height);
            g2.drawLine(r.x, r.y + r.height, r.x, r.y + r.height - L);
            g2.drawLine(r.x + r.width, r.y + r.height, r.x + r.width - L, r.y + r.height);
            g2.drawLine(r.x + r.width, r.y + r.height, r.x + r.width, r.y + r.height - L);

            // зелёные отрезки по серединам сторон
            int S = 16;
            g2.drawLine(r.x + r.width / 2 - S / 2, r.y, r.x + r.width / 2 + S / 2, r.y);
            g2.drawLine(r.x + r.width / 2 - S / 2, r.y + r.height,
                    r.x + r.width / 2 + S / 2, r.y + r.height);
            g2.drawLine(r.x, r.y + r.height / 2 - S / 2, r.x, r.y + r.height / 2 + S / 2);
            g2.drawLine(r.x + r.width, r.y + r.height / 2 - S / 2,
                    r.x + r.width, r.y + r.height / 2 + S / 2);
        }

        private TextClip selText() {
            return (overlayStrip == null) ? null : overlayStrip.selected();
        }

        private String[] textLines(TextClip tc) {
            String txt = tc.text == null ? "" : tc.text.trim();
            if (txt.isEmpty()) return new String[0];
            return txt.split("\n");
        }

        private int maxFontPx(Rectangle fr) {
            FontMetrics fm = getFontMetrics(new Font("Dialog", Font.BOLD, 100));
            int five = Math.max(1, fm.stringWidth("WWWWW"));
            double max = 0.9 * fr.width * 100.0 / five;
            return (int) Math.max(8, Math.min(fr.height, max));
        }

        private int fontPx(TextClip tc, Rectangle fr) {
            int fs;
            if (tc.size > 0.0001) {
                fs = (int) Math.round(tc.size * fr.height);
            } else {
                fs = Math.max(8, (int) Math.round(fr.height / 14.0));
            }
            fs = Math.max(6, Math.min(maxFontPx(fr), fs));
            return Math.min(fs, maxFontFor(tc.text == null ? "" : tc.text, fr.width, fr.height));
        }

        private Font textFont(TextClip tc, Rectangle fr) {
            return new Font("Segoe UI", Font.BOLD, fontPx(tc, fr));
        }

        // эмодзи рисуются картинками Twemoji — см. emojiSegments/drawEmojiLine выше

        private Dimension itemBox(TextClip tc, Rectangle fr) {
            if (tc.isMedia()) return imageBoxPx(tc, fr.width, fr.height);
            return textBox(tc, fr);
        }

        private int itemPx(TextClip tc, Rectangle fr) {
            if (tc.isMedia()) return imageBoxPx(tc, fr.width, fr.height).height;
            return fontPx(tc, fr);
        }

        private Dimension textBox(TextClip tc, Rectangle fr) {
            Font f = textFont(tc, fr);
            FontMetrics fm = getFontMetrics(f);
            String[] lines = textLines(tc);
            int fs = f.getSize();
            int bw = 1;
            for (String ln : lines) bw = Math.max(bw, emojiLineWidth(ln, fm, fs));
            int bh = Math.max(fm.getHeight(), lines.length * fm.getHeight());
            return new Dimension(bw, bh);
        }

        private Point textCenter(TextClip tc, Rectangle fr) {
            return new Point(fr.x + (int) Math.round(tc.cx * fr.width),
                    fr.y + (int) Math.round(tc.cy * fr.height));
        }

        private Point corner(TextClip tc, Rectangle fr, int sx, int sy) {
            Dimension d = itemBox(tc, fr);
            Point c = textCenter(tc, fr);
            double dx = sx * (d.width / 2.0);
            double dy = sy * (d.height / 2.0);
            double rad = Math.toRadians(tc.rot);
            return new Point(
                    (int) Math.round(c.x + dx * Math.cos(rad) - dy * Math.sin(rad)),
                    (int) Math.round(c.y + dx * Math.sin(rad) + dy * Math.cos(rad)));
        }

        private boolean insideText(TextClip tc, Rectangle fr, Point p) {
            Dimension d = itemBox(tc, fr);
            Point c = textCenter(tc, fr);
            double dx = p.x - c.x;
            double dy = p.y - c.y;
            double rad = Math.toRadians(-tc.rot);
            double lx = dx * Math.cos(rad) - dy * Math.sin(rad);
            double ly = dx * Math.sin(rad) + dy * Math.cos(rad);
            return Math.abs(lx) <= d.width / 2.0 + 6 && Math.abs(ly) <= d.height / 2.0 + 6;
        }

        private void clampText(TextClip tc, Rectangle fr) {
            Dimension d = itemBox(tc, fr);
            double rad = Math.toRadians(tc.rot);
            double hw = d.width / 2.0;
            double hh = d.height / 2.0;
            double ex = Math.abs(hw * Math.cos(rad)) + Math.abs(hh * Math.sin(rad));
            double ey = Math.abs(hw * Math.sin(rad)) + Math.abs(hh * Math.cos(rad));
            double margin = 6;

            double cxPx = tc.cx * fr.width;
            double cyPx = tc.cy * fr.height;
            double minX = ex + margin;
            double maxX = fr.width - ex - margin;
            double minY = ey + margin;
            double maxY = fr.height - ey - margin;

            cxPx = (minX > maxX) ? fr.width / 2.0 : Math.max(minX, Math.min(maxX, cxPx));
            cyPx = (minY > maxY) ? fr.height / 2.0 : Math.max(minY, Math.min(maxY, cyPx));

            tc.cx = cxPx / Math.max(1, fr.width);
            tc.cy = cyPx / Math.max(1, fr.height);
        }

        // элемент наложения под точкой (для двойного клика по неактивному)
        private TextClip overlayAt(Point p, Rectangle fr) {
            for (int i = overlayClips.size() - 1; i >= 0; i--) {
                TextClip t = overlayClips.get(i);
                if (playheadVideo + 1e-6 < t.start || playheadVideo >= t.end) continue;
                Point c = textCenter(t, fr);
                Dimension d = itemBox(t, fr);
                Rectangle r = new Rectangle(c.x - d.width / 2, c.y - d.height / 2,
                        Math.max(1, d.width), Math.max(1, d.height));
                if (r.contains(p)) return t;
            }
            return null;
        }

        private void previewPress(MouseEvent e) {
            if (fullscreenLock != null) return;   // фулскрин залочен, пока не Ctrl+Z
            CropTarget ctp = cropTarget();
            if (ctp != null) {
                int h = cropHandleAt(ctp, e.getX(), e.getY());
                if (h != 0) {
                    pushCropUndo();
                    cropDrag = h;
                    cropStartX = ctp.cropX;
                    cropStartY = ctp.cropY;
                    cropStartW = ctp.cropW;
                    cropStartH = ctp.cropH;
                    cropPressX = e.getX();
                    cropPressY = e.getY();
                    return;
                }
                // внутри области — переносим её целиком
                if (cropRectPx(ctp).contains(e.getX(), e.getY())) {
                    pushCropUndo();
                    cropDrag = 9;
                    cropStartX = ctp.cropX;
                    cropStartY = ctp.cropY;
                    cropStartW = ctp.cropW;
                    cropStartH = ctp.cropH;
                    cropPressX = e.getX();
                    cropPressY = e.getY();
                    return;
                }
                // клик мимо области — подтверждаем обрезку и выходим
                commitCrop();
                return;
            }
            // двойной клик по элементу наложения: неактивный — только активируем,
            // активный — по тексту открываем окно правки
            if (e.getClickCount() >= 2) {
                TextClip hitOv = overlayAt(e.getPoint(), frameRect());
                if (hitOv != null) {
                    if (hitOv != selText()) {
                        if (overlayStrip != null) overlayStrip.select(hitOv);
                        lastSelTrack = 2;
                        cropFocus = 1;
                        repaint();
                        return;   // только сделали активным, редакцию — следующим двойным кликом
                    }
                    if (!hitOv.isMedia()) showTextDialog(hitOv);
                    return;
                }
            }
            TextClip tc = selText();
            if (tc == null) return;
            Rectangle fr = frameRect();
            Point p = e.getPoint();
            Point c = textCenter(tc, fr);

            if (corner(tc, fr, 1, -1).distance(p) <= 9) {
                dragMode = 2;
                dragStartSize = itemPx(tc, fr);
                dragStartDist = Math.max(6, c.distance(p));
                double vx = p.x - c.x;
                double vy = p.y - c.y;
                double len = Math.max(1, Math.hypot(vx, vy));
                dragDirX = vx / len;
                dragDirY = vy / len;
                pushUndo();
                return;
            }
            if (corner(tc, fr, -1, -1).distance(p) <= 9) {
                dragMode = 3;
                dragStartAngle = Math.toDegrees(Math.atan2(p.y - c.y, p.x - c.x));
                dragStartRot = tc.rot;
                pushUndo();
                return;
            }
            if (insideText(tc, fr, p)) {
                dragMode = 1;
                dragStartX = p.x;
                dragStartY = p.y;
                dragStartCx = tc.cx;
                dragStartCy = tc.cy;
                pushUndo();
            }
        }

        private void previewDrag(MouseEvent e) {
            CropTarget ctp = cropTarget();
            if (ctp != null && cropDrag != 0) {
                Rectangle fd = frameDrawRect();
                double dx = (e.getX() - cropPressX) / (double) Math.max(1, fd.width);
                double dy = (e.getY() - cropPressY) / (double) Math.max(1, fd.height);
                double min = 0.04;

                if (cropDrag == 9) {
                    double mx = cropStartX + dx;
                    double my = cropStartY + dy;
                    mx = Math.max(0, Math.min(1 - cropStartW, mx));
                    my = Math.max(0, Math.min(1 - cropStartH, my));
                    ctp.cropX = mx;
                    ctp.cropY = my;
                    ctp.cropW = cropStartW;
                    ctp.cropH = cropStartH;
                    ctp.flush();
                    repaint();
                    return;
                }
                double nx = cropStartX, ny = cropStartY, nw = cropStartW, nh = cropStartH;
                double ratio = cropStartH / Math.max(0.0001, cropStartW);
                switch (cropDrag) {
                    case 1: {
                        nw = Math.max(min, cropStartW - dx);
                        nh = nw * ratio;
                        nx = cropStartX + cropStartW - nw;
                        ny = cropStartY + cropStartH - nh;
                        break;
                    }
                    case 2: {
                        nw = Math.max(min, cropStartW + dx);
                        nh = nw * ratio;
                        nx = cropStartX;
                        ny = cropStartY + cropStartH - nh;
                        break;
                    }
                    case 3: {
                        nw = Math.max(min, cropStartW - dx);
                        nh = nw * ratio;
                        nx = cropStartX + cropStartW - nw;
                        ny = cropStartY;
                        break;
                    }
                    case 4: {
                        nw = Math.max(min, cropStartW + dx);
                        nh = nw * ratio;
                        nx = cropStartX;
                        ny = cropStartY;
                        break;
                    }
                    case 5: {
                        nx = cropStartX + dx;
                        nw = cropStartW - dx;
                        break;
                    }
                    case 6: {
                        nw = cropStartW + dx;
                        break;
                    }
                    case 7: {
                        ny = cropStartY + dy;
                        nh = cropStartH - dy;
                        break;
                    }
                    case 8: {
                        nh = cropStartH + dy;
                        break;
                    }
                }
                if (nx < 0) { nw += nx; nx = 0; }
                if (ny < 0) { nh += ny; ny = 0; }
                if (nx + nw > 1) nw = 1 - nx;
                if (ny + nh > 1) nh = 1 - ny;
                if (nw < min) nw = min;
                if (nh < min) nh = min;
                if (nx + nw > 1) nx = 1 - nw;
                if (ny + nh > 1) ny = 1 - nh;
                ctp.cropX = nx;
                ctp.cropY = ny;
                ctp.cropW = nw;
                ctp.cropH = nh;
                ctp.flush();
                repaint();
                return;
            }
            TextClip tc = selText();
            if (tc == null || dragMode == 0) return;
            Rectangle fr = frameRect();
            Point p = e.getPoint();
            Point c = textCenter(tc, fr);

            if (dragMode == 1) {
                tc.cx = dragStartCx + (p.x - dragStartX) / (double) Math.max(1, fr.width);
                tc.cy = dragStartCy + (p.y - dragStartY) / (double) Math.max(1, fr.height);
                clampText(tc, fr);
            } else if (dragMode == 2) {
                // только по исходному направлению, без переворота через центр
                double proj = (p.x - c.x) * dragDirX + (p.y - c.y) * dragDirY;
                double scale = proj / Math.max(1, dragStartDist);
                if (scale < 0.05) scale = 0.05;
                double fs = dragStartSize * scale;

                if (tc.isMedia()) {
                    tc.fullscreen = false;   // ручной размер отменяет фулскрин
                    double minH = fr.height * 0.12;
                    double ph = Math.max(minH, Math.min(fr.height * 0.8, fs));
                    tc.size = ph / (double) Math.max(1, fr.height);
                } else {
                    double maxPx = maxFontPx(fr);
                    fs = Math.max(6, Math.min(maxPx, fs));

                    // мягкое ограничение: дальше максимума не тянемся
                    int maxFit = maxFontFor(tc.text == null ? "" : tc.text, fr.width, fr.height);
                    tc.size = Math.min((int) Math.round(fs), maxFit) / (double) Math.max(1, fr.height);
                }
                clampText(tc, fr);
            } else if (dragMode == 3) {
                double ang = Math.toDegrees(Math.atan2(p.y - c.y, p.x - c.x));
                double rot = dragStartRot + (ang - dragStartAngle);
                while (rot < 0) rot += 360;
                while (rot >= 360) rot -= 360;
                // прилипание только к 0°
                if (rot <= 12 || rot >= 348) rot = 0;
                tc.rot = rot;
                clampText(tc, fr);
            }
            repaint();
        }

        private void previewHover(MouseEvent e) {
            if (fullscreenLock != null) {
                setCursor(Cursor.getDefaultCursor());
                return;
            }
            CropTarget ctp = cropTarget();
            if (ctp != null) {
                int h = cropHandleAt(ctp, e.getX(), e.getY());
                if (h == 1 || h == 4) setCursor(Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR));
                else if (h == 2 || h == 3) setCursor(Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR));
                else if (h == 5 || h == 6) setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                else if (h == 7 || h == 8) setCursor(Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR));
                else if (cropRectPx(ctp).contains(e.getX(), e.getY()))
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                else setCursor(Cursor.getDefaultCursor());
                return;
            }
            TextClip tc = selText();
            if (tc == null) {
                setCursor(Cursor.getDefaultCursor());
                return;
            }
            Rectangle fr = frameRect();
            Point p = e.getPoint();
            if (corner(tc, fr, 1, -1).distance(p) <= 11
                    || corner(tc, fr, -1, -1).distance(p) <= 11) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            } else if (insideText(tc, fr, p)) {
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            } else {
                setCursor(Cursor.getDefaultCursor());
            }
        }

        private void drawOverlayItem(Graphics2D g2, TextClip tc, Rectangle fr) {
            if (tc.isMedia()) drawImageItem(g2, tc, fr);
            else drawText(g2, tc, fr);
        }

        private void drawImageItem(Graphics2D g2, TextClip tc, Rectangle fr) {
            double a = textAlphaAt(tc, playheadVideo) * Math.max(0, Math.min(1, tc.opacity));
            Image img = tc.isVideo() ? tc.vidFrame : overlayImageOf(tc);
            if (img != null && a > 0.01) {
                Dimension d = imageBoxPx(tc, fr.width, fr.height);
                Point c = textCenter(tc, fr);
                AffineTransform old = g2.getTransform();
                Composite oldC = g2.getComposite();
                g2.rotate(Math.toRadians(tc.rot), c.x, c.y);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) a));
                // кроп режет исходник — ровно как в экспорте (9 аргументов = конечные координаты)
                int iw = Math.max(1, img.getWidth(null));
                int ih = Math.max(1, img.getHeight(null));
                double cwv = tc.cropW > 0.0001 ? tc.cropW : 1;
                double chv = tc.cropH > 0.0001 ? tc.cropH : 1;
                int sx = (int) Math.round(tc.cropX * iw);
                int sy = (int) Math.round(tc.cropY * ih);
                int sw = Math.max(1, (int) Math.round(cwv * iw));
                int sh = Math.max(1, (int) Math.round(chv * ih));
                if (sx < 0) sx = 0;
                if (sy < 0) sy = 0;
                if (sx + sw > iw) sw = Math.max(1, iw - sx);
                if (sy + sh > ih) sh = Math.max(1, ih - sy);
                g2.drawImage(img, c.x - d.width / 2, c.y - d.height / 2,
                        c.x - d.width / 2 + d.width, c.y - d.height / 2 + d.height,
                        sx, sy, sx + sw, sy + sh, null);
                g2.setComposite(oldC);
                drawSelFrame(g2, tc, fr);
                g2.setTransform(old);
            } else {
                drawSelFrame(g2, tc, fr);
            }
        }

        private void drawSelFrame(Graphics2D g2, TextClip tc, Rectangle fr) {
            if (tc != selText()) return;
            if (fullscreenLock == tc) return;   // в фулскрине точек нет
            Dimension d = itemBox(tc, fr);
            Point c = textCenter(tc, fr);
            int hw = Math.max(2, d.width / 2);
            int hh = Math.max(2, d.height / 2);

            g2.setColor(new Color(255, 255, 255, 200));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(c.x - hw, c.y - hh, hw * 2 - 1, hh * 2 - 1);

            int r = 4;   // точки по центру углов рамки
            g2.setColor(new Color(0x9B, 0xD7, 0x9A));
            g2.fillOval(c.x + hw - r, c.y - hh - r, r * 2, r * 2);
            g2.setColor(new Color(255, 255, 255));
            g2.drawOval(c.x + hw - r, c.y - hh - r, r * 2, r * 2);

            g2.setColor(new Color(0xE0, 0x5B, 0x4A));
            g2.fillOval(c.x - hw - r, c.y - hh - r, r * 2, r * 2);
            g2.setColor(new Color(255, 255, 255));
            g2.drawOval(c.x - hw - r, c.y - hh - r, r * 2, r * 2);
        }

        private void drawText(Graphics2D g2, TextClip tc, Rectangle fr) {
            String[] lines = textLines(tc);
            if (lines.length == 0) return;

            double alpha = 1.0;
            if (tc.fadeIn > 0.001) {
                double d = playheadVideo - tc.start;
                if (d < tc.fadeIn) alpha = Math.min(alpha, Math.max(0, d / tc.fadeIn));
            }
            if (tc.fadeOut > 0.001) {
                double d = tc.end - playheadVideo;
                if (d < tc.fadeOut) alpha = Math.min(alpha, Math.max(0, d / tc.fadeOut));
            }
            // прозрачность блока — общая, работает и для текста
            alpha *= Math.max(0, Math.min(1, tc.opacity <= 0 ? 1 : tc.opacity));
            if (alpha <= 0.01) return;

            Font f = textFont(tc, fr);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();
            Dimension d = textBox(tc, fr);
            Point c = textCenter(tc, fr);

            AffineTransform old = g2.getTransform();
            g2.rotate(Math.toRadians(tc.rot), c.x, c.y);

            int fs = f.getSize();
            int lh = Math.max(fm.getHeight(), emojiSize(fs) + 2);
            int totalH = lines.length * lh;
            int ty = c.y - totalH / 2 + fm.getAscent();
            for (String ln : lines) {
                int tw = emojiLineWidth(ln, fm, fs);
                int tx = c.x - tw / 2;
                drawEmojiLine(g2, ln, f, fs, tx, ty, alpha);
                ty += lh;
            }

            if (tc == selText()) {
                drawSelFrame(g2, tc, fr);
            }

            g2.setTransform(old);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            int w = getWidth();
            int h = getHeight();

            int pw = w - 4;
            int ph = (int) Math.round(pw / canvasAspect());
            if (ph > h - 4) {
                ph = h - 4;
                pw = (int) Math.round(ph * canvasAspect());
            }

            int x = (w - pw) / 2;
            int y = (h - ph) / 2;

            g2.setPaint(new GradientPaint(x, y, new Color(0x3A, 0x3E, 0x45),
                    x, y + ph, new Color(0x28, 0x2B, 0x31)));
            g2.fillRect(x, y, pw, ph);

            Image frame = frameFresh ? previewFrame : null;   // пока кадр не пришёл — заглушка, а не чёрный экран
            boolean frameCanvas = previewFrameCanvas;
            // сложная сцена: кадр чёрный или не пришёл — держим последний живой кадр (фриз)
            if (frame == null || looksBlack(frame)) {
                frame = lastGoodFrame;
                frameCanvas = lastGoodFrameCanvas;
            }
            CropTarget ctp = cropTarget();
            Clip curClip = clipAt(videoClips, playheadVideo);
            // для фото — сама картинка (кроп в экспорте режет именно её)
            Image photoImg = (curClip != null && curClip.photo) ? photoSource(curClip) : null;
            Image shown = photoImg != null ? photoImg : frame;
            boolean shownCanvas = photoImg == null && frameCanvas;   // готовый кадр проекта, а не сырой
            // обрезка медиа-наложения — показываем исходник целиком
            if (ctp != null && ctp.text != null) {
                TextClip otc = ctp.text;
                if (otc.isVideo()) requestOverlayVideoFrame(otc,
                        (playheadVideo - otc.start) * Math.max(0.01, otc.speedApplied));
                shown = otc.isVideo() ? otc.vidFrame : overlayImageOf(otc);
                shownCanvas = false;
            }
            // пока проект грузится — рисуем заглушку, а не случайный кадр
            if (projectLoading) shown = null;
            // под плейхедом нет видео — старый кадр от прошлой позиции не показываем
            else if (curClip == null && ctp == null) shown = null;
            // первый кадр после открытия оказался чёрным — тоже заглушка
            else if (initialFramePending && looksBlack(shown)) shown = null;
            if (shown != null) {
                drawVideoFrame(g2, shown, x, y, pw, ph, curClip, ctp, shownCanvas);
            } else if (!(curClip == null && ctp == null && hasVisibleOverlay(playheadVideo))) {
                // надпись есть всегда, кроме случая «наложение поверх пустой видеодорожки»
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(new Color(0x8A, 0x90, 0x9A));
                String hint;
                if (projectLoading) {
                    hint = T("Rendering preview...", "Идёт рендер превью...");
                } else if (videoClips.isEmpty()) {
                    hint = T("Drop a video here or press Import", "Перетащи видео сюда или нажми Импорт");
                } else if (clipAt(videoClips, playheadVideo) != null) {
                    // блок под плейхедом есть, но кадр ещё не пришёл
                    hint = T("Rendering preview...", "Идёт рендер превью...");
                } else {
                    hint = T("No video at this position", "На этой позиции нет видео");
                }
                drawHintCentered(g2, hint, x, y, pw, ph);
            }

            // чёрный слой перехода/фейда — только поверх реального кадра,
            // иначе пустое превью становится чёрным
            double alpha = (shown == null) ? 0
                    : Math.max(transitionAlpha(playheadVideo), clipFadeAlpha(playheadVideo));
            if (alpha > 0.001) {
                g2.setColor(new Color(0, 0, 0, (int) Math.round(alpha * 255)));
                g2.fillRect(x, y, pw, ph);
            }

            // текст и картинки на дорожке наложения
            Rectangle fr = new Rectangle(x, y, pw, ph);
            boolean anyVid = false;
            // пока кадр видео не готов (или он от прошлого проекта), текст не рисуем
            Clip curForOv = clipAt(videoClips, playheadVideo);
            boolean frameReady;
            if (ctp != null) frameReady = true;                 // режим обрезки — показываем исходник
            else if (curForOv == null) frameReady = true;        // видео здесь нет — ждать нечего
            else if (curForOv.photo) frameReady = shown != null; // фото есть сразу
            else frameReady = frameFresh && shown != null;       // видео — только свежий кадр
            for (TextClip tc : overlayClips) {
                if (!frameReady) break;
                if (playheadVideo + 1e-6 >= tc.start && playheadVideo < tc.end) {
                    // в режиме обрезки этого блока показываем только исходник
                    if (cropMode && ctp != null && ctp.text == tc) continue;
                    if (tc.isVideo()) {
                        anyVid = true;
                        if (playing) tc.vidFrame = ovStream.frameFor(tc,
                                (playheadVideo - tc.start) * Math.max(0.01, tc.speedApplied));
                        else requestOverlayVideoFrame(tc,
                                (playheadVideo - tc.start) * Math.max(0.01, tc.speedApplied));
                    }
                    drawOverlayItem(g2, tc, fr);
                }
            }
            if (!anyVid && ovStream != null) ovStream.stop();

            // «ЭПИК» в плеере: целые кадры 30 fps — по краям 3 кадра, в середине 1 из 3
            Clip epicClip = clipAt(videoClips, playheadVideo);
            if (epicClip != null && epicClip.epic) {
                long et = Math.round((playheadVideo - clipStart(videoClips, epicClip)) * 30.0);
                long ec = Math.max(0, Math.round(epicClip.len() * 30.0) - 3);
                if (et >= 0 && (et < 3 || et >= ec || (et % 3) == 0)) {
                    g2.setColor(Color.BLACK);
                    g2.fillRect(x, y, pw, ph);
                }
            }

            g2.setColor(ctp != null ? new Color(0xFF, 0xFF, 0xFF) : LINE);
            g2.setStroke(new BasicStroke(ctp != null ? 1.2f : 2f));
            g2.drawRect(x, y, pw, ph);

            if (System.currentTimeMillis() < saveMarkUntil) {
                int cx = w - 28;
                int cy = 24;
                g2.setColor(saveMarkOrange ? ORANGE : GREEN);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 9, cy, cx - 2, cy + 8);
                g2.drawLine(cx - 2, cy + 8, cx + 10, cy - 9);
            }

            g2.dispose();
        }
    }

    // есть ли в этой точке хоть один элемент наложения (текст/фото/видео)
    private boolean hasVisibleOverlay(double t) {
        for (TextClip tc : overlayClips) {
            if (t + 1e-6 >= tc.start && t < tc.end) return true;
        }
        return false;
    }

    private double clipFadeAlpha(double t) {
        Clip c = clipAt(videoClips, t);
        if (c == null) return 0;
        double s = clipStart(videoClips, c);
        double local = t - s;
        double a = 0;
        if (c.fadeInApplied > 0 && local < c.fadeInApplied) {
            a = Math.max(a, 1 - local / c.fadeInApplied);
        }
        double fromEnd = c.len() - local;
        if (c.fadeOutApplied > 0 && fromEnd < c.fadeOutApplied) {
            a = Math.max(a, 1 - fromEnd / c.fadeOutApplied);
        }
        return Math.max(0, Math.min(1, a));
    }

    private double transitionAlpha(double t) {
        double acc = 0;
        for (int i = 0; i < videoClips.size(); i++) {
            Clip c = videoClips.get(i);
            double s = acc + c.headGap;
            double e = s + c.len();
            acc = e;

            boolean prevTrans = i > 0 && videoClips.get(i - 1).transitionAfter;
            boolean nextExists = i < videoClips.size() - 1;

            if (prevTrans && t >= s && t < s + TRANSITION) {
                return 1.0 - (t - s) / TRANSITION;
            }
            if (c.transitionAfter && nextExists && t >= e - TRANSITION && t < e) {
                return (t - (e - TRANSITION)) / TRANSITION;
            }
        }
        return 0;
    }

    class TrackStrip extends JComponent {
        private final boolean video;
        private int hoverJunction = -1;
        private Clip hoverClip;   // блок под курсором (для Y по наведению)
        private int lastMouseX = -1;

        // пересчитать наведение после правок таймлайна
        void refreshHover() {
            if (lastMouseX < 0) {
                hoverClip = null;
                hoverJunction = -1;
                return;
            }
            hoverClip = clipAtX(lastMouseX);
            hoverJunction = junctionAt(lastMouseX);
        }

        private Clip dragClip;
        private int dragEdge = -1;
        private int dragStartX;
        private double dragOrigStart;
        private double dragOrigEnd;
        private double dragOrigSrcStart;
        private double dragOrigGap;
        private double dragOrigPos;
        private double trimOrigLen = -1;   // длина блока до начала левой обрезки
        // общий замороженный тотал на все дорожки: при обрезке масштаб не меняется
        Double viewLock = null;

        // превью дропа: палка между блоками или зелёный фантом в конце
        double dropStart = -1, dropEnd = -1;
        boolean dropStick = true;

        void setDropPreview(double s, double e, boolean stick) {
            if (Math.abs(s - dropStart) < 1e-6 && Math.abs(e - dropEnd) < 1e-6
                    && stick == dropStick) return;
            dropStart = s;
            dropEnd = e;
            dropStick = stick;
            repaint();
        }

        void clearDropPreview() {
            if (dropStart < 0 && dropEnd < 0) return;
            dropStart = -1;
            dropEnd = -1;
            repaint();
        }

        // индекс, куда вставится новый блок
        int dropIndexAt(int x) {
            List<Clip> l = clips();
            double t = timeAtX(x);
            double acc = 0;
            for (int i = 0; i < l.size(); i++) {
                double s = l.get(i).freePos ? Math.max(0, l.get(i).pos) : acc + l.get(i).headGap;
                double e = s + l.get(i).len();
                if (t < s + (e - s) / 2) return i;
                acc = e;
            }
            return l.size();
        }

        private Timer holdTimer;
        private Clip moveClip;
        private double moveOrigStart = -1;
        private boolean moving;
        private int movePressX;
        private int moveMouseX;
        private double snapFreeLine = -1;   // линия-подсказка прилипания свободного аудиоблока
        boolean moveOutside;   // true = фантом сдвига не рисуем (мышь не на этой дорожке)

        TrackStrip(boolean video) {
            this.video = video;
            setOpaque(true);
            setBackground(new Color(0x26, 0x28, 0x2D));

            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHover(e.getX());
                    updateCursor(e.getX());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!moving) cancelHold();
                    hoverJunction = -1;
                    hoverClip = null;
                    lastMouseX = -1;
                    if (!moving) setCursor(Cursor.getDefaultCursor());
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    onPress(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (textAddMode) return;
                    if (marquee.isActive()) {
                        marquee.update(e.getLocationOnScreen());
                        return;
                    }
                    if (moving) {
                        moveMouseX = e.getX();
                        applyMoveHover(e.getLocationOnScreen());
                        if (!video && moveClip != null && moveClip.freePos) {
                            setNoDrop(audioFreePlace(moveClip, freeDragStart(), moveClip.len()) == null
                                    ? e.getLocationOnScreen() : null);
                        }
                        repaintTimeline();
                        return;
                    }
                    if (holdTimer != null) {
                        if (Math.abs(e.getX() - movePressX) > 5) cancelHold();
                        else return;
                    }
                    onDrag(e);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (textAddMode) return;
                    if (marquee.isActive()) {
                        marquee.update(e.getLocationOnScreen());
                        marquee.finish();
                        return;
                    }
                    cancelHold();
                    if (moving) {
                        finishMove();
                        return;
                    }
                    if (mvText != null) {   // блок наложения бросили на видеодорожку
                        finishMove();
                        return;
                    }
                    onRelease();
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);

            addMouseWheelListener(e -> {
                if (e.isControlDown()) {
                    double factor = e.getWheelRotation() < 0 ? 1.2 : 1 / 1.2;
                    zoom = Math.max(0.25, Math.min(50.0, zoom * factor));
                    viewLock = null;
                    repaintTimeline();
                }
            });
        }

        private List<Clip> clips() {
            return video ? videoClips : audioClips;
        }

        private double totalForView() {
            double base = frozenViewTotal != null ? frozenViewTotal : timelineTotal();
            return Math.max(base, micGhostEnd);   // отменённая запись: вид не сжимается, палочка висит
        }

        private double viewDuration() {
            double total = totalForView();
            if (total <= 0) return 0;
            return Math.max(0.0001, total / zoom);
        }

        private double viewStart() {
            double total = totalForView();
            double vd = viewDuration();
            if (vd >= total) return 0;
            if (viewLock != null) return Math.max(0, Math.min(total - vd, viewLock));
            double start = activePlayhead() - vd / 2;
            return Math.max(0, Math.min(total - vd, start));
        }

        double viewStartShared() {
            return viewStart();
        }

        double viewDurationShared() {
            return viewDuration();
        }

        private int xOf(double t, int w) {
            int left = 15;
            int right = Math.max(16, w - 1);
            double total = totalForView();
            if (total <= 0) return left;
            double vd = viewDuration();
            double vs = viewStart();
            double v = (t - vs) / vd;
            return left + (int) Math.round(v * (right - left));
        }

        private double timeAtX(int x) {
            int w = getWidth();
            int left = 15;
            int right = Math.max(16, w - 1);
            double total = totalForView();
            if (total <= 0) return 0;
            double vd = viewDuration();
            double vs = viewStart();
            double v = (x - left) / (double) (right - left);
            return Math.max(0, Math.min(total, vs + v * vd));
        }

        private double timeAtXFree(int x) {
            int w = getWidth();
            int left = 15;
            int right = Math.max(16, w - 1);
            double vd = viewDuration();
            double vs = viewStart();
            double v = (x - left) / (double) (right - left);
            return Math.max(0, vs + v * vd);
        }

        private Clip clipAtX(int x) {
            double t = timeAtX(x);
            for (Clip c : clips()) {
                double s = clipStart(clips(), c);
                if (t >= s && t < s + c.len()) return c;
            }
            return null;
        }

        private int[] clipBounds(Clip target) {
            for (Clip c : clips()) {
                if (c == target) {
                    double s = clipStart(clips(), c);
                    return new int[]{xOf(s, getWidth()), xOf(s + c.len(), getWidth())};
                }
            }
            return null;
        }

        // границы, как блок реально нарисован (с отступами под переходы)
        private int[] visualBounds(Clip target) {
            List<Clip> l = clips();
            for (int i = 0; i < l.size(); i++) {
                Clip c = l.get(i);
                if (c != target) continue;
                double s = clipStart(l, c);
                int x1 = xOf(s, getWidth());
                int x2 = xOf(s + c.len(), getWidth());
                int cw = Math.max(2, x2 - x1);
                int gapMax = Math.max(0, (cw - 3) / 2);
                int gapL = 0, gapR = 0;
                if (i > 0 && l.get(i - 1).transitionAfter) gapL = Math.min(9, Math.max(1, cw / 3));
                if (i < l.size() - 1 && c.transitionAfter) gapR = Math.min(9, Math.max(1, cw / 3));
                gapL = Math.min(gapL, gapMax);
                gapR = Math.min(gapR, gapMax);
                int bx1 = x1 + 1 + gapL;
                int bw = Math.max(2, (x2 - 1 - gapR) - bx1);
                return new int[]{bx1, bx1 + bw};
            }
            return null;
        }

        Rectangle screenBoundsOf(Clip c) {
            int[] b = clipBounds(c);
            if (b == null) return null;
            Point p = new Point(b[0], 4);
            SwingUtilities.convertPointToScreen(p, this);
            return new Rectangle(p.x, p.y, Math.max(1, b[1] - b[0]), Math.max(1, getHeight() - 8));
        }

        private boolean junctionBlocked(int i) {
            List<Clip> l = clips();
            if (selectedClip == null) return false;
            if (i < 0 || i >= l.size() - 1) return false;
            return l.get(i) == selectedClip || l.get(i + 1) == selectedClip;
        }

        private int junctionAt(int x) {
            if (!video) return -1;
            List<Clip> l = clips();
            double acc = 0;
            for (int i = 0; i < l.size() - 1; i++) {
                acc += l.get(i).slot();
                if (acc <= 0.05) continue;
                int jx = xOf(acc, getWidth());
                if (Math.abs(x - jx) <= 9) {
                    if (junctionBlocked(i)) return -1;
                    return i;
                }
            }
            return -1;
        }

        private void updateHover(int x) {
            lastMouseX = x;
            if (textAddMode) {
                hoverClip = null;
                if (hoverJunction != -1) {
                    hoverJunction = -1;
                    repaint();
                }
                return;
            }
            hoverClip = clipAtX(x);
            int found = junctionAt(x);
            if (found != hoverJunction) {
                hoverJunction = found;
                repaint();
            }
        }

        private void updateCursor(int x) {
            Clip c = clipAtX(x);
            if (c != null && c == selectedClip) {
                int[] b = visualBounds(c);
                if (b != null && (Math.abs(x - b[0]) <= 6 || Math.abs(x - b[1]) <= 6)) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                    return;
                }
            }
            if (video && hoverJunction >= 0) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                return;
            }
            setCursor(Cursor.getDefaultCursor());
        }

        private void onPress(MouseEvent e) {
            if (textAddMode) return;
            selectionByCtrlA = false;   // клик мышью — обычный режим, не Ctrl+A
            if (SwingUtilities.isRightMouseButton(e)) {
                // ПКМ по блоку — только выделить, плейхед и вид не трогаем
                Clip hitR = clipAtX(e.getX());
                if (hitR != null) {
                    selectedClip = hitR;
                    selection.clear();
                    if (overlayStrip != null) overlayStrip.clearSelection();
                    lastSelTrack = video ? 0 : 1;
                    repaintTimeline();
                    return;
                }
                selectedClip = null;
                selection.clear();
                marquee.begin(e.getLocationOnScreen());
                repaintTimeline();
                return;
            }

            // колесо (средняя кнопка): только переставить плейхед —
            // без выделения блока и без сдвига вида
            if (SwingUtilities.isMiddleMouseButton(e)) {
                double keepV = videoStrip != null ? videoStrip.viewStart() : 0;
                double keepA = audioStrip != null ? audioStrip.viewStart() : 0;
                activeTrack = video ? 0 : 1;
                double seekT = timeAtX(e.getX());
                // колесо ставит плейхед в любое место проекта — но не за последний блок
                double projMax = timelineTotal();
                if (projMax > 0) seekT = Math.min(seekT, Math.max(0, projMax - 0.001));
                if (playing) {
                    // идёт плей — это seek: звук переставляем без остановки,
                    // поток перезапускаем, кадр на экране держим до нового
                    playTime = Math.max(0, Math.min(seekT, Math.max(0, timelineTotal() - 0.001)));
                    lastTickNanos = System.nanoTime();
                    seekAudio(playTime);
                    if (stream != null) stream.stop();
                    applyPlayTime(playTime);
                } else {
                    setTrackPlayhead(activeTrack, seekT);
                }
                if (videoStrip != null) videoStrip.viewLock = keepV;
                if (audioStrip != null) audioStrip.viewLock = keepA;
                repaintTimeline();
                return;
            }

            if (!SwingUtilities.isLeftMouseButton(e)) return;

            Clip hit = clipAtX(e.getX());

            // 1) trim handle — only on the selected block, takes priority over seams
            if (hit != null && hit == selectedClip) {
                int[] b = visualBounds(hit);
                if (b != null) {
                    boolean left = Math.abs(e.getX() - b[0]) <= 6;
                    boolean right = Math.abs(e.getX() - b[1]) <= 6;
                    if (left || right) {
                        pushUndo();
                        dragClip = hit;
                        dragEdge = left ? 0 : 1;
                        dragStartX = e.getX();
                        dragOrigStart = hit.start;
                        dragOrigEnd = hit.end;
                        dragOrigSrcStart = hit.srcStart;
                        dragOrigGap = hit.headGap;
                        dragOrigPos = hit.pos;
                        trimOrigLen = dragOrigEnd - dragOrigStart;
                        frozenViewTotal = timelineTotal();
                        return;
                    }
                }
            }

            // 2) transition — click on a seam
            int j = junctionAt(e.getX());
            if (j >= 0) {
                pushUndo();
                Clip a = clips().get(j);
                a.transitionAfter = !a.transitionAfter;
                refreshTimeline();
                return;
            }

            // держим блок 0.5с — включается перенос
            if (hit != null) armMove(hit, e.getX());

            if (hit == null) {
                selectedClip = null;
                selection.clear();
                cropFocus = 0;
                lastSelTrack = -1;
                commitCrop();
                if (overlayStrip != null) overlayStrip.clearSelection();
                if (playing) stopPlayback();
                activeTrack = video ? 0 : 1;
                setTrackPlayhead(activeTrack, timeAtX(e.getX()));
                repaintTimeline();
                return;
            }

            // first click on a block — selection only (trimming is not available)
            if (hit != selectedClip) {
                selectedClip = hit;
                cropFocus = 0;   // обрезка теперь относится к дорожке видео
                cancelCropMode();
                selection.clear();
                lastSelTrack = video ? 0 : 1;   // эффекты и клавиши — на этот блок
                if (playing) stopPlayback();
                activeTrack = video ? 0 : 1;
                setTrackPlayhead(activeTrack, timeAtX(e.getX()));
                repaintTimeline();
                return;
            }

            // клик по уже выделенному блоку: плейхед двигается, но вид дорожки не уезжает
            selection.clear();
            lastSelTrack = video ? 0 : 1;

            if (playing) stopPlayback();

            activeTrack = video ? 0 : 1;
            double keepView = viewStart();
            setTrackPlayhead(activeTrack, timeAtX(e.getX()));
            viewLock = keepView;
            repaintTimeline();
        }

        private void onDrag(MouseEvent e) {
            if (dragClip == null) return;

            double t = timeAtXFree(e.getX());
            double t0 = timeAtXFree(dragStartX);
            double delta = t - t0;

            if (dragEdge == 1) {
                double speed = Math.max(0.01, dragClip.speedApplied);
                double maxEnd = Double.MAX_VALUE;
                double fd = fileDuration(dragClip);
                if (fd > 0) {
                    // предел — остаток исходного файла после srcStart, а не абсолютное время
                    maxEnd = dragOrigStart + Math.max(MIN_CLIP, (fd - dragOrigSrcStart) / speed);
                }
                double newEnd = Math.max(dragOrigStart + MIN_CLIP,
                        Math.min(dragOrigEnd + delta, maxEnd));
                if (dragClip.freePos) {
                    newEnd = Math.min(newEnd, audioFreeLimit());
                    newEnd = Math.max(dragOrigStart + MIN_CLIP, newEnd);
                }
                dragClip.end = newEnd;
                if (!dragClip.photo) {
                    dragClip.srcEnd = dragOrigSrcStart
                            + (newEnd - dragOrigStart) * dragClip.speedApplied;
                }
            } else {
                // left trim: the block stays glued to the previous one (no black gap)
                double speed = Math.max(0.01, dragClip.speedApplied);
                double lo = dragClip.photo ? dragOrigStart - 3600 : 0;
                double hi = dragOrigEnd - MIN_CLIP;
                double newStart = Math.max(lo, Math.min(hi, dragOrigStart + delta));
                double d = newStart - dragOrigStart;

                if (!dragClip.photo) {
                    double src = Math.max(0, dragOrigSrcStart + d * speed);
                    // нельзя удлинять блок, если слева уже нет исходника:
                    // иначе длина возвращается растяжкой и обрезка справа «отменяется» левым краем
                    double maxLen = Math.max(MIN_CLIP, (dragClip.srcEnd - src) / speed);
                    if (dragOrigEnd - newStart > maxLen) {
                        newStart = dragOrigEnd - maxLen;
                        d = newStart - dragOrigStart;
                        src = Math.max(0, dragOrigSrcStart + d * speed);
                    }
                    dragClip.srcStart = src;
                }

                dragClip.start = newStart;
                dragClip.end = dragOrigEnd;
                dragClip.headGap = dragOrigGap;
                if (dragClip.freePos) dragClip.pos = Math.max(0, dragOrigPos + d);
            }
            repaintTimeline();
        }

        private void onRelease() {
            if (dragClip == null) return;
            Clip done = dragClip;
            if (dragClip.headGap > 0 && dragClip.headGap < SNAP_GAP) {
                dragClip.headGap = 0;
            }
            dragClip = null;
            dragEdge = -1;
            trimOrigLen = -1;
            frozenViewTotal = null;
            refreshTimeline();
            clearFades(done);   // рез ручкой = рез: фейды снимаем
            if (done.photo) bakePhoto(done);
            else ensureWav(done);
        }

        private void armMove(Clip c, int x) {
            cancelHold();
            movePressX = x;
            holdTimer = new Timer(500, ev -> {
                holdTimer = null;
                if (c == null || moveClip != null || !clips().contains(c)) return;
                moving = true;
                moveClip = c;
                moveMouseX = movePressX;
                moveOrigStart = clipStart(clips(), c);
                selectedClip = c;
                selection.clear();
                if (playing) stopPlayback();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                beginMovePoll(c);
                repaintTimeline();
            });
            holdTimer.setRepeats(false);
            holdTimer.start();
        }

        private void cancelHold() {
            if (holdTimer != null) {
                holdTimer.stop();
                holdTimer = null;
            }
        }

        void cancelDrag() {
            cancelHold();
            stopMovePoll();
            mvClip = null;
            mvText = null;
            // обрезка/перетаскивание отменяются: возвращаем исходные границы блока
            if (dragClip != null && dragEdge >= 0 && trimOrigLen > 0) {
                dragClip.start = dragOrigStart;
                dragClip.end = dragOrigEnd;
                dragClip.headGap = dragOrigGap;
                if (dragClip.freePos) dragClip.pos = dragOrigPos;
                if (!dragClip.photo) dragClip.srcStart = dragOrigSrcStart;
                refreshTimeline();
            }
            dragClip = null;
            dragEdge = -1;
            trimOrigLen = -1;
            frozenViewTotal = null;
            moving = false;
            moveClip = null;
            moveOrigStart = -1;
            moveOutside = false;
            setCursor(Cursor.getDefaultCursor());
            repaint();
        }

        // перенос ушёл на другую дорожку или отменён — своё состояние просто сбрасываем
        void abortMoveState() {
            cancelHold();
            moving = false;
            moveClip = null;
            moveOrigStart = -1;
            moveMouseX = -1;
            moveOutside = false;
            setCursor(Cursor.getDefaultCursor());
            refreshTimeline();
        }

        boolean isBusy() {
            return dragClip != null || moving || holdTimer != null;
        }

        private double seamTimeFor(int target) {
            List<Clip> l = clips();
            double acc = 0;
            int k = 0;
            for (Clip c : l) {
                if (c == moveClip) {
                    acc += c.slot();
                    continue;
                }
                if (k == target) return acc;
                acc += c.slot();
                k++;
            }
            return acc;
        }

        // стык, который сейчас накрыт фантомом (-1 — не накрыт)
        private double moveSeamTime() {
            if (moveClip == null) return -1;
            int w = getWidth();
            double pxPerSec = (Math.max(16, w - 1) - 15) / Math.max(0.0001, viewDuration());
            int gw = (int) Math.round(moveClip.len() * pxPerSec);
            double pStart = timeAtX(moveMouseX - gw / 2);
            double pEnd = timeAtX(moveMouseX + gw / 2);
            double mid = (pStart + pEnd) / 2;

            double acc = 0;
            double best = -1;
            double bestD = Double.MAX_VALUE;
            for (Clip c : clips()) {
                if (c == moveClip) {
                    acc += c.slot();
                    continue;
                }
                if (acc >= pStart - 1e-6 && acc <= pEnd + 1e-6) {
                    double d = Math.abs(acc - mid);
                    if (d < bestD) {
                        bestD = d;
                        best = acc;
                    }
                }
                acc += c.slot();
            }
            if (acc >= pStart - 1e-6 && acc <= pEnd + 1e-6) {
                double d = Math.abs(acc - mid);
                if (d < bestD) {
                    best = acc;
                }
            }
            return best;
        }

        private int targetIndexForSeam(double seam) {
            double acc = 0;
            int idx = 0;
            for (Clip c : clips()) {
                if (c == moveClip) {
                    acc += c.slot();
                    continue;
                }
                if (acc >= seam - 1e-6) return idx;
                acc += c.slot();
                idx++;
            }
            return idx;
        }

        private int moveTargetIndex(int x) {
            if (moveClip == null) return 0;
            double t = timeAtX(x);
            double acc = 0;
            int idx = 0;
            for (Clip c : clips()) {
                if (c == moveClip) continue;
                double s = acc + c.headGap;
                if (t < s + c.len() / 2.0) return idx;
                acc = s + c.len();
                idx++;
            }
            return idx;
        }

        private double freeDragStart() {
            if (moveClip == null) return 0;
            int w = getWidth();
            double pxPerSec = (Math.max(16, w - 1) - 15) / Math.max(0.0001, viewDuration());
            int gw = (int) Math.round(moveClip.len() * pxPerSec);
            double raw = timeAtX(moveMouseX - gw / 2);
            // липнем к краям видеоблоков (и наложений) — как на остальных дорожках
            double snapped = snapFreeAudio(raw, moveClip.len());
            if (Math.abs(snapped - raw) > 1e-9
                    && audioFreePlace(moveClip, snapped, moveClip.len()) == null) {
                snapFreeLine = -1;   // прилипание поставило бы блок внахлёст — не липнем
                return Math.max(0, raw);
            }
            return snapped;
        }

        // края видеоблоков и блоков наложения — к ним липнет свободный блок дорожки №2
        private List<Double> videoSnapEdges() {
            List<Double> out = new ArrayList<>();
            out.add(0.0);
            double acc = 0;
            for (Clip c : videoClips) {
                double s = acc + c.headGap;
                double e = s + c.len();
                out.add(s);
                out.add(e);
                acc = e;
            }
            for (TextClip tc : overlayClips) {
                out.add(tc.start);
                out.add(tc.end);
            }
            return out;
        }

        // липнем и началом, и концом блока; snapFreeLine — линия в месте стыка
        private double snapFreeAudio(double t, double len) {
            int w = getWidth();
            double pxPerSec = (Math.max(16, w - 1) - 15) / Math.max(0.0001, viewDuration());
            double tol = 10.0 / Math.max(0.001, pxPerSec);
            double best = t;
            double bestD = tol;
            double line = -1;
            for (double edge : videoSnapEdges()) {
                double d = Math.abs(t - edge);
                if (d < bestD) {
                    bestD = d;
                    best = edge;
                    line = edge;
                }
                double d2 = Math.abs(t + len - edge);
                if (d2 < bestD) {
                    bestD = d2;
                    best = edge - len;
                    line = edge;
                }
            }
            snapFreeLine = line;
            return Math.max(0, best);
        }

        private void commitFreeMove() {
            Clip c = moveClip;
            // место считаем ДО того, как обнулим moveClip (freeDragStart читает его)
            double[] place = (c == null) ? null : audioFreePlace(c, freeDragStart(), c.len());
            moving = false;
            moveClip = null;
            moveOutside = false;
            setCursor(Cursor.getDefaultCursor());
            setNoDrop(null);
            if (c == null) {
                repaintTimeline();
                return;
            }
            if (place == null || Math.abs(place[0] - c.pos) < 1e-6) {
                selectedClip = c;
                repaintTimeline();
                return;
            }
            pushUndo();
            c.pos = place[0];
            audioClips.sort((x1, x2) -> Double.compare(x1.pos, x2.pos));
            selectedClip = c;
            activeTrack = 1;
            refreshTimeline();
        }

        private void commitMove() {
            List<Clip> l = clips();
            Clip c = moveClip;
            if (c != null && c.freePos) {   // аудиодорожка №2 — свободная перестановка
                commitFreeMove();
                return;
            }
            double seam = (c == null) ? -1 : moveSeamTime();
            int target = (c == null || seam < 0) ? -1 : targetIndexForSeam(seam);
            moving = false;
            moveClip = null;
            moveOutside = false;
            setCursor(Cursor.getDefaultCursor());
            if (c == null) {
                repaintTimeline();
                return;
            }
            moveOrigStart = -1;

            // фантом не накрыл ни один стык — ничего не меняем
            if (target < 0) {
                selectedClip = c;
                repaintTimeline();
                return;
            }

            int idx = l.indexOf(c);
            if (idx < 0) {
                repaintTimeline();
                return;
            }

            // встал на своё же место — ни правки, ни лишнего шага в истории
            if (target == idx) {
                selectedClip = c;
                repaintTimeline();
                return;
            }
            pushUndo();   // шаг истории — только когда порядок реально поменялся

            // перенос: переходы на разрезанных стыках снимаем
            if (idx > 0) l.get(idx - 1).transitionAfter = false;
            c.transitionAfter = false;
            c.headGap = 0;
            l.remove(idx);

            if (target < 0) target = 0;
            if (target > l.size()) target = l.size();
            if (target > 0) l.get(target - 1).transitionAfter = false;
            l.add(target, c);

            selectedClip = c;
            activeTrack = video ? 0 : 1;
            refreshTimeline();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0x26, 0x28, 0x2D));
            g2.fillRect(0, 0, w, h);

            g2.setColor(video ? CYAN : ORANGE);
            g2.fillRect(0, 0, 14, h);
            g2.setColor(LINE);
            g2.drawLine(14, 0, 14, h);

            List<Clip> l = clips();

            if (l.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(new Color(0x8A, 0x90, 0x9A));
                String hint = video
                        ? T("Import a video or drop it here", "Импортируй видео или перетащи сюда")
                        : T("Import audio or drop it here", "Импортируй аудио или перетащи сюда");
                g2.drawString(hint, 22, h / 2 + 4);
            } else {
                Shape stripClip = g2.getClip();
                g2.clipRect(15, 0, Math.max(0, w - 15), h);

                double acc = 0;
                for (int i = 0; i < l.size(); i++) {
                    Clip c = l.get(i);
                    double startAbs = c.freePos ? Math.max(0, c.pos) : acc + c.headGap;
                    double endAbs = startAbs + c.len();
                    acc = endAbs;

                    // левая обрезка (только вправо): правый край стоит на месте,
                    // а отрезанная часть висит фантомом в освободившемся месте
                    double ghostFrom = -1;
                    if (dragClip == c && dragEdge == 0 && trimOrigLen > 0 && !c.freePos
                            && c.start >= dragOrigStart - 0.0001) {
                        double origLeft = startAbs;
                        double origRight = origLeft + trimOrigLen;
                        double liveLeft = origLeft + (c.start - dragOrigStart);
                        liveLeft = Math.max(0, Math.min(origRight - MIN_CLIP, liveLeft));
                        if (liveLeft > origLeft) ghostFrom = origLeft;
                        startAbs = liveLeft;
                        endAbs = origRight;
                        acc = origRight;
                    }

                    int x1 = xOf(startAbs, w);
                    int x2 = xOf(endAbs, w);

                    if (x2 < 15 || x1 > w) continue;

                    int cw = Math.max(2, x2 - x1);

                    // отступы под переходы — те же, что при отрисовке блока
                    // отступы под переходы, но блок всегда оставляет себе минимум 3 px
                    int gapMax = Math.max(0, (cw - 3) / 2);
                    int gapL = 0;
                    int gapR = 0;
                    if (i > 0 && l.get(i - 1).transitionAfter) gapL = Math.min(9, Math.max(1, cw / 3));
                    if (i < l.size() - 1 && c.transitionAfter) gapR = Math.min(9, Math.max(1, cw / 3));
                    gapL = Math.min(gapL, gapMax);
                    gapR = Math.min(gapR, gapMax);
                    int bx1 = x1 + 1 + gapL;
                    int bw = Math.max(2, (x2 - 1 - gapR) - bx1);

                    if (ghostFrom >= 0) {
                        int gx1 = xOf(ghostFrom, w);
                        int gw = Math.max(2, bx1 - gx1);   // фантом вплотную к блоку
                        if (video && c.thumb != null && gw > 4) {
                            int th = h - 17;
                            int tw = (int) Math.round(th * 16.0 / 9.0);
                            if (tw > gw - 8) {
                                tw = Math.max(1, gw - 8);
                                th = Math.max(1, (int) Math.round(tw * 9.0 / 16.0));
                            }
                            int ty = 4 + Math.max(0, (h - 9 - th) / 2);
                            g2.drawImage(c.thumb, gx1 + 4, ty, tw, th, null);
                        }
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 60));
                        g2.fillRect(gx1 + 1, 4, gw, h - 9);
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 190));
                        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT,
                                BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
                        g2.drawRect(gx1 + 1, 4, gw, h - 9);
                        g2.setStroke(new BasicStroke(1f));
                    }

                    Color base;
                    if (c.epic) {
                        base = c.audioOff ? EPIC_CLIP_OFF : EPIC_CLIP;
                    } else {
                        base = c.audioOff ? CLIP_OFF : (video ? VIDEO_CLIP : AUDIO_CLIP);
                    }
                    g2.setColor(base);
                    g2.fillRect(bx1, 4, bw, h - 9);

                    g2.setColor(new Color(0x1A, 0x1C, 0x20, 220));
                    g2.drawLine(bx1 + bw - 1, 4, bx1 + bw - 1, h - 5);

                    boolean narrow = bw < 72;

                    int textX = bx1 + (bw >= 24 ? 7 : 2);
                    // пометки эффектов стоят слева — название аудио сдвигаем за них
                    if (!video) textX += badgesShift(c, bw, c.audioOff);

                    // видео/фото-блоки: только превью, без названия
                    if (video && c.thumb != null && bw > 2) {
                        int maxTh = h - 17;
                        int maxTw = Math.max(1, bw - 8);
                        int th = maxTh;
                        int tw = (int) Math.round(th * 16.0 / 9.0);
                        if (tw > maxTw) {
                            tw = maxTw;
                            th = Math.max(1, (int) Math.round(tw * 9.0 / 16.0));
                        }
                        if (tw >= 2 && th >= 2) {
                            int ty = 4 + Math.max(0, (h - 9 - th) / 2);
                            g2.drawImage(c.thumb, bx1 + 4, ty, tw, th, null);
                        }
                    }

                    Shape old = g2.getClip();
                    g2.clipRect(bx1 + 3, 4, Math.max(0, bw - 6), h - 9);

                    // аудио-блоки: название прижато влево и сжимается ступенями
                    if (!video) {
                        int availW = Math.max(0, (bx1 + bw - 3) - textX);
                        int fontSize;
                        int maxLines;
                        if (bw >= 200)      { fontSize = 15; maxLines = 1; }
                        else if (bw >= 150) { fontSize = 13; maxLines = 1; }
                        else if (bw >= 110) { fontSize = 11; maxLines = 1; }
                        else if (bw >= 85)  { fontSize = 11; maxLines = 2; }
                        else if (bw >= 60)  { fontSize = 10; maxLines = 3; }
                        else if (bw >= 40)  { fontSize = 9;  maxLines = 4; }
                        else {
                            // дальше сжимаем бесконечно — текст не пропадает
                            fontSize = Math.max(3, Math.min(8, (int) Math.round(bw / 5.0)));
                            maxLines = 4;
                        }

                        boolean showDur = bw >= 110;
                        int textAreaH = h - 9 - (showDur ? 16 : 0);

                        if (fontSize > 0 && availW > 1) {
                            g2.setFont(new Font("Segoe UI", Font.PLAIN, fontSize));
                            g2.setColor(Color.WHITE);
                            FontMetrics fm2 = g2.getFontMetrics();
                            List<String> lines = wrapText(c.name == null ? "" : c.name, fm2, availW, maxLines);
                            if (!lines.isEmpty()) {
                                int lineH = fm2.getHeight() - 1;
                                int totalH = lines.size() * lineH;
                                int y0 = 4 + Math.max(0, (textAreaH - totalH) / 2) + fm2.getAscent() - 1;
                                for (int li = 0; li < lines.size(); li++) {
                                    g2.drawString(lines.get(li), textX, y0 + li * lineH);
                                }
                            }
                        }

                    }

                    // деления времени и плашка длительности — на любых блоках
                    double dur = c.len();
                    double pxPerSec = bw / Math.max(0.001, dur);

                    if (bw >= 200) {
                        double tickStep = niceStepSmall(44.0 / pxPerSec);
                        int steps = (int) Math.floor((dur - 0.0001) / tickStep);

                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                        FontMetrics tfm = g2.getFontMetrics();
                        // подписи прореживаем, чтобы не наезжали друг на друга:
                        // при мелком масштабе метка занимает больше места, чем шаг
                        int every = 1;
                        if (steps > 1) {
                            String sample = fmtStep(startAbs + steps * tickStep, tickStep);
                            int lwMax = tfm.stringWidth(sample) + 8;
                            double tickPx = tickStep * pxPerSec;
                            if (tickPx > 0) every = Math.max(1, (int) Math.ceil(lwMax / tickPx));
                        }
                        int lastRight = Integer.MIN_VALUE / 2;
                        for (int k = 1; k <= steps; k++) {
                            double tt = k * tickStep;
                            int tx = xOf(startAbs + tt, w);
                            if (tx < 15 || tx > w - 2) continue;
                            g2.setColor(new Color(255, 255, 255, 80));
                            g2.drawLine(tx, h - 16, tx, h - 10);
                            if (k % every != 0) continue;
                            String lbl = fmtStep(startAbs + tt, tickStep);
                            int lw = tfm.stringWidth(lbl);
                            if (tx + 2 < lastRight + 6) continue;   // страховка от наезда
                            g2.setColor(new Color(0xDD, 0xE3, 0xEC));
                            g2.drawString(lbl, tx + 2, h - 17);
                            lastRight = tx + 2 + lw;
                        }
                    }

                    if (bw >= 110) {
                        String durTxt = fmtDur(dur);
                        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                        FontMetrics dfm = g2.getFontMetrics();
                        int dw = dfm.stringWidth(durTxt) + 10;
                        int dh = 16;
                        int dx = bx1 + 5;
                        int dy = h - 7 - dh;
                        if (dw + 8 <= bw) {
                            g2.setColor(new Color(0, 0, 0, 140));
                            g2.fillRoundRect(dx, dy, dw, dh, 8, 8);
                            g2.setColor(Color.WHITE);
                            g2.drawString(durTxt, dx + 5, dy + 12);
                        }
                    }

                    drawBadges(g2, c, bx1, bw, h, c.audioOff);

                    g2.setClip(old);

                    if (c == selectedClip || selection.contains(c)) {
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(1.2f));
                        g2.drawRect(bx1, 4, bw, h - 9);
                    }

                    if (moving && c == moveClip) {
                        g2.setColor(new Color(0x14, 0x16, 0x1A, 175));
                        g2.fillRect(bx1, 4, bw, h - 9);
                    }

                    if (c.audioOff && bw >= 50) {
                        int mx = bx1 + bw - 20;
                        g2.setColor(new Color(0, 0, 0, 175));
                        g2.fillOval(mx, 7, 15, 15);
                        g2.setColor(RED);
                        g2.setStroke(new BasicStroke(2.0f));
                        g2.drawOval(mx + 2, 9, 11, 11);
                        g2.drawLine(mx + 4, 18, mx + 11, 11);
                    }

                    if (i < l.size() - 1 && c.transitionAfter) {
                        Clip next = l.get(i + 1);
                        double nextStart = startAbs + c.len() + next.headGap;
                        int nextW = Math.abs(xOf(nextStart + next.len(), w) - xOf(nextStart, w));
                        int nextGapL = Math.min(9, Math.max(1, nextW / 3));
                        nextGapL = Math.min(nextGapL, Math.max(0, (nextW - 3) / 2));
                        int pw = Math.max(2, 2 + gapR + nextGapL);
                        int px1 = x2 - 1 - gapR;
                        // очень узкий просвет — маркер не рисуем, иначе он «наезжает» на блоки
                        if (pw >= 5) {
                            g2.setColor(GREEN_DARK);
                            g2.fillRect(px1, 7, pw, h - 15);
                            g2.setColor(new Color(0x1A, 0x1C, 0x20));
                            g2.setStroke(new BasicStroke(1f));
                            g2.drawRect(px1, 7, pw, h - 15);
                            g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
                            g2.setColor(Color.WHITE);
                            FontMetrics tfm = g2.getFontMetrics();
                            String lbl = "del";
                            if (tfm.stringWidth(lbl) + 4 <= pw) {
                                g2.drawString(lbl, px1 + (pw - tfm.stringWidth(lbl)) / 2, h / 2 + 3);
                            }
                        }
                    }
                }

                for (int ji = 0; !textAddMode && ji < l.size() - 1; ji++) {
                    if (ji != hoverJunction) continue;

                    double before = 0;
                    for (int k = 0; k <= ji; k++) {
                        before += l.get(k).slot();
                    }
                    int jx = xOf(before, w);
                    boolean has = l.get(ji).transitionAfter;

                    Clip hlc = l.get(ji);
                    Clip hrc = l.get(ji + 1);
                    int hlW = Math.abs(xOf(before, w) - xOf(before - hlc.len(), w));
                    double hrStart = before + hrc.headGap;
                    int hrW = Math.abs(xOf(hrStart + hrc.len(), w) - xOf(hrStart, w));
                    int hlg = Math.min(9, Math.max(2, hlW / 3));
                    int hrg = Math.min(9, Math.max(2, hrW / 3));
                    int hpw = Math.max(4, hlg + hrg);
                    int hpx = jx - hlg;

                    g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
                    FontMetrics hfm = g2.getFontMetrics();
                    String hlbl = has ? "del" : "add";
                    boolean hTxt = hfm.stringWidth(hlbl) + 4 <= hpw;

                    if (has) {
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 60));
                        g2.fillRect(hpx, 7, hpw, h - 15);
                        g2.setColor(WHITE);
                        g2.setStroke(new BasicStroke(1.4f));
                        g2.drawRect(hpx, 7, hpw, h - 15);
                    } else {
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 90));
                        g2.fillRect(hpx, 0, hpw, h);
                        g2.setColor(GREEN);
                        g2.setStroke(new BasicStroke(1.2f));
                        g2.drawRect(hpx, 0, hpw, h - 1);
                    }
                    if (hTxt) {
                        g2.setColor(Color.WHITE);
                        g2.drawString(hlbl, hpx + (hpw - hfm.stringWidth(hlbl)) / 2, h / 2 + 3);
                    }
                }

                if (moving && moveClip != null && !moveOutside && !video && moveClip.freePos) {
                    double[] pl = audioFreePlace(moveClip, freeDragStart(), moveClip.len());
                    if (pl != null) {
                        int gx1 = xOf(pl[0], w);
                        int gx2 = xOf(pl[1], w);
                        int gw = Math.max(8, gx2 - gx1);
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 55));
                        g2.fillRoundRect(gx1, 4, gw, h - 9, 8, 8);
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 200));
                        g2.setStroke(new BasicStroke(1.4f));
                        g2.drawRoundRect(gx1, 4, gw, h - 9, 8, 8);
                        if (snapFreeLine >= 0) {   // линия-подсказка: прилипли к краю видеоблока
                            int sx = xOf(snapFreeLine, w);
                            g2.setColor(Color.WHITE);
                            g2.setStroke(new BasicStroke(3f));
                            g2.drawLine(sx, 2, sx, h - 2);
                            g2.setStroke(new BasicStroke(1f));
                        }
                    }
                } else if (moving && moveClip != null && !moveOutside) {
                    double seam = moveSeamTime();
                    int gx = seam < 0 ? -1 : xOf(seam, w);

                    int lpx = 15;
                    int rpx = Math.max(16, w - 1);
                    double pxPerSec = (rpx - lpx) / Math.max(0.0001, viewDuration());
                    int gw = Math.max(8, (int) Math.round(moveClip.len() * pxPerSec));
                    int gxc = (int) Math.round(moveMouseX - gw / 2.0);
                    // фантом не уходит дальше последнего возможного места — конца дорожки
                    double totLen = 0;
                    for (Clip cc : clips()) totLen += cc.slot();
                    int maxRight = xOf(totLen, w);
                    if (gxc + gw > maxRight) gxc = maxRight - gw;
                    if (gxc < 15) gxc = 15;

                    g2.setColor(new Color(0x9B, 0xD7, 0x9A, 55));
                    g2.fillRoundRect(gxc, 4, gw, h - 9, 8, 8);
                    g2.setColor(new Color(0x9B, 0xD7, 0x9A, 200));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(gxc, 4, gw, h - 9, 8, 8);

                    if (gx >= 0) {
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(3f));
                        g2.drawLine(gx, 2, gx, h - 2);
                    }
                }

                if (dropStart >= 0) {
                    int gx1 = xOf(dropStart, w);
                    int gx2 = xOf(dropEnd, w);
                    if (dropStick) {
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 230));
                        g2.setStroke(new BasicStroke(3f));
                        g2.drawLine(gx1, 2, gx1, h - 2);
                        g2.setStroke(new BasicStroke(1f));
                    } else {
                        // ширина — до следующего блока, но не больше 48 px и всегда видна
                        int gw = Math.max(6, Math.min(48, gx2 - gx1));
                        int gx = Math.min(gx1, Math.max(15, w - gw - 2));
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 80));
                        g2.fillRoundRect(gx, 4, gw, h - 9, 8, 8);
                        g2.setColor(new Color(0x9B, 0xD7, 0x9A, 220));
                        g2.setStroke(new BasicStroke(1.6f));
                        g2.drawRoundRect(gx, 4, gw, h - 9, 8, 8);
                        g2.setStroke(new BasicStroke(1f));
                    }
                }

                double ph = video ? playheadVideo : playheadAudio;
                int px = xOf(ph, w);
                g2.setColor(new Color(0xE0, 0xE4, 0xEA));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawLine(px, 4, px, h - 4);

                g2.setClip(stripClip);
            }

            // запись с микрофона: зелёный фантом растёт от точки старта
            if (!video && micRecording) {
                int mx1 = xOf(micStart, w);
                int mx2 = xOf(micStart + micLen, w);
                int mw = Math.max(4, mx2 - mx1);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 70));
                g2.fillRoundRect(mx1, 4, mw, h - 9, 8, 8);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 230));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(mx1, 4, mw, h - 9, 8, 8);
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                FontMetrics mfm = g2.getFontMetrics();
                String rlbl = "REC";
                if (mw >= mfm.stringWidth(rlbl) + 12) {   // подпись только когда есть место в пикселях
                    g2.setColor(new Color(0xE0, 0x5B, 0x4A));
                    g2.drawString(rlbl, mx1 + 6, 16);
                }
            }

            paintNoDrop(g2, this);
            paintMarquee(g2, this);
            g2.dispose();
        }
    }

    private List<String> wrapText(String text, FontMetrics fm, int maxW, int maxLines) {
        List<String> out = new ArrayList<>();
        if (text == null || fm == null) return out;
        text = text.trim();
        if (text.isEmpty() || maxW <= 4 || maxLines <= 0) return out;

        String[] words = text.split("\\s+");
        StringBuilder cur = new StringBuilder();
        boolean truncated = false;

        for (String word : words) {
            String cand = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(cand) <= maxW) {
                cur.setLength(0);
                cur.append(cand);
                continue;
            }
            if (cur.length() > 0) {
                out.add(cur.toString());
                cur.setLength(0);
                if (out.size() >= maxLines) {
                    truncated = true;
                    break;
                }
            }
            String rest = word;
            while (fm.stringWidth(rest) > maxW && rest.length() > 1) {
                int cut = rest.length();
                while (cut > 1 && fm.stringWidth(rest.substring(0, cut)) > maxW) cut--;
                out.add(rest.substring(0, cut));
                rest = rest.substring(cut);
                if (out.size() >= maxLines) {
                    truncated = true;
                    break;
                }
            }
            if (truncated) break;
            cur.append(rest);
        }

        if (cur.length() > 0) {
            if (out.size() < maxLines) out.add(cur.toString());
            else truncated = true;
        }

        if (truncated && !out.isEmpty()) {
            int last = out.size() - 1;
            String s = out.get(last);
            while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) {
                s = s.substring(0, s.length() - 1);
            }
            out.set(last, s + "…");
        }
        return out;
    }

    private int badgeOffset(Clip c) {
        boolean speed = c.hasSpeed || Math.abs(c.speedApplied - 1.0) > 0.005;
        boolean inout = c.fadeInApplied > 0 || c.fadeOutApplied > 0
                || c.audioInApplied > 0 || c.audioOutApplied > 0;
        boolean vol = Math.abs(c.volApplied - 1.0) > 0.005;

        int last = -1;
        if (speed) last = 0;
        if (inout) last = 1;
        if (vol) last = 2;
        if (last < 0) return 0;
        return 6 + (last + 1) * 22 + 2;
    }

    // пометки эффектов — всегда слева, чтобы не спорить с 🔇 справа
    private boolean[] badgesOf(Clip c) {
        boolean speed = c.hasSpeed || Math.abs(c.speedApplied - 1.0) > 0.005;
        boolean inout = c.fadeInApplied > 0 || c.fadeOutApplied > 0
                || c.audioInApplied > 0 || c.audioOutApplied > 0;
        boolean vol = !c.audioOff && Math.abs(c.volApplied - 1.0) > 0.005;
        return new boolean[]{speed, inout, vol, c.epic};
    }

    // сколько пометок реально влезает слева, не залезая на 🔇
    private int badgesFit(Clip c, int cw, boolean muted) {
        return badgesFit(badgesOf(c), cw, muted);
    }

    private int badgesFit(boolean[] on, int cw, boolean muted) {
        int n = 0;
        for (boolean b : on) {
            if (b) n++;
        }
        if (n == 0 || cw < 40) return 0;
        int limit = cw - 2 - (muted ? 24 : 0);
        int fit = 0;
        while (fit < n && 6 + fit * 22 + 18 <= limit) fit++;
        return fit;
    }

    // ширина, которую занимают нарисованные пометки (для сдвига названия)
    private int badgesShift(Clip c, int cw, boolean muted) {
        return badgesShift(badgesOf(c), cw, muted);
    }

    private int badgesShift(boolean[] on, int cw, boolean muted) {
        int fit = badgesFit(on, cw, muted);
        return fit == 0 ? 0 : 6 + fit * 22;
    }

    // пометки на блоках наложения — те же иконки, что на видео/аудио
    private boolean[] overlayBadges(TextClip tc) {
        if (tc == null) return new boolean[]{false, false, false, false};
        boolean speed = tc.isMedia() && Math.abs(tc.speedApplied - 1.0) > 0.005;
        boolean inout = tc.fadeIn > 0.001 || tc.fadeOut > 0.001;
        boolean vol = tc.isVideo() && !tc.audioOff && Math.abs(tc.volApplied - 1.0) > 0.005;
        boolean full = tc.fullscreen;   // 4-я иконка (молния) — блок растянут на весь кадр
        return new boolean[]{speed, inout, vol, full};
    }

    private void drawBadges(Graphics2D g2, Clip c, int x1, int cw, int h, boolean muted) {
        drawBadges(g2, badgesOf(c), x1, cw, h, muted);
    }

    private void drawBadges(Graphics2D g2, boolean[] on, int x1, int cw, int h, boolean muted) {
        int fit = badgesFit(on, cw, muted);
        if (fit == 0) return;

        int s = 18;
        int gap = 4;
        int bx = x1 + 6;
        int limit = x1 + cw - 2 - (muted ? 24 : 0);
        int by = 8;

        Shape old = g2.getClip();
        g2.clipRect(x1 + 2, 4, Math.max(0, cw - 4), h - 9);

        int drawn = 0;
        for (int i = 0; i < 4 && drawn < fit; i++) {
            if (!on[i]) continue;

            int x = bx + drawn * (s + gap);
            if (x + s > limit) break;
            drawn++;
            badgeBox(g2, x, by, s);

            if (i == 0) {
                g2.setColor(GREEN);
                g2.fillPolygon(new int[]{x + 3, x + 8, x + 3}, new int[]{by + 5, by + 9, by + 13}, 3);
                g2.fillPolygon(new int[]{x + 9, x + 14, x + 9}, new int[]{by + 5, by + 9, by + 13}, 3);
            } else if (i == 1) {
                g2.setColor(BLUE);
                g2.fillPolygon(new int[]{x + 3, x + 14, x + 14},
                        new int[]{by + 13, by + 13, by + 5}, 3);
            } else if (i == 2) {
                g2.setColor(ORANGE);
                g2.fillRect(x + 4, by + 8, 3, 4);
                g2.fillPolygon(new int[]{x + 7, x + 11, x + 11, x + 7},
                        new int[]{by + 8, by + 4, by + 14, by + 10}, 4);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawArc(x + 9, by + 6, 6, 6, -60, 120);
            } else {
                // «ЭПИК» — молния
                g2.setColor(new Color(0xFF, 0xD5, 0x4A));
                g2.fillPolygon(new int[]{x + 13, x + 6, x + 10, x + 8, x + 15, x + 11},
                        new int[]{by + 2, by + 10, by + 10, by + 17, by + 9, by + 9}, 6);
            }        }

        g2.setClip(old);
    }

    private void badgeBox(Graphics2D g2, int x, int y, int s) {
        g2.setColor(new Color(0, 0, 0, 210));
        g2.fillRoundRect(x, y, s, s, 6, 6);
        g2.setColor(new Color(0xF2, 0xF5, 0xFA));
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawRoundRect(x, y, s, s, 6, 6);
    }

    private void refreshOverlay() {
        updateOpacityButton();
        if (overlayStrip != null) overlayStrip.repaint();
        if (previewArea != null) previewArea.repaint();
    }

    // после любых правок длины — не короче 0,1 с
    private void enforceOverlayMin() {
        boolean changed = false;
        for (TextClip t : overlayClips) {
            if (t.len() < MIN_CLIP - 0.0001) {
                t.end = t.start + MIN_CLIP;
                changed = true;
            }
        }
        if (changed && overlayStrip != null) overlayStrip.repaint();
    }

    private boolean overlapsOther(TextClip self, double s, double e) {
        for (TextClip o : overlayClips) {
            if (o == self) continue;
            if (s < o.end - 1e-6 && e > o.start + 1e-6) return true;
        }
        return false;
    }

    private double maxEndFor(TextClip self) {
        double lim = timelineTotal();
        for (TextClip o : overlayClips) {
            if (o == self) continue;
            if (o.start >= self.start - 1e-6 && o.start < lim) lim = o.start;
        }
        return lim;
    }

    private double minStartFor(TextClip self) {
        double lim = 0;
        for (TextClip o : overlayClips) {
            if (o == self) continue;
            if (o.end <= self.end + 1e-6 && o.end > lim) lim = o.end;
        }
        return lim;
    }

    class OverlayStrip extends JComponent {
        // превью дропа: палка между блоками или зелёный фантом
        double dropStart = -1, dropEnd = -1;
        boolean dropStick = true;

        void setDropPreview(double s, double e, boolean stick) {
            if (Math.abs(s - dropStart) < 1e-6 && Math.abs(e - dropEnd) < 1e-6
                    && stick == dropStick) return;
            dropStart = s;
            dropEnd = e;
            dropStick = stick;
            repaint();
        }

        void clearDropPreview() {
            if (dropStart < 0 && dropEnd < 0) return;
            dropStart = -1;
            dropEnd = -1;
            repaint();
        }

        private TextClip sel;
        private final Set<TextClip> selSet = new HashSet<>();
        private TextClip hoverClip;   // элемент наложения под курсором

        // пересчитать наведение после правок таймлайна
        void refreshHover() {
            hoverClip = hoverX < 0 ? null : clipAtX(hoverX);
        }
        private TextClip dragClip;
        private int dragEdge = -1;
        private int dragStartX;
        private double dragOrigStart;
        private double dragOrigEnd;

        private boolean moving;
        private TextClip moveClip;
        private double moveOrigStart = -1;
        private Timer holdTimer;
        private int movePressX;
        private int moveMouseX = -1;
        boolean moveOutside;   // true = фантом сдвига не рисуем (мышь не на этой дорожке)
        private int hoverX = -1;
        private double snapAt = -1;

        OverlayStrip() {
            setOpaque(true);
            setBackground(new Color(0x26, 0x28, 0x2D));

            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    hoverX = e.getX();
                    hoverClip = clipAtX(e.getX());
                    updateCursor(e.getX());
                    if (textAddMode || moving) repaint();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hoverX = e.getX();
                    updateCursor(e.getX());
                    if (textAddMode) repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hoverX = -1;
                    hoverClip = null;
                    if (!moving) cancelHold();
                    if (!moving) setCursor(Cursor.getDefaultCursor());
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    onPress(e);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (marquee.isActive()) {
                        marquee.update(e.getLocationOnScreen());
                        return;
                    }
                    if (moving) {
                        moveMouseX = e.getX();
                        applyMoveHover(e.getLocationOnScreen());
                        repaint();
                        return;
                    }
                    if (holdTimer != null) {
                        if (Math.abs(e.getX() - movePressX) > 5) cancelHold();
                        else return;
                    }
                    onDrag(e);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (marquee.isActive()) {
                        marquee.update(e.getLocationOnScreen());
                        marquee.finish();
                        return;
                    }
                    cancelHold();
                    if (moving) {
                        finishMove();
                        return;
                    }
                    if (mvClip != null) {   // видео-блок бросили на наложение
                        finishMove();
                        return;
                    }
                    onRelease();
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);

            addMouseWheelListener(e -> {
                if (e.isControlDown()) {
                    double factor = e.getWheelRotation() < 0 ? 1.2 : 1 / 1.2;
                    zoom = Math.max(0.25, Math.min(50.0, zoom * factor));
                    repaintTimeline();
                }
            });
        }

        TextClip selected() {
            return sel;
        }

        // все выделенные элементы наложения (мультивыбор рамкой)
        List<TextClip> selectedList() {
            return new ArrayList<>(selSet);
        }

        void select(TextClip c) {
            if (c != sel) fullscreenLock = null;
            sel = c;
            selSet.clear();
            updateOpacityButton();
            repaint();
        }

        void clearSelection() {
            sel = null;
            selSet.clear();
            fullscreenLock = null;
            updateOpacityButton();
            repaint();
            if (previewArea != null) previewArea.repaint();
        }

        // после автоудаления блоков за концом проекта подчищаем выделение и наведение
        void pruneSelection(List<TextClip> alive) {
            selSet.retainAll(alive);
            if (sel != null && !alive.contains(sel)) sel = null;
            if (hoverClip != null && !alive.contains(hoverClip)) hoverClip = null;
            if (fullscreenLock != null && !alive.contains(fullscreenLock)) fullscreenLock = null;
            repaint();
            if (previewArea != null) previewArea.repaint();
        }

        void selectAll() {
            sel = null;
            selSet.clear();
            selSet.addAll(overlayClips);
            if (!overlayClips.isEmpty()) sel = overlayClips.get(0);
            updateOpacityButton();
            repaint();
            if (previewArea != null) previewArea.repaint();
        }

        void selectInRect(Rectangle r) {
            sel = null;
            selSet.clear();
            for (TextClip c : overlayClips) {
                Rectangle cb = screenBoundsOf(c);
                if (cb != null && r.intersects(cb)) {
                    selSet.add(c);
                    if (sel == null) sel = c;
                }
            }
            repaint();
            if (previewArea != null) previewArea.repaint();
        }

        Rectangle screenBoundsOf(TextClip c) {
            int w = getWidth();
            int x1 = xOf(c.start, w);
            int x2 = xOf(c.end, w);
            Point p = new Point(x1, 4);
            SwingUtilities.convertPointToScreen(p, this);
            return new Rectangle(p.x, p.y, Math.max(1, x2 - x1), Math.max(1, getHeight() - 8));
        }

        void deleteSelected() {
            if (!selSet.isEmpty()) overlayClips.removeAll(selSet);
            else if (sel != null) overlayClips.remove(sel);
            sel = null;
            selSet.clear();
            repaint();
        }

        void cancelDrag() {
            cancelHold();
            stopMovePoll();
            mvClip = null;
            mvText = null;
            // отмена обрезки/перетаскивания наложения
            if (dragClip != null && dragEdge >= 0) {
                dragClip.start = dragOrigStart;
                dragClip.end = dragOrigEnd;
                refreshOverlay();
            }
            dragClip = null;
            dragEdge = -1;
            moving = false;
            moveClip = null;
            moveOrigStart = -1;
            moveOutside = false;
            snapAt = -1;
            setCursor(Cursor.getDefaultCursor());
            repaint();
        }

        // перенос ушёл на видеодорожку — своё состояние сбрасываем без применения
        void abortMoveState() {
            cancelHold();
            moving = false;
            moveClip = null;
            moveOrigStart = -1;
            moveMouseX = -1;
            moveOutside = false;
            snapAt = -1;
            setCursor(Cursor.getDefaultCursor());
            repaintTimeline();
            repaint();
        }

        boolean isBusy() {
            return dragClip != null || moving || holdTimer != null;
        }

        private double total() {
            return timelineTotal();
        }

        private double viewDuration() {
            if (videoStrip != null) return videoStrip.viewDurationShared();
            double t = total();
            if (t <= 0) return 0;
            return Math.max(0.0001, t / zoom);
        }

        private double viewStart() {
            if (videoStrip != null) return videoStrip.viewStartShared();
            double t = total();
            double vd = viewDuration();
            if (vd >= t) return 0;
            return Math.max(0, Math.min(t - vd, activePlayhead() - vd / 2));
        }

        private int xOf(double t, int w) {
            int left = 15;
            int right = Math.max(16, w - 1);
            double tot = total();
            if (tot <= 0) return left;
            double vd = viewDuration();
            double vs = viewStart();
            return left + (int) Math.round((t - vs) / vd * (right - left));
        }

        private double timeAtX(int x) {
            int w = getWidth();
            int left = 15;
            int right = Math.max(16, w - 1);
            double tot = total();
            if (tot <= 0) return 0;
            double vd = viewDuration();
            double vs = viewStart();
            double v = (x - left) / (double) (right - left);
            return Math.max(0, Math.min(tot, vs + v * vd));
        }

        private TextClip clipAtX(int x) {
            double t = timeAtX(x);
            for (TextClip c : overlayClips) {
                if (t >= c.start && t < c.end) return c;
            }
            return null;
        }

        private int[] boundsOf(TextClip c) {
            int w = getWidth();
            return new int[]{xOf(c.start, w), xOf(c.end, w)};
        }

        private List<Double> snapTargets() {
            List<Double> out = new ArrayList<>();
            out.add(0.0);
            double pps = Math.max(0.0001, (Math.max(16, getWidth() - 1) - 15)
                    / Math.max(0.0001, viewDuration()));
            double acc = 0;
            int n = videoClips.size();
            for (int i = 0; i < n; i++) {
                Clip c = videoClips.get(i);
                double s = acc + c.headGap;
                double e = s + c.len();
                // такие же отступы, как при рисовании: блок в переходе ужат, а середина
                // перехода — это стык. Липнем к видимому краю блока, не к «del».
                int cw = Math.max(2, Math.abs(xOf(e, getWidth()) - xOf(s, getWidth())));
                int gapMax = Math.max(0, (cw - 3) / 2);
                int gl = 0, gr = 0;
                if (i > 0 && videoClips.get(i - 1).transitionAfter) gl = Math.min(9, Math.max(1, cw / 3));
                if (i < n - 1 && c.transitionAfter) gr = Math.min(9, Math.max(1, cw / 3));
                gl = Math.min(gl, gapMax);
                gr = Math.min(gr, gapMax);
                out.add(s + gl / pps);
                out.add(e - gr / pps);
                acc = e;
            }
            double aTotal = trackTotal(audioClips);
            if (aTotal > acc + 0.001) out.add(aTotal);
            // края других текстовых блоков
            for (TextClip tc : overlayClips) {
                if (tc == moveClip || tc == dragClip) continue;
                out.add(tc.start);
                out.add(tc.end);
            }
            if (moving && moveOrigStart >= 0) out.add(moveOrigStart);
            return out;
        }

        private double movePreviewStart() {
            if (moveClip == null) return 0;
            double len = moveClip.len();
            double t = timeAtX(moveMouseX);
            double ns = t - len / 2;
            // при переносе липнем только началом блока
            double s1 = snapTime(ns, moveClip);
            if (Math.abs(s1 - ns) > 0.0001) ns = s1;
            return Math.max(0, Math.min(Math.max(0, total() - len), ns));
        }

        private double snapTime(double t, TextClip except) {
            int w = getWidth();
            double pxPerSec = (Math.max(16, w - 1) - 15) / Math.max(0.0001, viewDuration());
            double tol = 10.0 / Math.max(0.001, pxPerSec);
            double best = t;
            double bestD = tol;
            boolean snapped = false;
            for (double edge : snapTargets()) {
                double d = Math.abs(t - edge);
                if (d < bestD) {
                    bestD = d;
                    best = edge;
                    snapped = true;
                }
            }
            snapAt = snapped ? best : -1;
            return best;
        }

        private void updateCursor(int x) {
            if (textAddMode) {
                setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
                return;
            }
            if (moving) {
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                return;
            }
            TextClip c = clipAtX(x);
            if (c != null && c == sel) {
                int[] b = boundsOf(c);
                if (b != null) {
                    int bw = Math.max(1, b[1] - b[0]);
                    int tol = Math.max(3, Math.min(8, bw / 3));
                    if (Math.abs(x - b[0]) <= tol || Math.abs(x - b[1]) <= tol) {
                        setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
                        return;
                    }
                }
            }
            setCursor(Cursor.getDefaultCursor());
        }

        private void onPress(MouseEvent e) {
            selectionByCtrlA = false;   // клик мышью — обычный режим, не Ctrl+A
            if (SwingUtilities.isRightMouseButton(e)) {
                // ПКМ по блоку — только выделить, плейхед и вид не трогаем
                TextClip hitR = clipAtX(e.getX());
                if (hitR != null) {
                    sel = hitR;
                    selSet.clear();
                    selSet.add(hitR);
                    selectedClip = null;
                    selection.clear();
                    lastSelTrack = 2;
                    updateOpacityButton();
                    repaint();
                    if (previewArea != null) previewArea.repaint();
                    return;
                }
                sel = null;
                selSet.clear();
                selectedClip = null;
                selection.clear();
                marquee.begin(e.getLocationOnScreen());
                repaintTimeline();
                return;
            }
            if (!SwingUtilities.isLeftMouseButton(e)) return;

            if (textAddMode) {
                double t = snapTime(timeAtX(e.getX()), null);
                double end = Math.min(total(), t + 1.0);
                if (end - t < MIN_CLIP) end = t + MIN_CLIP;
                if (overlapsOther(null, t, end)) {
                    flashNoDrop();
                    return;
                }
                pushUndo();
                TextClip nc = new TextClip(t, end, T("Text", "Текст"));
                overlayClips.add(nc);
                sel = nc;
                textAddMode = false;
                if (textBtn instanceof FlatButton) ((FlatButton) textBtn).setActive(false);
                setCursor(Cursor.getDefaultCursor());
                if (playing) stopPlayback();
                setTrackPlayhead(0, t);
                refreshOverlay();
                return;
            }

            TextClip hit = clipAtX(e.getX());

            if (hit != null && e.getClickCount() >= 2) {
                sel = hit;
                cropFocus = 1;
                lastSelTrack = 2;
                repaint();
                if (!hit.isMedia()) showTextDialog(hit);
                return;
            }

            if (hit == null) {
                sel = null;
                selSet.clear();
                cropFocus = 0;
                selectedClip = null;
                selection.clear();
                lastSelTrack = -1;
                repaintTimeline();
                if (previewArea != null) previewArea.repaint();
                repaint();
                return;
            }

            if (hit == sel) {
                int[] b = boundsOf(hit);
                if (b != null) {
                    int bw = Math.max(1, b[1] - b[0]);
                    int tol = Math.max(3, Math.min(8, bw / 3));
                    int dl = Math.abs(e.getX() - b[0]);
                    int dr = Math.abs(e.getX() - b[1]);
                    if (Math.min(dl, dr) <= tol) {
                        pushUndo();
                        dragClip = hit;
                        dragEdge = dl <= dr ? 0 : 1;
                        dragStartX = e.getX();
                        dragOrigStart = hit.start;
                        dragOrigEnd = hit.end;
                        frozenViewTotal = timelineTotal();
                        return;
                    }
                }
            }

            sel = hit;
            selSet.clear();
            lastSelTrack = 2;   // эффекты и клавиши — на наложение
            cropFocus = 1;   // обрезка теперь относится к наложению
            cancelCropMode();
            updateOpacityButton();
            if (previewArea != null) previewArea.repaint();
            armMove(hit, e.getX());
            repaint();
        }

        private void onDrag(MouseEvent e) {
            if (dragClip == null) return;
            double t = timeAtX(e.getX());
            if (dragEdge == 1) {
                double lim = maxEndFor(dragClip);
                double nt = Math.min(lim, Math.max(dragClip.start + MIN_CLIP, snapTime(t, dragClip)));
                dragClip.end = Math.max(dragClip.start + MIN_CLIP, nt);
            } else {
                double lim = minStartFor(dragClip);
                double nt = Math.max(lim, Math.min(dragClip.end - MIN_CLIP, snapTime(t, dragClip)));
                dragClip.start = Math.min(dragClip.end - MIN_CLIP, Math.max(0, nt));
            }
            refreshOverlay();
        }

        private void onRelease() {
            if (dragClip == null) return;
            dragClip = null;
            dragEdge = -1;
            snapAt = -1;
            frozenViewTotal = null;
            enforceOverlayMin();
            refreshOverlay();
        }

        private void clearSnap() {
            snapAt = -1;
        }

        private void armMove(TextClip c, int x) {
            cancelHold();
            movePressX = x;
            holdTimer = new Timer(500, ev -> {
                holdTimer = null;
                if (c == null || !overlayClips.contains(c)) return;
                moving = true;
                moveClip = c;
                moveOrigStart = c.start;
                moveMouseX = movePressX;
                sel = c;
                if (playing) stopPlayback();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                beginMovePoll(c);
                repaint();
            });
            holdTimer.setRepeats(false);
            holdTimer.start();
        }

        private void cancelHold() {
            if (holdTimer != null) {
                holdTimer.stop();
                holdTimer = null;
            }
        }

        private void commitMove() {
            TextClip c = moveClip;
            if (c == null) {
                moving = false;
                moveClip = null;
                moveOrigStart = -1;
                snapAt = -1;
                repaint();
                return;
            }
            double len = c.len();
            double ns = movePreviewStart();
            moving = false;
            moveClip = null;
            moveOrigStart = -1;
            moveOutside = false;
            snapAt = -1;
            setCursor(Cursor.getDefaultCursor());
            // текст не должен налезать на другой текст
            if (overlapsOther(c, ns, ns + len)) {
                refreshOverlay();
                return;
            }
            if (Math.abs(ns - c.start) < 1e-6) {
                refreshOverlay();   // остался на месте — история не нужна
                return;
            }
            pushUndo();
            c.start = ns;
            c.end = ns + len;
            refreshOverlay();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0x26, 0x28, 0x2D));
            g2.fillRect(0, 0, w, h);

            g2.setColor(OVERLAY_CLIP);
            g2.fillRect(0, 0, 14, h);
            g2.setColor(LINE);
            g2.drawLine(14, 0, 14, h);

            if (overlayClips.isEmpty() && !textAddMode) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(new Color(0x8A, 0x90, 0x9A));
                g2.drawString(T("Text over the video — press TEXT, or drop an image here",
                        "Текст поверх видео — нажми ТЕКСТ или брось сюда картинку"), 22, h / 2 + 4);
            }

            Shape stripClip = g2.getClip();
            g2.clipRect(15, 0, Math.max(0, w - 15), h);

            for (TextClip c : overlayClips) {
                int x1 = xOf(c.start, w);
                int x2 = xOf(c.end, w);
                if (x2 < 15 || x1 > w) continue;

                int bw = Math.max(2, x2 - x1);

                Color base = c.isVideo() ? VIDEO_OVERLAY_CLIP : (c.isImage() ? IMAGE_CLIP : TEXT_CLIP);
                if (c.isVideo() && c.audioOff) base = CLIP_OFF;   // обезвученное видео — серое, как на видеодорожке
                g2.setColor(base);
                g2.fillRect(x1 + 1, 4, Math.max(2, bw - 1), h - 9);

                g2.setColor(new Color(0x1A, 0x1C, 0x20, 220));
                g2.drawLine(x1 + bw - 1, 4, x1 + bw - 1, h - 5);

                // превью внутри блока — как на видеодорожке
                Image th = null;
                if (c.isMedia()) {
                    if (c.isVideo()) {
                        requestOverlayStripThumb(c);
                        th = c.stripThumb != null ? c.stripThumb : c.vidFrame;
                    } else {
                        th = overlayImageOf(c);
                    }
                }
                boolean hasThumb = false;
                if (th != null && bw > 2) {
                    // 1 в 1 как на видеодорожке: всегда 16:9, по высоте блока, сжимается вместе с блоком
                    int maxTh = h - 17;
                    int maxTw = Math.max(1, bw - 8);
                    int thh = maxTh;
                    int tw = (int) Math.round(thh * 16.0 / 9.0);
                    if (tw > maxTw) {
                        tw = maxTw;
                        thh = Math.max(1, (int) Math.round(tw * 9.0 / 16.0));
                    }
                    if (tw >= 2 && thh >= 2) {
                        int ty = 4 + Math.max(0, (h - 9 - thh) / 2);
                        g2.drawImage(th, x1 + 4, ty, tw, thh, null);
                        hasThumb = true;
                    }
                }

                Shape old = g2.getClip();
                g2.clipRect(x1 + 3, 4, Math.max(0, bw - 6), h - 9);

                // пометки эффектов — как на видео/аудио дорожках
                boolean[] badges = overlayBadges(c);
                int bShift = hasThumb ? 0 : badgesShift(badges, bw, false);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, bw >= 90 ? 11 : 9));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String txt = hasThumb ? "" : (c.isMedia()
                        ? ((c.isVideo() ? "▶ " : "▣ ") + c.image.getName())
                        : (c.text == null ? "" : c.text.replace('\n', ' ').trim()));
                int avail = bw - 12 - bShift;
                if (avail > 4 && !txt.isEmpty()) {
                    if (fm.stringWidth(txt) > avail) {
                        StringBuilder cut = new StringBuilder();
                        for (char ch : txt.toCharArray()) {
                            if (fm.stringWidth(cut.toString() + ch + "…") > avail) break;
                            cut.append(ch);
                        }
                        txt = cut.length() == 0 ? "" : cut + "…";
                    }
                    if (!txt.isEmpty()) g2.drawString(txt, x1 + 6 + bShift, h / 2 + 4);
                }

                g2.setClip(old);

                drawBadges(g2, badges, x1 + 1, Math.max(2, bw - 1), h, false);

                // звук выключен — тот же кружок, что на видеодорожке
                if (c.isVideo() && c.audioOff && bw >= 50) {
                    int mx = x1 + bw - 20;
                    g2.setColor(new Color(0, 0, 0, 175));
                    g2.fillOval(mx, 7, 15, 15);
                    g2.setColor(RED);
                    g2.setStroke(new BasicStroke(2.0f));
                    g2.drawOval(mx + 2, 9, 11, 11);
                    g2.drawLine(mx + 4, 18, mx + 11, 11);
                    g2.setStroke(new BasicStroke(1f));
                }

                if (c == sel || selSet.contains(c)) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.drawRect(x1 + 1, 4, Math.max(2, bw - 1), h - 9);
                }

                if (moving && c == moveClip) {
                    g2.setColor(new Color(0x14, 0x16, 0x1A, 175));
                    g2.fillRect(x1 + 1, 4, Math.max(2, bw - 1), h - 9);
                }
            }

            if (dropStart >= 0) {
                int gx1 = xOf(dropStart, w);
                int gx2 = xOf(dropEnd, w);
                if (dropStick) {
                    // палка — вставка между блоками
                    g2.setColor(new Color(0x9B, 0xD7, 0x9A, 230));
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(gx1, 2, gx1, h - 2);
                    g2.setStroke(new BasicStroke(1f));
                } else {
                    // зелёный фантом — реальной длительности по шкале таймлайна
                    int gw = Math.max(4, Math.min(gx2 - gx1, w - gx1 - 2));
                    int gx = Math.min(gx1, Math.max(15, w - gw - 2));
                    g2.setColor(new Color(0x9B, 0xD7, 0x9A, 80));
                    g2.fillRoundRect(gx, 4, gw, h - 9, 8, 8);
                    g2.setColor(new Color(0x9B, 0xD7, 0x9A, 220));
                    g2.setStroke(new BasicStroke(1.6f));
                    g2.drawRoundRect(gx, 4, gw, h - 9, 8, 8);
                    g2.setStroke(new BasicStroke(1f));
                }
            }

            if ((dragClip != null || mvClip != null) && snapAt >= 0) {
                int sx = xOf(snapAt, w);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 220));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(sx, 2, sx, h - 2);
            }

            if (textAddMode && hoverX >= 15) {
                double t = snapTime(timeAtX(hoverX), null);
                int gx1 = xOf(t, w);
                int gx2 = xOf(Math.min(total(), t + 1.0), w);
                int gw = Math.max(6, gx2 - gx1);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 55));
                g2.fillRoundRect(gx1, 4, gw, h - 9, 8, 8);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 200));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(gx1, 4, gw, h - 9, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(gx1, 2, gx1, h - 2);
            }

            if (moving && moveClip != null && !moveOutside) {
                double len = moveClip.len();
                double ns = movePreviewStart();
                int gx1 = xOf(ns, w);
                int gx2 = xOf(ns + len, w);
                int gw = Math.max(6, gx2 - gx1);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 55));
                g2.fillRoundRect(gx1, 4, gw, h - 9, 8, 8);
                g2.setColor(new Color(0x9B, 0xD7, 0x9A, 200));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(gx1, 4, gw, h - 9, 8, 8);

                // линия — только когда блок зацепился за стык/край
                if (snapAt >= 0) {
                    int sx = xOf(snapAt, w);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(sx, 2, sx, h - 2);
                }
            }

            g2.setClip(stripClip);
            paintNoDrop(g2, this);
            paintMarquee(g2, this);
            g2.dispose();
        }
    }

    class TimelineBar extends JComponent {
        TimelineBar() {
            setPreferredSize(new Dimension(0, 40));
            setMinimumSize(new Dimension(0, 40));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            MouseInputAdapter a = new MouseInputAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (textAddMode) return;
                    if (playing) {
                        seekPlayback(e.getX());
                        return;
                    }
                    seek(e.getX());
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (textAddMode) return;
                    if (playing) {
                        seekPlayback(e.getX());
                        return;
                    }
                    seek(e.getX());
                }
            };
            addMouseListener(a);
            addMouseMotionListener(a);

        }

        private static final int LEFT = 5;
        private static final int RIGHT_INSET = 19;

        private double total() {
            // пока тянешь край блока — шкала не пересчитывает масштаб
            return frozenViewTotal != null ? frozenViewTotal : timelineTotal();
        }

        private void seek(int x) {
            int w = getWidth();
            int usable = Math.max(1, (w - RIGHT_INSET) - LEFT);
            double tot = total();
            if (tot <= 0) return;
            double v = (x - LEFT) / (double) usable;
            setBothPlayheads(Math.max(0, Math.min(1, v)) * tot);
        }

        // клик по шкале во время плея — seek без остановки
        private void seekPlayback(int x) {
            int w = getWidth();
            int usable = Math.max(1, (w - RIGHT_INSET) - LEFT);
            double tot = total();
            if (tot <= 0) return;
            double v = (x - LEFT) / (double) usable;
            double t = Math.max(0, Math.min(1, v)) * tot;
            t = Math.min(t, Math.max(0, tot - 0.001));
            playTime = t;
            lastTickNanos = System.nanoTime();
            seekAudio(t);
            if (stream != null) stream.stop();
            applyPlayTime(t);
        }

        private double pickStep(double tot, int usable, int labelW) {
            double[] steps = {0.5, 1, 2, 5, 10, 15, 30, 60, 120, 300, 600,
                    900, 1800, 3600, 7200, 18000, 36000, 72000};
            for (double s : steps) {
                if (tot <= 0) return 1;
                if (s / tot * usable >= labelW) return s;
            }
            return steps[steps.length - 1];
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int baseline = Math.max(9, getHeight() / 2);
            double tot = total();

            int x0 = LEFT;
            int xEnd = Math.max(x0 + 1, w - RIGHT_INSET);
            int usable = xEnd - x0;

            g2.setColor(new Color(0x8A, 0x90, 0x9A));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(x0, baseline, xEnd, baseline);

            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(x0, baseline - 5, x0, baseline + 5);
            g2.drawLine(xEnd, baseline - 5, xEnd, baseline + 5);

            if (tot > 0) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                FontMetrics fm = g2.getFontMetrics();
                int labelW = fm.stringWidth(fmtStep(tot, 1)) + 18;
                double step = pickStep(tot, usable, labelW);

                for (double t = 0; t <= tot + 1e-6; t += step) {
                    int x = x0 + (int) Math.round(t / tot * usable);
                    g2.setColor(new Color(0x8A, 0x90, 0x9A));
                    g2.drawLine(x, baseline, x, baseline + 5);
                    g2.setColor(MUTED);
                    String s = fmtStep(t, step);
                    int tx = x - fm.stringWidth(s) / 2;
                    tx = Math.max(2, Math.min(w - 2 - fm.stringWidth(s), tx));
                    g2.drawString(s, tx, baseline + 14);
                }
            }

            double ph = activePlayhead();
            if (tot > 0) {
                int kx = x0 + (int) Math.round(ph / tot * usable);
                kx = Math.max(6, Math.min(w - 6, kx));
                g2.setColor(CYAN);
                g2.fillOval(kx - 6, baseline - 6, 12, 12);
                g2.setColor(new Color(0x1A, 0x1C, 0x20));
                g2.drawOval(kx - 6, baseline - 6, 12, 12);
            }

            g2.dispose();
        }
    }

}
