package com.cranesystem.crane.installer;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

public class ConstrutorInstalador {

    public static void main(String[] args) throws Exception {
        gerarIconeIco(
            Paths.get("src", "main", "resources", "images", "icone_janela.png"),
            Paths.get("target", "icone_janela.ico")
        );
        gerarManifestoLauncher(Paths.get("target", "launcher.manifest"));
        gerarManifestoUac(Paths.get("target", "instalador.manifest"));
        gerarCodigoFonteLauncherCSharp(Paths.get("target", "LauncherCraneSystem.cs"));
        gerarCodigoFonteInstaladorCSharp(Paths.get("target", "InstaladorCraneSystem.cs"));
        System.out.println("Artefatos de preparação do instalador gerados com sucesso!");
    }

    private static void gerarManifestoLauncher(Path manifestDestino) throws Exception {
        String xml = """
<?xml version="1.0" encoding="utf-8"?>
<assembly manifestVersion="1.0" xmlns="urn:schemas-microsoft-com:asm.v1">
  <assemblyIdentity version="1.0.0.0" name="CraneSystem.App.Launcher"/>
  <trustInfo xmlns="urn:schemas-microsoft-com:asm.v2">
    <security>
      <requestedPrivileges xmlns="urn:schemas-microsoft-com:asm.v3">
        <requestedExecutionLevel level="asInvoker" uiAccess="false" />
      </requestedPrivileges>
    </security>
  </trustInfo>
  <compatibility xmlns="urn:schemas-microsoft-com:compatibility.v1">
    <application>
      <supportedOS Id="{8e0f7a12-bfb3-4fe8-b9a5-48fd50a15a9a}" />
      <supportedOS Id="{1f676c76-80e1-4239-95bb-83d0f6d0da78}" />
      <supportedOS Id="{4a2f28e3-53b9-4441-ba9c-d69d4a4a6e38}" />
      <supportedOS Id="{35138b9a-5d96-4fbd-8e2d-a2440225f93a}" />
    </application>
  </compatibility>
</assembly>
""";
        Files.createDirectories(manifestDestino.getParent());
        Files.writeString(manifestDestino, xml, StandardCharsets.UTF_8);
        System.out.println("Manifesto Launcher gerado em: " + manifestDestino.toAbsolutePath());
    }

    private static void gerarManifestoUac(Path manifestDestino) throws Exception {
        String xml = """
<?xml version="1.0" encoding="utf-8"?>
<assembly manifestVersion="1.0" xmlns="urn:schemas-microsoft-com:asm.v1">
  <assemblyIdentity version="1.0.0.0" name="CraneSystem.App.Installer"/>
  <trustInfo xmlns="urn:schemas-microsoft-com:asm.v2">
    <security>
      <requestedPrivileges xmlns="urn:schemas-microsoft-com:asm.v3">
        <requestedExecutionLevel level="requireAdministrator" uiAccess="false" />
      </requestedPrivileges>
    </security>
  </trustInfo>
  <compatibility xmlns="urn:schemas-microsoft-com:compatibility.v1">
    <application>
      <supportedOS Id="{8e0f7a12-bfb3-4fe8-b9a5-48fd50a15a9a}" />
      <supportedOS Id="{1f676c76-80e1-4239-95bb-83d0f6d0da78}" />
      <supportedOS Id="{4a2f28e3-53b9-4441-ba9c-d69d4a4a6e38}" />
      <supportedOS Id="{35138b9a-5d96-4fbd-8e2d-a2440225f93a}" />
    </application>
  </compatibility>
</assembly>
""";
        Files.createDirectories(manifestDestino.getParent());
        Files.writeString(manifestDestino, xml, StandardCharsets.UTF_8);
        System.out.println("Manifesto UAC gerado em: " + manifestDestino.toAbsolutePath());
    }

