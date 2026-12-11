/*
 * Created by JFormDesigner on Mon Aug 31 15:32:21 BRT 2026
 */

package br.com.onesys.chamarsenha.ui;

import br.com.onesys.chamarsenha.bo.ChamadaSenhaBO;
import br.com.onesys.chamarsenha.bo.EfeitoSonoro;
import br.com.onesys.chamarsenha.dao.RegistroEmpresaDAO;
import br.com.onesys.chamarsenha.dto.ChamadaSenhaDTO;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

/**
 * @author leviv
 */
public class ChamarSenhaUI extends JFrame {
    private static final int DESIGN_WIDTH = 1100;
    private static final int DESIGN_HEIGHT = 770;
    private static final Locale LOCALE_PT_BR = Locale.forLanguageTag("pt-BR");

    private int codigoSenhaAberta;
    private int senhaAbertaAoVivo;
    private int senhaExibidaAoVivo;
    private int indiceNavegacao;
    private int senhaAtual;
    private int ultimaSenha;
    private int penultimaSenha;
    private int antepenultimaSenha;

    private final ChamadaSenhaBO chamadaSenhaBO = new ChamadaSenhaBO();
    private final RegistroEmpresaDAO registroEmpresaDAO = new RegistroEmpresaDAO();

    private final Map<JComponent, Font> designFonts = new HashMap<>();
    private final Map<JLabel, ImageIcon> designIcons = new HashMap<>();
    private final StringBuilder digitosDigitados = new StringBuilder();
    private Timer relogioTimer;

    public ChamarSenhaUI() throws SQLException {
        setUndecorated(true);
        initComponents();
        configurarTela();
        capturarLayoutOriginal();
        configurarResponsividade();
        configurarTeclado();
        iniciarRelogio();
        inicializarSenhasZeradas();
        carregarNomeFantasia();
        aplicarLayoutResponsivo(getWidth(), getHeight());
    }

