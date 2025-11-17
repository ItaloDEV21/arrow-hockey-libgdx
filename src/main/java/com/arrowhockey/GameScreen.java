package com.arrowhockey;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class GameScreen implements Screen, InputProcessor {

    // Aumentei o tamanho do "mundo" para 1280x720
    public static final float WORLD_WIDTH = 1280;
    public static final float WORLD_HEIGHT = 720;

    private static final float GOAL_WIDTH = 260f;

    private final ArrowHockeyGame game;
    private OrthographicCamera camera;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    private Paddle playerPaddle;
    private Paddle cpuPaddle;
    private Puck puck;
    private CpuController cpuController;

    private Goal playerGoal;
    private Goal cpuGoal;

    private boolean paused = false;

    private int playerScore = 0;
    private int cpuScore = 0;

    private Rectangle pauseButtonBounds;

    private Sound goalSound;

    public GameScreen(ArrowHockeyGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, WORLD_WIDTH, WORLD_HEIGHT);

        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();

        float paddleRadius = 40f; // dei uma aumentada pra combinar com a tela maior
        float puckRadius = 18f;

        playerPaddle = new Paddle(WORLD_WIDTH / 2f, 80f, paddleRadius, 480f, true);
        cpuPaddle = new Paddle(WORLD_WIDTH / 2f, WORLD_HEIGHT - 80f, paddleRadius, 520f, false);


        puck = new Puck(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, puckRadius);

        cpuController = new CpuController();

        float goalCenterX = WORLD_WIDTH / 2f;
        playerGoal = new Goal(goalCenterX, GOAL_WIDTH, false, WORLD_HEIGHT);
        cpuGoal = new Goal(goalCenterX, GOAL_WIDTH, true, WORLD_HEIGHT);

        pauseButtonBounds = new Rectangle(WORLD_WIDTH - 140, WORLD_HEIGHT - 60, 120, 45);

        // Carrega som de gol
        goalSound = Gdx.audio.newSound(Gdx.files.internal("sounds/goal.wav"));

        Gdx.input.setInputProcessor(this);

        resetRound(0);
    }

    private void resetRound(int lastScorer) {
        puck.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f);
        if (lastScorer == 1) { // player marcou, manda pra CPU
            puck.velocity.set(0, 280f);
        } else if (lastScorer == 2) { // cpu marcou, manda pro player
            puck.velocity.set(0, -280f);
        } else {
            puck.velocity.set(0, 280f);
        }

        playerPaddle.position.set(WORLD_WIDTH / 2f, 80f);
        playerPaddle.velocity.set(0, 0);

        cpuPaddle.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT - 80f);
        cpuPaddle.velocity.set(0, 0);
    }

    private void update(float delta) {
        handlePlayerInput(delta);
        handleCpu(delta);
        updatePuck(delta);
        handleCollisions();
    }

    private void handlePlayerInput(float delta) {
        float dirX = 0;
        float dirY = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            dirX -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            dirX += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) {
            dirY += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) {
            dirY -= 1;
        }

        playerPaddle.moveWithDirection(dirX, dirY, delta);

        // Limitar área do jogador à metade inferior
        float half = WORLD_HEIGHT / 2f;
        playerPaddle.clamp(
                playerPaddle.radius,
                WORLD_WIDTH - playerPaddle.radius,
                playerPaddle.radius,
                half - playerPaddle.radius
        );
    }

    private void handleCpu(float delta) {
        cpuController.update(cpuPaddle, puck, delta, WORLD_WIDTH, WORLD_HEIGHT);

        // Limitar área da CPU à metade superior
        float half = WORLD_HEIGHT / 2f;
        cpuPaddle.clamp(
                cpuPaddle.radius,
                WORLD_WIDTH - cpuPaddle.radius,
                half + cpuPaddle.radius,
                WORLD_HEIGHT - cpuPaddle.radius
        );
    }

    private void updatePuck(float delta) {
        puck.update(delta);
    }

    private void handleCollisions() {
        // Paredes laterais
        if (puck.position.x - puck.radius < 0) {
            puck.position.x = puck.radius;
            puck.velocity.x *= -1;
        }
        if (puck.position.x + puck.radius > WORLD_WIDTH) {
            puck.position.x = WORLD_WIDTH - puck.radius;
            puck.velocity.x *= -1;
        }

        // Colisão com paddles (círculo-círculo)
        puck.collideWithPaddle(playerPaddle);
        puck.collideWithPaddle(cpuPaddle);

        // Gols
        if (playerGoal.isGoal(puck)) {
            cpuScore++;
            if (goalSound != null) goalSound.play(1.0f);
            resetRound(2);
            return;
        }
        if (cpuGoal.isGoal(puck)) {
            playerScore++;
            if (goalSound != null) goalSound.play(1.0f);
            resetRound(1);
            return;
        }

        // Rebatidas no topo/fundo fora da área do gol
        float bottomY = 0;
        float topY = WORLD_HEIGHT;

        if (puck.position.y - puck.radius <= bottomY &&
                !playerGoal.isWithinHorizontalRange(puck.position.x)) {
            puck.position.y = puck.radius;
            puck.velocity.y *= -1;
        }

        if (puck.position.y + puck.radius >= topY &&
                !cpuGoal.isWithinHorizontalRange(puck.position.x)) {
            puck.position.y = topY - puck.radius;
            puck.velocity.y *= -1;
        }
    }

    @Override
    public void render(float delta) {
        if (!paused) {
            update(delta);
        }

        Gdx.gl.glClearColor(0, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        // ================== DESENHO DO CAMPO E ENTIDADES (FILLED) ==================
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Linha central - AGORA BRANCA
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.rectLine(
                0, WORLD_HEIGHT / 2f,
                WORLD_WIDTH, WORLD_HEIGHT / 2f,
                3
        );

        // Área dos gols
        playerGoal.render(shapeRenderer, 0.15f, 0.4f, 0.15f);
        cpuGoal.render(shapeRenderer, 0.4f, 0.15f, 0.15f);

        // Paddles e puck
        // Player
        shapeRenderer.setColor(0.2f, 0.4f, 1f, 1f);
        shapeRenderer.circle(playerPaddle.position.x, playerPaddle.position.y, playerPaddle.radius);

        // CPU
        shapeRenderer.setColor(1f, 0.2f, 0.2f, 1f);
        shapeRenderer.circle(cpuPaddle.position.x, cpuPaddle.position.y, cpuPaddle.radius);

        // Puck
        shapeRenderer.setColor(1f, 1f, 1f, 1f);
        shapeRenderer.circle(puck.position.x, puck.position.y, puck.radius);

        // Botão de Pause
        shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 1f);
        shapeRenderer.rect(pauseButtonBounds.x, pauseButtonBounds.y,
                pauseButtonBounds.width, pauseButtonBounds.height);

        shapeRenderer.end();

        // ================== CÍRCULO DO MEIO-CAMPO (LINHA) ==================
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.setColor(1f, 1f, 1f, 1f);

        // Círculo central tipo meio-campo de futebol
        float centerCircleRadius = 80f;
        shapeRenderer.circle(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, centerCircleRadius);

        shapeRenderer.end();

        // ================== UI (PLACAR, TEXTOS) ==================
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        font.draw(game.batch,
                "Player: " + playerScore + "   CPU: " + cpuScore,
                20, WORLD_HEIGHT - 20
        );

        font.draw(game.batch,
                paused ? "Resume" : "Pause",
                pauseButtonBounds.x + 20,
                pauseButtonBounds.y + 28
        );

        if (paused) {
            font.draw(game.batch,
                    "PAUSADO",
                    WORLD_WIDTH / 2f - 40,
                    WORLD_HEIGHT / 2f + 10
            );
        }

        game.batch.end();
    }

    private void togglePause() {
        paused = !paused;
    }

    @Override
    public void resize(int width, int height) { }

    @Override
    public void pause() { }

    @Override
    public void resume() { }

    @Override
    public void hide() { }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        font.dispose();
        if (goalSound != null) goalSound.dispose();
    }

    // ================== InputProcessor ==================

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.P) {
            togglePause();
            return true;
        }
        if (keycode == Input.Keys.ESCAPE) {
            Gdx.app.exit();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) { return false; }

    @Override
    public boolean keyTyped(char character) { return false; }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        Vector3 worldCoords = camera.unproject(new Vector3(screenX, screenY, 0));
        if (pauseButtonBounds.contains(worldCoords.x, worldCoords.y)) {
            togglePause();
            return true;
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) { return false; }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) { return false; }

    @Override
    public boolean mouseMoved(int screenX, int screenY) { return false; }

    @Override
    public boolean scrolled(float amountX, float amountY) { return false; }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }
}