    private static void gerarCodigoFonteLauncherCSharp(Path csDestino) throws Exception {
        String codigoCS = """
using System;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Windows.Forms;

[assembly: AssemblyTitle("Crane System")]
[assembly: AssemblyDescription("Sistema de Gestão e Elaboração de Planos de Rigging")]
[assembly: AssemblyCompany("Crane System")]
[assembly: AssemblyProduct("Crane System")]
[assembly: AssemblyCopyright("Copyright © Crane System")]
[assembly: AssemblyTrademark("Crane System")]
[assembly: ComVisible(false)]
[assembly: AssemblyVersion("1.0.0.0")]
[assembly: AssemblyFileVersion("1.0.0.0")]

namespace CraneSystemLauncher
{
    public static class Program
    {
        [STAThread]
        public static void Main(string[] args)
        {
            try
            {
                string baseDir = AppDomain.CurrentDomain.BaseDirectory.TrimEnd('\\\\', '/');
                string javawPath = Path.Combine(baseDir, "runtime", "bin", "javaw.exe");
                if (!File.Exists(javawPath))
                {
                    javawPath = "javaw.exe";
                }

                string appDir = Path.Combine(baseDir, "app");
                string userProfile = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
                string userDocs = Path.Combine(userProfile, "Documents", "craneSystem");
                string argumentos = string.Format(
                    "-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dcrane.app.dir=\\"{0}\\" -Dcrane.user.dir=\\"{1}\\" -cp \\"{2}\\\\*\\" com.cranesystem.crane.Launcher",
                    baseDir,
                    userDocs,
                    appDir
                );

                ProcessStartInfo psi = new ProcessStartInfo();
                psi.FileName = javawPath;
                psi.Arguments = argumentos;
                psi.WorkingDirectory = baseDir;
                string pgsqlBin = Path.Combine(baseDir, "pgsql", "bin");
                if (Directory.Exists(pgsqlBin))
                {
                    string envPath = Environment.GetEnvironmentVariable("PATH") ?? "";
                    psi.EnvironmentVariables["PATH"] = pgsqlBin + ";" + envPath;
                }
                psi.UseShellExecute = false;
                psi.CreateNoWindow = true;

                Process.Start(psi);
            }
            catch (Exception ex)
            {
                MessageBox.Show(
                    "Não foi possível iniciar o Crane System:\\n\\n" + ex.Message,
                    "Crane System - Erro ao Iniciar",
                    MessageBoxButtons.OK,
                    MessageBoxIcon.Error
                );
            }
        }
    }
}
""";
        Files.createDirectories(csDestino.getParent());
        try (FileOutputStream fos = new FileOutputStream(csDestino.toFile())) {
            fos.write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });
            fos.write(codigoCS.getBytes(StandardCharsets.UTF_8));
        }
        System.out.println("Código C# do executável gerado em: " + csDestino.toAbsolutePath());
    }

    private static void gerarIconeIco(Path pngOrigem, Path icoDestino) throws Exception {
        BufferedImage orig = ImageIO.read(pngOrigem.toFile());
        int size = 256;
        BufferedImage resized = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(orig, 0, 0, size, size, null);
        g.dispose();

        ByteArrayOutputStream pngBytesOut = new ByteArrayOutputStream();
        ImageIO.write(resized, "png", pngBytesOut);
        byte[] pngBytes = pngBytesOut.toByteArray();

        Files.createDirectories(icoDestino.getParent());
        try (FileOutputStream fos = new FileOutputStream(icoDestino.toFile())) {
            ByteBuffer header = ByteBuffer.allocate(22).order(ByteOrder.LITTLE_ENDIAN);
            header.putShort((short) 0);      // Reserved
            header.putShort((short) 1);      // Type: 1 = ICO
            header.putShort((short) 1);      // Image count: 1
            header.put((byte) 0);            // Width: 0 = 256
            header.put((byte) 0);            // Height: 0 = 256
            header.put((byte) 0);            // Color count
            header.put((byte) 0);            // Reserved
            header.putShort((short) 1);      // Color planes
            header.putShort((short) 32);     // Bits per pixel
            header.putInt(pngBytes.length);  // Size of PNG data
            header.putInt(22);               // Offset of PNG data
            fos.write(header.array());
            fos.write(pngBytes);
        }
        System.out.println("Ícone .ico gerado em: " + icoDestino.toAbsolutePath());
    }

    private static void gerarCodigoFonteInstaladorCSharp(Path csDestino) throws Exception {
        String codigoCS = """
using System;
using System.ComponentModel;
using System.Diagnostics;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Runtime.InteropServices;
using System.Security.AccessControl;
using System.Security.Cryptography.X509Certificates;
using System.Security.Principal;
using System.Text;
using System.Threading;
using System.Windows.Forms;

[assembly: AssemblyTitle("Instalador Crane System")]
[assembly: AssemblyDescription("Instalador oficial do Crane System com Java e PostgreSQL integrados")]
[assembly: AssemblyCompany("Crane System")]
[assembly: AssemblyProduct("Crane System")]
[assembly: AssemblyCopyright("Copyright © Crane System")]
[assembly: AssemblyTrademark("Crane System")]
[assembly: ComVisible(false)]
[assembly: AssemblyVersion("1.0.0.0")]
[assembly: AssemblyFileVersion("1.0.0.0")]

namespace CraneSystemInstaller
{
    public class InstaladorForm : Form
    {
        private Panel headerPanel;
        private Label lblTitulo;
        private Label lblSubtitulo;

        private Panel contentPanel;
        private Label lblInstrucao;
        private Label lblDirTitulo;
        private TextBox txtDiretorio;
        private Button btnProcurar;

        private GroupBox grpOpcoes;
        private CheckBox chkAtalhoDesktop;
        private CheckBox chkCargaTeste;

        private Label lblStatus;
        private ProgressBar barraProgresso;
        private CheckBox chkExecutarAoFinalizar;

        private Panel footerPanel;
        private Button btnInstalar;
        private Button btnCancelar;

        private bool instalacaoConcluida = false;
        private bool instalando = false;
        private string caminhoExeInstalado = "";

        [DllImport("user32.dll")]
        private static extern bool SetProcessDPIAware();

        [DllImport("kernel32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
        private static extern bool DeleteFile(string lpFileName);

        [STAThread]
        public static void Main()
        {
            try { SetProcessDPIAware(); } catch { }
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new InstaladorForm());
        }

        public InstaladorForm()
        {
            ConfigurarJanela();
            ConstruirComponentes();
        }

        private void ConfigurarJanela()
        {
            this.Text = "Instalador - Crane System";
            this.Size = new Size(640, 485);
            this.FormBorderStyle = FormBorderStyle.FixedDialog;
            this.MaximizeBox = false;
            this.StartPosition = FormStartPosition.CenterScreen;
            this.BackColor = Color.FromArgb(248, 249, 250);
            this.Font = new Font("Segoe UI", 9.5f, FontStyle.Regular);

            try
            {
                this.Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath);
            }
            catch { }
        }

        private void ConstruirComponentes()
        {
            // Cabeçalho
            headerPanel = new Panel();
            headerPanel.Dock = DockStyle.Top;
            headerPanel.Height = 82;
            headerPanel.BackColor = Color.FromArgb(28, 35, 49);

            lblTitulo = new Label();
            lblTitulo.Text = "Crane System";
            lblTitulo.Font = new Font("Segoe UI", 15f, FontStyle.Bold);
            lblTitulo.ForeColor = Color.White;
            lblTitulo.AutoSize = true;
            lblTitulo.Location = new Point(24, 16);

            lblSubtitulo = new Label();
            lblSubtitulo.Text = "Sistema de Gestão e Elaboração de Planos de Rigging (Java + PostgreSQL Integrados)";
            lblSubtitulo.Font = new Font("Segoe UI", 9.2f, FontStyle.Regular);
            lblSubtitulo.ForeColor = Color.FromArgb(200, 210, 225);
            lblSubtitulo.AutoSize = true;
            lblSubtitulo.Location = new Point(26, 48);

            headerPanel.Controls.Add(lblTitulo);
            headerPanel.Controls.Add(lblSubtitulo);

            // Painel Central
            contentPanel = new Panel();
            contentPanel.Dock = DockStyle.Fill;
            contentPanel.Padding = new Padding(24, 18, 24, 10);

            lblInstrucao = new Label();
            lblInstrucao.Text = "Bem-vindo ao assistente de instalação do Crane System. O pacote já inclui o ambiente Java e o banco de dados PostgreSQL pré-configurados, não sendo necessário instalar componentes externos.";
            lblInstrucao.Location = new Point(24, 16);
            lblInstrucao.Size = new Size(575, 42);
            lblInstrucao.ForeColor = Color.FromArgb(50, 55, 65);

            lblDirTitulo = new Label();
            lblDirTitulo.Text = "Diretório de instalação do sistema:";
            lblDirTitulo.Font = new Font("Segoe UI", 9.5f, FontStyle.Bold);
            lblDirTitulo.Location = new Point(24, 66);
            lblDirTitulo.AutoSize = true;
            lblDirTitulo.ForeColor = Color.FromArgb(33, 37, 41);

            txtDiretorio = new TextBox();
            txtDiretorio.Text = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ProgramFiles), "CraneSystem");
            txtDiretorio.Font = new Font("Segoe UI", 10f, FontStyle.Regular);
            txtDiretorio.Location = new Point(24, 90);
            txtDiretorio.Size = new Size(460, 27);

            btnProcurar = new Button();
            btnProcurar.Text = "Procurar...";
            btnProcurar.Location = new Point(494, 89);
            btnProcurar.Size = new Size(105, 28);
            btnProcurar.BackColor = Color.White;
            btnProcurar.FlatStyle = FlatStyle.System;
            btnProcurar.Click += BtnProcurar_Click;

            grpOpcoes = new GroupBox();
            grpOpcoes.Text = "Opções adicionais de instalação";
            grpOpcoes.Font = new Font("Segoe UI", 9.5f, FontStyle.Bold);
            grpOpcoes.ForeColor = Color.FromArgb(33, 37, 41);
            grpOpcoes.Location = new Point(24, 132);
            grpOpcoes.Size = new Size(575, 102);

            chkAtalhoDesktop = new CheckBox();
            chkAtalhoDesktop.Text = "Criar um atalho na Área de Trabalho";
            chkAtalhoDesktop.Font = new Font("Segoe UI", 9.5f, FontStyle.Regular);
            chkAtalhoDesktop.Checked = true;
            chkAtalhoDesktop.AutoSize = true;
            chkAtalhoDesktop.Location = new Point(18, 30);

            chkCargaTeste = new CheckBox();
            chkCargaTeste.Text = "Incluir dados prontos (guindastes, empresas, equipamentos e responsáveis)";
            chkCargaTeste.Font = new Font("Segoe UI", 9.5f, FontStyle.Regular);
            chkCargaTeste.Checked = true;
            chkCargaTeste.AutoSize = true;
            chkCargaTeste.Location = new Point(18, 62);

            grpOpcoes.Controls.Add(chkAtalhoDesktop);
            grpOpcoes.Controls.Add(chkCargaTeste);

            lblStatus = new Label();
            lblStatus.Text = "Pronto para instalar.";
            lblStatus.Location = new Point(24, 248);
            lblStatus.Size = new Size(575, 22);
            lblStatus.ForeColor = Color.FromArgb(70, 75, 85);

            barraProgresso = new ProgressBar();
            barraProgresso.Location = new Point(24, 273);
            barraProgresso.Size = new Size(575, 24);
            barraProgresso.Minimum = 0;
            barraProgresso.Maximum = 100;
            barraProgresso.Value = 0;

            chkExecutarAoFinalizar = new CheckBox();
            chkExecutarAoFinalizar.Text = "Iniciar o Crane System agora";
            chkExecutarAoFinalizar.Font = new Font("Segoe UI", 9.5f, FontStyle.Bold);
            chkExecutarAoFinalizar.Checked = true;
            chkExecutarAoFinalizar.AutoSize = true;
            chkExecutarAoFinalizar.Location = new Point(24, 273);
            chkExecutarAoFinalizar.Visible = false;

            contentPanel.Controls.Add(lblInstrucao);
            contentPanel.Controls.Add(lblDirTitulo);
            contentPanel.Controls.Add(txtDiretorio);
            contentPanel.Controls.Add(btnProcurar);
            contentPanel.Controls.Add(grpOpcoes);
            contentPanel.Controls.Add(lblStatus);
            contentPanel.Controls.Add(barraProgresso);
            contentPanel.Controls.Add(chkExecutarAoFinalizar);

            // Rodapé
            footerPanel = new Panel();
            footerPanel.Dock = DockStyle.Bottom;
            footerPanel.Height = 58;
            footerPanel.BackColor = Color.FromArgb(233, 236, 239);

            btnInstalar = new Button();
            btnInstalar.Text = "Instalar";
            btnInstalar.Font = new Font("Segoe UI", 9.5f, FontStyle.Bold);
            btnInstalar.Size = new Size(120, 34);
            btnInstalar.Location = new Point(365, 12);
            btnInstalar.BackColor = Color.FromArgb(13, 110, 253);
            btnInstalar.ForeColor = Color.White;
            btnInstalar.FlatStyle = FlatStyle.Flat;
            btnInstalar.FlatAppearance.BorderSize = 0;
            btnInstalar.Click += BtnInstalar_Click;

            btnCancelar = new Button();
            btnCancelar.Text = "Cancelar";
            btnCancelar.Font = new Font("Segoe UI", 9.5f, FontStyle.Regular);
            btnCancelar.Size = new Size(105, 34);
            btnCancelar.Location = new Point(494, 12);
            btnCancelar.FlatStyle = FlatStyle.System;
            btnCancelar.Click += BtnCancelar_Click;

            footerPanel.Controls.Add(btnInstalar);
            footerPanel.Controls.Add(btnCancelar);

            this.Controls.Add(contentPanel);
            this.Controls.Add(footerPanel);
            this.Controls.Add(headerPanel);
        }

        private void BtnProcurar_Click(object sender, EventArgs e)
        {
            using (FolderBrowserDialog fbd = new FolderBrowserDialog())
            {
                fbd.Description = "Selecione a pasta onde o Crane System será instalado:";
                fbd.SelectedPath = txtDiretorio.Text;
                fbd.ShowNewFolderButton = true;
                if (fbd.ShowDialog(this) == DialogResult.OK)
                {
                    string escolhido = fbd.SelectedPath;
                    if (!escolhido.EndsWith("CraneSystem", StringComparison.OrdinalIgnoreCase))
                    {
                        escolhido = Path.Combine(escolhido, "CraneSystem");
                    }
                    txtDiretorio.Text = escolhido;
                }
            }
        }

        private void BtnCancelar_Click(object sender, EventArgs e)
        {
            if (instalando)
            {
                MessageBox.Show(this, "Aguarde a conclusão da instalação em andamento.", "Instalação em andamento", MessageBoxButtons.OK, MessageBoxIcon.Information);
                return;
            }
            this.Close();
        }

        private void BtnInstalar_Click(object sender, EventArgs e)
        {
            if (instalacaoConcluida)
            {
                if (chkExecutarAoFinalizar.Checked && File.Exists(caminhoExeInstalado))
                {
                    try
                    {
                        ProcessStartInfo psi = new ProcessStartInfo();
                        psi.FileName = caminhoExeInstalado;
                        psi.WorkingDirectory = Path.GetDirectoryName(caminhoExeInstalado);
                        psi.UseShellExecute = true;
                        Process.Start(psi);
                    }
                    catch (Exception ex)
                    {
                        MessageBox.Show(this, "Não foi possível iniciar o aplicativo automaticamente:\\n" + ex.Message, "Aviso", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                    }
                }
                this.Close();
                return;
            }

            string destino = txtDiretorio.Text.Trim();
            if (string.IsNullOrEmpty(destino))
            {
                MessageBox.Show(this, "Por favor, informe um diretório válido para a instalação.", "Atenção", MessageBoxButtons.OK, MessageBoxIcon.Warning);
                return;
            }

            bool criarAtalho = chkAtalhoDesktop.Checked;
            bool incluirCargaTeste = chkCargaTeste.Checked;

            instalando = true;
            txtDiretorio.Enabled = false;
            btnProcurar.Enabled = false;
            chkAtalhoDesktop.Enabled = false;
            chkCargaTeste.Enabled = false;
            btnInstalar.Enabled = false;
            btnCancelar.Enabled = false;

            Thread worker = new Thread(() => ExecutarInstalacao(destino, criarAtalho, incluirCargaTeste));
            worker.IsBackground = true;
            worker.Start();
        }

        private void AtualizarProgresso(int valor, string mensagem)
        {
            if (this.InvokeRequired)
            {
                this.BeginInvoke(new Action(() => AtualizarProgresso(valor, mensagem)));
                return;
            }
            barraProgresso.Value = Math.Max(0, Math.Min(100, valor));
            lblStatus.Text = mensagem;
        }

        private void ExecutarInstalacao(string pastaDestino, bool criarAtalho, bool incluirCargaTeste)
        {
            try
            {
                AtualizarProgresso(2, "Preparando diretório de instalação...");
                Directory.CreateDirectory(pastaDestino);

                // 1. Extrair recursos do payload embutido
                using (Stream resStream = Assembly.GetExecutingAssembly().GetManifestResourceStream("CranePayload.zip"))
                {
                    if (resStream == null)
                    {
                        throw new InvalidOperationException("Pacote de instalação interno (CranePayload.zip) não encontrado no executável.");
                    }

                    using (ZipArchive archive = new ZipArchive(resStream, ZipArchiveMode.Read))
                    {
                        int totalEntries = archive.Entries.Count;
                        int atual = 0;

                        foreach (ZipArchiveEntry entry in archive.Entries)
                        {
                            atual++;
                            string caminhoCompleto = Path.Combine(pastaDestino, entry.FullName.Replace('/', Path.DirectorySeparatorChar));

                            if (string.IsNullOrEmpty(entry.Name))
                            {
                                Directory.CreateDirectory(caminhoCompleto);
                                continue;
                            }

                            string dirPai = Path.GetDirectoryName(caminhoCompleto);
                            if (!string.IsNullOrEmpty(dirPai))
                            {
                                Directory.CreateDirectory(dirPai);
                            }

                            using (Stream entryStream = entry.Open())
                            using (FileStream fs = new FileStream(caminhoCompleto, FileMode.Create, FileAccess.Write, FileShare.None))
                            {
                                entryStream.CopyTo(fs);
                            }

                            if (atual % 25 == 0 || atual == totalEntries)
                            {
                                int pct = 5 + (int)((atual / (double)totalEntries) * 75.0);
                                AtualizarProgresso(pct, string.Format("Extraindo arquivos do sistema ({0}/{1})...", atual, totalEntries));
                            }
                        }
                    }
                }

                // 2. Salvar configuração de carga de teste
                AtualizarProgresso(82, "Configurando parâmetros da instalação...");
                string conteudoProps = "carregar_dados_teste=" + (incluirCargaTeste ? "true" : "false") + Environment.NewLine;
                UTF8Encoding utf8SemBom = new UTF8Encoding(false);

                string dirConfigApp = Path.Combine(pastaDestino, "config");
                Directory.CreateDirectory(dirConfigApp);
                LiberarPermissoesUsuarios(dirConfigApp);
                File.WriteAllText(Path.Combine(dirConfigApp, "instalacao.properties"), conteudoProps, utf8SemBom);

                string userProfile = Environment.GetFolderPath(Environment.SpecialFolder.UserProfile);
                string docsUser = Path.Combine(userProfile, "Documents");
                string dirBaseUser = Path.Combine(docsUser, "craneSystem");
                Directory.CreateDirectory(dirBaseUser);
                LiberarPermissoesUsuarios(dirBaseUser);

                string dirConfigUser = Path.Combine(dirBaseUser, "configs");
                Directory.CreateDirectory(dirConfigUser);
                File.WriteAllText(Path.Combine(dirConfigUser, "instalacao.properties"), conteudoProps, utf8SemBom);

                // 3. Preparar pastas de imagens e copiar carga de teste se selecionado
                string dirImagensUser = Path.Combine(dirBaseUser, "imagens");
                Directory.CreateDirectory(Path.Combine(dirImagensUser, "empresas"));
                Directory.CreateDirectory(Path.Combine(dirImagensUser, "guindastes"));
                Directory.CreateDirectory(Path.Combine(dirImagensUser, "planos"));
                Directory.CreateDirectory(Path.Combine(dirImagensUser, "tabelas_de_carga"));
                Directory.CreateDirectory(Path.Combine(dirImagensUser, "assinaturas"));

                if (incluirCargaTeste)
                {
                    AtualizarProgresso(86, "Copiando acervo de imagens da carga de teste...");
                    string dirImagensOrigem = Path.Combine(pastaDestino, "scripts", "imagens");
                    if (Directory.Exists(dirImagensOrigem))
                    {
                        CopiarPastaRecursivamente(dirImagensOrigem, dirImagensUser);
                    }
                }

                // 4. Inicializar o cluster PostgreSQL portátil (initdb) no diretório de dados do usuário
                string initDbExe = Path.Combine(pastaDestino, "pgsql", "bin", "initdb.exe");
                string pgDataDir = Path.Combine(dirBaseUser, "pgdata");
                if (File.Exists(initDbExe) && !File.Exists(Path.Combine(pgDataDir, "PG_VERSION")))
                {
                    AtualizarProgresso(90, "Inicializando banco de dados PostgreSQL integrado...");
                    ProcessStartInfo psiInit = new ProcessStartInfo();
                    psiInit.FileName = initDbExe;
                    psiInit.Arguments = string.Format("-D \\"{0}\\" -U postgres -E UTF8 --locale=C -A trust", pgDataDir);
                    string pgBinDir = Path.GetDirectoryName(initDbExe);
                    psiInit.WorkingDirectory = pgBinDir;
                    string envPath = Environment.GetEnvironmentVariable("PATH") ?? "";
                    psiInit.EnvironmentVariables["PATH"] = pgBinDir + ";" + envPath;
                    psiInit.CreateNoWindow = true;
                    psiInit.UseShellExecute = false;
                    using (Process p = Process.Start(psiInit))
                    {
                        p.WaitForExit(60000);
                    }
                    if (Directory.Exists(pgDataDir))
                    {
                        LiberarPermissoesUsuarios(pgDataDir);
                    }
                }

                caminhoExeInstalado = Path.Combine(pastaDestino, "CraneSystem.exe");
                RegistrarCertificadoEDesbloquearArquivos(pastaDestino, caminhoExeInstalado);

                // 5. Criar atalho na Área de Trabalho e no Menu Iniciar
                if (criarAtalho)
                {
                    AtualizarProgresso(96, "Criando atalho na Área de Trabalho...");
                    string desktopDir = Environment.GetFolderPath(Environment.SpecialFolder.DesktopDirectory);
                    CriarAtalhoWindows(Path.Combine(desktopDir, "Crane System.lnk"), caminhoExeInstalado, pastaDestino, "Sistema de Gestão e Elaboração de Planos de Rigging");
                }

                try
                {
                    string startMenuDir = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.Programs), "Crane System");
                    Directory.CreateDirectory(startMenuDir);
                    CriarAtalhoWindows(Path.Combine(startMenuDir, "Crane System.lnk"), caminhoExeInstalado, pastaDestino, "Sistema de Gestão e Elaboração de Planos de Rigging");
                    string manualHtml = Path.Combine(pastaDestino, "manual_usuario.html");
                    if (File.Exists(manualHtml))
                    {
                        CriarAtalhoWindows(Path.Combine(startMenuDir, "Manual do Usuário.lnk"), manualHtml, pastaDestino, "Manual do Usuário - Guia de Operação");
                    }
                }
                catch { }

                AtualizarProgresso(100, "Instalação concluída com sucesso!");

                this.BeginInvoke(new Action(() =>
                {
                    instalando = false;
                    instalacaoConcluida = true;
                    barraProgresso.Visible = false;
                    chkExecutarAoFinalizar.Visible = true;
                    btnInstalar.Text = "Concluir";
                    btnInstalar.Enabled = true;
                    btnInstalar.BackColor = Color.FromArgb(25, 135, 84);
                    MessageBox.Show(this,
                        "O Crane System foi instalado com sucesso em:\\n" + pastaDestino,
                        "Instalação Concluída",
                        MessageBoxButtons.OK,
                        MessageBoxIcon.Information);
                }));
            }
            catch (Exception ex)
            {
                this.BeginInvoke(new Action(() =>
                {
                    instalando = false;
                    txtDiretorio.Enabled = true;
                    btnProcurar.Enabled = true;
                    chkAtalhoDesktop.Enabled = true;
                    chkCargaTeste.Enabled = true;
                    btnInstalar.Enabled = true;
                    btnCancelar.Enabled = true;
                    lblStatus.Text = "Erro durante a instalação.";
                    MessageBox.Show(this,
                        "Ocorreu um erro durante a instalação:\\n\\n" + ex.Message,
                        "Erro na Instalação",
                        MessageBoxButtons.OK,
                        MessageBoxIcon.Error);
                }));
            }
        }

        private static void RegistrarCertificadoEDesbloquearArquivos(string pastaDestino, string exeInstalado)
        {
            try
            {
                foreach (string arq in Directory.GetFiles(pastaDestino, "*", SearchOption.AllDirectories))
                {
                    try { DeleteFile(arq + ":Zone.Identifier"); } catch { }
                }
            }
            catch { }

            try
            {
                X509Certificate2 cert = null;
                string cerArquivo = Path.Combine(pastaDestino, "config", "crane_publisher.cer");
                if (File.Exists(cerArquivo))
                {
                    cert = new X509Certificate2(cerArquivo);
                }
                else
                {
                    string origemAssinada = File.Exists(exeInstalado) ? exeInstalado : Application.ExecutablePath;
                    X509Certificate certBase = X509Certificate.CreateFromSignedFile(origemAssinada);
                    cert = new X509Certificate2(certBase);
                }
                if (cert != null)
                {
                    InstalarCertificadoNoStore(cert, StoreName.Root, StoreLocation.LocalMachine);
                    InstalarCertificadoNoStore(cert, StoreName.TrustedPublisher, StoreLocation.LocalMachine);
                }
            }
            catch { }
        }

        private static void InstalarCertificadoNoStore(X509Certificate2 cert, StoreName storeName, StoreLocation location)
        {
            try
            {
                X509Store store = new X509Store(storeName, location);
                store.Open(OpenFlags.ReadWrite);
                try
                {
                    if (!store.Certificates.Contains(cert))
                    {
                        store.Add(cert);
                    }
                }
                finally
                {
                    store.Close();
                }
            }
            catch { }
        }

        private static void LiberarPermissoesUsuarios(string pasta)
        {
            try
            {
                DirectoryInfo dInfo = new DirectoryInfo(pasta);
                DirectorySecurity dSecurity = dInfo.GetAccessControl();
                SecurityIdentifier sidUsers = new SecurityIdentifier(WellKnownSidType.BuiltinUsersSid, null);
                FileSystemAccessRule rule = new FileSystemAccessRule(
                    sidUsers,
                    FileSystemRights.FullControl,
                    InheritanceFlags.ContainerInherit | InheritanceFlags.ObjectInherit,
                    PropagationFlags.None,
                    AccessControlType.Allow
                );
                dSecurity.AddAccessRule(rule);
                dInfo.SetAccessControl(dSecurity);
            }
            catch { }
        }

        private static void CopiarPastaRecursivamente(string origem, string destino)
        {
            Directory.CreateDirectory(destino);
            foreach (string arquivo in Directory.GetFiles(origem))
            {
                string destFile = Path.Combine(destino, Path.GetFileName(arquivo));
                if (!File.Exists(destFile))
                {
                    File.Copy(arquivo, destFile, false);
                }
            }
            foreach (string subDir in Directory.GetDirectories(origem))
            {
                string destSubDir = Path.Combine(destino, Path.GetFileName(subDir));
                CopiarPastaRecursivamente(subDir, destSubDir);
            }
        }

        private static void CriarAtalhoWindows(string caminhoLnk, string caminhoAlvo, string diretorioTrabalho, string descricao)
        {
            Type shellType = Type.GetTypeFromProgID("WScript.Shell");
            if (shellType == null) return;
            object shell = Activator.CreateInstance(shellType);
            object shortcut = shellType.InvokeMember("CreateShortcut", BindingFlags.InvokeMethod, null, shell, new object[] { caminhoLnk });
            Type shortcutType = shortcut.GetType();
            shortcutType.InvokeMember("TargetPath", BindingFlags.SetProperty, null, shortcut, new object[] { caminhoAlvo });
            shortcutType.InvokeMember("WorkingDirectory", BindingFlags.SetProperty, null, shortcut, new object[] { diretorioTrabalho });
            shortcutType.InvokeMember("Description", BindingFlags.SetProperty, null, shortcut, new object[] { descricao });
            shortcutType.InvokeMember("IconLocation", BindingFlags.SetProperty, null, shortcut, new object[] { caminhoAlvo + ",0" });
            shortcutType.InvokeMember("Save", BindingFlags.InvokeMethod, null, shortcut, null);
        }
    }
}
""";

        Files.createDirectories(csDestino.getParent());
        // Grava com UTF-8 BOM para o compilador C# (csc.exe) reconhecer todos os caracteres especiais da língua portuguesa
        try (FileOutputStream fos = new FileOutputStream(csDestino.toFile())) {
            fos.write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });
            fos.write(codigoCS.getBytes(StandardCharsets.UTF_8));
        }
        System.out.println("Código C# do instalador gerado em: " + csDestino.toAbsolutePath());
    }
}

