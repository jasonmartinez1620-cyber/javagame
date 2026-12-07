
// Imports the libraries needed for graphics, controls, and storing data.
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

// JPanel allows us to draw the game, while ActionListener handles game updates.
public class flappybirdgame extends JPanel implements ActionListener {

    // Sets the size of the game window and where the ground begins.
    final int WIDTH = 400;
    final int HEIGHT = 600;
    final int GROUND = 550;

    // Controls the bird's starting position and size.
    int birdX = 80;
    double birdY = 250;
    int birdSize = 30;

    // Creates the bird's physics, including falling and jumping.
    double velocity = 0;
    double gravity = 0.42;
    double jumpStrength = -7.5;

    // Controls the size, opening, and movement speed of the pipes.
    int pipeWidth = 65;
    int pipeGap = 155;
    int pipeSpeed = 3;

    // Keeps track of the current score and highest score.
    int score = 0;
    int highScore = 0;

    // Boolean variables determine whether the game is running or over.
    boolean started = false;
    boolean gameOver = false;

    // Random generates different pipe heights.
    Random random = new Random();

    // ArrayList stores all the pipes currently in the game.
    ArrayList<Pipe> pipes = new ArrayList<>();

    // Timer repeatedly updates the game to create movement.
    Timer timer;

    // PIPE CLASS
    // Creates individual pipe objects with their own position and height.
    class Pipe {
        int x;
        int topHeight;
        boolean passed = false;

        // Each new pipe receives a random height to make the game unpredictable.
        Pipe(int x) {
            this.x = x;
            topHeight = 80 + random.nextInt(220);
        }
    }