    private void configurarTela() {
        setTitle("Chamar Senha");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setBackground(new Color(0x3c3f41));
        getContentPane().setBackground(new Color(0x3c3f41));
        setExtendedState(getExtendedState() | Frame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
    }

    private void capturarLayoutOriginal() {
        registrarComponente(pnlPrincipal);
        registrarComponente(lblLogo);
        registrarComponente(lblNomeFantasia);
        registrarComponente(lblSeparador);
        registrarComponente(lblDiaSemana);
        registrarComponente(lblData);
        registrarComponente(lblHora);
        registrarComponente(lblCabecalho);
        registrarComponente(lblUltimasSenhasTitulo);
        registrarComponente(lblUltimaSenha);
        registrarComponente(lblPenultimaSenha);
        registrarComponente(lblAntepenultimaSenha);
        registrarComponente(lblSenhaAtualTitulo);
        registrarComponente(lblSenhaAtual);
        registrarComponente(lblFundo);
    }

    private void registrarComponente(JComponent componente) {
        if (componente.getFont() != null) {
            designFonts.put(componente, componente.getFont());
        }
        if (componente instanceof JLabel) {
            JLabel label = (JLabel) componente;
            if (label.getIcon() instanceof ImageIcon) {
                designIcons.put(label, (ImageIcon) label.getIcon());
            }
        }
    }

    private void configurarResponsividade() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                aplicarLayoutResponsivo(getWidth(), getHeight());
            }
        });
    }

    private void aplicarLayoutResponsivo(int largura, int altura) {
        if (largura <= 0 || altura <= 0) {
            return;
        }

        double escalaX = largura / (double) DESIGN_WIDTH;
        double escalaY = altura / (double) DESIGN_HEIGHT;
        double escalaFonte = Math.min(escalaX, escalaY);

        lblFundo.setBounds(0, 0, largura, altura);
        pnlPrincipal.setBounds(0, 0, largura, altura);
        redimensionarIcone(lblFundo);

        int alturaCabecalho = Math.max(80, (int) Math.round(120 * escalaY));
        lblCabecalho.setBounds(0, 0, largura, alturaCabecalho);
        redimensionarIcone(lblCabecalho);

        posicionarCabecalho(largura, alturaCabecalho, escalaX, escalaY, escalaFonte);
        posicionarColunaSenhas(largura, altura, alturaCabecalho, escalaX, escalaY, escalaFonte);
        posicionarSenhaAtual(largura, altura, alturaCabecalho, escalaX, escalaY, escalaFonte);

        revalidate();
        repaint();
    }

    private void posicionarCabecalho(int largura, int alturaCabecalho, double escalaX, double escalaY, double escalaFonte) {
        int margemLogo = Math.max(12, (int) Math.round(20 * escalaX));
        int alturaLogo = Math.max(40, (int) Math.round(65 * escalaY));
        int larguraLogo = Math.max(120, (int) Math.round(220 * escalaX));
        int topoLogo = Math.max(8, (int) Math.round((alturaCabecalho - alturaLogo) / 2.0));
        lblLogo.setBounds(margemLogo, topoLogo, larguraLogo, alturaLogo);
        redimensionarIcone(lblLogo, true);

        int larguraRelogio = Math.max(90, (int) Math.round(115 * escalaX));
        int margemDireita = Math.max(12, (int) Math.round(20 * escalaX));
        int larguraSeparador = Math.max(12, (int) Math.round(20 * escalaX));
        int alturaSeparador = Math.max(50, (int) Math.round(85 * escalaY));
        int xRelogio = largura - margemDireita - larguraRelogio;
        int xSeparador = xRelogio - larguraSeparador - Math.max(4, (int) Math.round(10 * escalaX));
        int topoSeparador = Math.max(8, (int) Math.round((alturaCabecalho - alturaSeparador) / 2.0));

        lblSeparador.setBounds(xSeparador, topoSeparador, larguraSeparador, alturaSeparador);
        redimensionarIcone(lblSeparador, true);

        int gapLogoNome = Math.max(8, (int) Math.round(15 * escalaX));
        int xNomeFantasia = margemLogo + larguraLogo + gapLogoNome;
        int xFimNomeFantasia = xSeparador - Math.max(8, (int) Math.round(15 * escalaX));
        int larguraNomeFantasia = Math.max(100, xFimNomeFantasia - xNomeFantasia);
        int alturaNomeFantasia = Math.max(28, (int) Math.round(40 * escalaY));
        int topoNomeFantasia = Math.max(8, (int) Math.round((alturaCabecalho - alturaNomeFantasia) / 2.0));
        lblNomeFantasia.setBounds(xNomeFantasia, topoNomeFantasia, larguraNomeFantasia, alturaNomeFantasia);
        aplicarFonte(lblNomeFantasia, escalaFonte);

        int alturaDia = Math.max(14, (int) Math.round(20 * escalaY));
        int alturaData = Math.max(14, (int) Math.round(18 * escalaY));
        int alturaHora = Math.max(24, (int) Math.round(33 * escalaY));
        int espacoVertical = Math.max(2, (int) Math.round(2 * escalaY));
        int alturaBlocoRelogio = alturaDia + alturaData + alturaHora + (espacoVertical * 2);
        int topoRelogio = Math.max(8, (int) Math.round((alturaCabecalho - alturaBlocoRelogio) / 2.0));

        lblDiaSemana.setBounds(xRelogio, topoRelogio, larguraRelogio, alturaDia);
        lblData.setBounds(xRelogio, topoRelogio + alturaDia, larguraRelogio, alturaData);
        lblHora.setBounds(xRelogio, topoRelogio + alturaDia + alturaData + espacoVertical, larguraRelogio, alturaHora);
        aplicarFonte(lblDiaSemana, escalaFonte);
        aplicarFonte(lblData, escalaFonte);
        aplicarFonte(lblHora, escalaFonte);
    }

    private void posicionarColunaSenhas(int largura, int altura, int alturaCabecalho, double escalaX, double escalaY, double escalaFonte) {
        int margemEsquerda = Math.max(10, (int) Math.round(15 * escalaX));
        int larguraColuna = Math.min(
                Math.max(180, (int) Math.round(275 * escalaX)),
                (int) Math.round(largura * 0.28)
        );
        int margemInferior = Math.max(12, (int) Math.round(20 * escalaY));
        int alturaTitulo = Math.max(28, (int) Math.round(40 * escalaY));
        int gapTitulo = Math.max(8, (int) Math.round(15 * escalaY));
        int gapBoxes = Math.max(6, (int) Math.round(10 * escalaY));

        int topoColuna = alturaCabecalho + Math.max(20, (int) Math.round(55 * escalaY));
        int alturaDisponivel = altura - topoColuna - margemInferior - alturaTitulo - gapTitulo;
        int alturaBox = Math.max(80, (alturaDisponivel - (gapBoxes * 2)) / 3);

        lblUltimasSenhasTitulo.setBounds(margemEsquerda, topoColuna, larguraColuna, alturaTitulo);
        aplicarFonte(lblUltimasSenhasTitulo, escalaFonte);

        int yPrimeiroBox = topoColuna + alturaTitulo + gapTitulo;
        lblUltimaSenha.setBounds(margemEsquerda, yPrimeiroBox, larguraColuna, alturaBox);
        lblPenultimaSenha.setBounds(margemEsquerda, yPrimeiroBox + alturaBox + gapBoxes, larguraColuna, alturaBox);
        lblAntepenultimaSenha.setBounds(margemEsquerda, yPrimeiroBox + (alturaBox + gapBoxes) * 2, larguraColuna, alturaBox);

        float escalaHistorico = (float) Math.min(
                escalaFonte,
                Math.min(larguraColuna / 275f, alturaBox / 160f)
        );
        aplicarFonte(lblUltimaSenha, escalaHistorico);
        aplicarFonte(lblPenultimaSenha, escalaHistorico);
        aplicarFonte(lblAntepenultimaSenha, escalaHistorico);
    }

    private void posicionarSenhaAtual(int largura, int altura, int alturaCabecalho, double escalaX, double escalaY, double escalaFonte) {
        int margemEsquerdaColuna = Math.max(10, (int) Math.round(15 * escalaX));
        int larguraColuna = Math.min(
                Math.max(180, (int) Math.round(275 * escalaX)),
                (int) Math.round(largura * 0.28)
        );
        int gapCentral = Math.max(16, (int) Math.round(40 * escalaX));
        int margemDireita = Math.max(12, (int) Math.round(20 * escalaX));
        int margemInferior = Math.max(12, (int) Math.round(20 * escalaY));

        int xArea = margemEsquerdaColuna + larguraColuna + gapCentral;
        int larguraArea = Math.max(200, largura - xArea - margemDireita);
        int alturaTitulo = Math.max(28, (int) Math.round(40 * escalaY));
        int gapTitulo = Math.max(8, (int) Math.round(10 * escalaY));
        int topoArea = alturaCabecalho + Math.max(12, (int) Math.round(25 * escalaY));
        int alturaNumero = altura - topoArea - alturaTitulo - gapTitulo - margemInferior;

        lblSenhaAtualTitulo.setBounds(xArea, topoArea, larguraArea, alturaTitulo);
        aplicarFonte(lblSenhaAtualTitulo, escalaFonte);

        lblSenhaAtual.setBounds(xArea, topoArea + alturaTitulo + gapTitulo, larguraArea, alturaNumero);
        aplicarFonteSenhaAtual(lblSenhaAtual);
    }

    private void aplicarFonte(JComponent componente, double escala) {
        Font fonteOriginal = designFonts.get(componente);
        if (fonteOriginal != null) {
            float novoTamanho = Math.max(8f, (float) (fonteOriginal.getSize2D() * escala));
            componente.setFont(fonteOriginal.deriveFont(novoTamanho));
        }
    }

    private void aplicarFonteSenhaAtual(JLabel label) {
        Font fonteOriginal = designFonts.get(label);
        if (fonteOriginal == null) {
            return;
        }

        FontMetrics metricas = label.getFontMetrics(fonteOriginal);
        int larguraTexto = metricas.stringWidth(label.getText());
        int alturaTexto = metricas.getHeight();
        if (larguraTexto <= 0 || alturaTexto <= 0) {
            return;
        }

        float escalaLargura = (label.getWidth() * 0.92f) / larguraTexto;
        float escalaAltura = (label.getHeight() * 0.88f) / alturaTexto;
        float escala = Math.min(escalaLargura, escalaAltura);
        float novoTamanho = Math.max(48f, fonteOriginal.getSize2D() * escala);
        label.setFont(fonteOriginal.deriveFont(novoTamanho));
    }

    private void redimensionarIcone(JLabel label) {
        redimensionarIcone(label, false);
    }

    private void redimensionarIcone(JLabel label, boolean preservarProporcao) {
        ImageIcon iconOriginal = designIcons.get(label);
        if (iconOriginal == null) {
            return;
        }

        int larguraDestino = Math.max(1, label.getWidth());
        int alturaDestino = Math.max(1, label.getHeight());
        int larguraOriginal = iconOriginal.getIconWidth();
        int alturaOriginal = iconOriginal.getIconHeight();
        if (larguraOriginal <= 0 || alturaOriginal <= 0) {
            return;
        }

        int larguraIcone = larguraDestino;
        int alturaIcone = alturaDestino;
        if (preservarProporcao) {
            double escala = Math.min(
                    larguraDestino / (double) larguraOriginal,
                    alturaDestino / (double) alturaOriginal
            );
            larguraIcone = Math.max(1, (int) Math.round(larguraOriginal * escala));
            alturaIcone = Math.max(1, (int) Math.round(alturaOriginal * escala));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
        }

        Image imagemRedimensionada = iconOriginal.getImage()
                .getScaledInstance(larguraIcone, alturaIcone, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(imagemRedimensionada));
    }

    private void configurarTeclado() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(event -> {
            if (event.getID() != KeyEvent.KEY_PRESSED || !isVisible() || !isActive()) {
                return false;
            }

            if (event.getKeyCode() >= KeyEvent.VK_0 && event.getKeyCode() <= KeyEvent.VK_9) {
                adicionarDigito((char) ('0' + (event.getKeyCode() - KeyEvent.VK_0)));
                return true;
            }
            if (event.getKeyCode() >= KeyEvent.VK_NUMPAD0 && event.getKeyCode() <= KeyEvent.VK_NUMPAD9) {
                adicionarDigito((char) ('0' + (event.getKeyCode() - KeyEvent.VK_NUMPAD0)));
                return true;
            }

            switch (event.getKeyCode()) {
                case KeyEvent.VK_ENTER:
                    confirmarSenhaTeclado();
                    return true;
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_DOWN:
                    digitosDigitados.setLength(0);
                    decrementarSenha();
                    return true;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_UP:
                    digitosDigitados.setLength(0);
                    incrementarSenha();
                    return true;
                case KeyEvent.VK_F1:
                    abrirDialogoDigitarSenha();
                    return true;
                case KeyEvent.VK_F12:
                    abrirConfiguracaoBanco();
                    return true;
                case KeyEvent.VK_ESCAPE:
                    digitosDigitados.setLength(0);
                    dispose();
                    return true;
                case KeyEvent.VK_BACK_SPACE:
                    if (!digitosDigitados.isEmpty()) {
                        digitosDigitados.deleteCharAt(digitosDigitados.length() - 1);
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

    private void adicionarDigito(char digito) {
        if (digitosDigitados.length() >= 2) {
            digitosDigitados.setLength(0);
        }
        digitosDigitados.append(digito);
    }

    private void confirmarSenhaTeclado() {
        if (!digitosDigitados.isEmpty()) {
            int numero = Integer.parseInt(digitosDigitados.toString());
            digitosDigitados.setLength(0);
            if (numero >= 1 && numero <= 99) {
                chamarSenha(numero);
            }
            return;
        }

        int proximaSenha = senhaAtual <= 0 ? 1 : (senhaAtual >= 99 ? 1 : senhaAtual + 1);
        chamarSenha(proximaSenha);
    }

    private void abrirConfiguracaoBanco() {
        DatabaseConfigUI configUI = new DatabaseConfigUI(this, null);
        configUI.setVisible(true);
        if (!configUI.isSalvoComSucesso()) {
            return;
        }

        try {
            carregarNomeFantasia();
        } catch (SQLException ignored) {
        }
    }

    private void abrirDialogoDigitarSenha() {
        JDialog dialogo = new JDialog(this, "Digitar senha", true);
        dialogo.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialogo.getContentPane().setBackground(new Color(0x3c3f41));

        JLabel lblInstrucao = new JLabel("Digite o número da senha:");
        lblInstrucao.setForeground(Color.WHITE);
        lblInstrucao.setFont(new Font("Source Sans 3", Font.PLAIN, 16));
        lblInstrucao.setHorizontalAlignment(SwingConstants.CENTER);

        JTextField txtSenha = new JTextField(senhaAtual > 0 ? formatarSenha(senhaAtual) : "", 2);
        txtSenha.setHorizontalAlignment(JTextField.CENTER);
        txtSenha.setFont(new Font("Source Sans 3", Font.PLAIN, 28));
        txtSenha.setBackground(new Color(0x59636c));
        txtSenha.setForeground(Color.WHITE);
        txtSenha.setCaretColor(Color.WHITE);
        txtSenha.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        txtSenha.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offset, String str, AttributeSet attr) throws BadLocationException {
                if (str == null) {
                    return;
                }
                String numeros = str.replaceAll("\\D", "");
                if (numeros.isEmpty()) {
                    return;
                }
                int espaco = 2 - getLength();
                if (espaco <= 0) {
                    return;
                }
                if (numeros.length() > espaco) {
                    numeros = numeros.substring(0, espaco);
                }
                super.insertString(offset, numeros, attr);
            }
        });

        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBackground(new Color(0x3c3f41));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        painel.add(lblInstrucao, BorderLayout.NORTH);
        painel.add(txtSenha, BorderLayout.CENTER);

        dialogo.add(painel);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        txtSenha.addActionListener(e -> aplicarSenhaDigitada(dialogo, txtSenha));

        dialogo.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtSenha.requestFocusInWindow();
                txtSenha.selectAll();
            }
        });

        dialogo.setVisible(true);
    }

    private void aplicarSenhaDigitada(JDialog dialogo, JTextField txtSenha) {
        String texto = txtSenha.getText().trim();
        if (texto.isEmpty()) {
            return;
        }

        try {
            int numero = Integer.parseInt(texto);
            if (numero >= 1 && numero <= 99) {
                digitosDigitados.setLength(0);
                chamarSenha(numero);
                dialogo.dispose();
            }
        } catch (NumberFormatException ignored) {
            txtSenha.selectAll();
        }
    }

    private void incrementarSenha() {
        if (indiceNavegacao > obterIndiceMinimoNavegacao()) {
            indiceNavegacao--;
            senhaAtual = obterSenhaPorIndice(indiceNavegacao);
            atualizarSenhas();
        }
    }

    private void decrementarSenha() {
        for (int proximoIndice = indiceNavegacao + 1; proximoIndice <= 3; proximoIndice++) {
            int senha = obterSenhaHistorico(proximoIndice);
            if (senha > 0) {
                indiceNavegacao = proximoIndice;
                senhaAtual = senha;
                atualizarSenhas();
                return;
            }
        }
    }

    private int obterSenhaHistorico(int indice) {
        return switch (indice) {
            case 1 -> ultimaSenha;
            case 2 -> penultimaSenha;
            case 3 -> antepenultimaSenha;
            default -> 0;
        };
    }

    private int obterSenhaPorIndice(int indice) {
        if (indice == 0) {
            return senhaExibidaAoVivo;
        }
        return obterSenhaHistorico(indice);
    }

    private int obterIndiceMinimoNavegacao() {
        if (codigoSenhaAberta > 0 || senhaExibidaAoVivo > 0) {
            return 0;
        }
        if (ultimaSenha > 0) {
            return 1;
        }
        if (penultimaSenha > 0) {
            return 2;
        }
        if (antepenultimaSenha > 0) {
            return 3;
        }
        return 0;
    }

    private void chamarSenha(int novaSenha) {
        if (novaSenha < 1 || novaSenha > 99) {
            return;
        }
        if (novaSenha == senhaAtual && codigoSenhaAberta > 0 && indiceNavegacao == 0) {
            tocarEfeitoSenha();
            return;
        }

        Optional<ChamadaSenhaDTO> senhaChamada;
        try {
            senhaChamada = chamadaSenhaBO.chamarSenha(codigoSenhaAberta, novaSenha);
        } catch (SQLException e) {
            exibirErroOperacao("Não foi possível chamar a senha no banco de dados.", e);
            return;
        }
        if (senhaChamada.isEmpty()) {
            return;
        }

        int senhaAnterior = senhaAtual;
        if (senhaAnterior > 0) {
            antepenultimaSenha = penultimaSenha;
            penultimaSenha = ultimaSenha;
            ultimaSenha = senhaAnterior;
        }

        codigoSenhaAberta = senhaChamada.get().getCodigo();
        senhaAtual = novaSenha;
        senhaExibidaAoVivo = novaSenha;
        senhaAbertaAoVivo = novaSenha;
        indiceNavegacao = 0;

        atualizarSenhas();
        tocarEfeitoSenha();
    }

    private void inicializarSenhasZeradas() {
        codigoSenhaAberta = 0;
        senhaAbertaAoVivo = 0;
        senhaExibidaAoVivo = 0;
        indiceNavegacao = 0;
        senhaAtual = 0;
        ultimaSenha = 0;
        penultimaSenha = 0;
        antepenultimaSenha = 0;
        atualizarSenhas();
    }

    private void carregarNomeFantasia() throws SQLException {
        registroEmpresaDAO.buscarNomeFantasia()
                .ifPresent(nome -> lblNomeFantasia.setText(nome.toUpperCase(LOCALE_PT_BR)));
    }

    private void exibirErroOperacao(String mensagem, Exception erro) {
        JOptionPane.showMessageDialog(
                this,
                mensagem + "\n\n" + erro.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void tocarEfeitoSenha() {
        EfeitoSonoro.tocarNextInLine(getClass());
    }

    private void atualizarSenhas() {
        lblSenhaAtual.setText(formatarSenha(senhaAtual));
        lblUltimaSenha.setText(formatarSenha(ultimaSenha));
        lblPenultimaSenha.setText(formatarSenha(penultimaSenha));
        lblAntepenultimaSenha.setText(formatarSenha(antepenultimaSenha));
        aplicarFonteSenhaAtual(lblSenhaAtual);
    }

    private String formatarSenha(int senha) {
        return String.format("%02d", senha);
    }

    private void iniciarRelogio() {
        atualizarRelogio();
        relogioTimer = new Timer(1000, e -> atualizarRelogio());
        relogioTimer.start();
    }

    private void atualizarRelogio() {
        LocalDateTime agora = LocalDateTime.now();
        String diaSemana = agora.getDayOfWeek()
                .getDisplayName(TextStyle.FULL, LOCALE_PT_BR)
                .toUpperCase(LOCALE_PT_BR);
        lblDiaSemana.setText(diaSemana);
        lblData.setText(agora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        lblHora.setText(agora.format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    @Override
    public void dispose() {
        if (relogioTimer != null) {
            relogioTimer.stop();
        }
        super.dispose();
    }

    private void initComponents() {
        // JFormDesigner - Component initialization - DO NOT MODIFY  //GEN-BEGIN:initComponents  @formatter:off
        // Generated using JFormDesigner non-commercial license
        pnlPrincipal = new JPanel();
        lblLogo = new JLabel();
        lblNomeFantasia = new JLabel();
        lblSeparador = new JLabel();
        lblDiaSemana = new JLabel();
        lblData = new JLabel();
        lblHora = new JLabel();
        lblCabecalho = new JLabel();
        lblUltimasSenhasTitulo = new JLabel();
        lblUltimaSenha = new JLabel();
        lblPenultimaSenha = new JLabel();
        lblAntepenultimaSenha = new JLabel();
        lblSenhaAtualTitulo = new JLabel();
        lblSenhaAtual = new JLabel();
        lblFundo = new JLabel();

        //======== this ========
        var contentPane = getContentPane();
        contentPane.setLayout(null);

        //======== pnlPrincipal ========
        {
            pnlPrincipal.setOpaque(false);
            pnlPrincipal.setLayout(null);

            //---- lblLogo ----
            lblLogo.setIcon(new ImageIcon(getClass().getResource("/br/com/onesys/chamarsenha/resources/Logo.png")));
            pnlPrincipal.add(lblLogo);
            lblLogo.setBounds(20, 25, 220, 65);

            //---- lblNomeFantasia ----
            lblNomeFantasia.setText("NOME FANTASIA");
            lblNomeFantasia.setForeground(Color.white);
            lblNomeFantasia.setFont(new Font("Source Sans 3", Font.PLAIN, 36));
            lblNomeFantasia.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblNomeFantasia);
            lblNomeFantasia.setBounds(275, 35, 645, 40);

            //---- lblSeparador ----
            lblSeparador.setIcon(new ImageIcon(getClass().getResource("/br/com/onesys/chamarsenha/resources/PrincipalMenuSeparador.png")));
            lblSeparador.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblSeparador);
            lblSeparador.setBounds(920, 15, 20, 85);

            //---- lblDiaSemana ----
            lblDiaSemana.setText("SEXTA - FEIRA");
            lblDiaSemana.setForeground(Color.white);
            lblDiaSemana.setFont(new Font("Source Sans 3 Black", Font.PLAIN, 12));
            lblDiaSemana.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblDiaSemana);
            lblDiaSemana.setBounds(950, 25, 115, 20);

            //---- lblData ----
            lblData.setText("00/00/0000");
            lblData.setForeground(Color.white);
            lblData.setFont(new Font("Source Sans 3 Black", Font.PLAIN, 13));
            lblData.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblData);
            lblData.setBounds(950, 45, 115, 18);

            //---- lblHora ----
            lblHora.setText("00:00");
            lblHora.setForeground(Color.white);
            lblHora.setFont(new Font("Source Sans 3 ExtraLight", Font.PLAIN, 36));
            lblHora.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblHora);
            lblHora.setBounds(950, 60, 115, 33);

            //---- lblCabecalho ----
            lblCabecalho.setIcon(new ImageIcon(getClass().getResource("/br/com/onesys/chamarsenha/resources/PrincipalCabecalho.png")));
            pnlPrincipal.add(lblCabecalho);
            lblCabecalho.setBounds(0, 0, 1100, 120);

            //---- lblUltimasSenhasTitulo ----
            lblUltimasSenhasTitulo.setText("\u00daLTIMAS SENHAS");
            lblUltimasSenhasTitulo.setForeground(Color.white);
            lblUltimasSenhasTitulo.setFont(new Font("Source Sans 3", Font.PLAIN, 26));
            lblUltimasSenhasTitulo.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblUltimasSenhasTitulo);
            lblUltimasSenhasTitulo.setBounds(10, 175, 255, 40);

            //---- lblUltimaSenha ----
            lblUltimaSenha.setBorder(null);
            lblUltimaSenha.setBackground(new Color(0x59636c));
            lblUltimaSenha.setOpaque(true);
            lblUltimaSenha.setText("00");
            lblUltimaSenha.setFont(new Font("Source Sans 3", Font.BOLD, 150));
            lblUltimaSenha.setHorizontalAlignment(SwingConstants.CENTER);
            lblUltimaSenha.setForeground(Color.white);
            pnlPrincipal.add(lblUltimaSenha);
            lblUltimaSenha.setBounds(15, 230, 275, 160);

            //---- lblPenultimaSenha ----
            lblPenultimaSenha.setBorder(null);
            lblPenultimaSenha.setBackground(new Color(0x59636c));
            lblPenultimaSenha.setOpaque(true);
            lblPenultimaSenha.setText("00");
            lblPenultimaSenha.setFont(new Font("Source Sans 3", Font.BOLD, 150));
            lblPenultimaSenha.setHorizontalAlignment(SwingConstants.CENTER);
            lblPenultimaSenha.setForeground(Color.white);
            pnlPrincipal.add(lblPenultimaSenha);
            lblPenultimaSenha.setBounds(15, 400, 275, 160);

            //---- lblAntepenultimaSenha ----
            lblAntepenultimaSenha.setBorder(null);
            lblAntepenultimaSenha.setBackground(new Color(0x59636c));
            lblAntepenultimaSenha.setOpaque(true);
            lblAntepenultimaSenha.setText("00");
            lblAntepenultimaSenha.setFont(new Font("Source Sans 3", Font.BOLD, 150));
            lblAntepenultimaSenha.setHorizontalAlignment(SwingConstants.CENTER);
            lblAntepenultimaSenha.setForeground(Color.white);
            pnlPrincipal.add(lblAntepenultimaSenha);
            lblAntepenultimaSenha.setBounds(15, 570, 275, 160);

            //---- lblSenhaAtualTitulo ----
            lblSenhaAtualTitulo.setText("SENHA ATUAL");
            lblSenhaAtualTitulo.setForeground(Color.white);
            lblSenhaAtualTitulo.setFont(new Font("Source Sans 3", Font.PLAIN, 36));
            lblSenhaAtualTitulo.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblSenhaAtualTitulo);
            lblSenhaAtualTitulo.setBounds(470, 125, 430, 40);

            //---- lblSenhaAtual ----
            lblSenhaAtual.setText("00");
            lblSenhaAtual.setForeground(Color.white);
            lblSenhaAtual.setFont(new Font("Source Sans 3", Font.PLAIN, 450));
            lblSenhaAtual.setHorizontalAlignment(SwingConstants.CENTER);
            pnlPrincipal.add(lblSenhaAtual);
            lblSenhaAtual.setBounds(330, 170, 715, 560);

            {
                // compute preferred size
                Dimension preferredSize = new Dimension();
                for(int i = 0; i < pnlPrincipal.getComponentCount(); i++) {
                    Rectangle bounds = pnlPrincipal.getComponent(i).getBounds();
                    preferredSize.width = Math.max(bounds.x + bounds.width, preferredSize.width);
                    preferredSize.height = Math.max(bounds.y + bounds.height, preferredSize.height);
                }
                Insets insets = pnlPrincipal.getInsets();
                preferredSize.width += insets.right;
                preferredSize.height += insets.bottom;
                pnlPrincipal.setMinimumSize(preferredSize);
                pnlPrincipal.setPreferredSize(preferredSize);
            }
        }
        contentPane.add(pnlPrincipal);
        pnlPrincipal.setBounds(0, 0, pnlPrincipal.getPreferredSize().width, 770);

        //---- lblFundo ----
        lblFundo.setIcon(new ImageIcon(getClass().getResource("/br/com/onesys/chamarsenha/resources/FundoSistema.png")));
        lblFundo.setHorizontalAlignment(SwingConstants.CENTER);
        lblFundo.setBackground(new Color(0x3c3f41));
        contentPane.add(lblFundo);
        lblFundo.setBounds(0, 0, 1100, 770);

        {
            // compute preferred size
            Dimension preferredSize = new Dimension();
            for(int i = 0; i < contentPane.getComponentCount(); i++) {
                Rectangle bounds = contentPane.getComponent(i).getBounds();
                preferredSize.width = Math.max(bounds.x + bounds.width, preferredSize.width);
                preferredSize.height = Math.max(bounds.y + bounds.height, preferredSize.height);
            }
            Insets insets = contentPane.getInsets();
            preferredSize.width += insets.right;
            preferredSize.height += insets.bottom;
            contentPane.setMinimumSize(preferredSize);
            contentPane.setPreferredSize(preferredSize);
        }
        pack();
        setLocationRelativeTo(getOwner());
        // JFormDesigner - End of component initialization  //GEN-END:initComponents  @formatter:on
    }

    // JFormDesigner - Variables declaration - DO NOT MODIFY  //GEN-BEGIN:variables  @formatter:off
    // Generated using JFormDesigner non-commercial license
    private JPanel pnlPrincipal;
    private JLabel lblLogo;
    private JLabel lblNomeFantasia;
    private JLabel lblSeparador;
    private JLabel lblDiaSemana;
    private JLabel lblData;
    private JLabel lblHora;
    private JLabel lblCabecalho;
    private JLabel lblUltimasSenhasTitulo;
    private JLabel lblUltimaSenha;
    private JLabel lblPenultimaSenha;
    private JLabel lblAntepenultimaSenha;
    private JLabel lblSenhaAtualTitulo;
    private JLabel lblSenhaAtual;
    private JLabel lblFundo;
    // JFormDesigner - End of variables declaration  //GEN-END:variables  @formatter:on

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            try {
                br.com.onesys.chamarsenha.utils.ApplicationBootstrap.iniciar();
            } catch (Exception e) {
                br.com.onesys.chamarsenha.utils.ApplicationBootstrap.exibirErroInicializacao(e);
            }
        });
    }
}
