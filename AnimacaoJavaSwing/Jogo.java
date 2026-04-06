import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Jogo extends JPanel implements KeyListener {

    int x = 100;
    int y = 100;
    int velocidadeY = 0;
    int velocidadeX = 0;
    int gravidade = 1;
    int chaoY = 400; 
    boolean noChao = false;
    boolean esquerda = false;
    boolean direita = false;
    boolean olhandoDireita = true;

    // IMAGENS
    BufferedImage imgEstatico;
    BufferedImage imgAndando2, imgAndando3, imgAndando4;
    BufferedImage imgGrama;
    BufferedImage imgParado2;
    int frameParado = 1;
    int tempoParado = 0;

    int frameAtual = 1; // 1 = Estático, 2 = Andando2, 3 = Andando3, 4 = Andando4
    int tempoAnimacao = 0;
    int velocidadeAnimacao = 10;

    public Jogo() {
        try {
            imgGrama = ImageIO.read(new File("grama.png"));
            imgParado2 = ImageIO.read(new File("parado2.png"));
            imgEstatico = ImageIO.read(new File("imgEstatica.png"));
            imgAndando2 = ImageIO.read(new File("andando2.png"));
            imgAndando3 = ImageIO.read(new File("andando3.png"));
            imgAndando4 = ImageIO.read(new File("andando4.png"));
            System.out.println("Imagens carregadas com sucesso!");
        } catch (IOException e) {
            System.out.println("ERRO: Verifique os nomes dos arquivos!");
            e.printStackTrace();
        }

        addKeyListener(this);
        setFocusable(true);

        Timer timer = new Timer(16, e -> {
            velocidadeY += gravidade;
            y += velocidadeY;
            x += velocidadeX;

            // Animação
            if (velocidadeX != 0) {
                tempoAnimacao++;
                if (tempoAnimacao >= velocidadeAnimacao) {
                    tempoAnimacao = 0;
                    frameAtual++; // Avança para o próximo frame
                    if (frameAtual > 4)
                        frameAtual = 1;
                }
            } else {
                tempoParado++;
                if (tempoParado >= 25) { // A cada 30 frames parado,
                    tempoParado = 0;

                    if (frameParado == 1)
                        frameParado = 2;
                    else
                        frameParado = 1;
                }
                frameAtual = 1;
            }

            // Colisão com o chão
            if (y + 128 > chaoY) {
                y = chaoY - 128; // Ajuste para que o personagem "pise" no chão
                velocidadeY = 0;
                noChao = true;
            }

            // Limites
            if (x < 0)
                x = 0;
            if (x > 700)
                x = 700;

            // Movimento
            if (direita)
                velocidadeX = 8;
            else if (esquerda)
                velocidadeX = -8;
            else
                velocidadeX = 0;

            repaint();
        });
        timer.start();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int tecla = e.getKeyCode();
        if (tecla == KeyEvent.VK_UP && noChao) {
            velocidadeY = -20;
            noChao = false;
        }
        if (tecla == KeyEvent.VK_RIGHT) {
            direita = true;
            olhandoDireita = true;
        }
        if (tecla == KeyEvent.VK_LEFT) {
            esquerda = true;
            olhandoDireita = false;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int tecla = e.getKeyCode();
        if (tecla == KeyEvent.VK_RIGHT)
            direita = false;
        if (tecla == KeyEvent.VK_LEFT)
            esquerda = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // DESENHA O CÉU
        g.setColor(new Color(135, 206, 235));
        g.fillRect(0, 0, 800, 600);

        if (imgGrama != null) {

            int alturaGrama = 200;
            int larguraBloco = 200;

            g.setColor(new Color(101, 67, 33));
            g.fillRect(0, chaoY + 10, 800, 200);

            for (int i = 0; i < 800; i += larguraBloco) {
                g.drawImage(imgGrama, i, chaoY, larguraBloco, alturaGrama, null);

            }
        } else {
            System.out.println("Imagem de grama não carregada, usando fallback.");
            g.setColor(new Color(34, 139, 34));
            g.fillRect(0, chaoY, 800, 200);
        }

        // LÓGICA DA NUVEM
        g.setColor(Color.LIGHT_GRAY);
        g.fillOval(150, 50, 100, 60);
        g.fillOval(200, 30, 120, 80);

        // --- LÓGICA DA SOMBRA ---
        int distanciaDoChao = chaoY - (y + 85);
        int larguraDinamica = 70 - (distanciaDoChao / 5); // Quanto mais longe do chão, menor a sombra
        if (larguraDinamica < 30)
            larguraDinamica = 30;

        int opacidade = 70 - (distanciaDoChao / 5);
        if (opacidade < 10)
            opacidade = 10;

        int ajusteFrame = 0;
        if (velocidadeX != 0) {
            // Ajustes baseados na sua observação visual
            if (frameAtual == 3)
                ajusteFrame = -8;
            else if (frameAtual == 4)
                ajusteFrame = 8;
        }

        // Se estiver olhando para a esquerda, invertemos o ajuste
        int ajusteFinal = olhandoDireita ? ajusteFrame : -ajusteFrame;

        g.setColor(new Color(0, 0, 0, opacidade));
        // CORREÇÃO: Somamos o ajusteFrame e usamos chaoY - 5 para ficar "no topo" do
        // chão
        int posX = (x + 50 + ajusteFinal) - (larguraDinamica / 2);
        g.fillOval(posX, chaoY + 0, larguraDinamica, 12);

        // 2. ESCOLHA DA IMAGEM

        // Lógica para escolher a imagem correta com base no frameAtual
        BufferedImage imgParaDesenhar = null;

        if (velocidadeX != 0) {
            if (frameAtual == 1)
                imgParaDesenhar = imgEstatico;
            else if (frameAtual == 2)
                imgParaDesenhar = imgAndando2;
            else if (frameAtual == 3)
                imgParaDesenhar = imgAndando3;
            else if (frameAtual == 4)
                imgParaDesenhar = imgAndando4;

        } else {
            // Usar imagem parada
            if (frameParado == 1)
                imgParaDesenhar = imgEstatico;
            else
                imgParaDesenhar = imgParado2;

        }

        // 3. DESENHO DO PERSONAGEM

        // Correção: Usamos o método drawImage com os parâmetros corretos para manter a
        // proporção
        if (imgParaDesenhar != null) {
            int larguraDestino = 100;
            int alturaDestino = 150; // Boneco alto conforme sua definição
            int larguraOrigem = imgParaDesenhar.getWidth();
            int alturaOrigem = imgParaDesenhar.getHeight();

            if (olhandoDireita) {
                g2.drawImage(imgParaDesenhar, x, y, x + larguraDestino, y + alturaDestino, 0, 0, larguraOrigem,
                        alturaOrigem, this);
            } else {

                g2.drawImage(imgParaDesenhar, x + larguraDestino, y, x, y + alturaDestino, 0, 0, larguraOrigem,
                        alturaOrigem, this);
            }
        } else {
            g.setColor(Color.RED);
            g.fillRect(x, y, 100, 200);
        }
    }

    public static void main(String[] args) {
        JFrame janela = new JFrame("Meu primeiro jogo");
        janela.add(new Jogo());
        janela.setSize(800, 600);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setResizable(false);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}