    // CONSTRUCTOR
    // Sets up the game window, player controls, and game timer.
    public flappybirdgame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);

        // Connects the spacebar to the bird's jump action.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke("SPACE"), "jump"
        );

        getActionMap().put("jump", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                jump();
            }
        });

        // Allows the player to restart the game by pressing R.
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke("R"), "restart"
        );

        getActionMap().put("restart", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                reset();
            }
        });

        // Gives the player another way to jump using the mouse.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                jump();
            }
        });

        // Prepares the game before the player starts.
        reset();

        // Updates the game every 16 milliseconds, around 60 times per second.
        timer = new Timer(16, this);
        timer.start();
    }

    // RESET METHOD
    // Returns the game to its starting state without removing the high score.
    public void reset() {
        birdY = 250;
        velocity = 0;
        score = 0;
        started = false;
        gameOver = false;

        // Removes the old pipes from the previous game.
        pipes.clear();

        // Creates three new pipes spaced apart from each other.
        pipes.add(new Pipe(450));
        pipes.add(new Pipe(680));
        pipes.add(new Pipe(910));

        // Refreshes the graphics to display the reset game.
        repaint();
    }

    // JUMP METHOD
    // Gives the bird upward movement whenever the player jumps.
    public void jump() {
        if (!gameOver) {
            started = true;
            velocity = jumpStrength;
        }
    }

    // GAME UPDATE METHOD
    // Handles the movement, collisions, scoring, and overall game logic.
    @Override
    public void actionPerformed(ActionEvent e) {

        // Only updates gameplay if the game has started and is not over.
        if (started && !gameOver) {

            // Gravity increases the falling speed and changes the bird's position.
            velocity += gravity;
            birdY += velocity;

            // Creates an invisible hitbox around the bird to detect collisions.
            Rectangle bird = new Rectangle(
                birdX, (int) birdY, birdSize, birdSize
            );

            // Loops through every pipe and moves it toward the player.
            for (Pipe pipe : pipes) {

                pipe.x -= pipeSpeed;

                // Creates the collision hitbox for the upper pipe.
                Rectangle topPipe = new Rectangle(
                    pipe.x, 0, pipeWidth, pipe.topHeight
                );

                // Creates the bottom pipe while leaving an opening for the bird.
                Rectangle bottomPipe = new Rectangle(
                    pipe.x,
                    pipe.topHeight + pipeGap,
                    pipeWidth,
                    GROUND - pipe.topHeight - pipeGap
                );

                // Ends the game if the bird touches either pipe.
                if (bird.intersects(topPipe) ||
                    bird.intersects(bottomPipe)) {
                    gameOver = true;
                }

                // Awards one point when the bird successfully passes a pipe.
                if (!gameOver && !pipe.passed &&
                    pipe.x + pipeWidth < birdX) {

                    score++;

                    // Prevents the same pipe from giving multiple points.
                    pipe.passed = true;

                    // Updates the high score if the current score is greater.
                    highScore = Math.max(highScore, score);
                }
            }

            // Removes pipes that have moved completely off the screen.
            if (pipes.get(0).x + pipeWidth < 0) {

                pipes.remove(0);

                int lastX = pipes.get(pipes.size() - 1).x;

                // Adds another pipe so the game can continue endlessly.
                pipes.add(new Pipe(lastX + 230));
            }

            // Ends the game if the bird touches the ground or goes above the screen.
            if (birdY + birdSize >= GROUND || birdY < 0) {
                gameOver = true;
            }
        }

        // Redraws the game after every update to show movement.
        repaint();
    }

    // GRAPHICS METHOD
    // Draws everything the player sees using Java's Graphics2D library.
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // Smooths the edges of shapes and text for better graphics.
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // SKY BACKGROUND
        // Fills the entire window with a light blue color.
        g2.setColor(new Color(113, 197, 207));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        // CLOUDS
        // Uses overlapping white circles to create background clouds.
        g2.setColor(Color.WHITE);

        g2.fillOval(20, 70, 100, 35);
        g2.fillOval(45, 45, 50, 60);

        g2.fillOval(230, 130, 110, 35);
        g2.fillOval(260, 105, 50, 60);

        // PIPE GRAPHICS
        // Draws each pipe based on its current position and random height.
        for (Pipe pipe : pipes) {

            g2.setColor(new Color(85, 180, 45));

            g2.fillRect(
                pipe.x, 0, pipeWidth, pipe.topHeight
            );

            g2.fillRect(
                pipe.x,
                pipe.topHeight + pipeGap,
                pipeWidth,
                GROUND - pipe.topHeight - pipeGap
            );

            // Adds darker outlines to make the pipes stand out.
            g2.setColor(new Color(35, 100, 20));

            g2.drawRect(
                pipe.x, 0, pipeWidth, pipe.topHeight
            );

            g2.drawRect(
                pipe.x,
                pipe.topHeight + pipeGap,
                pipeWidth,
                GROUND - pipe.topHeight - pipeGap
            );

            // Adds lighter green pipe caps for extra visual detail.
            g2.setColor(new Color(110, 210, 55));

            g2.fillRect(
                pipe.x,
                pipe.topHeight - 20,
                pipeWidth, 20
            );

            g2.fillRect(
                pipe.x,
                pipe.topHeight + pipeGap,
                pipeWidth, 20
            );
        }

        // GROUND
        // Uses two rectangles to create the dirt and grass at the bottom.
        g2.setColor(new Color(222, 204, 133));
        g2.fillRect(0, GROUND, WIDTH, HEIGHT - GROUND);

        g2.setColor(new Color(100, 190, 50));
        g2.fillRect(0, GROUND, WIDTH, 12);

        // BIRD DESIGN
        // Combines different colored shapes to create the bird without image files.

        // Draws the yellow body at the bird's current position.
        g2.setColor(Color.YELLOW);
        g2.fillOval(birdX, (int) birdY, birdSize, birdSize);

        // Adds the orange wing to the side of the bird.
        g2.setColor(Color.ORANGE);
        g2.fillOval(birdX + 2, (int) birdY + 14, 16, 10);

        // Creates the white eye and black pupil.
        g2.setColor(Color.WHITE);
        g2.fillOval(birdX + 17, (int) birdY + 4, 11, 12);

        g2.setColor(Color.BLACK);
        g2.fillOval(birdX + 23, (int) birdY + 7, 5, 6);

        // Adds the orange beak to complete the bird's appearance.
        g2.setColor(Color.ORANGE);
        g2.fillOval(birdX + 23, (int) birdY + 16, 10, 7);

        // SCORE DISPLAY
        // Displays the player's current score at the top of the screen.
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 40));

        drawCentered(g2, String.valueOf(score), 60);

        // Displays the highest score achieved during the current session.
        g2.setFont(new Font("Arial", Font.BOLD, 16));

        drawCentered(g2, "Best: " + highScore, 85);

        // START SCREEN
        // Shows the game title and instructions before the player starts.
        if (!started) {

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 32));

            drawCentered(g2, "FLAPPY BIRD", 180);

            g2.setFont(new Font("Arial", Font.PLAIN, 18));

            drawCentered(g2, "Press SPACE to start", 220);
        }

        // GAME OVER SCREEN
        // Displays a results screen whenever the player loses.
        if (gameOver) {

            // Creates a partially transparent black background.
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(35, 180, 330, 200);

            // Displays the game over title.
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 35));

            drawCentered(g2, "GAME OVER", 230);

            // Shows the final score and the player's best score.
            g2.setFont(new Font("Arial", Font.BOLD, 20));

            drawCentered(g2, "Score: " + score, 275);
            drawCentered(g2, "Best: " + highScore, 305);

            // Tells the player how to restart the game.
            g2.setFont(new Font("Arial", Font.PLAIN, 18));

            drawCentered(g2, "Press R to restart", 350);
        }
    }

    // TEXT CENTERING METHOD
    // Calculates where text should be placed to appear in the center.
    public void drawCentered(Graphics2D g, String text, int y) {

        FontMetrics metrics = g.getFontMetrics();

        int x = (WIDTH - metrics.stringWidth(text)) / 2;

        g.drawString(text, x, y);
    }

    // MAIN METHOD
    // The starting point of the program that creates and launches the game.
    public static void main(String[] args) {

        // Runs the graphical interface on Swing's event dispatch thread.
        SwingUtilities.invokeLater(() -> {

            // Creates the actual game window.
            JFrame frame = new JFrame("Flappy Bird");

            // Creates an instance of our Flappy Bird game.
            flappybirdgame game = new flappybirdgame();

            // Adds the game panel and adjusts the window to fit it.
            frame.add(game);
            frame.pack();

            // Closes the program when the player exits the window.
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Prevents resizing so the game dimensions remain consistent.
            frame.setResizable(false);

            // Centers the window on the player's screen.
            frame.setLocationRelativeTo(null);

            // Makes the game window visible.
            frame.setVisible(true);
        });
    }
}