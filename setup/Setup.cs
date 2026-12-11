using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Text;
using System.Threading;
using System.Windows.Forms;
using Microsoft.Win32;

namespace ZimCutSetup
{
    static class C
    {
        public static readonly Color Bg = Color.FromArgb(43, 45, 50);
        public static readonly Color Head = Color.FromArgb(51, 54, 60);
        public static readonly Color Panel = Color.FromArgb(58, 61, 68);
        public static readonly Color PanelHot = Color.FromArgb(76, 80, 90);
        public static readonly Color PanelDown = Color.FromArgb(70, 73, 80);
        public static readonly Color Field = Color.FromArgb(46, 49, 54);
        public static readonly Color Text = Color.FromArgb(237, 239, 242);
        public static readonly Color Muted = Color.FromArgb(179, 185, 195);
        public static readonly Color Line = Color.FromArgb(69, 73, 83);
        public static readonly Color Green = Color.FromArgb(155, 215, 154);
        public static readonly Color GreenHot = Color.FromArgb(178, 233, 177);
        public static readonly Color GreenDown = Color.FromArgb(127, 180, 126);
        public static readonly Color Dark = Color.FromArgb(32, 36, 41);
        public static readonly Color Red = Color.FromArgb(224, 91, 74);
    }

    static class P
    {
        public const string Name = "ZimCut";
        public const string Version = "1.0.0";
        public const string Author = "Zimberkik";
        public const string Payload = "payload.zip";
    }

    // ---------- плоская кнопка ----------
    class FlatBtn : Button
    {
        public Color BaseColor = C.Panel, HotColor = C.PanelHot, DownColor = C.PanelDown, TextColor = C.Text;
        bool hot, down;

        public FlatBtn()
        {
            FlatStyle = FlatStyle.Flat;
            FlatAppearance.BorderSize = 0;
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.OptimizedDoubleBuffer
                     | ControlStyles.UserPaint | ControlStyles.ResizeRedraw, true);
            Cursor = Cursors.Hand;
        }

        protected override void OnMouseEnter(EventArgs e) { hot = true; Invalidate(); base.OnMouseEnter(e); }
        protected override void OnMouseLeave(EventArgs e) { hot = false; down = false; Invalidate(); base.OnMouseLeave(e); }
        protected override void OnMouseDown(MouseEventArgs e) { down = true; Invalidate(); base.OnMouseDown(e); }
        protected override void OnMouseUp(MouseEventArgs e) { down = false; Invalidate(); base.OnMouseUp(e); }

