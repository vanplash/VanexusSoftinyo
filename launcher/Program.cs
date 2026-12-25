using System;
using System.Diagnostics;
using System.IO;
using System.Linq;
using System.Windows.Forms;

namespace VanexusLauncher;

static class Program
{
    [STAThread]
    static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new MainForm());
    }
}

class MainForm : Form
{
    private readonly Label _status = new() { AutoSize = true, ForeColor = System.Drawing.Color.FromArgb(0xAA,0xAA,0xAA), BackColor = System.Drawing.Color.FromArgb(0x0A,0x0A,0x0F) };
    private string? _mcDir;

    public MainForm()
    {
        Text = "VANEXUS CLIENT";
        ClientSize = new System.Drawing.Size(420, 220);
        BackColor = System.Drawing.Color.FromArgb(0x0A,0x0A,0x0F);
        FormBorderStyle = FormBorderStyle.FixedSingle;
        MaximizeBox = false;

        var title = new Label {
            Text = "VANEXUS CLIENT",
            ForeColor = System.Drawing.Color.FromArgb(0x00,0xE5,0xFF),
            BackColor = System.Drawing.Color.FromArgb(0x0A,0x0A,0x0F),
            Font = new System.Drawing.Font("Segoe UI", 16, System.Drawing.FontStyle.Bold),
            AutoSize = true,
            Location = new System.Drawing.Point(110, 14)
        };
        Controls.Add(title);
        _status.Location = new System.Drawing.Point(20, 52);
        Controls.Add(_status);

        var installBtn = MakeButton("Установить мод", 0x00,0xE5,0xFF, 0x0A,0x0A,0x0F);
        installBtn.Location = new System.Drawing.Point(110, 90);
        installBtn.Click += (_, _) => DoInstall();
        Controls.Add(installBtn);

        var launchBtn = MakeButton("Установить и запустить", 0x1A,0x1A,0x22, 0x00,0xE5,0xFF);
        launchBtn.Location = new System.Drawing.Point(90, 140);
        launchBtn.Click += (_, _) => DoLaunch();
        Controls.Add(launchBtn);
    }

    private static Button MakeButton(string text, int r, int g, int b, int fr, int fg, int fb)
    {
        var btn = new Button {
            Text = text, Width = 240, Height = 38,
            FlatStyle = FlatStyle.Flat,
            BackColor = System.Drawing.Color.FromArgb(r,g,b),
            ForeColor = System.Drawing.Color.FromArgb(fr,fg,fb),
            Font = new System.Drawing.Font("Segoe UI", 11, System.Drawing.FontStyle.Bold)
        };
        btn.FlatAppearance.BorderSize = 0;
        return btn;
    }

    private static string? FindMinecraftDir()
    {
        var c = new[] {
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), ".minecraft"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile), ".minecraft"),
        };
        return c.FirstOrDefault(Directory.Exists);
    }

    private static string? DetectVersion(string mcDir)
    {
        var versions = Path.Combine(mcDir, "versions");
        if (!Directory.Exists(versions)) return null;
        var names = Directory.GetDirectories(versions).Select(Path.GetFileName).Where(n=>n!=null).Cast<string>().OrderBy(n=>n).ToList();
        if (names.Any(n => n.StartsWith("1.21.11"))) return "1.21.11";
        if (names.Any(n => n.StartsWith("26.4"))) return "26.4";
        return names.LastOrDefault();
    }

    private static string GetJarPath(string version)
    {
        var baseDir = AppContext.BaseDirectory;
        var name = version == "1.21.11" ? "vanexus-client-1.21.11.jar" : "vanexus-client-26.4.jar";
        return Path.Combine(baseDir, "assets", name);
    }

    private static string InstallMod(string mcDir, string version)
    {
        var src = GetJarPath(version);
        var mods = Path.Combine(mcDir, "mods");
        Directory.CreateDirectory(mods);
        var dst = Path.Combine(mods, Path.GetFileName(src));
        File.Copy(src, dst, overwrite: true);
        return dst;
    }

    private static bool LaunchMinecraft()
    {
        var c = new[] {
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "Minecraft Launcher", "MinecraftLauncher.exe"),
            Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "Programs", "Minecraft Launcher", "MinecraftLauncher.exe"),
        };
        var l = c.FirstOrDefault(File.Exists);
        if (l == null) return false;
        Process.Start(new ProcessStartInfo(l) { UseShellExecute = true });
        return true;
    }

    private void DoInstall()
    {
        _mcDir ??= FindMinecraftDir();
        if (_mcDir == null) {
            using var dlg = new FolderBrowserDialog { Description = "Выберите папку .minecraft" };
            if (dlg.ShowDialog() != DialogResult.OK) return;
            _mcDir = dlg.SelectedPath;
        }
        var ver = DetectVersion(_mcDir);
        if (ver == null) { MessageBox.Show("Не найдена версия Minecraft"); return; }
        var dst = InstallMod(_mcDir, ver);
        _status.Text = $"Установлено: {Path.GetFileName(dst)} -> {ver}";
        MessageBox.Show($"Мод установлен для {ver}\n{dst}");
    }

    private void DoLaunch()
    {
        _mcDir ??= FindMinecraftDir();
        if (_mcDir == null) { MessageBox.Show(".minecraft не найден"); return; }
        var ver = DetectVersion(_mcDir);
        if (ver == null) { MessageBox.Show("Версия не найдена"); return; }
        InstallMod(_mcDir, ver);
        if (LaunchMinecraft()) _status.Text = "Лаунчер Minecraft запущен";
        else MessageBox.Show("Minecraft Launcher не найден — запустите вручную");
    }
}
