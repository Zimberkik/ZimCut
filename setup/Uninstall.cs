using System;
using System.Diagnostics;
using System.Globalization;
using System.IO;
using System.Threading;
using System.Windows.Forms;
using Microsoft.Win32;

namespace ZimCutSetup
{
    static class ULang
    {
        public static bool En;

        public static void Load()
        {
            string v = null;
            try
            {
                using (RegistryKey k = Registry.CurrentUser.OpenSubKey("Software\\ZimSoft\\ZimCut"))
                    if (k != null) v = k.GetValue("Lang") as string;
            }
            catch { }

            if (v == "en") En = true;
            else if (v == "ru") En = false;
            else En = CultureInfo.CurrentUICulture.TwoLetterISOLanguageName != "ru";
        }

        public static string T(string ru, string en)
        {
            return En ? en : ru;
        }
    }

    static class Program
    {
        [STAThread]
        static int Main(string[] args)
        {
            // фоновая очистка папки после выхода (запускается копией из %TEMP%)
            if (args.Length >= 2 && args[0] == "/cleanup")
            {
                Cleanup(args[1]);
                return 0;
            }

            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);

            ULang.Load();

            string dir = FindInstallDir();
            if (dir == null || !Directory.Exists(dir))
            {
                MessageBox.Show(
                    ULang.T("Не нашёл папку установки ZimCut.\nУдалить можно вручную — просто сотри папку.",
                            "Couldn't find the ZimCut install folder.\nYou can remove it manually — just delete the folder."),
                    "ZimCut", MessageBoxButtons.OK, MessageBoxIcon.Information);
                return 1;
            }

            DialogResult r = MessageBox.Show(
                ULang.T(
                    "Удалить ZimCut?\n\n" + dir + "\n\nПроекты, рендеры и настройки в «Видео\\ZimCut» и %APPDATA%\\ZimCut останутся на месте.",
                    "Uninstall ZimCut?\n\n" + dir + "\n\nProjects, renders and settings in Videos\\ZimCut and %APPDATA%\\ZimCut will be kept."),
                ULang.T("Удаление ZimCut", "Uninstall ZimCut"),
                MessageBoxButtons.YesNo, MessageBoxIcon.Question);
            if (r != DialogResult.Yes) return 0;

            try { KillApp(); } catch { }
            try { RemoveAssoc(); } catch { }
            try { RemoveShortcuts(); } catch { }
            try { RemoveUninstallKey(); } catch { }

            // себя удалить нельзя — копируемся в temp и дочищаем оттуда
            string tmp = Path.Combine(Path.GetTempPath(), "ZimCutUninst_" + Environment.TickCount + ".exe");
            try
            {
                File.Copy(Application.ExecutablePath, tmp, true);
                Process.Start(new ProcessStartInfo(tmp, "/cleanup \"" + dir + "\"")
                {
                    UseShellExecute = true,
                    WindowStyle = ProcessWindowStyle.Hidden
                });
            }
            catch { }

            return 0;
        }

        static string FindInstallDir()
        {
            try
            {
                using (RegistryKey k = Registry.CurrentUser.OpenSubKey(
                           "Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\ZimCut"))
                {
                    if (k != null)
                    {
                        string loc = k.GetValue("InstallLocation") as string;
                        if (!string.IsNullOrEmpty(loc)) return loc;
                    }
                }
            }
            catch { }
            try { return Path.GetDirectoryName(Application.ExecutablePath); }
            catch { return null; }
        }

        static void KillApp()
        {
            foreach (Process p in Process.GetProcessesByName("ZimCut"))
            {
                try { p.Kill(); p.WaitForExit(3000); }
                catch { }
            }
        }

        static void RemoveAssoc()
        {
            RemoveCls(Registry.CurrentUser);
            RemoveCls(Registry.LocalMachine); // без прав просто не получится — молча идём дальше
        }

        static void RemoveCls(RegistryKey root)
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

        static void RemoveShortcuts()
        {
            try
            {
                string desk = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory), "ZimCut.lnk");
                if (File.Exists(desk)) File.Delete(desk);

                string menu = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.Programs), "ZimCut");
                string lnk = Path.Combine(menu, "ZimCut.lnk");
                if (File.Exists(lnk)) File.Delete(lnk);
                if (Directory.Exists(menu)) Directory.Delete(menu, true);
            }
            catch { }
        }

        static void RemoveUninstallKey()
        {
            try
            {
                Registry.CurrentUser.DeleteSubKeyTree(
                    "Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\ZimCut", false);
            }
            catch { }
        }

        static void Cleanup(string dir)
        {
            Thread.Sleep(700);
            for (int i = 0; i < 12; i++)
            {
                try { if (Directory.Exists(dir)) Directory.Delete(dir, true); }
                catch { }
                if (!Directory.Exists(dir)) break;
                Thread.Sleep(400);
            }
            // и себя из temp
            try
            {
                Process.Start(new ProcessStartInfo("cmd.exe",
                    "/c ping -n 2 127.0.0.1 >nul & del \"" + Application.ExecutablePath + "\"")
                {
                    CreateNoWindow = true,
                    WindowStyle = ProcessWindowStyle.Hidden
                });
            }
            catch { }
        }
    }
}
