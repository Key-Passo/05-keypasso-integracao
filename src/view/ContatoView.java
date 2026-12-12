package view;

import controller.AgendaController;
import model.Contato;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

public class ContatoView extends JPanel {

    // IDENTIDADE VISUAL

    private static final Color BG = new Color(13,17,23);
    private static final Color CARD = new Color(21,27,36);
    private static final Color BORDER = new Color(40,51,68);
    private static final Color BLUE = new Color(0,136,255);
    private static final Color YELLOW = new Color(255,230,0);
    private static final Color TEXT = new Color(240,244,250);
    private static final Color MUTED = new Color(160,175,200);
    private static final Color SELECTED = new Color(12,38,75);
    private static final Color RED = new Color(248,113,113);

    private final AgendaController controller;

    private final ArrayList<Contato> contatos =
        new ArrayList<>();

    private final JPanel pagina =
        transparente(new BorderLayout(0,18));

    private final JPanel grade =
        transparente(new GridLayout(0,2,14,14));

    private final JLabel contador =
        label("",13,MUTED,false);

    private final JButton gridBtn =
        botao("","grid",false,() -> mudarModo(false));

    private final JButton listBtn =
        botao("","list",false,() -> mudarModo(true));

    private final JScrollPane scroll;

    private boolean modoLista = false;
    private boolean falhaCarga = false;

    // PESQUISA COM PLACEHOLDER