        protected override void OnPaint(PaintEventArgs e)
        {
            Color c = !Enabled ? Color.FromArgb(60, 64, 70) : (down ? DownColor : (hot ? HotColor : BaseColor));
            using (SolidBrush b = new SolidBrush(c)) e.Graphics.FillRectangle(b, ClientRectangle);
            TextRenderer.DrawText(e.Graphics, Text, Font, ClientRectangle,
                Enabled ? TextColor : C.Muted,
                TextFormatFlags.HorizontalCenter | TextFormatFlags.VerticalCenter | TextFormatFlags.EndEllipsis);
        }
    }

    // ---------- прогресс-бар ----------
    class Bar : Control
    {
        double v = 0;
        public double Value
        {
            get { return v; }
            set { v = value < 0 ? 0 : (value > 1 ? 1 : value); Invalidate(); }
        }

        public Bar()
        {
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.OptimizedDoubleBuffer
                     | ControlStyles.UserPaint | ControlStyles.ResizeRedraw, true);
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            e.Graphics.Clear(Color.FromArgb(38, 40, 45));
            int w = (int)Math.Round(Width * v);
            if (w > 0)
                using (SolidBrush b = new SolidBrush(C.Green)) e.Graphics.FillRectangle(b, 0, 0, w, Height);
            using (Pen p = new Pen(C.Line)) e.Graphics.DrawRectangle(p, 0, 0, Width - 1, Height - 1);
        }
    }

    // ---------- реестр / ассоциации ----------
    static class Assoc
    {
        public static string DefaultDir()
        {
            return Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                                "Programs", "ZimCut");
        }

        public static void Write(RegistryKey root, string dir)
        {
            string exe = Path.Combine(dir, "ZimCut.exe");
            using (RegistryKey cl = root.CreateSubKey("Software\\Classes"))
            {
                Put(cl, ".zim", "ZimCut.Project");
                Put(cl, ".zimundo", "ZimCut.Undo");
                ProgId(cl, "ZimCut.Project", "ZimCut Project", Path.Combine(dir, "zimcut.ico"), exe);
                ProgId(cl, "ZimCut.Undo", "ZimCut Undo", Path.Combine(dir, "zimundo.ico"), exe);
            }
        }

        static void Put(RegistryKey cl, string name, string value)
        {
            using (RegistryKey k = cl.CreateSubKey(name)) k.SetValue("", value, RegistryValueKind.String);
        }

        static void ProgId(RegistryKey cl, string id, string desc, string icon, string exe)
        {
            using (RegistryKey k = cl.CreateSubKey(id))
            {
                k.SetValue("", desc, RegistryValueKind.String);
                using (RegistryKey di = k.CreateSubKey("DefaultIcon"))
                    di.SetValue("", icon + ",0", RegistryValueKind.String);
                using (RegistryKey sh = k.CreateSubKey("shell"))
                using (RegistryKey op = sh.CreateSubKey("open"))
                using (RegistryKey cmd = op.CreateSubKey("command"))
                    cmd.SetValue("", "\"" + exe + "\" \"%1\"", RegistryValueKind.String);
            }
        }

        public static void Remove(RegistryKey root)
        {
            try
            {
                using (RegistryKey cl = root.OpenSubKey("Software\\Classes", true))
                {
                    if (cl == null) return;
                    string[] names = { ".zim", ".zimundo", "ZimCut.Project", "ZimCut.Undo" };
                    for (int i = 0; i < names.Length; i++)
                    {
                        try { cl.DeleteSubKeyTree(names[i], false); }
                        catch { }
                    }
                }
            }
            catch { }
        }
    }

    // ---------- сама установка ----------
    static class Installer
    {
        public static void KillApp()
        {
            try
            {
                foreach (Process p in Process.GetProcessesByName("ZimCut"))
                {
                    try { p.Kill(); p.WaitForExit(4000); }
                    catch { }
                }
            }
            catch { }
        }

        public static long DirSize(string dir)
        {
            long sum = 0;
            try
            {
                foreach (string f in Directory.GetFiles(dir, "*", SearchOption.AllDirectories))
                {
                    try { sum += new FileInfo(f).Length; }
                    catch { }
                }
            }
            catch { }
            return sum;
        }

        static void Extract(string dir, Action<double> progress, Action<string> status)
        {
            Stream s = Assembly.GetExecutingAssembly().GetManifestResourceStream(P.Payload);
            if (s == null) throw new Exception("В установщике нет данных приложения (payload).");

            using (s)
            using (ZipArchive zip = new ZipArchive(s, ZipArchiveMode.Read))
            {
                int total = zip.Entries.Count;
                int i = 0;
                foreach (ZipArchiveEntry e in zip.Entries)
                {
                    i++;
                    string rel = e.FullName.Replace('/', Path.DirectorySeparatorChar);
                    if (rel.EndsWith("\\")) continue;
                    string dest = Path.Combine(dir, rel);
                    string d = Path.GetDirectoryName(dest);
                    if (!string.IsNullOrEmpty(d) && !Directory.Exists(d)) Directory.CreateDirectory(d);
                    if (e.Length == 0 && rel.EndsWith(".empty")) continue;
                    try { e.ExtractToFile(dest, true); }
                    catch (Exception ex) { throw new Exception("Не удалось записать " + dest + ": " + ex.Message); }

                    if (progress != null && (i % 2 == 0 || i == total))
                        progress(0.03 + 0.72 * i / total);
                    if (status != null && (i % 20 == 0 || i == total))
                        status("Распаковка: " + i + " / " + total);
                }
            }
        }

        static void MakeShortcut(string lnk, string target, string work, string icon)
        {
            try
            {
                Type t = Type.GetTypeFromProgID("WScript.Shell");
                if (t == null) return;
                object shell = Activator.CreateInstance(t);
                object sc = t.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod, null, shell, new object[] { lnk });
                Type st = sc.GetType();
                st.InvokeMember("TargetPath", BindingFlags.SetProperty, null, sc, new object[] { target });
                st.InvokeMember("WorkingDirectory", BindingFlags.SetProperty, null, sc, new object[] { work });
                st.InvokeMember("IconLocation", BindingFlags.SetProperty, null, sc, new object[] { icon });
                st.InvokeMember("Description", BindingFlags.SetProperty, null, sc, new object[] { "ZimCut — видеоредактор" });
                st.InvokeMember("Save", BindingFlags.InvokeMethod, null, sc, null);
            }
            catch { }
        }

        static void WriteFfmpegPath(string dir)
        {
            try
            {
                string bin = Path.Combine(dir, "app", "ffmpeg", "bin");
                if (!File.Exists(Path.Combine(bin, "ffmpeg.exe"))) return;
                string cfg = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData),
                                          "ZimCut", "Config");
                Directory.CreateDirectory(cfg);
                File.WriteAllText(Path.Combine(cfg, "ffmpeg-path.txt"), bin, new UTF8Encoding(false));
            }
            catch { }
        }

        static void WriteUninstall(string dir, long size)
        {
            using (RegistryKey k = Registry.CurrentUser.CreateSubKey(
                       "Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\ZimCut"))
            {
                k.SetValue("DisplayName", "ZimCut " + P.Version, RegistryValueKind.String);
                k.SetValue("DisplayVersion", P.Version, RegistryValueKind.String);
                k.SetValue("Publisher", "ZimSoft / " + P.Author, RegistryValueKind.String);
                k.SetValue("DisplayIcon", Path.Combine(dir, "ZimCut.exe") + ",0", RegistryValueKind.String);
                k.SetValue("InstallLocation", dir, RegistryValueKind.String);
                k.SetValue("UninstallString", "\"" + Path.Combine(dir, "ZimCutUninstall.exe") + "\"", RegistryValueKind.String);
                k.SetValue("NoModify", 1, RegistryValueKind.DWord);
                k.SetValue("NoRepair", 1, RegistryValueKind.DWord);
                k.SetValue("EstimatedSize", (int)Math.Max(1, size / 1024), RegistryValueKind.DWord);
            }
        }

        static bool ElevateAssoc(string dir)
        {
            try
            {
                ProcessStartInfo psi = new ProcessStartInfo(Application.ExecutablePath,
                        "/assoc-machine \"" + dir + "\"");
                psi.UseShellExecute = true;
                psi.Verb = "runas";
                psi.WindowStyle = ProcessWindowStyle.Hidden;
                using (Process p = Process.Start(psi))
                {
                    p.WaitForExit();
                    return p.ExitCode == 0;
                }
            }
            catch { return false; }
        }

        // mode: none | user | all.  Возвращает предупреждение или null.
        public static string Run(string dir, string mode, bool desktop, bool startMenu,
                                 Action<double> progress, Action<string> status)
        {
            string warning = null;
            dir = Path.GetFullPath(dir);
            if (progress != null) progress(0.01);
            if (status != null) status("Подготовка…");

            KillApp();
            if (!Directory.Exists(dir)) Directory.CreateDirectory(dir);

            Extract(dir, progress, status);

            WriteFfmpegPath(dir);

            if (progress != null) progress(0.80);
            if (status != null) status("Файлы на месте");

            // ассоциации
            if (mode == "user" || mode == "all")
            {
                if (status != null) status("Ассоциации файлов…");
                if (mode == "user")
                {
                    Assoc.Write(Registry.CurrentUser, dir);
                }
                else
                {
                    if (!ElevateAssoc(dir))
                        warning = "Права администратора не получены — ассоциации для всех пользователей не установлены.";
                    else
                        warning = null;
                }
            }
            else
            {
                // «без» — подчищаем возможные старые ассоциации этого пользователя
                Assoc.Remove(Registry.CurrentUser);
            }

            if (progress != null) progress(0.90);
            if (status != null) status("Ярлыки…");

            string exe = Path.Combine(dir, "ZimCut.exe");
            if (desktop)
                MakeShortcut(Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory),
                           "ZimCut.lnk"), exe, dir, exe);
            if (startMenu)
            {
                string menu = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.Programs), "ZimCut");
                Directory.CreateDirectory(menu);
                MakeShortcut(Path.Combine(menu, "ZimCut.lnk"), exe, dir, exe);
            }

            if (status != null) status("Запись в «Программы и компоненты»…");
            WriteUninstall(dir, (long)(DirSize(dir) * 1.08)); // кластеры и мелочь сверху
            if (progress != null) progress(1.0);
            if (status != null) status("Готово");
            return warning;
        }
    }

    // ---------- главная форма ----------
    class SetupForm : Form
    {
        TextBox dirBox;
        RadioButton rNone, rUser, rAll;
        CheckBox cbDesktop, cbStart, cbLaunch;
        FlatBtn btnInstall, btnBrowse, btnCancel;
        Bar bar;
        Label status;
        bool finished, busy;
        const int WM_NCLBUTTONDOWN = 0xA1, HTCAPTION = 0x2;

        [DllImport("user32.dll")] static extern bool ReleaseCapture();
        [DllImport("user32.dll")] static extern IntPtr SendMessage(IntPtr hWnd, int msg, int wParam, int lParam);

        public SetupForm()
        {
            Text = "ZimCut Setup";
            FormBorderStyle = FormBorderStyle.None;
            StartPosition = FormStartPosition.CenterScreen;
            ClientSize = new Size(800, 626);
            BackColor = C.Bg;
            Font = new Font("Segoe UI", 9.5f);
            DoubleBuffered = true;
            try { Icon = new Icon(Assembly.GetExecutingAssembly()
                    .GetManifestResourceStream("appicon.ico"), 32, 32); }
            catch { try { Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath); } catch { } }

            BuildHeader();
            BuildBody();
            BuildFooter();
        }

        // --- шапка ---
        Panel header;
        void BuildHeader()
        {
            header = new Panel();
            header.SetBounds(0, 0, ClientSize.Width, 92);
            header.BackColor = C.Head;
            Controls.Add(header);

            header.MouseDown += Drag;

            PictureBox pic = new PictureBox();
            pic.SetBounds(30, 18, 56, 56);
            pic.SizeMode = PictureBoxSizeMode.Zoom;
            try { pic.Image = new Icon(Assembly.GetExecutingAssembly()
                    .GetManifestResourceStream("appicon.ico"), 64, 64).ToBitmap(); }
            catch { }
            pic.MouseDown += Drag;
            header.Controls.Add(pic);

            Label t = new Label();
            t.Text = "ZimCut";
            t.Font = new Font("Segoe UI", 26f, FontStyle.Bold);
            t.ForeColor = C.Text;
            t.SetBounds(100, 14, 300, 46);
            t.MouseDown += Drag;
            header.Controls.Add(t);

            Label sub = new Label();
            sub.Text = "Видеоредактор  ·  " + P.Version;
            sub.ForeColor = C.Muted;
            sub.SetBounds(103, 58, 400, 22);
            sub.MouseDown += Drag;
            header.Controls.Add(sub);

            Label x = new Label();
            x.Text = "X";
            x.Font = new Font("Segoe UI", 10.5f, FontStyle.Bold);
            x.ForeColor = C.Muted;
            x.TextAlign = ContentAlignment.MiddleCenter;
            x.SetBounds(ClientSize.Width - 46, 10, 36, 30);
            x.Cursor = Cursors.Hand;
            x.Click += delegate { Close(); };
            x.MouseEnter += delegate { x.ForeColor = C.Text; x.BackColor = C.Red; };
            x.MouseLeave += delegate { x.ForeColor = C.Muted; x.BackColor = C.Head; };
            header.Controls.Add(x);
        }

        void Drag(object s, MouseEventArgs e)
        {
            if (e.Button != MouseButtons.Left) return;
            ReleaseCapture();
            SendMessage(Handle, WM_NCLBUTTONDOWN, HTCAPTION, 0);
        }

        // --- тело ---
        void BuildBody()
        {
            int L = 36;

            AddLabel("Куда ставить", L, 116, 10.5f, FontStyle.Bold, C.Text);

            dirBox = new TextBox();
            dirBox.SetBounds(L, 146, 590, 32);
            dirBox.BorderStyle = BorderStyle.FixedSingle;
            dirBox.BackColor = C.Field;
            dirBox.ForeColor = C.Text;
            dirBox.Font = new Font("Segoe UI", 10f);
            dirBox.Text = Assoc.DefaultDir();
            Controls.Add(dirBox);

            btnBrowse = new FlatBtn();
            btnBrowse.Text = "Обзор…";
            btnBrowse.SetBounds(L + 600, 144, 128, 34);
            btnBrowse.Font = new Font("Segoe UI", 9.5f);
            btnBrowse.Click += delegate
            {
                using (FolderBrowserDialog d = new FolderBrowserDialog())
                {
                    d.Description = "Папка для ZimCut";
                    d.SelectedPath = SafeDir();
                    if (d.ShowDialog(this) == DialogResult.OK) dirBox.Text = Path.Combine(d.SelectedPath, "ZimCut");
                }
            };
            Controls.Add(btnBrowse);

            AddLabel("Проекты и рендеры: Видео\\ZimCut — создаются при первом запуске.",
                     L, 184, 8.7f, FontStyle.Regular, C.Muted);

            Separator(L, 214);

            AddLabel("Ассоциации файлов .zim и .zimundo", L, 228, 10.5f, FontStyle.Bold, C.Text);

            rNone = AddRadio("Не трогать реестр", L, 258, true);
            rUser = AddRadio("Только для меня (без прав администратора)", L, 288, false);
            rAll = AddRadio("Для всех пользователей (нужны права администратора)", L, 318, false);

            Separator(L, 356);

            cbDesktop = AddCheck("Ярлык на рабочем столе", L, 372, true);
            cbStart = AddCheck("Ярлык в меню Пуск", L, 400, true);
            cbLaunch = AddCheck("Запустить ZimCut после установки", L, 428, true);

            bar = new Bar();
            bar.SetBounds(L, 474, 728, 8);
            Controls.Add(bar);

            status = AddLabel("Готов к установке", L, 490, 9f, FontStyle.Regular, C.Muted);
            status.AutoEllipsis = true;
            status.SetBounds(L, 490, 728, 22);

            btnInstall = new FlatBtn();
            btnInstall.Text = "Установить";
            btnInstall.Font = new Font("Segoe UI", 11f, FontStyle.Bold);
            btnInstall.BaseColor = C.Green;
            btnInstall.HotColor = C.GreenHot;
            btnInstall.DownColor = C.GreenDown;
            btnInstall.TextColor = C.Dark;
            btnInstall.SetBounds(L, 526, 260, 46);
            btnInstall.Click += delegate { OnInstall(); };
            Controls.Add(btnInstall);

            btnCancel = new FlatBtn();
            btnCancel.Text = "Отмена";
            btnCancel.SetBounds(L + 588, 526, 140, 46);
            btnCancel.Click += delegate { if (!busy) Close(); };
            Controls.Add(btnCancel);
        }

        void BuildFooter()
        {
            Label plate = new Label();
            plate.Text = "GUI app  ·  MIT License  ·  @" + P.Author;
            plate.ForeColor = Color.FromArgb(139, 145, 155);
            plate.Font = new Font("Segoe UI", 8.3f);
            plate.SetBounds(36, ClientSize.Height - 30, 400, 20);
            Controls.Add(plate);

            Label made = new Label();
            made.Text = "© 2026 ZimSoft";
            made.ForeColor = Color.FromArgb(139, 145, 155);
            made.Font = new Font("Segoe UI", 8.3f);
            made.TextAlign = ContentAlignment.MiddleRight;
            made.SetBounds(ClientSize.Width - 220, ClientSize.Height - 30, 184, 20);
            Controls.Add(made);
        }

        Label AddLabel(string text, int x, int y, float size, FontStyle style, Color color)
        {
            Label l = new Label();
            l.Text = text;
            l.ForeColor = color;
            l.Font = new Font("Segoe UI", size, style);
            l.AutoSize = false;
            l.SetBounds(x, y, 728, 24);
            Controls.Add(l);
            return l;
        }

        void Separator(int x, int y)
        {
            Panel p = new Panel();
            p.SetBounds(x, y, 728, 1);
            p.BackColor = C.Line;
            Controls.Add(p);
        }

        RadioButton AddRadio(string text, int x, int y, bool on)
        {
            RadioButton r = new RadioButton();
            r.Text = text;
            r.ForeColor = C.Text;
            r.Font = new Font("Segoe UI", 9.5f);
            r.SetBounds(x, y, 720, 26);
            r.Checked = on;
            Controls.Add(r);
            return r;
        }

        CheckBox AddCheck(string text, int x, int y, bool on)
        {
            CheckBox c = new CheckBox();
            c.Text = text;
            c.ForeColor = C.Text;
            c.Font = new Font("Segoe UI", 9.5f);
            c.SetBounds(x, y, 500, 24);
            c.Checked = on;
            Controls.Add(c);
            return c;
        }

        string SafeDir()
        {
            try { return dirBox.Text.Trim(); }
            catch { return Assoc.DefaultDir(); }
        }

        // --- установка ---
        void OnInstall()
        {
            if (busy) return;
            if (finished)
            {
                Close();
                return;
            }

            string dir = dirBox.Text.Trim();
            string err;
            if (!ValidateDir(dir, out err))
            {
                MessageBox.Show(this, err, "ZimCut", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            string mode = rAll.Checked ? "all" : (rUser.Checked ? "user" : "none");
            SetBusy(true);
            bar.Value = 0;
            status.Text = "Копирую файлы…";

            Thread th = new Thread(delegate()
            {
                try
                {
                    string warn = Installer.Run(dir, mode, cbDesktop.Checked, cbStart.Checked,
                        delegate(double v) { Ui(delegate { bar.Value = v; }); },
                        delegate(string s) { Ui(delegate { status.Text = s; }); });

                    Ui(delegate
                    {
                        finished = true;
                        busy = false;
                        btnInstall.Text = "Готово";
                        btnCancel.Visible = false;
                        bar.Value = 1;
                        rNone.Enabled = rUser.Enabled = rAll.Enabled = false;
                        dirBox.Enabled = false;
                        btnBrowse.Enabled = false;
                        cbDesktop.Enabled = cbStart.Enabled = false;
                        if (warn != null)
                        {
                            status.ForeColor = C.Red;
                            status.Text = warn;
                        }
                        else status.Text = "Установлено в " + dir;
                        cbLaunch.Enabled = false;
                        if (cbLaunch.Checked && warn == null)
                        {
                            Launch(Path.Combine(dir, "ZimCut.exe"));
                            Close();
                        }
                    });
                }
                catch (Exception ex)
                {
                    Ui(delegate
                    {
                        busy = false;
                        btnInstall.Enabled = true;
                        status.ForeColor = C.Red;
                        status.Text = "Ошибка: " + ex.Message;
                        MessageBox.Show(this, "Установка не удалась:\n\n" + ex.Message, "ZimCut",
                            MessageBoxButtons.OK, MessageBoxIcon.Error);
                    });
                }
            });
            th.IsBackground = true;
            th.Start();
        }

        void SetBusy(bool b)
        {
            busy = b;
            btnInstall.Enabled = !b;
            btnBrowse.Enabled = !b;
            dirBox.Enabled = !b;
            rNone.Enabled = rUser.Enabled = rAll.Enabled = !b;
            cbDesktop.Enabled = cbStart.Enabled = cbLaunch.Enabled = !b;
            status.ForeColor = C.Muted;
        }

        static bool ValidateDir(string dir, out string err)
        {
            err = null;
            if (dir.Length < 3 || dir.IndexOfAny(Path.GetInvalidPathChars()) >= 0)
            {
                err = "Укажи нормальную папку установки.";
                return false;
            }
            string full;
            try { full = Path.GetFullPath(dir); }
            catch { err = "Некорректный путь."; return false; }

            string root = Path.GetPathRoot(full);
            if (full.TrimEnd('\\').Length <= root.TrimEnd('\\').Length)
            {
                err = "Нельзя ставить прямо в корень диска — создай папку.";
                return false;
            }
            string win = Environment.GetFolderPath(Environment.SpecialFolder.Windows);
            if (full.StartsWith(win, StringComparison.OrdinalIgnoreCase))
            {
                err = "Windows не любит, когда в него что-то ставят. Выбери другую папку.";
                return false;
            }
            return true;
        }

        static void Launch(string exe)
        {
            try
            {
                if (!File.Exists(exe)) return;
                Process.Start(new ProcessStartInfo(exe) { WorkingDirectory = Path.GetDirectoryName(exe) });
            }
            catch { }
        }

        void Ui(Action a)
        {
            if (IsDisposed) return;
            try { BeginInvoke(a); }
            catch { }
        }

        protected override bool ProcessCmdKey(ref Message msg, Keys keyData)
        {
            if (keyData == Keys.Escape && !busy) { Close(); return true; }
            return base.ProcessCmdKey(ref msg, keyData);
        }
    }

    static class Program
    {
        [STAThread]
        static int Main(string[] args)
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);

            if (args.Length >= 2 && args[0] == "/assoc-machine")
            {
                try
                {
                    Assoc.Write(Registry.LocalMachine, args[1]);
                    return 0;
                }
                catch { return 2; }
            }

            if (args.Length >= 1 && args[0] == "/silent")
            {
                string dir = args.Length >= 2 ? args[1] : Assoc.DefaultDir();
                string mode = args.Length >= 3 ? args[2] : "none";
                try
                {
                    Installer.Run(dir, mode, false, false, null, null);
                    return 0;
                }
                catch { return 1; }
            }

            Application.Run(new SetupForm());
            return 0;
        }
    }
}
