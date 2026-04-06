1. Siga o "Fluxo de Execução" (O Caminho da Água)
Não leia o código de cima para baixo como um livro. O computador não faz isso. Ele segue um caminho:

O Início (main): Tudo começa no public static void main. É lá que a janela é criada.

A Preparação (Construtor): O bloco public Jogo() é onde o computador "arruma a casa" (carrega as imagens e liga o cronômetro/Timer).

O Coração (Timer): Em jogos, o Timer é o que mantém tudo vivo. Ele roda 60 vezes por segundo, calculando: "Onde o boneco está agora? Ele bateu no chão? Qual a próxima imagem?".

O Desenho (paintComponent): É o artista. Ele só olha os números (x, y, frameAtual) e pinta na tela o que o Timer decidiu.

2. Entenda a Anatomia do Comando
Pegando aquele comando que você perguntou:
g2.drawImage(img, dx1, dy1, dx2, dy2, sx1, sy1, sx2, sy2, observer);

Para ler isso sem se confundir, mentalize esta tradução:

"Pincel (g2), desenhe esta imagem (img) neste lugar da tela (dx1 até dy2) copiando este pedaço do arquivo original (sx1 até sy2)."

3. A Regra do "Se... Então..." (Booleanos)
Códigos de jogos são cheios de "sensores". Sempre que ver um if, leia como um sensor:

if (noChao) → "O sensor de toque nos pés está ativado?"

if (olhandoDireita) → "A bússola do personagem aponta para o Leste?"

if (velocidadeX != 0) → "O motor de movimento está ligado?"

4. Use Comentários como "Post-its"
Uma técnica ótima é você mesmo escrever o que entendeu ao lado da linha, usando //.

Antes: int x = 100;

Depois: int x = 100; // Aqui é a distância da parede esquerda. Se aumentar, ele vai pra direita.