    private final JTextField busca = new JTextField() {

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if(getText().isEmpty()) {

                g.setColor(MUTED);
                g.setFont(getFont());

                FontMetrics fm = g.getFontMetrics();

                g.drawString(
                    "Pesquisar nome, celular, e-mail ou ID...",
                    getInsets().left,
                    (getHeight()
                    + fm.getAscent()
                    - fm.getDescent()) / 2
                );
            }
        }
    };

    // CONSTRUTOR

    public ContatoView(AgendaController controller) {

        this.controller = Objects.requireNonNull(controller);

        setLayout(new BorderLayout());
        setBackground(BG);

        // BARRA SUPERIOR

        JPanel barra = new JPanel(new BorderLayout(14,0));

        barra.setBackground(CARD);

        barra.setBorder(
            BorderFactory.createEmptyBorder(12,24,12,24)
        );

        JPanel marca = transparente(
            new FlowLayout(FlowLayout.LEFT,8,0)
        );

        marca.add(new JLabel(
            new Icone("key",BLUE,32)
        ));

        JLabel logo = new JLabel(
            "<html>Key"
            + "<font color='#0088FF'>Passo</font>"
            + "<font color='#FFE600'>*</font></html>"
        );

        logo.setFont(new Font(
            "Segoe UI",Font.BOLD,22
        ));

        logo.setForeground(TEXT);

        marca.add(logo);

        marca.add(label(
            "  |  Contatos",13,MUTED,false
        ));

        barra.add(marca,BorderLayout.WEST);

        barra.add(
            botao("Voltar","back",false,this::voltar),
            BorderLayout.EAST
        );

        add(barra,BorderLayout.NORTH);

        // CABEÇALHO

        JPanel topo = transparente(
            new BorderLayout(0,14)
        );

        JPanel linha = transparente(
            new BorderLayout(12,0)
        );

        JPanel titulos = transparente(
            new GridLayout(2,1,0,2)
        );

        titulos.add(label(
            "Meus contatos",28,TEXT,true
        ));

        titulos.add(label(
            "Organize e encontre seus contatos.",
            13,MUTED,false
        ));

        linha.add(titulos,BorderLayout.CENTER);

        JPanel direita = transparente(
            new FlowLayout(FlowLayout.RIGHT,0,5)
        );

        direita.add(botao(
            "Novo contato","plus",true,
            () -> abrir(null)
        ));

        linha.add(direita,BorderLayout.EAST);

        topo.add(linha,BorderLayout.NORTH);

        // CAMPO DE PESQUISA

        JPanel pesquisa = superficie(
            new BorderLayout(8,0),
            CARD,BORDER,14,8
        );

        pesquisa.add(
            new JLabel(new Icone("search",MUTED,19)),
            BorderLayout.WEST
        );

        campo(busca);

        busca.setBorder(
            BorderFactory.createEmptyBorder(4,4,4,4)
        );

        busca.setOpaque(false);

        busca.setPreferredSize(new Dimension(100,30));

        busca.getAccessibleContext().setAccessibleName(
            "Pesquisar contatos"
        );

        pesquisa.add(busca,BorderLayout.CENTER);

        pesquisa.add(
            label("Ctrl K",12,MUTED,false),
            BorderLayout.EAST
        );

        topo.add(pesquisa,BorderLayout.CENTER);

        pagina.add(topo,BorderLayout.NORTH);

        // ÁREA DE CONTATOS

        JPanel corpo = transparente(
            new BorderLayout(0,12)
        );

        JPanel info = transparente(new BorderLayout());

        info.add(contador,BorderLayout.CENTER);

        JPanel modos = transparente(
            new FlowLayout(FlowLayout.RIGHT,5,0)
        );

        modos.add(botao(
            "Atualizar",null,false,this::recarregar
        ));

        gridBtn.setToolTipText("Visualizar em cartões");

        gridBtn.getAccessibleContext().setAccessibleName(
            "Visualizar em cartões"
        );

        listBtn.setToolTipText("Visualizar em lista");

        listBtn.getAccessibleContext().setAccessibleName(
            "Visualizar em lista"
        );

        modos.add(gridBtn);
        modos.add(listBtn);

        info.add(modos,BorderLayout.EAST);

        corpo.add(info,BorderLayout.NORTH);
        corpo.add(grade,BorderLayout.CENTER);

        pagina.add(corpo,BorderLayout.CENTER);

        // ROLAGEM E CENTRALIZAÇÃO

        Rolavel suporte = new Rolavel();

        suporte.add(pagina,BorderLayout.NORTH);

        scroll = new JScrollPane(suporte);

        scroll.setBorder(null);

        scroll.getViewport().setBackground(BG);

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar()
            .setUnitIncrement(20);

        add(scroll,BorderLayout.CENTER);

        scroll.getViewport().addComponentListener(
            new ComponentAdapter() {

                public void componentResized(
                    ComponentEvent e
                ) {
                    ajustar();
                }
            }
        );

        // PESQUISA INSTANTÂNEA

        busca.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    atualizar();
                }

                public void removeUpdate(DocumentEvent e) {
                    atualizar();
                }

                public void changedUpdate(DocumentEvent e) {
                    atualizar();
                }
            }
        );

        // ATALHOS

        atalho(
            "control K","buscar",
            () -> busca.requestFocusInWindow()
        );

        atalho(
            "control N","novo",
            () -> abrir(null)
        );

        recarregar();

        SwingUtilities.invokeLater(this::ajustar);
    }

    // AJUSTE RESPONSIVO

    private void ajustar() {

        int margem = Math.max(
            24,
            (scroll.getViewport().getWidth()-1100)/2
        );

        pagina.setBorder(
            BorderFactory.createEmptyBorder(
                24,margem,24,margem
            )
        );

        atualizar();
    }

    // ALTERNAR LISTA E CARTÕES

    private void mudarModo(boolean lista) {

        modoLista = lista;

        atualizar();
    }

    // CARREGAR CONTATOS

    private void recarregar() {

        try {

            ArrayList<Contato> dados =
                new ArrayList<>(controller.listarContatos());

            dados.sort(
                Comparator.comparing(
                    c -> normalizar(c.getNome())
                )
            );

            contatos.clear();
            contatos.addAll(dados);

            falhaCarga = false;

        } catch(SQLException e) {

            falhaCarga = true;

            e.printStackTrace();
        }

        atualizar();
    }

    // NORMALIZAÇÃO DA PESQUISA

    private static String seguro(String s) {

        return s == null ? "" : s;
    }

    private static String normalizar(String s) {

        return Normalizer.normalize(
            seguro(s),Normalizer.Form.NFD
        )
        .replaceAll("\\p{M}+", "")
        .toLowerCase(Locale.ROOT);
    }

    private boolean corresponde(Contato c, String q) {

        if (q.isEmpty()) {
            return true;
        }

        // Pesquisa exata por ID
        if (q.matches("#?[0-9]+")) {

            String id = q.replace("#", "");

            return Integer.toString(c.getId()).equals(id);
        }

        // Pesquisa por nome ou e-mail
        String dados = normalizar(
            c.getNome() + " "
            + seguro(c.getCelular()) + " "
            + seguro(c.getEmail())
        );

        if (dados.contains(q)) {
            return true;
        }

        // Pesquisa por celular
        String numero = q.replaceAll("\\D", "");

        return q.matches("[0-9+() .-]+")
            && !numero.isEmpty()
            && seguro(c.getCelular())
                .replaceAll("\\D", "")
                .contains(numero);
    }
    // ATUALIZAR INTERFACE

    private void atualizar() {

        if(scroll == null) return;

        grade.removeAll();

        int largura = Math.max(
            300,
            scroll.getViewport().getWidth()
            - pagina.getInsets().left
            - pagina.getInsets().right
        );

        int colunas = modoLista
            ? 1
            : Math.max(1,Math.min(3,(largura+14)/324));

        String q = normalizar(
            busca.getText().trim()
        );

        int n = 0;

        for(Contato c : contatos) {

            if(!corresponde(c,q)) {
                continue;
            }

            grade.add(cartao(c));

            n++;
        }

        contador.setForeground(
            falhaCarga ? RED : MUTED
        );

        contador.setText(
            falhaCarga
                ? "Falha ao atualizar. Dados anteriores podem estar desatualizados."
                : n+(n==1 ? " contato" : " contatos")
        );

        // ESTADO VAZIO

        if(n == 0) {

            colunas = 1;

            JPanel vazio = superficie(
                new BorderLayout(0,10),
                CARD,BORDER,18,24
            );

            JLabel msg = label(
                falhaCarga
                    ? "Não foi possível carregar os contatos."
                    : q.isEmpty()
                        ? "Sua agenda está vazia"
                        : "Nenhum contato encontrado",
                18,TEXT,true
            );

            vazio.add(msg,BorderLayout.NORTH);

            vazio.add(label(
                falhaCarga
                    ? "Verifique a conexão e clique em Atualizar."
                    : q.isEmpty()
                        ? "Adicione seu primeiro contato."
                        : "Tente outro termo de pesquisa.",
                14,MUTED,false
            ));

            JPanel acoes = transparente(
                new FlowLayout(FlowLayout.LEFT,0,0)
            );

            acoes.add(
                falhaCarga
                    ? botao(
                        "Tentar novamente",null,false,
                        this::recarregar
                    )
                    : q.isEmpty()
                        ? botao(
                            "Novo contato","plus",true,
                            () -> abrir(null)
                        )
                        : botao(
                            "Limpar pesquisa",null,false,
                            () -> busca.setText("")
                        )
            );

            vazio.add(acoes,BorderLayout.SOUTH);

            grade.add(vazio);
        }

        grade.setLayout(
            new GridLayout(0,colunas,14,14)
        );

        while(grade.getComponentCount()%colunas != 0) {

            grade.add(
                transparente(new BorderLayout())
            );
        }

        gridBtn.putClientProperty("ativo",!modoLista);
        listBtn.putClientProperty("ativo",modoLista);

        gridBtn.repaint();
        listBtn.repaint();

        grade.revalidate();
        grade.repaint();
    }

    // INICIAIS DO CONTATO

    private static String iniciais(String nome) {

        String s = seguro(nome).trim();

        if(s.isEmpty()) {
            return "?";
        }

        String[] p = s.split("\\s+");

        String a = new String(
            Character.toChars(p[0].codePointAt(0))
        );

        if(p.length > 1) {

            a += new String(
                Character.toChars(
                    p[p.length-1].codePointAt(0)
                )
            );
        }

        return a.toUpperCase(Locale.ROOT);
    }

    // CARTÃO DE CONTATO

    private JPanel cartao(Contato c) {

        JPanel p = superficie(
            new BorderLayout(10,8),
            CARD,BORDER,18,14
        );

        p.setPreferredSize(
            new Dimension(290,modoLista ? 104 : 166)
        );

        JPanel cab = transparente(
            new BorderLayout(8,0)
        );

        // AVATAR

        JLabel avatar = label(
            iniciais(c.getNome()),15,BLUE,true
        );

        avatar.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        JPanel circulo = superficie(
            new BorderLayout(),
            SELECTED,SELECTED,44,0
        );

        circulo.setPreferredSize(
            new Dimension(44,44)
        );

        circulo.add(avatar);

        cab.add(circulo,BorderLayout.WEST);

        // IDENTIFICAÇÃO

        JPanel identidade = transparente(
            new GridLayout(2,1,0,1)
        );

        JLabel nome = label(
            seguro(c.getNome()),17,TEXT,true
        );

        nome.setToolTipText(seguro(c.getNome()));

        identidade.add(nome);

        identidade.add(label(
            "ID #"+c.getId(),12,MUTED,false
        ));

        cab.add(identidade,BorderLayout.CENTER);

        // BOTÃO EDITAR

        JButton editar = botao(
            "","edit",false,() -> abrir(c)
        );

        editar.setToolTipText("Editar contato");

        editar.getAccessibleContext().setAccessibleName(
            "Editar "+c.getNome()
        );

        // MENU DE TRÊS PONTOS

        JButton mais = botao(
            "","more",false,() -> {}
        );

        mais.setToolTipText("Mais opções");

        mais.getAccessibleContext().setAccessibleName(
            "Mais opções de "+c.getNome()
        );

        JPopupMenu menu = new JPopupMenu();

        menu.setBackground(CARD);

        JMenuItem excluir =
            new JMenuItem("Excluir contato");

        excluir.setBackground(CARD);
        excluir.setForeground(RED);

        excluir.addActionListener(e -> excluir(c));

        menu.add(excluir);

        mais.addActionListener(e ->
            menu.show(mais,0,mais.getHeight())
        );

        JPanel acoes = transparente(
            new FlowLayout(FlowLayout.RIGHT,1,0)
        );

        acoes.add(editar);
        acoes.add(mais);

        cab.add(acoes,BorderLayout.EAST);

        p.add(cab,BorderLayout.NORTH);

        // DADOS DO CONTATO

        JPanel dados = transparente(
            new GridLayout(
                modoLista ? 1 : 2,
                modoLista ? 2 : 1,
                12,4
            )
        );

        dados.add(detalhe(
            "phone",
            c.getCelular(),
            "Sem celular"
        ));

        dados.add(detalhe(
            "mail",
            c.getEmail(),
            "Sem e-mail"
        ));

        p.add(dados,BorderLayout.CENTER);

        return p;
    }

    private JLabel detalhe(
        String ic,String valor,String vazio
    ) {

        JLabel l = label(
            seguro(valor).isBlank() ? vazio : valor,
            13,MUTED,false
        );

        l.setIcon(new Icone(ic,MUTED,17));

        l.setIconTextGap(8);

        l.setToolTipText(seguro(valor));

        return l;
    }

    // FORMULÁRIO DE CADASTRO E EDIÇÃO

    private void abrir(Contato c) {

        JDialog d = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            c == null ? "Novo contato" : "Editar contato",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        d.setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE
        );

        JPanel p = new JPanel(
            new BorderLayout(0,16)
        );

        p.setBackground(CARD);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                22,24,22,24
            )
        );

        p.add(label(
            c == null ? "Novo contato" : "Editar contato",
            23,TEXT,true
        ),BorderLayout.NORTH);

        // VALORES ORIGINAIS

        String n0 = c == null
            ? "" : seguro(c.getNome());

        String t0 = c == null
            ? "" : seguro(c.getCelular());

        String m0 = c == null
            ? "" : seguro(c.getEmail());

        JTextField nome = new JTextField(n0,28);
        JTextField cel = new JTextField(t0,28);
        JTextField email = new JTextField(m0,28);

        campo(nome);
        campo(cel);
        campo(email);

        JPanel form = transparente(
            new GridLayout(0,1,0,6)
        );

        form.add(label(
            "Nome *",13,MUTED,true
        ));

        form.add(nome);

        form.add(label(
            "Celular",13,MUTED,true
        ));

        form.add(cel);

        form.add(label(
            "E-mail",13,MUTED,true
        ));

        form.add(email);

        JLabel msg = label(" ",13,RED,false);

        form.add(msg);

        p.add(form,BorderLayout.CENTER);

        // PROTEGER ALTERAÇÕES

        Runnable cancelar = () -> {

            boolean mudou =
                !n0.equals(nome.getText())
                || !t0.equals(cel.getText())
                || !m0.equals(email.getText());

            if(!mudou || JOptionPane.showConfirmDialog(
                d,
                "Descartar alterações?",
                "Atenção",
                JOptionPane.YES_NO_OPTION

            ) == JOptionPane.YES_OPTION) {

                d.dispose();
            }
        };

        // SALVAR CONTATO

        JButton salvar = botao(
            "Salvar contato",null,true,() -> {

                String n = nome.getText().trim();
                String t = cel.getText().trim();
                String m = email.getText().trim();

                if(n.isEmpty() || n.length()>100) {

                    msg.setText(
                        "Nome obrigatório: até 100 caracteres."
                    );

                    return;
                }

                if(t.length()>20 || m.length()>100) {

                    msg.setText(
                        "Celular: até 20; e-mail: até 100 caracteres."
                    );

                    return;
                }

                if(!m.isEmpty() && !m.matches(
                    "[^\\s@]+@[^\\s@]+\\.[^\\s@]+"
                )) {

                    msg.setText(
                        "Informe um e-mail válido."
                    );

                    return;
                }

                try {

                    boolean ok = c == null

                        ? controller.adicionarContato(
                            new Contato(n,t,m)
                        )

                        : controller.atualizarContato(
                            new Contato(c.getId(),n,t,m)
                        );

                    if(!ok) {

                        msg.setText(
                            "Nenhum contato foi alterado."
                        );

                        return;
                    }

                    d.dispose();

                    busca.setText("");

                    recarregar();

                } catch(SQLException e) {

                    e.printStackTrace();

                    msg.setText(
                        "Falha ao salvar. Tente novamente."
                    );
                }
            }
        );

        JPanel acoes = transparente(
            new FlowLayout(FlowLayout.RIGHT,8,0)
        );

        acoes.add(botao(
            "Cancelar",null,false,cancelar
        ));

        acoes.add(salvar);

        p.add(acoes,BorderLayout.SOUTH);

        d.addWindowListener(new WindowAdapter() {

            public void windowClosing(WindowEvent e) {

                cancelar.run();
            }
        });

        d.setContentPane(p);

        d.getRootPane().setDefaultButton(salvar);

        d.getRootPane().registerKeyboardAction(
            e -> cancelar.run(),
            KeyStroke.getKeyStroke("ESCAPE"),
            WHEN_IN_FOCUSED_WINDOW
        );

        d.pack();

        d.setMinimumSize(new Dimension(480,380));

        d.setSize(
            Math.max(480,d.getWidth()),
            Math.max(380,d.getHeight())
        );

        d.setLocationRelativeTo(this);

        d.setVisible(true);
    }

    // EXCLUIR CONTATO

    private void excluir(Contato c) {

        if(JOptionPane.showConfirmDialog(
            this,
            "Excluir "+c.getNome()+"?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION

        ) != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            if(!controller.excluirContato(c.getId())) {

                JOptionPane.showMessageDialog(
                    this,
                    "Contato não encontrado."
                );
            }

            recarregar();

        } catch(SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                this,
                "Não foi possível excluir o contato.",
                "Erro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // VOLTAR

    private void voltar() {

        Window w =
            SwingUtilities.getWindowAncestor(this);

        if(w != null) {

            w.dispatchEvent(
                new WindowEvent(
                    w,WindowEvent.WINDOW_CLOSING
                )
            );
        }
    }

    // ATALHOS

    private void atalho(
        String tecla,String nome,Runnable r
    ) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(tecla),nome
        );

        getActionMap().put(nome,new AbstractAction() {

            public void actionPerformed(ActionEvent e) {

                r.run();
            }
        });
    }

    // RESUMIR CONTEÚDO

    private static String resumo(String s,int n) {

        if(s == null) return "";

        return s.length()>n
            ? s.substring(0,n-1)+"…"
            : s;
    }

    // PAINÉIS TRANSPARENTES

    private static JPanel transparente(LayoutManager l) {

        JPanel p = new JPanel(l);

        p.setOpaque(false);

        return p;
    }

    // TIPOGRAFIA

    private static JLabel label(
        String s,int size,Color cor,boolean bold
    ) {

        JLabel l = new JLabel();

        l.putClientProperty("html.disable",true);

        l.setText(s);

        l.setForeground(cor);

        l.setFont(new Font(
            "Segoe UI",
            bold ? Font.BOLD : Font.PLAIN,
            size
        ));

        return l;
    }

    // CAMPOS PERSONALIZADOS

    private static void campo(
        javax.swing.text.JTextComponent c
    ) {

        c.setFont(new Font(
            "Segoe UI",Font.PLAIN,14
        ));

        c.setBackground(BG);

        c.setForeground(TEXT);

        c.setCaretColor(TEXT);

        c.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(
                    9,10,9,10
                )
            )
        );
    }

    // SUPERFÍCIES ARREDONDADAS

    private static JPanel superficie(
        LayoutManager l,
        Color fundo,
        Color borda,
        int raio,
        int margem
    ) {

        JPanel p = new JPanel(l) {

            protected void paintComponent(Graphics g) {

                Graphics2D q = (Graphics2D)g.create();

                suavizar(q);

                q.setColor(fundo);

                q.fillRoundRect(
                    0,0,getWidth(),getHeight(),
                    raio,raio
                );

                q.setColor(borda);

                q.drawRoundRect(
                    0,0,getWidth()-1,getHeight()-1,
                    raio,raio
                );

                q.dispose();
            }
        };

        p.setOpaque(false);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                margem,margem,margem,margem
            )
        );

        return p;
    }

    // BOTÕES DE FILTRO

    private static JButton chip(
        String t,String ic,boolean ativo,Runnable r
    ) {

        JButton b = botao(t,ic,false,r);

        b.putClientProperty("ativo",ativo);
        b.putClientProperty("chip",true);

        return b;
    }

    // BOTÕES MODERNOS

    private static JButton botao(
        String t,
        String ic,
        boolean primario,
        Runnable r
    ) {

        JButton b = new JButton(t) {

            protected void paintComponent(Graphics g) {

                Graphics2D q = (Graphics2D)g.create();

                suavizar(q);

                boolean ativo = Boolean.TRUE.equals(
                    getClientProperty("ativo")
                );

                boolean chip = Boolean.TRUE.equals(
                    getClientProperty("chip")
                );

                Color fundo = primario
                    ? new Color(8,105,205)
                    : ativo || getModel().isRollover()
                        ? SELECTED
                        : chip ? CARD : null;

                int raio = chip ? 30 : 10;

                if(fundo != null) {

                    q.setColor(fundo);

                    q.fillRoundRect(
                        0,0,getWidth(),getHeight(),
                        raio,raio
                    );
                }

                if(hasFocus() || ativo) {

                    q.setColor(BLUE);

                    q.drawRoundRect(
                        0,0,
                        getWidth()-1,getHeight()-1,
                        raio,raio
                    );
                }

                q.dispose();

                super.paintComponent(g);
            }
        };

        b.putClientProperty("html.disable",true);

        b.setForeground(TEXT);

        b.setFont(new Font(
            "Segoe UI",Font.BOLD,13
        ));

        b.setOpaque(false);

        b.setContentAreaFilled(false);

        b.setFocusPainted(false);

        b.setBorder(
            BorderFactory.createEmptyBorder(
                8,t.isEmpty()?7:13,
                8,t.isEmpty()?7:13
            )
        );

        if(ic != null) {

            b.setIcon(new Icone(
                ic,
                ic.equals("starFill")
                    ? YELLOW
                    : ic.equals("star") ? MUTED : TEXT,
                17
            ));
        }

        b.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        b.addActionListener(e -> r.run());

        return b;
    }

    // SUAVIZAÇÃO GRÁFICA

    private static void suavizar(Graphics2D g) {

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
    }

    // PAINEL RESPONSIVO

    private static class Rolavel
        extends JPanel implements Scrollable {

        Rolavel() {

            super(new BorderLayout());

            setOpaque(false);
        }

        public Dimension getPreferredScrollableViewportSize() {

            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(
            Rectangle r,int o,int d
        ) {

            return 20;
        }

        public int getScrollableBlockIncrement(
            Rectangle r,int o,int d
        ) {

            return Math.max(20,r.height-20);
        }

        public boolean getScrollableTracksViewportWidth() {

            return true;
        }

        public boolean getScrollableTracksViewportHeight() {

            return false;
        }
    }

    // ÍCONES VETORIAIS

    private static class Icone implements Icon {

        final String tipo;
        final Color cor;
        final int tam;

        Icone(String t,Color c,int s) {

            tipo = t;
            cor = c;
            tam = s;
        }

        public int getIconWidth() {

            return tam;
        }

        public int getIconHeight() {

            return tam;
        }

        public void paintIcon(
            Component c,Graphics g,int x,int y
        ) {

            Graphics2D q = (Graphics2D)g.create();

            suavizar(q);

            q.translate(x,y);

            q.scale(tam/24.0,tam/24.0);

            q.setColor(cor);

            q.setStroke(new BasicStroke(
                1.7f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
            ));

            switch(tipo) {

                // ESTRELA

                case "star":
                case "starFill":

                    Path2D p = new Path2D.Double();

                    for(int i=0;i<10;i++) {

                        double a = -Math.PI/2+i*Math.PI/5;

                        double r = i%2==0 ? 10 : 4.5;

                        double xx = 12+r*Math.cos(a);
                        double yy = 12+r*Math.sin(a);

                        if(i==0)
                            p.moveTo(xx,yy);
                        else
                            p.lineTo(xx,yy);
                    }

                    p.closePath();

                    if(tipo.equals("starFill"))
                        q.fill(p);
                    else
                        q.draw(p);

                    break;

                // LOGO DA CHAVE

                case "key":

                    q.drawOval(2,4,15,15);

                    q.drawLine(13,12,22,12);
                    q.drawLine(19,12,19,17);
                    q.drawLine(22,12,22,15);

                    q.setColor(YELLOW);

                    q.fillOval(6,8,7,7);

                    break;

                // ADICIONAR

                case "plus":

                    q.drawLine(12,4,12,20);
                    q.drawLine(4,12,20,12);

                    break;

                // PESQUISAR

                case "search":

                    q.drawOval(3,3,13,13);
                    q.drawLine(15,15,21,21);

                    break;

                // VOLTAR

                case "back":

                    q.drawLine(4,12,20,12);
                    q.drawLine(4,12,10,6);
                    q.drawLine(4,12,10,18);

                    break;

                // VISUALIZAR EM CARTÕES

                case "grid":

                    for(int i=0;i<2;i++) {

                        for(int j=0;j<2;j++) {

                            q.drawRoundRect(
                                3+i*10,
                                3+j*10,
                                7,7,2,2
                            );
                        }
                    }

                    break;

                // VISUALIZAR EM LISTA

                case "list":

                    for(int i=0;i<3;i++) {

                        q.fillOval(3,5+i*6,2,2);

                        q.drawLine(
                            8,6+i*6,
                            21,6+i*6
                        );
                    }

                    break;

                // MAIS OPÇÕES

                case "more":

                    for(int i=0;i<3;i++) {

                        q.fillOval(4+i*7,10,3,3);
                    }

                    break;

                // CELULAR

                case "phone":

                    q.drawRoundRect(5,2,14,20,3,3);

                    q.drawLine(10,18,14,18);

                    break;

                // E-MAIL

                case "mail":

                    q.drawRoundRect(3,5,18,14,2,2);

                    q.drawLine(3,6,12,13);
                    q.drawLine(12,13,21,6);

                    break;

                // EDITAR

                case "edit":

                    q.drawLine(5,19,18,6);
                    q.drawLine(8,20,21,9);
                    q.drawLine(18,6,21,9);
                    q.drawLine(5,19,4,21);
                    q.drawLine(4,21,8,20);

                    break;
            }

            q.dispose();
        }
    }
}