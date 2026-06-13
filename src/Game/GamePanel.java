package Game;

import javax.swing.JPanel;
import javax.swing.ImageIcon;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class GamePanel extends JPanel implements KeyListener {

    private static final long serialVersionUID = 1L;

    int x = 100;
    int y = 100;

    int playerWidth = 64 ;
    int playerHeight = 64;
    int maxHealth = 3;
    int health = maxHealth;
    int hitboxOffsetX = 20;
    int hitboxOffsetY = 10;
    int hitboxWidth = 24;
    int hitboxHeight = 54;
    
    boolean invincible = false;
    int invincibleTimer = 0;
    int invincibleDuration = 60;
    
    int cameraX = 0;
    int cameraY = 0;

    int levelWidth = 5000;
    int levelHeight = 720;

    int cameraFollowPoint = 400;
    int leftCameraMargin = 300;
    int rightCameraMargin = 500;
    
    int speed = 3;
    int speedShift = 5;

    double velY = 0;
    double gravity = 0.5;

    boolean onGround = false;
    boolean leftPressed = false;
    boolean rightPressed = false;
    boolean downPressed = false;
    boolean shiftPressed = false;
    boolean gameWon = false;
    boolean walkingSoundPlaying = false;
    boolean facingRight = true;
    

    Image playerSprite;
    Image jumpSprite;
    
    Image[] walkFrames = new Image[25];
    int walkFrameIndex = 0;
    int animationCounter = 0;
    int animationSpeed = 2;
    
    Image[] runFrames = new Image[22];
    int runFrameIndex = 0;
    int runAnimationCounter = 0;
    int runAnimationSpeed = 2;

    Clip walkClip;

    String jumpSound = "/Game/jump.wav";
    String walkSound = "/Game/walk.wav";

    ArrayList<Platform> platforms = new ArrayList<>();
    ArrayList<DamagePlatform> damagePlatforms = new ArrayList<>();
    ArrayList<Goal> goals = new ArrayList<>();
    
    

    public GamePanel() {
        setFocusable(true);
        addKeyListener(this);

        platforms.add(new Platform(0, 600, levelWidth, 50));
        platforms.add(new Platform(200, 500, 150, 20));
        platforms.add(new Platform(400, 420, 150, 20));
        platforms.add(new Platform(600, 350, 150, 20));
        platforms.add(new Platform(800, 300, 150, 20));
        platforms.add(new Platform(1000, 250, 150, 20));
        
        damagePlatforms.add(new DamagePlatform(250, 490, 50, 15, 1));
        damagePlatforms.add(new DamagePlatform(450, 410, 50, 15, 1));
        damagePlatforms.add(new DamagePlatform(850, 290, 50, 15, 1));
        
        

        goals.add(new Goal(1025, 180, 100, 70));

        playerSprite = new ImageIcon(getClass().getResource("/Game/idle.png")).getImage();
        jumpSprite = new ImageIcon(getClass().getResource("/Game/jump.png")).getImage();
        
        for (int i = 0; i < walkFrames.length; i++) {
            String fileName = String.format("/Game/walking frames/frame_%03d.png", i + 1);

            walkFrames[i] = new ImageIcon(
                getClass().getResource(fileName)
            ).getImage();
        }
        
        for (int i = 0; i < runFrames.length; i++) {
            String fileName = String.format("/Game/running frames/frame_%03d.png", i + 1);

            runFrames[i] = new ImageIcon(
                getClass().getResource(fileName)
            ).getImage();
        }
       

        loadWalkSound(walkSound);
    }
    
    public void updateAnimation() {
        boolean moving = leftPressed || rightPressed;

        if (moving && onGround && shiftPressed) {
            runAnimationCounter++;

            if (runAnimationCounter >= runAnimationSpeed) {
                runFrameIndex++;
                runAnimationCounter = 0;

                if (runFrameIndex >= runFrames.length) {
                    runFrameIndex = 0;
                }
            }

            walkFrameIndex = 0;
            animationCounter = 0;

        } else if (moving && onGround) {
            animationCounter++;

            if (animationCounter >= animationSpeed) {
                walkFrameIndex++;
                animationCounter = 0;

                if (walkFrameIndex >= walkFrames.length) {
                    walkFrameIndex = 0;
                }
            }

            runFrameIndex = 0;
            runAnimationCounter = 0;

        } else {
            walkFrameIndex = 0;
            animationCounter = 0;
            runFrameIndex = 0;
            runAnimationCounter = 0;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.translate(-cameraX, -cameraY);

        Image currentSprite = playerSprite;

        if (!onGround) {
            currentSprite = jumpSprite;
        } else if ((leftPressed || rightPressed) && shiftPressed) {
            currentSprite = runFrames[runFrameIndex];
        } else if (leftPressed || rightPressed) {
            currentSprite = walkFrames[walkFrameIndex];
        }

        if (facingRight) {
            g2.drawImage(currentSprite, x, y, playerWidth, playerHeight, null);
        } else {
            g2.drawImage(currentSprite, x + playerWidth, y, -playerWidth, playerHeight, null);
        }

        for (Platform p : platforms) {
            p.draw(g2);
        }

        for (Goal gObj : goals) {
            gObj.draw(g2);
        }
        
        for (DamagePlatform d : damagePlatforms) {
            d.draw(g2);
        }

        g2.dispose();

        if (gameWon) {
            drawWinScreen(g);
        }
    }


    public void drawWinScreen(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 80));

        String text = "YOU WIN";
        FontMetrics fm = g2.getFontMetrics();

        int textX = (getWidth() - fm.stringWidth(text)) / 2;
        int textY = getHeight() / 2;

        g2.drawString(text, textX, textY);
    }
    
    public void updateCamera() {
        int playerScreenX = x - cameraX;

        if (playerScreenX > rightCameraMargin) {
            cameraX = x - rightCameraMargin;
        }

        if (playerScreenX < leftCameraMargin) {
            cameraX = x - leftCameraMargin;
        }

        if (cameraX < 0) {
            cameraX = 0;
        }

        int maxCameraX = levelWidth - getWidth();

        if (cameraX > maxCameraX) {
            cameraX = maxCameraX;
        }
    }



    public void update() {
        if (gameWon) {
            stopWalkSound();
            return;
        }
        
        if (invincible) {
            invincibleTimer--;

            if (invincibleTimer <= 0) {
                invincible = false;
            }
        }

        movePlayer();
        applyGravity();
        checkPlatformCollisions();
        checkDamagePlatforms();
        updateCamera();
        updateWalkingSound();
        updateAnimation();
        checkGoalCollision();
    }

    public void movePlayer() {
        int nextX = x;
        int playerLeftSide = x + hitboxOffsetX;
        int currentSpeed = shiftPressed ? speedShift : speed;
        
        if (playerLeftSide < cameraX) {
            x = cameraX - hitboxOffsetX;
        }

        if (leftPressed) {
            nextX -= currentSpeed;
        }

        if (rightPressed) {
            nextX += currentSpeed;
        }

        for (Platform p : platforms) {
        	int nextHitboxX = nextX + hitboxOffsetX;
        	int hitboxY = y + hitboxOffsetY;

        	if (nextHitboxX + hitboxWidth > p.x &&
        	    nextHitboxX < p.x + p.width &&
        	    hitboxY + hitboxHeight > p.y &&
        	    hitboxY < p.y + p.height) {

        	    nextX = x;
        	    break;
        	}
        }

        x = nextX;
    }

    public void applyGravity() {
        velY += gravity;
        y += velY;
    }

    public void checkPlatformCollisions() {
        checkCeilingCollision();

        int hitboxX = x + hitboxOffsetX;
        int hitboxY = y + hitboxOffsetY;

        int currentBottom = hitboxY + hitboxHeight;
        int previousBottom = (int) (currentBottom - velY);

        onGround = false;

        for (Platform p : platforms) {
            int platformTop = p.y;

            boolean horizontallyOverlapping =
                hitboxX + hitboxWidth > p.x &&
                hitboxX < p.x + p.width;

            boolean crossedPlatformTop =
                previousBottom <= platformTop &&
                currentBottom >= platformTop;

            if (horizontallyOverlapping && crossedPlatformTop && velY >= 0) {
                y = platformTop - hitboxOffsetY - hitboxHeight;
                velY = 0;
                onGround = true;
                break;
            }
        }
    }


    public void checkCeilingCollision() {
        int hitboxX = x + hitboxOffsetX;
        int hitboxY = y + hitboxOffsetY;

        for (Platform p : platforms) {
            boolean horizontallyOverlapping =
                hitboxX + hitboxWidth > p.x &&
                hitboxX < p.x + p.width;

            boolean hitCeiling =
                hitboxY <= p.y + p.height &&
                hitboxY >= p.y &&
                velY < 0;

            if (horizontallyOverlapping && hitCeiling) {
                y = p.y + p.height - hitboxOffsetY;
                velY = 0;
                break;
            }
        }
    }

    public void takeDamage(int damage) {
    	if (invincible) {
            return;
        }
   
    	health -= damage;
    	invincible = true;
        invincibleTimer = invincibleDuration;

        if (health <= 0) {
            resetGame();
        }
    }

    
    public void checkDamagePlatforms() {
        int hitboxX = x + hitboxOffsetX;
        int hitboxY = y + hitboxOffsetY;

        for (DamagePlatform d : damagePlatforms) {
            if (hitboxX + hitboxWidth > d.x &&
                hitboxX < d.x + d.width &&
                hitboxY + hitboxHeight > d.y &&
                hitboxY < d.y + d.height) {

                takeDamage(d.damage);
            }
        }
    }

    public void updateWalkingSound() {
        if ((leftPressed || rightPressed) && onGround) {
            startWalkSound();
        } else {
            stopWalkSound();
        }
    }

    public void checkGoalCollision() {
        for (Goal gObj : goals) {
        	int hitboxX = x + hitboxOffsetX;
        	int hitboxY = y + hitboxOffsetY;

        	if (hitboxX + hitboxWidth > gObj.goalX &&
        	    hitboxX < gObj.goalX + gObj.goalWidth &&
        	    hitboxY + hitboxHeight > gObj.goalY &&
        	    hitboxY < gObj.goalY + gObj.goalHeight) {

        	    gameWon = true;
        	    stopWalkSound();
        	}
        }
    }

    public void loadWalkSound(String walkSound) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource(walkSound)
            );

            walkClip = AudioSystem.getClip();
            walkClip.open(audio);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startWalkSound() {
        if (walkClip != null && !walkingSoundPlaying) {
            walkClip.setFramePosition(0);
            walkClip.loop(Clip.LOOP_CONTINUOUSLY);
            walkingSoundPlaying = true;
        }
    }

    public void stopWalkSound() {
        if (walkClip != null && walkingSoundPlaying) {
            walkClip.stop();
            walkClip.setFramePosition(0);
            walkingSoundPlaying = false;
        }
    }

    public void playJump(String jumpSound) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                getClass().getResource(jumpSound)
            );

            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resetGame() {
        x = 100;
        y = 100;

        velY = 0;
        onGround = false;

        leftPressed = false;
        rightPressed = false;
        downPressed = false;
        shiftPressed = false;
        gameWon = false;

        stopWalkSound();
        repaint();
    }

    public void startGameLoop() {
        Thread gameThread = new Thread(() -> {
            while (true) {
                update();
                repaint();

                try {
                    Thread.sleep(16);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        gameThread.start();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W && onGround || key == KeyEvent.VK_SPACE && onGround) {
            velY = -10;
            onGround = false;
            playJump(jumpSound);
        }

        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) {
            downPressed = true;
        }

        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            leftPressed = true;
            facingRight = false;
        }

        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
            facingRight = true;
        }

        if (key == KeyEvent.VK_SHIFT) {
            shiftPressed = true;
        }

        if (key == KeyEvent.VK_ESCAPE) {
            resetGame();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_S) {
            downPressed = false;
        }

        if (key == KeyEvent.VK_A) {
            leftPressed = false;
        }

        if (key == KeyEvent.VK_D) {
            rightPressed = false;
        }

        if (key == KeyEvent.VK_SHIFT) {
            shiftPressed = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }
}
