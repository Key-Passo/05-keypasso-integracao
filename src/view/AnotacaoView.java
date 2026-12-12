package view;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.TreeSet;

import controller.AnotacaoController;
import model.Anotacao;

public class AnotacaoView extends JPanel {

    // IDENTIDADE VISUAL

	// IDENTIDADE VISUAL

	private static final Color BG = new Color(13,17,23);
	private static final Color CARD = new Color(15,20,28);
	private static final Color BORDER = new Color(40,51,68);
	private static final Color BLUE = new Color(0,136,255);
	private static final Color YELLOW = new Color(255,230,0);
	private static final Color TEXT = new Color(240,244,250);
	private static final Color MUTED = new Color(160,175,200);
	private static final Color SELECTED = new Color(12,38,75);
	private static final Color RED = new Color(248,113,113);

    private final AnotacaoController controller;

    private final ArrayList<Anotacao> notas = new ArrayList<>();

    private final JPanel pagina =
        transparente(new BorderLayout(0,18));

    private final JPanel filtros =
        transparente(new FlowLayout(FlowLayout.LEFT,6,0));

    private final JPanel grade =
        transparente(new GridLayout(0,2,14,14));

    // PESQUISA COM PLACEHOLDER

    private final JTextField busca = new JTextField() {

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if(getText().isEmpty()) {

                g.setColor(MUTED);
                g.setFont(getFont());

                g.drawString(
                    "Pesquisar anotações...",
                    getInsets().left,
                    (getHeight()
                    + g.getFontMetrics().getAscent()
                    - g.getFontMetrics().getDescent()) / 2
                );
            }
        }
    };

    private final JLabel contador =
        label("",13,MUTED,false);

    private String categoriaAtual = null;

    private boolean favoritas = false;
    private boolean modoLista = false;

    private final JButton gridBtn =
        botao("","grid",false,() -> mudarModo(false));

    private final JButton listBtn =
        botao("","list",false,() -> mudarModo(true));

    private final JScrollPane scroll;

    // CONSTRUTOR

    public AnotacaoView(AnotacaoController controller) {

        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(BG);

        // BARRA SUPERIOR

        JPanel barra = new JPanel(new BorderLayout(14,0));

        barra.setBackground(CARD);

        barra.setBorder(
            BorderFactory.createEmptyBorder(12,24,12,24));

        JPanel marca = transparente(
            new FlowLayout(FlowLayout.LEFT,8,0));

        marca.add(new JLabel(
            new Icone("key",BLUE,32)));

        JLabel logo = new JLabel(
            "<html>Key"
            + "<font color='#0088FF'>Passo</font>"
            + "<font color='#FFE600'>*</font></html>"
        );

        logo.setFont(new Font(
            "Segoe UI",Font.BOLD,22));

        logo.setForeground(TEXT);

        marca.add(logo);

        marca.add(label(
            "  |  Anotações",13,MUTED,false));

        barra.add(marca,BorderLayout.WEST);

        barra.add(
            botao("Voltar","back",false,this::voltar),
            BorderLayout.EAST
        );

        add(barra,BorderLayout.NORTH);

        // CABEÇALHO

        JPanel topo = transparente(
            new BorderLayout(0,14));

        JPanel linha = transparente(new BorderLayout());

        linha.add(label(
            "Minhas notas",28,TEXT,true));

        JPanel direita = transparente(
            new FlowLayout(FlowLayout.RIGHT,0,0));

        direita.add(botao(
            "Nova nota","plus",true,() -> abrir(null)));

        linha.add(direita,BorderLayout.EAST);

        topo.add(linha,BorderLayout.NORTH);

        // CAMPO DE PESQUISA

        JPanel pesquisa = superficie(
            new BorderLayout(8,0),
            CARD,BORDER,14,8);

        pesquisa.add(
            new JLabel(new Icone("search",MUTED,19)),
            BorderLayout.WEST
        );

        campo(busca);

        busca.setBorder(
            BorderFactory.createEmptyBorder(4,4,4,4));

        busca.setOpaque(false);

        busca.setPreferredSize(new Dimension(100,30));

        pesquisa.add(busca);

        pesquisa.add(
            label("Ctrl K",12,MUTED,false),
            BorderLayout.EAST
        );

        topo.add(pesquisa,BorderLayout.CENTER);

        // FILTROS DE CATEGORIAS

        JScrollPane faixa = new JScrollPane(
            filtros,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        faixa.setBorder(null);
        faixa.setOpaque(false);
        faixa.getViewport().setOpaque(false);

        topo.add(faixa,BorderLayout.SOUTH);

        pagina.add(topo,BorderLayout.NORTH);

        // ÁREA DE ANOTAÇÕES

        JPanel corpo = transparente(
            new BorderLayout(0,12));

        JPanel info = transparente(new BorderLayout());

        info.add(contador);

        JPanel modos = transparente(
            new FlowLayout(FlowLayout.RIGHT,5,0));

        gridBtn.setToolTipText("Visualizar em cartões");

        listBtn.setToolTipText("Visualizar em lista");

        modos.add(botao(
        	    "Atualizar", null, false, this::recarregar
        	));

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
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar()
            .setUnitIncrement(20);

        add(scroll);

        scroll.getViewport().addComponentListener(
            new ComponentAdapter() {

                public void componentResized(
                    ComponentEvent e) {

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

        atalho("control K","buscar",
            () -> busca.requestFocusInWindow());

        atalho("control N","nova",
            () -> abrir(null));

        recarregar();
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

    // CATEGORIAS

    private static String categoria(Anotacao a) {

        String c = a.getCategoria();

        return c == null || c.isBlank()
            ? "Outros" : c;
    }

    // CARREGAR ANOTAÇÕES

    private void recarregar() {

    	try {

    	    ArrayList<Anotacao> dados = controller.listar();

    	    notas.clear();
    	    notas.addAll(dados);

    	} catch (IllegalStateException e) {

    	    contador.setText("Não foi possível atualizar as anotações.");

    	    mostrarErro(this, e);

    	    return;
    	}

        notas.sort(
            Comparator.comparing(Anotacao::isFavorito)
                .reversed()
                .thenComparing(
                    Comparator.comparingInt(Anotacao::getId)
                        .reversed()
                )
        );

        if(categoriaAtual != null
            && notas.stream().noneMatch(
                a -> categoria(a).equals(categoriaAtual))) {

            categoriaAtual = null;
        }

        montarFiltros();

        atualizar();
    }

    // FILTROS ARREDONDADOS

    private void montarFiltros() {

        filtros.removeAll();

        filtros.add(chip(
            "Todas",null,
            categoriaAtual == null && !favoritas,
            () -> selecionar(null,false)
        ));

        filtros.add(chip(
            "Favoritas","star",favoritas,
            () -> selecionar(null,true)
        ));

        TreeSet<String> cats = new TreeSet<>();

        for(Anotacao a : notas) {

            cats.add(categoria(a));
        }

        for(String c : cats) {

            filtros.add(chip(
                c,null,c.equals(categoriaAtual),
                () -> selecionar(c,false)
            ));
        }

        filtros.revalidate();
        filtros.repaint();
    }

    private void selecionar(String c,boolean f) {

        categoriaAtual = c;

        favoritas = f;

        montarFiltros();

        atualizar();
    }

    // ALTERNAR LISTA E CARTÕES

    private void mudarModo(boolean lista) {

        modoLista = lista;

        atualizar();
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
            : Math.max(1,Math.min(3,largura/310));

        grade.setLayout(
            new GridLayout(0,colunas,14,14));

        String q = busca.getText().trim()
            .toLowerCase(Locale.ROOT);

        int n = 0;

        for(Anotacao a : notas) {

            if(favoritas && !a.isFavorito())
                continue;

            if(categoriaAtual != null
                && !categoriaAtual.equals(categoria(a)))
                continue;

            String conteudo =
                (a.getTitulo()+" "+a.getTexto())
                    .toLowerCase(Locale.ROOT);

            if(!conteudo.contains(q))
                continue;

            grade.add(cartao(a));

            n++;
        }

        contador.setText(
            n + (n == 1 ? " anotação" : " anotações"));

        // ESTADO VAZIO

        if(n == 0 && (
            favoritas
            || categoriaAtual != null
            || !q.isEmpty())) {

            JPanel vazio = superficie(
                new BorderLayout(),
                CARD,BORDER,16,20
            );

            vazio.add(label(
                "Nenhuma anotação encontrada.",
                14,MUTED,false
            ));

            grade.add(vazio);

        } else if(!favoritas
            && categoriaAtual == null
            && q.isEmpty()
            && !modoLista) {

            grade.add(novoCartao());
        }

        // COMPLETAR ESPAÇOS DA GRADE

        while(grade.getComponentCount()%colunas != 0) {

            grade.add(
                transparente(new BorderLayout()));
        }

        gridBtn.putClientProperty("ativo",!modoLista);

        listBtn.putClientProperty("ativo",modoLista);

        gridBtn.repaint();
        listBtn.repaint();

        grade.revalidate();
        grade.repaint();
    }

    // CARTÃO DE ANOTAÇÃO

    private JPanel cartao(Anotacao a) {

        JPanel p = superficie(
            new BorderLayout(0,8),
            CARD,BORDER,18,16
        );

        p.setPreferredSize(
            new Dimension(290,modoLista ? 118 : 190));

        // CABEÇALHO DO CARTÃO

        JPanel top = transparente(new BorderLayout());

        top.add(label(
            resumo(categoria(a),24)
                .toUpperCase(Locale.ROOT),
            11,MUTED,true
        ));

        JPanel acoes = transparente(
            new FlowLayout(FlowLayout.RIGHT,3,0));

        // FAVORITOS

        JButton star = botao(
            "",
            a.isFavorito() ? "starFill" : "star",
            false,
            () -> {

            	try {

            	    Anotacao atualizada = new Anotacao(
            	        a.getId(),
            	        a.getTitulo(),
            	        a.getTexto(),
            	        a.getDataCriacao(),
            	        a.getCategoria(),
            	        !a.isFavorito()
            	    );

            	    controller.atualizar(atualizada);

            	    recarregar();

            	} catch (IllegalStateException e) {

            	    mostrarErro(this, e);
            	}
            }
        );

        star.setToolTipText(
            a.isFavorito() ? "Desfavoritar" : "Favoritar");

        acoes.add(star);

        // MENU DE TRÊS PONTOS

        JButton mais = botao(
            "","more",false,() -> {});

        mais.setToolTipText("Mais opções");

        JPopupMenu menu = new JPopupMenu();

        menu.setBackground(CARD);

        JMenuItem editar = new JMenuItem("Editar");

        JMenuItem excluir = new JMenuItem("Excluir");

        for(JMenuItem item :
            new JMenuItem[]{editar,excluir}) {

            item.setBackground(CARD);
            item.setForeground(TEXT);

            menu.add(item);
        }

        excluir.setForeground(RED);

        editar.addActionListener(e -> abrir(a));

        excluir.addActionListener(e -> excluir(a));

        mais.addActionListener(e ->
            menu.show(mais,0,mais.getHeight()));

        acoes.add(mais);

        top.add(acoes,BorderLayout.EAST);

        p.add(top,BorderLayout.NORTH);

        // TÍTULO E CONTEÚDO

        JPanel centro = transparente(
            new BorderLayout(0,6));

        JLabel titulo = label(
            resumo(a.getTitulo(),modoLista ? 85 : 35),
            18,TEXT,true
        );

        titulo.setToolTipText(a.getTitulo());

        centro.add(titulo,BorderLayout.NORTH);

        JTextArea previa = new JTextArea(
            resumo(a.getTexto(),modoLista ? 160 : 220)
        );

        previa.setFont(new Font(
            "Segoe UI",Font.PLAIN,14));

        previa.setForeground(MUTED);

        previa.setEditable(false);
        previa.setFocusable(false);
        previa.setOpaque(false);

        previa.setLineWrap(true);
        previa.setWrapStyleWord(true);

        centro.add(previa);

        p.add(centro);

        // RODAPÉ

        if(!modoLista) {

            JPanel rodape = transparente(
                new BorderLayout());

            rodape.add(label(
                "Anotação",12,MUTED,false));

            JButton edit = botao(
                "","edit",false,() -> abrir(a));

            edit.setToolTipText("Editar anotação");

            rodape.add(edit,BorderLayout.EAST);

            p.add(rodape,BorderLayout.SOUTH);
        }

        // CARTÃO CLICÁVEL

        MouseAdapter clique = new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                abrir(a);
            }
        };

        for(Component c : new Component[]{
            p,top,centro,titulo,previa
        }) {

            c.setCursor(Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR));

            c.addMouseListener(clique);
        }

        return p;
    }

    // CARTÃO PARA CRIAR ANOTAÇÃO

    private JPanel novoCartao() {

        JPanel p = superficie(
            new GridBagLayout(),
            BG,BORDER,18,16
        );

        p.setPreferredSize(new Dimension(290,190));

        JPanel centro = transparente(
            new GridLayout(2,1,0,8));

        JButton b = botao(
            "","plus",false,() -> abrir(null));

        b.setToolTipText("Nova anotação");

        centro.add(b);

        JLabel l = label(
            "Crie sua próxima ideia",
            14,MUTED,false
        );

        l.setHorizontalAlignment(
            SwingConstants.CENTER);

        centro.add(l);

        p.add(centro);

        MouseAdapter m = new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                abrir(null);
            }
        };

        p.addMouseListener(m);

        l.addMouseListener(m);

        p.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR));

        return p;
    }

    // EDITOR CENTRALIZADO

    private void abrir(Anotacao a) {

        JDialog d = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            a == null
                ? "Nova anotação" : "Editar anotação",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        d.setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE);

        JPanel p = new JPanel(
            new BorderLayout(0,16));

        p.setBackground(CARD);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                22,24,22,24
            )
        );

        // VALORES ORIGINAIS

        String t0 = a == null
            ? "" : a.getTitulo();

        String c0 = a == null
            ? "Outros" : categoria(a);

        String x0 = a == null || a.getTexto() == null
            ? "" : a.getTexto();

        boolean f0 = a != null && a.isFavorito();

        // CAMPOS

        JTextField t = new JTextField(t0);

        JTextField c = new JTextField(c0);

        JTextArea x = new JTextArea(x0,12,38);

        campo(t);
        campo(c);
        campo(x);

        t.setFont(new Font(
            "Segoe UI",Font.BOLD,20));

        x.setLineWrap(true);
        x.setWrapStyleWord(true);

        JPanel campos = transparente(
            new GridLayout(0,1,0,5));

        campos.add(label(
            "Título",13,MUTED,true));

        campos.add(t);

        campos.add(label(
            "Categoria",13,MUTED,true));

        campos.add(c);

        JPanel centro = transparente(
            new BorderLayout(0,8));

        centro.add(campos,BorderLayout.NORTH);

        JScrollPane sc = new JScrollPane(x);

        sc.setBorder(null);

        centro.add(sc);

        p.add(label(
            a == null
                ? "Nova anotação" : "Editar anotação",
            23,TEXT,true
        ),BorderLayout.NORTH);

        p.add(centro);

        // FAVORITA

        JCheckBox fav = new JCheckBox("Favorita",f0);

        fav.setOpaque(false);

        fav.setForeground(TEXT);

        // PROTEGER ALTERAÇÕES

        Runnable cancelar = () -> {

            boolean mudou =
                !t0.equals(t.getText())
                || !c0.equals(c.getText())
                || !x0.equals(x.getText())
                || f0 != fav.isSelected();

            if(!mudou || JOptionPane.showConfirmDialog(
                d,
                "Descartar alterações?",
                "Atenção",
                JOptionPane.YES_NO_OPTION
            ) == JOptionPane.YES_OPTION) {

                d.dispose();
            }
        };

        JPanel rodape = transparente(
            new BorderLayout());

        rodape.add(fav,BorderLayout.WEST);

        JPanel acoes = transparente(
            new FlowLayout(FlowLayout.RIGHT,8,0));

        acoes.add(botao(
            "Cancelar",null,false,cancelar));

        // SALVAR ANOTAÇÃO

        JButton salvar = botao(
            "Salvar",null,true,() -> {

                String nome = t.getText().trim();

                String cat = c.getText().trim();

                if(nome.isEmpty()
                    || nome.length()>100
                    || cat.length()>50) {

                    JOptionPane.showMessageDialog(
                        d,
                        "Título: 1 a 100 caracteres. "
                        + "Categoria: até 50."
                    );

                    return;
                }

                if(cat.isEmpty()) {

                    cat = "Outros";
                }

                Anotacao nova = new Anotacao(
                    a == null ? 0 : a.getId(),
                    nome,
                    x.getText(),
                    a == null
                        ? LocalDateTime.now()
                        : a.getDataCriacao(),
                    cat,
                    fav.isSelected()
                );

                try {

                    if (a == null) {

                        controller.inserir(nova);

                    } else {

                        controller.atualizar(nova);
                    }

                } catch (IllegalStateException e) {

                    mostrarErro(d, e);

                    return;
                }

                d.dispose();

                busca.setText("");

                categoriaAtual = null;

                favoritas = false;

                recarregar();
            }
        );

        acoes.add(salvar);

        rodape.add(acoes,BorderLayout.EAST);

        p.add(rodape,BorderLayout.SOUTH);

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

        d.setLocationRelativeTo(this);

        d.setVisible(true);
    }

    // EXCLUIR

    private void excluir(Anotacao a) {

        int resposta = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente excluir esta anotação?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            controller.excluir(a.getId());

            recarregar();

        } catch (IllegalStateException e) {

            mostrarErro(this, e);
        }
    }

    // VOLTAR

    private void voltar() {

        Window w = SwingUtilities.getWindowAncestor(this);

        if(w != null) {

            w.dispatchEvent(new WindowEvent(
                w,WindowEvent.WINDOW_CLOSING));
        }
    }

    // ATALHOS

    private void atalho(
        String tecla,String nome,Runnable r) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(tecla),nome);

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
        String s,int size,Color cor,boolean bold) {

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
        javax.swing.text.JTextComponent c) {

        c.setFont(new Font(
            "Segoe UI",Font.PLAIN,14));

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
        int margem) {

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
        String t,String ic,boolean ativo,Runnable r) {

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
        Runnable r) {

        JButton b = new JButton(t) {

            protected void paintComponent(Graphics g) {

                Graphics2D q = (Graphics2D)g.create();

                suavizar(q);

                boolean ativo = Boolean.TRUE.equals(
                    getClientProperty("ativo"));

                boolean chip = Boolean.TRUE.equals(
                    getClientProperty("chip"));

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
            "Segoe UI",Font.BOLD,13));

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

        b.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR));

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
            Rectangle r,int o,int d) {

            return 20;
        }

        public int getScrollableBlockIncrement(
            Rectangle r,int o,int d) {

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
            Component c,Graphics g,int x,int y) {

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
    
    private void mostrarErro(Component componente, IllegalStateException e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
            componente,
            e.getMessage(),
            "Erro na operação",
            JOptionPane.ERROR_MESSAGE
        );
    }
}