import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.Date;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class App extends JFrame {

    private static final Color ROSA_ESCURO = new Color(116, 36, 58);
    private static final Color ROSA_QUEIMADO = new Color(168, 78, 98);
    private static final Color ROSA_HOVER = new Color(92, 26, 46);
    private static final Color FUNDO = new Color(252, 246, 247);
    private static final Color TEXTO = new Color(62, 42, 48);
    private static final Color TEXTO_SUAVE = new Color(122, 92, 100);
    private static final Color LINHA = new Color(232, 214, 218);
    private static final Color SELECAO = new Color(245, 214, 220);
    private static final Color CAMPO_BORDA = new Color(226, 206, 212);

    private final Font fonte = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font fonteNegrito = new Font("Segoe UI", Font.BOLD, 13);
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));
    private final Border bordaCampo = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CAMPO_BORDA),
            new EmptyBorder(6, 10, 6, 10));
    private final Border bordaCampoFoco = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ROSA_QUEIMADO),
            new EmptyBorder(6, 10, 6, 10));

    private MaquiagemDAO dao;
    private DefaultTableModel modelo;
    private JTable tabela;
    private final List<Maquiagem> registros = new ArrayList<Maquiagem>();
    private JTextField campoNome;
    private JTextField campoMarca;
    private JTextField campoTipo;
    private JTextField campoCor;
    private JTextField campoQuantidade;
    private JTextField campoPreco;
    private JTextField campoData;
    private JButton botaoSalvar;
    private JPanel painelFormulario;
    private JSplitPane divisao;
    private JPanel painelModo;
    private JLabel rotuloModo;
    private JLabel rotuloStatus;
    private Integer idEmEdicao;
    private boolean carregando;

    public App() {
        super("MAKEUP STORE");
        prepararBanco();
        montarJanela();
        configurarEventos();
        definirModoNovo();
        atualizarTabela();
    }

    public static void main(String[] args) {
        configurarAmbiente();
        SwingUtilities.invokeLater(() -> {
            App app = new App();
            app.setVisible(true);
        });
    }

    private static void configurarAmbiente() {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"));
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
    }

    private void prepararBanco() {
        try {
            dao = new MaquiagemDAO();
            dao.criarTabela();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao SQLite.\n" + e.getMessage(),
                    "Erro de conexão",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void montarJanela() {
        getContentPane().setBackground(FUNDO);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setIconImage(criarIcone());
        setLayout(new BorderLayout());
        add(criarCabecalho(), BorderLayout.NORTH);

        painelFormulario = criarFormulario();
        JScrollPane rolagemFormulario = new JScrollPane(painelFormulario);
        rolagemFormulario.setBorder(null);
        rolagemFormulario.getViewport().setBackground(FUNDO);
        rolagemFormulario.getVerticalScrollBar().setUnitIncrement(16);
        rolagemFormulario.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT, rolagemFormulario, criarConsulta());
        divisao.setBorder(null);
        divisao.setContinuousLayout(true);
        divisao.setResizeWeight(0);
        divisao.setDividerSize(10);
        divisao.setBackground(FUNDO);
        divisao.setOpaque(true);

        JPanel corpo = new JPanel(new BorderLayout());
        corpo.setBackground(FUNDO);
        corpo.setBorder(new EmptyBorder(12, 18, 4, 18));
        corpo.add(divisao, BorderLayout.CENTER);
        add(corpo, BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                ajustarDivisao();
            }

            @Override
            public void componentResized(ComponentEvent e) {
                ajustarDivisao();
            }
        });

        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int largura = Math.min(1140, area.width);
        int altura = Math.min(760, area.height);
        setMinimumSize(new Dimension(960, Math.min(620, area.height)));
        setSize(largura, altura);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(botaoSalvar);
    }

    private void ajustarDivisao() {
        if (divisao == null || painelFormulario == null) {
            return;
        }
        int disponivel = divisao.getHeight();
        if (disponivel < 220) {
            return;
        }
        int desejado = painelFormulario.getPreferredSize().height + 4;
        int topo = Math.min(desejado, disponivel - 210);
        if (topo < 170) {
            topo = disponivel / 2;
        }
        divisao.setDividerLocation(topo);
    }

    private JPanel criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setPaint(new GradientPaint(0, 0, new Color(104, 28, 50), getWidth(), 0, new Color(184, 92, 110)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(236, 186, 194));
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        cabecalho.setOpaque(true);
        cabecalho.setPreferredSize(new Dimension(100, 96));
        cabecalho.setBorder(new EmptyBorder(12, 26, 12, 26));

        JPanel bloco = new JPanel(new BorderLayout(16, 0));
        bloco.setOpaque(false);
        bloco.add(criarSelo(), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

        JLabel categoria = new JLabel("COSMÉTICOS");
        categoria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        categoria.setForeground(new Color(255, 214, 220));
        categoria.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("MAKEUP STORE");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel("Sistema de gerenciamento de maquiagens");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(255, 228, 232));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(categoria);
        textos.add(Box.createVerticalStrut(2));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(subtitulo);
        bloco.add(textos, BorderLayout.CENTER);
        cabecalho.add(bloco, BorderLayout.WEST);
        return cabecalho;
    }

    private JComponent criarSelo() {
        JPanel selo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 46));
                g2.fillOval(0, 0, 48, 48);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawOval(1, 1, 46, 46);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                desenharTextoCentral(g2, "MS", 48, 48);
                g2.dispose();
            }
        };
        selo.setOpaque(false);
        selo.setPreferredSize(new Dimension(48, 48));
        selo.setMinimumSize(new Dimension(48, 48));
        selo.setMaximumSize(new Dimension(48, 48));
        return selo;
    }

    private JPanel criarFormulario() {
        campoNome = criarCampoTexto("Nome da maquiagem");
        campoMarca = criarCampoTexto("Marca");
        campoTipo = criarCampoTexto("Ex.: batom, base, paleta");
        campoCor = criarCampoTexto("Cor");
        campoQuantidade = criarCampoTexto("Número inteiro, zero ou maior");
        campoPreco = criarCampoTexto("Use vírgula ou ponto. Ex.: 59,90");
        campoData = criarCampoTexto("Formato AAAA-MM-DD");

        JPanel cartao = criarCartao();
        JPanel grade = new JPanel(new GridBagLayout());
        grade.setOpaque(false);
        Insets margem = new Insets(4, 6, 4, 6);

        grade.add(criarTituloSecao("Cadastro"), posicao(0, 0, 2, 1, new Insets(0, 6, 0, 6)));
        grade.add(criarAjuda("Preencha os dados para incluir ou editar uma maquiagem."),
                posicao(0, 1, 2, 1, new Insets(2, 6, 6, 6)));
        grade.add(criarPainelModo(), posicao(0, 2, 2, 1, new Insets(0, 6, 6, 6)));
        grade.add(criarCampo("Nome", campoNome), posicao(0, 3, 1, 0.5, margem));
        grade.add(criarCampo("Marca", campoMarca), posicao(1, 3, 1, 0.5, margem));
        grade.add(criarCampo("Tipo", campoTipo), posicao(0, 4, 1, 0.5, margem));
        grade.add(criarCampo("Cor", campoCor), posicao(1, 4, 1, 0.5, margem));
        grade.add(criarCampo("Estoque", campoQuantidade), posicao(0, 5, 1, 0.5, margem));
        grade.add(criarCampo("Preço", campoPreco), posicao(1, 5, 1, 0.5, margem));
        grade.add(criarCampo("Validade", campoData), posicao(0, 6, 1, 0.5, margem));
        grade.add(criarNotaId(), posicao(1, 6, 1, 0.5, margem));
        grade.add(criarBotoes(), posicao(0, 7, 2, 1, new Insets(8, 6, 0, 6)));

        cartao.add(grade, BorderLayout.CENTER);
        return cartao;
    }

    private JPanel criarPainelModo() {
        painelModo = new JPanel(new BorderLayout());
        painelModo.setBorder(new EmptyBorder(8, 12, 8, 12));
        rotuloModo = new JLabel();
        rotuloModo.setFont(fonteNegrito);
        painelModo.add(rotuloModo, BorderLayout.WEST);
        return painelModo;
    }

    private JPanel criarBotoes() {
        botaoSalvar = criarBotao("Salvar", ROSA_ESCURO, ROSA_HOVER, Color.WHITE, false);
        JButton botaoLimpar = criarBotao("Limpar", Color.WHITE, new Color(252, 240, 242), ROSA_ESCURO, true);
        JButton botaoExcluir = criarBotao("Excluir", new Color(248, 230, 234), new Color(242, 210, 216), ROSA_ESCURO, false);

        botaoSalvar.setToolTipText("Grava a maquiagem no banco de dados");
        botaoLimpar.setToolTipText("Limpa o formulário e inicia um novo cadastro");
        botaoExcluir.setToolTipText("Exclui a maquiagem selecionada na tabela");

        botaoSalvar.addActionListener(evento -> salvar());
        botaoLimpar.addActionListener(evento -> limparFormulario());
        botaoExcluir.addActionListener(evento -> excluir());

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(botaoSalvar);
        esquerda.add(botaoLimpar);

        JPanel painel = new JPanel(new BorderLayout());
        painel.setOpaque(false);
        painel.add(esquerda, BorderLayout.WEST);
        painel.add(botaoExcluir, BorderLayout.EAST);
        return painel;
    }

    private JPanel criarConsulta() {
        String[] colunas = {"ID", "Nome", "Marca", "Tipo", "Cor", "Estoque", "Preço", "Validade"};
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int coluna) {
                if (coluna == 0 || coluna == 5) {
                    return Integer.class;
                }
                if (coluna == 6) {
                    return Double.class;
                }
                return String.class;
            }
        };

        tabela = new JTable(modelo);
        tabela.setFont(fonte);
        tabela.setForeground(TEXTO);
        tabela.setBackground(Color.WHITE);
        tabela.setRowHeight(32);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(new Color(240, 226, 230));
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setSelectionBackground(SELECAO);
        tabela.setSelectionForeground(TEXTO);
        tabela.setFillsViewportHeight(true);
        tabela.setAutoCreateRowSorter(true);
        tabela.setIntercellSpacing(new Dimension(0, 1));
        tabela.setDefaultRenderer(Object.class, new RenderizadorTabela());
        tabela.setDefaultRenderer(Integer.class, new RenderizadorTabela());
        tabela.setDefaultRenderer(Double.class, new RenderizadorTabela());

        JTableHeader cabecalhoTabela = tabela.getTableHeader();
        cabecalhoTabela.setDefaultRenderer(new RenderizadorCabecalho());
        cabecalhoTabela.setReorderingAllowed(false);
        cabecalhoTabela.setBackground(ROSA_ESCURO);
        cabecalhoTabela.setForeground(Color.WHITE);
        ajustarColunas();

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createLineBorder(LINHA));
        rolagem.getViewport().setBackground(Color.WHITE);

        JPanel titulo = new JPanel();
        titulo.setOpaque(false);
        titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
        JLabel secao = criarTituloSecao("Consulta");
        secao.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ajuda = criarAjuda("Selecione uma linha para carregar os dados no formulário.");
        ajuda.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulo.add(secao);
        titulo.add(Box.createVerticalStrut(4));
        titulo.add(ajuda);

        JPanel cartao = criarCartao();
        cartao.add(titulo, BorderLayout.NORTH);
        cartao.add(rolagem, BorderLayout.CENTER);
        return cartao;
    }

    private void ajustarColunas() {
        int[] larguras = {70, 210, 150, 130, 120, 90, 120, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getColumnModel().getColumn(0).setMaxWidth(80);
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(FUNDO);
        rodape.setBorder(new EmptyBorder(6, 28, 14, 28));
        rotuloStatus = new JLabel("Conectado ao SQLite.");
        rotuloStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rotuloStatus.setForeground(TEXTO_SUAVE);
        JLabel banco = new JLabel("SQLite  ·  sistema.db");
        banco.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        banco.setForeground(TEXTO_SUAVE);
        rodape.add(rotuloStatus, BorderLayout.WEST);
        rodape.add(banco, BorderLayout.EAST);
        return rodape;
    }

    private void configurarEventos() {
        tabela.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                aoSelecionarLinha();
            }
        });
    }

    private void aoSelecionarLinha() {
        if (carregando) {
            return;
        }
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Object valor = tabela.getValueAt(linha, 0);
        if (valor == null) {
            return;
        }
        int id = Integer.parseInt(valor.toString());
        Maquiagem maquiagem = buscarPorId(id);
        if (maquiagem != null) {
            preencherFormulario(maquiagem);
        }
    }

    private void preencherFormulario(Maquiagem maquiagem) {
        campoNome.setText(maquiagem.getNome());
        campoMarca.setText(maquiagem.getMarca());
        campoTipo.setText(maquiagem.getTipo());
        campoCor.setText(maquiagem.getCor());
        campoQuantidade.setText(String.valueOf(maquiagem.getQuantidadeEstoque()));
        campoPreco.setText(String.format(Locale.forLanguageTag("pt-BR"), "%.2f", maquiagem.getPreco()));
        campoData.setText(maquiagem.getDataValidade().toString());
        definirModoEdicao(maquiagem.getId());
    }

    private void salvar() {
        String nome = campoNome.getText().trim();
        String marca = campoMarca.getText().trim();
        String tipo = campoTipo.getText().trim();
        String cor = campoCor.getText().trim();
        List<String> erros = new ArrayList<String>();

        if (nome.isEmpty()) {
            erros.add("Informe o nome da maquiagem.");
        }
        if (marca.isEmpty()) {
            erros.add("Informe a marca.");
        }
        if (tipo.isEmpty()) {
            erros.add("Informe o tipo.");
        }
        if (cor.isEmpty()) {
            erros.add("Informe a cor.");
        }

        Integer quantidade = interpretarQuantidade(campoQuantidade.getText());
        if (quantidade == null) {
            erros.add("A quantidade deve ser um número inteiro maior ou igual a zero.");
        }

        Double preco = interpretarPreco(campoPreco.getText());
        if (preco == null) {
            erros.add("O preço deve ser um número maior ou igual a zero. Use vírgula ou ponto.");
        }

        String dataTexto = campoData.getText().trim();
        Date data = null;
        if (!dataTexto.matches("\\d{4}-\\d{2}-\\d{2}")) {
            erros.add("A data deve seguir o formato AAAA-MM-DD.");
        } else {
            data = interpretarData(dataTexto);
            if (data == null) {
                erros.add("A data de validade é inválida.");
            }
        }

        if (!erros.isEmpty()) {
            JOptionPane.showMessageDialog(this, juntarMensagens(erros), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Maquiagem maquiagem = new Maquiagem();
        maquiagem.setNome(nome);
        maquiagem.setMarca(marca);
        maquiagem.setTipo(tipo);
        maquiagem.setCor(cor);
        maquiagem.setQuantidadeEstoque(quantidade.intValue());
        maquiagem.setPreco(preco.doubleValue());
        maquiagem.setDataValidade(data);

        try {
            if (idEmEdicao == null) {
                dao.cadastrar(maquiagem);
                limparFormulario();
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Maquiagem cadastrada com sucesso.", "Cadastro",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                int idPreservado = idEmEdicao.intValue();
                maquiagem.setId(idPreservado);
                boolean atualizou = dao.atualizar(maquiagem);
                if (!atualizou) {
                    JOptionPane.showMessageDialog(this, "Não foi possível atualizar a maquiagem.", "Edição",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                limparFormulario();
                atualizarTabela();
                JOptionPane.showMessageDialog(this,
                        "Maquiagem atualizada com sucesso. O código " + idPreservado + " foi mantido.",
                        "Edição",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Banco de dados",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idEmEdicao == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma maquiagem na tabela para excluir.",
                    "Seleção necessária",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Maquiagem selecionada = buscarPorId(idEmEdicao.intValue());
        String nome = selecionada != null ? selecionada.getNome() : campoNome.getText().trim();
        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja realmente excluir \"" + nome + "\"?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (opcao != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean excluiu = dao.excluir(idEmEdicao.intValue());
            if (excluiu) {
                limparFormulario();
                atualizarTabela();
                JOptionPane.showMessageDialog(this, "Maquiagem excluída com sucesso.", "Exclusão",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Não foi possível excluir a maquiagem.", "Exclusão",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir: " + e.getMessage(), "Exclusão",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormulario() {
        carregando = true;
        campoNome.setText("");
        campoMarca.setText("");
        campoTipo.setText("");
        campoCor.setText("");
        campoQuantidade.setText("");
        campoPreco.setText("");
        campoData.setText("");
        tabela.clearSelection();
        definirModoNovo();
        carregando = false;
        campoNome.requestFocusInWindow();
    }

    private void atualizarTabela() {
        carregando = true;
        modelo.setRowCount(0);
        registros.clear();
        try {
            registros.addAll(dao.listar());
            for (int i = 0; i < registros.size(); i++) {
                Maquiagem maquiagem = registros.get(i);
                modelo.addRow(new Object[] {
                        Integer.valueOf(maquiagem.getId()),
                        maquiagem.getNome(),
                        maquiagem.getMarca(),
                        maquiagem.getTipo(),
                        maquiagem.getCor(),
                        Integer.valueOf(maquiagem.getQuantidadeEstoque()),
                        Double.valueOf(maquiagem.getPreco()),
                        maquiagem.getDataValidade().toString()
                });
            }
            rotuloStatus.setText("Conectado ao SQLite.  " + textoContagem(registros.size()));
        } catch (Exception e) {
            rotuloStatus.setText("Não foi possível carregar as maquiagens.");
            JOptionPane.showMessageDialog(this, "Erro ao consultar o banco: " + e.getMessage(), "Consulta",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            carregando = false;
        }
    }

    private void definirModoNovo() {
        idEmEdicao = null;
        rotuloModo.setText("Novo cadastro");
        rotuloModo.setForeground(ROSA_ESCURO);
        painelModo.setBackground(new Color(248, 230, 234));
        painelModo.repaint();
    }

    private void definirModoEdicao(int id) {
        idEmEdicao = Integer.valueOf(id);
        rotuloModo.setText("Editando o registro " + id + "   ·   o código não pode ser alterado");
        rotuloModo.setForeground(Color.WHITE);
        painelModo.setBackground(ROSA_ESCURO);
        painelModo.repaint();
    }

    private Maquiagem buscarPorId(int id) {
        for (int i = 0; i < registros.size(); i++) {
            Maquiagem maquiagem = registros.get(i);
            if (maquiagem.getId() == id) {
                return maquiagem;
            }
        }
        return null;
    }

    static Integer interpretarQuantidade(String texto) {
        if (texto == null) {
            return null;
        }
        String valor = texto.trim();
        if (!valor.matches("\\d+")) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Double interpretarPreco(String texto) {
        if (texto == null) {
            return null;
        }
        String valor = texto.trim().replace("R$", "").replace(" ", "");
        if (valor.isEmpty()) {
            return null;
        }
        if (valor.contains(",")) {
            valor = valor.replace(".", "").replace(",", ".");
        }
        try {
            double preco = Double.parseDouble(valor);
            if (Double.isNaN(preco) || Double.isInfinite(preco) || preco < 0) {
                return null;
            }
            return Double.valueOf(preco);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static Date interpretarData(String texto) {
        if (texto == null) {
            return null;
        }
        String valor = texto.trim();
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd");
        formato.setLenient(false);
        try {
            formato.parse(valor);
            return Date.valueOf(valor);
        } catch (ParseException | IllegalArgumentException e) {
            return null;
        }
    }

    private String textoContagem(int total) {
        if (total == 0) {
            return "Nenhuma maquiagem cadastrada.";
        }
        if (total == 1) {
            return "1 maquiagem cadastrada.";
        }
        return total + " maquiagens cadastradas.";
    }

    private String juntarMensagens(List<String> erros) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < erros.size(); i++) {
            if (i > 0) {
                texto.append('\n');
            }
            texto.append("• ").append(erros.get(i));
        }
        return texto.toString();
    }

    private JPanel criarCartao() {
        JPanel cartao = new JPanel(new BorderLayout(0, 12));
        cartao.setBackground(Color.WHITE);
        cartao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINHA),
                new EmptyBorder(12, 14, 12, 14)));
        return cartao;
    }

    private JLabel criarTituloSecao(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        rotulo.setForeground(ROSA_ESCURO);
        return rotulo;
    }

    private JLabel criarAjuda(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rotulo.setForeground(TEXTO_SUAVE);
        return rotulo;
    }

    private JPanel criarCampo(String titulo, JTextField campo) {
        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setOpaque(false);
        JLabel rotulo = new JLabel(titulo);
        rotulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rotulo.setForeground(TEXTO_SUAVE);
        rotulo.setPreferredSize(new Dimension(92, 24));
        painel.add(rotulo, BorderLayout.WEST);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarNotaId() {
        JPanel nota = new JPanel(new BorderLayout());
        nota.setOpaque(false);
        JLabel texto = criarAjuda("O código é gerado pelo SQLite e não pode ser alterado.");
        nota.add(texto, BorderLayout.CENTER);
        return nota;
    }

    private JTextField criarCampoTexto(String dica) {
        JTextField campo = new JTextField();
        campo.setFont(fonte);
        campo.setForeground(TEXTO);
        campo.setCaretColor(ROSA_ESCURO);
        campo.setBackground(Color.WHITE);
        campo.setSelectionColor(SELECAO);
        campo.setBorder(bordaCampo);
        campo.setToolTipText(dica);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(bordaCampoFoco);
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(bordaCampo);
            }
        });
        return campo;
    }

    private JButton criarBotao(String texto, Color fundo, Color hover, Color frente, boolean contorno) {
        final Color[] corAtual = new Color[] {fundo};
        JButton botao = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(corAtual[0]);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                if (contorno) {
                    g2.setColor(CAMPO_BORDA);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        botao.setUI(new BasicButtonUI());
        botao.setOpaque(false);
        botao.setContentAreaFilled(false);
        botao.setBorderPainted(false);
        botao.setFocusPainted(false);
        botao.setForeground(frente);
        botao.setFont(fonteNegrito);
        botao.setBorder(new EmptyBorder(8, 18, 8, 18));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                corAtual[0] = hover;
                botao.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                corAtual[0] = fundo;
                botao.repaint();
            }
        });
        return botao;
    }

    private GridBagConstraints posicao(int x, int y, int largura, double peso, Insets margens) {
        GridBagConstraints regras = new GridBagConstraints();
        regras.gridx = x;
        regras.gridy = y;
        regras.gridwidth = largura;
        regras.weightx = peso;
        regras.fill = GridBagConstraints.HORIZONTAL;
        regras.anchor = GridBagConstraints.WEST;
        regras.insets = margens;
        return regras;
    }

    private Image criarIcone() {
        BufferedImage imagem = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagem.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ROSA_ESCURO);
        g2.fillOval(0, 0, 64, 64);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        desenharTextoCentral(g2, "MS", 64, 64);
        g2.dispose();
        return imagem;
    }

    private void desenharTextoCentral(Graphics2D g2, String texto, int largura, int altura) {
        FontMetrics medidas = g2.getFontMetrics();
        int x = (largura - medidas.stringWidth(texto)) / 2;
        int y = (altura - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.drawString(texto, x, y);
    }

    private class RenderizadorCabecalho extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionado, foco, linha, coluna);
            setOpaque(true);
            setBackground(ROSA_ESCURO);
            setForeground(Color.WHITE);
            setFont(fonteNegrito);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(alinhamento(coluna));
            return this;
        }
    }

    private class RenderizadorTabela extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
                boolean foco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionado, foco, linha, coluna);
            setOpaque(true);
            setFont(fonte);
            setForeground(TEXTO);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            if (selecionado) {
                setBackground(SELECAO);
            } else if (linha % 2 == 0) {
                setBackground(Color.WHITE);
            } else {
                setBackground(FUNDO);
            }
            setHorizontalAlignment(alinhamento(coluna));
            if (coluna == 6 && valor instanceof Double) {
                setText(moeda.format(((Double) valor).doubleValue()));
            }
            return this;
        }
    }

    private int alinhamento(int coluna) {
        if (coluna == 0 || coluna == 5 || coluna == 7) {
            return SwingConstants.CENTER;
        }
        if (coluna == 6) {
            return SwingConstants.RIGHT;
        }
        return SwingConstants.LEFT;
    }
}
